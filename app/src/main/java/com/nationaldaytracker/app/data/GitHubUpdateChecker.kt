package com.nationaldaytracker.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpToDate(
        val currentVersion: String,
        val latestVersion: String,
        val releaseUrl: String
    ) : UpdateCheckResult

    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val releaseName: String,
        val releaseNotes: String,
        val releaseUrl: String,
        val apkDownloadUrl: String?
    ) : UpdateCheckResult

    data class Error(val message: String) : UpdateCheckResult
}

object GitHubUpdateChecker {

    private val REPO_PATTERN = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

    fun normalizeRepo(input: String): String {
        val trimmed = input.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .trim('/')
            .removeSuffix(".git")
        return trimmed
    }

    suspend fun checkLatestRelease(
        repoInput: String,
        currentVersion: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val repo = normalizeRepo(repoInput)
        if (!REPO_PATTERN.matches(repo)) {
            return@withContext UpdateCheckResult.Error(
                "Enter a valid GitHub repository in owner/repo format (e.g. username/national-day-tracker)."
            )
        }

        val endpoint = "https://api.github.com/repos/$repo/releases/latest"
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "NationalDayTracker-Android/$currentVersion")
            }

            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    parseReleaseJson(body, currentVersion)
                }
                HttpURLConnection.HTTP_NOT_FOUND -> UpdateCheckResult.Error(
                    "No published release found for $repo. Make sure the repository is public and has at least one GitHub Release."
                )
                403 -> UpdateCheckResult.Error(
                    "GitHub API rate limit reached or repository access denied. Please try again later."
                )
                else -> UpdateCheckResult.Error(
                    "GitHub returned HTTP $code while checking $repo."
                )
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                "Could not reach GitHub (${e.localizedMessage ?: "network error"})."
            )
        } finally {
            connection?.disconnect()
        }
    }

    fun parseReleaseJson(jsonBody: String, currentVersion: String): UpdateCheckResult {
        return try {
            val obj = JSONObject(jsonBody)
            val tagName = obj.optString("tag_name").trim()
            if (tagName.isBlank()) {
                return UpdateCheckResult.Error("Latest GitHub release is missing a version tag.")
            }
            val releaseName = obj.optString("name").ifBlank { tagName }
            val releaseNotes = obj.optString("body").trim()
            val htmlUrl = obj.optString("html_url").trim()

            var apkUrl: String? = null
            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val assetName = asset.optString("name").lowercase()
                    if (assetName.endsWith(".apk")) {
                        apkUrl = asset.optString("browser_download_url").takeIf { it.isNotBlank() }
                        break
                    }
                }
            }

            if (isNewerVersion(tagName, currentVersion)) {
                UpdateCheckResult.UpdateAvailable(
                    currentVersion = currentVersion,
                    latestVersion = tagName,
                    releaseName = releaseName,
                    releaseNotes = releaseNotes,
                    releaseUrl = htmlUrl,
                    apkDownloadUrl = apkUrl
                )
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersion = currentVersion,
                    latestVersion = tagName,
                    releaseUrl = htmlUrl
                )
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error("Failed to parse GitHub release metadata.")
        }
    }

    /**
     * Compares semantic versions like "v1.3.0" vs "1.2.0". Returns true if [latestTag] > [currentVersion].
     */
    fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val latestParts = parseVersionParts(latestTag)
        val currentParts = parseVersionParts(currentVersion)
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-")
        return cleaned.split(".").map { segment ->
            segment.filter { it.isDigit() }.toIntOrNull() ?: 0
        }
    }
}
