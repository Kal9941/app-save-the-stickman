package com.kal9941.forca.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing
import kotlinx.coroutines.delay

enum class NoticeKind { Success, Info, Offline, Error }

data class Notice(val kind: NoticeKind, val text: String, val id: Long = System.nanoTime())

/** One friendly notice at a time, from the app root ([R-UISTD]: action confirmation). */
@Stable
class NoticeState {
    var current by mutableStateOf<Notice?>(null)
        private set

    fun success(text: String) = show(NoticeKind.Success, text)
    fun info(text: String) = show(NoticeKind.Info, text)
    fun offline(text: String) = show(NoticeKind.Offline, text)
    fun error(text: String) = show(NoticeKind.Error, text)

    /** Every notice is also logged (`event notice error Não deu pra …`): the texts are fixed pt-BR copy, no server data. */
    private fun show(kind: NoticeKind, text: String) {
        current = Notice(kind, text)
        ForcaLog.event("notice", kind.name.lowercase(), text)
    }
    fun dismiss() { current = null }
}

/** Colored strip at the top of the screen, below the status bar (operator 2026-12-14); disappears after 3.5 s. */
@Composable
fun BoxScope.NoticeHost(state: NoticeState) {
    val notice = state.current ?: return
    LaunchedEffect(notice.id) {
        delay(3_500)
        state.dismiss()
    }
    val (bg: Color, fg: Color) = when (notice.kind) {
        NoticeKind.Success -> ForcaThemeExt.colors.success to MaterialTheme.colorScheme.surface
        NoticeKind.Info -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        NoticeKind.Offline -> MaterialTheme.colorScheme.onBackground to MaterialTheme.colorScheme.background
        NoticeKind.Error -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
    }
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(Spacing.lg)
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(Buttons.radius))
            .padding(Spacing.lg)
            .testTag("notice_${notice.kind.name.lowercase()}"),
    ) {
        Text(notice.text, color = fg, style = MaterialTheme.typography.bodyMedium)
    }
}
