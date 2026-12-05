package io.github.hammer1900.stumpery.record

import java.time.LocalDate

class ReplayException(message: String) : Exception(message)

/**
 * One slip, derived at its own date. [daysLost] is what the tank held when it was emptied. A slip
 * on an already-dark tank is logged with [alreadyDark] and changes nothing.
 */
data class SlipRecord(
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

/** The vessel at one date. Everything here is derived from the log; nothing is stored. */
data class ReplayResult(
    val vesselId: String,
    val mode: Mode,
    val setupDate: LocalDate,
    val today: LocalDate,
    val tanks: List<TankState>,
    val mean: Double,
    val rank: Rank,
    val fill: Double,
    val slips: List<SlipRecord>,
)

/**
 * Pure replay. The same events and the same date produce the same vessel.
 *
 * Events are ordered by `(localDate, seq, id)`; duplicate ids are ignored after the first. Undos
 * are gathered as a set first, so a later `slipUndone` removes an earlier slip entirely and an
 * earlier `slipUndone` is idempotent. The wall clock is never read.
 */
object Replay {
    fun derive(rawEvents: List<Event>, today: LocalDate): ReplayResult {
        val events = ordered(rawEvents)
        val setupEvent = singleSetup(events)
        val setup = setupPayload(setupEvent)
        validateVessel(events, setupEvent)
        validateSetup(setup)

        val tanks = resolvedTanks(setup)
        val names = currentNames(tanks, events)
        val records = chronicle(events, setupEvent, tanks, names)
        return current(VesselState(setupEvent, setup.mode, tanks, names), records, today)
    }

    private fun ordered(events: List<Event>): List<Event> = events
        .sortedWith(compareBy({ it.localDate }, { it.seq }, { it.id }))
        .distinctBy { it.id }

    private fun singleSetup(events: List<Event>): Event {
        val setups = events.filter { it.kind == EventKinds.SETUP }
        if (setups.size != 1) {
            replayFail("The log must contain exactly one setup; found ${setups.size}.")
        }
        return setups.single()
    }

    private fun setupPayload(event: Event): EventData.Setup =
        event.data as? EventData.Setup
            ?: replayFail("The setup event has no setup payload.")

    private fun validateVessel(events: List<Event>, setupEvent: Event) {
        if (events.any { it.vesselId != setupEvent.vesselId }) {
            replayFail("An event belongs to a different vessel.")
        }
        val setupIndex = events.indexOf(setupEvent)
        if (events.take(setupIndex).any { it.data != null }) {
            replayFail("An event precedes setup.")
        }
    }

    private fun validateSetup(setup: EventData.Setup) {
        if (setup.tanks.size != setup.mode.tankCount) {
            replayFail(
                "${setup.mode.name.lowercase()} needs ${setup.mode.tankCount} tanks; " +
                    "the setup has ${setup.tanks.size}.",
            )
        }
        val ids = setup.tanks.map { it.id }
        if (ids.size != ids.toSet().size) {
            replayFail("The setup has duplicate tank ids.")
        }
        val expected = (0 until setup.mode.tankCount).toSet()
        if (ids.toSet() != expected) {
            replayFail("The setup tank ids must be $expected; found $ids.")
        }
    }

    private fun resolvedTanks(setup: EventData.Setup): List<TankDef> = setup.tanks
        .map { TankDef(it.id, resolveTankName(it.name, it.id)) }
        .sortedBy { it.id }

    private fun currentNames(tanks: List<TankDef>, events: List<Event>): Map<Int, String> {
        val byId = tanks.associateBy { it.id }
        val names = tanks.associate { it.id to resolveTankName(it.name, it.id) }.toMutableMap()
        for (event in events) {
            if (event.kind != EventKinds.TANK_RENAMED) continue
            val rename = event.data as? EventData.TankRenamed
                ?: replayFail("The rename event has no rename payload.")
            if (rename.tankId !in byId) {
                replayFail("The rename names unknown tank ${rename.tankId}.")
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
    ): List<SlipRecord> {
        val undone = events
            .filter { it.kind == EventKinds.SLIP_UNDONE }
            .map { event ->
                (event.data as? EventData.SlipUndone)?.slipId
                    ?: replayFail("The undo event has no undo payload.")
            }
            .toSet()

        val slips = events
            .filter { it.kind == EventKinds.SLIP && it.id !in undone }
            .map { event ->
                val slip = event.data as? EventData.Slip
                    ?: replayFail("The slip event has no slip payload.")
                if (tanks.none { it.id == slip.tankId }) {
                    replayFail("A slip names unknown tank ${slip.tankId}.")
                }
                if (event.localDate < setupEvent.localDate) {
                    replayFail("A slip precedes setup.")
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
                id = event.id,
                date = event.localDate,
                tankId = slip.tankId,
                tankName = names.getValue(slip.tankId),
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

    private fun current(
        vessel: VesselState,
        records: List<SlipRecord>,
        today: LocalDate,
    ): ReplayResult {
        val anchors = vessel.tanks.associate { it.id to vessel.setupEvent.localDate }.toMutableMap()
        for (record in records) {
            anchors[record.tankId] = record.date
        }
        val days = vessel.tanks.associate {
            it.id to daysBetween(anchors.getValue(it.id), today)
        }
        val mean = meanOf(vessel.tanks.map { days.getValue(it.id) })
        val rank = Ladder.rankForMean(mean)
        return ReplayResult(
            vesselId = vessel.setupEvent.vesselId,
            mode = vessel.mode,
            setupDate = vessel.setupEvent.localDate,
            today = today,
            tanks = vessel.tanks.map {
                TankState(it.id, vessel.names.getValue(it.id), days.getValue(it.id))
            },
            mean = mean,
            rank = rank,
            fill = Ladder.fill(mean, rank),
            slips = records,
        )
    }
}

private data class VesselState(
    val setupEvent: Event,
    val mode: Mode,
    val tanks: List<TankDef>,
    val names: Map<Int, String>,
)

private fun replayFail(message: String): Nothing = throw ReplayException(message)

