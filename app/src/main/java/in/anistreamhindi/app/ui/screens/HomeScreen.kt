package `in`.anistreamhindi.app.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.ui.AniStreamUiState
import `in`.anistreamhindi.app.ui.components.AniStreamTopHeader
import `in`.anistreamhindi.app.ui.components.AnimePosterCard
import `in`.anistreamhindi.app.ui.components.AnnouncementPopupDialog
import `in`.anistreamhindi.app.ui.components.GenreFilterRow
import `in`.anistreamhindi.app.ui.components.LanguageFilterRow
import `in`.anistreamhindi.app.ui.components.SectionHeader
import `in`.anistreamhindi.app.ui.components.TelegramBannerCard
import `in`.anistreamhindi.app.ui.theme.AccentGradient
import `in`.anistreamhindi.app.ui.theme.AccentPrimary
import `in`.anistreamhindi.app.ui.theme.AccentSecondary
import `in`.anistreamhindi.app.ui.theme.AccentSoftText
import `in`.anistreamhindi.app.ui.theme.BgDeep
import `in`.anistreamhindi.app.ui.theme.BorderAccent
import `in`.anistreamhindi.app.ui.theme.BorderGlass
import `in`.anistreamhindi.app.ui.theme.BorderGlassSoft
import `in`.anistreamhindi.app.ui.theme.PlusJakartaSans
import `in`.anistreamhindi.app.ui.theme.SurfaceDark
import `in`.anistreamhindi.app.ui.theme.TextHeroDesc
import `in`.anistreamhindi.app.ui.theme.TextMuted
import `in`.anistreamhindi.app.ui.theme.TextPlaceholder
import `in`.anistreamhindi.app.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil

@Composable
fun HomeScreen(
    state: AniStreamUiState,
    onRefresh: () -> Unit,
    onExploreSeries: () -> Unit,
    onExploreMovies: () -> Unit,
    onProfileClick: () -> Unit,
    onAnimeClick: (AnimeDto) -> Unit,
    onLikeClick: (AnimeDto) -> Unit,
    onLanguageSelect: (String) -> Unit,
    onGenreSelect: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onPageChange: (Int) -> Unit,
    onDismissAnnouncement: () -> Unit
) {
    val pageSize = 12
    val catalog = state.filteredCatalog
    val totalPages = ceil(catalog.size / pageSize.toDouble()).toInt().coerceAtLeast(1)
    val safePage = state.catalogPage.coerceIn(1, totalPages)
    val pagedItems = catalog.drop((safePage - 1) * pageSize).take(pageSize)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp)
    ) {
        // 1. Header with PRO AniStream logo
        item {
            AniStreamTopHeader(
                session = state.session,
                onLogoClick = { },
                onProfileClick = onProfileClick
            )
        }

        // 2. Hero: "Your Anime Universe. In Hindi." with "Explore Series" & "Anime Movies"
        item {
            HeroIntroCard(
                onExploreSeries = onExploreSeries,
                onExploreMovies = onExploreMovies
            )
        }

        // 3. Banner slider with left/right arrows
        if (state.bannerFeatured.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                FeaturedBannerSlider(
                    items = state.bannerFeatured,
                    onAnimeClick = onAnimeClick
                )
            }
        }

        // 4. Language filter & Genre filter
        item {
            Spacer(Modifier.height(14.dp))
            LanguageFilterRow(
                selectedLanguage = state.selectedLanguage,
                onSelect = onLanguageSelect
            )
            Spacer(Modifier.height(8.dp))
            GenreFilterRow(
                selectedGenre = state.selectedGenre,
                onSelect = onGenreSelect
            )
        }

        // 5. "Join AniStream Telegram" card
        item {
            Spacer(Modifier.height(14.dp))
            TelegramBannerCard()
        }

        // Loading / Error state banner
        if (state.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AccentPrimary, strokeWidth = 3.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Loading AniStream library…",
                            color = TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else if (state.errorMessage != null && state.animeList.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0x26FF003C),
                    border = BorderStroke(1.dp, BorderAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Could not load anime data",
                            color = Color.White,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.errorMessage,
                            color = TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Retry", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // 6. Ongoing Series
            if (state.ongoingList.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(16.dp))
                    SectionHeader(
                        emoji = "⚡",
                        title = "Ongoing Series",
                        subtitle = "Currently running weekly episodes",
                        actionText = "View all →",
                        onActionClick = onExploreSeries
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.ongoingList, key = { "ongoing_${it.safeId}" }) { anime ->
                            AnimePosterCard(
                                anime = anime,
                                latestEpisodeNumber = state.latestEpisodes[anime.safeId],
                                likesCount = state.likesCount[anime.safeId] ?: 0,
                                isLiked = state.likedIds.contains(anime.safeId),
                                onClick = { onAnimeClick(anime) },
                                onLikeClick = { onLikeClick(anime) },
                                modifier = Modifier.width(114.dp)
                            )
                        }
                    }
                }
            }

            // 7. Anime Series
            if (state.seriesList.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(18.dp))
                    SectionHeader(
                        emoji = "📺",
                        title = "Anime Series",
                        subtitle = "Complete seasons and episodic series",
                        actionText = "${state.seriesList.size} titles →",
                        onActionClick = onExploreSeries
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.seriesList.take(30), key = { "series_${it.safeId}" }) { anime ->
                            AnimePosterCard(
                                anime = anime,
                                latestEpisodeNumber = state.latestEpisodes[anime.safeId],
                                likesCount = state.likesCount[anime.safeId] ?: 0,
                                isLiked = state.likedIds.contains(anime.safeId),
                                onClick = { onAnimeClick(anime) },
                                onLikeClick = { onLikeClick(anime) },
                                modifier = Modifier.width(114.dp)
                            )
                        }
                    }
                }
            }

            // 8. Anime Movies
            if (state.moviesList.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(18.dp))
                    SectionHeader(
                        emoji = "🎬",
                        title = "Anime Movies",
                        subtitle = "Standalone movies & theatrical releases",
                        actionText = "${state.moviesList.size} movies →",
                        onActionClick = onExploreMovies
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.moviesList, key = { "movie_${it.safeId}" }) { anime ->
                            AnimePosterCard(
                                anime = anime,
                                latestEpisodeNumber = state.latestEpisodes[anime.safeId],
                                likesCount = state.likesCount[anime.safeId] ?: 0,
                                isLiked = state.likedIds.contains(anime.safeId),
                                onClick = { onAnimeClick(anime) },
                                onLikeClick = { onLikeClick(anime) },
                                modifier = Modifier.width(114.dp)
                            )
                        }
                    }
                }
            }

            // 9. All Anime Catalog with search and filters
            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    emoji = "📚",
                    title = "All Anime Catalog",
                    subtitle = "${catalog.size} anime matching filters"
                )
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            "Search series, movies, genre or language...",
                            color = TextPlaceholder,
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = AccentSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(999.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0x14FFFFFF),
                        unfocusedContainerColor = Color(0x12FFFFFF),
                        focusedBorderColor = AccentPrimary,
                        unfocusedBorderColor = BorderGlassSoft,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = AccentPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            if (pagedItems.isEmpty()) {
                item {
                    Text(
                        text = "No anime found matching your filter.",
                        color = TextMuted,
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp)
                    )
                }
            } else {
                val rows = pagedItems.chunked(3)
                items(rows.size) { rowIndex ->
                    val rowItems = rows[rowIndex]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { anime ->
                            AnimePosterCard(
                                anime = anime,
                                latestEpisodeNumber = state.latestEpisodes[anime.safeId],
                                likesCount = state.likesCount[anime.safeId] ?: 0,
                                isLiked = state.likedIds.contains(anime.safeId),
                                onClick = { onAnimeClick(anime) },
                                onLikeClick = { onLikeClick(anime) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Pagination bar matching website (#allAnime .pagination)
                item {
                    Spacer(Modifier.height(14.dp))
                    PaginationBar(
                        currentPage = safePage,
                        totalPages = totalPages,
                        onPageChange = onPageChange
                    )
                }
            }

            // Footer
            item {
                Spacer(Modifier.height(22.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x26FF003C))
                )
                Text(
                    text = "© 2026 AniStream · High Quality Anime Discovery",
                    color = TextMuted,
                    fontFamily = PlusJakartaSans,
                    fontSize = 10.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp)
                )
            }
        }
    }

    // 10. Announcement popup with "Got it" button
    if (state.showAnnouncement && state.activeAnnouncement != null) {
        AnnouncementPopupDialog(
            announcement = state.activeAnnouncement,
            onDismiss = onDismissAnnouncement
        )
    }
}

@Composable
private fun HeroIntroCard(
    onExploreSeries: () -> Unit,
    onExploreMovies: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xCC0A0C14),
        border = BorderStroke(1.dp, BorderGlass)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0x2EFF003C), Color(0x26752896), Color(0x14040508))
                    )
                )
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x33FF003C))
                        .border(1.dp, Color(0x6BFF5A82), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "✦ ANISTREAM IN HINDI",
                        color = AccentSoftText,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.8.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) {
                            append("Your Anime Universe.\n")
                        }
                        withStyle(SpanStyle(brush = AccentGradient)) {
                            append("In Hindi.")
                        }
                    },
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp,
                    lineHeight = 31.sp,
                    letterSpacing = (-0.8).sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Stream high-quality Anime Series and Anime Movies with Hindi audio on demand.",
                    color = TextHeroDesc,
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Anime Series", "Anime Movies", "Hindi Dub").forEach { chip ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x0DFFFFFF))
                                .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = chip,
                                color = Color(0xFFD1D5DB),
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(AccentGradient)
                            .clickable { onExploreSeries() }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tv,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Explore Series",
                            color = Color.White,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x1FFFFFFF))
                            .border(1.dp, Color(0x38FFFFFF), RoundedCornerShape(999.dp))
                            .clickable { onExploreMovies() }
                            .padding(horizontal = 15.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Movie,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Anime Movies",
                            color = Color.White,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedBannerSlider(
    items: List<AnimeDto>,
    onAnimeClick: (AnimeDto) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { items.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(items.size) {
        if (items.size > 1) {
            while (true) {
                delay(5500)
                val next = (pagerState.currentPage + 1) % items.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF080811),
        border = BorderStroke(1.dp, BorderGlass)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val anime = items[page]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onAnimeClick(anime) }
                ) {
                    AsyncImage(
                        model = anime.displayBanner,
                        contentDescription = anime.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x2E040508),
                                        Color(0x8C040508),
                                        BgDeep
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 14.dp, end = 14.dp, bottom = 44.dp)
                    ) {
                        Text(
                            text = anime.title,
                            color = Color.White,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${anime.genreList.take(3).joinToString(" • ")}  |  ${anime.displayLanguages}",
                            color = Color(0xFFD1D5DB),
                            fontFamily = PlusJakartaSans,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(AccentGradient)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Watch Now",
                                color = Color.White,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }

            // Left / Right circular arrow buttons + expanding dots matching website
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xD90A0C14))
                        .border(1.dp, BorderAccent, CircleShape)
                        .clickable {
                            scope.launch {
                                val prev = if (pagerState.currentPage == 0) items.lastIndex else pagerState.currentPage - 1
                                pagerState.animateScrollToPage(prev)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(items.size) { index ->
                        val active = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(if (active) 16.dp else 6.dp, label = "dotW")
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(if (active) AccentPrimary else Color(0x40FFFFFF))
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xD90A0C14))
                        .border(1.dp, BorderAccent, CircleShape)
                        .clickable {
                            scope.launch {
                                val next = (pagerState.currentPage + 1) % items.size
                                pagerState.animateScrollToPage(next)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PaginationBar(
    currentPage: Int,
    totalPages: Int,
    onPageChange: (Int) -> Unit
) {
    if (totalPages <= 1) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PageBtn(
            label = "Prev",
            enabled = currentPage > 1,
            active = false,
            wide = true,
            onClick = { onPageChange(currentPage - 1) }
        )
        Spacer(Modifier.width(6.dp))

        val pages = buildList {
            add(1)
            val start = (currentPage - 1).coerceAtLeast(2)
            val end = (currentPage + 1).coerceAtMost(totalPages - 1)
            for (p in start..end) add(p)
            if (totalPages > 1) add(totalPages)
        }.distinct().sorted()

        var prev = 0
        pages.forEach { p ->
            if (prev != 0 && p - prev > 1) {
                Text(
                    text = "…",
                    color = TextMuted,
                    fontFamily = PlusJakartaSans,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            PageBtn(
                label = p.toString(),
                enabled = true,
                active = p == currentPage,
                wide = false,
                onClick = { onPageChange(p) }
            )
            Spacer(Modifier.width(5.dp))
            prev = p
        }

        PageBtn(
            label = "Next",
            enabled = currentPage < totalPages,
            active = false,
            wide = true,
            onClick = { onPageChange(currentPage + 1) }
        )
    }
}

@Composable
private fun PageBtn(
    label: String,
    enabled: Boolean,
    active: Boolean,
    wide: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .then(if (wide) Modifier.padding(horizontal = 2.dp) else Modifier.width(36.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) AccentPrimary else SurfaceDark)
            .border(
                1.dp,
                if (active) AccentPrimary else BorderGlassSoft,
                RoundedCornerShape(10.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = if (wide) 11.dp else 0.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = when {
                active -> Color.Black
                enabled -> AccentSecondary
                else -> Color(0xFF4B5563)
            },
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.5.sp
        )
    }
}
