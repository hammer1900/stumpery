package io.github.hammer1900.stumpery.record

import io.github.hammer1900.stumpery.record.TestEvents.day
import java.io.ByteArrayOutputStream
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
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
}
