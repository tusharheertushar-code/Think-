package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ParthRepository(private val context: Context) {

    private val practicePrefs = context.getSharedPreferences(PREFS_PRACTICE, Context.MODE_PRIVATE)
    private val vedaPrefs = context.getSharedPreferences(PREFS_VEDAS, Context.MODE_PRIVATE)
    private val appPrefs = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE)

    private val mediaDir: File = File(context.filesDir, MEDIA_DIR_NAME).apply {
        if (!exists()) mkdirs()
    }
    private val mediaIndexFile: File = File(context.filesDir, MEDIA_INDEX_FILE)

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun loadCompletedPracticeMask(): Int {
        val savedDate = practicePrefs.getString(KEY_DATE, "")
        return if (savedDate == todayKey()) practicePrefs.getInt(KEY_COMPLETED, 0) else 0
    }

    fun setPracticeCompleted(index: Int, done: Boolean): Int {
        val currentMask = loadCompletedPracticeMask()
        val updated = if (done) {
            currentMask or (1 shl index)
        } else {
            currentMask and (1 shl index).inv()
        }
        practicePrefs.edit()
            .putString(KEY_DATE, todayKey())
            .putInt(KEY_COMPLETED, updated)
            .apply()
        return updated
    }

    fun resetTodayPractice(): Int {
        practicePrefs.edit()
            .putString(KEY_DATE, todayKey())
            .putInt(KEY_COMPLETED, 0)
            .apply()
        return 0
    }

    fun loadStudiedVedaIds(): Set<String> =
        vedaPrefs.getStringSet(KEY_STUDIED_IDS, emptySet())?.toSet() ?: emptySet()

    fun toggleStudiedVeda(lessonId: String): Set<String> {
        val current = loadStudiedVedaIds().toMutableSet()
        if (!current.add(lessonId)) {
            current.remove(lessonId)
        }
        vedaPrefs.edit().putStringSet(KEY_STUDIED_IDS, current).apply()
        return current
    }

    fun loadBookmarkedVedaIds(): Set<String> =
        vedaPrefs.getStringSet(KEY_BOOKMARK_IDS, emptySet())?.toSet() ?: emptySet()

    fun toggleBookmarkedVeda(lessonId: String): Set<String> {
        val current = loadBookmarkedVedaIds().toMutableSet()
        if (!current.add(lessonId)) {
            current.remove(lessonId)
        }
        vedaPrefs.edit().putStringSet(KEY_BOOKMARK_IDS, current).apply()
        return current
    }

    fun loadLanguageMode(): LanguageMode {
        val raw = appPrefs.getString(KEY_LANG_MODE, LanguageMode.BOTH.name)
        return runCatching { LanguageMode.valueOf(raw ?: LanguageMode.BOTH.name) }
            .getOrDefault(LanguageMode.BOTH)
    }

    fun saveLanguageMode(mode: LanguageMode) {
        appPrefs.edit().putString(KEY_LANG_MODE, mode.name).apply()
    }

    suspend fun loadMediaItems(): List<MediaItem> = withContext(Dispatchers.IO) {
        if (!mediaIndexFile.exists()) return@withContext emptyList()
        runCatching {
            val raw = mediaIndexFile.readText(Charsets.UTF_8)
            val jsonArray = JSONArray(raw)
            buildList {
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val name = obj.optString("name")
                    val mimeType = obj.optString("mimeType")
                    val sizeBytes = obj.optLong("sizeBytes", 0L)
                    val addedAt = obj.optLong("addedAtMillis", 0L)
                    if (id.isNotBlank() && mediaFileFor(id).exists()) {
                        add(MediaItem(id, name.ifBlank { "Imported media" }, mimeType, sizeBytes, addedAt))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun mediaFileFor(id: String): File = File(mediaDir, id)

    fun resolveDisplayName(uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0 && cursor.moveToFirst()) {
                    val value = cursor.getString(index)
                    if (!value.isNullOrBlank()) return value.trim()
                }
            }
        return "Imported media"
    }

    fun resolveMimeType(uri: Uri, displayName: String): String? {
        val fromResolver = context.contentResolver.getType(uri)
        if (!fromResolver.isNullOrBlank() && (fromResolver.startsWith("audio/") || fromResolver.startsWith("video/"))) {
            return fromResolver
        }
        return mimeTypeFromName(displayName)
    }

    fun mimeTypeFromName(name: String): String? {
        val lower = name.lowercase(Locale.ROOT)
        return when {
            lower.endsWith(".mp3") ||
                lower.endsWith(".m4a") ||
                lower.endsWith(".wav") ||
                lower.endsWith(".ogg") ||
                lower.endsWith(".flac") ||
                lower.endsWith(".aac") ||
                lower.endsWith(".opus") -> "audio/*"

            lower.endsWith(".mp4") ||
                lower.endsWith(".mkv") ||
                lower.endsWith(".webm") ||
                lower.endsWith(".mov") ||
                lower.endsWith(".3gp") -> "video/*"

            else -> null
        }
    }

    suspend fun importMedia(uri: Uri, name: String, mimeType: String): Result<MediaItem> =
        withContext(Dispatchers.IO) {
            val id = UUID.randomUUID().toString()
            val destination = mediaFileFor(id)
            try {
                if (!mediaDir.exists()) mediaDir.mkdirs()
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: throw IOException("Unable to open selected file")
                var bytesCopied = 0L
                inputStream.use { input ->
                    FileOutputStream(destination).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            bytesCopied += read
                        }
                        output.flush()
                    }
                }
                if (bytesCopied == 0L) {
                    destination.delete()
                    return@withContext Result.failure(IOException("Selected file is empty"))
                }
                val item = MediaItem(
                    id = id,
                    name = name,
                    mimeType = mimeType,
                    sizeBytes = bytesCopied,
                    addedAtMillis = System.currentTimeMillis(),
                )
                val updated = listOf(item) + loadMediaItems()
                persistMediaItems(updated)
                Result.success(item)
            } catch (e: Exception) {
                destination.delete()
                Result.failure(e)
            }
        }

    suspend fun removeMedia(item: MediaItem): List<MediaItem> = withContext(Dispatchers.IO) {
        val file = mediaFileFor(item.id)
        if (file.exists()) {
            file.delete()
        }
        val updated = loadMediaItems().filterNot { it.id == item.id }
        persistMediaItems(updated)
        updated
    }

    private fun persistMediaItems(items: List<MediaItem>) {
        val array = JSONArray()
        for (item in items) {
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("mimeType", item.mimeType)
                    put("sizeBytes", item.sizeBytes)
                    put("addedAtMillis", item.addedAtMillis)
                }
            )
        }
        mediaIndexFile.writeText(array.toString(), Charsets.UTF_8)
    }

    companion object {
        private const val PREFS_PRACTICE = "daily-practice"
        private const val PREFS_VEDAS = "veda-study"
        private const val PREFS_APP = "parth-preferences"
        private const val KEY_DATE = "date"
        private const val KEY_COMPLETED = "completed"
        private const val KEY_STUDIED_IDS = "studied_ids"
        private const val KEY_BOOKMARK_IDS = "bookmark_ids"
        private const val KEY_LANG_MODE = "language_mode"
        private const val MEDIA_DIR_NAME = "media"
        private const val MEDIA_INDEX_FILE = "media_index.json"
    }
}
