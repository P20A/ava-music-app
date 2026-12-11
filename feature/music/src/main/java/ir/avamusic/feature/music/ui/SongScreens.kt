package ir.avamusic.feature.music.ui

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
import ir.avamusic.core.designsystem.AvaLoading
import ir.avamusic.core.designsystem.AvaSpacing
import ir.avamusic.core.designsystem.AvaTypography
import ir.avamusic.core.designsystem.EmptyState
import ir.avamusic.core.navigation.Destination
import ir.avamusic.core.navigation.NavArgs
import ir.avamusic.domain.model.Song
import ir.avamusic.domain.model.AudioQuality
import ir.avamusic.domain.usecase.GetSongsUseCase
import ir.avamusic.domain.usecase.GetSongUseCase
import ir.avamusic.domain.usecase.GetSongStreamUseCase
import ir.avamusic.domain.usecase.LikeSongUseCase
import ir.avamusic.domain.usecase.RecordPlayUseCase
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import javax.inject.Inject

@AndroidEntryPoint
class SongListViewModel @Inject constructor(
    private val getSongsUseCase: GetSongsUseCase
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.lifecycle.MutableStateFlow(UiState())
    val uiState: androidx.lifecycle.StateFlow<UiState> = _uiState

    data class UiState(
        val songs: List<Song> = emptyList(),
        val pagination: ir.avamusic.core.common.PaginationState = ir.avamusic.core.common.PaginationState(),
        val isLoading: Boolean = false,
        val isLoadingMore: Boolean = false,
        val error: String? = null,
        val categorySlug: String? = null,
        val artistSlug: String? = null,
        val sort: String = "newest",
        val query: String? = null
    )

    fun loadSongs(
        categorySlug: String? = null,
        artistSlug: String? = null,
        query: String? = null,
        sort: String = "newest",
        refresh: Boolean = false
    ) {
        val page = if (refresh) 1 else _uiState.value.pagination.currentPage
        
        if (refresh) {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                categorySlug = categorySlug,
                artistSlug = artistSlug,
                query = query,
                sort = sort
            )
        } else {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
        }
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val result = getSongsUseCase(
                page = page,
                pageSize = Constants.DEFAULT_PAGE_SIZE,
                categorySlug = categorySlug,
                artistSlug = artistSlug,
                query = query,
                sort = sort
            )
            
            result.fold(
                onSuccess = { response ->
                    val newSongs = if (refresh) response.results else _uiState.value.songs + response.results
                    _uiState.value = _uiState.value.copy(
                        songs = newSongs,
                        pagination = ir.avamusic.core.common.PaginationState(
                            currentPage = page,
                            totalPages = (response.count / Constants.DEFAULT_PAGE_SIZE) + 1,
                            totalItems = response.count.toLong(),
                            hasNextPage = response.next != null,
                            isLoading = false
                        ),
                        isLoading = false,
                        isLoadingMore = false
                    )
                },
                onError = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        error = error.message
                    )
                },
                onLoading = {}
            )
        }
    }

    fun loadMore() {
        if (!_uiState.value.pagination.hasNextPage || _uiState.value.isLoadingMore) return
        loadSongs(refresh = false)
    }

    fun refresh() {
        loadSongs(refresh = true)
    }
}

@Composable
fun SongListScreen(
    categorySlug: String?,
    artistSlug: String?,
    sort: String,
    query: String?,
    onNavigateToLogin: () -> Unit,
    viewModel: SongListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    androidx.compose.runtime.LaunchedEffect(categorySlug, artistSlug, sort, query) {
        viewModel.loadSongs(
            categorySlug = categorySlug,
            artistSlug = artistSlug,
            query = query,
            sort = sort,
            refresh = true
        )
    }
    
    if (uiState.isLoading && uiState.songs.isEmpty()) {
        AvaLoading.FullScreen("در حال بارگذاری آهنگ‌ها...")
        return
    }
    
    if (uiState.error != null && uiState.songs.isEmpty()) {
        EmptyState(
            icon = androidx.compose.material.icons.Icons.Filled.ErrorOutline,
            title = "خطا در بارگذاری",
            message = uiState.error!!,
            actionText = "تلاش مجدد",
            onActionClick = { viewModel.refresh() }
        )
        return
    }
    
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.TopCenter
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
        ) {
            // Toolbar with sort and filters
            SongListToolbar(
                currentSort = uiState.sort,
                onSortChange = { newSort ->
                    viewModel.loadSongs(sort = newSort, refresh = true)
                }
            )
            
            // Songs list
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp) // Space for mini player
            ) {
                items(uiState.songs) { song ->
                    AvaCards.SongCard(
                        title = song.title,
                        artist = song.primaryArtist.name,
                        coverUrl = song.coverUrl,
                        duration = song.duration,
                        onClick = { /* Navigate to detail */ },
                        tag = song.tagLabel,
                        playCount = song.playCount,
                        onPlayClick = { /* Play song */ },
                        onLikeClick = { /* Toggle like */ },
                        isLiked = false,
                        likeCount = song.likeCount
                    )
                }
                
                if (uiState.isLoadingMore) {
                    item {
                        AvaLoading.Circular(modifier = Modifier.fillMaxWidth().padding(AvaSpacing.LG))
                    }
                }
                
                if (uiState.pagination.hasNextPage && !uiState.isLoadingMore) {
                    item {
                        AvaButtons.GhostButton(
                            text = "بارگذاری بیشتر",
                            onClick = { viewModel.loadMore() },
                            modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD)
                        )
                    }
                }
            }
        }
        .padding(AvaSpacing.MD)
    }
}

@Composable
fun SongListToolbar(
    currentSort: String,
    onSortChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "مرتب‌سازی",
            style = AvaTypography.LabelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        androidx.compose.material3.DropdownMenu(
            expanded = true,
            onDismissRequest = {},
            modifier = Modifier.width(150.dp)
        ) {
            listOf("newest", "popular", "views", "title").forEach { sortOption ->
                androidx.compose.material3.DropdownMenuItem(
                    onClick = { onSortChange(sortOption) },
                    text = { Text(text = when (sortOption) {
                        "newest" -> "جدیدترین"
                        "popular" -> "پرپخش‌ترین"
                        "views" -> "پربازدیدترین"
                        "title" -> "عنوان (الف-ی)"
                        else -> sortOption
                    }) }
                )
            }
        }
    }
}

@AndroidEntryPoint
class SongDetailViewModel @Inject constructor(
    private val getSongUseCase: GetSongUseCase,
    private val getSongStreamUseCase: GetSongStreamUseCase,
    private val likeSongUseCase: LikeSongUseCase,
    private val recordPlayUseCase: RecordPlayUseCase
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.lifecycle.MutableStateFlow(DetailUiState())
    val uiState: androidx.lifecycle.StateFlow<DetailUiState> = _uiState

    data class DetailUiState(
        val song: Song? = null,
        val isLoading: Boolean = false,
        val error: String? = null,
        val isLiked: Boolean = false,
        val likeCount: Int = 0,
        val streamUrl: String? = null,
        val selectedQuality: AudioQuality = AudioQuality.HIGH
    )

    fun loadSong(slug: String) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val result = getSongUseCase(slug)
            result.fold(
                onSuccess = { song ->
                    _uiState.value = _uiState.value.copy(
                        song = song,
                        isLoading = false,
                        likeCount = song.likeCount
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

    fun toggleLike() {
        val song = _uiState.value.song ?: return
        val result = likeSongUseCase(song.slug)
        result.fold(
            onSuccess = { response ->
                _uiState.value = _uiState.value.copy(
                    isLiked = response.liked,
                    likeCount = response.count
                )
            },
            onError = { /* Handle error */ },
            onLoading = {}
        )
    }

    fun getStreamUrl(quality: AudioQuality) {
        val song = _uiState.value.song ?: return
        _uiState.value = _uiState.value.copy(selectedQuality = quality)
        
        val result = getSongStreamUseCase(song.slug, quality)
        result.fold(
            onSuccess = { response ->
                _uiState.value = _uiState.value.copy(streamUrl = response.streamUrl)
            },
            onError = { /* Handle error */ },
            onLoading = {}
        )
    }

    fun recordPlay(quality: AudioQuality) {
        val song = _uiState.value.song ?: return
        recordPlayUseCase(song.slug, quality)
    }
}

@Composable
fun SongDetailScreen(
    songSlug: String,
    onNavigateToLogin: () -> Unit,
    viewModel: SongDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    androidx.compose.runtime.LaunchedEffect(songSlug) {
        viewModel.loadSong(songSlug)
    }
    
    if (uiState.isLoading && uiState.song == null) {
        AvaLoading.FullScreen("در حال بارگذاری آهنگ...")
        return
    }
    
    val song = uiState.song ?: return
    
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.TopCenter
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
        ) {
            // Song hero with cover and info
            SongHeroSection(
                song = song,
                isLiked = uiState.isLiked,
                likeCount = uiState.likeCount,
                onLikeClick = { viewModel.toggleLike() },
                onPlayClick = { 
                    viewModel.getStreamUrl(AudioQuality.HIGH)
                    viewModel.recordPlay(AudioQuality.HIGH)
                }
            )
            
            // Quality selection
            QualitySelector(
                song = song,
                selectedQuality = uiState.selectedQuality,
                onQualityChange = { quality ->
                    viewModel.getStreamUrl(quality)
                }
            )
            
            // Lyrics
            song.lyrics?.let { lyrics ->
                LyricsSection(lyrics = lyrics)
            }
            
            // Related songs
            RelatedSongsSection(song = song)
            
            // Comments
            CommentsSection(song = song)
        }
        .padding(AvaSpacing.MD)
    }
}

@Composable
fun SongHeroSection(
    song: Song,
    isLiked: Boolean,
    likeCount: Int,
    onLikeClick: () -> Unit,
    onPlayClick: () -> Unit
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
                    .size(120.dp)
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
                    style = AvaTypography.HeadlineSmall,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = toPersianDigits(song.allArtistNames),
                    style = AvaTypography.BodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                
                // Meta row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
                ) {
                    Text(
                        text = toPersianDigits("مدت: ${song.formattedDurationFa}"),
                        style = AvaTypography.LabelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = toPersianDigits("بازدید: ${song.viewCount.toPersianString()}"),
                        style = AvaTypography.LabelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                
                // Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AvaSpacing.SM)
                ) {
                    AvaButtons.PrimaryButton(
                        text = "پخش",
                        onClick = onPlayClick,
                        icon = {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.PlayArrow,
                                contentDescription = ""
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    
                    AvaButtons.IconButton(
                        onClick = onLikeClick,
                        content = {
                            Icon(
                                imageVector = if (isLiked) 
                                    androidx.compose.material.icons.Icons.Filled.Favorite 
                                else 
                                    androidx.compose.material.icons.Icons.Outlined.Favorite,
                                contentDescription = if (isLiked) "پسند برداشتن" else "پسندیدن",
                                tint = if (isLiked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                    
                    AvaButtons.IconButton(
                        onClick = { /* Download */ },
                        content = {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.Download,
                                contentDescription = "دانلود"
                            )
                        }
                    )
                    
                    AvaButtons.IconButton(
                        onClick = { /* Share */ },
                        content = {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.Share,
                                contentDescription = "اشتراک‌گذاری"
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QualitySelector(
    song: Song,
    selectedQuality: AudioQuality,
    onQualityChange: (AudioQuality) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Medium
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD)
        ) {
            Text(
                text = "کیفیت پخش",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AvaSpacing.SM)
            ) {
                listOf(AudioQuality.HIGH, AudioQuality.LOW, AudioQuality.PREVIEW).forEach { quality ->
                    val isAvailable = when (quality) {
                        AudioQuality.HIGH -> song.hasHighQuality
                        AudioQuality.LOW -> song.hasLowQuality
                        AudioQuality.PREVIEW -> song.previewUrl != null
                        else -> false
                    }
                    
                    if (isAvailable) {
                        val isSelected = selectedQuality == quality
                        AvaButtons.SecondaryButton(
                            text = quality.label,
                            onClick = { onQualityChange(quality) },
                            modifier = Modifier.weight(1f),
                            enabled = true
                        )
                    }
                }
                
                if (song.instrumentalUrl != null) {
                    val isSelected = selectedQuality == AudioQuality.INSTRUMENTAL
                    AvaButtons.SecondaryButton(
                        text = AudioQuality.INSTRUMENTAL.label,
                        onClick = { onQualityChange(AudioQuality.INSTRUMENTAL) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        .padding(AvaSpacing.MD)
    }
}

@Composable
fun LyricsSection(lyrics: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Medium
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "متن ترانه",
                    style = AvaTypography.TitleSmall,
                    fontWeight = FontWeight.Bold
                )
                AvaButtons.IconButton(
                    onClick = { /* Copy lyrics */ },
                    content = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.ContentCopy,
                            contentDescription = "کپی متن"
                        )
                    }
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
            
            Text(
                text = toPersianDigits(lyrics),
                style = AvaTypography.BodyMedium,
                modifier = Modifier.fillMaxWidth()
            )
        }
        .padding(AvaSpacing.MD)
    }
}

@Composable
fun RelatedSongsSection(song: Song) {
    // Would fetch related songs
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Medium
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD)
        ) {
            Text(
                text = "آهنگ‌های مرتبط",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
            
            Text(
                text = "بارگذاری آهنگ‌های مرتبط...",
                style = AvaTypography.BodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        .padding(AvaSpacing.MD)
    }
}

@Composable
fun CommentsSection(song: Song) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Medium
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD)
        ) {
            Text(
                text = "دیدگاه‌ها",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
            
            Text(
                text = "بارگذاری دیدگاه‌ها...",
                style = AvaTypography.BodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        .padding(AvaSpacing.MD)
    }
}