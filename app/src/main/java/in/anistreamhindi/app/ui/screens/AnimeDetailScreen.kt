package `in`.anistreamhindi.app.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import `in`.anistreamhindi.app.BuildConfig
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.ui.AniStreamUiState
import `in`.anistreamhindi.app.ui.components.AniStreamTopHeader
import `in`.anistreamhindi.app.ui.components.AnimePosterCard
import `in`.anistreamhindi.app.ui.components.SectionHeader
import `in`.anistreamhindi.app.ui.theme.AccentPrimary
import `in`.anistreamhindi.app.ui.theme.AccentSecondary
import `in`.anistreamhindi.app.ui.theme.AccentSoftText
import `in`.anistreamhindi.app.ui.theme.BorderAccent
import `in`.anistreamhindi.app.ui.theme.BorderGlass
import `in`.anistreamhindi.app.ui.theme.BorderGlassSoft
import `in`.anistreamhindi.app.ui.theme.GlassCard
import `in`.anistreamhindi.app.ui.theme.PlusJakartaSans
import `in`.anistreamhindi.app.ui.theme.StatusOngoing
import `in`.anistreamhindi.app.ui.theme.SurfaceCard
import `in`.anistreamhindi.app.ui.theme.TextBody
import `in`.anistreamhindi.app.ui.theme.TextMuted
import `in`.anistreamhindi.app.ui.theme.TextPlaceholder
import `in`.anistreamhindi.app.ui.theme.TextPrimary
import kotlin.math.ceil

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimeDetailScreen(
    animeId: String,
    state: AniStreamUiState,
    onLoadDetails: (String) -> Unit,
    onBack: () -> Unit,
    onWatchEpisode: (AnimeDto, Int) -> Unit,
    onAnimeClick: (AnimeDto) -> Unit,
    onLikeClick: (AnimeDto) -> Unit,
    onPostComment: (String, String) -> Unit
) {
    val context = LocalContext.current
    val anime = state.animeList.firstOrNull { it.safeId == animeId }
    var expandSynopsis by remember { mutableStateOf(false) }
    var epPage by remember { mutableIntStateOf(1) }
    var commentDraft by remember { mutableStateOf("") }

    LaunchedEffect(animeId) {
        onLoadDetails(animeId)
        epPage = 1
    }

    if (anime == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Anime not found", color = TextMuted, fontFamily = PlusJakartaSans)
        }
        return
    }

    val isLiked = state.likedIds.contains(anime.safeId)
    val likesCount = state.likesCount[anime.safeId] ?: 0
    val episodes = state.detailEpisodes
    val epPageSize = 24
    val totalEpPages = ceil(episodes.size / epPageSize.toDouble()).toInt().coerceAtLeast(1)
    val safeEpPage = epPage.coerceIn(1, totalEpPages)
    val pageEpisodes = episodes.drop((safeEpPage - 1) * epPageSize).take(epPageSize)

    val recommended = remember(anime.safeId, state.animeList) {
        val targetGenres = anime.genreList.toSet()
        state.animeList
            .filter { it.safeId != anime.safeId }
            .sortedByDescending { other -> other.genreList.count { it in targetGenres } }
            .take(9)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            AniStreamTopHeader(
                session = state.session,
                onLogoClick = onBack,
                onProfileClick = onBack,
                trailingAction = {
                    Text(
                        text = "Home",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onBack() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            )
            // Back to Home link
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clickable { onBack() }
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Back",
                    tint = AccentPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Back to Home",
                    color = AccentPrimary,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Hero Glass Card matching /anime/<slug>/
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0x940F111D),
                border = BorderStroke(1.dp, BorderGlassSoft)
            ) {
                Column {
                    // Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .background(SurfaceCard)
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
                                        colors = listOf(Color.Transparent, Color(0xE60F111D))
                                    )
                                )
                        )
                    }

                    // Poster + Title + Chips + Synopsis
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = anime.displayPoster,
                            contentDescription = anime.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(92.dp)
                                .height(134.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, BorderAccent, RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = anime.title,
                                color = TextPrimary,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                TagPill(
                                    text = anime.status ?: "Series",
                                    color = if (anime.isOngoing) StatusOngoing else AccentSoftText
                                )
                                anime.genreList.take(4).forEach { g ->
                                    TagPill(text = g, color = AccentSoftText)
                                }
                                TagPill(text = anime.displayLanguages, color = Color(0xFFD1D5DB))
                            }
                            if (!anime.season.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Format: ${anime.season}",
                                    color = TextMuted,
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }

                    if (!anime.description.isNullOrBlank()) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 14.dp)
                                .padding(bottom = 14.dp)
                                .clickable { expandSynopsis = !expandSynopsis }
                        ) {
                            Text(
                                text = anime.description,
                                color = TextBody,
                                fontFamily = PlusJakartaSans,
                                fontSize = 11.5.sp,
                                lineHeight = 17.sp,
                                maxLines = if (expandSynopsis) 20 else 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (expandSynopsis) "Show less" else "Read more",
                                color = AccentSoftText,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            // Action Buttons: Share, Watch Episode, Like
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x33FF003C))
                        .border(1.dp, Color(0x61FF2D5A), RoundedCornerShape(12.dp))
                        .clickable {
                            val firstEp = episodes.firstOrNull()?.number ?: 1
                            onWatchEpisode(anime, firstEp)
                        }
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (anime.isMovie) "Watch Movie" else "Watch Episode",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x14FFFFFF))
                        .border(1.dp, BorderGlassSoft, RoundedCornerShape(12.dp))
                        .clickable { onLikeClick(anime) }
                        .padding(horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) AccentPrimary else Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "$likesCount",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x14FFFFFF))
                        .border(1.dp, BorderGlassSoft, RoundedCornerShape(12.dp))
                        .clickable {
                            val shareText = "Watch ${anime.title} in Hindi on AniStream: ${BuildConfig.WEBSITE_URL}/anime/${anime.safeId}/"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Anime"))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Select Episode Card (4-column grid matching mobile details page)
        item {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(16.dp),
                color = GlassCard,
                border = BorderStroke(1.dp, BorderGlassSoft)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "📺 Select Episode",
                        color = TextPrimary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(10.dp))

                    if (state.isEpisodesLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = AccentPrimary, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                        }
                    } else if (episodes.isEmpty()) {
                        Text(
                            text = "No episodes uploaded yet. Check back soon or join Telegram for alerts.",
                            color = TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp)
                        )
                    } else {
                        pageEpisodes.chunked(4).forEach { rowEps ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.5.dp),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                rowEps.forEach { ep ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF121420))
                                            .border(1.dp, BorderAccent, RoundedCornerShape(10.dp))
                                            .clickable { onWatchEpisode(anime, ep.number) }
                                            .padding(horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = ep.epLabel,
                                            color = Color.White,
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        )
                                        Text(
                                            text = ep.languages.firstOrNull() ?: "Hindi",
                                            color = TextMuted,
                                            fontFamily = PlusJakartaSans,
                                            fontSize = 8.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                repeat(4 - rowEps.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        if (totalEpPages > 1) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EpPageBtn("‹ Prev", safeEpPage > 1) { epPage = safeEpPage - 1 }
                                Text(
                                    text = "Page $safeEpPage / $totalEpPages · ${episodes.size} Ep",
                                    color = TextMuted,
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 10.5.sp
                                )
                                EpPageBtn("Next ›", safeEpPage < totalEpPages) { epPage = safeEpPage + 1 }
                            }
                        }
                    }
                }
            }
        }

        // Comments section with Admin Reply badge
        item {
            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(16.dp),
                color = GlassCard,
                border = BorderStroke(1.dp, BorderGlassSoft)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "💬 Comments (${state.detailComments.size})",
                        color = TextPrimary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    if (state.session != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = commentDraft,
                                onValueChange = { commentDraft = it },
                                placeholder = {
                                    Text(
                                        "Write a comment or report issue...",
                                        color = TextPlaceholder,
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 11.5.sp
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0x14FFFFFF),
                                    unfocusedContainerColor = Color(0x0DFFFFFF),
                                    focusedBorderColor = AccentPrimary,
                                    unfocusedBorderColor = BorderGlassSoft,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    if (commentDraft.isNotBlank()) {
                                        onPostComment(anime.safeId, commentDraft)
                                        commentDraft = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentPrimary)
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = "Post", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        Text(
                            text = "Login from Profile tab to post a comment.",
                            color = TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (state.detailComments.isEmpty()) {
                        Text(
                            text = "No comments yet. Be the first!",
                            color = TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.sp
                        )
                    } else {
                        state.detailComments.take(15).forEach { c ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x0DFFFFFF))
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x40FF003C)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (c.userName?.firstOrNull() ?: 'U').uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = c.userName ?: "Anime Fan",
                                        color = Color.White,
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = c.commentText,
                                    color = TextBody,
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 11.5.sp
                                )
                                if (!c.adminReply.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0x1FFF003C))
                                            .border(1.dp, Color(0x4DFF003C), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "Admin Reply: ${c.adminReply}",
                                            color = AccentSoftText,
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recommended on AniStream
        if (recommended.isNotEmpty()) {
            item {
                Spacer(Modifier.height(16.dp))
                SectionHeader(emoji = "✨", title = "Recommended on AniStream")
            }
            val recRows = recommended.chunked(3)
            items(recRows.size) { rowIdx ->
                val rowItems = recRows[rowIdx]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { rec ->
                        AnimePosterCard(
                            anime = rec,
                            latestEpisodeNumber = state.latestEpisodes[rec.safeId],
                            likesCount = state.likesCount[rec.safeId] ?: 0,
                            isLiked = state.likedIds.contains(rec.safeId),
                            onClick = { onAnimeClick(rec) },
                            onLikeClick = { onLikeClick(rec) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TagPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp
        )
    }
}

@Composable
private fun EpPageBtn(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF151A27))
            .border(1.dp, if (enabled) AccentSecondary else Color(0x26FFFFFF), RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = if (enabled) Color.White else TextMuted,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}
