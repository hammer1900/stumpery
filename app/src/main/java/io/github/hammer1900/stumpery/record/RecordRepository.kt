package io.github.hammer1900.stumpery.record

import java.io.OutputStream
import java.time.LocalDate
import java.util.UUID

sealed interface RecordLoad {
    data object Empty : RecordLoad

    data class Ready(val state: ReplayResult) : RecordLoad

    data class ReadOnly(val schemaVersion: Int) : RecordLoad

    data class Corrupt(val lineNumber: Int, val message: String) : RecordLoad
}

class ReadOnlyLogException(val schemaVersion: Int) :
    IllegalStateException("The log was written by schema v$schemaVersion; update the app.")

class CorruptLogException(val lineNumber: Int, message: String) :
    IllegalStateException(message)

class InvalidRecordException(message: String) : IllegalArgumentException(message)

/**
 * The only writer. Each change reloads the whole log, validates the hypothetical replay, assigns
 * the next `seq`, then rewrites the file atomically. The log is small and slips are rare.
 */
class RecordRepository(
    private val log: EventLogFile,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    fun load(today: LocalDate): RecordLoad = when (val loaded = log.load()) {
        is LogLoad.Loaded -> if (loaded.events.isEmpty()) {
            RecordLoad.Empty
        } else {
            try {
                RecordLoad.Ready(Replay.derive(loaded.events, today))
            } catch (e: ReplayException) {
                RecordLoad.Corrupt(0, e.message ?: "The log cannot be replayed.")
            }
        }
        is LogLoad.ReadOnly -> RecordLoad.ReadOnly(loaded.schemaVersion)
        is LogLoad.Corrupt -> RecordLoad.Corrupt(loaded.lineNumber, loaded.message)
    }

    fun setup(
        mode: Mode,
        names: List<String?>,
        date: LocalDate,
        today: LocalDate,
        ts: Long,
    ): Event {
        if (date > today) invalidRecord("The start date cannot be in the future.")
        if (names.size != mode.tankCount) {
            invalidRecord("${mode.name.lowercase()} needs ${mode.tankCount} tanks.")
        }
        val events = readForWrite()
        if (events.isNotEmpty()) invalidRecord("The vessel is already set up.")

        val defs = names.mapIndexed { index, name ->
            TankDef(index, name?.trim()?.takeIf { it.isNotEmpty() })
        }
        val event = Event(
            v = SCHEMA_VERSION,
            id = newId(),
            kind = EventKinds.SETUP,
            vesselId = newId(),
            localDate = date,
            seq = 0,
            ts = ts,
            data = EventData.Setup(mode, defs),
        )
        Replay.derive(listOf(event), today)
        log.save(listOf(event))
        return event
    }

    fun slip(tankId: Int, date: LocalDate, today: LocalDate, ts: Long): Event {
        val state = ready(today)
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
                vesselId = state.vesselId,
                localDate = date,
                seq = seq,
                ts = ts,
                data = EventData.Slip(tankId),
            )
        }
    }

    /** Idempotent: undoing a slip that is already undone appends nothing. */
    fun undo(slipId: String, date: LocalDate, today: LocalDate, ts: Long): Event? {
        val state = ready(today)
        if (date > today) invalidRecord("An undo date cannot be in the future.")
        if (state.slips.none { it.id == slipId }) return null
        return append(today) { seq, id ->
            Event(
                v = SCHEMA_VERSION,
                id = id,
                kind = EventKinds.SLIP_UNDONE,
                vesselId = state.vesselId,
                localDate = date,
                seq = seq,
                ts = ts,
                data = EventData.SlipUndone(slipId),
            )
        }
    }

    fun rename(tankId: Int, name: String, date: LocalDate, today: LocalDate, ts: Long): Event {
        val state = ready(today)
        if (date > today) invalidRecord("A rename date cannot be in the future.")
        if (date < state.setupDate) invalidRecord("A rename cannot precede setup.")
        if (state.tanks.none { it.id == tankId }) {
            invalidRecord("There is no tank $tankId in this vessel.")
        }
        return append(today) { seq, id ->
            Event(
                v = SCHEMA_VERSION,
                id = id,
                kind = EventKinds.TANK_RENAMED,
                vesselId = state.vesselId,
                localDate = date,
                seq = seq,
                ts = ts,
                data = EventData.TankRenamed(tankId, name),
            )
        }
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
    ): Event {
        val events = readForWrite()
        val seq = (events.maxOfOrNull { it.seq } ?: -1L) + 1L
        if (seq < 0) error("The event sequence is exhausted.")
        val event = build(seq, newId())
        Replay.derive(events + event, today)
        log.save(events + event)
        return event
    }

    private fun ready(today: LocalDate): ReplayResult = when (val loaded = load(today)) {
        is RecordLoad.Ready -> loaded.state
        RecordLoad.Empty -> invalidRecord("Set up the vessel first.")
        is RecordLoad.ReadOnly -> throw ReadOnlyLogException(loaded.schemaVersion)
        is RecordLoad.Corrupt -> throw CorruptLogException(loaded.lineNumber, loaded.message)
    }

    private fun readForWrite(): List<Event> = when (val loaded = log.load()) {
        is LogLoad.Loaded -> loaded.events
        is LogLoad.ReadOnly -> throw ReadOnlyLogException(loaded.schemaVersion)
        is LogLoad.Corrupt -> throw CorruptLogException(loaded.lineNumber, loaded.message)
    }

}

private fun invalidRecord(message: String): Nothing = throw InvalidRecordException(message)
