package com.family.tree.core.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppUpdaterTest {

    @Test
    fun semverComparisonHandlesPrefixesAndSuffixes() {
        assertTrue(isNewerVersion("v2.1.45", "2.1.44"))
        assertTrue(isNewerVersion("2.2.0", "2.1.44"))
        assertTrue(isNewerVersion("3.0.0", "2.9.9"))
        assertTrue(isNewerVersion("v2.1.45", "2.1.44-debug"))

        assertFalse(isNewerVersion("v2.1.44", "2.1.44"))
        assertFalse(isNewerVersion("v2.1.43", "2.1.44"))
        assertFalse(isNewerVersion("v2.1.44", "2.1.44-debug"))
    }

    @Test
    fun parseGitHubReleaseSelectsMatchingPlatformAsset() {
        val json = """
            {
              "tag_name": "v2.1.45",
              "html_url": "https://github.com/VladLerkin/family-tree-editor/releases/tag/v2.1.45",
              "body": "### What's New\n- In-app updates",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "FamilyTree-2.1.45.dmg",
                  "browser_download_url": "https://example.com/FamilyTree-2.1.45.dmg",
                  "size": 52428800
                },
                {
                  "name": "FamilyTree-2.1.45.msi",
                  "browser_download_url": "https://example.com/FamilyTree-2.1.45.msi",
                  "size": 48000000
                },
                {
                  "name": "familytree_2.1.45_amd64.deb",
                  "browser_download_url": "https://example.com/familytree_2.1.45_amd64.deb",
                  "size": 45000000
                },
                {
                  "name": "app-android-release.apk",
                  "browser_download_url": "https://example.com/app-android-release.apk",
                  "size": 25000000
                }
              ]
            }
        """.trimIndent()

        val macUpdate = parseGitHubRelease(json, "2.1.44", listOf(".dmg"))
        assertNotNull(macUpdate)
        assertEquals("2.1.45", macUpdate.version)
        assertEquals("FamilyTree-2.1.45.dmg", macUpdate.asset?.name)
        assertEquals(52428800L, macUpdate.asset?.sizeBytes)

        val windowsUpdate = parseGitHubRelease(json, "2.1.44", listOf(".msi"))
        assertNotNull(windowsUpdate)
        assertEquals("FamilyTree-2.1.45.msi", windowsUpdate.asset?.name)

        val linuxUpdate = parseGitHubRelease(json, "2.1.44", listOf(".deb"))
        assertNotNull(linuxUpdate)
        assertEquals("familytree_2.1.45_amd64.deb", linuxUpdate.asset?.name)

        val androidUpdate = parseGitHubRelease(json, "2.1.44", listOf(".apk"))
        assertNotNull(androidUpdate)
        assertEquals("app-android-release.apk", androidUpdate.asset?.name)

        // Already up to date -> null
        assertNull(parseGitHubRelease(json, "2.1.45", listOf(".dmg")))
    }

    @Test
    fun parseGitHubReleaseSkipsDraftsAndPrereleases() {
        val prereleaseJson = """
            {
              "tag_name": "v2.2.0-rc1",
              "html_url": "https://github.com/VladLerkin/family-tree-editor/releases/tag/v2.2.0-rc1",
              "draft": false,
              "prerelease": true,
              "assets": []
            }
        """.trimIndent()
        assertNull(parseGitHubRelease(prereleaseJson, "2.1.44", listOf(".dmg")))
    }
}
