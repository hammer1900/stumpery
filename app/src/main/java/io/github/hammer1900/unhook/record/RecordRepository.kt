package io.github.hammer1900.unhook.record

import java.io.OutputStream
import java.time.LocalDate
import java.util.UUID

sealed interface RecordLoad {
    data object Empty : RecordLoad

    data class Ready(val vessels: List<ReplayResult>) : RecordLoad

    data class ReadOnly(val schemaVersion: Int) : RecordLoad

    data class Corrupt(val lineNumber: Int, val message: String) : RecordLoad
}

class ReadOnlyLogException(val schemaVersion: Int) :
    IllegalStateException("The log was written by schema v$schemaVersion; update the app.")

class CorruptLogException(val lineNumber: Int, message: String) :
    IllegalStateException(message)

class InvalidRecordException(message: String) : IllegalArgumentException(message)

/**
 * The only writer. Each change reloads the whole log, validates the hypothetical replay against
 * the combined file, assigns the next global `seq`, then rewrites the file atomically. A setup
 * appends a vessel; it never replaces the existing vessels.
 *
 * Writes are serialized by the caller: the app shell allows one at a time. Instances are not
 * thread-safe, so two writers sharing a file would race on `seq`.
 */
@Suppress("TooManyFunctions")
class RecordRepository(
    private val log: EventLogFile,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    fun load(today: LocalDate): RecordLoad = when (val loaded = log.load()) {
        is LogLoad.Loaded -> ready(loaded.events, today)
        is LogLoad.ReadOnly -> RecordLoad.ReadOnly(loaded.schemaVersion)
        is LogLoad.Corrupt -> RecordLoad.Corrupt(loaded.lineNumber, loaded.message)
    }

    private fun ready(events: List<Event>, today: LocalDate): RecordLoad {
        if (events.isEmpty()) return RecordLoad.Empty
        return try {
            val vessels = Replay.deriveAll(events, today)
            if (vessels.isEmpty()) {
                RecordLoad.Corrupt(0, "The log contains no vessel.")
            } else {
                RecordLoad.Ready(vessels)
            }
        } catch (e: ReplayException) {
            RecordLoad.Corrupt(0, e.message ?: "The log cannot be replayed.")
        }
    }

    @Suppress("LongParameterList")
    fun setup(
        mode: Mode,
        habitName: String,
        tankNames: List<String?>,
        date: LocalDate,
        today: LocalDate,
        ts: Long,
    ): Event {
        if (date > today) invalidRecord("The start date cannot be in the future.")
        if (!mode.accepts(tankNames.size)) {
            invalidRecord(
                "${mode.name.lowercase()} needs ${mode.minTanks}..${mode.maxTanks} tanks.",
            )
        }
        val name = habitName.trim()
        if (name.isEmpty()) invalidRecord("A vessel needs a habit name.")

        val events = readForWrite()
        val defs = tankNames.mapIndexed { index, tankName ->
            TankDef(index, tankName?.trim()?.takeIf { it.isNotEmpty() })
        }
        val event = Event(
            v = SCHEMA_VERSION,
            id = newId(),
            kind = EventKinds.SETUP,
            vesselId = newId(),
            localDate = date,
            seq = nextSeq(events),
            ts = ts,
            data = EventData.Setup(mode, name, defs),
        )
        Replay.deriveAll(events + event, today)
        log.save(events + event)
        return event
    }

    fun slip(
        vesselId: String,
        tankId: Int,
        date: LocalDate,
        today: LocalDate,
        ts: Long,
    ): Event {
        val state = vessel(today, vesselId)
        if (date > today) invalidRecord("A slip date cannot be in the future.")
        if (date < state.setupDate) invalidRecord("A slip cannot precede setup.")
        if (state.tanks.none { it.id == tankId }) {
            invalidRecord("There is no tank $tankId in this vessel.")
        }
        return append(today) { seq, id ->
            Event(
                v = SCHEMA_VERSION,
                id = id,
                kind = EventKinds.SLIP,
                vesselId = vesselId,
                localDate = date,
                seq = seq,
                ts = ts,
                data = EventData.Slip(tankId),
            )
        }
    }

    /** Idempotent: undoing a slip that is already undone appends nothing. */
    fun undo(
        vesselId: String,
        slipId: String,
        date: LocalDate,
        today: LocalDate,
        ts: Long,
    ): Event? {
        val state = vessel(today, vesselId)
        if (date > today) invalidRecord("An undo date cannot be in the future.")
        if (state.slips.none { it.id == slipId }) return null
        return append(today) { seq, id ->
            Event(
                v = SCHEMA_VERSION,
                id = id,
                kind = EventKinds.SLIP_UNDONE,
                vesselId = vesselId,
                localDate = date,
                seq = seq,
                ts = ts,
                data = EventData.SlipUndone(slipId),
            )
        }
    }

    @Suppress("LongParameterList")
    fun rename(
        vesselId: String,
        tankId: Int,
        name: String,
        date: LocalDate,
        today: LocalDate,
        ts: Long,
    ): Event {
        val state = vessel(today, vesselId)
        if (date > today) invalidRecord("A rename date cannot be in the future.")
        if (date < state.setupDate) invalidRecord("A rename cannot precede setup.")
        if (state.tanks.none { it.id == tankId }) {
            invalidRecord("There is no tank $tankId in this vessel.")
        }
        val resolved = resolveTankName(name, tankId)
        return append(today) { seq, id ->
            Event(
                v = SCHEMA_VERSION,
                id = id,
                kind = EventKinds.TANK_RENAMED,
                vesselId = vesselId,
                localDate = date,
                seq = seq,
                ts = ts,
                data = EventData.TankRenamed(tankId, resolved),
            )
        }
    }

    /**
     * Renames the habit and any of its tanks in one save. Unchanged names append nothing, a blank
     * tank name falls back to `Tank n`, and the habit name is required. Rank, dates and day
     * counts are untouched.
     */
    @Suppress("LongParameterList")
    fun renameVessel(
        vesselId: String,
        habitName: String,
        tankNames: Map<Int, String>,
        date: LocalDate,
        today: LocalDate,
        ts: Long,
    ): List<Event> {
        val state = vessel(today, vesselId)
        if (date > today) invalidRecord("A rename date cannot be in the future.")
        if (date < state.setupDate) invalidRecord("A rename cannot precede setup.")
        val habit = habitName.trim()
        if (habit.isEmpty()) invalidRecord("A vessel needs a habit name.")
        for (tankId in tankNames.keys) {
            if (state.tanks.none { it.id == tankId }) {
                invalidRecord("There is no tank $tankId in this vessel.")
            }
        }

        val payloads = buildList<(Long, String) -> Event> {
            if (habit != state.habitName) {
                add { seq, id ->
                    renameEvent(
                        vesselId, date, seq, id, ts,
                        EventKinds.HABIT_RENAMED, EventData.HabitRenamed(habit),
                    )
                }
            }
            for ((tankId, name) in tankNames.toSortedMap()) {
                val resolved = resolveTankName(name, tankId)
                if (state.tanks.single { it.id == tankId }.name == resolved) continue
                add { seq, id ->
                    renameEvent(
                        vesselId, date, seq, id, ts,
                        EventKinds.TANK_RENAMED, EventData.TankRenamed(tankId, resolved),
                    )
                }
            }
        }
        return appendMany(today, payloads)
    }

    @Suppress("LongParameterList")
    private fun renameEvent(
        vesselId: String,
        date: LocalDate,
        seq: Long,
        id: String,
        ts: Long,
        kind: String,
        data: EventData,
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = kind,
        vesselId = vesselId,
        localDate = date,
        seq = seq,
        ts = ts,
        data = data,
    )

    /**
     * Removes one vessel and everything it recorded. The last vessel is the whole record: the
     * file is emptied instead of leaving orphan lines. Refuses a read-only or corrupt file and an
     * id with no setup before any bytes move.
     */
    fun deleteVessel(vesselId: String) {
        val events = readForWrite()
        if (events.none { it.vesselId == vesselId && it.kind == EventKinds.SETUP }) {
            invalidRecord("There is no vessel $vesselId.")
        }
        val remaining = events.filterNot { it.vesselId == vesselId }
        log.save(if (remaining.any { it.kind == EventKinds.SETUP }) remaining else emptyList())
    }

    fun deleteAll() {
        log.deleteAll()
    }

    fun exportTo(output: OutputStream) {
        log.copyTo(output)
    }

    private fun append(
        today: LocalDate,
        build: (seq: Long, id: String) -> Event,
    ): Event = appendMany(today, listOf(build)).single()

    private fun appendMany(
        today: LocalDate,
        payloads: List<(seq: Long, id: String) -> Event>,
    ): List<Event> {
        if (payloads.isEmpty()) return emptyList()
        val events = readForWrite()
        val start = nextSeq(events)
        val created = payloads.mapIndexed { index, build -> build(start + index, newId()) }
        Replay.deriveAll(events + created, today)
        log.save(events + created)
        return created
    }

    private fun vessel(today: LocalDate, vesselId: String): ReplayResult {
        val vessels = when (val loaded = load(today)) {
            is RecordLoad.Ready -> loaded.vessels
            RecordLoad.Empty -> invalidRecord("Set up a vessel first.")
            is RecordLoad.ReadOnly -> throw ReadOnlyLogException(loaded.schemaVersion)
            is RecordLoad.Corrupt -> throw CorruptLogException(loaded.lineNumber, loaded.message)
        }
        return vessels.firstOrNull { it.vesselId == vesselId }
            ?: invalidRecord("There is no vessel $vesselId.")
    }

    private fun nextSeq(events: List<Event>): Long {
        val seq = (events.maxOfOrNull { it.seq } ?: -1L) + 1L
        if (seq < 0) error("The event sequence is exhausted.")
        return seq
    }

    private fun readForWrite(): List<Event> = when (val loaded = log.load()) {
        is LogLoad.Loaded -> loaded.events
        is LogLoad.ReadOnly -> throw ReadOnlyLogException(loaded.schemaVersion)
        is LogLoad.Corrupt -> throw CorruptLogException(loaded.lineNumber, loaded.message)
    }

    private fun invalidRecord(message: String): Nothing = throw InvalidRecordException(message)
}
