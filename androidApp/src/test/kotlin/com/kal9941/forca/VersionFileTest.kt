package com.kal9941.forca

import java.io.File
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** `version.properties` is the single source of the app version: 4 parts (feature.fix.change), code +1 per bump. */
class VersionFileTest {
    private val props = Properties().apply { File("../version.properties").inputStream().use(::load) }

    @Test
    fun buildReadsTheVersionFile() {
        val name = props.getProperty("versionName")
        val code = props.getProperty("versionCode").toInt()
        assertTrue(Regex("""^\d+\.\d+\.\d+\.[1-9]\d*$""").matches(name), "4 parts, last from 1: $name")
        assertTrue(code >= 2, "versionCode $code")
        assertEquals(name, BuildConfig.VERSION_NAME)
        assertEquals(code, BuildConfig.VERSION_CODE)
    }
}
