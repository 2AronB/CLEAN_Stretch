package dev.clean.stretch.plan

import dev.clean.stretch.catalog.Muscle
import dev.clean.stretch.data.BodySide
import dev.clean.stretch.data.SideMinutes
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalsMetTest {
    private val profile = Profile() // no areas picked: commonly stiff muscles get the default dose
    private val goal = profile.weeklyTarget(Muscle.Hamstrings)!!
    private val monday = LocalDate.of(2026, 11, 30)
    private val nextMonday = monday.plusWeeks(1)
    private fun side(m: Muscle, s: BodySide) = GoalsMet.SideGoal(m, s)

    @Test
    fun aSideThatReachedItsGoalIsNewlyMet() {
        val minutes = mapOf(Muscle.Hamstrings to SideMinutes(left = goal, right = goal - 1))
        assertEquals(
            setOf(side(Muscle.Hamstrings, BodySide.Left)),
            GoalsMet.newlyMet(minutes, profile, GoalsMet.Shown.NONE, monday),
        )
    }

    @Test
    fun nothingIsMetBelowTheGoalOrWithoutAGoal() {
        assertEquals(null, profile.weeklyTarget(Muscle.Biceps)) // not commonly stiff: no goal
        val minutes = mapOf(
            Muscle.Hamstrings to SideMinutes(goal - 0.5, goal - 0.5),
            Muscle.Biceps to SideMinutes(30.0, 30.0),
        )
        assertTrue(GoalsMet.newlyMet(minutes, profile, GoalsMet.Shown.NONE, monday).isEmpty())
        assertTrue(GoalsMet.newlyMet(emptyMap(), profile, GoalsMet.Shown.NONE, monday).isEmpty())
    }

    @Test
    fun alreadyShownThisWeekIsNotShownAgain() {
        val minutes = mapOf(Muscle.Hamstrings to SideMinutes(goal, goal))
        val first = GoalsMet.newlyMet(minutes, profile, GoalsMet.Shown.NONE, monday)
        assertEquals(2, first.size)
        val shown = GoalsMet.afterShowing(GoalsMet.Shown.NONE, first, monday)
        assertTrue(GoalsMet.newlyMet(minutes, profile, shown, monday).isEmpty())

        // A different muscle meeting its goal later the same week still gets its moment.
        val later = minutes + (Muscle.Calves to SideMinutes(goal, 0.0))
        assertEquals(setOf(side(Muscle.Calves, BodySide.Left)), GoalsMet.newlyMet(later, profile, shown, monday))
        val shown2 = GoalsMet.afterShowing(shown, setOf(side(Muscle.Calves, BodySide.Left)), monday)
        assertEquals(3, shown2.sides.size)
    }

    @Test
    fun aNewWeekStartsFresh() {
        val minutes = mapOf(Muscle.Hamstrings to SideMinutes(goal, goal))
        val shownLastWeek = GoalsMet.afterShowing(GoalsMet.Shown.NONE, GoalsMet.met(minutes, profile), monday)
        // Next week, the same sides met again are new again.
        assertEquals(2, GoalsMet.newlyMet(minutes, profile, shownLastWeek, nextMonday).size)
        // And remembering next week's drops last week's list.
        val shownNext = GoalsMet.afterShowing(shownLastWeek, setOf(side(Muscle.Calves, BodySide.Right)), nextMonday)
        assertEquals(nextMonday, shownNext.week)
        assertEquals(setOf(side(Muscle.Calves, BodySide.Right)), shownNext.sides)
    }

    @Test
    fun shownRoundTripsThroughItsSavedText() {
        val sides = setOf(side(Muscle.Hamstrings, BodySide.Left), side(Muscle.Neck, BodySide.Right))
        val shown = GoalsMet.Shown(monday, sides)
        assertEquals(shown, GoalsMet.Shown.decode(monday, shown.encode()))
        // Unreadable or empty text is ignored rather than failing.
        assertEquals(GoalsMet.Shown(monday, emptySet()), GoalsMet.Shown.decode(monday, "Nope:Left,,Hamstrings"))
        assertEquals(GoalsMet.Shown.NONE, GoalsMet.Shown.decode(null, null))
    }

    @Test
    fun wordingIsCalmAndGroupsBothSides() {
        val lines = GoalsMet.lines(
            setOf(side(Muscle.Hamstrings, BodySide.Left), side(Muscle.Hamstrings, BodySide.Right), side(Muscle.Calves, BodySide.Right)),
        )
        assertEquals(listOf("${Muscle.Hamstrings.label}: both sides", "${Muscle.Calves.label}: right side"), lines.sortedBy { !it.contains("both") })
        assertTrue(lines.none { it.contains("!") || it.contains("streak", ignoreCase = true) })
        assertTrue(GoalsMet.lines(emptySet()).isEmpty())
    }
}
