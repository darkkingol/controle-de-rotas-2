package com.controlederotas2.app.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateManagerTest {

    @Test
    fun `version comparison accepts newer patch minor and major`() {
        assertTrue(isNewerVersion("0.3.1", "0.3.0"))
        assertTrue(isNewerVersion("0.4.0", "0.3.9"))
        assertTrue(isNewerVersion("1.0.0", "0.9.9"))
        assertTrue(isNewerVersion("v0.3.1", "0.3.0"))
    }

    @Test
    fun `version comparison rejects same older and empty versions`() {
        assertFalse(isNewerVersion("0.3.0", "0.3.0"))
        assertFalse(isNewerVersion("0.2.9", "0.3.0"))
        assertFalse(isNewerVersion("0.3", "0.3.0"))
        assertFalse(isNewerVersion("abc", "0.3.0"))
        assertFalse(isNewerVersion("1.0.0", ""))
    }

    @Test
    fun `version comparison handles uneven segments`() {
        assertTrue(isNewerVersion("0.3.0.1", "0.3.0"))
        assertFalse(isNewerVersion("0.3.0", "0.3.0.1"))
    }

    @Test
    fun `parse version strips prefix and prerelease suffix`() {
        assertEquals(listOf(1, 2, 3), parseVersion("v1.2.3-beta"))
        assertEquals(listOf(0, 3), parseVersion(" 0.3 "))
        assertEquals(emptyList<Int>(), parseVersion("dev"))
    }

    @Test
    fun `pick apk asset returns first apk ignoring other files`() {
        val release = LatestRelease(
            tagName = "v0.4.0",
            assets = listOf(
                ReleaseAsset("notes.txt", "https://github.com/x/y/releases/download/v0.4.0/notes.txt"),
                ReleaseAsset("app.apk", "https://github.com/x/y/releases/download/v0.4.0/app.apk"),
                ReleaseAsset("other.apk", "https://github.com/x/y/releases/download/v0.4.0/other.apk")
            )
        )
        assertEquals("app.apk", pickApkAsset(release)?.name)
    }

    @Test
    fun `pick apk asset returns null when no apk exists`() {
        val release = LatestRelease(
            tagName = "v0.4.0",
            assets = listOf(ReleaseAsset("notes.txt", "https://github.com/x/y/notes.txt"))
        )
        assertNull(pickApkAsset(release))
    }

    @Test
    fun `download url accepts only github hosts`() {
        assertTrue(
            isTrustedDownloadUrl(
                "https://github.com/darkkingol/controle-de-rotas-2/releases/download/v0.3.0/app.apk"
            )
        )
        assertTrue(
            isTrustedDownloadUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/1/app.apk"
            )
        )
        assertFalse(isTrustedDownloadUrl("https://github.com.evil.example/app.apk"))
        assertFalse(isTrustedDownloadUrl("https://evilgithubusercontent.com/app.apk"))
        assertFalse(isTrustedDownloadUrl("http://github.com/app.apk"))
        assertFalse(isTrustedDownloadUrl("not a url"))
    }
}
