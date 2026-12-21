package com.kal9941.forca

import com.kal9941.forca.ui.screens.update.StoreLink
import com.kal9941.forca.ui.screens.update.storeLinks
import kotlin.test.Test
import kotlin.test.assertEquals

class StoreLinksTest {
    @Test
    fun playAppFirstThenTheWebPage() = assertEquals(
        listOf(
            // aimed at the Play app: a bare market:// opens Xiaomi's own store chooser
            StoreLink("market://details?id=com.kal9941.forca", "com.android.vending"),
            StoreLink("https://play.google.com/store/apps/details?id=com.kal9941.forca", null),
        ),
        storeLinks("com.kal9941.forca"),
    )
}
