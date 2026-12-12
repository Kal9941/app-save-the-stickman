package com.kal9941.forca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.kal9941.forca.navigation.ForcaNavHost
import com.kal9941.forca.ui.components.NoticeHost
import com.kal9941.forca.ui.components.NoticeState
import com.kal9941.forca.ui.theme.ForcaTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ForcaApp).container
        setContent {
            ForcaTheme {
                val notices = remember { NoticeState() }
                // Automation ids reach the UiAutomator tree only with this switch at the root ([R-SELECTOR]).
                Box(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                    ForcaNavHost(container, notices)
                    NoticeHost(notices)
                }
            }
        }
    }
}
