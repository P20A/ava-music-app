package ir.avamusic.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ir.avamusic.core.common.Constants
import ir.avamusic.core.designsystem.AvaTheme
import ir.avamusic.core.designsystem.AvaColors
import ir.avamusic.core.designsystem.AvaTypography
import ir.avamusic.core.navigation.AppNavHost
import ir.avamusic.core.navigation.Destination
import ir.avamusic.core.navigation.NavArgs
import ir.avamusic.core.navigation.BottomNavItem
import ir.avamusic.core.navigation.rememberBottomNavState
import ir.avamusic.feature.authentication.ui.LoginScreen
import ir.avamusic.feature.authentication.ui.RegisterScreen
import ir.avamusic.feature.authentication.ui.PasswordResetScreen
import ir.avamusic.feature.home.ui.HomeScreen
import ir.avamusic.feature.music.ui.SongListScreen
import ir.avamusic.feature.music.ui.SongDetailScreen
import ir.avamusic.feature.artists.ui.ArtistListScreen
import ir.avamusic.feature.artists.ui.ArtistDetailScreen
import ir.avamusic.feature.albums.ui.AlbumListScreen
import ir.avamusic.feature.albums.ui.AlbumDetailScreen
import ir.avamusic.feature.categories.ui.CategoryListScreen
import ir.avamusic.feature.categories.ui.CategoryDetailScreen
import ir.avamusic.feature.playlists.ui.PlaylistListScreen
import ir.avamusic.feature.playlists.ui.PlaylistDetailScreen
import ir.avamusic.feature.search.ui.SearchScreen
import ir.avamusic.feature.profile.ui.ProfileScreen
import ir.avamusic.feature.profile.ui.FavoritesScreen
import ir.avamusic.feature.profile.ui.HistoryScreen
import ir.avamusic.feature.profile.ui.FollowedArtistsScreen
import ir.avamusic.feature.settings.ui.SettingsScreen
import ir.avamusic.feature.submissions.ui.SubmissionsScreen
import ir.avamusic.feature.submissions.ui.SubmissionStatusScreen
import ir.avamusic.feature.home.ui.StaticPageScreen
import ir.avamusic.feature.home.ui.AboutScreen
import ir.avamusic.feature.home.ui.ContactScreen
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var viewModelFactory: androidx.lifecycle.ViewModelProvider.Factory

    private val mainViewModel: MainViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AvaMusicTheme {
                Surface(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(mainViewModel)
                }
            }
        }
    }
}

@Composable
fun AvaMusicTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) AvaColors.Dark else AvaColors.Light
    val typography = AvaTypography
    
    MaterialTheme(
        colorScheme = colors,
        typography = typography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}

@Composable
fun AppNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val bottomNavItems = rememberBottomNavState(navController)
    
    // Observe theme changes
    val isDarkTheme by viewModel.uiState.map { it.isDarkTheme }
    
    AvaTheme(darkTheme = isDarkTheme) {
        androidx.compose.material3.MaterialTheme {
            NavHost(navController, startDestination = Destination.Home.route) {
                composable(Destination.Home.route) {
                    HomeScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(
                    route = Destination.SongList.route,
                    arguments = listOf(
                        androidx.navigation.navArgument(NavArgs.CATEGORY) { type = androidx.navigation.NavType.StringType; defaultValue = "" },
                        androidx.navigation.navArgument(NavArgs.ARTIST) { type = androidx.navigation.NavType.StringType; defaultValue = "" },
                        androidx.navigation.navArgument(NavArgs.SORT) { type = androidx.navigation.NavType.StringType; defaultValue = "newest" },
                        androidx.navigation.navArgument(NavArgs.QUERY) { type = androidx.navigation.NavType.StringType; defaultValue = "" }
                    )
                ) { backStackEntry ->
                    val category = backStackEntry.getString(NavArgs.CATEGORY) ?: ""
                    val artist = backStackEntry.getString(NavArgs.ARTIST) ?: ""
                    val sort = backStackEntry.getString(NavArgs.SORT) ?: "newest"
                    val query = backStackEntry.getString(NavArgs.QUERY) ?: ""
                    SongListScreen(
                        categorySlug = if (category.isNotBlank()) category else null,
                        artistSlug = if (artist.isNotBlank()) artist else null,
                        sort = sort,
                        query = if (query.isNotBlank()) query else null,
                        onNavigateToLogin = { navController.navigate(Destination.Login.route) }
                    )
                }

                composable(
                    route = Destination.SongDetail.route,
                    arguments = listOf(androidx.navigation.navArgument(NavArgs.SONG_SLUG) { type = androidx.navigation.NavType.StringType })
                ) { backStackEntry ->
                    val songSlug = backStackEntry.getString(NavArgs.SONG_SLUG) ?: ""
                    SongDetailScreen(songSlug = songSlug, onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.ArtistList.route) {
                    ArtistListScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(
                    route = Destination.ArtistDetail.route,
                    arguments = listOf(
                        androidx.navigation.navArgument(NavArgs.ARTIST_SLUG) { type = androidx.navigation.NavType.StringType },
                        androidx.navigation.navArgument(NavArgs.TAB) { type = androidx.navigation.NavType.StringType; defaultValue = "songs" }
                    )
                ) { backStackEntry ->
                    val artistSlug = backStackEntry.getString(NavArgs.ARTIST_SLUG) ?: ""
                    val tab = backStackEntry.getString(NavArgs.TAB) ?: "songs"
                    ArtistDetailScreen(artistSlug = artistSlug, initialTab = tab, onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.AlbumList.route) {
                    AlbumListScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(
                    route = Destination.AlbumDetail.route,
                    arguments = listOf(androidx.navigation.navArgument(NavArgs.ALBUM_SLUG) { type = androidx.navigation.NavType.StringType })
                ) { backStackEntry ->
                    val albumSlug = backStackEntry.getString(NavArgs.ALBUM_SLUG) ?: ""
                    AlbumDetailScreen(albumSlug = albumSlug, onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.CategoryList.route) {
                    CategoryListScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(
                    route = Destination.CategoryDetail.route,
                    arguments = listOf(
                        androidx.navigation.navArgument(NavArgs.CATEGORY_SLUG) { type = androidx.navigation.NavType.StringType },
                        androidx.navigation.navArgument(NavArgs.SORT) { type = androidx.navigation.NavType.StringType; defaultValue = "newest" }
                    )
                ) { backStackEntry ->
                    val categorySlug = backStackEntry.getString(NavArgs.CATEGORY_SLUG) ?: ""
                    val sort = backStackEntry.getString(NavArgs.SORT) ?: "newest"
                    CategoryDetailScreen(categorySlug = categorySlug, sort = sort, onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.PlaylistList.route) {
                    PlaylistListScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(
                    route = Destination.PlaylistDetail.route,
                    arguments = listOf(androidx.navigation.navArgument(NavArgs.PLAYLIST_SLUG) { type = androidx.navigation.NavType.StringType })
                ) { backStackEntry ->
                    val playlistSlug = backStackEntry.getString(NavArgs.PLAYLIST_SLUG) ?: ""
                    PlaylistDetailScreen(playlistSlug = playlistSlug, onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(
                    route = Destination.Search.route,
                    arguments = listOf(androidx.navigation.navArgument(NavArgs.QUERY) { type = androidx.navigation.NavType.StringType; defaultValue = "" })
                ) { backStackEntry ->
                    val query = backStackEntry.getString(NavArgs.QUERY) ?: ""
                    SearchScreen(initialQuery = query, onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.Profile.route) {
                    ProfileScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.Favorites.route) {
                    FavoritesScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.History.route) {
                    HistoryScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.FollowedArtists.route) {
                    FollowedArtistsScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.Settings.route) {
                    SettingsScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.Login.route) {
                    LoginScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.Register.route) {
                    RegisterScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.PasswordReset.route) {
                    PasswordResetScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.Submissions.route) {
                    SubmissionsScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(
                    route = Destination.SubmissionStatus.route,
                    arguments = listOf(androidx.navigation.navArgument(NavArgs.TOKEN) { type = androidx.navigation.NavType.StringType })
                ) { backStackEntry ->
                    val token = backStackEntry.getString(NavArgs.TOKEN) ?: ""
                    SubmissionStatusScreen(token = token, onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(
                    route = Destination.StaticPage.route,
                    arguments = listOf(androidx.navigation.navArgument(NavArgs.SLUG) { type = androidx.navigation.NavType.StringType })
                ) { backStackEntry ->
                    val slug = backStackEntry.getString(NavArgs.SLUG) ?: ""
                    StaticPageScreen(slug = slug, onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.About.route) {
                    AboutScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }

                composable(Destination.Contact.route) {
                    ContactScreen(onNavigateToLogin = { navController.navigate(Destination.Login.route) })
                }
            }
        }
    }
}

// Placeholder ViewModel
class MainViewModel @Inject constructor() : androidx.lifecycle.ViewModel() {
    data class UiState(
        val isDarkTheme: Boolean = false
    )
    
    private val _uiState = androidx.lifecycle.MutableLiveData(UiState())
    val uiState: androidx.lifecycle.LiveData<UiState> = _uiState
    
    fun setDarkTheme(isDark: Boolean) {
        _uiState.value = _uiState.value?.copy(isDarkTheme = isDark) ?: UiState(isDarkTheme = isDark)
    }
}

// Missing imports
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ir.avamusic.core.common.Constants
import ir.avamusic.core.designsystem.AvaTheme
import ir.avamusic.core.designsystem.AvaColors
import ir.avamusic.core.designsystem.AvaTypography
import ir.avamusic.core.navigation.AppNavHost
import ir.avamusic.core.navigation.Destination
import ir.avamusic.core.navigation.NavArgs
import ir.avamusic.core.navigation.BottomNavItem
import ir.avamusic.core.navigation.rememberBottomNavState
import ir.avamusic.feature.authentication.ui.LoginScreen
import ir.avamusic.feature.authentication.ui.RegisterScreen
import ir.avamusic.feature.authentication.ui.PasswordResetScreen
import ir.avamusic.feature.home.ui.HomeScreen
import ir.avamusic.feature.music.ui.SongListScreen
import ir.avamusic.feature.music.ui.SongDetailScreen
import ir.avamusic.feature.artists.ui.ArtistListScreen
import ir.avamusic.feature.artists.ui.ArtistDetailScreen
import ir.avamusic.feature.albums.ui.AlbumListScreen
import ir.avamusic.feature.albums.ui.AlbumDetailScreen
import ir.avamusic.feature.categories.ui.CategoryListScreen
import ir.avamusic.feature.categories.ui.CategoryDetailScreen
import ir.avamusic.feature.playlists.ui.PlaylistListScreen
import ir.avamusic.feature.playlists.ui.PlaylistDetailScreen
import ir.avamusic.feature.search.ui.SearchScreen
import ir.avamusic.feature.profile.ui.ProfileScreen
import ir.avamusic.feature.profile.ui.FavoritesScreen
import ir.avamusic.feature.profile.ui.HistoryScreen
import ir.avamusic.feature.profile.ui.FollowedArtistsScreen
import ir.avamusic.feature.settings.ui.SettingsScreen
import ir.avamusic.feature.submissions.ui.SubmissionsScreen
import ir.avamusic.feature.submissions.ui.SubmissionStatusScreen
import ir.avamusic.feature.home.ui.StaticPageScreen
import ir.avamusic.feature.home.ui.AboutScreen
import ir.avamusic.feature.home.ui.ContactScreen
import javax.inject.Inject