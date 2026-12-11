package ir.avamusic.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import dagger.hilt.android.AndroidEntryPoint
import ir.avamusic.core.common.Constants
import ir.avamusic.core.common.toPersianDigits
import ir.avamusic.core.designsystem.AvaButtons
import ir.avamusic.core.designsystem.AvaCards
import ir.avamusic.core.designsystem.AvaColors
import ir.avamusic.core.designsystem.AvaSpacing
import ir.avamusic.core.designsystem.AvaTypography
import ir.avamusic.core.navigation.NavArgs
import ir.avamusic.core.navigation.Destination
import ir.avamusic.domain.model.HomeSectionType
import ir.avamusic.domain.model.HomeResponse
import ir.avamusic.domain.usecase.GetHomeDataUseCase
import ir.avamusic.domain.usecase.GetHeroBannerUseCase
import ir.avamusic.domain.usecase.GetFeaturedSongUseCase
import ir.avamusic.domain.usecase.GetLatestSongsUseCase
import ir.avamusic.domain.usecase.GetPopularSongsUseCase
import ir.avamusic.domain.usecase.GetSidebarCategoriesUseCase
import ir.avamusic.domain.usecase.GetSidebarArtistsUseCase
import ir.avamusic.domain.usecase.GetLatestAlbumsUseCase
import ir.avamusic.domain.usecase.GetFeaturedPlaylistsUseCase
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import javax.inject.Inject

@AndroidEntryPoint
class HomeViewModel @Inject constructor(
    private val getHomeDataUseCase: GetHomeDataUseCase,
    private val getHeroBannerUseCase: GetHeroBannerUseCase,
    private val getFeaturedSongUseCase: GetFeaturedSongUseCase,
    private val getLatestSongsUseCase: GetLatestSongsUseCase,
    private val getPopularSongsUseCase: GetPopularSongsUseCase,
    private val getSidebarCategoriesUseCase: GetSidebarCategoriesUseCase,
    private val getSidebarArtistsUseCase: GetSidebarArtistsUseCase,
    private val getLatestAlbumsUseCase: GetLatestAlbumsUseCase,
    private val getFeaturedPlaylistsUseCase: GetFeaturedPlaylistsUseCase
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.lifecycle.MutableStateFlow(UiState())
    val uiState: androidx.lifecycle.StateFlow<UiState> = _uiState

    data class UiState(
        val homeData: HomeResponse? = null,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val result = getHomeDataUseCase()
            result.fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        homeData = response,
                        isLoading = false
                    )
                },
                onError = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                },
                onLoading = {}
            )
        }
    }

    fun retry() {
        loadHomeData()
    }
}

@Composable
fun HomeScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    if (uiState.isLoading && uiState.homeData == null) {
        LoadingScreen()
        return
    }
    
    if (uiState.error != null && uiState.homeData == null) {
        ErrorScreen(
            message = uiState.error!!,
            onRetry = { viewModel.retry() }
        )
        return
    }
    
    val homeData = uiState.homeData ?: return
    
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.TopCenter
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
        ) {
            // Hero Banner
            homeData.heroBanner?.let { banner ->
                HeroBanner(banner = banner)
            }
            
            // Featured Song
            homeData.featuredSong?.let { song ->
                FeaturedSongCard(
                    song = song,
                    onPlayClick = { /* Handle play */ },
                    onNavigateToLogin = onNavigateToLogin
                )
            }
            
            // Home Sections
            homeData.homeSections.forEach { section ->
                when (section.type) {
                    HomeSectionType.LATEST,
                    HomeSectionType.FEATURED,
                    HomeSectionType.POPULAR,
                    HomeSectionType.MOST_DOWNLOADED,
                    HomeSectionType.MOST_PLAYED -> {
                        SongSection(
                            title = section.title,
                            subtitle = section.subtitle,
                            songs = section.items as? List<ir.avamusic.domain.model.Song> ?: emptyList(),
                            linkLabel = section.linkLabel,
                            linkUrl = section.linkUrl,
                            onNavigateToLogin = onNavigateToLogin
                        )
                    }
                    HomeSectionType.ALBUMS -> {
                        AlbumSection(
                            title = section.title,
                            subtitle = section.subtitle,
                            albums = section.items as? List<ir.avamusic.domain.model.Album> ?: emptyList(),
                            linkLabel = section.linkLabel,
                            linkUrl = section.linkUrl,
                            onNavigateToLogin = onNavigateToLogin
                        )
                    }
                    HomeSectionType.PLAYLISTS -> {
                        PlaylistSection(
                            title = section.title,
                            subtitle = section.subtitle,
                            playlists = section.items as? List<ir.avamusic.domain.model.Playlist> ?: emptyList(),
                            linkLabel = section.linkLabel,
                            linkUrl = section.linkUrl,
                            onNavigateToLogin = onNavigateToLogin
                        )
                    }
                    HomeSectionType.ARTISTS -> {
                        ArtistSection(
                            title = section.title,
                            subtitle = section.subtitle,
                            artists = section.items as? List<ir.avamusic.domain.model.Artist> ?: emptyList(),
                            linkLabel = section.linkLabel,
                            linkUrl = section.linkUrl,
                            onNavigateToLogin = onNavigateToLogin
                        )
                    }
                    HomeSectionType.CATEGORIES -> {
                        CategorySection(
                            title = section.title,
                            subtitle = section.subtitle,
                            categories = section.items as? List<ir.avamusic.domain.model.Category> ?: emptyList(),
                            linkLabel = section.linkLabel,
                            linkUrl = section.linkUrl,
                            onNavigateToLogin = onNavigateToLogin
                        )
                    }
                }
            }
        }
        .padding(AvaSpacing.MD)
    }
}

@Composable
fun LoadingScreen() {
    ir.avamusic.core.designsystem.AvaLoading.FullScreen("در حال بارگذاری...")
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    ir.avamusic.core.designsystem.EmptyState(
        icon = androidx.compose.material.icons.Icons.Filled.ErrorOutline,
        title = "خطا در بارگذاری",
        message = message,
        actionText = "تلاش مجدد",
        onActionClick = onRetry
    )
}

@Composable
fun HeroBanner(banner: ir.avamusic.domain.model.Banner) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Large,
        colors = CardDefaults.cardColors(
            containerColor = AvaColors.Light.primaryContainer
        )
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(ir.avamusic.core.designsystem.AvaShapes.Large)
        ) {
            banner.imageUrl?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            // Gradient overlay
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
                    .clip(ir.avamusic.core.designsystem.AvaShapes.Large)
            )
            
            // Content
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxSize().padding(AvaSpacing.LG),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = toPersianDigits(banner.title),
                    style = AvaTypography.HeadlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                banner.description?.let { desc ->
                    Text(
                        text = toPersianDigits(desc),
                        style = AvaTypography.BodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                banner.linkUrl?.let { link ->
                    AvaButtons.PrimaryButton(
                        text = banner.linkLabel ?: "مشاهده",
                        onClick = { /* Navigate to link */ },
                        modifier = Modifier.padding(top = AvaSpacing.SM).width(150.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedSongCard(
    song: ir.avamusic.domain.model.Song,
    onPlayClick: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Large
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AvaSpacing.MD),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cover
            AsyncImage(
                model = song.coverUrl ?: "",
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .clip(ir.avamusic.core.designsystem.AvaShapes.Medium),
                contentScale = ContentScale.Crop
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(AvaSpacing.MD))
            
            // Info
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = toPersianDigits(song.title),
                    style = AvaTypography.TitleMedium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = toPersianDigits(song.allArtistNames),
                    style = AvaTypography.BodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = toPersianDigits("مدت: ${song.formattedDurationFa}"),
                    style = AvaTypography.LabelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Play button
            AvaButtons.IconButton(
                onClick = onPlayClick,
                content = {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.PlayArrow,
                        contentDescription = "پخش",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                size = 48.dp
            )
        }
    }
}

@Composable
fun SongSection(
    title: String,
    subtitle: String?,
    songs: List<ir.avamusic.domain.model.Song>,
    linkLabel: String?,
    linkUrl: String?,
    onNavigateToLogin: () -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Section header
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = toPersianDigits(title),
                    style = AvaTypography.HeadlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                subtitle?.let { sub ->
                    Text(
                        text = toPersianDigits(sub),
                        style = AvaTypography.BodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            linkLabel?.let { label ->
                AvaButtons.GhostButton(
                    text = label,
                    onClick = { /* Navigate to linkUrl */ },
                    icon = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.ArrowForward,
                            contentDescription = ""
                        )
                    }
                )
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
        
        // Songs list
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
        ) {
            items(songs) { song ->
                AvaCards.SongCard(
                    title = song.title,
                    artist = song.primaryArtist.name,
                    coverUrl = song.coverUrl,
                    duration = song.duration,
                    onClick = { /* Navigate to song detail */ },
                    tag = song.tagLabel,
                    playCount = song.playCount,
                    onPlayClick = { /* Play song */ },
                    onLikeClick = { /* Toggle like */ },
                    isLiked = false,
                    likeCount = song.likeCount
                )
            }
        }
    }
}

@Composable
fun AlbumSection(
    title: String,
    subtitle: String?,
    albums: List<ir.avamusic.domain.model.Album>,
    linkLabel: String?,
    linkUrl: String?,
    onNavigateToLogin: () -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Section header
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = toPersianDigits(title),
                    style = AvaTypography.HeadlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                subtitle?.let { sub ->
                    Text(
                        text = toPersianDigits(sub),
                        style = AvaTypography.BodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            linkLabel?.let { label ->
                AvaButtons.GhostButton(
                    text = label,
                    onClick = { /* Navigate to linkUrl */ }
                )
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
        
        // Albums grid
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
        ) {
            items(albums) { album ->
                AvaCards.AlbumCard(
                    title = album.title,
                    artist = album.primaryArtist?.name ?: "",
                    coverUrl = album.coverUrl,
                    trackCount = album.trackTotal,
                    onClick = { /* Navigate to album detail */ },
                    year = album.year
                )
            }
        }
    }
}

@Composable
fun PlaylistSection(
    title: String,
    subtitle: String?,
    playlists: List<ir.avamusic.domain.model.Playlist>,
    linkLabel: String?,
    linkUrl: String?,
    onNavigateToLogin: () -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Section header
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = toPersianDigits(title),
                    style = AvaTypography.HeadlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                subtitle?.let { sub ->
                    Text(
                        text = toPersianDigits(sub),
                        style = AvaTypography.BodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            linkLabel?.let { label ->
                AvaButtons.GhostButton(
                    text = label,
                    onClick = { /* Navigate to linkUrl */ }
                )
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
        
        // Playlists grid
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
        ) {
            items(playlists) { playlist ->
                AvaCards.AlbumCard(
                    title = playlist.name,
                    artist = playlist.owner?.displayName ?: "",
                    coverUrl = playlist.coverUrl,
                    trackCount = playlist.trackTotal,
                    onClick = { /* Navigate to playlist detail */ },
                    year = null
                )
            }
        }
    }
}

@Composable
fun ArtistSection(
    title: String,
    subtitle: String?,
    artists: List<ir.avamusic.domain.model.Artist>,
    linkLabel: String?,
    linkUrl: String?,
    onNavigateToLogin: () -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Section header
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = toPersianDigits(title),
                    style = AvaTypography.HeadlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                subtitle?.let { sub ->
                    Text(
                        text = toPersianDigits(sub),
                        style = AvaTypography.BodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            linkLabel?.let { label ->
                AvaButtons.GhostButton(
                    text = label,
                    onClick = { /* Navigate to linkUrl */ }
                )
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
        
        // Artists grid
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
        ) {
            items(artists) { artist ->
                AvaCards.ArtistCard(
                    name = artist.name,
                    imageUrl = artist.profileImageUrl,
                    songCount = artist.songCount,
                    onClick = { /* Navigate to artist detail */ },
                    isVerified = artist.isVerified,
                    isFollowing = false,
                    onFollowClick = { /* Toggle follow */ }
                )
            }
        }
    }
}

@Composable
fun CategorySection(
    title: String,
    subtitle: String?,
    categories: List<ir.avamusic.domain.model.Category>,
    linkLabel: String?,
    linkUrl: String?,
    onNavigateToLogin: () -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Section header
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = toPersianDigits(title),
                    style = AvaTypography.HeadlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                subtitle?.let { sub ->
                    Text(
                        text = toPersianDigits(sub),
                        style = AvaTypography.BodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            linkLabel?.let { label ->
                AvaButtons.GhostButton(
                    text = label,
                    onClick = { /* Navigate to linkUrl */ }
                )
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
        
        // Categories grid
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
        ) {
            items(categories) { category ->
                AvaCards.CategoryCard(
                    name = category.name,
                    icon = category.icon,
                    imageUrl = category.imageUrl,
                    songCount = category.songCount,
                    onClick = { /* Navigate to category detail */ }
                )
            }
        }
    }
}