package com.kal9941.forca

import com.kal9941.forca.navigation.screenName
import kotlin.test.Test
import kotlin.test.assertEquals

class ScreenNameTest {
    @Test
    fun routeBecomesScreenName() {
        assertEquals("Home", screenName("com.kal9941.forca.navigation.HomeRoute"))
        assertEquals("Offline", screenName("com.kal9941.forca.navigation.OfflineRoute/{from}"))
        assertEquals("?", screenName(null))
    }
}
