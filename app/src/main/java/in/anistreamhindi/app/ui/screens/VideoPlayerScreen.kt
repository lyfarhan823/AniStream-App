package `in`.anistreamhindi.app.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.ui.AniStreamUiState
import `in`.anistreamhindi.app.ui.components.AniStreamTopHeader
import `in`.anistreamhindi.app.ui.components.AnimePosterCard
import `in`.anistreamhindi.app.ui.theme.AccentPrimary
import `in`.anistreamhindi.app.ui.theme.AccentWatch
import `in`.anistreamhindi.app.ui.theme.AmberNotice
import `in`.anistreamhindi.app.ui.theme.BorderGlassSoft
import `in`.anistreamhindi.app.ui.theme.GlassCard
import `in`.anistreamhindi.app.ui.theme.PlusJakartaSans
import `in`.anistreamhindi.app.ui.theme.TextMuted
import `in`.anistreamhindi.app.ui.theme.TextPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoPlayerScreen(
    animeId: String,
    initialEpisodeNumber: Int,
    state: AniStreamUiState,
    onLoadDetails: (String) -> Unit,
    onRecordWatch: (AnimeDto, Int, String) -> Unit,
    onBack: () -> Unit,
    onHomeClick: () -> Unit,
    onAnimeClick: (AnimeDto) -> Unit,
    onLikeClick: (AnimeDto) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val anime = state.animeList.firstOrNull { it.safeId == animeId }

    var selectedEpisodeNum by remember(animeId, initialEpisodeNumber) {
        mutableIntStateOf(initialEpisodeNumber)
    }
    var selectedLanguage by remember(animeId) { mutableStateOf("Hindi") }
    var selectedQuality by remember(animeId) { mutableStateOf("") }
    var forceWebView by remember(selectedEpisodeNum, selectedLanguage, selectedQuality) {
        mutableStateOf(false)
    }
    var isFullscreen by remember { mutableStateOf(false) }

    LaunchedEffect(animeId) {
        if (state.currentDetailAnimeId != animeId || state.detailEpisodes.isEmpty()) {
            onLoadDetails(animeId)
        }
    }

    // Handle orientation cleanly for fullscreen
    DisposableEffect(isFullscreen) {
        if (isFullscreen) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    BackHandler(enabled = isFullscreen) {
        isFullscreen = false
    }

    if (anime == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Anime not found", color = TextMuted, fontFamily = PlusJakartaSans)
        }
        return
    }

    val episodes = state.detailEpisodes
    val currentEpisode = episodes.firstOrNull { it.number == selectedEpisodeNum } ?: episodes.firstOrNull()
    val availableLanguages = remember(currentEpisode, anime) {
        currentEpisode?.languages?.ifEmpty { anime.normalizedLanguages } ?: anime.normalizedLanguages
    }
    val activeLanguage = if (availableLanguages.any { it.equals(selectedLanguage, true) }) {
        availableLanguages.first { it.equals(selectedLanguage, true) }
    } else {
        availableLanguages.firstOrNull() ?: "Hindi"
    }

    val serversForLang = currentEpisode?.servers?.filter {
        it.language.equals(activeLanguage, true)
    }.orEmpty().ifEmpty { currentEpisode?.servers.orEmpty() }

    val availableQualities = serversForLang.map { it.quality }.distinct().ifEmpty { listOf("720p") }
    val activeServer = serversForLang.firstOrNull { it.quality.equals(selectedQuality, true) }
        ?: serversForLang.firstOrNull()

    LaunchedEffect(currentEpisode?.number, activeLanguage) {
        if (currentEpisode != null) {
            onRecordWatch(anime, currentEpisode.number, activeLanguage)
        }
    }

    val moreAnime = remember(animeId, state.animeList) {
        state.animeList.filter { it.safeId != animeId }.take(15)
    }

    if (isFullscreen && activeServer != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (activeServer.isDirectStream && !forceWebView) {
                ExoVideoPlayer(
                    url = activeServer.streamUrl,
                    onErrorFallback = { forceWebView = true },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                EmbedWebPlayer(
                    url = activeServer.streamUrl,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x99000000))
                    .clickable { isFullscreen = false }
                    .padding(8.dp)
            ) {
                Icon(Icons.Rounded.FullscreenExit, contentDescription = "Exit Fullscreen", tint = Color.White)
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 48.dp)
    ) {
        item {
            AniStreamTopHeader(
                session = state.session,
                onLogoClick = onHomeClick,
                onProfileClick = onHomeClick,
                trailingAction = {
                    Text(
                        text = "Home",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onHomeClick() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clickable { onBack() }
            ) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = AccentWatch, modifier = Modifier.size(18.dp))
                Text(
                    text = "Back to Details",
                    color = AccentWatch,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Player Glass Card (exact match to final_step_26.png!)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = GlassCard,
                border = BorderStroke(1.dp, BorderGlassSoft)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            state.isEpisodesLoading -> {
                                CircularProgressIndicator(color = AccentWatch, strokeWidth = 2.5.dp)
                            }
                            activeServer == null || activeServer.streamUrl.isBlank() -> {
                                Text(
                                    text = "No video server available for this episode yet.",
                                    color = TextMuted,
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                            activeServer.isDirectStream && !forceWebView -> {
                                ExoVideoPlayer(
                                    url = activeServer.streamUrl,
                                    onErrorFallback = { forceWebView = true },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                EmbedWebPlayer(
                                    url = activeServer.streamUrl,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        if (activeServer != null) {
                            // Top-left quality pill like website
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xB3000000))
                                    .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(5.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = activeServer.quality,
                                    color = Color.White,
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }

                            // Fullscreen button
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xB3000000))
                                    .clickable { isFullscreen = true }
                                    .padding(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Fullscreen",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = currentEpisode?.title ?: "Episode ${selectedEpisodeNum}",
                            color = TextPrimary,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${anime.title} • $activeLanguage • Ep ${currentEpisode?.number ?: selectedEpisodeNum}",
                            color = TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.5.sp
                        )
                        if (state.session == null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "History: Login required to save watch history to cloud.",
                                color = AmberNotice,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        }

        // AUDIO + Video Quality + Download Glass Card (exact match to final_step_26.png!)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = GlassCard,
                border = BorderStroke(1.dp, BorderGlassSoft)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // AUDIO box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0E1017))
                            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "🌐 AUDIO:",
                            color = AccentWatch,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            val flags = mapOf(
                                "Hindi" to "🇮🇳",
                                "English" to "🇬🇧",
                                "Japanese" to "🇯🇵",
                                "Tamil" to "🌐",
                                "Telugu" to "🌐",
                                "Multi Language" to "🌐"
                            )
                            availableLanguages.forEach { lang ->
                                val active = lang.equals(activeLanguage, true)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (active) AccentWatch else Color(0xFF141724))
                                        .border(
                                            1.dp,
                                            if (active) AccentWatch else Color(0x26FFFFFF),
                                            RoundedCornerShape(5.dp)
                                        )
                                        .clickable {
                                            selectedLanguage = lang
                                            selectedQuality = ""
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text(text = flags[lang] ?: "🌐", fontSize = 10.sp)
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = lang,
                                        color = Color.White,
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "🎥 Video Quality",
                        color = AccentWatch,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableQualities.forEach { q ->
                            val isActive = q.equals(activeServer?.quality ?: availableQualities.first(), true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isActive) AccentWatch else Color(0xFF141724))
                                    .border(
                                        1.dp,
                                        if (isActive) AccentWatch else Color(0x26FFFFFF),
                                        RoundedCornerShape(999.dp)
                                    )
                                    .clickable { selectedQuality = q }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = q,
                                    color = Color.White,
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Playing: ${activeServer?.quality ?: "—"}",
                            color = TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (activeServer != null && activeServer.streamUrl.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x1AFFFFFF))
                                        .clickable {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(activeServer.streamUrl))
                                                )
                                            }
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Icon(Icons.Rounded.OpenInBrowser, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Browser", color = Color.White, fontFamily = PlusJakartaSans, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (!activeServer?.downloadUrl.isNullOrBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AccentPrimary)
                                        .clickable {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(activeServer!!.downloadUrl))
                                                )
                                            }
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Download", color = Color.White, fontFamily = PlusJakartaSans, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5-Column Select Episode Grid (exact match to final_step_26.png!)
        if (episodes.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = GlassCard,
                    border = BorderStroke(1.dp, BorderGlassSoft)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "📺 Select Episode",
                            color = AccentWatch,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        episodes.chunked(5).forEach { rowEps ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowEps.forEach { ep ->
                                    val isCurrent = ep.number == (currentEpisode?.number ?: selectedEpisodeNum)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isCurrent) AccentWatch else Color(0xFF141724))
                                            .border(
                                                1.dp,
                                                if (isCurrent) AccentWatch else Color(0x1FFFFFFF),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                selectedEpisodeNum = ep.number
                                                selectedQuality = ""
                                            }
                                            .padding(horizontal = 2.dp)
                                    ) {
                                        Text(
                                            text = ep.epLabel,
                                            color = Color.White,
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.5.sp
                                        )
                                        Text(
                                            text = "S${ep.seasonNumber} • ${ep.languages.firstOrNull()?.take(5) ?: "Hin"}",
                                            color = if (isCurrent) Color(0xF2FFFFFF) else TextMuted,
                                            fontFamily = PlusJakartaSans,
                                            fontSize = 7.5.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                                repeat(5 - rowEps.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Watch More Anime horizontal strip
        if (moreAnime.isNotEmpty()) {
            item {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔥 Watch More Anime",
                        color = TextPrimary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Recommended for you",
                        color = TextMuted,
                        fontFamily = PlusJakartaSans,
                        fontSize = 10.5.sp
                    )
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(moreAnime, key = { "more_${it.safeId}" }) { item ->
                        AnimePosterCard(
                            anime = item,
                            latestEpisodeNumber = state.latestEpisodes[item.safeId],
                            likesCount = state.likesCount[item.safeId] ?: 0,
                            isLiked = state.likedIds.contains(item.safeId),
                            onClick = { onAnimeClick(item) },
                            onLikeClick = { onLikeClick(item) },
                            modifier = Modifier.width(114.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExoVideoPlayer(
    url: String,
    onErrorFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                onErrorFallback()
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = true
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { it.player = player },
        modifier = modifier
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbedWebPlayer(
    url: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.BLACK)
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                        super.onShowCustomView(view, callback)
                    }
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val target = request?.url?.host.orEmpty().lowercase()
                        val allowed = Uri.parse(url).host.orEmpty().lowercase()
                        // Block obvious pop-under redirects outside the embed host
                        return if (allowed.isNotBlank() && !target.contains(allowed) && !target.contains("abyss") && !target.contains("cloudflare")) {
                            true
                        } else {
                            false
                        }
                    }
                }
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url) {
                webView.loadUrl(url)
            }
        },
        modifier = modifier
    )
}
