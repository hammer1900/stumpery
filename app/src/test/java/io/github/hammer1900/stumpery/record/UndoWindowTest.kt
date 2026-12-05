package io.github.hammer1900.stumpery.record

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UndoWindowTest {
    private val slipTs = 1_000_000L

    @Test
    fun `the window is open at fifty nine seconds`() {
        assertTrue(UndoWindow.isOpen(slipTs, slipTs + 59_000L))
        assertTrue(UndoWindow.isOpen(slipTs, slipTs + 59_999L))
    }

    @Test
    fun `the window is closed at sixty and sixty one seconds`() {
        assertFalse(UndoWindow.isOpen(slipTs, slipTs + 60_000L))
        assertFalse(UndoWindow.isOpen(slipTs, slipTs + 61_000L))
    }

    @Test
    fun `a backward clock reopens the window`() {
        assertTrue(UndoWindow.isOpen(slipTs, slipTs - 5_000L))
    }
}
