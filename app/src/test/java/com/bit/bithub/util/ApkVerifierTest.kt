package com.bit.bithub.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkVerifierTest {

    @Test
    fun acceptsExactMatch() {
        assertTrue(ApkVerifier.packageMatches("com.bit.bitdelta", "com.bit.bitdelta"))
    }

    @Test
    fun rejectsDifferentPackage() {
        assertFalse(ApkVerifier.packageMatches("com.evil.app", "com.bit.bitdelta"))
    }

    @Test
    fun rejectsCaseDifferenceAndPrefix() {
        assertFalse(ApkVerifier.packageMatches("com.bit.BitDelta", "com.bit.bitdelta"))
        assertFalse(ApkVerifier.packageMatches("com.bit.bitdelta.evil", "com.bit.bitdelta"))
    }

    @Test
    fun failsClosedWhenCatalogHasNoPackage() {
        assertFalse(ApkVerifier.packageMatches("com.bit.bitdelta", null))
        assertFalse(ApkVerifier.packageMatches("com.bit.bitdelta", ""))
    }

    @Test
    fun failsClosedWhenApkUnreadable() {
        assertFalse(ApkVerifier.packageMatches(null, "com.bit.bitdelta"))
        assertFalse(ApkVerifier.packageMatches("", "com.bit.bitdelta"))
    }
}
