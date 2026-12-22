package com.kal9941.forca.ui.theme

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

// androidx.activity's own defaults: the tint behind a 3-button navigation bar on old Android versions
private val NavigationScrimLight = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val NavigationScrimDark = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

/** Edge to edge with the status and navigation bar icons following the app's own dark mode, not the phone's. */
fun ComponentActivity.applySystemBars(dark: Boolean) = enableEdgeToEdge(
    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
    navigationBarStyle = SystemBarStyle.auto(NavigationScrimLight, NavigationScrimDark) { dark },
)
