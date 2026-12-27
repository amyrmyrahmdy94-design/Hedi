package com.example.core

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

data class AppUpdateInfo(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val apkFileName: String,
    val apkSizeBytes: Long,
    val releasePageUrl: String,
    val publishedAt: String = ""
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data object NotConfigured : AppUpdateUiState
    data class UpToDate(val currentVersion: String) : AppUpdateUiState
    data class UpdateAvailable(val info: AppUpdateInfo) : AppUpdateUiState
    data class Downloading(val info: AppUpdateInfo, val progressPercent: Int) : AppUpdateUiState
    data class ReadyToInstall(val info: AppUpdateInfo, val apkFile: File) : AppUpdateUiState
    data class Error(val messageFa: String) : AppUpdateUiState
}

object AppUpdateManager {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Resolves the effective GitHub repository slug:
     * user override from Settings takes priority, falling back to the slug baked into BuildConfig by CI.
     */
    fun resolveEffectiveRepo(settingsOverride: String): String {
        val fromSettings = normalizeRepoSlug(settingsOverride)
        if (fromSettings.isNotEmpty()) return fromSettings
        return normalizeRepoSlug(BuildConfig.UPDATE_GITHUB_REPO)
    }

    /**
     * Normalizes either "owner/repo" or "https://github.com/owner/repo" into "owner/repo".
     * Returns empty string if input is blank or malformed.
     */
    fun normalizeRepoSlug(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.isEmpty()) return ""
        cleaned = cleaned
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .trim('/')
            .removeSuffix(".git")
            .trim('/')
        val parts = cleaned.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) return ""
        val owner = parts[0]
        val repo = parts[1]
        val validPart = Regex("^[A-Za-z0-9._-]+$")
        return if (validPart.matches(owner) && validPart.matches(repo)) "$owner/$repo" else ""
    }

    /**
     * Compares numeric version parts (e.g., "v1.2.0" vs "1.1.9" -> true).
     */
    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = extractNumericParts(remoteTag)
        val localParts = extractNumericParts(currentVersion)
        if (remoteParts.isEmpty() || localParts.isEmpty()) return false
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }

    private fun extractNumericParts(raw: String): List<Int> {
        val match = Regex("""\d+(\.\d+)*""").find(raw) ?: return emptyList()
        return match.value.split('.').mapNotNull { it.toIntOrNull() }
    }

    suspend fun checkLatestRelease(
        repoSlug: String,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): AppUpdateUiState = withContext(Dispatchers.IO) {
        val normalized = normalizeRepoSlug(repoSlug)
        if (normalized.isEmpty()) return@withContext AppUpdateUiState.NotConfigured

        val apiUrl = "https://api.github.com/repos/$normalized/releases/latest"
        val request = Request.Builder()
            .url(apiUrl)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "HediBank-Android-Updater")
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                when (response.code) {
                    404 -> {
                        return@withContext AppUpdateUiState.Error(
                            "هنوز هیچ نسخه منتشرشده‌ای در GitHub Releases پیدا نشد یا ریپو هنوز عمومی نیست."
                        )
                    }
                    403 -> {
                        return@withContext AppUpdateUiState.Error(
                            "محدودیت موقت GitHub؛ چند دقیقه دیگر دوباره تلاش کنید."
                        )
                    }
                    !in 200..299 -> {
                        return@withContext AppUpdateUiState.Error(
                            "خطا در ارتباط با سرور آپدیت (کد ${response.code})."
                        )
                    }
                }
                val bodyStr = response.body?.string().orEmpty()
                val json = JSONObject(bodyStr)
                val tagName = json.optString("tag_name").trim()
                val releaseNotes = json.optString("body").trim()
                val htmlUrl = json.optString("html_url").trim()
                val assets = json.optJSONArray("assets")

                var apkUrl = ""
                var apkName = ""
                var apkSize = 0L
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url")
                            apkName = name
                            apkSize = asset.optLong("size", 0L)
                            break
                        }
                    }
                }

                if (tagName.isEmpty()) {
                    return@withContext AppUpdateUiState.UpToDate(currentVersionName)
                }

                if (!isNewerVersion(tagName, currentVersionName)) {
                    return@withContext AppUpdateUiState.UpToDate(currentVersionName)
                }

                if (apkUrl.isEmpty()) {
                    return@withContext AppUpdateUiState.Error(
                        "نسخه $tagName پیدا شد اما هنوز فایل APK به Release پیوست نشده است."
                    )
                }

                AppUpdateUiState.UpdateAvailable(
                    AppUpdateInfo(
                        tagName = tagName,
                        versionName = tagName.removePrefix("v").removePrefix("V"),
                        releaseNotes = releaseNotes,
                        apkDownloadUrl = apkUrl,
                        apkFileName = apkName.ifBlank { "HediBank-$tagName.apk" },
                        apkSizeBytes = apkSize,
                        releasePageUrl = htmlUrl,
                        publishedAt = json.optString("published_at").take(10)
                    )
                )
            }
        } catch (_: Exception) {
            AppUpdateUiState.Error("اتصال اینترنت برقرار نشد یا دسترسی به GitHub ممکن نیست.")
        }
    }

    /**
     * Fetches all published (non-draft) GitHub Releases so users can browse and download
     * both the latest build and previously archived versions.
     */
    suspend fun fetchReleaseHistory(repoSlug: String): Result<List<AppUpdateInfo>> = withContext(Dispatchers.IO) {
        val normalized = normalizeRepoSlug(repoSlug)
        if (normalized.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("آدرس ریپو GitHub هنوز تنظیم نشده است."))
        }
        val apiUrl = "https://api.github.com/repos/$normalized/releases?per_page=20"
        val request = Request.Builder()
            .url(apiUrl)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "HediBank-Android-Updater")
            .build()
        try {
            httpClient.newCall(request).execute().use { response ->
                when (response.code) {
                    404 -> return@withContext Result.failure(
                        IllegalStateException("بخش Releases پیدا نشد یا ریپو هنوز عمومی نیست.")
                    )
                    403 -> return@withContext Result.failure(
                        IllegalStateException("محدودیت موقت GitHub؛ چند دقیقه دیگر دوباره تلاش کنید.")
                    )
                    !in 200..299 -> return@withContext Result.failure(
                        IllegalStateException("خطا در دریافت تاریخچه نسخه‌ها (کد ${response.code}).")
                    )
                }
                val arr = JSONArray(response.body?.string().orEmpty())
                val items = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        if (obj.optBoolean("draft", false)) continue
                        val tag = obj.optString("tag_name").trim()
                        if (tag.isEmpty()) continue
                        val assets = obj.optJSONArray("assets")
                        var apkUrl = ""
                        var apkName = ""
                        var apkSize = 0L
                        if (assets != null) {
                            for (j in 0 until assets.length()) {
                                val asset = assets.optJSONObject(j) ?: continue
                                val name = asset.optString("name")
                                if (name.endsWith(".apk", ignoreCase = true)) {
                                    apkUrl = asset.optString("browser_download_url")
                                    apkName = name
                                    apkSize = asset.optLong("size", 0L)
                                    break
                                }
                            }
                        }
                        add(
                            AppUpdateInfo(
                                tagName = tag,
                                versionName = tag.removePrefix("v").removePrefix("V"),
                                releaseNotes = obj.optString("body").trim(),
                                apkDownloadUrl = apkUrl,
                                apkFileName = apkName.ifBlank { "HediBank-$tag.apk" },
                                apkSizeBytes = apkSize,
                                releasePageUrl = obj.optString("html_url").trim(),
                                publishedAt = obj.optString("published_at").take(10)
                            )
                        )
                    }
                }
                Result.success(items)
            }
        } catch (_: Exception) {
            Result.failure(IllegalStateException("اتصال اینترنت برقرار نشد یا دسترسی به GitHub ممکن نیست."))
        }
    }

    /**
     * Downloads the APK using Android DownloadManager into app-private external Downloads directory
     * (no broad storage permissions required) and reports percentage progress.
     */
    suspend fun downloadUpdateApk(
        context: Context,
        info: AppUpdateInfo,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: return@withContext Result.failure(IllegalStateException("فضای دانلود در دسترس نیست"))
            if (!dir.exists()) dir.mkdirs()

            val safeName = info.apkFileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val destFile = File(dir, safeName)
            if (destFile.exists()) destFile.delete()

            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                ?: return@withContext Result.failure(IllegalStateException("سرویس دانلود اندروید در دسترس نیست"))

            val req = DownloadManager.Request(Uri.parse(info.apkDownloadUrl))
                .setTitle("دانلود آپدیت Hedi Bank (${info.tagName})")
                .setDescription("در حال دریافت نسخه جدید برنامه...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                .setMimeType("application/vnd.android.package-archive")
                .setDestinationUri(Uri.fromFile(destFile))
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadId = manager.enqueue(req)
            onProgress(1)

            val query = DownloadManager.Query().setFilterById(downloadId)
            var lastProgress = 1
            while (true) {
                delay(450L)
                val cursor = manager.query(query)
                if (cursor == null || !cursor.moveToFirst()) {
                    cursor?.close()
                    return@withContext Result.failure(IllegalStateException("دانلود لغو شد یا ناموفق بود"))
                }
                val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val downloadedIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val status = if (statusIdx >= 0) cursor.getInt(statusIdx) else DownloadManager.STATUS_FAILED
                val downloaded = if (downloadedIdx >= 0) cursor.getLong(downloadedIdx) else 0L
                val total = if (totalIdx >= 0) cursor.getLong(totalIdx) else info.apkSizeBytes
                cursor.close()

                if (total > 0L) {
                    val pct = ((downloaded * 100L) / total).toInt().coerceIn(1, 99)
                    if (pct != lastProgress) {
                        lastProgress = pct
                        onProgress(pct)
                    }
                }

                when (status) {
                    DownloadManager.STATUS_SUCCESSFUL -> {
                        if (destFile.exists() && destFile.length() > 0L) {
                            onProgress(100)
                            return@withContext Result.success(destFile)
                        }
                        return@withContext Result.failure(IllegalStateException("فایل دانلودشده یافت نشد"))
                    }
                    DownloadManager.STATUS_FAILED -> {
                        return@withContext Result.failure(IllegalStateException("دانلود فایل آپدیت با خطا متوقف شد"))
                    }
                }
            }
            @Suppress("UNREACHABLE_CODE")
            Result.failure(IllegalStateException("خطای نامشخص در دانلود"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Launches the Android package installer prompt for a downloaded APK.
     * On Android 8+, checks Unknown App Sources permission and redirects to Settings if needed.
     * Returns true if the installer intent was launched, false if user must enable unknown sources first.
     */
    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(permIntent)
                return false
            }
        }
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        return true
    }

    fun openReleasePage(context: Context, url: String) {
        if (url.isBlank()) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
