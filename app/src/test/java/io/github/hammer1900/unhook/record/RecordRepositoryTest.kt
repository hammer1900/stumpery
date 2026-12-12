package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import java.io.ByteArrayOutputStream
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RecordRepositoryTest {
    @get:Rule
    val temp = TemporaryFolder()

    private lateinit var file: File
    private lateinit var log: EventLogFile
    private var counter = 0

    private fun repository(): RecordRepository {
        file = File(temp.root, "events.jsonl")
        log = EventLogFile(file)
        counter = 0
        return RecordRepository(log) { "id-${counter++}" }
    }

    private fun RecordRepository.ready(today: java.time.LocalDate = day(30)): List<ReplayResult> =
        (load(today) as RecordLoad.Ready).vessels

    private fun RecordRepository.one(today: java.time.LocalDate = day(30)): ReplayResult =
        ready(today).single()

    @Test
    fun `setup creates a vessel with a habit name and default tank names`() {
        val repo = repository()
        val event = repo.setup(
            mode = Mode.SPLIT,
            habitName = "  Mornings  ",
            tankNames = listOf("Work", " ", null),
            date = day(0),
            today = day(0),
            ts = 0,
        )
        val state = repo.one(day(5))
        assertEquals("Mornings", state.habitName)
        assertEquals(event.vesselId, state.vesselId)
        assertEquals(listOf("Work", "Tank 2", "Tank 3"), state.tanks.map { it.name })
    }

    @Test
    fun `setup appends a vessel and never replaces the existing ones`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.TOGETHER, "Evenings", listOf(null), day(0), day(0), 0)

        val vessels = repo.ready(day(1))
        assertEquals(2, vessels.size)
        assertEquals(setOf(first.vesselId, second.vesselId), vessels.map { it.vesselId }.toSet())
        assertEquals(2, file.readLines().size)
        assertTrue(file.readText().contains("Mornings"))
        assertTrue(file.readText().contains("Evenings"))
    }

    @Test
    fun `setup rejects a future date, a blank name and an invalid tank count`() {
        val repo = repository()
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(2), day(1), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, "   ", listOf("A", "B", "C"), day(0), day(0), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, "Habit", listOf("A"), day(0), day(0), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, "Habit", List(11) { "T$it" }, day(0), day(0), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.TOGETHER, "Habit", listOf("A", "B", "C"), day(0), day(0), 0)
        }
    }

    @Test
    fun `setup accepts a past start date and anchors the days there`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(-30), day(0), 0)

        val vessel = repo.one(day(0))

        assertEquals(day(-30), vessel.setupDate)
        assertEquals(listOf(30, 30, 30), vessel.tanks.map { it.days })
    }

    @Test
    fun `two and ten tanks are accepted`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, "Two", listOf("A", "B"), day(0), day(0), 0)
        repo.setup(Mode.SPLIT, "Ten", List(10) { "T$it" }, day(0), day(0), 0)
        val vessels = repo.ready(day(0))
        assertEquals(listOf(2, 10), vessels.map { it.tanks.size })
    }

    @Test
    fun `a slip needs a vessel, follows setup, is not future and names a tank`() {
        val repo = repository()
        assertThrows(InvalidRecordException::class.java) {
            repo.slip("nope", 0, day(0), day(0), 0)
        }

        val state = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(5), day(5), 0)
        val vessel = state.vesselId
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 0, day(4), day(5), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 0, day(6), day(5), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 9, day(5), day(5), 0)
        }
    }

    @Test
    fun `together has one tank named by the habit`() {
        val repo = repository()
        val vessel = repo.setup(Mode.TOGETHER, "Solo", listOf(null), day(0), day(0), 0).vesselId
        val state = repo.one(day(1))
        assertEquals("Solo", state.tanks.single().name)
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 2, day(1), day(1), 0)
        }
        repo.slip(vessel, 0, day(1), day(1), 0)
        assertEquals(listOf(0), repo.one(day(1)).tanks.map { it.days })
        assertEquals(Rank.PRISONER, repo.one(day(1)).rank)
    }

    @Test
    fun `a double confirmed slip leaves one empty tank`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        repo.slip(vessel, 0, day(5), day(5), 0)
        repo.slip(vessel, 0, day(5), day(5), 0)
        assertEquals(0, repo.one(day(5)).tanks.first { it.id == 0 }.days)
    }

    @Test
    fun `undo is idempotent and removes the slip entirely`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val slip = repo.slip(vessel, 0, day(3), day(3), 0)
        assertTrue(repo.undo(vessel, slip.id, day(3), day(3), 0) != null)
        assertTrue(repo.one(day(3)).slips.isEmpty())
        assertNull(repo.undo(vessel, slip.id, day(3), day(3), 0))
        assertTrue(repo.one(day(3)).slips.isEmpty())
    }

    @Test
    fun `a rename never changes the rank`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val before = repo.one(day(10))
        repo.rename(vessel, 0, "Morning", day(5), day(10), 0)
        val after = repo.one(day(10))
        assertEquals("Morning", after.tanks.first { it.id == 0 }.name)
        assertEquals(before.rank, after.rank)
        assertEquals(before.tanks.map { it.days }, after.tanks.map { it.days })
        assertThrows(InvalidRecordException::class.java) {
            repo.rename(vessel, 9, "Nope", day(5), day(10), 0)
        }
    }

    @Test
    fun `delete everything leaves an empty log and the next load is setup`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        repo.slip(vessel, 0, day(1), day(1), 0)
        repo.deleteAll()
        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(2)))
    }

    @Test
    fun `a future schema is read only and delete still works`() {
        val repo = repository()
        val future = "{\"v\":3,\"id\":\"x\",\"kind\":\"slip\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"tankId\":0}}\n"
        file.writeText(future)
        val before = file.readBytes()

        assertEquals(RecordLoad.ReadOnly(3), repo.load(day(1)))
        assertThrows(ReadOnlyLogException::class.java) {
            repo.slip("v", 0, day(1), day(1), 0)
        }
        assertArrayEquals(before, file.readBytes())

        repo.deleteAll()
        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(1)))
    }

    @Test
    fun `export copies every vessel's bytes`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, "One", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.setup(Mode.TOGETHER, "Two", listOf(null), day(0), day(0), 0)
        val expected = file.readBytes()
        val output = ByteArrayOutputStream()
        repo.exportTo(output)
        assertArrayEquals(expected, output.toByteArray())
    }

    @Test
    fun `a log without setup or with a duplicated setup fails closed`() {
        val repo = repository()
        log.save(listOf(TestEvents.slip("a", day(1), 0, 1)))
        assertTrue(repo.load(day(2)) is RecordLoad.Corrupt)

        log.save(
            listOf(
                TestEvents.setup(id = "setup1", vesselId = "v1"),
                TestEvents.setup(id = "setup2", vesselId = "v1", seq = 1),
            ),
        )
        assertTrue(repo.load(day(2)) is RecordLoad.Corrupt)
    }

    @Test
    fun `an unknown-only file is corrupt and not a fresh setup`() {
        val repo = repository()
        val unknown = "{\"v\":2,\"id\":\"n\",\"kind\":\"note\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"text\":\"kept\"}}\n"
        file.writeText(unknown)
        assertTrue(repo.load(day(1)) is RecordLoad.Corrupt)
    }

    @Test
    fun `a malformed middle line reports its line number`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        repo.slip(vessel, 0, day(1), day(1), 0)
        val lines = file.readLines()
        file.writeText(lines.first() + "\n{not json}\n" + lines.drop(1).joinToString("\n") + "\n")
        val load = repo.load(day(1))
        assertTrue(load is RecordLoad.Corrupt)
        assertEquals(2, (load as RecordLoad.Corrupt).lineNumber)
    }

    @Test
    fun `deleteVessel removes one vessel and leaves the other untouched`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(first.vesselId, 0, day(1), day(1), 0)

        repo.deleteVessel(first.vesselId)

        val vessels = repo.ready(day(2))
        assertEquals(listOf(second.vesselId), vessels.map { it.vesselId })
        assertEquals(1, file.readLines().size)
        assertFalse(file.readText().contains("Mornings"))
        assertTrue(file.readText().contains("Evenings"))
    }

    @Test
    fun `deleting the last vessel empties the file and returns to setup`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Only", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(vessel.vesselId, 0, day(1), day(1), 1234)

        repo.deleteVessel(vessel.vesselId)

        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(2)))
        assertFalse(file.readText().contains("slipUndone"))
    }

    @Test
    fun `deleteVessel refuses a read-only future log without moving bytes`() {
        val repo = repository()
        val future = "{\"v\":3,\"id\":\"x\",\"kind\":\"slip\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"tankId\":0}}\n"
        file.writeText(future)
        val before = file.readBytes()

        assertThrows(ReadOnlyLogException::class.java) { repo.deleteVessel("v") }
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun `deleteVessel refuses a corrupt log without moving bytes`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(vessel.vesselId, 0, day(1), day(1), 0)
        val lines = file.readLines()
        file.writeText(lines.first() + "\n{not json}\n" + lines.drop(1).joinToString("\n") + "\n")
        val before = file.readBytes()

        assertThrows(CorruptLogException::class.java) { repo.deleteVessel(vessel.vesselId) }
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun `deleteVessel refuses an id with no setup without moving bytes`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0)
        val before = file.readBytes()

        assertThrows(InvalidRecordException::class.java) { repo.deleteVessel("does-not-exist") }
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun `deleteVessel keeps unknown survivor lines byte for byte`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        val raw = "{\"v\":2,\"id\":\"keep\",\"kind\":\"note\",\"vesselId\":\"${second.vesselId}\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":99,\"ts\":0,\"data\":{\"text\":\"kept\"}}"
        file.appendText(raw + "\n")

        repo.deleteVessel(first.vesselId)

        assertTrue(file.readText().contains(raw))
        assertTrue(repo.load(day(1)) is RecordLoad.Ready)
    }

    @Test
    fun `deleteVessel drops a truncated tail while keeping the complete prefix`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        file.appendText("{\"v\":2,\"id\":\"partial\"")

        repo.deleteVessel(first.vesselId)

        assertFalse(file.readText().contains("{\"v\":2,\"id\":\"partial\""))
        assertEquals(listOf(second.vesselId), repo.ready(day(1)).map { it.vesselId })
    }

    @Test
    fun `a new setup after deleting the newest vessel gets a unique seq`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.deleteVessel(second.vesselId)

        val third = repo.setup(Mode.SPLIT, "Nights", listOf("A", "B", "C"), day(0), day(0), 0)

        assertEquals(1L, third.seq)
        assertEquals(listOf(first.vesselId, third.vesselId), repo.ready(day(1)).map { it.vesselId })
    }

    @Test
    fun `deleting one vessel keeps a backdated survivor's days`() {
        val repo = repository()
        val old = repo.setup(Mode.SPLIT, "Old", listOf("A", "B", "C"), day(-100), day(0), 0)
        val recent = repo.setup(Mode.SPLIT, "Recent", listOf("A", "B", "C"), day(0), day(0), 0)

        repo.deleteVessel(recent.vesselId)

        val survivor = repo.ready(day(0)).single()
        assertEquals(old.vesselId, survivor.vesselId)
        assertEquals(listOf(100, 100, 100), survivor.tanks.map { it.days })
        assertEquals(Rank.CHAMPION, survivor.rank)
    }

    @Test
    fun `deleting a vessel upgrades known v1 survivor lines and keeps an unknown one`() {
        val repo = repository()
        val modern = repo.setup(Mode.SPLIT, "Modern", listOf("A", "B", "C"), day(0), day(0), 0)
        val v1Setup = "{\"v\":1,\"id\":\"old-setup\",\"kind\":\"setup\"," +
            "\"vesselId\":\"legacy\",\"localDate\":\"2026-01-01\",\"seq\":1,\"ts\":0," +
            "\"data\":{\"mode\":\"SPLIT\",\"tanks\":[{\"id\":0,\"name\":\"A\"}," +
            "{\"id\":1},{\"id\":2}]}}"
        val v1Slip = "{\"v\":1,\"id\":\"old-slip\",\"kind\":\"slip\"," +
            "\"vesselId\":\"legacy\",\"localDate\":\"2026-01-11\",\"seq\":2,\"ts\":0," +
            "\"data\":{\"tankId\":0}}"
        val v1Note = "{\"v\":1,\"id\":\"old-note\",\"kind\":\"note\"," +
            "\"vesselId\":\"legacy\",\"localDate\":\"2026-01-12\",\"seq\":3,\"ts\":0," +
            "\"data\":{\"text\":\"kept\"}}"
        file.appendText(v1Setup + "\n" + v1Slip + "\n" + v1Note + "\n")

        repo.deleteVessel(modern.vesselId)

        val text = file.readText()
        assertTrue(text.contains("\"id\":\"old-setup\",\"kind\":\"setup\",\"vesselId\":\"legacy\","))
        assertTrue(text.contains("\"v\":2"))
        assertTrue(text.contains(v1Note))
        assertEquals(listOf("legacy"), repo.ready(day(20)).map { it.vesselId })
    }

    @Test
    fun `an unknown line survives a normal append byte for byte`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0)
        val unknown = "{\"v\":2,\"id\":\"future\",\"kind\":\"note\",\"vesselId\":\"" +
            vessel.vesselId + "\",\"localDate\":\"2026-01-02\",\"seq\":9,\"ts\":0," +
            "\"data\":{\"text\":\"kept\"}}"
        file.appendText(unknown + "\n")

        repo.slip(vessel.vesselId, 0, day(1), day(1), 0)

        assertTrue(file.readText().contains(unknown))
        assertEquals(1, repo.one(day(2)).slips.size)
    }

    @Test
    fun `a habit rename appends one event and moves nothing`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val before = repo.one(day(10))
        val events = repo.renameVessel(vessel, "Evenings", emptyMap(), day(5), day(10), 0)

        assertEquals(1, events.size)
        assertEquals(EventKinds.HABIT_RENAMED, events.single().kind)
        val after = repo.one(day(10))
        assertEquals("Evenings", after.habitName)
        assertEquals(before.rank, after.rank)
        assertEquals(before.tanks.map { it.days }, after.tanks.map { it.days })
    }

    @Test
    fun `a rename with no change appends nothing`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val before = file.length()

        assertTrue(repo.renameVessel(vessel, "Mornings", mapOf(0 to "A"), day(5), day(10), 0).isEmpty())
        assertEquals(before, file.length())
    }

    @Test
    fun `renaming the habit and a tank in one save keeps seq order`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0).vesselId

        val events = repo.renameVessel(vessel, "Evenings", mapOf(1 to "Nights"), day(5), day(10), 0)

        assertEquals(
            listOf(EventKinds.HABIT_RENAMED, EventKinds.TANK_RENAMED),
            events.map { it.kind },
        )
        assertEquals(listOf(1L, 2L), events.map { it.seq })
        val after = repo.one(day(10))
        assertEquals("Evenings", after.habitName)
        assertEquals(listOf("A", "Nights", "C"), after.tanks.map { it.name })
    }

    @Test
    fun `a blank tank rename falls back to the default and still loads`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0).vesselId

        repo.rename(vessel, 1, "   ", day(5), day(10), 0)

        val after = repo.one(day(10))
        assertEquals("Tank 2", after.tanks.first { it.id == 1 }.name)
    }

    @Test
    fun `a habit rename on a read-only log is refused before bytes move`() {
        val repo = repository()
        val future = "{\"v\":3,\"id\":\"x\",\"kind\":\"slip\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"tankId\":0}}\n"
        file.writeText(future)
        val before = file.readBytes()

        assertThrows(ReadOnlyLogException::class.java) {
            repo.renameVessel("v", "Evenings", emptyMap(), day(1), day(1), 0)
        }
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun `deleteVessel keeps a survivor's habit rename`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.renameVessel(second.vesselId, "Nights", emptyMap(), day(1), day(2), 0)

        repo.deleteVessel(first.vesselId)

        assertEquals(listOf("Nights"), repo.ready(day(3)).map { it.habitName })
    }

    @Test
    fun `deleting the last vessel with an orphan unknown line empties the file`() {
        val repo = repository()
        val only = repo.setup(Mode.SPLIT, "Only", listOf("A", "B", "C"), day(0), day(0), 0)
        val raw = "{\"v\":2,\"id\":\"orphan\",\"kind\":\"note\",\"vesselId\":\"other\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":99,\"ts\":0,\"data\":{\"text\":\"kept\"}}"
        file.appendText(raw + "\n")

        repo.deleteVessel(only.vesselId)

        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(1)))
    }

}
