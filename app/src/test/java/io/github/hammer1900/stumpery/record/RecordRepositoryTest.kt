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

    private fun RecordRepository.ready(today: java.time.LocalDate = day(30)): ReplayResult =
        (load(today) as RecordLoad.Ready).state

    @Test
    fun `setup is once and names are optional`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, listOf("Mornings", " ", null), day(0), day(0), 0)
        val state = repo.ready(day(5))
        assertEquals(Mode.SPLIT, state.mode)
        assertEquals(listOf("Mornings", "Tank 2", "Tank 3"), state.tanks.map { it.name })
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.TOGETHER, listOf("A"), day(0), day(0), 0)
        }
    }

    @Test
    fun `setup rejects a future date and the wrong number of tanks`() {
        val repo = repository()
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, listOf("A", "B", "C"), day(2), day(1), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, listOf("A", "B"), day(0), day(0), 0)
        }
    }

    @Test
    fun `a slip must follow setup and cannot be in the future`() {
        val repo = repository()
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(0, day(0), day(0), 0)
        }

        repo.setup(Mode.SPLIT, listOf("A", "B", "C"), day(5), day(5), 0)
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(0, day(4), day(5), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(0, day(6), day(5), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(9, day(5), day(5), 0)
        }
    }

    @Test
    fun `together has only tank zero`() {
        val repo = repository()
        repo.setup(Mode.TOGETHER, listOf("A"), day(0), day(0), 0)
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(2, day(1), day(1), 0)
        }
        repo.slip(0, day(1), day(1), 0)
        assertEquals(listOf(0), repo.ready(day(1)).tanks.map { it.days })
        assertEquals(Rank.PRISONER, repo.ready(day(1)).rank)
    }

    @Test
    fun `a double confirmed slip leaves one empty tank`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(0, day(5), day(5), 0)
        repo.slip(0, day(5), day(5), 0)
        assertEquals(0, repo.ready(day(5)).tanks.first { it.id == 0 }.days)
    }

    @Test
    fun `undo is idempotent and removes the slip entirely`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, listOf("A", "B", "C"), day(0), day(0), 0)
        val slip = repo.slip(0, day(3), day(3), 0)
        val undo = repo.undo(slip.id, day(3), day(3), 0)
        assertTrue(undo != null)
        assertTrue(repo.ready(day(3)).slips.isEmpty())
        assertNull(repo.undo(slip.id, day(3), day(3), 0))
        assertTrue(repo.ready(day(3)).slips.isEmpty())
    }

    @Test
    fun `a rename never changes the rank`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, listOf("A", "B", "C"), day(0), day(0), 0)
        val before = repo.ready(day(10))
        repo.rename(0, "Morning", day(5), day(10), 0)
        val after = repo.ready(day(10))
        assertEquals("Morning", after.tanks.first { it.id == 0 }.name)
        assertEquals(before.rank, after.rank)
        assertEquals(before.tanks.map { it.days }, after.tanks.map { it.days })
        assertThrows(InvalidRecordException::class.java) {
            repo.rename(9, "Nope", day(5), day(10), 0)
        }
    }

    @Test
    fun `delete everything leaves an empty log and the next load is setup`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(0, day(1), day(1), 0)
        repo.deleteAll()
        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(2)))
    }

    @Test
    fun `a future schema is read only and delete still works`() {
        val repo = repository()
        val future = """
            {"v":2,"id":"x","kind":"slip","vesselId":"v","localDate":"2026-01-01","seq":0,"ts":0,"data":{"tankId":0}}
        """.trimIndent() + "\n"
        file.writeText(future)
        val bytesBefore = file.readBytes()

        assertEquals(RecordLoad.ReadOnly(2), repo.load(day(1)))
        assertThrows(ReadOnlyLogException::class.java) {
            repo.slip(0, day(1), day(1), 0)
        }
        assertArrayEquals(bytesBefore, file.readBytes())

        repo.deleteAll()
        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(1)))
    }

    @Test
    fun `export copies the file bytes`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(0, day(3), day(3), 0)
        val expected = file.readBytes()
        val output = ByteArrayOutputStream()
        repo.exportTo(output)
        assertArrayEquals(expected, output.toByteArray())
    }

    @Test
    fun `a log without setup fails closed`() {
        val repo = repository()
        log.save(listOf(TestEvents.slip("a", day(1), 0, 1)))
        assertTrue(repo.load(day(2)) is RecordLoad.Corrupt)
    }

    @Test
    fun `a malformed middle line reports its line number`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, listOf("A", "B", "C"), day(0), day(0), 0)
        val lines = file.readLines()
        file.writeText(lines.first() + "\n{not json}\n" + lines.drop(1).joinToString("\n") + "\n")
        val load = repo.load(day(1))
        assertTrue(load is RecordLoad.Corrupt)
        assertEquals(2, (load as RecordLoad.Corrupt).lineNumber)
    }
}
