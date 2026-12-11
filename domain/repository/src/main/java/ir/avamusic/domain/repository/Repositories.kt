package ir.avamusic.domain.repository

import ir.avamusic.domain.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Repository interfaces - define contracts for data access
 */

interface AuthRepository {
    suspend fun login(username: String, password: String, remember: Boolean): Result<AuthTokens>
    suspend fun register(request: RegisterRequest): Result<AuthTokens>
    suspend fun refreshToken(): Result<AuthTokens>
    suspend fun logout(): Result<Unit>
    suspend fun passwordReset(email: String): Result<Unit>
    suspend fun passwordResetConfirm(uid: String, token: String, newPassword: String): Result<Unit>
    suspend fun passwordChange(oldPassword: String, newPassword: String): Result<Unit>
    
    // Token management
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun saveTokens(tokens: AuthTokens)
    suspend fun clearTokens()
    
    // Session
    suspend fun isLoggedIn(): Boolean
    suspend fun getCurrentUser(): User?
    suspend fun saveUser(user: User)
    suspend fun clearUser()
}

interface UserRepository {
    suspend fun getProfile(): Result<User>
    suspend fun updateProfile(request: UpdateProfileRequest): Result<User>
    suspend fun uploadAvatar(imagePath: String): Result<String> // Returns avatar URL
    suspend fun getFavorites(page: Int, pageSize: Int): Result<PaginatedResponse<Song>>
    suspend fun getHistory(page: Int, pageSize: Int): Result<HistoryResponse>
    suspend fun getFollowedArtists(): Result<List<Artist>>
    suspend fun toggleFavorite(songId: Int): Result<LikeResponse>
    suspend fun toggleFollowArtist(artistId: Int): Result<FollowResponse>
    suspend fun isFavorite(songId: Int): Boolean
    suspend fun isFollowingArtist(artistId: Int): Boolean
}

interface SongRepository {
    suspend fun getSongs(
        page: Int = 1,
        pageSize: Int = 12,
        categorySlug: String? = null,
        artistSlug: String? = null,
        query: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Song>>
    
    suspend fun getSong(slug: String): Result<Song>
    suspend fun getSongStream(slug: String, quality: AudioQuality): Result<StreamResponse>
    suspend fun getSongDownload(slug: String, quality: AudioQuality): Result<DownloadResponse>
    suspend fun getSongLyrics(slug: String): Result<LyricsResponse>
    suspend fun getRelatedSongs(slug: String): Result<List<RelatedSong>>
    suspend fun getRandomSong(excludeSlug: String? = null): Result<RandomSongResponse>
    suspend fun likeSong(slug: String): Result<LikeResponse>
    suspend fun commentSong(slug: String, request: CommentRequest): Result<CommentResponse>
    suspend fun recordPlay(slug: String, quality: AudioQuality): Result<Unit>
    suspend fun search(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<PaginatedResponse<Song>>
    
    // Offline/Cached
    suspend fun getCachedSongs(): Flow<List<Song>>
    suspend fun cacheSongs(songs: List<Song>)
    suspend fun getCachedSong(slug: String): Song?
    suspend fun cacheSong(song: Song)
    suspend fun clearOldCache()
}

interface ArtistRepository {
    suspend fun getArtists(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "popular"
    ): Result<PaginatedResponse<Artist>>
    
    suspend fun getArtist(slug: String): Result<Artist>
    suspend fun getArtistSongs(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Song>>
    suspend fun getArtistAlbums(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Album>>
    suspend fun followArtist(slug: String): Result<FollowResponse>
    suspend fun getFollowedArtists(): Result<List<Artist>>
    suspend fun searchArtists(query: String, limit: Int): Result<List<Artist>>
    suspend fun getArtistsByLetter(letter: String): Result<List<Artist>>
    
    // Offline/Cached
    suspend fun getCachedArtists(): Flow<List<Artist>>
    suspend fun cacheArtists(artists: List<Artist>)
    suspend fun clearOldCache()
}

interface AlbumRepository {
    suspend fun getAlbums(
        page: Int = 1,
        pageSize: Int = 12,
        type: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Album>>
    
    suspend fun getAlbum(slug: String): Result<Album>
    suspend fun recordAlbumPlay(slug: String): Result<Unit>
    suspend fun getAlbumsByArtist(artistSlug: String): Result<List<Album>>
    
    // Offline/Cached
    suspend fun getCachedAlbums(): Flow<List<Album>>
    suspend fun cacheAlbums(albums: List<Album>)
    suspend fun clearOldCache()
}

interface CategoryRepository {
    suspend fun getCategories(kind: CategoryKind? = null): Result<List<Category>>
    suspend fun getCategory(slug: String): Result<CategoryDetailResponse>
    suspend fun getRootCategories(): Result<List<Category>>
    suspend fun getChildren(parentId: Int): Result<List<Category>>
    suspend fun getFeaturedCategories(): Result<List<Category>>
    suspend fun searchCategories(query: String): Result<List<Category>>
    
    // Offline/Cached
    suspend fun getCachedCategories(): Flow<List<Category>>
    suspend fun cacheCategories(categories: List<Category>)
    suspend fun clearOldCache()
}

interface PlaylistRepository {
    suspend fun getPlaylists(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "newest"
    ): Result<PaginatedResponse<Playlist>>
    
    suspend fun getPlaylist(slug: String): Result<Playlist>
    suspend fun recordPlaylistPlay(slug: String): Result<Unit>
    suspend fun getUserPlaylists(userId: Int): Result<List<Playlist>>
    suspend fun getFeaturedPlaylists(): Result<List<Playlist>>
    
    // Offline/Cached
    suspend fun getCachedPlaylists(): Flow<List<Playlist>>
    suspend fun cachePlaylists(playlists: List<Playlist>)
    suspend fun clearOldCache()
}

interface HomeRepository {
    suspend fun getHomeData(): Result<HomeResponse>
    suspend fun getHeroBanner(): Result<Banner?>
    suspend fun getFeaturedSong(): Result<Song?>
    suspend fun getLatestSongs(limit: Int): Result<List<Song>>
    suspend fun getPopularSongs(limit: Int): Result<List<Song>>
    suspend fun getSidebarCategories(limit: Int): Result<List<Category>>
    suspend fun getSidebarArtists(limit: Int): Result<List<Artist>>
    suspend fun getLatestAlbums(limit: Int): Result<List<Album>>
    suspend fun getFeaturedPlaylists(limit: Int): Result<List<Playlist>>
    
    // Offline/Cached
    suspend fun getCachedHomeData(): Flow<HomeResponse?>
    suspend fun cacheHomeData(response: HomeResponse)
    suspend fun clearCache()
}

interface SearchRepository {
    suspend fun search(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<SearchResponse>
    
    suspend fun getSuggestions(query: String): Result<List<String>>
    suspend fun getRecentSearches(limit: Int): List<String>
    suspend fun saveRecentSearch(query: String)
    suspend fun clearRecentSearches()
}

interface SubmissionRepository {
    suspend fun createSubmission(request: SubmissionRequest): Result<SubmissionResponse>
    suspend fun getSubmissionStatus(token: String): Result<MusicSubmission>
    suspend fun getUserSubmissions(): Result<List<MusicSubmission>>
    
    // Offline/Cached
    suspend fun getCachedSubmissions(): Flow<List<MusicSubmission>>
    suspend fun cacheSubmission(submission: MusicSubmission)
    suspend fun clearCache()
}

interface StaticPageRepository {
    suspend fun getPage(slug: String): Result<StaticPage>
    suspend fun getAboutPage(): Result<StaticPage>
    suspend fun getContactPage(): Result<StaticPage>
    
    // Offline/Cached
    suspend fun getCachedPage(slug: String): StaticPage?
    suspend fun cachePage(page: StaticPage)
    suspend fun clearCache()
}

interface ContactRepository {
    suspend fun sendContact(request: ContactRequest): Result<Unit>
}

interface NewsletterRepository {
    suspend fun subscribe(request: NewsletterRequest): Result<Unit>
}

interface SettingsRepository {
    // Theme
    suspend fun getTheme(): String
    suspend fun setTheme(theme: String)
    
    // Language
    suspend fun getLanguage(): String
    suspend fun setLanguage(language: String)
    
    // Audio
    suspend fun getDownloadQuality(): AudioQuality
    suspend fun setDownloadQuality(quality: AudioQuality)
    suspend fun getAutoPlay(): Boolean
    suspend fun setAutoPlay(enabled: Boolean)
    suspend fun getShuffle(): Boolean
    suspend fun setShuffle(enabled: Boolean)
    suspend fun getRepeatMode(): RepeatMode
    suspend fun setRepeatMode(mode: RepeatMode)
    
    // Notifications
    suspend fun getNotificationsEnabled(): Boolean
    suspend fun setNotificationsEnabled(enabled: Boolean)
    
    // Data
    suspend fun getCacheSize(): Long
    suspend fun clearCache(): Result<Unit>
    suspend fun getStorageUsage(): StorageUsage
    
    // Onboarding
    suspend fun isFirstLaunch(): Boolean
    suspend fun setFirstLaunchComplete()
    suspend fun isOnboardingComplete(): Boolean
    suspend fun setOnboardingComplete()
}

data class StorageUsage(
    val totalSpace: Long,
    val availableSpace: Long,
    val appCacheSize: Long,
    val appDataSize: Long,
    val downloadsSize: Long
)

interface DownloadRepository {
    suspend fun startDownload(song: Song, quality: AudioQuality): Result<DownloadTask>
    suspend fun pauseDownload(taskId: String)
    suspend fun resumeDownload(taskId: String)
    suspend fun cancelDownload(taskId: String)
    suspend fun getDownload(taskId: String): DownloadTask?
    suspend fun getActiveDownloads(): List<DownloadTask>
    suspend fun getAllDownloads(): List<DownloadTask>
    suspend fun getDownloadProgress(taskId: String): Float
    suspend fun deleteDownloadedFile(songId: Int, quality: AudioQuality)
    
    // Flow for progress updates
    fun observeDownloadProgress(taskId: String): Flow<Float>
    fun observeActiveDownloads(): Flow<List<DownloadTask>>
}

data class DownloadTask(
    val id: String,
    val songId: Int,
    val songTitle: String,
    val artistName: String,
    val coverUrl: String?,
    val quality: AudioQuality,
    val status: DownloadStatus,
    val progress: Float,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val localPath: String?,
    val errorMessage: String?,
    val createdAt: String,
    val updatedAt: String
)

enum class DownloadStatus {
    PENDING,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED
}

// Request data classes
data class RegisterRequest(
    val username: String,
    val email: String,
    val password1: String,
    val password2: String,
    val firstName: String = "",
    val lastName: String = ""
)

data class UpdateProfileRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val bio: String? = null,
    val website: String? = null,
    val instagram: String? = null,
    val telegram: String? = null,
    val newsletterOptIn: Boolean? = null
)

data class SubmissionRequest(
    val artistName: String,
    val featuredArtists: String? = null,
    val title: String,
    val genreId: Int? = null,
    val coverImagePath: String? = null,
    val audio320Path: String? = null,
    val audio128Path: String? = null,
    val lyrics: String? = null,
    val description: String? = null,
    val contactName: String,
    val contactEmail: String,
    val contactPhone: String? = null,
    val demoUrl: String? = null,
    val rightsHolder: String,
    val licenseStatus: LicenseStatus,
    val licenseReference: String? = null,
    val permissionDocumentPath: String? = null,
    val isOriginal: Boolean = true,
    val termsAccepted: Boolean = true
)

data class SubmissionResponse(
    val token: String,
    val statusUrl: String
)

data class ContactRequest(
    val name: String,
    val email: String,
    val subject: String,
    val message: String
)

data class NewsletterRequest(
    val email: String,
    val name: String? = null
)

// Result wrapper
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int? = null, val throwable: Throwable? = null) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

extension <T> Result<T> {
    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isLoading: Boolean get() = this == Loading
    
    val data: T? get() = when (this) {
        is Success -> data
        else -> null
    }
    
    val error: Error? get() = when (this) {
        is Error -> this
        else -> null
    }
    
    fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }
    
    fun onError(action: (Error) -> Unit): Result<T> {
        if (this is Error) action(this)
        return this
    }
    
    fun fold<R>(onSuccess: (T) -> R, onError: (Error) -> R, onLoading: () -> R): R {
        return when (this) {
            is Success -> onSuccess(data)
            is Error -> onError(this)
            Loading -> onLoading()
        }
    }
}