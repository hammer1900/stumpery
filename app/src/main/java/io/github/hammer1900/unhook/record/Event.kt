package io.github.hammer1900.unhook.record

import java.time.LocalDate

const val SCHEMA_VERSION = 2

/** The habit name a v1 log gets when it had no collective name. */
const val FALLBACK_HABIT_NAME = "Vessel"

object EventKinds {
    const val SETUP = "setup"
    const val SLIP = "slip"
    const val SLIP_UNDONE = "slipUndone"
    const val TANK_RENAMED = "tankRenamed"
    const val HABIT_RENAMED = "habitRenamed"

    val known: Set<String> = setOf(SETUP, SLIP, SLIP_UNDONE, TANK_RENAMED, HABIT_RENAMED)
}

/**
 * One line of the log. The envelope is fixed; [data] is decoded per [kind]. An unknown kind has no
 * payload and keeps its [rawLine] so a newer build's annotation is not lost on rewrite.
 */
data class Event(
    val v: Int,
    val id: String,
    val kind: String,
    val vesselId: String,
    val localDate: LocalDate,
    val seq: Long,
    val ts: Long,
    val data: EventData?,
    val rawLine: String? = null,
)

sealed interface EventData {
    data class Setup(
        val mode: Mode,
        val name: String?,
        val tanks: List<TankDef>,
    ) : EventData

    data class Slip(val tankId: Int) : EventData

    data class SlipUndone(val slipId: String) : EventData

    data class TankRenamed(val tankId: Int, val name: String) : EventData

    data class HabitRenamed(val name: String) : EventData
}
