package io.github.hammer1900.unhook.record

import java.time.LocalDate

object TestEvents {
    const val VESSEL = "vessel"
    const val HABIT = "Habit"

    val DAY0: LocalDate = LocalDate.of(2026, 1, 1)

    fun day(days: Long): LocalDate = DAY0.plusDays(days)

    @Suppress("LongParameterList")
    fun setup(
        date: LocalDate = DAY0,
        mode: Mode = Mode.SPLIT,
        name: String = HABIT,
        names: List<String?> = listOf("A", "B", "C"),
        id: String = "setup",
        vesselId: String = VESSEL,
        seq: Long = 0,
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.SETUP,
        vesselId = vesselId,
        localDate = date,
        seq = seq,
        ts = 0,
        data = EventData.Setup(
            mode = mode,
            name = name,
            tanks = names.mapIndexed { index, tankName -> TankDef(index, tankName) },
        ),
    )

    @Suppress("LongParameterList")
    fun slip(
        id: String,
        date: LocalDate,
        tankId: Int,
        seq: Long,
        vesselId: String = VESSEL,
        ts: Long = 0,
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.SLIP,
        vesselId = vesselId,
        localDate = date,
        seq = seq,
        ts = ts,
        data = EventData.Slip(tankId),
    )

    fun undo(
        id: String,
        date: LocalDate,
        slipId: String,
        seq: Long,
        vesselId: String = VESSEL,
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.SLIP_UNDONE,
        vesselId = vesselId,
        localDate = date,
        seq = seq,
        ts = 0,
        data = EventData.SlipUndone(slipId),
    )

    @Suppress("LongParameterList")
    fun rename(
        id: String,
        date: LocalDate,
        tankId: Int,
        name: String,
        seq: Long,
        vesselId: String = VESSEL,
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.TANK_RENAMED,
        vesselId = vesselId,
        localDate = date,
        seq = seq,
        ts = 0,
        data = EventData.TankRenamed(tankId, name),
    )

    @Suppress("LongParameterList")
    fun habitRename(
        id: String,
        date: LocalDate,
        name: String,
        seq: Long,
        vesselId: String = VESSEL,
    ): Event = Event(
        v = SCHEMA_VERSION,
        id = id,
        kind = EventKinds.HABIT_RENAMED,
        vesselId = vesselId,
        localDate = date,
        seq = seq,
        ts = 0,
        data = EventData.HabitRenamed(name),
    )

    fun replay(events: List<Event>, today: LocalDate = day(60)): ReplayResult =
        Replay.deriveAll(events, today).single()
}
