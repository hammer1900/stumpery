package io.github.hammer1900.stumpery.record

import io.github.hammer1900.stumpery.record.TestEvents.day
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EventCodecTest {
    private val codec = EventCodec()

    private val events = listOf(
        TestEvents.setup(names = listOf("Mornings", null, "Nights")),
        TestEvents.slip("s", day(3), 0, 1),
        TestEvents.undo("u", day(4), "s", 2),
        TestEvents.rename("r", day(5), 2, "Nights", 3),
    )

    @Test
    fun `encode parse encode is byte identical`() {
        for (event in events) {
            val once = codec.encode(event)
            val decoded = codec.decodeLine(once) as DecodedLine.Known
            assertEquals(once, codec.encode(decoded.event))
        }
    }

    @Test
    fun `the envelope and payload carry no derived state`() {
        for (event in events) {
            val obj = Json.parseToJsonElement(codec.encode(event)).jsonObject
            assertEquals(
                setOf("v", "id", "kind", "vesselId", "localDate", "seq", "ts", "data"),
                obj.keys,
            )
            val text = codec.encode(event).lowercase()
            for (forbidden in listOf("rank", "title", "streak", "fill", "glow")) {
                assertFalse("$forbidden must not be encoded", text.contains("\"$forbidden\""))
            }
        }
    }

    @Test
    fun `unknown kinds are preserved verbatim`() {
        val line = "{\"v\":1,\"id\":\"n\",\"kind\":\"note\",\"vesselId\":\"vessel\"," +
            "\"localDate\":\"2026-01-02\",\"seq\":4,\"ts\":0," +
            "\"data\":{\"text\":\"kept\"},\"extra\":true}"
        val decoded = codec.decodeLine(line) as DecodedLine.Known
        assertNull(decoded.event.data)
        assertEquals(line, codec.encode(decoded.event))
        val parsed = codec.decodeLog(line + "\n") as ParsedLog.Ok
        assertEquals(line, codec.encode(parsed.events.single()))
    }

    @Test
    fun `unicode and a newline in a tank name stay one line`() {
        val name = "Mornings\nwith \"quotes\" and \uD83D\uDD25"
        val encoded = codec.encode(TestEvents.setup(names = listOf(name, "B", "C")))
        assertFalse(encoded.contains("\n"))
        val decoded = codec.decodeLine(encoded) as DecodedLine.Known
        val setup = decoded.event.data as EventData.Setup
        assertEquals(name, setup.tanks[0].name)
    }

    @Test
    fun `a BOM, CRLF and blank lines are accepted`() {
        val text = "\uFEFF" + codec.encode(events[0]) + "\r\n\r\n"
        val parsed = codec.decodeLog(text) as ParsedLog.Ok
        assertEquals(1, parsed.events.size)
    }

    @Test
    fun `a missing final newline still loads`() {
        val parsed = codec.decodeLog(codec.encode(events[1])) as ParsedLog.Ok
        assertEquals(1, parsed.events.size)
    }

    @Test
    fun `a truncated tail at any byte is discarded without a throw`() {
        val full = codec.encodeAll(events)
        val bytes = full.toByteArray(Charsets.UTF_8)
        for (cut in 0..bytes.size) {
            val parsed = codec.decodeLog(String(bytes.copyOf(cut), Charsets.UTF_8))
            assertTrue("cut $cut produced ${parsed::class.simpleName}", parsed is ParsedLog.Ok)
        }
        assertEquals(4, (codec.decodeLog(full) as ParsedLog.Ok).events.size)
    }

    @Test
    fun `a malformed middle line reports its line number`() {
        val text = codec.encode(events[0]) + "\n{not json}\n" + codec.encode(events[1]) + "\n"
        val parsed = codec.decodeLog(text)
        assertTrue(parsed is ParsedLog.Malformed)
        assertEquals(2, (parsed as ParsedLog.Malformed).lineNumber)
    }

    @Test
    fun `a future version stops the load`() {
        val future = codec.encode(events[0]).replace("\"v\":1", "\"v\":2")
        val parsed = codec.decodeLog(future + "\n")
        assertEquals(ParsedLog.Future(2), parsed)
    }

    @Test
    fun `v1 is the first schema and v0 fails closed`() {
        val older = codec.encode(events[0]).replace("\"v\":1", "\"v\":0")
        val parsed = codec.decodeLog(older + "\n")
        assertTrue(parsed is ParsedLog.Malformed)
        assertTrue((parsed as ParsedLog.Malformed).message.contains("schema"))
    }

    @Test
    fun `a date with a time is rejected`() {
        val withTime = codec.encode(events[1]).replace("2026-01-04", "2026-01-04T10:00:00")
        assertThrows(LogParseException::class.java) { codec.decodeLine(withTime) }
    }

    @Test
    fun `a missing payload and a wrong field type are rejected`() {
        val noData = """{"v":1,"id":"a","kind":"slip","vesselId":"v","localDate":"2026-01-01","seq":1,"ts":0}"""
        assertThrows(LogParseException::class.java) { codec.decodeLine(noData) }

        val wrongType = "{\"v\":1,\"id\":\"a\",\"kind\":\"slip\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":1,\"ts\":0,\"data\":{\"tankId\":\"zero\"}}"
        assertThrows(LogParseException::class.java) { codec.decodeLine(wrongType) }
    }

    @Test
    fun `the slip wall clock survives the codec`() {
        val event = TestEvents.slip("s", day(3), 0, 1, ts = 1_000_000L)
        val decoded = codec.decodeLine(codec.encode(event)) as DecodedLine.Known
        assertEquals(1_000_000L, decoded.event.ts)
        assertTrue(UndoWindow.isOpen(decoded.event.ts, 1_059_000L))
        assertFalse(UndoWindow.isOpen(decoded.event.ts, 1_060_000L))
    }

    @Test
    fun `an unknown mode is rejected`() {
        val bad = codec.encode(events[0]).replace("SPLIT", "APART")
        assertThrows(LogParseException::class.java) { codec.decodeLine(bad) }
    }
}
