package `in`.anistreamhindi.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.anistreamhindi.app.data.model.AnimeDto
import `in`.anistreamhindi.app.ui.AniStreamUiState
import `in`.anistreamhindi.app.ui.components.AniStreamTopHeader
import `in`.anistreamhindi.app.ui.components.AnimePosterCard
import `in`.anistreamhindi.app.ui.components.GenreFilterRow
import `in`.anistreamhindi.app.ui.components.LanguageFilterRow
import `in`.anistreamhindi.app.ui.components.SectionHeader
import `in`.anistreamhindi.app.ui.theme.AccentPrimary
import `in`.anistreamhindi.app.ui.theme.AccentSecondary
import `in`.anistreamhindi.app.ui.theme.BorderGlassSoft
import `in`.anistreamhindi.app.ui.theme.PlusJakartaSans
import `in`.anistreamhindi.app.ui.theme.TextMuted
import `in`.anistreamhindi.app.ui.theme.TextPlaceholder

@Composable
fun CatalogScreen(
    emoji: String,
    title: String,
    subtitle: String,
    items: List<AnimeDto>,
    state: AniStreamUiState,
    onLogoClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAnimeClick: (AnimeDto) -> Unit,
    onLikeClick: (AnimeDto) -> Unit,
    onLanguageSelect: (String) -> Unit,
    onGenreSelect: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(items, query) {
        if (query.isBlank()) items else items.filter { it.matchesQuery(query) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp)
    ) {
        item {
            AniStreamTopHeader(
                session = state.session,
                onLogoClick = onLogoClick,
                onProfileClick = onProfileClick
            )
            Spacer(Modifier.height(6.dp))
            SectionHeader(
                emoji = emoji,
                title = title,
                subtitle = "$subtitle · ${filtered.size} titles"
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        "Search $title...",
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
            Spacer(Modifier.height(6.dp))
            LanguageFilterRow(
                selectedLanguage = state.selectedLanguage,
                onSelect = onLanguageSelect
            )
            Spacer(Modifier.height(8.dp))
            GenreFilterRow(
                selectedGenre = state.selectedGenre,
                onSelect = onGenreSelect
            )
            Spacer(Modifier.height(10.dp))
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    text = "No anime found in $title.",
                    color = TextMuted,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp)
                )
            }
        } else {
            val rows = filtered.chunked(3)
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
        }
    }
}
