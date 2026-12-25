package com.kal9941.forca.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import com.kal9941.forca.R
import com.kal9941.forca.shared.game.KeyState
import com.kal9941.forca.shared.game.keyboardRows
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.GameDims

/** Alphabetical A–Z keyboard, 7 columns, last row centred (D-13, artboard Game). Tags `game_key_<letter>`. */
@Composable
fun LetterKeyboard(
    states: Map<Char, KeyState>,
    onKey: (Char) -> Unit,
    modifier: Modifier = Modifier,
    /** Extra modifier of one key (the guided game measures the key its arrow points at). */
    keyModifier: (Char) -> Modifier = { Modifier },
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GameDims.keyGap)) {
        keyboardRows().forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GameDims.keyGap)) {
                row.forEach { key ->
                    if (key == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        LetterKey(key, states[key] ?: KeyState.Disabled, onKey, Modifier.weight(1f).then(keyModifier(key)))
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterKey(key: Char, state: KeyState, onKey: (Char) -> Unit, modifier: Modifier) {
    val c = ForcaThemeExt.colors
    val (bg, fg, border) = when (state) {
        KeyState.Hit -> Triple(c.keyHitContainer, c.keyHitText, c.keyHitBorder)
        KeyState.Miss -> Triple(c.keyMissContainer, c.keyMissText, c.keyMissBorder)
        else -> Triple(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface, c.keyBorder)
    }
    val description = when (state) {
        KeyState.Hit -> stringResource(R.string.key_hit)
        KeyState.Miss -> stringResource(R.string.key_miss)
        KeyState.Pending -> stringResource(R.string.key_pending)
        else -> ""
    }
    val shape = RoundedCornerShape(GameDims.keyRadius)
    Box(
        modifier
            .height(GameDims.keyHeight)
            .alpha(if (state == KeyState.Disabled || state == KeyState.Pending) 0.55f else 1f)
            .background(bg, shape)
            .border(Buttons.border, border, shape)
            .clickable(enabled = state == KeyState.Available, role = Role.Button) { onKey(key) }
            .semantics { if (description.isNotEmpty()) stateDescription = description }
            .testTag("game_key_${key.lowercaseChar()}"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            key.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = fg,
            textDecoration = if (state == KeyState.Miss) TextDecoration.LineThrough else null,
        )
    }
}
