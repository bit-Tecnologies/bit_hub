package com.bit.bithub.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadPolicyTest {

    private val good =
        "https://github.com/bit-Tecnologies/bit_delta/releases/download/v0.0.1.1alpha/bitdelta-2-v0.0.1.1-release.apk"

    @Test
    fun acceptsReleaseOfOrganizationRepository() {
        assertTrue(DownloadPolicy.isTrustedApkUrl(good))
    }

    @Test
    fun acceptsNewRepositoryWithoutHubChange() {
        assertTrue(
            DownloadPolicy.isTrustedApkUrl(
                "https://github.com/bit-Tecnologies/bit_new_app/releases/download/v1.0.0/newapp-1-v1.0.0-release.apk",
            ),
        )
    }

    @Test
    fun rejectsNullAndBlank() {
        assertFalse(DownloadPolicy.isTrustedApkUrl(null))
        assertFalse(DownloadPolicy.isTrustedApkUrl(""))
        assertFalse(DownloadPolicy.isTrustedApkUrl("   "))
    }

    @Test
    fun rejectsPlainHttp() {
        assertFalse(DownloadPolicy.isTrustedApkUrl(good.replace("https://", "http://")))
    }

    @Test
    fun rejectsForeignOrganization() {
        assertFalse(DownloadPolicy.isTrustedApkUrl(good.replace("bit-Tecnologies", "evil-org")))
    }

    @Test
    fun rejectsLookalikeHosts() {
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com.evil.com/bit-Tecnologies/x/releases/download/v1/a.apk"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://evil.com/github.com/bit-Tecnologies/x/releases/download/v1/a.apk"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://raw.githubusercontent.com/bit-Tecnologies/x/main/a.apk"))
    }

    @Test
    fun rejectsUserInfoTrick() {
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com@evil.com/bit-Tecnologies/x/releases/download/v1/a.apk"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://bit-Tecnologies@evil.com/x/releases/download/v1/a.apk"))
    }

    @Test
    fun rejectsPortAndQueryAndFragment() {
        assertFalse(DownloadPolicy.isTrustedApkUrl(good.replace("github.com", "github.com:8443")))
        assertFalse(DownloadPolicy.isTrustedApkUrl("$good?x=1"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("$good#frag"))
    }

    @Test
    fun rejectsPathTraversalAndEncoding() {
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com/bit-Tecnologies/../evil/x/releases/download/v1/a.apk"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com/bit-Tecnologies/x/releases/download/%2e%2e/a.apk"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com/bit-Tecnologies/x/releases/download/v1/%2e%2e%2fa.apk"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com/bit-Tecnologies/x/releases/download/../v1/a.apk"))
    }

    @Test
    fun rejectsBackslashAndSpaces() {
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com\\@evil.com/bit-Tecnologies/x/releases/download/v1/a.apk"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com/bit-Tecnologies/x/releases/download/v1/a b.apk"))
    }

    @Test
    fun rejectsNonApkAndNonReleasePaths() {
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com/bit-Tecnologies/x/releases/download/v1/a.zip"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com/bit-Tecnologies/x/archive/main.apk"))
        assertFalse(DownloadPolicy.isTrustedApkUrl("https://github.com/bit-Tecnologies/x/raw/main/a.apk"))
    }
}
