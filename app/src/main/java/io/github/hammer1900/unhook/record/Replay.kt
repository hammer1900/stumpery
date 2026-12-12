package io.github.hammer1900.unhook.record

import java.time.LocalDate

class ReplayException(message: String) : Exception(message)

/**
 * One slip, derived at its own date. [daysLost] is what the tank held when it was emptied. A slip
 * on an already-dark tank is logged with [alreadyDark] and changes nothing.
 */
data class SlipRecord(
    val vesselId: String,
    val id: String,
    val date: LocalDate,
    val tankId: Int,
    val tankName: String,
    val daysLost: Int,
    val meanBefore: Double,
    val meanAfter: Double,
    val rankBefore: Rank,
    val rankAfter: Rank,
    val alreadyDark: Boolean,
    val ts: Long,
)

/** One vessel at one date. Everything here is derived from the log; nothing is stored. */
data class ReplayResult(
    val vesselId: String,
    val habitName: String,
    val mode: Mode,
    val setupDate: LocalDate,
    val today: LocalDate,
    val tanks: List<TankState>,
    val mean: Double,
    val rank: Rank,
    val fill: Double,
    val slips: List<SlipRecord>,
    val lastEventSeq: Long,
)

/**
 * Pure replay. The same events and the same date produce the same vessels.
 *
 * Events are ordered by `(localDate, seq, id)`; duplicate ids are ignored after the first; the
 * ordered list is grouped by `vesselId`. Each vessel has exactly one setup. Undos are gathered as
 * a set first, so a later `slipUndone` removes an earlier slip entirely. The wall clock is never
 * read.
 */
object Replay {
    fun deriveAll(rawEvents: List<Event>, today: LocalDate): List<ReplayResult> {
        val events = rawEvents
            .sortedWith(compareBy({ it.localDate }, { it.seq }, { it.id }))
            .distinctBy { it.id }
        return events.groupBy { it.vesselId }
            .mapNotNull { (vesselId, group) -> deriveVessel(vesselId, group, today) }
            .sortedWith(compareBy({ it.setupDate }, { it.vesselId }))
    }

    private fun deriveVessel(
        vesselId: String,
        events: List<Event>,
        today: LocalDate,
    ): ReplayResult? {
        val setups = events.filter { it.kind == EventKinds.SETUP }
        if (setups.isEmpty()) {
            if (events.all { it.data == null }) return null
            fail("A known event belongs to a vessel with no setup.")
        }
        if (setups.size != 1) fail("Vessel $vesselId has ${setups.size} setups; exactly one is required.")
        val setupEvent = setups.single()
        val setup = setupEvent.data as? EventData.Setup
            ?: fail("The setup event has no setup payload.")
        validateSetup(setup)

        val setupIndex = events.indexOf(setupEvent)
        if (events.take(setupIndex).any { it.data != null }) {
            fail("An event precedes setup in vessel $vesselId.")
        }

        val habitName = currentHabitName(setup, events)
        val tanks = resolvedTanks(setup, habitName)
        val names = currentNames(tanks, events)
        val records = chronicle(events, setupEvent, tanks, names, vesselId)
        return current(
            VesselSeed(setupEvent, habitName, tanks, names, records, events),
            today,
        )
    }

    private fun validateSetup(setup: EventData.Setup) {
        if (!setup.mode.accepts(setup.tanks.size)) {
            fail(
                "${setup.mode.name.lowercase()} needs ${setup.mode.minTanks}.." +
                    "${setup.mode.maxTanks} tanks; the setup has ${setup.tanks.size}.",
            )
        }
        val ids = setup.tanks.map { it.id }
        if (ids.size != ids.toSet().size) fail("The setup has duplicate tank ids.")
        val expected = (0 until setup.tanks.size).toSet()
        if (ids.toSet() != expected) fail("The setup tank ids must be $expected; found $ids.")
        if (setup.name.isNullOrBlank()) fail("The setup has no habit name.")
    }

    /**
     * The habit name is the latest valid rename, with the setup name as the fallback, so a file
     * written before renames existed still reads. Events arrive ordered by `(localDate, seq, id)`,
     * so the last rename wins.
     */
    private fun currentHabitName(setup: EventData.Setup, events: List<Event>): String {
        var name = setup.name?.trim()?.takeIf { it.isNotEmpty() } ?: FALLBACK_HABIT_NAME
        for (event in events) {
            if (event.kind != EventKinds.HABIT_RENAMED) continue
            val rename = event.data as? EventData.HabitRenamed
                ?: fail("The habit rename has no name.")
            name = rename.name.trim().takeIf { it.isNotEmpty() }
                ?: fail("A habit name cannot be blank.")
        }
        return name
    }

    private fun resolvedTanks(setup: EventData.Setup, habitName: String): List<TankDef> =
        setup.tanks.sortedBy { it.id }.map { tank ->
            val name = if (setup.mode == Mode.TOGETHER) {
                habitName
            } else {
                resolveTankName(tank.name, tank.id)
            }
            TankDef(tank.id, name)
        }

    private fun currentNames(tanks: List<TankDef>, events: List<Event>): Map<Int, String> {
        val names = tanks.associate { it.id to resolveTankName(it.name, it.id) }.toMutableMap()
        for (event in events) {
            if (event.kind != EventKinds.TANK_RENAMED) continue
            val rename = event.data as? EventData.TankRenamed
                ?: fail("The rename event has no rename payload.")
            if (rename.tankId !in names) {
                fail("The rename names unknown tank ${rename.tankId}.")
            }
            names[rename.tankId] = resolveTankName(rename.name, rename.tankId)
        }
        return names
    }

    private fun chronicle(
        events: List<Event>,
        setupEvent: Event,
        tanks: List<TankDef>,
        names: Map<Int, String>,
        vesselId: String,
    ): List<SlipRecord> {
        val undone = events
            .filter { it.kind == EventKinds.SLIP_UNDONE }
            .map { event ->
                (event.data as? EventData.SlipUndone)?.slipId
                    ?: fail("The undo event has no undo payload.")
            }
            .toSet()

        val slips = events
            .filter { it.kind == EventKinds.SLIP && it.id !in undone }
            .map { event ->
                val slip = event.data as? EventData.Slip
                    ?: fail("The slip event has no slip payload.")
                if (tanks.none { it.id == slip.tankId }) {
                    fail("A slip names unknown tank ${slip.tankId}.")
                }
                if (event.localDate < setupEvent.localDate) {
                    fail("A slip precedes setup.")
                }
                event to slip
            }

        val anchors = tanks.associate { it.id to setupEvent.localDate }.toMutableMap()
        return slips.map { (event, slip) ->
            val before = tanks.associate { tank ->
                tank.id to daysBetween(anchors.getValue(tank.id), event.localDate)
            }
            val meanBefore = meanOf(tanks.map { before.getValue(it.id) })
            val daysLost = before.getValue(slip.tankId)

            anchors[slip.tankId] = event.localDate

            val after = before.toMutableMap().apply { put(slip.tankId, 0) }
            val meanAfter = meanOf(tanks.map { after.getValue(it.id) })

            SlipRecord(
                vesselId = vesselId,
                id = event.id,
                date = event.localDate,
                tankId = slip.tankId,
                tankName = displayName(names, tanks, slip.tankId),
                daysLost = daysLost,
                meanBefore = meanBefore,
                meanAfter = meanAfter,
                rankBefore = Ladder.rankForMean(meanBefore),
                rankAfter = Ladder.rankForMean(meanAfter),
                alreadyDark = daysLost == 0,
                ts = event.ts,
            )
        }
    }

    private fun current(seed: VesselSeed, today: LocalDate): ReplayResult {
        val setupEvent = seed.setupEvent
        val tanks = seed.tanks
        val names = seed.names
        val records = seed.records
        val anchors = tanks.associate { it.id to setupEvent.localDate }.toMutableMap()
        for (record in records) {
            anchors[record.tankId] = record.date
        }
        val days = tanks.associate { it.id to daysBetween(anchors.getValue(it.id), today) }
        val mean = meanOf(tanks.map { days.getValue(it.id) })
        val rank = Ladder.rankForMean(mean)
        return ReplayResult(
            vesselId = setupEvent.vesselId,
            habitName = seed.habitName,
            mode = (setupEvent.data as EventData.Setup).mode,
            setupDate = setupEvent.localDate,
            today = today,
            tanks = tanks.map { TankState(it.id, names.getValue(it.id), days.getValue(it.id)) },
            mean = mean,
            rank = rank,
            fill = Ladder.fill(mean, rank),
            slips = records,
            lastEventSeq = seed.events.maxOf { it.seq },
        )
    }

    private data class VesselSeed(
        val setupEvent: Event,
        val habitName: String,
        val tanks: List<TankDef>,
        val names: Map<Int, String>,
        val records: List<SlipRecord>,
        val events: List<Event>,
    )

    private fun displayName(names: Map<Int, String>, tanks: List<TankDef>, id: Int): String {
        val name = names.getValue(id)
        val duplicate = tanks.count { names.getValue(it.id) == name } > 1
        return if (duplicate) "$name ${id + 1}" else name
    }

    private fun fail(message: String): Nothing = throw ReplayException(message)
}
