package com.kal9941.forca

import com.kal9941.forca.shared.auth.qaGuideSeen
import com.kal9941.forca.shared.auth.QA_EXTRA_GUIDE
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.kal9941.forca.navigation.ForcaNavHost
import com.kal9941.forca.shared.auth.QA_EXTRA_EMAIL
import com.kal9941.forca.shared.auth.QA_EXTRA_GUEST
import com.kal9941.forca.shared.auth.QA_EXTRA_PASSWORD
import com.kal9941.forca.shared.auth.QaCommand
import com.kal9941.forca.shared.auth.parseQaCommand
import com.kal9941.forca.shared.auth.QA_EXTRA_NOTIFY
import com.kal9941.forca.shared.auth.parseQaNotify
import com.kal9941.forca.shared.auth.QA_EXTRA_MIN_VERSION
import com.kal9941.forca.shared.auth.parseQaMinVersion
import com.kal9941.forca.ui.components.NoticeHost
import com.kal9941.forca.ui.components.NoticeState
import com.kal9941.forca.ui.language.heldLanguage
import com.kal9941.forca.ui.language.override
import com.kal9941.forca.ui.screens.update.UpdateRequiredScreen
import com.kal9941.forca.ui.theme.ForcaTheme
import com.kal9941.forca.ui.theme.applySystemBars
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    /** Before the first frame, so a held language never shows another one first (R6-09). */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        heldLanguage(BuildConfig.LANGUAGES_ENABLED)?.let { applyOverrideConfiguration(it.override()) }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as ForcaApp).container
        applySystemBars(container.theme.darkMode.value)
        if (savedInstanceState == null) {
            qaCommand(intent)?.let(container.session::request)
            qaGuide(intent)?.let(container.guide::set)
            if (qaNotify(intent)) container.reminderScheduler.runNow()
            qaMinVersion(intent)?.let { container.versionGate.qaMinimum = it }
        }
        setContent {
            val dark by container.theme.darkMode.collectAsStateWithLifecycle()
            LaunchedEffect(dark) { applySystemBars(dark) }
            val outdated by container.versionGate.blocked.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            // start and every return from the background (R6-06)
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { scope.launch { container.versionGate.check() } }
            ForcaTheme(darkTheme = dark) {
                val notices = remember { NoticeState() }
                // Automation ids reach the UiAutomator tree only with this switch at the root ([R-SELECTOR]).
                Box(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                    // replaces the whole navigation (open dialogs included), so nothing under it can be reached
                    if (outdated) UpdateRequiredScreen(notices) else ForcaNavHost(container, notices)
                    NoticeHost(notices)
                }
            }
        }
    }

    /**
     * The suite relaunches the running app with new extras (D-36). `recreate()` would keep the
     * ViewModels (Home would not reload), so restart the task: the new instance's onCreate queues the command.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (qaNotify(intent)) (application as ForcaApp).container.reminderScheduler.runNow()
        // onResume follows and runs the check
        qaMinVersion(intent)?.let { (application as ForcaApp).container.versionGate.qaMinimum = it }
        qaGuide(intent)?.let((application as ForcaApp).container.guide::set)
        if (qaCommand(intent) == null) return
        finish()
        startActivity(Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }

    private fun qaNotify(intent: Intent?): Boolean =
        parseQaNotify(mapOf(QA_EXTRA_NOTIFY to intent?.getStringExtra(QA_EXTRA_NOTIFY)), BuildConfig.QA_LOGIN_ENABLED)

    private fun qaMinVersion(intent: Intent?): Int? =
        parseQaMinVersion(mapOf(QA_EXTRA_MIN_VERSION to intent?.getStringExtra(QA_EXTRA_MIN_VERSION)), BuildConfig.QA_LOGIN_ENABLED)

    private fun qaGuide(intent: Intent?): Boolean? = qaGuideSeen(
        listOf(QA_EXTRA_GUIDE, QA_EXTRA_EMAIL, QA_EXTRA_PASSWORD, QA_EXTRA_GUEST).associateWith { intent?.getStringExtra(it) },
        BuildConfig.QA_LOGIN_ENABLED,
    )

    private fun qaCommand(intent: Intent?): QaCommand? = parseQaCommand(
        listOf(QA_EXTRA_EMAIL, QA_EXTRA_PASSWORD, QA_EXTRA_GUEST).associateWith { intent?.getStringExtra(it) },
        BuildConfig.QA_LOGIN_ENABLED,
    )
}
