package `in`.anistreamhindi.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnimeDto(
    val id: Long? = null,
    @SerialName("anime_id") val animeId: String = "",
    val title: String = "",
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("banner_url") val bannerUrl: String? = null,
    val description: String? = null,
    val genre: String? = null,
    val season: String? = null,
    val language: String? = null,
    val status: String? = null,
    @SerialName("created_at") val createdAt: String? = null
) {
    val safeId: String get() = animeId.ifBlank { id?.toString() ?: title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-') }

    val isMovie: Boolean
        get() {
            val s = (season ?: "").lowercase()
            val g = (genre ?: "").lowercase()
            val st = (status ?: "").lowercase()
            return s.contains("movie") || g.contains("movie") || st.contains("movie")
        }

    val isOngoing: Boolean
        get() = (status ?: "").trim().equals("ongoing", ignoreCase = true)

    val genreList: List<String>
        get() = (genre ?: "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.contains("fandub", ignoreCase = true) }

    val normalizedLanguages: List<String>
        get() {
            val raw = (language ?: "").lowercase()
            val result = mutableListOf<String>()
            if (raw.contains("hindi") || raw.contains("multi")) result.add("Hindi")
            if (raw.contains("eng") || raw.contains("multi")) result.add("English")
            if (raw.contains("jap") || raw.contains("multi")) result.add("Japanese")
            if (raw.contains("tamil") || raw.contains("multi")) result.add("Tamil")
            if (raw.contains("telug") || raw.contains("telgl") || raw.contains("multi")) result.add("Telugu")
            return result.ifEmpty { listOf("Hindi") }
        }

    val displayLanguages: String
        get() {
            val clean = normalizedLanguages.joinToString(", ")
            return clean.ifBlank { "Hindi" }
        }

    val displayPoster: String
        get() = thumbnailUrl?.takeIf { it.isNotBlank() } ?: bannerUrl.orEmpty()

    val displayBanner: String
        get() = bannerUrl?.takeIf { it.isNotBlank() } ?: thumbnailUrl.orEmpty()

    fun matchesLanguage(filterLang: String): Boolean {
        if (filterLang.equals("All Languages", ignoreCase = true) || filterLang.equals("All", ignoreCase = true)) {
            return true
        }
        val raw = (language ?: "").lowercase()
        return when (filterLang.lowercase()) {
            "hindi" -> raw.contains("hindi") || raw.contains("multi")
            "english" -> raw.contains("eng") || raw.contains("multi")
            "japanese" -> raw.contains("jap") || raw.contains("multi")
            "tamil" -> raw.contains("tamil") || raw.contains("multi")
            "telugu" -> raw.contains("telug") || raw.contains("telgl") || raw.contains("multi")
            else -> raw.contains(filterLang.lowercase())
        }
    }

    fun matchesGenre(filterGenre: String): Boolean {
        if (filterGenre.equals("All", ignoreCase = true) || filterGenre.isBlank()) return true
        return (genre ?: "").contains(filterGenre, ignoreCase = true)
    }

    fun matchesQuery(query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return title.contains(q, ignoreCase = true) ||
            (genre ?: "").contains(q, ignoreCase = true) ||
            (language ?: "").contains(q, ignoreCase = true) ||
            (season ?: "").contains(q, ignoreCase = true) ||
            (status ?: "").contains(q, ignoreCase = true)
    }
}

@Serializable
data class EpisodeDto(
    val id: Long? = null,
    @SerialName("anime_id") val animeId: String = "",
    @SerialName("anime_title") val animeTitle: String? = null,
    @SerialName("episode_number") val episodeNumber: Int = 1,
    @SerialName("episode_title") val episodeTitle: String? = null,
    @SerialName("video_url") val videoUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class LanguageEpisodeDto(
    val id: Long? = null,
    @SerialName("anime_id") val animeId: String = "",
    @SerialName("anime_title") val animeTitle: String? = null,
    val language: String = "Hindi",
    @SerialName("season_number") val seasonNumber: Int? = 1,
    @SerialName("episode_number") val episodeNumber: Int = 1,
    @SerialName("episode_title") val episodeTitle: String? = null,
    @SerialName("stream_url") val streamUrl: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class EpisodeLinkDto(
    @SerialName("Id") val id: String? = null,
    @SerialName("anime_name") val animeName: String = "",
    @SerialName("episode_number") val episodeNumber: Int = 1,
    val quality: String? = "720p",
    @SerialName("stream_url") val streamUrl: String? = null,
    @SerialName("download_url") val downloadUrl: String? = null,
    val language: String? = "Hindi",
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class AnnouncementPopupDto(
    val id: Long? = 1,
    @SerialName("is_active") val isActive: Boolean = false,
    val badge: String? = null,
    val title: String? = null,
    val message: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("button_text") val buttonText: String? = null,
    @SerialName("button_link") val buttonLink: String? = null,
    @SerialName("popup_version") val popupVersion: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class SiteAnnouncementDto(
    val id: Long? = null,
    @SerialName("is_active") val isActive: Boolean = false,
    @SerialName("announcement_type") val announcementType: String? = "general",
    val title: String? = null,
    val message: String? = null,
    @SerialName("anime_name") val animeName: String? = null,
    @SerialName("episode_number") val episodeNumber: String? = null,
    @SerialName("expected_time") val expectedTime: String? = null,
    @SerialName("button_text") val buttonText: String? = null,
    @SerialName("button_link") val buttonLink: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class AnimeLikeDto(
    val id: Long? = null,
    @SerialName("anime_id") val animeId: String = "",
    @SerialName("voter_id") val voterId: String = "",
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class AnimeCommentDto(
    val id: Long? = null,
    @SerialName("anime_id") val animeId: String = "",
    @SerialName("user_name") val userName: String? = "Anime Fan",
    @SerialName("comment_text") val commentText: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("admin_reply") val adminReply: String? = null,
    @SerialName("admin_replied_at") val adminRepliedAt: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("user_avatar_url") val userAvatarUrl: String? = null
)

@Serializable
data class WatchHistoryDto(
    val id: Long? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("anime_id") val animeId: String = "",
    @SerialName("anime_title") val animeTitle: String? = null,
    @SerialName("episode_number") val episodeNumber: Int = 1,
    val language: String? = "Hindi",
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class ProfileDto(
    val id: String = "",
    val email: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("display_name") val displayName: String? = null,
    val username: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val role: String? = "user",
    @SerialName("created_at") val createdAt: String? = null
) {
    val bestName: String
        get() = listOfNotNull(displayName, fullName, username, email?.substringBefore("@"))
            .firstOrNull { it.isNotBlank() } ?: "Anime Fan"

    val userRole: UserRole
        get() = UserRole.from(role)
}

enum class UserRole(val key: String, val label: String) {
    USER("user", "Member"),
    ADMIN("admin", "Admin"),
    OWNER("owner", "Owner");

    val canAccessAdmin: Boolean get() = this == ADMIN || this == OWNER
    val isOwner: Boolean get() = this == OWNER

    companion object {
        fun from(value: String?): UserRole {
            return when (value?.trim()?.lowercase()) {
                "owner", "superadmin", "super_admin" -> OWNER
                "admin", "moderator" -> ADMIN
                else -> USER
            }
        }
    }
}

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String?,
    val role: UserRole
)

data class VideoServerOption(
    val id: String,
    val language: String,
    val quality: String,
    val streamUrl: String,
    val downloadUrl: String = "",
    val source: String = "server"
) {
    val isDirectStream: Boolean
        get() {
            val u = streamUrl.lowercase().substringBefore("?")
            return u.endsWith(".mp4") || u.endsWith(".m3u8") || u.endsWith(".mkv") ||
                u.endsWith(".webm") || streamUrl.contains("workers.dev/", ignoreCase = true)
        }
}

data class UnifiedEpisode(
    val number: Int,
    val seasonNumber: Int = 1,
    val title: String,
    val languages: List<String>,
    val servers: List<VideoServerOption>
) {
    val epLabel: String get() = "EP ${number.toString().padStart(2, '0')}"
}

data class AdminStats(
    val totalAnime: Int = 0,
    val ongoingAnime: Int = 0,
    val moviesCount: Int = 0,
    val seriesCount: Int = 0,
    val episodesCount: Int = 0,
    val languageEpisodesCount: Int = 0,
    val episodeLinksCount: Int = 0,
    val commentsCount: Int = 0
)

data class LocalWatchEntry(
    val animeId: String,
    val title: String,
    val thumbnailUrl: String,
    val episodeNumber: Int,
    val language: String,
    val timestampMs: Long
)

data class DisplayAnnouncement(
    val badge: String,
    val title: String,
    val message: String,
    val imageUrl: String?,
    val buttonText: String?,
    val buttonLink: String?,
    val versionKey: String
)

object AppConstants {
    val LANGUAGES = listOf("Hindi", "English", "Japanese", "Tamil", "Telugu", "All Languages")
    val PLAYER_LANGUAGES = listOf("Hindi", "English", "Japanese", "Tamil", "Telugu", "Multi Language")
    val GENRES = listOf(
        "All",
        "Action",
        "Adventure",
        "Anime Movie",
        "Comedy",
        "Dark Fantasy",
        "Drama",
        "Ecchi",
        "Fantasy",
        "Historical",
        "Horror",
        "Magic",
        "Mahou Shoujo",
        "Mecha",
        "Mystery",
        "Psychological",
        "Romance",
        "Sci-Fi",
        "Shounen",
        "Slice of Life",
        "Sports",
        "Supernatural",
        "Thriller"
    )
    val STATUS_OPTIONS = listOf("Ongoing", "Completed", "Movie")
}
