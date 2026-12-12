package io.github.hammer1900.unhook.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DayLabelSizeTest {
    @Test
    fun `a short count keeps the ceiling`() {
        assertEquals(18f, dayLabelSize(digits = 3, cell = 92f, fontScale = 1f), 0.001f)
        assertEquals(18f, dayLabelSize(digits = 4, cell = 92f, fontScale = 1f), 0.001f)
    }

    @Test
    fun `a six digit count shrinks until it fits its cell`() {
        val size = dayLabelSize(digits = 6, cell = 56f, fontScale = 1f)
        assertTrue("size $size", size < 18f)
        assertTrue("still too wide", 6 * size * 0.55f <= 56.01f)
    }

    @Test
    fun `the floor holds when the cell is narrow`() {
        assertEquals(7f, dayLabelSize(digits = 6, cell = 20f, fontScale = 1f), 0.001f)
        assertEquals(8f, dayLabelSize(digits = 5, cell = 44f, fontScale = 2f), 0.001f)
        assertEquals(
            48f / (6f * 0.55f * 2f),
            dayLabelSize(digits = 6, cell = 48f, fontScale = 2f),
            0.001f,
        )
    }

    @Test
    fun `a normal font scale is honoured exactly`() {
        assertEquals(16f, dayLabelSize(digits = 5, cell = 44f, fontScale = 1f), 0.001f)
    }
}
