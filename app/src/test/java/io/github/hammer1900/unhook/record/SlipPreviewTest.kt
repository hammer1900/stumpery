package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import io.github.hammer1900.unhook.record.TestEvents.replay
import io.github.hammer1900.unhook.record.TestEvents.setup
import io.github.hammer1900.unhook.record.TestEvents.slip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlipPreviewTest {
    @Test
    fun `emptying one of three equal tanks is one rank down`() {
        val state = replay(listOf(setup()), day(30))
        val preview = previewSlip(state, tankId = 0)

        assertEquals("A", preview.tankName)
        assertEquals(30, preview.daysHeld)
        assertFalse(preview.alreadyDark)
        assertEquals(Rank.KNIGHT, preview.rankBefore)
        assertEquals(Rank.SQUIRE, preview.rankAfter)
    }

    @Test
    fun `a dark tank changes nothing and says so`() {
        val state = replay(listOf(setup(), slip("s", day(0), 0, 1)), day(0))
        val preview = previewSlip(state, tankId = 0)

        assertTrue(preview.alreadyDark)
        assertEquals(0, preview.daysHeld)
        assertEquals(preview.rankBefore, preview.rankAfter)
    }

    @Test
    fun `together is the cliff`() {
        val state = replay(
            listOf(setup(mode = Mode.TOGETHER, names = listOf(null))),
            day(30),
        )
        val preview = previewSlip(state, tankId = 0)

        assertEquals(Rank.KNIGHT, preview.rankBefore)
        assertEquals(Rank.PRISONER, preview.rankAfter)
    }

    @Test
    fun `an uneven tank previews the actual mean`() {
        val state = replay(
            listOf(setup(), slip("b", day(20), 1, 1), slip("c", day(20), 2, 2)),
            day(30),
        )
        // 30 / 10 / 10 at day 30, emptying the 30: 0 / 10 / 10.
        val preview = previewSlip(state, tankId = 0)

        assertEquals(30, preview.daysHeld)
        assertEquals(Rank.SOLDIER, preview.rankBefore)
        assertEquals(Rank.PEASANT, preview.rankAfter)
    }
}
