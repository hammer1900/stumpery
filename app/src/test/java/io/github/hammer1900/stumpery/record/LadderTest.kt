package io.github.hammer1900.stumpery.record

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class LadderTest {
    @Test
    fun `the ladder is one ordered table`() {
        assertEquals(
            listOf("prisoner", "peasant", "freeman", "soldier", "squire", "knight", "banneret", "champion"),
            Rank.entries.map { it.title },
        )
        assertEquals(listOf(0, 3, 7, 12, 20, 30, 45, 60), Rank.entries.map { it.threshold })
    }

    @Test
    fun `rank is the highest threshold at or below the floor of the mean`() {
        assertEquals(Rank.PRISONER, Ladder.rankForMean(0.0))
        assertEquals(Rank.PRISONER, Ladder.rankForMean(2.99))
        assertEquals(Rank.PEASANT, Ladder.rankForMean(3.0))
        assertEquals(Rank.PEASANT, Ladder.rankForMean(6.99))
        assertEquals(Rank.FREEMAN, Ladder.rankForMean(7.0))
        assertEquals(Rank.SOLDIER, Ladder.rankForMean(13.3))
        assertEquals(Rank.SOLDIER, Ladder.rankForMean(19.99))
        assertEquals(Rank.SQUIRE, Ladder.rankForMean(20.0))
        assertEquals(Rank.CHAMPION, Ladder.rankForMean(60.0))
        assertEquals(Rank.CHAMPION, Ladder.rankForMean(600.0))
    }

    @Test
    fun `fill is the position inside the rung and resets on promotion`() {
        assertEquals(0.0, Ladder.fill(30.0, Rank.KNIGHT), 0.0)
        assertEquals(0.25, Ladder.fill(22.5, Rank.SQUIRE), 0.0)
        assertEquals((40.0 - 30.0) / 15.0, Ladder.fill(40.0, Rank.KNIGHT), 0.0)
        assertEquals(1.0, Ladder.fill(60.0, Rank.KNIGHT), 0.0)
        assertEquals(0.0, Ladder.fill(45.0, Rank.BANNERET), 0.0)
        assertEquals(1.0, Ladder.fill(60.0, Rank.CHAMPION), 0.0)
        assertEquals(1.0, Ladder.fill(600.0, Rank.CHAMPION), 0.0)
    }

    @Test
    fun `fill clamps outside the rung and tolerates a missing mean`() {
        assertEquals(0.0, Ladder.fill(-10.0, Rank.PRISONER), 0.0)
        assertEquals(0.0, Ladder.fill(Double.NaN, Rank.PRISONER), 0.0)
        assertEquals(0.0, Ladder.fill(Double.NEGATIVE_INFINITY, Rank.PRISONER), 0.0)
    }

    @Test
    fun `days use the local calendar and the anchor day is zero`() {
        val anchor = LocalDate.of(2026, 3, 7)
        assertEquals(0, daysBetween(anchor, anchor))
        assertEquals(1, daysBetween(anchor, anchor.plusDays(1)))
        assertEquals(2, daysBetween(anchor, anchor.plusDays(2)))
        assertEquals(0, daysBetween(anchor, anchor.minusDays(5)))
    }

    @Test
    fun `a new york spring forward does not change the day count`() {
        val before = LocalDate.of(2026, 3, 7)
        val after = LocalDate.of(2026, 3, 9)
        assertEquals(2, daysBetween(before, after))
    }

    @Test
    fun `mean is the sum over the number of tanks`() {
        assertEquals(0.0, meanOf(emptyList()), 0.0)
        assertEquals(30.0, meanOf(listOf(30)), 0.0)
        assertEquals(20.0, meanOf(listOf(30, 30, 0)), 0.0)
        assertEquals(6.666, meanOf(listOf(0, 10, 10)), 0.001)
    }
}
