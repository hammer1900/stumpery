package io.github.hammer1900.unhook.vessel

import io.github.hammer1900.unhook.record.Mode
import io.github.hammer1900.unhook.record.Rank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VesselGeometryTest {
    private fun view(
        days: List<Int>,
        mean: Double = days.average(),
        fill: Double = 0.5,
    ): VesselView = VesselView(
        habitName = "Mornings",
        mode = if (days.size == 1) Mode.TOGETHER else Mode.SPLIT,
        tanks = days.mapIndexed { index, value -> VesselTank(index, "Tank ${index + 1}", value) },
        mean = mean,
        rank = Rank.KNIGHT,
        fill = fill,
    )

    @Test
    fun `the same view produces the same floats`() {
        val first = computeVesselGeometry(view(listOf(30, 30, 0)))
        val second = computeVesselGeometry(view(listOf(30, 30, 0)))
        assertEquals(first.tanks.map { it.fill }, second.tanks.map { it.fill })
    }

    @Test
    fun `one, two and ten tanks all produce a complete geometry`() {
        assertEquals(1, computeVesselGeometry(view(listOf(30))).tanks.size)
        assertEquals(2, computeVesselGeometry(view(listOf(30, 20))).tanks.size)
        assertEquals(10, computeVesselGeometry(view(List(10) { 30 })).tanks.size)
    }

    @Test
    fun `the glass is measured against the 90-day top of the ladder`() {
        val geometry = computeVesselGeometry(view(listOf(30, 30, 0), mean = 20.0))
        assertEquals(listOf(1f / 3f, 1f / 3f, 0f), geometry.tanks.map { it.fill })
        assertEquals(listOf(false, false, true), geometry.tanks.map { it.isEmpty })
    }

    @Test
    fun `ninety days is full and a longer tank is capped`() {
        val geometry = computeVesselGeometry(view(listOf(60, 90), mean = 60.0))
        assertEquals(listOf(2f / 3f, 1f), geometry.tanks.map { it.fill })
    }

    @Test
    fun `a 300 day tank is full above the 90 day scale`() {
        val geometry = computeVesselGeometry(view(listOf(300, 300, 300), mean = 300.0, fill = 1.0))
        assertEquals(listOf(1f, 1f, 1f), geometry.tanks.map { it.fill })
    }

    @Test
    fun `all empty produces no NaN and a dark vessel`() {
        val geometry = computeVesselGeometry(view(listOf(0, 0, 0), mean = 0.0, fill = 0.0))
        assertTrue(geometry.tanks.all { it.isEmpty })
        assertTrue(geometry.tanks.none { it.fill.isNaN() })
        assertTrue(geometry.tanks.all { it.fill == 0f })
    }

    @Test
    fun `the tank fill is monotonic and clamped`() {
        val fills = listOf(0, 10, 30, 60, 90, 120).map { days ->
            computeVesselGeometry(view(listOf(days))).tanks.single().fill
        }
        assertEquals(fills.sorted(), fills)
        assertEquals(0f, fills.first(), 0f)
        assertEquals(1f, fills.last(), 0f)
    }

    @Test
    fun `a full day count never divides by zero`() {
        val geometry = computeVesselGeometry(view(listOf(0), mean = 0.0))
        assertFalse(geometry.tanks.single().fill.isNaN())
    }

    @Test
    fun `the accessible summary names the habit, every tank and the rank`() {
        val summary = accessibleSummary(view(listOf(30, 30, 0), mean = 20.0))
        assertTrue(summary.startsWith("Mornings."))
        assertTrue(summary.contains("Tank 1: 30 days"))
        assertTrue(summary.contains("Tank 2: 30 days"))
        assertTrue(summary.contains("Tank 3: 0 days"))
        assertTrue(summary.contains("Rank knight"))
        assertTrue(summary.contains("average 20 days"))
    }

    @Test
    fun `duplicate names get an ordinal in the text list`() {
        val view = VesselView(
            habitName = "Mornings",
            mode = Mode.SPLIT,
            tanks = listOf(
                VesselTank(0, "Morning", 3),
                VesselTank(1, "Morning", 3),
                VesselTank(2, "Night", 3),
            ),
            mean = 3.0,
            rank = Rank.PEASANT,
            fill = 0.0,
        )
        assertEquals(listOf("Morning 1", "Morning 2", "Night"), tankDisplayNames(view.tanks))
    }

    @Test
    fun `days are formatted without a pointless decimal`() {
        assertEquals("20", formatDays(20.0))
        assertEquals("6.7", formatDays(6.666))
        assertEquals("21.7", formatDays(21.666))
    }
}
