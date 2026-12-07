package io.github.hammer1900.unhook.record

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.floor

/** How the components are held: one tank or 2–10. Immutable once the vessel is created. */
enum class Mode {
    TOGETHER,
    SPLIT,
    ;

    val minTanks: Int
        get() = if (this == TOGETHER) 1 else 2

    val maxTanks: Int
        get() = if (this == TOGETHER) 1 else MAX_SPLIT_TANKS

    val defaultTanks: Int
        get() = if (this == TOGETHER) 1 else 3

    fun accepts(tankCount: Int): Boolean = tankCount in minTanks..maxTanks

    companion object {
        const val MAX_SPLIT_TANKS = 10
    }
}

/**
 * The ladder is this one table. The rank formula and the vessel read it; neither hard-codes a
 * threshold. Names and the top rungs are provisional.
 */
enum class Rank(val title: String, val threshold: Int) {
    PRISONER("prisoner", 0),
    PEASANT("peasant", 3),
    FREEMAN("freeman", 7),
    SOLDIER("soldier", 12),
    SQUIRE("squire", 20),
    KNIGHT("knight", 30),
    BANNERET("banneret", 45),
    CHAMPION("champion", 90),
    ;

    val next: Rank?
        get() = entries.getOrNull(ordinal + 1)
}

object Ladder {
    val rungs: List<Rank> = Rank.entries

    /** The top of the ladder: the threshold at which the last rung begins. */
    val topDays: Int get() = Rank.CHAMPION.threshold

    /** The highest rung whose threshold is at or below the day count. */
    fun rankForDays(days: Int): Rank = rungs.last { it.threshold <= days.coerceAtLeast(0) }

    /**
     * The highest rung whose threshold is at or below `floor(mean)`. With integer thresholds the
     * floor does not change the rank; it is kept so there is one obvious formula.
     */
    fun rankForMean(mean: Double): Rank =
        if (mean.isNaN()) Rank.PRISONER else rankForDays(floor(mean).toInt())

    /**
     * Fill within the current rung, clamped to 0..1. Champion has no next rung: its fill is 1.
     * A promotion resets the new rung to 0.
     */
    fun fill(mean: Double, rank: Rank): Double {
        val next = rank.next
        return when {
            next == null -> 1.0
            mean.isNaN() -> 0.0
            else -> {
                val span = (next.threshold - rank.threshold).toDouble()
                ((mean - rank.threshold) / span).coerceIn(0.0, 1.0)
            }
        }
    }
}

/** Calendar days from [anchor] to [date]. The anchor day is 0; the next day is 1. Clamped at 0. */
fun daysBetween(anchor: LocalDate, date: LocalDate): Int =
    ChronoUnit.DAYS.between(anchor, date)
        .coerceIn(0L, Int.MAX_VALUE.toLong())
        .toInt()

fun meanOf(days: List<Int>): Double =
    if (days.isEmpty()) 0.0 else days.sum().toDouble() / days.size

fun defaultTankName(id: Int): String = "Tank ${id + 1}"

fun resolveTankName(name: String?, id: Int): String =
    name?.trim()?.takeIf { it.isNotEmpty() } ?: defaultTankName(id)

/** A tank as the setup wrote it: the id is permanent, the name is optional. */
data class TankDef(val id: Int, val name: String?)

/** A tank as it stands today. Days are derived from the anchor, never stored. */
data class TankState(val id: Int, val name: String, val days: Int) {
    val isDark: Boolean get() = days == 0

    /** Duplicate names are shown with the tank's ordinal, so the list stays readable. */
    fun displayName(all: List<TankState>): String =
        if (all.count { it.name == name } > 1) "$name ${id + 1}" else name
}
