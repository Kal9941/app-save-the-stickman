package com.kal9941.forca

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Guards `[R-SELECTOR]`: every tag literal in the app source must be listed in the live Appium
 * inventory (`.agents/PROJECT_CONTEXT.md` §10), so drift fails the build instead of the suite.
 */
class SelectorInventoryTest {
    private val inventory = File("../.agents/PROJECT_CONTEXT.md")

    @Test
    fun inventoryExpandsShorthand() {
        val p = SelectorInventory.patterns(inventory.readText())
        for (tag in listOf(
            "points_row_level_3", "levelup_text_mix_hard", "points_text_badge_12",
            "game_key_q", "game_text_hint_2", "notice_offline", "hint_button_cancel",
        )) assertTrue(p.any { it.matches(tag) }, "inventory does not cover $tag")
        assertFalse(p.any { it.matches("game_key_1") })
    }

    @Test
    fun ignoresTemplatedLiterals() {
        val dir = createTempDirectory().toFile()
        File(dir, "A.kt").writeText(
            """val a = "game_key_${'$'}{k}"; val b = "home_button_play"; val c = "points_row_level_${'$'}n""""
        )
        assertEquals(setOf("home_button_play"), SelectorInventory.sourceTags(dir))
    }

    @Test
    fun everySourceTagIsInventoried() {
        val p = SelectorInventory.patterns(inventory.readText())
        val tags = SelectorInventory.sourceTags(File("src/main/kotlin"))
        assertTrue(tags.size >= 50, "only ${tags.size} tag literals found: wrong source path?")
        assertFalse(p.any { it.matches("home_button_ghost") }, "inventory patterns match anything")
        val missing = tags.filterNot { t -> p.any { it.matches(t) } }
        assertTrue(missing.isEmpty(), "tags missing from PROJECT_CONTEXT.md §10: $missing")
    }
}

/** Reads the §10 selector tables into regexes and collects tag literals from Kotlin sources. */
internal object SelectorInventory {
    private val screens = "home|points|offline|game|hint|result|levelup|notice"
    private val literal = Regex("\"((?:$screens)_[a-z0-9_]*)\"")
    private val token = Regex("`([^`]+)`")

    /** `PrimaryButton` adds `<tag>_loading` to any button tag (§10.4 `<button tag>_loading`). */
    private val buttonLoading = Regex("[a-z]+_button_[a-z0-9_]+_loading")

    /**
     * One regex per tag in the first cell of every §10.1+ table row. Shorthand: a token starting
     * with `_` replaces the last segment of the previous tag; `` `x_a`..`x_z` `` is a range on the
     * last segment; a segment `N`/`M` is any number. Tokens with `<…>` are generic and skipped.
     */
    fun patterns(markdown: String): List<Regex> {
        val section = markdown.lines()
            .dropWhile { !it.startsWith("## 10.") }
            .let { lines -> listOf(lines.first()) + lines.drop(1).takeWhile { !it.startsWith("## ") } }
        val out = mutableListOf(buttonLoading)
        var inTable = false
        for (line in section) {
            if (line.startsWith("### ")) inTable = !line.startsWith("### 10.0")
            if (!inTable || !line.startsWith("|") || line.startsWith("|---") || line.startsWith("| Tag ")) continue
            val cell = line.split("|")[1]
            var prev: String? = null
            var prevEnd = 0
            for (m in token.findAll(cell)) {
                val t = m.groupValues[1]
                val isRange = prev != null && cell.substring(prevEnd, m.range.first).trim() == ".."
                prevEnd = m.range.last + 1
                if ('<' in t) continue
                val full = if (t.startsWith("_") && prev != null) prev.substringBeforeLast("_") + t else t
                if (isRange && prev != null) {
                    out += Regex(toRegex(prev.substringBeforeLast("_")) + "_[" +
                        prev.substringAfterLast("_") + "-" + full.substringAfterLast("_") + "]")
                } else {
                    out += Regex(toRegex(full))
                }
                prev = full
            }
        }
        return out
    }

    private fun toRegex(tag: String) =
        tag.split("_").joinToString("_") { if (it == "N" || it == "M") "\\d+" else Regex.escape(it) }

    /** Complete tag literals in `*.kt` under [root]; templated (`$`) or open-ended (`_"`) ones are skipped. */
    fun sourceTags(root: File): Set<String> =
        root.walkTopDown().filter { it.isFile && it.extension == "kt" }
            .flatMap { f -> literal.findAll(f.readText()).map { it.groupValues[1] } }
            .filterNot { it.endsWith("_") }
            .toSet()
}
