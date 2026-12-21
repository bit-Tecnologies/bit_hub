package com.bit.bithub.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class UpdateInfoTest {

    private fun info(name: String, code: Int?) = UpdateInfo(
        versionName = name,
        versionCode = code,
        changelog = "",
        downloadUrl = "https://example.com/a.apk",
        fileName = "a.apk",
        fileSize = 1L,
    )

    @Test
    fun `ignoreKey is the version code so a hotfix with the same name is not skipped`() {
        val ignored = info("0.0.2.14", 16).ignoreKey
        val hotfix = info("0.0.2.14", 17).ignoreKey

        assertNotEquals(ignored, hotfix)
    }

    @Test
    fun `ignoreKey falls back to the name when the code is unknown`() {
        assertEquals("0.0.2.14", info("0.0.2.14", null).ignoreKey)
    }

    @Test
    fun `displayVersion shows the name with the code`() {
        assertEquals("0.0.2.14 (17)", info("0.0.2.14", 17).displayVersion)
        assertEquals("0.0.2.14", info("0.0.2.14", null).displayVersion)
    }
}
