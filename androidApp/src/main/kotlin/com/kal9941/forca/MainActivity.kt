package com.kal9941.forca

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.kal9941.forca.ui.components.NoticeHost
import com.kal9941.forca.ui.components.NoticeState
import com.kal9941.forca.ui.theme.ForcaTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ForcaApp).container
        if (savedInstanceState == null) {
            qaCommand(intent)?.let(container.session::request)
            if (qaNotify(intent)) container.reminderScheduler.runNow()
        }
        setContent {
            val dark by container.theme.darkMode.collectAsStateWithLifecycle()
            ForcaTheme(darkTheme = dark) {
                val notices = remember { NoticeState() }
                // Automation ids reach the UiAutomator tree only with this switch at the root ([R-SELECTOR]).
                Box(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                    ForcaNavHost(container, notices)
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
        if (qaCommand(intent) == null) return
        finish()
        startActivity(Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }

    private fun qaNotify(intent: Intent?): Boolean =
        parseQaNotify(mapOf(QA_EXTRA_NOTIFY to intent?.getStringExtra(QA_EXTRA_NOTIFY)), BuildConfig.QA_LOGIN_ENABLED)

    private fun qaCommand(intent: Intent?): QaCommand? = parseQaCommand(
        listOf(QA_EXTRA_EMAIL, QA_EXTRA_PASSWORD, QA_EXTRA_GUEST).associateWith { intent?.getStringExtra(it) },
        BuildConfig.QA_LOGIN_ENABLED,
    )
}
