package io.github.hammer1900.stumpery.record

import io.github.hammer1900.stumpery.record.TestEvents.day
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.time.LocalDate
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EventLogFileTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val codec = EventCodec()
    private val events = listOf(
        TestEvents.setup(name = "Habit"),
        TestEvents.slip("s", day(3), 0, 1),
        TestEvents.slip("t", day(4), 1, 2),
        TestEvents.rename("r", day(5), 2, "Nights", 3),
        TestEvents.undo("u", day(6), "s", 4),
    )

    private fun file(): File = File(temp.root, "events.jsonl")

    @Test
    fun `a truncated tail at any byte offset loads the complete prefix`() {
        val bytes = codec.encodeAll(events).toByteArray(Charsets.UTF_8)
        val target = file()
        val log = EventLogFile(target)

        for (cut in 0..bytes.size) {
            target.writeBytes(bytes.copyOf(cut))
            val loaded = log.load()
            assertTrue("cut $cut failed", loaded is LogLoad.Loaded)
        }

        target.writeBytes(bytes)
        assertEquals(events.size, (log.load() as LogLoad.Loaded).events.size)
    }

    @Test
    fun `a malformed middle line fails with its line number`() {
        val target = file()
        target.writeText(
            codec.encode(events[0]) + "\n{not json}\n" + codec.encode(events[1]) + "\n",
        )
        val loaded = EventLogFile(target).load()
        assertTrue(loaded is LogLoad.Corrupt)
        assertEquals(2, (loaded as LogLoad.Corrupt).lineNumber)
    }

    @Test
    fun `a write failure leaves the old file and removes the temp`() {
        val target = file()
        EventLogFile(target).save(listOf(events[0]))
        val before = target.readBytes()

        val broken = EventLogFile(target, openOutput = { throw IOException("disk full") })
        assertThrows(IOException::class.java) { broken.save(events) }

        assertArrayEquals(before, target.readBytes())
        assertEquals(listOf("events.jsonl"), temp.root.list()!!.sorted())
    }

    @Test
    fun `a move failure leaves the old file and removes the temp`() {
        val target = file()
        EventLogFile(target).save(listOf(events[0]))
        val before = target.readBytes()

        val broken = EventLogFile(
            target,
            moveFile = { _, _ -> throw IOException("atomic move unsupported") },
        )
        assertThrows(IOException::class.java) { broken.save(events) }

        assertArrayEquals(before, target.readBytes())
        assertEquals(listOf("events.jsonl"), temp.root.list()!!.sorted())
    }

    @Test
    fun `an unknown kind is preserved byte for byte on rewrite`() {
        val target = file()
        val setup = codec.encode(events[0])
        val unknown =
            "{\"v\":2,\"id\":\"n\",\"kind\":\"note\",\"vesselId\":\"vessel\"," +
                "\"localDate\":\"2026-01-02\",\"seq\":9,\"ts\":0,\"data\":{\"text\":\"kept\"}}"
        target.writeText("$setup\n$unknown\n")

        val log = EventLogFile(target)
        val loaded = log.load() as LogLoad.Loaded
        log.save(loaded.events)

        assertEquals("$setup\n$unknown\n", target.readText())
    }

    @Test
    fun `an empty file and an absent file both load empty`() {
        val target = file()
        val log = EventLogFile(target)
        assertEquals(LogLoad.Loaded(emptyList()), log.load())

        log.save(emptyList())
        assertTrue(target.exists())
        assertEquals(0L, target.length())
        assertEquals(LogLoad.Loaded(emptyList()), log.load())
    }

    @Test
    fun `a missing final newline is repaired on the next save`() {
        val target = file()
        target.writeText(codec.encode(events[0]))
        val log = EventLogFile(target)
        val loaded = log.load() as LogLoad.Loaded
        assertEquals(1, loaded.events.size)

        log.save(loaded.events)
        assertTrue(target.readText().endsWith("\n"))
    }

    @Test
    fun `copyTo copies a future log without parsing it`() {
        val target = file()
        val future =
            "{\"v\":3,\"id\":\"x\",\"kind\":\"slip\",\"vesselId\":\"v\"," +
                "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"tankId\":0}}\n"
        target.writeText(future)

        val log = EventLogFile(target)
        assertEquals(LogLoad.ReadOnly(3), log.load())
        val output = ByteArrayOutputStream()
        log.copyTo(output)
        assertEquals(future, output.toString(Charsets.UTF_8.name()))
    }

    @Test
    fun `the v1 golden fixture loads, migrates and re-derives`() {
        val target = file()
        val text = requireNotNull(
            javaClass.classLoader?.getResource("fixtures/v1-events.jsonl"),
        ).readText()
        target.writeText(text)

        val log = EventLogFile(target)
        val loaded = log.load() as LogLoad.Loaded
        assertEquals(6, loaded.events.size)
        val setup = loaded.events.first { it.kind == EventKinds.SETUP }.data as EventData.Setup
        assertEquals("Vessel", setup.name)
        assertTrue(loaded.events.filter { it.data != null }.all { it.v == 2 })
        val note = loaded.events.first { it.data == null }
        assertEquals(1, note.v)

        val state = Replay.deriveAll(loaded.events, LocalDate.of(2026, 1, 31)).single()
        assertEquals(listOf(20, 30, 30), state.tanks.map { it.days })
        assertEquals(listOf("Mornings", "Evenings", "Nights"), state.tanks.map { it.name })
        assertEquals(Rank.SQUIRE, state.rank)
        assertEquals(0.667, state.fill, 0.001)
        assertEquals(1, state.slips.size)
        assertEquals(10, state.slips.single().daysLost)

        log.save(loaded.events)
        val saved = target.readText()
        assertEquals(6, saved.lines().count { it.isNotBlank() })
        val setupLine = saved.lines().first { it.contains("\"kind\":\"setup\"") }
        assertTrue(setupLine.contains("\"v\":2"))
        assertTrue(setupLine.contains("\"name\":\"Vessel\""))
        val noteLine = saved.lines().first { it.contains("\"kind\":\"note\"") }
        assertTrue(noteLine.contains("\"v\":1"))
    }
}
