package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import io.github.hammer1900.unhook.record.TestEvents.habitRename
import io.github.hammer1900.unhook.record.TestEvents.rename
import io.github.hammer1900.unhook.record.TestEvents.replay
import io.github.hammer1900.unhook.record.TestEvents.setup
import io.github.hammer1900.unhook.record.TestEvents.slip
import io.github.hammer1900.unhook.record.TestEvents.undo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ReplayTest {
    @Test
    fun `a backdated start carries 300 days and reaches champion`() {
        val result = replay(listOf(setup(date = day(-300))), day(0))
        assertEquals(day(-300), result.setupDate)
        assertEquals(listOf(300, 300, 300), result.tanks.map { it.days })
        assertEquals(300.0, result.mean, 0.0)
        assertEquals(Rank.CHAMPION, result.rank)
        assertTrue(result.slips.isEmpty())
    }

    @Test
    fun `a slip after a backdated start takes days from that start and can hold the rank`() {
        val result = replay(
            listOf(setup(date = day(-300)), slip("s", day(-10), 0, 1)),
            day(0),
        )
        assertEquals(listOf(10, 300, 300), result.tanks.map { it.days })
        assertEquals(203.333, result.mean, 0.01)
        assertEquals(Rank.CHAMPION, result.rank)
        assertEquals(Rank.CHAMPION, result.slips.single().rankBefore)
        assertEquals(Rank.CHAMPION, result.slips.single().rankAfter)
    }

    @Test
    fun `insertion order, reverse and shuffle produce the same vessel`() {
        val events = listOf(
            setup(),
            slip("a", day(3), 0, 1),
            slip("b", day(5), 1, 2),
            rename("c", day(6), 2, "Nights", 3),
        )
        val expected = replay(events, day(10))
        assertEquals(expected, replay(events.reversed(), day(10)))
        assertEquals(expected, replay(events.shuffled(Random(42)), day(10)))
    }

    @Test
    fun `a late backdated slip equals the same log written in order`() {
        val inOrder = listOf(
            setup(),
            slip("s3", day(3), 0, 1),
            slip("s10", day(10), 1, 2),
        )
        val recordedLate = listOf(
            setup(),
            slip("s10", day(10), 1, 1),
            slip("s3", day(3), 0, 2),
        )
        assertEquals(replay(inOrder, day(12)), replay(recordedLate, day(12)))
    }

    @Test
    fun `one empty at a gate costs one rank from peasant through knight`() {
        val cases = listOf(
            30 to Rank.SQUIRE,
            20 to Rank.SOLDIER,
            12 to Rank.FREEMAN,
            7 to Rank.PEASANT,
            3 to Rank.PRISONER,
        )
        for ((gate, expected) in cases) {
            val state = replay(listOf(setup(), slip("s", day(gate.toLong()), 0, 1)), day(gate.toLong()))
            assertEquals("gate $gate days", listOf(0, gate, gate), state.tanks.map { it.days })
            assertEquals("after $gate", expected, state.rank)
            assertEquals("before $gate", gate.toDouble(), state.slips.single().meanBefore, 0.001)
            assertEquals(gate, state.slips.single().daysLost)
        }
    }

    @Test
    fun `uneven tanks can fall further or less`() {
        // 45 / 10 / 10, slipping the 45.
        val uneven = replay(
            listOf(
                setup(),
                slip("b", day(35), 1, 1),
                slip("c", day(35), 2, 2),
                slip("a", day(45), 0, 3),
            ),
            day(45),
        )
        assertEquals(Rank.SQUIRE, uneven.slips.last().rankBefore)
        assertEquals(Rank.PEASANT, uneven.slips.last().rankAfter)
        assertEquals(21.667, uneven.slips.last().meanBefore, 0.001)
        assertEquals(6.667, uneven.slips.last().meanAfter, 0.001)
        assertEquals(Rank.PEASANT, uneven.rank)

        // 30 / 30 / 1, slipping a 30.
        val nearlyEven = replay(
            listOf(
                setup(),
                slip("c", day(29), 2, 1),
                slip("a", day(30), 0, 2),
            ),
            day(30),
        )
        assertEquals(Rank.SQUIRE, nearlyEven.slips.last().rankBefore)
        assertEquals(Rank.FREEMAN, nearlyEven.slips.last().rankAfter)
        assertEquals(20.333, nearlyEven.slips.last().meanBefore, 0.001)
        assertEquals(10.333, nearlyEven.slips.last().meanAfter, 0.001)

        // 45 / 45 / 10, slipping a 45 is soldier; slipping the 10 is still knight.
        val high = replay(
            listOf(setup(), slip("c", day(35), 2, 1), slip("a", day(45), 0, 2)),
            day(45),
        )
        assertEquals(Rank.KNIGHT, high.slips.last().rankBefore)
        assertEquals(Rank.SOLDIER, high.slips.last().rankAfter)

        val low = replay(
            listOf(setup(), slip("c", day(35), 2, 1), slip("c2", day(45), 2, 2)),
            day(45),
        )
        assertEquals(Rank.KNIGHT, low.slips.last().rankBefore)
        assertEquals(Rank.KNIGHT, low.slips.last().rankAfter)
        assertEquals(30.0, low.slips.last().meanAfter, 0.001)
    }

    @Test
    fun `two empty at knight is freeman, three ranks down`() {
        val state = replay(
            listOf(
                setup(),
                slip("a", day(30), 0, 1),
                slip("b", day(30), 1, 2),
            ),
            day(30),
        )
        assertEquals(Rank.KNIGHT, state.slips[0].rankBefore)
        assertEquals(Rank.SQUIRE, state.slips[0].rankAfter)
        assertEquals(Rank.SQUIRE, state.slips[1].rankBefore)
        assertEquals(Rank.FREEMAN, state.slips[1].rankAfter)
        assertEquals(Rank.FREEMAN, state.rank)
        assertEquals(10.0, state.mean, 0.0)
    }

    @Test
    fun `all tanks empty is prisoner`() {
        val state = replay(
            listOf(
                setup(),
                slip("a", day(30), 0, 1),
                slip("b", day(30), 1, 2),
                slip("c", day(30), 2, 3),
            ),
            day(30),
        )
        assertEquals(Rank.PRISONER, state.rank)
        assertEquals(0.0, state.mean, 0.0)
        assertTrue(state.tanks.all { it.isDark })
    }

    @Test
    fun `the peasant floor clamps without debt or a hidden counter`() {
        val oneEmpty = replay(listOf(setup(), slip("a", day(3), 0, 1)), day(3))
        val twoEmpty = replay(
            listOf(setup(), slip("a", day(3), 0, 1), slip("b", day(3), 1, 2)),
            day(3),
        )
        val threeEmpty = replay(
            listOf(
                setup(),
                slip("a", day(3), 0, 1),
                slip("b", day(3), 1, 2),
                slip("c", day(3), 2, 3),
            ),
            day(3),
        )
        assertEquals(Rank.PRISONER, oneEmpty.rank)
        assertEquals(Rank.PRISONER, twoEmpty.rank)
        assertEquals(Rank.PRISONER, threeEmpty.rank)
        assertEquals(2.0, oneEmpty.mean, 0.0)
        assertEquals(1.0, twoEmpty.mean, 0.0)
        assertEquals(0.0, threeEmpty.mean, 0.0)
        assertEquals(listOf(0, 3, 3), oneEmpty.tanks.map { it.days })
        assertEquals(listOf(0, 0, 3), twoEmpty.tanks.map { it.days })
    }

    @Test
    fun `a slip on an already dark tank is logged and changes nothing`() {
        val state = replay(
            listOf(
                setup(),
                slip("a", day(3), 0, 1),
                slip("a2", day(3), 0, 2),
            ),
            day(3),
        )
        assertEquals(2, state.slips.size)
        val second = state.slips.last()
        assertTrue(second.alreadyDark)
        assertEquals(0, second.daysLost)
        assertEquals(second.rankBefore, second.rankAfter)
        assertEquals(second.meanBefore, second.meanAfter, 0.0)
        assertEquals(listOf(0, 3, 3), state.tanks.map { it.days })
    }

    @Test
    fun `together is a cliff and split leaves the other tanks intact`() {
        val together = replay(
            listOf(
                setup(mode = Mode.TOGETHER, names = listOf("A")),
                slip("a", day(30), 0, 1),
            ),
            day(30),
        )
        assertEquals(Rank.PRISONER, together.rank)
        assertEquals(listOf(0), together.tanks.map { it.days })

        val split = replay(listOf(setup(), slip("a", day(30), 0, 1)), day(30))
        assertEquals(listOf(0, 30, 30), split.tanks.map { it.days })
        assertEquals(Rank.SQUIRE, split.rank)
    }

    @Test
    fun `the anchor day is zero and the next day is one`() {
        assertEquals(0, replay(listOf(setup()), day(0)).tanks.single { it.id == 0 }.days)
        assertEquals(1, replay(listOf(setup()), day(1)).tanks.single { it.id == 0 }.days)

        val state = replay(listOf(setup(), slip("a", day(0), 0, 1)), day(0))
        assertEquals(0, state.slips.single().daysLost)
        assertTrue(state.slips.single().alreadyDark)
    }

    @Test
    fun `a backdated slip is evaluated at its own date`() {
        val events = listOf(
            setup(),
            slip("s10", day(10), 1, 1),
            slip("s3", day(3), 0, 2),
        )
        val state = replay(events, day(12))
        assertEquals(listOf(9, 2, 12), state.tanks.map { it.days })
        assertEquals(Rank.FREEMAN, state.rank)
        assertEquals(7.667, state.mean, 0.001)

        val entry = state.slips.first { it.id == "s3" }
        assertEquals(day(3), entry.date)
        assertEquals(3, entry.daysLost)
        assertEquals(3.0, entry.meanBefore, 0.0)
        assertEquals(2.0, entry.meanAfter, 0.0)
        assertEquals(Rank.PEASANT, entry.rankBefore)
        assertEquals(Rank.PRISONER, entry.rankAfter)
    }

    @Test
    fun `absence raises the rank and a backward clock clamps at zero`() {
        val afterThirtyDays = replay(listOf(setup()), day(30))
        assertEquals(30, afterThirtyDays.tanks.first().days)
        assertEquals(Rank.KNIGHT, afterThirtyDays.rank)

        val behind = replay(listOf(setup()), day(-5))
        assertTrue(behind.tanks.all { it.days == 0 })
        assertEquals(Rank.PRISONER, behind.rank)
    }

    @Test
    fun `replay clamps a corrupt future slip at zero days`() {
        val state = replay(listOf(setup(), slip("a", day(10), 0, 1)), day(5))
        assertEquals(listOf(0, 5, 5), state.tanks.map { it.days })
        assertEquals(Rank.PEASANT, state.rank)
    }

    @Test
    fun `duplicate event ids count once`() {
        val once = replay(listOf(setup(), slip("s", day(3), 0, 1)), day(5))
        val twice = replay(listOf(setup(), slip("s", day(3), 0, 1), slip("s", day(3), 0, 2)), day(5))
        assertEquals(once, twice)
        assertEquals(1, twice.slips.size)
    }

    @Test
    fun `a double confirmed slip still leaves one empty tank`() {
        val state = replay(
            listOf(setup(), slip("a", day(5), 0, 1), slip("b", day(5), 0, 2)),
            day(5),
        )
        assertEquals(0, state.tanks.first { it.id == 0 }.days)
        assertEquals(2, state.slips.size)
    }

    @Test
    fun `undo removes the slip from the state and the chronicle`() {
        val slipEvent = slip("s", day(3), 0, 1)
        val undone = replay(
            listOf(setup(), slipEvent, undo("u", day(4), "s", 2)),
            day(10),
        )
        val neverSlipped = replay(listOf(setup()), day(10))
        assertEquals(neverSlipped.tanks, undone.tanks)
        assertEquals(neverSlipped.mean, undone.mean, 0.0)
        assertEquals(neverSlipped.rank, undone.rank)
        assertEquals(neverSlipped.fill, undone.fill, 0.0)
        assertTrue(undone.slips.isEmpty())
    }

    @Test
    fun `same day slips replay by seq and the final state is the same`() {
        val first = replay(
            listOf(setup(), slip("a", day(5), 0, 1), slip("b", day(5), 1, 2)),
            day(5),
        )
        val second = replay(
            listOf(setup(), slip("b2", day(5), 1, 1), slip("a2", day(5), 0, 2)),
            day(5),
        )
        assertEquals(listOf("a", "b"), first.slips.map { it.id })
        assertEquals(listOf("b2", "a2"), second.slips.map { it.id })
        assertEquals(first.tanks, second.tanks)
        assertEquals(first.mean, second.mean, 0.0)
        assertEquals(first.rank, second.rank)
    }

    @Test
    fun `champion fill is one and the top can fall two ranks`() {
        val champion = replay(listOf(setup()), day(90))
        assertEquals(Rank.CHAMPION, champion.rank)
        assertEquals(1.0, champion.fill, 0.0)

        val slipAtNinety = replay(listOf(setup(), slip("a", day(90), 0, 1)), day(90))
        assertEquals(Rank.CHAMPION, slipAtNinety.slips.single().rankBefore)
        assertEquals(Rank.BANNERET, slipAtNinety.slips.single().rankAfter)

        val twoSlips = replay(
            listOf(setup(), slip("a", day(90), 0, 1), slip("b", day(90), 1, 2)),
            day(90),
        )
        assertEquals(Rank.CHAMPION, twoSlips.slips.first().rankBefore)
        assertEquals(Rank.KNIGHT, twoSlips.slips.last().rankAfter)

        val atBanneret = replay(listOf(setup(), slip("a", day(45), 0, 1)), day(45))
        assertEquals(Rank.BANNERET, atBanneret.slips.single().rankBefore)
        assertEquals(Rank.KNIGHT, atBanneret.slips.single().rankAfter)
    }

    @Test
    fun `promotion resets the new rung to zero`() {
        assertEquals(0.0, replay(listOf(setup()), day(30)).fill, 0.0)
        assertEquals(0.0, replay(listOf(setup()), day(45)).fill, 0.0)
        assertEquals((44.0 - 30.0) / 15.0, replay(listOf(setup()), day(44)).fill, 0.001)
    }

    @Test
    fun `a rename is cosmetic and duplicate names get an ordinal`() {
        val before = replay(listOf(setup()), day(5))
        val after = replay(
            listOf(
                setup(),
                rename("r1", day(1), 0, "Morning", 1),
                rename("r2", day(2), 1, "Morning", 2),
            ),
            day(5),
        )
        assertEquals(before.rank, after.rank)
        assertEquals(before.tanks.map { it.days }, after.tanks.map { it.days })
        assertEquals("Morning", after.tanks[0].name)
        assertEquals("Morning 1", after.tanks[0].displayName(after.tanks))
        assertEquals("Morning 2", after.tanks[1].displayName(after.tanks))
    }

    @Test
    fun `invalid setups fail closed`() {
        fun assertInvalid(names: List<String?>, mode: Mode = Mode.SPLIT) {
            assertThrows(ReplayException::class.java) {
                replay(listOf(setup(mode = mode, names = names)), day(0))
            }
        }
        assertInvalid(emptyList())
        assertInvalid(listOf("A"))
        assertInvalid(List(11) { "T$it" })
        assertInvalid(listOf("A"), mode = Mode.SPLIT)
        assertInvalid(listOf("A", "B", "C"), mode = Mode.TOGETHER)

        val duplicateIds = Event(
            v = SCHEMA_VERSION,
            id = "setup",
            kind = EventKinds.SETUP,
            vesselId = TestEvents.VESSEL,
            localDate = day(0),
            seq = 0,
            ts = 0,
            data = EventData.Setup(
                Mode.SPLIT,
                TestEvents.HABIT,
                listOf(TankDef(0, "A"), TankDef(0, "B"), TankDef(2, "C")),
            ),
        )
        assertThrows(ReplayException::class.java) { replay(listOf(duplicateIds), day(0)) }
    }

    @Test
    fun `a second setup for the same vessel fails and a distinct vessel is allowed`() {
        assertThrows(ReplayException::class.java) {
            Replay.deriveAll(listOf(setup(), setup(id = "setup2")), day(0))
        }
        val vessels = Replay.deriveAll(
            listOf(
                setup(id = "setup1", vesselId = "v1", name = "One"),
                setup(id = "setup2", vesselId = "v2", name = "Two", date = day(1), seq = 1),
            ),
            day(2),
        )
        assertEquals(listOf("One", "Two"), vessels.map { it.habitName })
    }

    @Test
    fun `two vessels keep separate anchors and chronicles`() {
        val events = listOf(
            setup(id = "setup1", vesselId = "v1", name = "One"),
            slip("a1", day(3), 0, 1, vesselId = "v1"),
            setup(
                id = "setup2",
                vesselId = "v2",
                name = "Two",
                date = day(10),
                seq = 2,
            ),
            slip("b1", day(12), 1, 3, vesselId = "v2"),
        )
        val vessels = Replay.deriveAll(events, day(20))
        val one = vessels.first { it.vesselId == "v1" }
        val two = vessels.first { it.vesselId == "v2" }
        assertEquals(listOf(17, 20, 20), one.tanks.map { it.days })
        assertEquals(listOf(10, 8, 10), two.tanks.map { it.days })
        assertEquals(1, one.slips.size)
        assertEquals(1, two.slips.size)
        assertEquals("One", one.habitName)
        assertEquals("Two", two.habitName)
        assertEquals("A", one.slips.single().tankName)
        assertEquals(1L, one.lastEventSeq)
        assertEquals(3L, two.lastEventSeq)
    }

    @Test
    fun `two equal tanks at a gate fall two ranks`() {
        val state = replay(
            listOf(
                setup(names = listOf("A", "B")),
                slip("s", day(30), 0, 1),
            ),
            day(30),
        )
        assertEquals(Rank.KNIGHT, state.slips.single().rankBefore)
        assertEquals(Rank.SOLDIER, state.slips.single().rankAfter)
        assertEquals(15.0, state.mean, 0.0)
    }

    @Test
    fun `four and ten tanks at a gate fall one rank`() {
        val four = replay(
            listOf(
                setup(names = listOf("A", "B", "C", "D")),
                slip("s", day(30), 3, 1),
            ),
            day(30),
        )
        assertEquals(Rank.KNIGHT, four.slips.single().rankBefore)
        assertEquals(Rank.SQUIRE, four.slips.single().rankAfter)
        assertEquals(22.5, four.mean, 0.0)

        val ten = replay(
            listOf(
                setup(names = List(10) { "T$it" }),
                slip("s", day(30), 9, 1),
            ),
            day(30),
        )
        assertEquals(Rank.KNIGHT, ten.slips.single().rankBefore)
        assertEquals(Rank.SQUIRE, ten.slips.single().rankAfter)
        assertEquals(27.0, ten.mean, 0.0)
    }

    @Test
    fun `a second setup, another vessel, an unknown tank and a pre-setup slip fail closed`() {
        assertThrows(ReplayException::class.java) {
            Replay.deriveAll(listOf(setup(), slip("a", day(1), 0, 1).copy(vesselId = "other")), day(1))
        }
        assertThrows(ReplayException::class.java) {
            replay(listOf(setup(), slip("a", day(1), 9, 1)), day(1))
        }
        assertThrows(ReplayException::class.java) {
            replay(listOf(setup(date = day(5)), slip("a", day(1), 0, 1)), day(6))
        }
    }

    @Test
    fun `a habit rename changes the name and nothing else`() {
        val before = replay(listOf(setup()), day(5))
        val after = replay(listOf(setup(), habitRename("h", day(1), "Evenings", 1)), day(5))
        assertEquals("Evenings", after.habitName)
        assertEquals(before.rank, after.rank)
        assertEquals(before.mean, after.mean, 0.0)
        assertEquals(before.tanks.map { it.days }, after.tanks.map { it.days })
        assertEquals(before.slips, after.slips)
    }

    @Test
    fun `the latest habit rename wins and the setup name is the fallback`() {
        val latest = replay(
            listOf(
                setup(),
                habitRename("h1", day(1), "One", 1),
                habitRename("h2", day(2), "Two", 2),
            ),
            day(5),
        )
        assertEquals("Two", latest.habitName)
        assertEquals("Habit", replay(listOf(setup()), day(5)).habitName)
    }

    @Test
    fun `a migrated v1 together vessel shows its one name`() {
        val state = replay(
            listOf(setup(mode = Mode.TOGETHER, name = "Music", names = listOf("Music"))),
            day(3),
        )
        assertEquals("Music", state.habitName)
        assertEquals("Music", state.tanks.single().name)
    }

    @Test
    fun `a together tank takes the renamed habit name`() {
        val state = replay(
            listOf(
                setup(mode = Mode.TOGETHER, names = listOf(null)),
                habitRename("h", day(1), "Music", 1),
            ),
            day(3),
        )
        assertEquals("Music", state.habitName)
        assertEquals("Music", state.tanks.single().name)
    }

    @Test
    fun `a v1 together tank follows the renamed habit name`() {
        val state = replay(
            listOf(
                setup(mode = Mode.TOGETHER, names = listOf("Music")),
                habitRename("h", day(1), "Evenings", 1),
            ),
            day(3),
        )
        assertEquals("Evenings", state.habitName)
        assertEquals("Evenings", state.tanks.single().name)
    }

    @Test
    fun `a habit rename before setup or a blank name fails closed`() {
        assertThrows(ReplayException::class.java) {
            replay(listOf(setup(date = day(5)), habitRename("h", day(1), "Early", 1)), day(6))
        }
        assertThrows(ReplayException::class.java) {
            replay(listOf(setup(), habitRename("h", day(1), "   ", 1)), day(6))
        }
    }

    @Test
    fun `no tank is ever negative`() {
        val state = replay(listOf(setup(), slip("a", day(3), 0, 1)), day(1))
        assertFalse(state.tanks.any { it.days < 0 })
    }
}
