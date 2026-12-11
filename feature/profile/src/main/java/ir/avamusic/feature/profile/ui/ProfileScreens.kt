package ir.avamusic.feature.profile.ui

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import ir.avamusic.core.designsystem.AvaLoading
import ir.avamusic.core.designsystem.AvaSpacing
import ir.avamusic.core.designsystem.AvaTypography
import ir.avamusic.core.designsystem.EmptyState
import ir.avamusic.core.navigation.Destination
import ir.avamusic.domain.model.Song
import ir.avamusic.domain.model.Artist
import ir.avamusic.domain.usecase.GetProfileUseCase
import ir.avamusic.domain.usecase.GetFavoritesUseCase
import ir.avamusic.domain.usecase.GetHistoryUseCase
import ir.avamusic.domain.usecase.GetFollowedArtistsUseCase
import ir.avamusic.domain.usecase.UploadAvatarUseCase
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import javax.inject.Inject

@AndroidEntryPoint
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val getFollowedArtistsUseCase: GetFollowedArtistsUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.lifecycle.MutableStateFlow(ProfileUiState())
    val uiState: androidx.lifecycle.StateFlow<ProfileUiState> = _uiState

    data class ProfileUiState(
        val user: ir.avamusic.domain.model.User? = null,
        val favorites: List<Song> = emptyList(),
        val history: ir.avamusic.domain.model.HistoryResponse? = null,
        val followedArtists: List<Artist> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val activeTab: ProfileTab = ProfileTab.PROFILE
    )

    enum class ProfileTab {
        PROFILE, FAVORITES, HISTORY, FOLLOWED_ARTISTS
    }

    init {
        loadProfile()
    }

    fun loadProfile() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val profileResult = getProfileUseCase()
            val favoritesResult = getFavoritesUseCase(1, 20)
            val historyResult = getHistoryUseCase(1, 20)
            val followedResult = getFollowedArtistsUseCase()
            
            profileResult.fold(
                onSuccess = { user ->
                    favoritesResult.fold(
                        onSuccess = { favorites ->
                            historyResult.fold(
                                onSuccess = { history ->
                                    followedResult.fold(
                                        onSuccess = { followed ->
                                            _uiState.value = _uiState.value.copy(
                                                user = user,
                                                favorites = favorites.results,
                                                history = history,
                                                followedArtists = followed,
                                                isLoading = false
                                            )
                                        },
                                        onError = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) },
                                        onLoading = {}
                                    )
                                },
                                onError = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) },
                                onLoading = {}
                            )
                        },
                        onError = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) },
                        onLoading = {}
                    )
                },
                onError = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) },
                onLoading = {}
            )
        }
    }

    fun setActiveTab(tab: ProfileTab) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
    }
}

@Composable
fun ProfileScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    if (uiState.isLoading && uiState.user == null) {
        AvaLoading.FullScreen("در حال بارگذاری پروفایل...")
        return
    }
    
    val user = uiState.user ?: return
    
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
        ) {
            // Profile header
            ProfileHeader(
                user = user,
                onEditClick = { /* Navigate to edit profile */ },
                onAvatarClick = { /* Pick image */ }
            )
            
            // Tab navigation
            ProfileTabs(
                activeTab = uiState.activeTab,
                onTabClick = { viewModel.setActiveTab(it) }
            )
            
            // Tab content
            when (uiState.activeTab) {
                ProfileViewModel.ProfileTab.PROFILE -> ProfileContent(user = user)
                ProfileViewModel.ProfileTab.FAVORITES -> FavoritesTab(favorites = uiState.favorites)
                ProfileViewModel.ProfileTab.HISTORY -> HistoryTab(history = uiState.history)
                ProfileViewModel.ProfileTab.FOLLOWED_ARTISTS -> FollowedArtistsTab(artists = uiState.followedArtists)
            }
        }
        .padding(AvaSpacing.MD)
        .padding(bottom = 100.dp) // Mini player space
    }
}

@Composable
fun ProfileHeader(
    user: ir.avamusic.domain.model.User,
    onEditClick: () -> Unit,
    onAvatarClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Large
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AvaSpacing.LG),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(ir.avamusic.core.designsystem.AvaShapes.Circular)
            ) {
                user.avatarUrl?.let { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                
                // Edit avatar overlay
                androidx.compose.material3.IconButton(
                    onClick = onAvatarClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.CameraAlt,
                        contentDescription = "تغییر عکس",
                        tint = Color.White,
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                ir.avamusic.core.designsystem.AvaShapes.Circular
                            )
                            .padding(8.dp)
                    )
                }
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.MD))
            
            // Name
            Text(
                text = toPersianDigits(user.displayName),
                style = AvaTypography.HeadlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            
            // Username
            Text(
                text = toPersianDigits("@${user.username}"),
                style = AvaTypography.BodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
            
            // Bio
            user.bio?.let { bio ->
                Text(
                    text = toPersianDigits(bio),
                    style = AvaTypography.BodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = AvaSpacing.LG)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
            }
            
            // Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(label = "آهنگ‌های پسند", value = "۰")
                androidx.compose.foundation.layout.VerticalDivider()
                StatItem(label = "دنبال‌کنندگان", value = "۰")
                androidx.compose.foundation.layout.VerticalDivider()
                StatItem(label = "دنبال می‌کند", value = "۰")
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.MD))
            
            // Edit button
            AvaButtons.SecondaryButton(
                text = "ویرایش پروفایل",
                onClick = onEditClick,
                modifier = Modifier.width(200.dp)
            )
        }
    }
    .padding(AvaSpacing.MD)
}

@Composable
fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = toPersianDigits(value),
            style = AvaTypography.HeadlineSmall,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = toPersianDigits(label),
            style = AvaTypography.LabelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ProfileTabs(
    activeTab: ProfileViewModel.ProfileTab,
    onTabClick: (ProfileViewModel.ProfileTab) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf(
            ProfileViewModel.ProfileTab.PROFILE to "پروفایل",
            ProfileViewModel.ProfileTab.FAVORITES to "پسندها",
            ProfileViewModel.ProfileTab.HISTORY to "تاریخچه",
            ProfileViewModel.ProfileTab.FOLLOWED_ARTISTS to "هنرمندان"
        ).forEach { (tab, label) ->
            val isSelected = activeTab == tab
            Text(
                text = toPersianDigits(label),
                style = if (isSelected) AvaTypography.LabelLarge.copy(fontWeight = FontWeight.ExtraBold) else AvaTypography.LabelLarge,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AvaSpacing.SM)
                    .clickable { onTabClick(tab) }
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        ir.avamusic.core.designsystem.AvaShapes.Medium
                    )
            )
        }
    }
}

@Composable
fun ProfileContent(user: ir.avamusic.domain.model.User) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
    ) {
        // Info cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = ir.avamusic.core.designsystem.AvaShapes.Medium
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD)
            ) {
                Text(
                    text = "اطلاعات حساب",
                    style = AvaTypography.TitleSmall,
                    fontWeight = FontWeight.Bold
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
                
                InfoRow(label = "ایمیل", value = user.email)
                InfoRow(label = "تاریخ عضویت", value = user.dateJoined?.substringBefore("T") ?: "")
                user.website?.let { InfoRow(label = "وب‌سایت", value = it) }
                user.instagram?.let { InfoRow(label = "اینستاگرام", value = it) }
                user.telegram?.let { InfoRow(label = "تلگرام", value = it) }
            }
        }
        
        if (user.isPublisher) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = ir.avamusic.core.designsystem.AvaShapes.Medium,
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Verified,
                        contentDescription = "ناشر",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "شما به عنوان ناشر موسیقی ثبت‌نام کرده‌اید",
                        style = AvaTypography.BodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AvaSpacing.XS),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = toPersianDigits(label),
            style = AvaTypography.BodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = toPersianDigits(value),
            style = AvaTypography.BodyMedium,
            maxLines = 1,
            overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FavoritesTab(favorites: List<Song>) {
    if (favorites.isEmpty()) {
        EmptyState(
            icon = androidx.compose.material.icons.Icons.Filled.FavoriteBorder,
            title = "هیچ آهنگی پسندیده نشده",
            message = "آهنگ‌های مورد علاقه‌تان را با ضربه قلب علامت بزنید"
        )
        return
    }
    
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
    ) {
        items(favorites) { song ->
            AvaCards.SongCard(
                title = song.title,
                artist = song.primaryArtist.name,
                coverUrl = song.coverUrl,
                duration = song.duration,
                onClick = { /* Navigate to detail */ },
                tag = song.tagLabel,
                playCount = song.playCount,
                onPlayClick = { /* Play */ },
                onLikeClick = { /* Unlike */ },
                isLiked = true,
                likeCount = song.likeCount
            )
        }
    }
}

@Composable
fun HistoryTab(history: ir.avamusic.domain.model.HistoryResponse?) {
    val plays = history?.plays ?: emptyList()
    val views = history?.views ?: emptyList()
    
    if (plays.isEmpty() && views.isEmpty()) {
        EmptyState(
            icon = androidx.compose.material.icons.Icons.Filled.History,
            title = "تاریخچه خالی است",
            message = "آهنگ‌هایی که پخش یا دیده‌اید اینجا نمایش داده می‌شوند"
        )
        return
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
    ) {
        if (plays.isNotEmpty()) {
            Text(
                text = "آهنگ‌های اخیراً پخش شده",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
            ) {
                items(plays.take(20)) { play ->
                    AvaCards.SongCard(
                        title = play.song.title,
                        artist = play.song.primaryArtist.name,
                        coverUrl = play.song.coverUrl,
                        duration = play.song.duration,
                        onClick = { /* Navigate to detail */ },
                        tag = "پخش شده: ${play.quality}",
                        playCount = play.song.playCount,
                        onPlayClick = { /* Play */ }
                    )
                }
            }
        }
        
        if (views.isNotEmpty()) {
            Text(
                text = "آهنگ‌های اخیراً دیده شده",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
            ) {
                items(views.take(20)) { view ->
                    AvaCards.SongCard(
                        title = view.song.title,
                        artist = view.song.primaryArtist.name,
                        coverUrl = view.song.coverUrl,
                        duration = view.song.duration,
                        onClick = { /* Navigate to detail */ },
                        playCount = view.song.playCount,
                        onPlayClick = { /* Play */ }
                    )
                }
            }
        }
    }
}

@Composable
fun FollowedArtistsTab(artists: List<Artist>) {
    if (artists.isEmpty()) {
        EmptyState(
            icon = androidx.compose.material.icons.Icons.Filled.PersonOutline,
            title = "هیچ هنرمندی دنبال نمی‌شود",
            message = "به پروفایل هنرمندان بروید و آن‌ها را دنبال کنید"
        )
        return
    }
    
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
    ) {
        items(artists) { artist ->
            AvaCards.ArtistCard(
                name = artist.name,
                imageUrl = artist.profileImageUrl,
                songCount = artist.songCount,
                onClick = { /* Navigate to artist detail */ },
                isVerified = artist.isVerified,
                isFollowing = true,
                onFollowClick = { /* Unfollow */ }
            )
        }
    }
}

@Composable
fun FavoritesScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FavoritesTab(favorites = uiState.favorites)
}

@Composable
fun HistoryScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryTab(history = uiState.history)
}

@Composable
fun FollowedArtistsScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FollowedArtistsTab(artists = uiState.followedArtists)
}