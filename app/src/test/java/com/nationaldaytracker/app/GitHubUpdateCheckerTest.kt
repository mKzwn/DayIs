package com.nationaldaytracker.app

import com.nationaldaytracker.app.data.GitHubUpdateChecker
import com.nationaldaytracker.app.data.UpdateCheckResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateCheckerTest {

    @Test
    fun normalizesGitHubRepoInputs() {
        assertEquals("octocat/national-day-tracker", GitHubUpdateChecker.normalizeRepo("octocat/national-day-tracker"))
        assertEquals("octocat/national-day-tracker", GitHubUpdateChecker.normalizeRepo("https://github.com/octocat/national-day-tracker.git"))
        assertEquals("octocat/national-day-tracker", GitHubUpdateChecker.normalizeRepo("github.com/octocat/national-day-tracker/"))
    }

    @Test
    fun comparesSemanticVersionsAccurately() {
        assertTrue(GitHubUpdateChecker.isNewerVersion("v1.3.0", "1.2.0"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("2.0.0", "1.9.9"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("v1.2.1", "1.2.0"))
        assertFalse(GitHubUpdateChecker.isNewerVersion("v1.2.0", "1.2.0"))
        assertFalse(GitHubUpdateChecker.isNewerVersion("v1.1.5", "1.2.0"))
    }

    @Test
    fun parsesGitHubReleaseJsonWithApkAsset() {
        val sampleJson = """
            {
              "tag_name": "v1.3.0",
              "name": "Version 1.3.0",
              "body": "Added more National Months and dark theme polish.",
              "html_url": "https://github.com/example/national-day-tracker/releases/tag/v1.3.0",
              "assets": [
                {
                  "name": "NationalDayTracker.apk",
                  "browser_download_url": "https://github.com/example/national-day-tracker/releases/download/v1.3.0/NationalDayTracker.apk"
                }
              ]
            }
        """.trimIndent()

        val result = GitHubUpdateChecker.parseReleaseJson(sampleJson, "1.2.0")
        assertTrue(result is UpdateCheckResult.UpdateAvailable)
        val available = result as UpdateCheckResult.UpdateAvailable
        assertEquals("v1.3.0", available.latestVersion)
        assertEquals(
            "https://github.com/example/national-day-tracker/releases/download/v1.3.0/NationalDayTracker.apk",
            available.apkDownloadUrl
        )

        val upToDate = GitHubUpdateChecker.parseReleaseJson(sampleJson, "1.3.0")
        assertTrue(upToDate is UpdateCheckResult.UpToDate)
    }
}
