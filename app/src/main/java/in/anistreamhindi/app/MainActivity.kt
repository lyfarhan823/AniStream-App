package `in`.anistreamhindi.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import `in`.anistreamhindi.app.ui.AniStreamViewModel
import `in`.anistreamhindi.app.ui.components.AniStreamBackground
import `in`.anistreamhindi.app.ui.components.AniStreamBottomBar
import `in`.anistreamhindi.app.ui.components.BottomNavTab
import `in`.anistreamhindi.app.ui.screens.AdminPanelScreen
import `in`.anistreamhindi.app.ui.screens.AnimeDetailScreen
import `in`.anistreamhindi.app.ui.screens.CatalogScreen
import `in`.anistreamhindi.app.ui.screens.HomeScreen
import `in`.anistreamhindi.app.ui.screens.ProfileScreen
import `in`.anistreamhindi.app.ui.screens.VideoPlayerScreen
import `in`.anistreamhindi.app.ui.theme.AniStreamTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AniStreamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleOAuthIntent(intent)

        setContent {
            AniStreamTheme {
                AniStreamAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleOAuthIntent(intent)
    }

    private fun handleOAuthIntent(intent: Intent?) {
        val data: Uri = intent?.data ?: return
        if (data.scheme == "anistream" && data.host == "auth") {
            viewModel.handleOAuthCallback(data)
        }
    }
}

@Composable
private fun AniStreamAppRoot(viewModel: AniStreamViewModel) {
    val state by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BottomNavTab.HOME.route

    val showBottomBar = currentRoute in setOf(
        BottomNavTab.HOME.route,
        BottomNavTab.ONGOING.route,
        BottomNavTab.SERIES.route,
        BottomNavTab.MOVIES.route,
        BottomNavTab.PROFILE.route
    )

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    fun navigateTopTab(tab: BottomNavTab) {
        navController.navigate(tab.route) {
            popUpTo(BottomNavTab.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openAnime(animeId: String) {
        navController.navigate("detail/${Uri.encode(animeId)}")
    }

    fun openWatch(animeId: String, epNum: Int) {
        navController.navigate("watch/${Uri.encode(animeId)}/$epNum")
    }

    AniStreamBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = BottomNavTab.HOME.route
            ) {
                composable(BottomNavTab.HOME.route) {
                    HomeScreen(
                        state = state,
                        onRefresh = { viewModel.loadHomeData() },
                        onExploreSeries = { navigateTopTab(BottomNavTab.SERIES) },
                        onExploreMovies = { navigateTopTab(BottomNavTab.MOVIES) },
                        onProfileClick = { navigateTopTab(BottomNavTab.PROFILE) },
                        onAnimeClick = { openAnime(it.safeId) },
                        onLikeClick = { viewModel.toggleLike(it) },
                        onLanguageSelect = { viewModel.setLanguageFilter(it) },
                        onGenreSelect = { viewModel.setGenreFilter(it) },
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        onPageChange = { viewModel.setCatalogPage(it) },
                        onDismissAnnouncement = { viewModel.dismissAnnouncement() }
                    )
                }

                composable(BottomNavTab.ONGOING.route) {
                    CatalogScreen(
                        emoji = "⚡",
                        title = "Ongoing Series",
                        subtitle = "Currently running weekly episodes",
                        items = state.ongoingList,
                        state = state,
                        onLogoClick = { navigateTopTab(BottomNavTab.HOME) },
                        onProfileClick = { navigateTopTab(BottomNavTab.PROFILE) },
                        onAnimeClick = { openAnime(it.safeId) },
                        onLikeClick = { viewModel.toggleLike(it) },
                        onLanguageSelect = { viewModel.setLanguageFilter(it) },
                        onGenreSelect = { viewModel.setGenreFilter(it) }
                    )
                }

                composable(BottomNavTab.SERIES.route) {
                    CatalogScreen(
                        emoji = "📺",
                        title = "Anime Series",
                        subtitle = "Complete seasons and episodic series",
                        items = state.seriesList,
                        state = state,
                        onLogoClick = { navigateTopTab(BottomNavTab.HOME) },
                        onProfileClick = { navigateTopTab(BottomNavTab.PROFILE) },
                        onAnimeClick = { openAnime(it.safeId) },
                        onLikeClick = { viewModel.toggleLike(it) },
                        onLanguageSelect = { viewModel.setLanguageFilter(it) },
                        onGenreSelect = { viewModel.setGenreFilter(it) }
                    )
                }

                composable(BottomNavTab.MOVIES.route) {
                    CatalogScreen(
                        emoji = "🎬",
                        title = "Anime Movies",
                        subtitle = "Standalone movies & theatrical releases",
                        items = state.moviesList,
                        state = state,
                        onLogoClick = { navigateTopTab(BottomNavTab.HOME) },
                        onProfileClick = { navigateTopTab(BottomNavTab.PROFILE) },
                        onAnimeClick = { openAnime(it.safeId) },
                        onLikeClick = { viewModel.toggleLike(it) },
                        onLanguageSelect = { viewModel.setLanguageFilter(it) },
                        onGenreSelect = { viewModel.setGenreFilter(it) }
                    )
                }

                composable(BottomNavTab.PROFILE.route) {
                    ProfileScreen(
                        state = state,
                        googleOAuthUrl = viewModel.supabase.buildGoogleOAuthUrl(),
                        onLogoClick = { navigateTopTab(BottomNavTab.HOME) },
                        onSignIn = { e, p -> viewModel.signIn(e, p) },
                        onSignUp = { n, e, p, c -> viewModel.signUp(n, e, p, c) },
                        onForgotPassword = { e -> viewModel.forgotPassword(e) },
                        onClearAuthFeedback = { viewModel.clearAuthFeedback() },
                        onSignOut = { viewModel.signOut() },
                        onOpenAdminPanel = { navController.navigate("admin") },
                        onReopenAnnouncement = {
                            viewModel.reopenAnnouncement()
                            navigateTopTab(BottomNavTab.HOME)
                        },
                        onAnimeClick = { openAnime(it.safeId) },
                        onResumeWatch = { id, ep -> openWatch(id, ep) }
                    )
                }

                composable(
                    route = "detail/{animeId}",
                    arguments = listOf(navArgument("animeId") { type = NavType.StringType })
                ) { entry ->
                    val animeId = Uri.decode(entry.arguments?.getString("animeId").orEmpty())
                    AnimeDetailScreen(
                        animeId = animeId,
                        state = state,
                        onLoadDetails = { viewModel.loadAnimeDetails(it) },
                        onBack = { navController.popBackStack() },
                        onWatchEpisode = { anime, epNum -> openWatch(anime.safeId, epNum) },
                        onAnimeClick = { openAnime(it.safeId) },
                        onLikeClick = { viewModel.toggleLike(it) },
                        onPostComment = { id, text -> viewModel.postComment(id, text) }
                    )
                }

                composable(
                    route = "watch/{animeId}/{episodeNumber}",
                    arguments = listOf(
                        navArgument("animeId") { type = NavType.StringType },
                        navArgument("episodeNumber") { type = NavType.IntType }
                    )
                ) { entry ->
                    val animeId = Uri.decode(entry.arguments?.getString("animeId").orEmpty())
                    val epNum = entry.arguments?.getInt("episodeNumber") ?: 1
                    VideoPlayerScreen(
                        animeId = animeId,
                        initialEpisodeNumber = epNum,
                        state = state,
                        onLoadDetails = { viewModel.loadAnimeDetails(it) },
                        onRecordWatch = { anime, num, lang -> viewModel.recordWatch(anime, num, lang) },
                        onBack = { navController.popBackStack() },
                        onHomeClick = { navigateTopTab(BottomNavTab.HOME) },
                        onAnimeClick = { openAnime(it.safeId) },
                        onLikeClick = { viewModel.toggleLike(it) }
                    )
                }

                composable("admin") {
                    AdminPanelScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onRefresh = { viewModel.loadAdminDashboard() },
                        onSaveAnime = { orig, dto -> viewModel.saveAnime(orig, dto) },
                        onDeleteAnime = { id -> viewModel.deleteAnime(id) },
                        onAddEpisode = { a, num, t, u -> viewModel.addEpisode(a, num, t, u) },
                        onAddLanguageEpisode = { a, s, n, t, l, u -> viewModel.addLanguageEpisode(a, s, n, t, l, u) },
                        onAddEpisodeLink = { a, n, l, q, s, d -> viewModel.addEpisodeLink(a, n, l, q, s, d) },
                        onSavePopup = { p -> viewModel.saveAnnouncementPopup(p) },
                        onReplyComment = { id, r -> viewModel.replyComment(id, r) },
                        onDeleteComment = { id -> viewModel.deleteComment(id) },
                        onSetMemberRole = { uid, role -> viewModel.setMemberRole(uid, role) },
                        onClearFeedback = { viewModel.clearAdminFeedback() }
                    )
                }
            }

            if (showBottomBar) {
                AniStreamBottomBar(
                    currentRoute = currentRoute,
                    onTabSelected = { navigateTopTab(it) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (showBottomBar) 88.dp else 18.dp)
            )
        }
    }
}
