package com.kal9941.forca.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.shared.auth.CODE_LENGTH
import com.kal9941.forca.shared.auth.codeDigits
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.Spacing

/** One entry per box: the typed digit, or null for an empty box. */
fun codeBoxes(value: String): List<Char?> = List(CODE_LENGTH) { value.getOrNull(it) }

/**
 * The standard 6-digit code field ([R-UISTD] §13, R5-03 artboard 37): six boxes over one numeric text
 * field; typed or pasted text keeps digits only. The error, if any, is tagged `<tag>_error`.
 */
@Composable
fun CodeInput(
    value: String,
    onValueChange: (String) -> Unit,
    tag: String,
    error: String? = null,
    enabled: Boolean = true,
    onDone: () -> Unit = {},
) {
    val label = stringResource(R.string.code_input_label)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        BasicTextField(
            value = value,
            onValueChange = { onValueChange(codeDigits(it)) },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier.fillMaxWidth().testTag(tag).semantics { contentDescription = label },
            decorationBox = { innerTextField ->
              Box {
                // the real text field, invisible under the boxes: keeps the cursor, long-press paste and selection
                Box(Modifier.matchParentSize().alpha(0f)) { innerTextField() }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val boxes = codeBoxes(value)
                    boxes.forEachIndexed { i, digit ->
                        val current = i == value.length.coerceAtMost(CODE_LENGTH - 1) && enabled
                        val color = when {
                            error != null -> MaterialTheme.colorScheme.error
                            current -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Box(
                            Modifier.width(44.dp).height(56.dp).border(Buttons.border, color, RoundedCornerShape(Buttons.radius)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(digit?.toString() ?: "", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
              }
            },
        )
        if (error != null) {
            Text(
                error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("${tag}_error"),
            )
        }
    }
}
