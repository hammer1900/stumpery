package io.github.hammer1900.stumpery.vessel

import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.record.Rank
import io.github.hammer1900.stumpery.record.ReplayResult
import java.util.Locale

/** A tank as the vessel draws it: a name, an age in days, and nothing mutable. */
data class VesselTank(val id: Int, val name: String, val days: Int)

/** The pure input to the vessel drawing. Compose only turns this into pixels. */
data class VesselView(
    val habitName: String,
    val mode: Mode,
    val tanks: List<VesselTank>,
    val mean: Double,
    val rank: Rank,
    val fill: Double,
)

data class TankGeometry(
    val id: Int,
    val days: Int,
    val fill: Float,
    val isEmpty: Boolean,
)

/**
 * The vessel at one height. The drawing scales tanks against the fullest; the label is
 * presentation and comes from the view, not from here. Layout (rows, widths) is the UI's job.
 */
data class VesselGeometry(
    val tanks: List<TankGeometry>,
    val average: Float,
    val glow: Float,
    val rank: Rank,
    val mean: Double,
    val maxDays: Int,
)

/** The glass is measured against the top of the ladder: 60 days is full. */
const val VESSEL_SCALE_DAYS = 60

fun computeVesselGeometry(view: VesselView): VesselGeometry {
    val scale = VESSEL_SCALE_DAYS.toFloat()
    val tanks = view.tanks.map { tank ->
        TankGeometry(
            id = tank.id,
            days = tank.days,
            fill = (tank.days.toFloat() / scale).coerceIn(0f, 1f),
            isEmpty = tank.days == 0,
        )
    }
    return VesselGeometry(
        tanks = tanks,
        average = (view.mean / scale).coerceIn(0.0, 1.0).toFloat(),
        glow = view.fill.coerceIn(0.0, 1.0).toFloat(),
        rank = view.rank,
        mean = view.mean,
        maxDays = VESSEL_SCALE_DAYS,
    )
}

fun ReplayResult.toVesselView(): VesselView = VesselView(
    habitName = habitName,
    mode = mode,
    tanks = tanks.map { VesselTank(it.id, it.name, it.days) },
    mean = mean,
    rank = rank,
    fill = fill,
)

/** Duplicate names are shown with the tank's ordinal, matching the record layer. */
fun tankDisplayNames(tanks: List<VesselTank>): List<String> = tanks.map { tank ->
    if (tanks.count { it.name == tank.name } > 1) "${tank.name} ${tank.id + 1}" else tank.name
}

/** The text a screen reader gets instead of the drawing. No advice, only the facts. */
fun accessibleSummary(view: VesselView): String {
    val names = tankDisplayNames(view.tanks)
    val tanks = view.tanks.mapIndexed { index, tank ->
        "${names[index]}: ${tank.days} ${if (tank.days == 1) "day" else "days"}"
    }
    return "${view.habitName}. ${tanks.joinToString(". ")}. " +
        "Rank ${view.rank.title}, average ${formatDays(view.mean)} days."
}

fun formatDays(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(Locale.ROOT, "%.1f", rounded)
    }
}
