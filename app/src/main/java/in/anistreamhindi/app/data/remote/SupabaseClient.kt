package `in`.anistreamhindi.app.data.remote

import android.net.Uri
import `in`.anistreamhindi.app.BuildConfig
import `in`.anistreamhindi.app.data.model.AdminStats
import `in`.anistreamhindi.app.data.model.AnimeCommentDto
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.data.model.AnimeLikeDto
import `in`.anistreamhindi.app.data.model.AnnouncementPopupDto
import `in`.anistreamhindi.app.data.model.EpisodeDto
import `in`.anistreamhindi.app.data.model.EpisodeLinkDto
import `in`.anistreamhindi.app.data.model.LanguageEpisodeDto
import `in`.anistreamhindi.app.data.model.ProfileDto
import `in`.anistreamhindi.app.data.model.SiteAnnouncementDto
import `in`.anistreamhindi.app.data.model.UserRole
import `in`.anistreamhindi.app.data.model.UserSession
import `in`.anistreamhindi.app.data.model.WatchHistoryDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class SupabaseClient(
    private val baseUrl: String = BuildConfig.SUPABASE_URL.trimEnd('/'),
    private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY.trim()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun Request.Builder.applySupabaseHeaders(
        accessToken: String? = null,
        prefer: String? = null
    ): Request.Builder {
        header("apikey", anonKey)
        header("Content-Type", "application/json")
        if (!accessToken.isNullOrBlank()) {
            header("Authorization", "Bearer $accessToken")
        } else if (anonKey.startsWith("eyJ")) {
            header("Authorization", "Bearer $anonKey")
        }
        if (!prefer.isNullOrBlank()) {
            header("Prefer", prefer)
        }
        return this
    }

    private fun executeForString(request: Request): Result<String> = runCatching {
        http.newCall(request).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val msg = extractErrorMessage(body).ifBlank { "HTTP ${resp.code}: ${resp.message}" }
                throw IllegalStateException(msg)
            }
            body
        }
    }

    private fun executeForCount(request: Request): Int = runCatching {
        http.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return 0
            val range = resp.header("Content-Range") ?: return 0
            range.substringAfter("/", "0").toIntOrNull() ?: 0
        }
    }.getOrDefault(0)

    private fun extractErrorMessage(body: String): String {
        return runCatching {
            val obj = json.parseToJsonElement(body).jsonObject
            obj["msg"]?.jsonPrimitive?.contentOrNull
                ?: obj["error_description"]?.jsonPrimitive?.contentOrNull
                ?: obj["message"]?.jsonPrimitive?.contentOrNull
                ?: obj["error"]?.jsonPrimitive?.contentOrNull
                ?: body.take(200)
        }.getOrDefault(body.take(200))
    }

    // ==================== AUTH ====================

    suspend fun signInWithEmail(email: String, password: String): Result<UserSession> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("email", email.trim())
                put("password", password)
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=password")
                .applySupabaseHeaders()
                .post(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).mapCatching { parseAuthResponse(it) }
        }

    suspend fun signUpWithEmail(name: String, email: String, password: String): Result<UserSession?> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("email", email.trim())
                put("password", password)
                put("data", buildJsonObject {
                    put("full_name", name.trim())
                    put("display_name", name.trim())
                })
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/signup")
                .applySupabaseHeaders()
                .post(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).mapCatching { body ->
                val root = json.parseToJsonElement(body).jsonObject
                if (root["access_token"]?.jsonPrimitive?.contentOrNull.isNullOrBlank()) {
                    null // Email confirmation required
                } else {
                    parseAuthResponse(body)
                }
            }
        }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            put("email", email.trim())
        }.toString()
        val req = Request.Builder()
            .url("$baseUrl/auth/v1/recover")
            .applySupabaseHeaders()
            .post(payload.toRequestBody(mediaType))
            .build()
        executeForString(req).map { Unit }
    }

    suspend fun refreshSession(refreshToken: String): Result<UserSession> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("refresh_token", refreshToken)
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=refresh_token")
                .applySupabaseHeaders()
                .post(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).mapCatching { parseAuthResponse(it) }
        }

    suspend fun signOut(accessToken: String): Result<Unit> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/auth/v1/logout")
            .applySupabaseHeaders(accessToken = accessToken)
            .post("{}".toRequestBody(mediaType))
            .build()
        executeForString(req).map { Unit }
    }

    fun buildGoogleOAuthUrl(): String {
        val redirect = enc("anistream://auth/callback")
        return "$baseUrl/auth/v1/authorize?provider=google&redirect_to=$redirect"
    }

    suspend fun parseOAuthCallback(uri: Uri): Result<UserSession> = withContext(Dispatchers.IO) {
        runCatching {
            val fragment = uri.fragment.orEmpty()
            val params = fragment.split("&")
                .mapNotNull {
                    val idx = it.indexOf("=")
                    if (idx > 0) it.substring(0, idx) to Uri.decode(it.substring(idx + 1)) else null
                }
                .toMap()
            val accessToken = params["access_token"]
                ?: uri.getQueryParameter("access_token")
                ?: throw IllegalStateException("Missing access token in sign-in callback")
            val refreshToken = params["refresh_token"]
                ?: uri.getQueryParameter("refresh_token")
                ?: ""

            val req = Request.Builder()
                .url("$baseUrl/auth/v1/user")
                .applySupabaseHeaders(accessToken = accessToken)
                .get()
                .build()
            val userBody = executeForString(req).getOrThrow()
            val userObj = json.parseToJsonElement(userBody).jsonObject
            buildSessionFromUser(accessToken, refreshToken, userObj)
        }
    }

    private suspend fun parseAuthResponse(body: String): UserSession {
        val root = json.parseToJsonElement(body).jsonObject
        val accessToken = root["access_token"]?.jsonPrimitive?.contentOrNull
            ?: throw IllegalStateException("No access token returned")
        val refreshToken = root["refresh_token"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val userObj = root["user"]?.jsonObject
            ?: throw IllegalStateException("No user object returned")
        return buildSessionFromUser(accessToken, refreshToken, userObj)
    }

    private suspend fun buildSessionFromUser(
        accessToken: String,
        refreshToken: String,
        userObj: JsonObject
    ): UserSession {
        val userId = userObj["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val email = userObj["email"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val userMeta = userObj["user_metadata"]?.jsonObject
        val appMeta = userObj["app_metadata"]?.jsonObject
        val metaName = userMeta?.get("full_name")?.jsonPrimitive?.contentOrNull
            ?: userMeta?.get("display_name")?.jsonPrimitive?.contentOrNull
            ?: userMeta?.get("name")?.jsonPrimitive?.contentOrNull
            ?: email.substringBefore("@").ifBlank { "Anime Fan" }
        val metaAvatar = userMeta?.get("avatar_url")?.jsonPrimitive?.contentOrNull
            ?: userMeta?.get("picture")?.jsonPrimitive?.contentOrNull
        val appRole = appMeta?.get("role")?.jsonPrimitive?.contentOrNull
            ?: userMeta?.get("role")?.jsonPrimitive?.contentOrNull

        // Check profiles table for authoritative role (owner / admin / user)
        val profile = fetchProfileById(userId, accessToken).getOrNull()
        val effectiveRole = profile?.userRole ?: UserRole.from(appRole)

        return UserSession(
            accessToken = accessToken,
            refreshToken = refreshToken,
            userId = userId,
            email = email,
            displayName = profile?.bestName?.takeIf { it != "Anime Fan" } ?: metaName,
            avatarUrl = profile?.avatarUrl?.takeIf { it.isNotBlank() } ?: metaAvatar,
            role = effectiveRole
        )
    }

    suspend fun fetchProfileById(userId: String, accessToken: String): Result<ProfileDto?> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/profiles?select=*&id=eq.${enc(userId)}&limit=1")
                .applySupabaseHeaders(accessToken = accessToken)
                .get()
                .build()
            executeForString(req).mapCatching {
                json.decodeFromString<List<ProfileDto>>(it).firstOrNull()
            }
        }

    // ==================== PUBLIC READS ====================

    suspend fun fetchAnimeList(): Result<List<AnimeDto>> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/rest/v1/anime?select=*&order=created_at.desc&limit=500")
            .applySupabaseHeaders()
            .get()
            .build()
        executeForString(req).mapCatching {
            json.decodeFromString<List<AnimeDto>>(it)
        }
    }

    suspend fun fetchEpisodesForAnime(animeId: String, animeTitle: String): Result<List<EpisodeDto>> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/episodes?select=*&anime_id=eq.${enc(animeId)}&order=episode_number.asc&limit=500")
                .applySupabaseHeaders()
                .get()
                .build()
            val byId = executeForString(req).mapCatching {
                json.decodeFromString<List<EpisodeDto>>(it)
            }.getOrDefault(emptyList())
            if (byId.isNotEmpty()) return@withContext Result.success(byId)

            // Fallback match by title if slug differs
            val reqTitle = Request.Builder()
                .url("$baseUrl/rest/v1/episodes?select=*&anime_title=ilike.${enc(animeTitle)}&order=episode_number.asc&limit=500")
                .applySupabaseHeaders()
                .get()
                .build()
            executeForString(reqTitle).mapCatching {
                json.decodeFromString<List<EpisodeDto>>(it)
            }
        }

    suspend fun fetchLanguageEpisodesForAnime(animeId: String, animeTitle: String): Result<List<LanguageEpisodeDto>> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/language_episodes?select=*&anime_id=eq.${enc(animeId)}&order=season_number.asc,episode_number.asc&limit=500")
                .applySupabaseHeaders()
                .get()
                .build()
            val byId = executeForString(req).mapCatching {
                json.decodeFromString<List<LanguageEpisodeDto>>(it)
            }.getOrDefault(emptyList())
            if (byId.isNotEmpty()) return@withContext Result.success(byId)

            val reqTitle = Request.Builder()
                .url("$baseUrl/rest/v1/language_episodes?select=*&anime_title=ilike.${enc(animeTitle)}&order=season_number.asc,episode_number.asc&limit=500")
                .applySupabaseHeaders()
                .get()
                .build()
            executeForString(reqTitle).mapCatching {
                json.decodeFromString<List<LanguageEpisodeDto>>(it)
            }
        }

    suspend fun fetchEpisodeLinksForAnime(animeTitle: String): Result<List<EpisodeLinkDto>> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/episode_links?select=*&anime_name=ilike.${enc(animeTitle)}&order=episode_number.asc&limit=500")
                .applySupabaseHeaders()
                .get()
                .build()
            executeForString(req).mapCatching {
                json.decodeFromString<List<EpisodeLinkDto>>(it)
            }
        }

    suspend fun fetchLatestEpisodeNumbers(): Map<String, Int> = withContext(Dispatchers.IO) {
        val map = mutableMapOf<String, Int>()
        runCatching {
            val req1 = Request.Builder()
                .url("$baseUrl/rest/v1/episodes?select=anime_id,episode_number&order=episode_number.desc&limit=1000")
                .applySupabaseHeaders()
                .get()
                .build()
            executeForString(req1).getOrNull()?.let { body ->
                val list = json.decodeFromString<List<EpisodeDto>>(body)
                list.forEach { ep ->
                    val prev = map[ep.animeId] ?: 0
                    if (ep.episodeNumber > prev) map[ep.animeId] = ep.episodeNumber
                }
            }
        }
        runCatching {
            val req2 = Request.Builder()
                .url("$baseUrl/rest/v1/language_episodes?select=anime_id,episode_number&order=episode_number.desc&limit=1000")
                .applySupabaseHeaders()
                .get()
                .build()
            executeForString(req2).getOrNull()?.let { body ->
                val list = json.decodeFromString<List<LanguageEpisodeDto>>(body)
                list.forEach { ep ->
                    val prev = map[ep.animeId] ?: 0
                    if (ep.episodeNumber > prev) map[ep.animeId] = ep.episodeNumber
                }
            }
        }
        map
    }

    suspend fun fetchLikes(voterId: String): Pair<Map<String, Int>, Set<String>> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime_likes?select=anime_id,voter_id&limit=5000")
                .applySupabaseHeaders()
                .get()
                .build()
            val body = executeForString(req).getOrNull() ?: return@withContext emptyMap<String, Int>() to emptySet()
            val rows = runCatching { json.decodeFromString<List<AnimeLikeDto>>(body) }.getOrDefault(emptyList())
            val counts = mutableMapOf<String, Int>()
            val mine = mutableSetOf<String>()
            rows.forEach { row ->
                counts[row.animeId] = (counts[row.animeId] ?: 0) + 1
                if (row.voterId == voterId) mine.add(row.animeId)
            }
            counts to mine
        }

    suspend fun toggleLike(animeId: String, voterId: String, currentlyLiked: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (currentlyLiked) {
                val req = Request.Builder()
                    .url("$baseUrl/rest/v1/anime_likes?anime_id=eq.${enc(animeId)}&voter_id=eq.${enc(voterId)}")
                    .applySupabaseHeaders()
                    .delete()
                    .build()
                executeForString(req).map { Unit }
            } else {
                val payload = buildJsonObject {
                    put("anime_id", animeId)
                    put("voter_id", voterId)
                }.toString()
                val req = Request.Builder()
                    .url("$baseUrl/rest/v1/anime_likes")
                    .applySupabaseHeaders(prefer = "return=minimal")
                    .post(payload.toRequestBody(mediaType))
                    .build()
                executeForString(req).map { Unit }
            }
        }

    suspend fun recordAnimeView(animeId: String, userId: String?, accessToken: String?) =
        withContext(Dispatchers.IO) {
            if (userId.isNullOrBlank() || accessToken.isNullOrBlank()) return@withContext
            val payload = buildJsonObject {
                put("anime_id", animeId)
                put("user_id", userId)
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime_views")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=minimal")
                .post(payload.toRequestBody(mediaType))
                .build()
            executeForString(req)
        }

    suspend fun fetchAnnouncementPopup(): Result<AnnouncementPopupDto?> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/rest/v1/announcement_popup?select=*&order=id.asc&limit=1")
            .applySupabaseHeaders()
            .get()
            .build()
        executeForString(req).mapCatching {
            json.decodeFromString<List<AnnouncementPopupDto>>(it).firstOrNull()
        }
    }

    suspend fun fetchSiteAnnouncements(): Result<List<SiteAnnouncementDto>> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/rest/v1/site_announcements?select=*&order=created_at.desc&limit=20")
            .applySupabaseHeaders()
            .get()
            .build()
        executeForString(req).mapCatching {
            json.decodeFromString<List<SiteAnnouncementDto>>(it)
        }
    }

    suspend fun fetchCommentsForAnime(animeId: String): Result<List<AnimeCommentDto>> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime_comments?select=*&anime_id=eq.${enc(animeId)}&order=created_at.desc&limit=100")
                .applySupabaseHeaders()
                .get()
                .build()
            executeForString(req).mapCatching {
                json.decodeFromString<List<AnimeCommentDto>>(it)
            }
        }

    suspend fun postComment(
        animeId: String,
        commentText: String,
        session: UserSession
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            put("anime_id", animeId)
            put("user_name", session.displayName)
            put("comment_text", commentText.trim())
            put("user_id", session.userId)
            if (!session.avatarUrl.isNullOrBlank()) {
                put("user_avatar_url", session.avatarUrl)
            }
        }.toString()
        val req = Request.Builder()
            .url("$baseUrl/rest/v1/anime_comments")
            .applySupabaseHeaders(accessToken = session.accessToken, prefer = "return=minimal")
            .post(payload.toRequestBody(mediaType))
            .build()
        executeForString(req).map { Unit }
    }

    suspend fun fetchWatchHistory(accessToken: String): Result<List<WatchHistoryDto>> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/watch_history?select=*&limit=50")
                .applySupabaseHeaders(accessToken = accessToken)
                .get()
                .build()
            executeForString(req).mapCatching {
                json.decodeFromString<List<WatchHistoryDto>>(it)
            }
        }

    // ==================== ADMIN / OWNER OPERATIONS ====================

    suspend fun fetchAdminStats(accessToken: String, animeList: List<AnimeDto>): AdminStats =
        withContext(Dispatchers.IO) {
            fun countOf(table: String): Int {
                val req = Request.Builder()
                    .url("$baseUrl/rest/v1/$table?select=id&limit=1")
                    .applySupabaseHeaders(accessToken = accessToken, prefer = "count=exact")
                    .get()
                    .build()
                return executeForCount(req)
            }
            val movies = animeList.count { it.isMovie }
            val ongoing = animeList.count { it.isOngoing }
            AdminStats(
                totalAnime = animeList.size,
                ongoingAnime = ongoing,
                moviesCount = movies,
                seriesCount = animeList.size - movies,
                episodesCount = countOf("episodes"),
                languageEpisodesCount = countOf("language_episodes"),
                episodeLinksCount = executeForCount(
                    Request.Builder()
                        .url("$baseUrl/rest/v1/episode_links?select=Id&limit=1")
                        .applySupabaseHeaders(accessToken = accessToken, prefer = "count=exact")
                        .get()
                        .build()
                ),
                commentsCount = countOf("anime_comments")
            )
        }

    suspend fun createAnime(anime: AnimeDto, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val slug = anime.animeId.ifBlank {
                anime.title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
            }
            val payload = buildJsonObject {
                put("anime_id", slug)
                put("title", anime.title.trim())
                put("thumbnail_url", anime.thumbnailUrl.orEmpty().trim())
                put("banner_url", anime.bannerUrl.orEmpty().trim())
                put("description", anime.description.orEmpty().trim())
                put("genre", anime.genre.orEmpty().trim())
                put("season", anime.season.orEmpty().trim())
                put("language", anime.language.orEmpty().trim())
                put("status", anime.status.orEmpty().trim().ifBlank { "Ongoing" })
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=representation")
                .post(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun updateAnime(originalAnimeId: String, anime: AnimeDto, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("title", anime.title.trim())
                put("thumbnail_url", anime.thumbnailUrl.orEmpty().trim())
                put("banner_url", anime.bannerUrl.orEmpty().trim())
                put("description", anime.description.orEmpty().trim())
                put("genre", anime.genre.orEmpty().trim())
                put("season", anime.season.orEmpty().trim())
                put("language", anime.language.orEmpty().trim())
                put("status", anime.status.orEmpty().trim().ifBlank { "Ongoing" })
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime?anime_id=eq.${enc(originalAnimeId)}")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=minimal")
                .patch(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun deleteAnime(animeId: String, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime?anime_id=eq.${enc(animeId)}")
                .applySupabaseHeaders(accessToken = accessToken)
                .delete()
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun createEpisode(episode: EpisodeDto, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("anime_id", episode.animeId.trim())
                put("anime_title", episode.animeTitle.orEmpty().trim())
                put("episode_number", episode.episodeNumber)
                put("episode_title", episode.episodeTitle.orEmpty().ifBlank { "Episode ${episode.episodeNumber}" })
                put("video_url", episode.videoUrl.orEmpty().trim())
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/episodes")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=minimal")
                .post(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun deleteEpisode(id: Long, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/episodes?id=eq.$id")
                .applySupabaseHeaders(accessToken = accessToken)
                .delete()
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun createLanguageEpisode(ep: LanguageEpisodeDto, userId: String, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("anime_id", ep.animeId.trim())
                put("anime_title", ep.animeTitle.orEmpty().trim())
                put("language", ep.language.trim().ifBlank { "Hindi" })
                put("season_number", ep.seasonNumber ?: 1)
                put("episode_number", ep.episodeNumber)
                put("episode_title", ep.episodeTitle.orEmpty().ifBlank { "Episode ${ep.episodeNumber}" })
                put("stream_url", ep.streamUrl.orEmpty().trim())
                put("created_by", userId)
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/language_episodes")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=minimal")
                .post(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun deleteLanguageEpisode(id: Long, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/language_episodes?id=eq.$id")
                .applySupabaseHeaders(accessToken = accessToken)
                .delete()
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun createEpisodeLink(link: EpisodeLinkDto, userId: String, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("anime_name", link.animeName.trim())
                put("episode_number", link.episodeNumber)
                put("quality", link.quality.orEmpty().ifBlank { "720p" })
                put("language", link.language.orEmpty().ifBlank { "Hindi" })
                put("stream_url", link.streamUrl.orEmpty().trim())
                put("download_url", link.downloadUrl.orEmpty().trim())
                put("created_by", userId)
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/episode_links")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=minimal")
                .post(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun deleteEpisodeLink(id: String, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/episode_links?Id=eq.${enc(id)}")
                .applySupabaseHeaders(accessToken = accessToken)
                .delete()
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun updateAnnouncementPopup(popup: AnnouncementPopupDto, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("is_active", popup.isActive)
                put("badge", popup.badge.orEmpty().trim())
                put("title", popup.title.orEmpty().trim())
                put("message", popup.message.orEmpty().trim())
                put("image_url", popup.imageUrl.orEmpty().trim())
                put("button_text", popup.buttonText.orEmpty().trim())
                put("button_link", popup.buttonLink.orEmpty().trim())
                put("popup_version", "v${System.currentTimeMillis()}")
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/announcement_popup?id=eq.${popup.id ?: 1}")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=minimal")
                .patch(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun fetchAllComments(accessToken: String): Result<List<AnimeCommentDto>> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime_comments?select=*&order=created_at.desc&limit=100")
                .applySupabaseHeaders(accessToken = accessToken)
                .get()
                .build()
            executeForString(req).mapCatching {
                json.decodeFromString<List<AnimeCommentDto>>(it)
            }
        }

    suspend fun replyToComment(id: Long, reply: String, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("admin_reply", reply.trim())
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime_comments?id=eq.$id")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=minimal")
                .patch(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).map { Unit }
        }

    suspend fun deleteComment(id: Long, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/anime_comments?id=eq.$id")
                .applySupabaseHeaders(accessToken = accessToken)
                .delete()
                .build()
            executeForString(req).map { Unit }
        }

    // ==================== OWNER-ONLY ROLE MANAGEMENT ====================

    suspend fun fetchAllProfiles(accessToken: String): Result<List<ProfileDto>> =
        withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/profiles?select=*&order=created_at.desc&limit=200")
                .applySupabaseHeaders(accessToken = accessToken)
                .get()
                .build()
            executeForString(req).mapCatching {
                json.decodeFromString<List<ProfileDto>>(it)
            }
        }

    suspend fun updateUserRole(targetUserId: String, newRole: UserRole, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("role", newRole.key)
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/profiles?id=eq.${enc(targetUserId)}")
                .applySupabaseHeaders(accessToken = accessToken, prefer = "return=minimal")
                .patch(payload.toRequestBody(mediaType))
                .build()
            executeForString(req).map { Unit }
        }
}
