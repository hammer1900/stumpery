package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AverageDaysHeldTest {
    private fun slip(days: Int, id: String = "s$days"): SlipRecord = SlipRecord(
        vesselId = "v",
        id = id,
        date = day(10),
        tankId = 0,
        tankName = "Tank 1",
        daysLost = days,
        meanBefore = 0.0,
        meanAfter = 0.0,
        rankBefore = Rank.PRISONER,
        rankAfter = Rank.PRISONER,
        alreadyDark = days == 0,
        ts = 0,
    )

    @Test
    fun `no slips has no average and no label`() {
        assertNull(averageDaysHeld(emptyList()))
        assertNull(averageDaysHeldLabel(emptyList()))
    }

    @Test
    fun `the average is the sum of lost days over every slip`() {
        val slips = listOf(slip(10, "a"), slip(4, "b"), slip(0, "c"))
        assertEquals(14.0 / 3.0, averageDaysHeld(slips)!!, 0.0001)
        assertEquals("5 days", averageDaysHeldLabel(slips))
    }

    @Test
    fun `an already dark slip counts as zero in the divisor`() {
        val slips = listOf(slip(6, "a"), slip(0, "b"))
        assertEquals(3.0, averageDaysHeld(slips)!!, 0.0)
    }

    @Test
    fun `zero reads as days and a fraction under one reads as under a day`() {
        assertEquals(0.0, averageDaysHeld(listOf(slip(0, "a")))!!, 0.0)
        assertEquals("0 days", averageDaysHeldLabel(listOf(slip(0, "a"))))
        assertEquals("under a day", averageDaysHeldLabel(listOf(slip(0, "a"), slip(1, "b"))))
        assertEquals("under a day", averageDaysHeldLabel(listOf(slip(0, "a"), slip(0, "b"), slip(1, "c"))))
    }

    @Test
    fun `whole days round half up and one day stays singular`() {
        assertEquals("1 day", averageDaysHeldLabel(listOf(slip(1, "a"))))
        assertEquals("2 days", averageDaysHeldLabel(listOf(slip(1, "a"), slip(2, "b"))))
        assertEquals("1 day", averageDaysHeldLabel(listOf(slip(1, "a"), slip(1, "b"), slip(2, "c"))))
    }

    @Test
    fun `an undone slip is not in the average`() {
        val state = Replay.deriveAll(
            listOf(
                TestEvents.setup(),
                TestEvents.slip("s", day(3), 0, 1),
                TestEvents.undo("u", day(4), "s", 2),
            ),
            day(10),
        ).single()

        assertNull(averageDaysHeld(state.slips))
    }
}
