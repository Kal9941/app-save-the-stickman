package com.kal9941.forca.ui.screens.points

import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.shared.config.StreakMilestone
import java.util.Locale

/** The help screen's sections, in mockup 44 order (R5-04, D-43); [id] builds the tags `help_card_<id>`. */
enum class HelpSection(val id: String) {
    Word("word"), Chances("chances"), Hints("hints"), Daily("daily"), Streak("streak"),
    Lost("lost"), Levels("levels"), Rankings("rankings"), Practice("practice"),
}

private val ptBr = Locale.forLanguageTag("pt-BR")

/** pt-BR thousands ("1.500"). */
fun ptNumber(n: Int): String = String.format(ptBr, "%,d", n)

/** "3 dias +10 · 7 dias +25"; null when the table is empty (the text then names no milestone). */
fun milestoneSummary(milestones: List<StreakMilestone>): String? =
    milestones.takeIf { it.isNotEmpty() }?.joinToString(" · ") { "${it.days} dias +${it.bonus}" }

/** Level 1's hint limit and, when a later level allows fewer, (that limit to the first such level). */
fun hintDrop(levels: List<LevelConfig>): Pair<Int, Pair<Int, Int>?> {
    val sorted = levels.sortedBy { it.level }
    val first = sorted.firstOrNull()?.maxHints ?: 0
    val drop = sorted.firstOrNull { it.maxHints < first }
    return first to drop?.let { it.maxHints to it.level }
}

/** "0, 100, 300, 700 e 1.500" (level thresholds in order). */
fun levelThresholds(levels: List<LevelConfig>): String {
    val points = levels.sortedBy { it.level }.map { ptNumber(it.minPoints) }
    return if (points.size < 2) points.joinToString() else points.dropLast(1).joinToString(", ") + " e " + points.last()
}
