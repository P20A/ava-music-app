package ir.avamusic.feature.search.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import ir.avamusic.core.designsystem.AvaInputs
import ir.avamusic.core.designsystem.AvaLoading
import ir.avamusic.core.designsystem.AvaSpacing
import ir.avamusic.core.designsystem.AvaTypography
import ir.avamusic.core.designsystem.EmptyState
import ir.avamusic.core.navigation.Destination
import ir.avamusic.domain.model.Song
import ir.avamusic.domain.model.Artist
import ir.avamusic.domain.model.Category
import ir.avamusic.domain.usecase.SearchUseCase
import ir.avamusic.domain.usecase.GetSearchSuggestionsUseCase
import ir.avamusic.domain.usecase.GetRecentSearchesUseCase
import ir.avamusic.domain.usecase.SaveRecentSearchUseCase
import ir.avamusic.domain.usecase.ClearRecentSearchesUseCase
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import javax.inject.Inject

@AndroidEntryPoint
class SearchViewModel @Inject constructor(
    private val searchUseCase: SearchUseCase,
    private val getSuggestionsUseCase: GetSearchSuggestionsUseCase,
    private val getRecentSearchesUseCase: GetRecentSearchesUseCase,
    private val saveRecentSearchUseCase: SaveRecentSearchUseCase,
    private val clearRecentSearchesUseCase: ClearRecentSearchesUseCase
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.lifecycle.MutableStateFlow(SearchUiState())
    val uiState: androidx.lifecycle.StateFlow<SearchUiState> = _uiState

    data class SearchUiState(
        val query: String = "",
        val results: ir.avamusic.domain.model.SearchResponse? = null,
        val suggestions: List<String> = emptyList(),
        val recentSearches: List<String> = emptyList(),
        val isLoading: Boolean = false,
        val isLoadingMore: Boolean = false,
        val error: String? = null,
        val currentPage: Int = 1,
        val sort: String = "relevance"
    )

    init {
        loadRecentSearches()
    }

    fun updateQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        if (query.length >= 2) {
            loadSuggestions(query)
        } else {
            _uiState.value = _uiState.value.copy(suggestions = emptyList())
        }
    }

    fun search(query: String, refresh: Boolean = true) {
        val page = if (refresh) 1 else _uiState.value.currentPage + 1
        val trimmedQuery = query.trim()
        
        if (trimmedQuery.isBlank()) return
        
        if (refresh) {
            _uiState.value = _uiState.value.copy(
                query = trimmedQuery,
                isLoading = true,
                error = null,
                currentPage = 1
            )
        } else {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
        }
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val result = searchUseCase(
                query = trimmedQuery,
                page = page,
                pageSize = Constants.DEFAULT_PAGE_SIZE,
                sort = _uiState.value.sort
            )
            
            result.fold(
                onSuccess = { response ->
                    val newResults = if (refresh) response.results else (_uiState.value.results?.results ?: emptyList()) + response.results
                    _uiState.value = _uiState.value.copy(
                        results = response.copy(results = newResults),
                        currentPage = page,
                        isLoading = false,
                        isLoadingMore = false
                    )
                    saveRecentSearchUseCase(trimmedQuery)
                    loadRecentSearches()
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
        if (!_uiState.value.isLoadingMore && _uiState.value.results?.hasNextPage == true) {
            search(_uiState.value.query, refresh = false)
        }
    }

    fun loadSuggestions(query: String) {
        getSuggestionsUseCase(query).fold(
            onSuccess = { suggestions ->
                _uiState.value = _uiState.value.copy(suggestions = suggestions)
            },
            onError = { _uiState.value = _uiState.value.copy(suggestions = emptyList()) },
            onLoading = {}
        )
    }

    fun loadRecentSearches() {
        _uiState.value = _uiState.value.copy(
            recentSearches = getRecentSearchesUseCase(10)
        )
    }

    fun clearRecentSearches() {
        clearRecentSearchesUseCase()
        loadRecentSearches()
    }
}

@Composable
fun SearchScreen(
    initialQuery: String,
    onNavigateToLogin: () -> Unit,
    viewModel: SearchViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by remember { mutableStateOf(initialQuery) }
    
    androidx.compose.runtime.LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            viewModel.search(initialQuery)
        } else {
            viewModel.loadRecentSearches()
        }
    }
    
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
        ) {
            // Search bar
            SearchBar(
                query = query,
                onQueryChange = { newQuery ->
                    query = newQuery
                    viewModel.updateQuery(newQuery)
                },
                onSearchClick = { viewModel.search(query) },
                onClearClick = { 
                    query = ""
                    viewModel.updateQuery("")
                }
            )
            
            // Suggestions
            if (uiState.suggestions.isNotEmpty() && query.isNotBlank()) {
                SuggestionsList(
                    suggestions = uiState.suggestions,
                    onSuggestionClick = { suggestion ->
                        query = suggestion
                        viewModel.updateQuery(suggestion)
                        viewModel.search(suggestion)
                    }
                )
            }
            
            // Recent searches
            if (query.isBlank() && uiState.recentSearches.isNotEmpty()) {
                RecentSearchesList(
                    searches = uiState.recentSearches,
                    onSearchClick = { search ->
                        query = search
                        viewModel.updateQuery(search)
                        viewModel.search(search)
                    },
                    onClearClick = { viewModel.clearRecentSearches() }
                )
            }
            
            // Results
            if (uiState.isLoading && uiState.results == null) {
                AvaLoading.FullScreen("جستجو...")
            } else if (uiState.error != null && uiState.results == null) {
                EmptyState(
                    icon = androidx.compose.material.icons.Icons.Filled.ErrorOutline,
                    title = "خطا در جستجو",
                    message = uiState.error!!,
                    actionText = "تلاش مجدد",
                    onActionClick = { viewModel.search(query) }
                )
            } else {
                uiState.results?.let { response ->
                    SearchResults(
                        query = query,
                        response = response,
                        isLoadingMore = uiState.isLoadingMore,
                        onLoadMore = { viewModel.loadMore() }
                    )
                }
                
                if (query.isBlank() && uiState.results == null) {
                    EmptyState(
                        icon = androidx.compose.material.icons.Icons.Filled.Search,
                        title = "جستجوی آهنگ، هنرمند، آلبوم...",
                        message = "عبارت مورد نظر خود را در نوار جستجو تایپ کنید"
                    )
                }
            }
        }
        .padding(AvaSpacing.MD)
        .padding(bottom = 100.dp)
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onClearClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Pill
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AvaSpacing.MD),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Search,
                contentDescription = "جستجو",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp).padding(end = AvaSpacing.SM)
            )
            
            androidx.compose.material3.TextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AvaSpacing.SM),
                placeholder = { Text(text = "جستجوی آهنگ، هنرمند، آلبوم...", style = AvaTypography.BodyMedium) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                keyboardActions = androidx.compose.ui.text.input.KeyboardActions(
                    onSearch = onSearchClick
                ),
                colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    backgroundColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            
            if (query.isNotBlank()) {
                IconButton(onClick = onClearClick) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Close,
                        contentDescription = "پاک کردن",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SuggestionsList(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "پیشنهادها",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AvaSpacing.MD)
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.XS)
            ) {
                items(suggestions) { suggestion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AvaSpacing.MD)
                            .clickable { onSuggestionClick(suggestion) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Search,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(AvaSpacing.MD))
                        Text(
                            text = toPersianDigits(suggestion),
                            style = AvaTypography.BodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecentSearchesList(
    searches: List<String>,
    onSearchClick: (String) -> Unit,
    onClearClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "جستجوهای اخیر",
                    style = AvaTypography.TitleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onClearClick) {
                    Text(
                        text = "پاک کردن همه",
                        style = AvaTypography.LabelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.XS)
            ) {
                items(searches) { search ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AvaSpacing.MD)
                            .clickable { onSearchClick(search) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.History,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(AvaSpacing.MD))
                        Text(
                            text = toPersianDigits(search),
                            style = AvaTypography.BodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Close,
                            contentDescription = "حذف",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResults(
    query: String,
    response: ir.avamusic.domain.model.SearchResponse,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
    ) {
        // Results header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = toPersianDigits("«${query}» - ${response.totalResults.toPersianString()} نتیجه"),
                style = AvaTypography.TitleSmall
            )
            
            // Sort dropdown
            // TODO: Implement sort dropdown
        }
        
        // Songs
        if (response.results.isNotEmpty()) {
            Text(
                text = "آهنگ‌ها",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
            ) {
                items(response.results) { song ->
                    AvaCards.SongCard(
                        title = song.title,
                        artist = song.primaryArtist.name,
                        coverUrl = song.coverUrl,
                        duration = song.duration,
                        onClick = { /* Navigate to detail */ },
                        tag = song.tagLabel,
                        playCount = song.playCount,
                        onPlayClick = { /* Play */ }
                    )
                }
                
                if (isLoadingMore) {
                    item {
                        AvaLoading.Circular(modifier = Modifier.fillMaxWidth().padding(AvaSpacing.LG))
                    }
                } else if (response.hasNextPage) {
                    item {
                        AvaButtons.GhostButton(
                            text = "بارگذاری بیشتر",
                            onClick = onLoadMore,
                            modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD)
                        )
                    }
                }
            }
        }
        
        // Artists
        if (response.artists.isNotEmpty()) {
            Text(
                text = "هنرمندان",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
            ) {
                items(response.artists) { artist ->
                    AvaCards.ArtistCard(
                        name = artist.name,
                        imageUrl = artist.profileImageUrl,
                        songCount = artist.songCount,
                        onClick = { /* Navigate to artist detail */ },
                        isVerified = artist.isVerified
                    )
                }
            }
        }
        
        // Categories
        if (response.categories.isNotEmpty()) {
            Text(
                text = "دسته‌بندی‌ها",
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
            ) {
                items(response.categories) { category ->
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
}