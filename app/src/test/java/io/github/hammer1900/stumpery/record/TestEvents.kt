package io.github.hammer1900.stumpery.record

import java.time.LocalDate

object TestEvents {
    const val VESSEL = "vessel"

    val DAY0: LocalDate = LocalDate.of(2026, 1, 1)

    fun day(days: Long): LocalDate = DAY0.plusDays(days)

    fun setup(
        date: LocalDate = DAY0,
        mode: Mode = Mode.SPLIT,
        names: List<String?> = listOf("A", "B", "C"),
        id: String = "setup",
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.SETUP,
        vesselId = VESSEL,
        localDate = date,
        seq = 0,
        ts = 0,
        data = EventData.Setup(
            mode = mode,
            tanks = names.mapIndexed { index, name -> TankDef(index, name) },
        ),
    )

    fun slip(
        id: String,
        date: LocalDate,
        tankId: Int,
        seq: Long,
        ts: Long = 0,
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.SLIP,
        vesselId = VESSEL,
        localDate = date,
        seq = seq,
        ts = ts,
        data = EventData.Slip(tankId),
    )

    fun undo(id: String, date: LocalDate, slipId: String, seq: Long): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.SLIP_UNDONE,
        vesselId = VESSEL,
        localDate = date,
        seq = seq,
        ts = 0,
        data = EventData.SlipUndone(slipId),
    )

    fun rename(
        id: String,
        date: LocalDate,
        tankId: Int,
        name: String,
        seq: Long,
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.TANK_RENAMED,
        vesselId = VESSEL,
        localDate = date,
        seq = seq,
        ts = 0,
        data = EventData.TankRenamed(tankId, name),
    )

    fun replay(events: List<Event>, today: LocalDate = day(60)): ReplayResult =
        Replay.derive(events, today)
}
