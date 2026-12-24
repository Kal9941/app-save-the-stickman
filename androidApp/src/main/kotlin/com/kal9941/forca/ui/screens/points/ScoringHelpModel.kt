package com.kal9941.forca.ui.screens.points

import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.shared.config.StreakMilestone
import com.kal9941.forca.ui.language.AppLanguage
import com.kal9941.forca.ui.language.number

/** The help screen's sections, in mockup 44 order (R5-04, D-43); [id] builds the tags `help_card_<id>`. */
enum class HelpSection(val id: String) {
    Word("word"), Chances("chances"), Hints("hints"), Daily("daily"), Streak("streak"),
    Lost("lost"), Levels("levels"), Rankings("rankings"), Practice("practice"),
}

/** "3 dias +10 · 7 dias +25"; null when the table is empty (the text then names no milestone). */
fun milestoneSummary(milestones: List<StreakMilestone>, item: (days: Int, bonus: Int) -> String): String? =
    milestones.takeIf { it.isNotEmpty() }?.joinToString(" · ") { item(it.days, it.bonus) }

/** Level 1's hint limit and, when a later level allows fewer, (that limit to the first such level). */
fun hintDrop(levels: List<LevelConfig>): Pair<Int, Pair<Int, Int>?> {
    val sorted = levels.sortedBy { it.level }
    val first = sorted.firstOrNull()?.maxHints ?: 0
    val drop = sorted.firstOrNull { it.maxHints < first }
    return first to drop?.let { it.maxHints to it.level }
}

/** "0, 100, 300, 700 e 1.500" (level thresholds in order). */
fun levelThresholds(levels: List<LevelConfig>, lang: AppLanguage, lastTwo: (String, String) -> String): String {
    val points = levels.sortedBy { it.level }.map { number(it.minPoints, lang) }
    return if (points.size < 2) points.joinToString() else lastTwo(points.dropLast(1).joinToString(", "), points.last())
}
