package com.kal9941.forca.ui.screens.nickname

import androidx.annotation.StringRes
import com.kal9941.forca.R
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.profile.NicknameEditor
import com.kal9941.forca.shared.profile.NicknameMode
import com.kal9941.forca.shared.profile.NicknameResult
import com.kal9941.forca.shared.profile.nicknameMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Text under the "Apelido" field for a result that keeps the dialog open; null for the rest. */
@StringRes
fun nicknameErrorRes(result: NicknameResult): Int? = when (result) {
    is NicknameResult.Invalid -> R.string.nickname_error_invalid
    NicknameResult.Taken -> R.string.nickname_error_taken
    NicknameResult.NotAllowed -> R.string.nickname_error_not_allowed
    is NicknameResult.Saved, NicknameResult.LoginRequired, NicknameResult.NoChangesLeft, is NicknameResult.Failed -> null
}

/** One-shot outcome shown as a notice; field errors stay in [NicknameUi.error]. [StoreSoon]: "Ver na loja" before R6-07. */
enum class NicknameNotice { Saved, Offline, Failed, StoreSoon }

/**
 * The nickname dialog (spec §6.4, artboard 19) for Settings, Home and Ranking: one save at a time;
 * field errors keep it open, anything else closes it with a notice.
 */
class NicknameFlow(
    private val scope: CoroutineScope,
    private val editor: NicknameEditor,
    /** The server's free-change count after a save (D-44), for the screen that opened the dialog. */
    private val onCount: (Int) -> Unit = {},
    private val onSaved: suspend (String) -> Unit,
) {
    private val _ui = MutableStateFlow(NicknameUi())
    val ui: StateFlow<NicknameUi> = _ui.asStateFlow()

    private val _events = Channel<NicknameNotice>(Channel.BUFFERED)
    val events: ReceiveChannel<NicknameNotice> = _events

    /**
     * [current] pre-fills the field and switches the title to "Trocar apelido". A change opens with the
     * free-change note while one is left, or as the paid dialog when none is (D-44, mockups 42/43).
     */
    fun open(current: String?, changesLeft: Int = 1) {
        if (_ui.value.open) return
        _ui.value = when (nicknameMode(current, changesLeft)) {
            NicknameMode.Paid -> NicknameUi(open = true, initial = current, paid = true)
            NicknameMode.FreeChange -> NicknameUi(open = true, initial = current, freeChangeNote = true)
            NicknameMode.Choose, NicknameMode.Change -> NicknameUi(open = true, initial = current)
        }
    }

    /** The operator refused the nickname (R6-08, mockup 71): choosing another one is free. */
    fun openRemoved() {
        if (!_ui.value.open) _ui.value = NicknameUi(open = true, removed = true)
    }

    /** "Ver na loja": the Play purchase ships with R6-07; until then a notice says so. */
    fun openStore() {
        if (!_ui.value.paid) return
        _ui.value = NicknameUi()
        _events.trySend(NicknameNotice.StoreSoon)
    }

    /** The field changed: the old field error no longer applies. */
    fun edited() = _ui.update { it.copy(error = null) }

    fun dismiss() {
        if (!_ui.value.saving) _ui.value = NicknameUi()
    }

    fun save(raw: String) {
        if (_ui.value.saving || !_ui.value.open) return
        _ui.update { it.copy(saving = true, error = null) }
        scope.launch {
            when (val result = editor.save(raw)) {
                is NicknameResult.Saved -> {
                    _ui.value = NicknameUi()
                    onCount(result.changesLeft)
                    _events.trySend(NicknameNotice.Saved) // at once: the screen's reload may take a round trip
                    onSaved(result.nickname)
                }
                is NicknameResult.Failed -> {
                    _ui.update { it.copy(saving = false) } // keep what was typed: try again
                    _events.trySend(if (result.error == AppError.Offline) NicknameNotice.Offline else NicknameNotice.Failed)
                }
                NicknameResult.NoChangesLeft -> { // the count on this phone was stale: the paid dialog
                    _ui.value = NicknameUi(open = true, initial = _ui.value.initial, paid = true)
                    onCount(0)
                }
                NicknameResult.LoginRequired -> { // session became a guest: nothing to save here
                    _ui.value = NicknameUi()
                    _events.trySend(NicknameNotice.Failed)
                }
                else -> _ui.update { it.copy(saving = false, error = result) }
            }
        }
    }
}

/** [error] is a result with a field message ([nicknameErrorRes] not null). */
data class NicknameUi(
    val open: Boolean = false,
    val initial: String? = null,
    val saving: Boolean = false,
    val error: NicknameResult? = null,
    /** "Esta é sua troca grátis…" under the field (mockup 42). */
    val freeChangeNote: Boolean = false,
    /** "Trocar de apelido é pago" instead of the field (mockup 43). */
    val paid: Boolean = false,
    /** "Seu apelido foi removido" as title and body (mockup 71). */
    val removed: Boolean = false,
)
