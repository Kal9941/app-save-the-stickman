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
    fun picksUpTagsOfUnknownScreens() {
        val dir = createTempDirectory().toFile()
        File(dir, "A.kt").writeText("""val a = "login_button_google"; val b = "sans_serif"; val c = "nickname_field_name"""")
        assertEquals(setOf("login_button_google", "nickname_field_name"), SelectorInventory.sourceTags(dir))
    }

    @Test
    fun templatedSuffixesMustBeInventoried() {
        val dir = createTempDirectory().toFile()
        File(dir, "A.kt").writeText("""val a = "${'$'}{prefix}_text_score"; val b = "${'$'}{tagPrefix}_dialog"""")
        assertEquals(setOf("_text_score", "_dialog"), SelectorInventory.templateSuffixes(dir))
        val p = SelectorInventory.patterns(inventory.readText())
        assertEquals(setOf("_text_score"), SelectorInventory.uncoveredSuffixes(setOf("_text_score", "_dialog"), p))
        assertEquals(setOf("_label"), SelectorInventory.uncoveredSuffixes(setOf("_label"), p))
        assertTrue(SelectorInventory.uncoveredSuffixes(setOf("_label"), p, setOf("result_text_base")).isEmpty())
    }

    @Test
    fun everyTemplatedSuffixIsInventoried() {
        val p = SelectorInventory.patterns(inventory.readText())
        val suffixes = SelectorInventory.templateSuffixes(File("src/main/kotlin"))
        assertTrue("_text_points" in suffixes && "_dialog" in suffixes, "templated suffixes not found: $suffixes")
        val tags = SelectorInventory.sourceTags(File("src/main/kotlin"))
        val missing = SelectorInventory.uncoveredSuffixes(suffixes, p, tags)
        assertTrue(missing.isEmpty(), "templated tag suffixes missing from PROJECT_CONTEXT.md §10: $missing")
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
    private val screens = listOf("home", "points", "offline", "game", "hint", "result", "levelup", "notice", "account", "logout", "settings", "nickname", "ranking", "login", "update", "delete", "player", "report", "language", "guide")

    /** `<type>` segments of `<screen>_<type>_<name>`: a literal with one of them is a tag even on a new screen. */
    private val types = setOf(
        "button", "text", "image", "card", "progress", "loading", "row", "key", "dialog", "lives",
        "field", "chip", "icon", "list", "tab", "switch", "input", "toggle",
    )
    private val literal = Regex("\"([a-z]+_[a-z0-9_]*)\"")
    private val template = Regex("\"\\$\\{[A-Za-z_.]+\\}(_[a-z0-9_]+)\"")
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

    private fun kotlinTexts(root: File) =
        root.walkTopDown().filter { it.isFile && it.extension == "kt" }.map { it.readText() }

    /** Suffixes of tags built from a prefix variable, e.g. `"${prefix}_text_points"` → `_text_points`. */
    fun templateSuffixes(root: File): Set<String> =
        kotlinTexts(root).flatMap { t -> template.findAll(t).map { it.groupValues[1] } }.toSet()

    /**
     * Suffixes that no base turns into an inventoried tag. Bases = known screen prefixes (`"${prefix}_dialog"`)
     * plus the full tag literals in [tags] (`"${tag}_label"` on `result_text_base`).
     */
    fun uncoveredSuffixes(suffixes: Set<String>, patterns: List<Regex>, tags: Set<String> = emptySet()): Set<String> =
        suffixes.filterNot { s -> (screens + tags).any { base -> patterns.any { it.matches(base + s) } } }.toSet()

    /**
     * Complete tag literals in `*.kt` under [root]: a known screen prefix or a `<type>` second segment
     * (catches new screens). Templated (`$`) or open-ended (`_"`) literals are skipped.
     */
    fun sourceTags(root: File): Set<String> =
        kotlinTexts(root).flatMap { t -> literal.findAll(t).map { it.groupValues[1] } }
            .filterNot { it.endsWith("_") }
            .filter { tag -> tag.substringBefore("_") in screens || tag.split("_").getOrNull(1) in types }
            .toSet()
}
