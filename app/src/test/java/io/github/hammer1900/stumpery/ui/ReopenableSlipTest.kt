package io.github.hammer1900.stumpery.ui

import io.github.hammer1900.stumpery.record.Mode
import io.github.hammer1900.stumpery.record.Rank
import io.github.hammer1900.stumpery.record.ReplayResult
import io.github.hammer1900.stumpery.record.SlipRecord
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** An already-dark slip is logged but never reopens a fall after process death. */
class ReopenableSlipTest {
    private val now = 1_000_000L

    @Test
    fun `only an open non-dark slip reopens`() {
        val dark = slip("dark", now - 1, alreadyDark = true)
        val old = slip("old", now - 60_001, alreadyDark = false)
        assertNull(latestReopenableSlip(listOf(state("a", listOf(dark))), now))
        assertNull(latestReopenableSlip(listOf(state("a", listOf(old))), now))

        val normal = slip("normal", now - 2, alreadyDark = false)
        assertEquals(
            "normal",
            latestReopenableSlip(listOf(state("a", listOf(dark, normal))), now)?.second?.id,
        )

        val newer = slip("newer", now - 1, alreadyDark = false)
        val latest = latestReopenableSlip(
            listOf(state("a", listOf(normal)), state("b", listOf(newer))),
            now,
        )
        assertEquals("newer", latest?.second?.id)
        assertEquals("b", latest?.first?.vesselId)
    }

    private fun state(id: String, slips: List<SlipRecord>) = ReplayResult(
        vesselId = id,
        habitName = "Mornings",
        mode = Mode.SPLIT,
        setupDate = LocalDate.of(2026, 1, 1),
        today = LocalDate.of(2026, 12, 6),
        tanks = emptyList(),
        mean = 0.0,
        rank = Rank.PRISONER,
        fill = 0.0,
        slips = slips,
        lastEventSeq = 1,
    )

    private fun slip(id: String, ts: Long, alreadyDark: Boolean) = SlipRecord(
        vesselId = "a",
        id = id,
        date = LocalDate.of(2026, 12, 6),
        tankId = 0,
        tankName = "Tank 1",
        daysLost = 0,
        meanBefore = 0.0,
        meanAfter = 0.0,
        rankBefore = Rank.PRISONER,
        rankAfter = Rank.PRISONER,
        alreadyDark = alreadyDark,
        ts = ts,
    )
}
