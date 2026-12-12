package io.github.hammer1900.unhook.record

/** What a slip would do, computed before it is written. Nothing here is stored. */
data class SlipPreview(
    val tankName: String,
    val daysHeld: Int,
    val rankBefore: Rank,
    val rankAfter: Rank,
    val alreadyDark: Boolean,
)

/**
 * The outcome of emptying [tankId] at this moment: the tank's run, the rank now and the rank
 * after. A dark tank changes nothing, which the dialog says plainly instead of hedging.
 */
fun previewSlip(state: ReplayResult, tankId: Int): SlipPreview {
    val tank = state.tanks.first { it.id == tankId }
    val meanAfter = (state.tanks.sumOf { it.days } - tank.days).toDouble() / state.tanks.size
    return SlipPreview(
        tankName = tank.displayName(state.tanks),
        daysHeld = tank.days,
        rankBefore = state.rank,
        rankAfter = Ladder.rankForMean(meanAfter),
        alreadyDark = tank.days == 0,
    )
}
