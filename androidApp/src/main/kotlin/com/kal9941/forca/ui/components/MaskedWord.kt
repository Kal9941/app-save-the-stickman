package com.kal9941.forca.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import com.kal9941.forca.R
import com.kal9941.forca.ui.theme.GameDims

/**
 * The masked word (spec §6.1): one slot per character, `_` as an empty underlined slot, revealed
 * letters with accents, space and hyphen always shown. Described for screen readers and Appium as
 * "Palavra: M A R A, 3 letras ocultas, Á".
 */
@Composable
fun MaskedWord(masked: String, tag: String, modifier: Modifier = Modifier) {
    val description = describe(masked)
    BoxWithConstraints(modifier.fillMaxWidth().semantics { contentDescription = description }.testTag(tag)) {
        val count = masked.length.coerceAtLeast(1)
        val slot: Dp = min(GameDims.slotMax, (maxWidth - GameDims.keyGap * (count - 1)) / count)
        val ink = MaterialTheme.colorScheme.onBackground
        val underline = with(LocalDensity.current) { GameDims.slotUnderline.toPx() }
        val fontSize = with(LocalDensity.current) { (slot * 0.85f).toSp() }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GameDims.keyGap, Alignment.CenterHorizontally)) {
            masked.forEach { ch ->
                val lined = ch != ' ' && ch != '-'
                Box(
                    Modifier
                        .width(slot)
                        .height(GameDims.slotHeight)
                        .drawBehind {
                            if (lined) drawLine(ink, Offset(0f, size.height - underline / 2), Offset(size.width, size.height - underline / 2), underline)
                        },
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    if (ch != '_') Text(ch.toString(), style = MaterialTheme.typography.headlineLarge.copy(fontSize = fontSize), color = ink)
                }
            }
        }
    }
}

@Composable
private fun describe(masked: String): String {
    val res = LocalResources.current
    val parts = mutableListOf<String>()
    val letters = StringBuilder()
    var hidden = 0
    fun flush() {
        if (letters.isNotEmpty()) { parts += letters.toString().trim(); letters.clear() }
        if (hidden > 0) { parts += res.getQuantityString(R.plurals.hidden_letters, hidden, hidden); hidden = 0 }
    }
    masked.forEach { ch ->
        if (ch == '_') { if (letters.isNotEmpty()) flush(); hidden++ } else { if (hidden > 0) flush(); letters.append(ch).append(' ') }
    }
    flush()
    return res.getString(R.string.word_description, parts.joinToString(", "))
}
