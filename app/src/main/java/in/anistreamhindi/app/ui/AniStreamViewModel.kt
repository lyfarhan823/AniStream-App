package `in`.anistreamhindi.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.anistreamhindi.app.BuildConfig
import `in`.anistreamhindi.app.data.local.SessionStore
import `in`.anistreamhindi.app.data.model.AdminStats
import `in`.anistreamhindi.app.data.model.AnimeCommentDto
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.data.model.AnnouncementPopupDto
import `in`.anistreamhindi.app.data.model.DisplayAnnouncement
import `in`.anistreamhindi.app.data.model.EpisodeDto
import `in`.anistreamhindi.app.data.model.EpisodeLinkDto
import `in`.anistreamhindi.app.data.model.LanguageEpisodeDto
import `in`.anistreamhindi.app.data.model.LocalWatchEntry
import `in`.anistreamhindi.app.data.model.ProfileDto
import `in`.anistreamhindi.app.data.model.UnifiedEpisode
import `in`.anistreamhindi.app.data.model.UserRole
import `in`.anistreamhindi.app.data.model.UserSession
import `in`.anistreamhindi.app.data.model.VideoServerOption
import `in`.anistreamhindi.app.data.remote.SupabaseClient
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AniStreamUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val toastMessage: String? = null,
    val animeList: List<AnimeDto> = emptyList(),
    val latestEpisodes: Map<String, Int> = emptyMap(),
    val likesCount: Map<String, Int> = emptyMap(),
    val likedIds: Set<String> = emptySet(),
    val selectedLanguage: String = "All Languages",
    val selectedGenre: String = "All",
    val searchQuery: String = "",
    val catalogPage: Int = 1,
    val session: UserSession? = null,
    val watchHistory: List<LocalWatchEntry> = emptyList(),
    val activeAnnouncement: DisplayAnnouncement? = null,
    val showAnnouncement: Boolean = false,
    val rawPopup: AnnouncementPopupDto? = null,
    // Auth UI
    val isAuthBusy: Boolean = false,
    val authError: String? = null,
    val authSuccess: String? = null,
    // Details & Player
    val isEpisodesLoading: Boolean = false,
    val currentDetailAnimeId: String? = null,
    val detailEpisodes: List<UnifiedEpisode> = emptyList(),
    val detailRawEpisodes: List<EpisodeDto> = emptyList(),
    val detailLangEpisodes: List<LanguageEpisodeDto> = emptyList(),
    val detailLinks: List<EpisodeLinkDto> = emptyList(),
    val detailComments: List<AnimeCommentDto> = emptyList(),
    // Admin / Owner
    val isAdminBusy: Boolean = false,
    val adminStats: AdminStats = AdminStats(),
    val adminComments: List<AnimeCommentDto> = emptyList(),
    val adminProfiles: List<ProfileDto> = emptyList(),
    val adminMessage: String? = null,
    val adminError: String? = null
) {
    val ongoingList: List<AnimeDto>
        get() = animeList.filter { it.isOngoing && it.matchesLanguage(selectedLanguage) && it.matchesGenre(selectedGenre) }

    val seriesList: List<AnimeDto>
        get() = animeList.filter { !it.isMovie && it.matchesLanguage(selectedLanguage) && it.matchesGenre(selectedGenre) }

    val moviesList: List<AnimeDto>
        get() = animeList.filter { it.isMovie && it.matchesLanguage(selectedLanguage) && it.matchesGenre(selectedGenre) }

    val bannerFeatured: List<AnimeDto>
        get() {
            val withBanner = animeList.filter { !it.bannerUrl.isNullOrBlank() }
            val ongoing = withBanner.filter { it.isOngoing }
            return (ongoing + withBanner.filterNot { it.isOngoing }).take(8).ifEmpty { animeList.take(8) }
        }

    val filteredCatalog: List<AnimeDto>
        get() = animeList.filter {
            it.matchesLanguage(selectedLanguage) &&
                it.matchesGenre(selectedGenre) &&
                it.matchesQuery(searchQuery)
        }
}

class AniStreamViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SessionStore(application)
    val supabase = SupabaseClient()
    private val voterId = store.getVoterId()

    private val _uiState = MutableStateFlow(
        AniStreamUiState(
            session = store.loadSession(),
            watchHistory = store.getLocalWatchHistory()
        )
    )
    val uiState: StateFlow<AniStreamUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
        restoreAndRefreshSession()
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun clearAuthFeedback() {
        _uiState.update { it.copy(authError = null, authSuccess = null) }
    }

    fun clearAdminFeedback() {
        _uiState.update { it.copy(adminMessage = null, adminError = null) }
    }

    fun setLanguageFilter(lang: String) {
        _uiState.update { it.copy(selectedLanguage = lang, catalogPage = 1) }
    }

    fun setGenreFilter(genre: String) {
        _uiState.update { it.copy(selectedGenre = genre, catalogPage = 1) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, catalogPage = 1) }
    }

    fun setCatalogPage(page: Int) {
        _uiState.update { it.copy(catalogPage = page.coerceAtLeast(1)) }
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.animeList.isEmpty(), errorMessage = null) }
            val animeDeferred = async { supabase.fetchAnimeList() }
            val latestDeferred = async { supabase.fetchLatestEpisodeNumbers() }
            val likesDeferred = async { supabase.fetchLikes(voterId) }
            val popupDeferred = async { supabase.fetchAnnouncementPopup() }
            val siteAnnDeferred = async { supabase.fetchSiteAnnouncements() }

            val animeRes = animeDeferred.await()
            val latest = latestDeferred.await()
            val (likeCounts, myLikes) = likesDeferred.await()
            val popup = popupDeferred.await().getOrNull()
            val siteAnn = siteAnnDeferred.await().getOrNull().orEmpty()

            val announcement = buildDisplayAnnouncement(popup, siteAnn)
            val shouldShow = announcement != null &&
                announcement.versionKey != store.getDismissedPopupVersion()

            animeRes.onSuccess { list ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        animeList = list,
                        latestEpisodes = latest,
                        likesCount = likeCounts,
                        likedIds = myLikes,
                        rawPopup = popup,
                        activeAnnouncement = announcement,
                        showAnnouncement = shouldShow
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Failed to load anime catalog",
                        rawPopup = popup,
                        activeAnnouncement = announcement
                    )
                }
            }
        }
    }

    private fun buildDisplayAnnouncement(
        popup: AnnouncementPopupDto?,
        siteAnns: List<`in`.anistreamhindi.app.data.model.SiteAnnouncementDto>
    ): DisplayAnnouncement? {
        if (popup != null && popup.isActive && (!popup.title.isNullOrBlank() || !popup.message.isNullOrBlank())) {
            return DisplayAnnouncement(
                badge = popup.badge?.takeIf { it.isNotBlank() } ?: "🔥 IMPORTANT ANNOUNCEMENTS 🔥",
                title = popup.title?.takeIf { it.isNotBlank() } ?: "Update",
                message = popup.message.orEmpty(),
                imageUrl = popup.imageUrl?.takeIf { it.isNotBlank() },
                buttonText = popup.buttonText?.takeIf { it.isNotBlank() },
                buttonLink = popup.buttonLink?.takeIf { it.isNotBlank() },
                versionKey = popup.popupVersion?.takeIf { it.isNotBlank() } ?: "popup_${popup.updatedAt}"
            )
        }
        val activeSite = siteAnns.firstOrNull { it.isActive }
        if (activeSite != null) {
            return DisplayAnnouncement(
                badge = "🔥 ${activeSite.announcementType?.uppercase() ?: "ANNOUNCEMENT"} 🔥",
                title = activeSite.title?.takeIf { it.isNotBlank() } ?: "Update",
                message = activeSite.message.orEmpty(),
                imageUrl = activeSite.imageUrl?.takeIf { it.isNotBlank() },
                buttonText = activeSite.buttonText?.takeIf { it.isNotBlank() },
                buttonLink = activeSite.buttonLink?.takeIf { it.isNotBlank() },
                versionKey = "site_${activeSite.id}_${activeSite.createdAt}"
            )
        }
        // Default welcome announcement (also editable via Admin Panel -> Announcements)
        return DisplayAnnouncement(
            badge = "🔥 IMPORTANT ANNOUNCEMENTS 🔥",
            title = "Update",
            message = "If anyone has any problem related to any anime or episode, please comment directly on that anime page or join our Telegram channel for fast updates.\n\nThank you 👍😊",
            imageUrl = null,
            buttonText = "Join Telegram",
            buttonLink = BuildConfig.TELEGRAM_URL,
            versionKey = "default_welcome_v1"
        )
    }

    fun dismissAnnouncement() {
        val ann = _uiState.value.activeAnnouncement
        if (ann != null) store.setDismissedPopupVersion(ann.versionKey)
        _uiState.update { it.copy(showAnnouncement = false) }
    }

    fun reopenAnnouncement() {
        if (_uiState.value.activeAnnouncement != null) {
            _uiState.update { it.copy(showAnnouncement = true) }
        }
    }

    fun toggleLike(anime: AnimeDto) {
        val id = anime.safeId
        val currentlyLiked = _uiState.value.likedIds.contains(id)
        // Optimistic update
        _uiState.update { state ->
            val newLiked = if (currentlyLiked) state.likedIds - id else state.likedIds + id
            val newCount = ((state.likesCount[id] ?: 0) + if (currentlyLiked) -1 else 1).coerceAtLeast(0)
            state.copy(
                likedIds = newLiked,
                likesCount = state.likesCount + (id to newCount)
            )
        }
        viewModelScope.launch {
            supabase.toggleLike(id, voterId, currentlyLiked).onFailure {
                // Roll back if rejected
                _uiState.update { state ->
                    val newLiked = if (currentlyLiked) state.likedIds + id else state.likedIds - id
                    val newCount = ((state.likesCount[id] ?: 0) + if (currentlyLiked) 1 else -1).coerceAtLeast(0)
                    state.copy(
                        likedIds = newLiked,
                        likesCount = state.likesCount + (id to newCount),
                        toastMessage = "Could not update like: ${it.message}"
                    )
                }
            }
        }
    }

    // ==================== DETAILS & VIDEO PLAYER ====================

    fun loadAnimeDetails(animeId: String) {
        val anime = _uiState.value.animeList.firstOrNull { it.safeId == animeId } ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isEpisodesLoading = true,
                    currentDetailAnimeId = animeId,
                    detailEpisodes = emptyList(),
                    detailRawEpisodes = emptyList(),
                    detailLangEpisodes = emptyList(),
                    detailLinks = emptyList(),
                    detailComments = emptyList()
                )
            }

            val epsDeferred = async { supabase.fetchEpisodesForAnime(anime.safeId, anime.title) }
            val langEpsDeferred = async { supabase.fetchLanguageEpisodesForAnime(anime.safeId, anime.title) }
            val linksDeferred = async { supabase.fetchEpisodeLinksForAnime(anime.title) }
            val commentsDeferred = async { supabase.fetchCommentsForAnime(anime.safeId) }

            val rawEps = epsDeferred.await().getOrDefault(emptyList())
            val langEps = langEpsDeferred.await().getOrDefault(emptyList())
            val links = linksDeferred.await().getOrDefault(emptyList())
            val comments = commentsDeferred.await().getOrDefault(emptyList())

            val unified = mergeEpisodes(anime, rawEps, langEps, links)
            _uiState.update {
                it.copy(
                    isEpisodesLoading = false,
                    detailRawEpisodes = rawEps,
                    detailLangEpisodes = langEps,
                    detailLinks = links,
                    detailEpisodes = unified,
                    detailComments = comments
                )
            }

            _uiState.value.session?.let { s ->
                supabase.recordAnimeView(anime.safeId, s.userId, s.accessToken)
            }
        }
    }

    private fun mergeEpisodes(
        anime: AnimeDto,
        rawEps: List<EpisodeDto>,
        langEps: List<LanguageEpisodeDto>,
        links: List<EpisodeLinkDto>
    ): List<UnifiedEpisode> {
        val byNumber = sortedMapOf<Int, MutableList<VideoServerOption>>()
        val titles = mutableMapOf<Int, String>()
        val seasons = mutableMapOf<Int, Int>()
        val defaultLang = anime.normalizedLanguages.firstOrNull() ?: "Hindi"

        rawEps.forEach { ep ->
            val url = ep.videoUrl?.trim().orEmpty()
            if (url.isNotBlank()) {
                byNumber.getOrPut(ep.episodeNumber) { mutableListOf() }.add(
                    VideoServerOption(
                        id = "ep_${ep.id ?: ep.episodeNumber}",
                        language = defaultLang,
                        quality = "720p",
                        streamUrl = url,
                        source = "episode"
                    )
                )
                if (!ep.episodeTitle.isNullOrBlank()) titles[ep.episodeNumber] = ep.episodeTitle
            }
        }

        langEps.forEach { ep ->
            val url = ep.streamUrl?.trim().orEmpty()
            if (url.isNotBlank()) {
                byNumber.getOrPut(ep.episodeNumber) { mutableListOf() }.add(
                    VideoServerOption(
                        id = "lang_${ep.id ?: ep.episodeNumber}_${ep.language}",
                        language = ep.language.ifBlank { defaultLang },
                        quality = "720p",
                        streamUrl = url,
                        source = "language"
                    )
                )
                if (!ep.episodeTitle.isNullOrBlank()) titles[ep.episodeNumber] = ep.episodeTitle
                ep.seasonNumber?.let { seasons[ep.episodeNumber] = it }
            }
        }

        links.forEach { link ->
            val sUrl = link.streamUrl?.trim().orEmpty()
            val dUrl = link.downloadUrl?.trim().orEmpty()
            if (sUrl.isNotBlank() || dUrl.isNotBlank()) {
                val list = byNumber.getOrPut(link.episodeNumber) { mutableListOf() }
                // Avoid duplicate exact URL entries
                val existing = list.firstOrNull { it.streamUrl == sUrl && it.language.equals(link.language, true) }
                if (existing == null && sUrl.isNotBlank()) {
                    list.add(
                        VideoServerOption(
                            id = "lnk_${link.id ?: "${link.episodeNumber}_${link.quality}"}",
                            language = link.language?.takeIf { it.isNotBlank() } ?: defaultLang,
                            quality = link.quality?.takeIf { it.isNotBlank() } ?: "720p",
                            streamUrl = sUrl,
                            downloadUrl = dUrl,
                            source = "link"
                        )
                    )
                } else if (existing != null && existing.downloadUrl.isBlank() && dUrl.isNotBlank()) {
                    val idx = list.indexOf(existing)
                    list[idx] = existing.copy(downloadUrl = dUrl)
                }
            }
        }

        return byNumber.map { (num, servers) ->
            val langs = servers.map { it.language }.distinct()
            UnifiedEpisode(
                number = num,
                seasonNumber = seasons[num] ?: 1,
                title = titles[num] ?: "Episode $num",
                languages = langs.ifEmpty { listOf(defaultLang) },
                servers = servers
            )
        }
    }

    fun recordWatch(anime: AnimeDto, episodeNumber: Int, language: String) {
        val entry = LocalWatchEntry(
            animeId = anime.safeId,
            title = anime.title,
            thumbnailUrl = anime.displayPoster,
            episodeNumber = episodeNumber,
            language = language,
            timestampMs = System.currentTimeMillis()
        )
        store.saveWatchEntry(entry)
        _uiState.update { it.copy(watchHistory = store.getLocalWatchHistory()) }
    }

    fun postComment(animeId: String, text: String) {
        val session = _uiState.value.session ?: run {
            _uiState.update { it.copy(toastMessage = "Please login first to comment") }
            return
        }
        if (text.isBlank()) return
        viewModelScope.launch {
            supabase.postComment(animeId, text, session)
                .onSuccess {
                    val updated = supabase.fetchCommentsForAnime(animeId).getOrDefault(_uiState.value.detailComments)
                    _uiState.update { it.copy(detailComments = updated, toastMessage = "Comment posted!") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = "Comment failed: ${err.message}") }
                }
        }
    }

    // ==================== AUTH ====================

    private fun restoreAndRefreshSession() {
        val saved = store.loadSession() ?: return
        viewModelScope.launch {
            // Try refreshing profile/role silently; refresh token if needed
            val profileRes = supabase.fetchProfileById(saved.userId, saved.accessToken)
            if (profileRes.isSuccess) {
                val p = profileRes.getOrNull()
                if (p != null) {
                    val updated = saved.copy(
                        displayName = p.bestName.takeIf { it != "Anime Fan" } ?: saved.displayName,
                        avatarUrl = p.avatarUrl?.takeIf { it.isNotBlank() } ?: saved.avatarUrl,
                        role = p.userRole
                    )
                    store.saveSession(updated)
                    _uiState.update { it.copy(session = updated) }
                }
            } else if (saved.refreshToken.isNotBlank()) {
                supabase.refreshSession(saved.refreshToken).onSuccess { fresh ->
                    store.saveSession(fresh)
                    _uiState.update { it.copy(session = fresh) }
                }
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Please enter email and password") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null, authSuccess = null) }
            supabase.signInWithEmail(email, password)
                .onSuccess { session ->
                    store.saveSession(session)
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            session = session,
                            authSuccess = "Welcome back, ${session.displayName}!"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = err.message ?: "Login failed")
                    }
                }
        }
    }

    fun signUp(name: String, email: String, password: String, confirm: String) {
        if (name.isBlank() || email.isBlank() || password.length < 8) {
            _uiState.update { it.copy(authError = "Enter name, valid email & password (min 8 chars)") }
            return
        }
        if (password != confirm) {
            _uiState.update { it.copy(authError = "Passwords do not match") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null, authSuccess = null) }
            supabase.signUpWithEmail(name, email, password)
                .onSuccess { session ->
                    if (session != null) {
                        store.saveSession(session)
                        _uiState.update {
                            it.copy(
                                isAuthBusy = false,
                                session = session,
                                authSuccess = "Account created! Welcome, ${session.displayName}"
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isAuthBusy = false,
                                authSuccess = "Account created! Please check your email to confirm and then log in."
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = err.message ?: "Sign up failed")
                    }
                }
        }
    }

    fun forgotPassword(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(authError = "Enter your email address first") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null, authSuccess = null) }
            supabase.sendPasswordReset(email)
                .onSuccess {
                    _uiState.update {
                        it.copy(isAuthBusy = false, authSuccess = "Password reset link sent to $email")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = err.message ?: "Failed to send reset email")
                    }
                }
        }
    }

    fun handleOAuthCallback(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            supabase.parseOAuthCallback(uri)
                .onSuccess { session ->
                    store.saveSession(session)
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            session = session,
                            toastMessage = "Signed in as ${session.displayName}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = err.message ?: "Google sign-in failed")
                    }
                }
        }
    }

    fun signOut() {
        val token = _uiState.value.session?.accessToken
        store.clearSession()
        _uiState.update { it.copy(session = null, adminProfiles = emptyList(), adminComments = emptyList(), toastMessage = "Logged out") }
        if (!token.isNullOrBlank()) {
            viewModelScope.launch { supabase.signOut(token) }
        }
    }

    // ==================== ADMIN / OWNER PANEL ====================

    fun loadAdminDashboard() {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminError = null) }
            val stats = supabase.fetchAdminStats(session.accessToken, _uiState.value.animeList)
            val comments = supabase.fetchAllComments(session.accessToken).getOrDefault(emptyList())
            val profiles = if (session.role.isOwner) {
                supabase.fetchAllProfiles(session.accessToken).getOrDefault(emptyList())
            } else {
                emptyList()
            }
            val popup = supabase.fetchAnnouncementPopup().getOrNull()
            _uiState.update {
                it.copy(
                    isAdminBusy = false,
                    adminStats = stats,
                    adminComments = comments,
                    adminProfiles = profiles,
                    rawPopup = popup ?: it.rawPopup
                )
            }
        }
    }

    fun saveAnime(originalId: String?, anime: AnimeDto) {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminError = null, adminMessage = null) }
            val res = if (originalId.isNullOrBlank()) {
                supabase.createAnime(anime, session.accessToken)
            } else {
                supabase.updateAnime(originalId, anime, session.accessToken)
            }
            res.onSuccess {
                loadHomeData()
                loadAdminDashboard()
                _uiState.update {
                    it.copy(
                        isAdminBusy = false,
                        adminMessage = if (originalId.isNullOrBlank()) "Anime added!" else "Anime updated!"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isAdminBusy = false, adminError = err.message) }
            }
        }
    }

    fun deleteAnime(animeId: String) {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminError = null, adminMessage = null) }
            supabase.deleteAnime(animeId, session.accessToken)
                .onSuccess {
                    loadHomeData()
                    loadAdminDashboard()
                    _uiState.update { it.copy(isAdminBusy = false, adminMessage = "Anime deleted") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminError = err.message) }
                }
        }
    }

    fun addEpisode(anime: AnimeDto, number: Int, title: String, videoUrl: String) {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminError = null, adminMessage = null) }
            supabase.createEpisode(
                EpisodeDto(
                    animeId = anime.safeId,
                    animeTitle = anime.title,
                    episodeNumber = number,
                    episodeTitle = title.ifBlank { "Episode $number" },
                    videoUrl = videoUrl
                ),
                session.accessToken
            ).onSuccess {
                loadHomeData()
                loadAdminDashboard()
                _uiState.update { it.copy(isAdminBusy = false, adminMessage = "Episode $number added!") }
            }.onFailure { err ->
                _uiState.update { it.copy(isAdminBusy = false, adminError = err.message) }
            }
        }
    }

    fun addLanguageEpisode(
        anime: AnimeDto,
        seasonNumber: Int,
        episodeNumber: Int,
        title: String,
        language: String,
        streamUrl: String
    ) {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminError = null, adminMessage = null) }
            supabase.createLanguageEpisode(
                LanguageEpisodeDto(
                    animeId = anime.safeId,
                    animeTitle = anime.title,
                    language = language,
                    seasonNumber = seasonNumber,
                    episodeNumber = episodeNumber,
                    episodeTitle = title.ifBlank { "Episode $episodeNumber" },
                    streamUrl = streamUrl
                ),
                userId = session.userId,
                accessToken = session.accessToken
            ).onSuccess {
                loadAdminDashboard()
                _uiState.update { it.copy(isAdminBusy = false, adminMessage = "$language EP $episodeNumber added!") }
            }.onFailure { err ->
                _uiState.update { it.copy(isAdminBusy = false, adminError = err.message) }
            }
        }
    }

    fun addEpisodeLink(
        anime: AnimeDto,
        episodeNumber: Int,
        language: String,
        quality: String,
        streamUrl: String,
        downloadUrl: String
    ) {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminError = null, adminMessage = null) }
            supabase.createEpisodeLink(
                EpisodeLinkDto(
                    animeName = anime.title,
                    episodeNumber = episodeNumber,
                    language = language,
                    quality = quality,
                    streamUrl = streamUrl,
                    downloadUrl = downloadUrl
                ),
                userId = session.userId,
                accessToken = session.accessToken
            ).onSuccess {
                loadAdminDashboard()
                _uiState.update { it.copy(isAdminBusy = false, adminMessage = "Server link ($quality) added!") }
            }.onFailure { err ->
                _uiState.update { it.copy(isAdminBusy = false, adminError = err.message) }
            }
        }
    }

    fun saveAnnouncementPopup(popup: AnnouncementPopupDto) {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminError = null, adminMessage = null) }
            supabase.updateAnnouncementPopup(popup, session.accessToken)
                .onSuccess {
                    loadHomeData()
                    _uiState.update { it.copy(isAdminBusy = false, adminMessage = "Announcement popup saved!") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminError = err.message) }
                }
        }
    }

    fun replyComment(commentId: Long, reply: String) {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            supabase.replyToComment(commentId, reply, session.accessToken)
                .onSuccess {
                    loadAdminDashboard()
                    _uiState.update { it.copy(adminMessage = "Reply saved!") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(adminError = err.message) }
                }
        }
    }

    fun deleteComment(commentId: Long) {
        val session = _uiState.value.session ?: return
        if (!session.role.canAccessAdmin) return
        viewModelScope.launch {
            supabase.deleteComment(commentId, session.accessToken)
                .onSuccess {
                    loadAdminDashboard()
                    _uiState.update { it.copy(adminMessage = "Comment deleted") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(adminError = err.message) }
                }
        }
    }

    fun setMemberRole(targetUserId: String, newRole: UserRole) {
        val session = _uiState.value.session ?: return
        // STRICT: Only Owner can promote/demote admins
        if (!session.role.isOwner || targetUserId == session.userId) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminError = null, adminMessage = null) }
            supabase.updateUserRole(targetUserId, newRole, session.accessToken)
                .onSuccess {
                    val profiles = supabase.fetchAllProfiles(session.accessToken).getOrDefault(emptyList())
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminProfiles = profiles,
                            adminMessage = "Updated role to ${newRole.label}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminError = err.message) }
                }
        }
    }
}
