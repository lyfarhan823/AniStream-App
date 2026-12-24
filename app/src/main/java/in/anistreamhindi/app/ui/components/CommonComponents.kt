package `in`.anistreamhindi.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import `in`.anistreamhindi.app.BuildConfig
import `in`.anistreamhindi.app.R
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.data.model.AppConstants
import `in`.anistreamhindi.app.data.model.DisplayAnnouncement
import `in`.anistreamhindi.app.data.model.UserSession
import `in`.anistreamhindi.app.ui.theme.AccentBadgeText
import `in`.anistreamhindi.app.ui.theme.AccentBorderLeft
import `in`.anistreamhindi.app.ui.theme.AccentGradient
import `in`.anistreamhindi.app.ui.theme.AccentPrimary
import `in`.anistreamhindi.app.ui.theme.AccentSecondary
import `in`.anistreamhindi.app.ui.theme.BgBase
import `in`.anistreamhindi.app.ui.theme.BgDeep
import `in`.anistreamhindi.app.ui.theme.BorderAccent
import `in`.anistreamhindi.app.ui.theme.BorderGlass
import `in`.anistreamhindi.app.ui.theme.BorderGlassSoft
import `in`.anistreamhindi.app.ui.theme.GlassCard
import `in`.anistreamhindi.app.ui.theme.GlassDock
import `in`.anistreamhindi.app.ui.theme.GlassHeader
import `in`.anistreamhindi.app.ui.theme.GlowBlue
import `in`.anistreamhindi.app.ui.theme.GlowCrimson
import `in`.anistreamhindi.app.ui.theme.GlowPurple
import `in`.anistreamhindi.app.ui.theme.ModalCardBg
import `in`.anistreamhindi.app.ui.theme.PlusJakartaSans
import `in`.anistreamhindi.app.ui.theme.StatusCompleted
import `in`.anistreamhindi.app.ui.theme.StatusOngoing
import `in`.anistreamhindi.app.ui.theme.SurfaceCard
import `in`.anistreamhindi.app.ui.theme.TelegramBannerGradient
import `in`.anistreamhindi.app.ui.theme.TelegramBlue
import `in`.anistreamhindi.app.ui.theme.TelegramSub
import `in`.anistreamhindi.app.ui.theme.TextAnnouncement
import `in`.anistreamhindi.app.ui.theme.TextMuted
import `in`.anistreamhindi.app.ui.theme.TextPrimary

@Composable
fun AniStreamBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgBase)
            .drawBehind {
                // Exact 3 radial ambient glows matching https://anistreamhindi.in/
                drawRect(color = BgDeep)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlowPurple, Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.08f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.12f, size.height * 0.08f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlowCrimson, Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.22f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.92f, size.height * 0.22f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlowBlue, Color.Transparent),
                        center = Offset(size.width * 0.55f, size.height * 0.80f),
                        radius = size.width * 0.95f
                    ),
                    radius = size.width * 0.95f,
                    center = Offset(size.width * 0.55f, size.height * 0.80f)
                )
            }
    ) {
        content()
    }
}

@Composable
fun AniStreamTopHeader(
    session: UserSession?,
    onLogoClick: () -> Unit,
    onProfileClick: () -> Unit,
    trailingAction: @Composable (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = GlassHeader,
        border = BorderStroke(1.dp, BorderGlassSoft),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onLogoClick() }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_anistream_logo),
                    contentDescription = "AniStream Logo",
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(7.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AccentGradient)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "PRO",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.5.sp
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("Ani")
                        }
                        withStyle(SpanStyle(color = AccentPrimary, fontWeight = FontWeight.ExtraBold)) {
                            append("Stream")
                        }
                    },
                    fontFamily = PlusJakartaSans,
                    fontSize = 17.sp,
                    letterSpacing = (-0.5).sp
                )
            }

            if (trailingAction != null) {
                trailingAction()
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x1FFF003C))
                        .border(1.dp, Color(0x52FF648C), RoundedCornerShape(999.dp))
                        .clickable { onProfileClick() }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    if (!session?.avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = session?.avatarUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(AccentGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (session?.displayName?.firstOrNull() ?: 'U').uppercase(),
                                color = Color.White,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = session?.displayName?.substringBefore(" ")?.take(10) ?: "Login",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

enum class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home),
    ONGOING("ongoing", "Ongoing", Icons.Rounded.Bolt),
    SERIES("series", "Series", Icons.Rounded.Tv),
    MOVIES("movies", "Movies", Icons.Rounded.Movie),
    PROFILE("profile", "Profile", Icons.Rounded.Person)
}

@Composable
fun AniStreamBottomBar(
    currentRoute: String,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = GlassDock,
            border = BorderStroke(1.dp, BorderGlass),
            shadowElevation = 18.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) Color(0xFF26262B) else Color.Black)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) Color.White else Color(0x26FFFFFF),
                                    shape = RoundedCornerShape(9.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) Color.White else Color(0xFFB5B9C8),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            color = if (selected) Color.White else TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 9.sp
                        )
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        } else {
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    emoji: String,
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0x1CFF003C), Color(0x0AFFFFFF), Color.Transparent)
                )
            )
            .drawBehind {
                drawRect(
                    color = AccentBorderLeft,
                    topLeft = Offset.Zero,
                    size = androidx.compose.ui.geometry.Size(3.dp.toPx(), size.height)
                )
            }
            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$emoji $title",
                color = TextPrimary,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                letterSpacing = (-0.4).sp
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = TextMuted,
                    fontFamily = PlusJakartaSans,
                    fontSize = 10.5.sp
                )
            }
        }
        if (!actionText.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionText,
                color = AccentBadgeText,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onActionClick() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun TelegramBannerCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.TELEGRAM_URL)))
                }
            },
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, BorderGlass)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TelegramBannerGradient)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0x33229ED9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = "Telegram",
                        tint = TelegramBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Join AniStream Telegram",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                    Text(
                        text = "Release alerts & instant download updates",
                        color = TelegramSub,
                        fontFamily = PlusJakartaSans,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(TelegramBlue)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "JOIN TELEGRAM",
                    color = Color.White,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp
                )
                Spacer(Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
fun LanguageFilterRow(
    selectedLanguage: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val flags = mapOf(
        "Hindi" to "🇮🇳",
        "English" to "🇬🇧",
        "Japanese" to "🇯🇵",
        "Tamil" to "🌐",
        "Telugu" to "🌐",
        "All Languages" to "✨"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppConstants.LANGUAGES.forEach { lang ->
            val active = selectedLanguage.equals(lang, ignoreCase = true)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (active) Color(0x38FF003C) else Color(0x14FFFFFF))
                    .border(
                        width = 1.dp,
                        color = if (active) Color(0x99FF416B) else BorderGlassSoft,
                        shape = RoundedCornerShape(999.dp)
                    )
                    .clickable { onSelect(lang) }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(text = flags[lang] ?: "🌐", fontSize = 11.sp)
                Spacer(Modifier.width(5.dp))
                Text(
                    text = lang,
                    color = if (active) Color.White else Color(0xFFD1D5DB),
                    fontFamily = PlusJakartaSans,
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun GenreFilterRow(
    selectedGenre: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppConstants.GENRES.forEach { genre ->
            val active = selectedGenre.equals(genre, ignoreCase = true)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (active) Color(0x33FF003C) else Color(0x12FFFFFF))
                    .border(
                        width = 1.dp,
                        color = if (active) Color(0x80FF416B) else BorderGlassSoft,
                        shape = RoundedCornerShape(999.dp)
                    )
                    .clickable { onSelect(genre) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = genre,
                    color = if (active) Color.White else TextMuted,
                    fontFamily = PlusJakartaSans,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun AnimePosterCard(
    anime: AnimeDto,
    latestEpisodeNumber: Int?,
    likesCount: Int,
    isLiked: Boolean,
    onClick: () -> Unit,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "epPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = GlassCard,
        border = BorderStroke(1.dp, BorderGlass)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .background(SurfaceCard)
            ) {
                AsyncImage(
                    model = anime.displayPoster,
                    contentDescription = anime.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Bottom gradient fade into card body
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xFA0D0F1A))
                            )
                        )
                )

                // Top-left status badge
                val badgeText: String
                val badgeBg: Color
                val badgeBorder: Color?
                when {
                    anime.isMovie -> {
                        badgeText = "🎬 Movie"
                        badgeBg = AccentPrimary
                        badgeBorder = null
                    }
                    anime.isOngoing -> {
                        badgeText = "Ongoing"
                        badgeBg = StatusOngoing
                        badgeBorder = null
                    }
                    else -> {
                        badgeText = anime.status?.takeIf { it.isNotBlank() } ?: "Completed"
                        badgeBg = StatusCompleted
                        badgeBorder = Color(0x26FFFFFF)
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .then(
                            if (badgeBorder != null) Modifier.border(1.dp, badgeBorder, RoundedCornerShape(6.dp))
                            else Modifier
                        )
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp
                    )
                }

                // Top-right pulsing new episode badge
                if (anime.isOngoing && latestEpisodeNumber != null && latestEpisodeNumber > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        AccentPrimary.copy(alpha = pulseAlpha),
                                        AccentSecondary.copy(alpha = pulseAlpha)
                                    )
                                )
                            )
                            .border(1.dp, Color(0x99FFFFFF), RoundedCornerShape(999.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "EP $latestEpisodeNumber",
                            color = Color.White,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 7.5.sp
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Text(
                    text = anime.title,
                    color = TextPrimary,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = buildString {
                        if (!anime.season.isNullOrBlank()) append("${anime.season} • ")
                        append(anime.displayLanguages)
                    },
                    color = TextMuted,
                    fontFamily = PlusJakartaSans,
                    fontSize = 8.5.sp,
                    lineHeight = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(22.dp)
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isLiked) Color(0x33FF003C) else Color(0x0DFFFFFF))
                        .border(
                            1.dp,
                            if (isLiked) Color(0x80FF2A5F) else Color(0x14FFFFFF),
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onLikeClick() }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) AccentPrimary else TextMuted,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = likesCount.toString(),
                        color = if (isLiked) Color.White else TextMuted,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AnnouncementPopupDialog(
    announcement: DisplayAnnouncement,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD1000000))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = ModalCardBg,
                border = BorderStroke(1.dp, BorderGlass),
                shadowElevation = 24.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0x14FFFFFF))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0x21FF003C))
                                .border(1.dp, Color(0x4DFF003C), RoundedCornerShape(15.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = AccentBadgeText,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = announcement.badge.ifBlank { "🔥 IMPORTANT ANNOUNCEMENTS 🔥" }.uppercase(),
                            color = AccentBadgeText,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = announcement.title,
                            color = TextPrimary,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center
                        )
                        if (!announcement.imageUrl.isNullOrBlank()) {
                            Spacer(Modifier.height(12.dp))
                            AsyncImage(
                                model = announcement.imageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, BorderGlassSoft, RoundedCornerShape(12.dp))
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = announcement.message,
                            color = TextAnnouncement,
                            fontFamily = PlusJakartaSans,
                            fontSize = 12.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Center
                        )
                        if (!announcement.buttonText.isNullOrBlank() && !announcement.buttonLink.isNullOrBlank()) {
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = Color(0x26229ED9),
                                border = BorderStroke(1.dp, Color(0x66229ED9)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(announcement.buttonLink))
                                            )
                                        }
                                    }
                            ) {
                                Text(
                                    text = announcement.buttonText,
                                    color = Color.White,
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .background(AccentGradient, RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = "Got it",
                                color = Color.White,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "ANISTREAM HINDI",
                            color = Color(0xFF666D80),
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 1.4.sp
                        )
                    }
                }
            }
        }
    }
}
