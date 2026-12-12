package com.kal9941.forca.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.kal9941.forca.ui.theme.Spacing

/** Whole-screen loading, drawn at one fixed point by the navigation root. */
@Composable
fun LoadingScreen(tag: String) {
    RuledPaper {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.testTag(tag))
        }
    }
}

/** Loading inside a part of a screen. */
@Composable
fun LoadingSection(tag: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(Spacing.xl), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.testTag(tag))
    }
}
