package `in`.anistreamhindi.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import `in`.anistreamhindi.app.BuildConfig
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.ui.AniStreamUiState
import `in`.anistreamhindi.app.ui.components.AniStreamTopHeader
import `in`.anistreamhindi.app.ui.theme.AccentGradient
import `in`.anistreamhindi.app.ui.theme.AccentPrimary
import `in`.anistreamhindi.app.ui.theme.AccentSecondary
import `in`.anistreamhindi.app.ui.theme.AccentSoftText
import `in`.anistreamhindi.app.ui.theme.AmberNotice
import `in`.anistreamhindi.app.ui.theme.BorderAccent
import `in`.anistreamhindi.app.ui.theme.BorderGlass
import `in`.anistreamhindi.app.ui.theme.BorderGlassSoft
import `in`.anistreamhindi.app.ui.theme.GlassCard
import `in`.anistreamhindi.app.ui.theme.PlusJakartaSans
import `in`.anistreamhindi.app.ui.theme.StatusOngoing
import `in`.anistreamhindi.app.ui.theme.TelegramBlue
import `in`.anistreamhindi.app.ui.theme.TextMuted
import `in`.anistreamhindi.app.ui.theme.TextPlaceholder
import `in`.anistreamhindi.app.ui.theme.TextPrimary

@Composable
fun ProfileScreen(
    state: AniStreamUiState,
    googleOAuthUrl: String,
    onLogoClick: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    onClearAuthFeedback: () -> Unit,
    onSignOut: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onReopenAnnouncement: () -> Unit,
    onAnimeClick: (AnimeDto) -> Unit,
    onResumeWatch: (String, Int) -> Unit
) {
    val context = LocalContext.current
    val session = state.session

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp)
    ) {
        item {
            AniStreamTopHeader(
                session = session,
                onLogoClick = onLogoClick,
                onProfileClick = { }
            )
        }

        if (session == null) {
            item {
                AuthPanel(
                    isBusy = state.isAuthBusy,
                    error = state.authError,
                    success = state.authSuccess,
                    onClearFeedback = onClearAuthFeedback,
                    onSignIn = onSignIn,
                    onSignUp = onSignUp,
                    onForgotPassword = onForgotPassword,
                    onGoogleLogin = {
                        runCatching {
                            CustomTabsIntent.Builder().build()
                                .launchUrl(context, Uri.parse(googleOAuthUrl))
                        }.onFailure {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(googleOAuthUrl)))
                        }
                    }
                )
            }
        } else {
            // Logged-in Profile Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = GlassCard,
                    border = BorderStroke(1.dp, BorderGlass)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!session.avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = session.avatarUrl,
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, AccentPrimary, CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(AccentGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (session.displayName.firstOrNull() ?: 'U').uppercase(),
                                    color = Color.White,
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = session.displayName,
                            color = TextPrimary,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = session.email,
                            color = TextMuted,
                            fontFamily = PlusJakartaSans,
                            fontSize = 12.sp
                        )
                        if (session.role.canAccessAdmin) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (session.role.isOwner) Color(0x33F59E0B) else Color(0x33FF003C)
                                    )
                                    .border(
                                        1.dp,
                                        if (session.role.isOwner) AmberNotice else AccentPrimary,
                                        RoundedCornerShape(999.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = if (session.role.isOwner) AmberNotice else AccentSoftText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = session.role.label.uppercase(),
                                    color = if (session.role.isOwner) AmberNotice else AccentSoftText,
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatChip("History", state.watchHistory.size.toString(), Modifier.weight(1f))
                            StatChip("Liked", state.likedIds.size.toString(), Modifier.weight(1f))
                        }
                    }
                }
            }

            // STRICT ROLE GATE: Admin / Owner Dashboard is ONLY visible to OWNER and ADMIN.
            // Normal users NEVER see this card anywhere in the app.
            if (session.role.canAccessAdmin) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenAdminPanel() },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, BorderAccent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0x40FF003C), Color(0x88141622))
                                    )
                                )
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AccentGradient),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (session.role.isOwner) "Owner & Admin Dashboard" else "Admin Dashboard",
                                        color = Color.White,
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp
                                    )
                                    Text(
                                        text = if (session.role.isOwner) {
                                            "Manage anime, episodes, popup, comments & admins"
                                        } else {
                                            "Manage anime, episodes, streams, popup & comments"
                                        },
                                        color = Color(0xFFE5E7EB),
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Watch History
            if (state.watchHistory.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "⏱ Continue Watching",
                        color = TextPrimary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.watchHistory, key = { "${it.animeId}_${it.episodeNumber}" }) { entry ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GlassCard,
                                border = BorderStroke(1.dp, BorderGlassSoft),
                                modifier = Modifier
                                    .width(122.dp)
                                    .clickable { onResumeWatch(entry.animeId, entry.episodeNumber) }
                            ) {
                                Column {
                                    AsyncImage(
                                        model = entry.thumbnailUrl,
                                        contentDescription = entry.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                    )
                                    Column(modifier = Modifier.padding(7.dp)) {
                                        Text(
                                            text = entry.title,
                                            color = Color.White,
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "EP ${entry.episodeNumber} • ${entry.language}",
                                            color = AccentSoftText,
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Liked Anime
            val likedAnime = state.animeList.filter { state.likedIds.contains(it.safeId) }
            if (likedAnime.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "❤️ Liked Anime",
                        color = TextPrimary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(likedAnime, key = { "liked_${it.safeId}" }) { anime ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GlassCard,
                                border = BorderStroke(1.dp, BorderGlassSoft),
                                modifier = Modifier
                                    .width(106.dp)
                                    .clickable { onAnimeClick(anime) }
                            ) {
                                Column {
                                    AsyncImage(
                                        model = anime.displayPoster,
                                        contentDescription = anime.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(142.dp)
                                    )
                                    Text(
                                        text = anime.title,
                                        color = Color.White,
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Announcements & Logout
            item {
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = GlassCard,
                    border = BorderStroke(1.dp, BorderGlassSoft)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onReopenAnnouncement() }
                                .padding(14.dp)
                        ) {
                            Icon(Icons.Rounded.Campaign, null, tint = AccentSoftText, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Latest Announcement", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Icon(Icons.Rounded.ChevronRight, null, tint = TextMuted)
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0x14FFFFFF)))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSignOut() }
                                .padding(14.dp)
                        ) {
                            Icon(Icons.Rounded.Logout, null, tint = AccentPrimary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Logout", color = AccentPrimary, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Support Card (matching profile.html)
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
                        text = "Support & Community",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SupportTile(
                            title = "Telegram",
                            subtitle = "@Anistream_hindi",
                            icon = Icons.Rounded.Send,
                            accent = TelegramBlue,
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.TELEGRAM_URL)))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SupportTile(
                            title = "Website",
                            subtitle = "anistreamhindi.in",
                            icon = Icons.Rounded.Language,
                            accent = AccentSecondary,
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.WEBSITE_URL)))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthPanel(
    isBusy: Boolean,
    error: String?,
    success: String?,
    onClearFeedback: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    onGoogleLogin: () -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xCC0E101A),
        border = BorderStroke(1.dp, BorderGlass)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "● ANISTREAM",
                    color = AccentPrimary,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x1AFFFFFF))
                        .padding(3.dp)
                ) {
                    listOf(false to "Login", true to "Sign Up").forEach { (tabVal, label) ->
                        val active = isSignUp == tabVal
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .then(
                                    if (active) Modifier.background(AccentGradient)
                                    else Modifier.background(Color.Transparent)
                                )
                                .clickable {
                                    isSignUp = tabVal
                                    onClearFeedback()
                                }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else TextMuted,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color(0x26FF003C))
                    .border(1.dp, BorderAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, null, tint = AccentSoftText, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (isSignUp) "Create your key." else "Welcome back.",
                color = Color.White,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp
            )
            Text(
                text = if (isSignUp) "Make your AniStream account in seconds." else "Login to continue watching.",
                color = TextMuted,
                fontFamily = PlusJakartaSans,
                fontSize = 11.5.sp
            )

            Spacer(Modifier.height(16.dp))
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0x14FFFFFF),
                unfocusedContainerColor = Color(0x0DFFFFFF),
                focusedBorderColor = AccentPrimary,
                unfocusedBorderColor = BorderGlassSoft,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = AccentPrimary
            )

            if (isSignUp) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name", fontFamily = PlusJakartaSans, fontSize = 11.5.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address", fontFamily = PlusJakartaSans, fontSize = 11.5.sp) },
                singleLine = true,
                shape = RoundedCornerShape(13.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(if (isSignUp) "Password (min 8 chars)" else "Password", fontFamily = PlusJakartaSans, fontSize = 11.5.sp) },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle password",
                            tint = TextMuted
                        )
                    }
                },
                shape = RoundedCornerShape(13.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            if (isSignUp) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("Confirm password", fontFamily = PlusJakartaSans, fontSize = 11.5.sp) },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    shape = RoundedCornerShape(13.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = "Forgot password?",
                        color = AccentSoftText,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clickable { onForgotPassword(email) }
                    )
                }
            }

            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = error,
                    color = AccentPrimary,
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
            if (!success.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = success,
                    color = StatusOngoing,
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    if (isSignUp) onSignUp(name, email, password, confirm) else onSignIn(email, password)
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .background(AccentGradient, RoundedCornerShape(13.dp))
            ) {
                if (isBusy) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text(
                        text = if (isSignUp) "● Create Account" else "● Login",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "OR CONTINUE WITH",
                color = TextPlaceholder,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onGoogleLogin,
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(1.dp, BorderGlass),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0x0DFFFFFF),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text(
                    text = "Continue with Google",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x0DFFFFFF))
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Color.White,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp
        )
        Text(
            text = label,
            color = TextMuted,
            fontFamily = PlusJakartaSans,
            fontSize = 10.5.sp
        )
    }
}

@Composable
private fun SupportTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(10.dp)
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
            Text(subtitle, color = TextMuted, fontFamily = PlusJakartaSans, fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
