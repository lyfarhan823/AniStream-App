package `in`.anistreamhindi.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.data.model.AnnouncementPopupDto
import `in`.anistreamhindi.app.data.model.AppConstants
import `in`.anistreamhindi.app.data.model.UserRole
import `in`.anistreamhindi.app.ui.AniStreamUiState
import `in`.anistreamhindi.app.ui.theme.AccentGradient
import `in`.anistreamhindi.app.ui.theme.AccentPrimary
import `in`.anistreamhindi.app.ui.theme.AccentSecondary
import `in`.anistreamhindi.app.ui.theme.AccentSoftText
import `in`.anistreamhindi.app.ui.theme.AmberNotice
import `in`.anistreamhindi.app.ui.theme.BorderAccent
import `in`.anistreamhindi.app.ui.theme.BorderGlass
import `in`.anistreamhindi.app.ui.theme.BorderGlassSoft
import `in`.anistreamhindi.app.ui.theme.GlassCard
import `in`.anistreamhindi.app.ui.theme.ModalCardBg
import `in`.anistreamhindi.app.ui.theme.PlusJakartaSans
import `in`.anistreamhindi.app.ui.theme.StatusOngoing
import `in`.anistreamhindi.app.ui.theme.TextMuted
import `in`.anistreamhindi.app.ui.theme.TextPrimary

private enum class AdminTab(val label: String, val ownerOnly: Boolean = false) {
    OVERVIEW("Overview"),
    ANIME("Anime"),
    EPISODES("Episodes"),
    POPUP("Popup"),
    COMMENTS("Comments"),
    ADMINS("Admins", ownerOnly = true)
}

@Composable
fun AdminPanelScreen(
    state: AniStreamUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSaveAnime: (String?, AnimeDto) -> Unit,
    onDeleteAnime: (String) -> Unit,
    onAddEpisode: (AnimeDto, Int, String, String) -> Unit,
    onAddLanguageEpisode: (AnimeDto, Int, Int, String, String, String) -> Unit,
    onAddEpisodeLink: (AnimeDto, Int, String, String, String, String) -> Unit,
    onSavePopup: (AnnouncementPopupDto) -> Unit,
    onReplyComment: (Long, String) -> Unit,
    onDeleteComment: (Long) -> Unit,
    onSetMemberRole: (String, UserRole) -> Unit,
    onClearFeedback: () -> Unit
) {
    val session = state.session
    // Hard guard: normal users can never access this screen even via direct route
    if (session == null || !session.role.canAccessAdmin) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Icon(Icons.Rounded.Shield, null, tint = AccentPrimary, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(10.dp))
                Text("Access Denied", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("Only Owner and Admin accounts can open this dashboard.", color = TextMuted, fontFamily = PlusJakartaSans, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)) {
                    Text("Go Back", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val visibleTabs = remember(session.role) {
        AdminTab.entries.filter { !it.ownerOnly || session.role.isOwner }
    }
    var activeTab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var editingAnime by remember { mutableStateOf<AnimeDto?>(null) }
    var showAddAnimeDialog by remember { mutableStateOf(false) }
    var deleteConfirmAnime by remember { mutableStateOf<AnimeDto?>(null) }

    LaunchedEffect(Unit) {
        onRefresh()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = Color.White)
                }
                Icon(Icons.Rounded.AdminPanelSettings, null, tint = AccentPrimary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = if (session.role.isOwner) "Owner Admin Panel" else "Admin Panel",
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Role: ${session.role.label} • ${session.email}",
                        color = TextMuted,
                        fontFamily = PlusJakartaSans,
                        fontSize = 10.sp
                    )
                }
            }
            IconButton(onClick = onRefresh) {
                if (state.isAdminBusy) {
                    CircularProgressIndicator(color = AccentPrimary, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
            }
        }

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleTabs.forEach { tab ->
                val selected = activeTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) Color(0x38FF003C) else Color(0x14FFFFFF))
                        .border(1.dp, if (selected) AccentPrimary else BorderGlassSoft, RoundedCornerShape(999.dp))
                        .clickable {
                            activeTab = tab
                            onClearFeedback()
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = tab.label,
                        color = if (selected) Color.White else TextMuted,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        // Status feedback banner
        if (!state.adminMessage.isNullOrBlank() || !state.adminError.isNullOrBlank()) {
            val isErr = !state.adminError.isNullOrBlank()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                color = if (isErr) Color(0x2EFF003C) else Color(0x2600B862),
                border = BorderStroke(1.dp, if (isErr) AccentPrimary else StatusOngoing)
            ) {
                Text(
                    text = state.adminError ?: state.adminMessage.orEmpty(),
                    color = Color.White,
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Tab content
        when (activeTab) {
            AdminTab.OVERVIEW -> AdminOverviewTab(state, onOpenAddAnime = {
                editingAnime = null
                showAddAnimeDialog = true
            }, onJumpTab = { activeTab = it })

            AdminTab.ANIME -> AdminAnimeTab(
                animeList = state.animeList,
                onAdd = {
                    editingAnime = null
                    showAddAnimeDialog = true
                },
                onEdit = {
                    editingAnime = it
                    showAddAnimeDialog = true
                },
                onDelete = { deleteConfirmAnime = it }
            )

            AdminTab.EPISODES -> AdminEpisodesTab(
                animeList = state.animeList,
                onAddEpisode = onAddEpisode,
                onAddLanguageEpisode = onAddLanguageEpisode,
                onAddEpisodeLink = onAddEpisodeLink
            )

            AdminTab.POPUP -> AdminPopupTab(
                popup = state.rawPopup,
                onSavePopup = onSavePopup
            )

            AdminTab.COMMENTS -> AdminCommentsTab(
                comments = state.adminComments,
                onReply = onReplyComment,
                onDelete = onDeleteComment
            )

            AdminTab.ADMINS -> {
                if (session.role.isOwner) {
                    AdminRolesTab(
                        profiles = state.adminProfiles,
                        currentUserId = session.userId,
                        onSetRole = onSetMemberRole
                    )
                }
            }
        }
    }

    if (showAddAnimeDialog) {
        AnimeEditorDialog(
            initial = editingAnime,
            onDismiss = { showAddAnimeDialog = false },
            onSave = { origId, dto ->
                onSaveAnime(origId, dto)
                showAddAnimeDialog = false
            }
        )
    }

    deleteConfirmAnime?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmAnime = null },
            containerColor = ModalCardBg,
            title = { Text("Delete Anime?", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete \"${target.title}\" from Supabase?", color = TextMuted, fontFamily = PlusJakartaSans, fontSize = 12.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAnime(target.safeId)
                        deleteConfirmAnime = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                ) { Text("Delete", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmAnime = null }) {
                    Text("Cancel", color = Color.White, fontFamily = PlusJakartaSans)
                }
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    state: AniStreamUiState,
    onOpenAddAnime: () -> Unit,
    onJumpTab: (AdminTab) -> Unit
) {
    val s = state.adminStats
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard("Total Anime", s.totalAnime.toString(), AccentPrimary, Modifier.weight(1f))
                AdminStatCard("Ongoing", s.ongoingAnime.toString(), StatusOngoing, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard("Series", s.seriesCount.toString(), Color(0xFF60A5FA), Modifier.weight(1f))
                AdminStatCard("Movies", s.moviesCount.toString(), AccentSecondary, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard("Episodes", s.episodesCount.toString(), AmberNotice, Modifier.weight(1f))
                AdminStatCard("Lang Eps", s.languageEpisodesCount.toString(), Color(0xFFA78BFA), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard("Server Links", s.episodeLinksCount.toString(), Color(0xFF22D3EE), Modifier.weight(1f))
                AdminStatCard("Comments", s.commentsCount.toString(), Color(0xFFF472B6), Modifier.weight(1f))
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            Text("Quick Actions", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onOpenAddAnime,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(AccentGradient, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color.White)
                Spacer(Modifier.width(6.dp))
                Text("Add New Anime", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickNavBtn("Add Episode", Modifier.weight(1f)) { onJumpTab(AdminTab.EPISODES) }
                QuickNavBtn("Edit Popup", Modifier.weight(1f)) { onJumpTab(AdminTab.POPUP) }
            }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = GlassCard,
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(value, color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text(label, color = color, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}

@Composable
private fun QuickNavBtn(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color(0x14FFFFFF),
        border = BorderStroke(1.dp, BorderGlassSoft)
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(text, color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AdminAnimeTab(
    animeList: List<AnimeDto>,
    onAdd: () -> Unit,
    onEdit: (AnimeDto) -> Unit,
    onDelete: (AnimeDto) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(animeList, search) {
        if (search.isBlank()) animeList else animeList.filter { it.matchesQuery(search) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Filter anime...", fontFamily = PlusJakartaSans, fontSize = 11.5.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = adminFieldColors(),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(50.dp)
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color.White)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.safeId }) { anime ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GlassCard,
                    border = BorderStroke(1.dp, BorderGlassSoft)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = anime.displayPoster,
                            contentDescription = anime.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(44.dp)
                                .height(62.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(anime.title, color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${anime.status ?: "Series"} • ${anime.displayLanguages}", color = TextMuted, fontFamily = PlusJakartaSans, fontSize = 10.sp, maxLines = 1)
                            Text(anime.safeId, color = Color(0xFF6B7280), fontFamily = PlusJakartaSans, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { onEdit(anime) }) {
                            Icon(Icons.Rounded.Edit, null, tint = Color(0xFF60A5FA), modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDelete(anime) }) {
                            Icon(Icons.Rounded.Delete, null, tint = AccentPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEpisodesTab(
    animeList: List<AnimeDto>,
    onAddEpisode: (AnimeDto, Int, String, String) -> Unit,
    onAddLanguageEpisode: (AnimeDto, Int, Int, String, String, String) -> Unit,
    onAddEpisodeLink: (AnimeDto, Int, String, String, String, String) -> Unit
) {
    var mode by remember { mutableStateOf("link") } // "ep", "lang", "link"
    var animeQuery by remember { mutableStateOf("") }
    var selectedAnime by remember { mutableStateOf(animeList.firstOrNull()) }
    var epNumber by remember { mutableStateOf("1") }
    var seasonNumber by remember { mutableStateOf("1") }
    var epTitle by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("Hindi") }
    var quality by remember { mutableStateOf("720p") }
    var streamUrl by remember { mutableStateOf("") }
    var downloadUrl by remember { mutableStateOf("") }

    val matching = remember(animeList, animeQuery) {
        if (animeQuery.isBlank()) animeList.take(8) else animeList.filter { it.matchesQuery(animeQuery) }.take(8)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("link" to "Server Link", "lang" to "Lang Ep", "ep" to "Standard Ep").forEach { (k, label) ->
                val active = mode == k
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) AccentPrimary else Color(0x14FFFFFF))
                        .clickable { mode = k }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        OutlinedTextField(
            value = animeQuery,
            onValueChange = { animeQuery = it },
            label = { Text("Search Anime to Select", fontFamily = PlusJakartaSans, fontSize = 11.sp) },
            singleLine = true,
            colors = adminFieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            matching.forEach { a ->
                val sel = selectedAnime?.safeId == a.safeId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) Color(0x40FF003C) else Color(0x14FFFFFF))
                        .border(1.dp, if (sel) AccentPrimary else BorderGlassSoft, RoundedCornerShape(999.dp))
                        .clickable { selectedAnime = a }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(a.title.take(26), color = Color.White, fontFamily = PlusJakartaSans, fontSize = 10.5.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }

        if (selectedAnime != null) {
            Text(
                text = "Selected: ${selectedAnime?.title}",
                color = AccentSoftText,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = epNumber,
                onValueChange = { epNumber = it.filter(Char::isDigit) },
                label = { Text("Episode #", fontFamily = PlusJakartaSans, fontSize = 11.sp) },
                singleLine = true,
                colors = adminFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            if (mode == "lang") {
                OutlinedTextField(
                    value = seasonNumber,
                    onValueChange = { seasonNumber = it.filter(Char::isDigit) },
                    label = { Text("Season #", fontFamily = PlusJakartaSans, fontSize = 11.sp) },
                    singleLine = true,
                    colors = adminFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            if (mode == "link") {
                OutlinedTextField(
                    value = quality,
                    onValueChange = { quality = it },
                    label = { Text("Quality", fontFamily = PlusJakartaSans, fontSize = 11.sp) },
                    singleLine = true,
                    colors = adminFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (mode != "ep") {
            OutlinedTextField(
                value = language,
                onValueChange = { language = it },
                label = { Text("Language (Hindi/English/Japanese/Tamil/Telugu)", fontFamily = PlusJakartaSans, fontSize = 11.sp) },
                singleLine = true,
                colors = adminFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (mode != "link") {
            OutlinedTextField(
                value = epTitle,
                onValueChange = { epTitle = it },
                label = { Text("Episode Title", fontFamily = PlusJakartaSans, fontSize = 11.sp) },
                singleLine = true,
                colors = adminFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        OutlinedTextField(
            value = streamUrl,
            onValueChange = { streamUrl = it },
            label = { Text("Stream / Embed Video URL", fontFamily = PlusJakartaSans, fontSize = 11.sp) },
            singleLine = true,
            colors = adminFieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (mode == "link") {
            OutlinedTextField(
                value = downloadUrl,
                onValueChange = { downloadUrl = it },
                label = { Text("Download URL (optional)", fontFamily = PlusJakartaSans, fontSize = 11.sp) },
                singleLine = true,
                colors = adminFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                val target = selectedAnime ?: return@Button
                val num = epNumber.toIntOrNull() ?: 1
                when (mode) {
                    "ep" -> onAddEpisode(target, num, epTitle, streamUrl)
                    "lang" -> onAddLanguageEpisode(target, seasonNumber.toIntOrNull() ?: 1, num, epTitle, language, streamUrl)
                    else -> onAddEpisodeLink(target, num, language, quality, streamUrl, downloadUrl)
                }
                streamUrl = ""
                downloadUrl = ""
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(AccentGradient, RoundedCornerShape(12.dp))
        ) {
            Text("Save to Supabase", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun AdminPopupTab(
    popup: AnnouncementPopupDto?,
    onSavePopup: (AnnouncementPopupDto) -> Unit
) {
    var isActive by remember(popup) { mutableStateOf(popup?.isActive ?: true) }
    var badge by remember(popup) { mutableStateOf(popup?.badge.orEmpty().ifBlank { "🔥 IMPORTANT ANNOUNCEMENTS 🔥" }) }
    var title by remember(popup) { mutableStateOf(popup?.title.orEmpty().ifBlank { "Update" }) }
    var message by remember(popup) { mutableStateOf(popup?.message.orEmpty()) }
    var imageUrl by remember(popup) { mutableStateOf(popup?.imageUrl.orEmpty()) }
    var buttonText by remember(popup) { mutableStateOf(popup?.buttonText.orEmpty()) }
    var buttonLink by remember(popup) { mutableStateOf(popup?.buttonLink.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(GlassCard)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Popup Active (Show to Users)", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Switch(
                checked = isActive,
                onCheckedChange = { isActive = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentPrimary)
            )
        }
        OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge Label") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Popup Title") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Announcement Message") }, minLines = 4, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Banner Image URL (optional)") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = buttonText, onValueChange = { buttonText = it }, label = { Text("Action Button Text (optional)") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = buttonLink, onValueChange = { buttonLink = it }, label = { Text("Action Button Link (optional)") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                onSavePopup(
                    AnnouncementPopupDto(
                        id = popup?.id ?: 1,
                        isActive = isActive,
                        badge = badge,
                        title = title,
                        message = message,
                        imageUrl = imageUrl,
                        buttonText = buttonText,
                        buttonLink = buttonLink
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(AccentGradient, RoundedCornerShape(12.dp))
        ) {
            Text("Publish Announcement", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun AdminCommentsTab(
    comments: List<`in`.anistreamhindi.app.data.model.AnimeCommentDto>,
    onReply: (Long, String) -> Unit,
    onDelete: (Long) -> Unit
) {
    var replyingId by remember { mutableStateOf<Long?>(null) }
    var replyText by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (comments.isEmpty()) {
            item {
                Text("No comments to moderate yet.", color = TextMuted, fontFamily = PlusJakartaSans, fontSize = 12.sp)
            }
        }
        items(comments, key = { it.id ?: it.hashCode().toLong() }) { c ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GlassCard,
                border = BorderStroke(1.dp, BorderGlassSoft)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.userName ?: "User", color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Anime: ${c.animeId}", color = TextMuted, fontFamily = PlusJakartaSans, fontSize = 9.5.sp)
                        }
                        Row {
                            IconButton(onClick = {
                                replyingId = if (replyingId == c.id) null else c.id
                                replyText = c.adminReply.orEmpty()
                            }) {
                                Icon(Icons.Rounded.Reply, null, tint = StatusOngoing, modifier = Modifier.size(18.dp))
                            }
                            if (c.id != null) {
                                IconButton(onClick = { onDelete(c.id) }) {
                                    Icon(Icons.Rounded.Delete, null, tint = AccentPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    Text(c.commentText, color = Color(0xFFE5E7EB), fontFamily = PlusJakartaSans, fontSize = 11.5.sp)
                    if (!c.adminReply.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Reply: ${c.adminReply}", color = AccentSoftText, fontFamily = PlusJakartaSans, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (replyingId == c.id && c.id != null) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                placeholder = { Text("Write admin reply...", fontSize = 11.sp) },
                                singleLine = true,
                                colors = adminFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onReply(c.id, replyText)
                                    replyingId = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                            ) {
                                Text("Send", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRolesTab(
    profiles: List<`in`.anistreamhindi.app.data.model.ProfileDto>,
    currentUserId: String,
    onSetRole: (String, UserRole) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0x21F59E0B),
                border = BorderStroke(1.dp, AmberNotice.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "Owner Control: Only you (Owner) can see this tab. Promote trusted users to Admin or remove their Admin access anytime.",
                    color = Color.White,
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        if (profiles.isEmpty()) {
            item {
                Text(
                    text = "No user profiles visible yet. Run supabase/admin_roles_setup.sql in your Supabase SQL Editor to enable full profile & role sync.",
                    color = TextMuted,
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        items(profiles, key = { it.id }) { p ->
            val isSelf = p.id == currentUserId
            val role = p.userRole
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GlassCard,
                border = BorderStroke(1.dp, if (role.canAccessAdmin) BorderAccent else BorderGlassSoft)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.bestName, color = Color.White, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Text(p.email ?: p.id.take(12), color = TextMuted, fontFamily = PlusJakartaSans, fontSize = 10.sp)
                        Text(
                            text = role.label.uppercase(),
                            color = when (role) {
                                UserRole.OWNER -> AmberNotice
                                UserRole.ADMIN -> AccentSoftText
                                UserRole.USER -> TextMuted
                            },
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp
                        )
                    }
                    if (!isSelf && role != UserRole.OWNER) {
                        Button(
                            onClick = {
                                val next = if (role == UserRole.ADMIN) UserRole.USER else UserRole.ADMIN
                                onSetRole(p.id, next)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (role == UserRole.ADMIN) Color(0xFF374151) else AccentPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (role == UserRole.ADMIN) "Remove Admin" else "Make Admin",
                                color = Color.White,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeEditorDialog(
    initial: AnimeDto?,
    onDismiss: () -> Unit,
    onSave: (String?, AnimeDto) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var slug by remember { mutableStateOf(initial?.animeId.orEmpty()) }
    var thumbnail by remember { mutableStateOf(initial?.thumbnailUrl.orEmpty()) }
    var banner by remember { mutableStateOf(initial?.bannerUrl.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var genre by remember { mutableStateOf(initial?.genre.orEmpty()) }
    var season by remember { mutableStateOf(initial?.season.orEmpty()) }
    var language by remember { mutableStateOf(initial?.language.orEmpty().ifBlank { "Hindi" }) }
    var status by remember { mutableStateOf(initial?.status.orEmpty().ifBlank { "Ongoing" }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ModalCardBg,
        title = {
            Text(
                text = if (initial == null) "Add Anime" else "Edit Anime",
                color = Color.White,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, colors = adminFieldColors(), singleLine = true)
                if (initial == null) {
                    OutlinedTextField(value = slug, onValueChange = { slug = it }, label = { Text("Slug anime_id (auto if empty)") }, colors = adminFieldColors(), singleLine = true)
                }
                OutlinedTextField(value = thumbnail, onValueChange = { thumbnail = it }, label = { Text("Poster URL") }, colors = adminFieldColors(), singleLine = true)
                OutlinedTextField(value = banner, onValueChange = { banner = it }, label = { Text("Banner URL") }, colors = adminFieldColors(), singleLine = true)
                OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genres (comma separated)") }, colors = adminFieldColors(), singleLine = true)
                OutlinedTextField(value = season, onValueChange = { season = it }, label = { Text("Season / 'Movie'") }, colors = adminFieldColors(), singleLine = true)
                OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Languages") }, colors = adminFieldColors(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppConstants.STATUS_OPTIONS.forEach { st ->
                        val active = status.equals(st, true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) AccentPrimary else Color(0x14FFFFFF))
                                .clickable { status = st }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(st, color = Color.White, fontFamily = PlusJakartaSans, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Synopsis") }, colors = adminFieldColors(), minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    val dto = AnimeDto(
                        animeId = slug.ifBlank { initial?.animeId.orEmpty() },
                        title = title,
                        thumbnailUrl = thumbnail,
                        bannerUrl = banner,
                        description = description,
                        genre = genre,
                        season = season,
                        language = language,
                        status = status
                    )
                    onSave(initial?.safeId, dto)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
            ) {
                Text("Save", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White, fontFamily = PlusJakartaSans)
            }
        }
    )
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color(0x14FFFFFF),
    unfocusedContainerColor = Color(0x0DFFFFFF),
    focusedBorderColor = AccentPrimary,
    unfocusedBorderColor = BorderGlassSoft,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedLabelColor = AccentSoftText,
    unfocusedLabelColor = TextMuted,
    cursorColor = AccentPrimary
)
