package dev.clean.stretch.plan

import dev.clean.stretch.catalog.Muscle
import dev.clean.stretch.data.BodySide
import dev.clean.stretch.data.SideMinutes
import java.time.LocalDate

/**
 * The small "goal met" moment on Progress (PLAN §8.7, issue #3). When a muscle side reaches its
 * weekly goal, Progress says so once that week. "Met" is recomputed from history like every other
 * stat; only which sides were already shown is remembered (a small setting, not history). Nothing
 * is said about goals that aren't met (EVIDENCE P-7). Pure Kotlin, JVM-tested.
 */
object GoalsMet {
    /** One muscle on one side. */
    data class SideGoal(val muscle: Muscle, val side: BodySide) {
        val key: String get() = "${muscle.name}:${side.name}"

        companion object {
            fun fromKey(key: String): SideGoal? {
                val parts = key.split(":")
                if (parts.size != 2) return null
                val m = Muscle.entries.firstOrNull { it.name == parts[0] } ?: return null
                val s = BodySide.entries.firstOrNull { it.name == parts[1] } ?: return null
                return SideGoal(m, s)
            }
        }
    }

    /** Which sides were already acknowledged, and for which week (its Monday). */
    data class Shown(val week: LocalDate?, val sides: Set<SideGoal>) {
        fun encode(): String = sides.joinToString(",") { it.key }

        companion object {
            val NONE = Shown(null, emptySet())
            fun decode(week: LocalDate?, text: String?): Shown =
                Shown(week, text.orEmpty().split(",").mapNotNull { SideGoal.fromKey(it.trim()) }.toSet())
        }
    }

    /** Small tolerance so 6.9999… minutes of a 7-minute goal still counts as met. */
    private const val EPS = 1e-6

    /** Every muscle side with a weekly goal that this week's [minutes] have reached. */
    fun met(minutes: Map<Muscle, SideMinutes>, profile: Profile): Set<SideGoal> =
        Muscle.entries.flatMap { m ->
            val goal = profile.weeklyTarget(m)
            val t = minutes[m]
            if (goal == null || goal <= 0.0 || t == null) {
                emptyList<SideGoal>()
            } else {
                BodySide.entries.filter { t[it] + EPS >= goal }.map { SideGoal(m, it) }
            }
        }.toSet()

    /**
     * Sides met this week ([thisWeek] is its Monday) that haven't been shown yet. What was shown
     * in an earlier week doesn't count: a new week starts fresh.
     */
    fun newlyMet(minutes: Map<Muscle, SideMinutes>, profile: Profile, shown: Shown, thisWeek: LocalDate): Set<SideGoal> {
        val already = if (shown.week == thisWeek) shown.sides else emptySet()
        return met(minutes, profile) - already
    }

    /** What to remember after showing [newly] this week. */
    fun afterShowing(shown: Shown, newly: Set<SideGoal>, thisWeek: LocalDate): Shown {
        val already = if (shown.week == thisWeek) shown.sides else emptySet()
        return Shown(thisWeek, already + newly)
    }

    /**
     * Calm wording for the acknowledgement, one line per muscle in body order, e.g.
     * "Hamstrings: both sides" or "Calves: left side". Empty when nothing is new.
     */
    fun lines(newly: Set<SideGoal>): List<String> =
        Muscle.entries.mapNotNull { m ->
            val sides = newly.filter { it.muscle == m }.map { it.side }.toSet()
            when {
                sides.isEmpty() -> null
                sides.size == 2 -> "${m.label}: both sides"
                else -> "${m.label}: ${sides.first().label.lowercase()} side"
            }
        }
}
