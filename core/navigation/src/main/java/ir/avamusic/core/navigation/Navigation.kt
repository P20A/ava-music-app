package ir.avamusic.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.composable
import androidx.navigation.compose.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ir.avamusic.core.common.Constants
import ir.avamusic.core.common.DeepLink

/**
 * Navigation destinations
 */
sealed class Destination(val route: String) {
    object Home : Destination("home")
    object SongList : Destination("songs")
    object SongDetail : Destination("song/{songSlug}")
    object ArtistList : Destination("artists")
    object ArtistDetail : Destination("artist/{artistSlug}")
    object AlbumList : Destination("albums")
    object AlbumDetail : Destination("album/{albumSlug}")
    object CategoryList : Destination("categories")
    object CategoryDetail : Destination("category/{categorySlug}")
    object PlaylistList : Destination("playlists")
    object PlaylistDetail : Destination("playlist/{playlistSlug}")
    object Search : Destination("search")
    object Profile : Destination("profile")
    object Favorites : Destination("favorites")
    object History : Destination("history")
    object FollowedArtists : Destination("followed-artists")
    object Settings : Destination("settings")
    object Login : Destination("login")
    object Register : Destination("register")
    object PasswordReset : Destination("password-reset")
    object Submissions : Destination("submissions")
    object SubmissionStatus : Destination("submission-status/{token}")
    object StaticPage : Destination("page/{slug}")
    object About : Destination("about")
    object Contact : Destination("contact")

    @Composable
    fun navigate(
        navController: NavController,
        args: Map<String, String> = emptyMap()
    ) {
        val routeWithArgs = buildString {
            append(route)
            args.forEach { (key, value) ->
                append("/$key/$value")
            }
        }
        navController.navigate(routeWithArgs)
    }
}

/**
 * Navigation arguments
 */
object NavArgs {
    const val SONG_SLUG = "songSlug"
    const val ARTIST_SLUG = "artistSlug"
    const val ALBUM_SLUG = "albumSlug"
    const val CATEGORY_SLUG = "categorySlug"
    const val PLAYLIST_SLUG = "playlistSlug"
    const val SLUG = "slug"
    const val TOKEN = "token"
    const val QUERY = "query"
    const val SORT = "sort"
    const val CATEGORY = "category"
    const val ARTIST = "artist"
    const val QUALITY = "quality"
    const val TAB = "tab"
}

/**
 * Navigation graph builder
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = Destination.Home.route,
    onLoginRequired: () -> Unit
) {
    NavHost(navController, startDestination) {
        composable(Destination.Home.route) {
            HomeScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(
            route = Destination.SongList.route,
            arguments = listOf(
                navArgument(NavArgs.CATEGORY) { type = NavType.StringType; defaultValue = "" },
                navArgument(NavArgs.ARTIST) { type = NavType.StringType; defaultValue = "" },
                navArgument(NavArgs.SORT) { type = NavType.StringType; defaultValue = "newest" },
                navArgument(NavArgs.QUERY) { type = NavType.StringType; defaultValue = "" }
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
                onNavigateToLogin = onLoginRequired
            )
        }

        composable(
            route = Destination.SongDetail.route,
            arguments = listOf(navArgument(NavArgs.SONG_SLUG) { type = NavType.StringType })
        ) { backStackEntry ->
            val songSlug = backStackEntry.getString(NavArgs.SONG_SLUG) ?: ""
            SongDetailScreen(songSlug = songSlug, onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.ArtistList.route) {
            ArtistListScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(
            route = Destination.ArtistDetail.route,
            arguments = listOf(
                navArgument(NavArgs.ARTIST_SLUG) { type = NavType.StringType },
                navArgument(NavArgs.TAB) { type = NavType.StringType; defaultValue = "songs" }
            )
        ) { backStackEntry ->
            val artistSlug = backStackEntry.getString(NavArgs.ARTIST_SLUG) ?: ""
            val tab = backStackEntry.getString(NavArgs.TAB) ?: "songs"
            ArtistDetailScreen(artistSlug = artistSlug, initialTab = tab, onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.AlbumList.route) {
            AlbumListScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(
            route = Destination.AlbumDetail.route,
            arguments = listOf(navArgument(NavArgs.ALBUM_SLUG) { type = NavType.StringType })
        ) { backStackEntry ->
            val albumSlug = backStackEntry.getString(NavArgs.ALBUM_SLUG) ?: ""
            AlbumDetailScreen(albumSlug = albumSlug, onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.CategoryList.route) {
            CategoryListScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(
            route = Destination.CategoryDetail.route,
            arguments = listOf(
                navArgument(NavArgs.CATEGORY_SLUG) { type = NavType.StringType },
                navArgument(NavArgs.SORT) { type = NavType.StringType; defaultValue = "newest" }
            )
        ) { backStackEntry ->
            val categorySlug = backStackEntry.getString(NavArgs.CATEGORY_SLUG) ?: ""
            val sort = backStackEntry.getString(NavArgs.SORT) ?: "newest"
            CategoryDetailScreen(categorySlug = categorySlug, sort = sort, onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.PlaylistList.route) {
            PlaylistListScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(
            route = Destination.PlaylistDetail.route,
            arguments = listOf(navArgument(NavArgs.PLAYLIST_SLUG) { type = NavType.StringType })
        ) { backStackEntry ->
            val playlistSlug = backStackEntry.getString(NavArgs.PLAYLIST_SLUG) ?: ""
            PlaylistDetailScreen(playlistSlug = playlistSlug, onNavigateToLogin = onLoginRequired)
        }

        composable(
            route = Destination.Search.route,
            arguments = listOf(
                navArgument(NavArgs.QUERY) { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val query = backStackEntry.getString(NavArgs.QUERY) ?: ""
            SearchScreen(initialQuery = query, onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.Profile.route) {
            ProfileScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.Favorites.route) {
            FavoritesScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.History.route) {
            HistoryScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.FollowedArtists.route) {
            FollowedArtistsScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.Settings.route) {
            SettingsScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.Login.route) {
            LoginScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.Register.route) {
            RegisterScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.PasswordReset.route) {
            PasswordResetScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.Submissions.route) {
            SubmissionsScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(
            route = Destination.SubmissionStatus.route,
            arguments = listOf(navArgument(NavArgs.TOKEN) { type = NavType.StringType })
        ) { backStackEntry ->
            val token = backStackEntry.getString(NavArgs.TOKEN) ?: ""
            SubmissionStatusScreen(token = token, onNavigateToLogin = onLoginRequired)
        }

        composable(
            route = Destination.StaticPage.route,
            arguments = listOf(navArgument(NavArgs.SLUG) { type = NavType.StringType })
        ) { backStackEntry ->
            val slug = backStackEntry.getString(NavArgs.SLUG) ?: ""
            StaticPageScreen(slug = slug, onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.About.route) {
            AboutScreen(onNavigateToLogin = onLoginRequired)
        }

        composable(Destination.Contact.route) {
            ContactScreen(onNavigateToLogin = onLoginRequired)
        }
    }
}

/**
 * Navigation helper extensions
 */
fun NavController.navigateToSong(slug: String) {
    navigate(Destination.SongDetail.route.replace("{songSlug}", slug))
}

fun NavController.navigateToArtist(slug: String, tab: String = "songs") {
    navigate("${Destination.ArtistDetail.route.replace("{artistSlug}", slug)}?tab=$tab")
}

fun NavController.navigateToAlbum(slug: String) {
    navigate(Destination.AlbumDetail.route.replace("{albumSlug}", slug))
}

fun NavController.navigateToCategory(slug: String) {
    navigate(Destination.CategoryDetail.route.replace("{categorySlug}", slug))
}

fun NavController.navigateToPlaylist(slug: String) {
    navigate(Destination.PlaylistDetail.route.replace("{playlistSlug}", slug))
}

fun NavController.navigateToSearch(query: String) {
    navigate("${Destination.Search.route}?query=${Uri.encode(query)}")
}

fun NavController.navigateToProfile() {
    navigate(Destination.Profile.route)
}

fun NavController.navigateToFavorites() {
    navigate(Destination.Favorites.route)
}

fun NavController.navigateToHistory() {
    navigate(Destination.History.route)
}

fun NavController.navigateToFollowedArtists() {
    navigate(Destination.FollowedArtists.route)
}

fun NavController.navigateToSettings() {
    navigate(Destination.Settings.route)
}

fun NavController.navigateToLogin() {
    navigate(Destination.Login.route)
}

fun NavController.navigateToRegister() {
    navigate(Destination.Register.route)
}

fun NavController.navigateToSubmissions() {
    navigate(Destination.Submissions.route)
}

fun NavController.navigateToSubmissionStatus(token: String) {
    navigate(Destination.SubmissionStatus.route.replace("{token}", token))
}

fun NavController.navigateToStaticPage(slug: String) {
    navigate(Destination.StaticPage.route.replace("{slug}", slug))
}

/**
 * Deep link parser
 */
object DeepLinkParser {
    fun parse(uri: android.net.Uri): DeepLink {
        val path = uri.path ?: ""
        val query = uri.query ?: ""

        return when {
            path.startsWith("/song/") || path.startsWith("/songs/") -> {
                val slug = path.substringAfterLast("/")
                DeepLink.Song(slug)
            }
            path.startsWith("/artist/") || path.startsWith("/artists/") -> {
                val slug = path.substringAfterLast("/")
                DeepLink.Artist(slug)
            }
            path.startsWith("/album/") || path.startsWith("/albums/") -> {
                val slug = path.substringAfterLast("/")
                DeepLink.Album(slug)
            }
            path.startsWith("/category/") || path.startsWith("/categories/") -> {
                val slug = path.substringAfterLast("/")
                DeepLink.Category(slug)
            }
            path.startsWith("/playlist/") || path.startsWith("/playlists/") -> {
                val slug = path.substringAfterLast("/")
                DeepLink.Playlist(slug)
            }
            path.startsWith("/search") -> {
                val searchQuery = uri.getQueryParameter("q") ?: ""
                DeepLink.Search(searchQuery)
            }
            path.startsWith("/profile") -> DeepLink.Profile
            path.startsWith("/settings") -> DeepLink.Settings
            path.startsWith("/submissions") -> DeepLink.Submissions
            path == "/" || path.startsWith("/home") -> DeepLink.Home
            else -> DeepLink.Unknown
        }
    }
}

/**
 * Navigation graph for bottom navigation
 */
sealed class BottomNavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : BottomNavItem(Destination.Home.route, "خانه", androidx.compose.material.icons.Icons.Filled.Home)
    object Explore : BottomNavItem(Destination.SongList.route, "کاوش", androidx.compose.material.icons.Icons.Filled.Explore)
    object Library : BottomNavItem(Destination.PlaylistList.route, "کتابخانه", androidx.compose.material.icons.Icons.Filled.LibraryMusic)
    object Profile : BottomNavItem(Destination.Profile.route, "پروفایل", androidx.compose.material.icons.Icons.Filled.Person)
}

/**
 * Remember bottom nav state
 */
@Composable
fun rememberBottomNavState(
    navController: NavController,
    items: List<BottomNavItem> = BottomNavItem.values()
): List<BottomNavItem> {
    return remember { items }
}

/**
 * Check if destination is in back stack
 */
fun NavController.isDestinationInBackStack(route: String): Boolean {
    var current: NavDestination? = currentDestination
    while (current != null) {
        if (current.route?.contains(route) == true) return true
        current = current.parent
    }
    return false
}

/**
 * Navigate up if possible, otherwise navigate to destination
 */
fun NavController.navigateUpOrTo(route: String) {
    if (isDestinationInBackStack(route)) {
        popBackStack(route, inclusive = false)
    } else {
        navigate(route)
    }
}

// Placeholder screen composables - will be implemented in feature modules
@Composable
fun HomeScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Home Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun SongListScreen(
    categorySlug: String?,
    artistSlug: String?,
    sort: String,
    query: String?,
    onNavigateToLogin: () -> Unit
) {
    androidx.compose.material3.Text(text = "Song List Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun SongDetailScreen(songSlug: String, onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Song Detail Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun ArtistListScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Artist List Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun ArtistDetailScreen(artistSlug: String, initialTab: String, onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Artist Detail Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun AlbumListScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Album List Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun AlbumDetailScreen(albumSlug: String, onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Album Detail Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun CategoryListScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Category List Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun CategoryDetailScreen(categorySlug: String, sort: String, onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Category Detail Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun PlaylistListScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Playlist List Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun PlaylistDetailScreen(playlistSlug: String, onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Playlist Detail Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun SearchScreen(initialQuery: String, onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Search Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun ProfileScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Profile Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun FavoritesScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Favorites Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun HistoryScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "History Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun FollowedArtistsScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Followed Artists Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun SettingsScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Settings Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun LoginScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Login Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun RegisterScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Register Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun PasswordResetScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Password Reset Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun SubmissionsScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Submissions Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun SubmissionStatusScreen(token: String, onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Submission Status Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun StaticPageScreen(slug: String, onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Static Page Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun AboutScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "About Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

@Composable
fun ContactScreen(onNavigateToLogin: () -> Unit) {
    androidx.compose.material3.Text(text = "Contact Screen", style = ir.avamusic.core.designsystem.AvaTypography.HeadlineMedium)
}

// Missing imports
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.text.TextStyle
import ir.avamusic.core.common.Constants
import ir.avamusic.core.common.DeepLink
import android.net.Uri
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope