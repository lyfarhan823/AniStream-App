package `in`.anistreamhindi.app.data.local

import android.content.Context
import `in`.anistreamhindi.app.data.model.LocalWatchEntry
import `in`.anistreamhindi.app.data.model.UserRole
import `in`.anistreamhindi.app.data.model.UserSession
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("anistream_prefs", Context.MODE_PRIVATE)

    fun getVoterId(): String {
        val existing = prefs.getString(KEY_VOTER_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val created = "voter_${UUID.randomUUID()}"
        prefs.edit().putString(KEY_VOTER_ID, created).apply()
        return created
    }

    fun saveSession(session: UserSession) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putString(KEY_REFRESH_TOKEN, session.refreshToken)
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_DISPLAY_NAME, session.displayName)
            .putString(KEY_AVATAR_URL, session.avatarUrl ?: "")
            .putString(KEY_ROLE, session.role.key)
            .apply()
    }

    fun loadSession(): UserSession? {
        val access = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        if (access.isBlank() || userId.isBlank()) return null
        return UserSession(
            accessToken = access,
            refreshToken = prefs.getString(KEY_REFRESH_TOKEN, "").orEmpty(),
            userId = userId,
            email = prefs.getString(KEY_EMAIL, "").orEmpty(),
            displayName = prefs.getString(KEY_DISPLAY_NAME, "Anime Fan").orEmpty(),
            avatarUrl = prefs.getString(KEY_AVATAR_URL, null)?.takeIf { it.isNotBlank() },
            role = UserRole.from(prefs.getString(KEY_ROLE, "user"))
        )
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_EMAIL)
            .remove(KEY_DISPLAY_NAME)
            .remove(KEY_AVATAR_URL)
            .remove(KEY_ROLE)
            .apply()
    }

    fun getDismissedPopupVersion(): String = prefs.getString(KEY_DISMISSED_POPUP, "").orEmpty()

    fun setDismissedPopupVersion(version: String) {
        prefs.edit().putString(KEY_DISMISSED_POPUP, version).apply()
    }

    fun getLocalWatchHistory(): List<LocalWatchEntry> {
        val raw = prefs.getString(KEY_WATCH_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        LocalWatchEntry(
                            animeId = o.optString("animeId"),
                            title = o.optString("title"),
                            thumbnailUrl = o.optString("thumbnailUrl"),
                            episodeNumber = o.optInt("episodeNumber", 1),
                            language = o.optString("language", "Hindi"),
                            timestampMs = o.optLong("timestampMs", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.timestampMs }
        }.getOrDefault(emptyList())
    }

    fun saveWatchEntry(entry: LocalWatchEntry) {
        val current = getLocalWatchHistory()
            .filterNot { it.animeId == entry.animeId && it.episodeNumber == entry.episodeNumber }
            .toMutableList()
        current.add(0, entry)
        val trimmed = current.take(40)
        val arr = JSONArray()
        trimmed.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("animeId", e.animeId)
                    put("title", e.title)
                    put("thumbnailUrl", e.thumbnailUrl)
                    put("episodeNumber", e.episodeNumber)
                    put("language", e.language)
                    put("timestampMs", e.timestampMs)
                }
            )
        }
        prefs.edit().putString(KEY_WATCH_HISTORY, arr.toString()).apply()
    }

    companion object {
        private const val KEY_VOTER_ID = "voter_id"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_AVATAR_URL = "avatar_url"
        private const val KEY_ROLE = "role"
        private const val KEY_DISMISSED_POPUP = "dismissed_popup_version"
        private const val KEY_WATCH_HISTORY = "local_watch_history"
    }
}
