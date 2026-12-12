package io.github.hammer1900.unhook.record

import kotlin.math.roundToInt

/**
 * The average run: the days each tank held when a slip emptied it, summed and divided by the slip
 * count. A slip on an already-dark tank contributes 0; an undone slip never reaches the derived
 * list. Null when the vessel has no slips.
 */
fun averageDaysHeld(slips: List<SlipRecord>): Double? =
    if (slips.isEmpty()) null else slips.sumOf { it.daysLost }.toDouble() / slips.size

/**
 * The line under the average. Zero reads as days, a positive fraction below one reads as
 * "under a day", and the rest rounds half up. Null when there is nothing to show.
 */
fun averageDaysHeldLabel(slips: List<SlipRecord>): String? {
    val average = averageDaysHeld(slips) ?: return null
    val rounded = average.roundToInt()
    return when {
        average == 0.0 -> "0 days"
        average < 1.0 -> "under a day"
        rounded == 1 -> "1 day"
        else -> "$rounded days"
    }
}
