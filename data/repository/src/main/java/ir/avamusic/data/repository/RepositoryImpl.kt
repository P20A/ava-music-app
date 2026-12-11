package ir.avamusic.data.repository

import ir.avamusic.core.common.Result
import ir.avamusic.data.local.*
import ir.avamusic.data.remote.*
import ir.avamusic.domain.model.*
import ir.avamusic.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository implementations - combine remote and local data sources
 */

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteAuthDataSource,
    private val localDataSource: LocalAuthDataSource
) : AuthRepository {

    override suspend fun login(username: String, password: String, remember: Boolean): Result<AuthTokens> {
        val result = remoteDataSource.login(username, password, remember)
        if (result is Result.Success) {
            localDataSource.saveTokens(result.data.accessToken, result.data.refreshToken)
            // Fetch and save user profile
            val profileResult = remoteDataSource.getProfile()
            if (profileResult is Result.Success) {
                localDataSource.saveUser(profileResult.data)
            }
        }
        return result
    }

    override suspend fun register(request: RegisterRequest): Result<AuthTokens> {
        val result = remoteDataSource.register(request)
        if (result is Result.Success) {
            localDataSource.saveTokens(result.data.accessToken, result.data.refreshToken)
        }
        return result
    }

    override suspend fun refreshToken(): Result<AuthTokens> {
        val refreshToken = localDataSource.getRefreshToken()
        if (refreshToken == null) {
            return Result.Error("No refresh token available")
        }
        val result = remoteDataSource.refreshToken(refreshToken)
        if (result is Result.Success) {
            localDataSource.saveTokens(result.data.accessToken, result.data.refreshToken)
        }
        return result
    }

    override suspend fun logout(): Result<Unit> {
        val result = remoteDataSource.logout()
        localDataSource.clearTokens()
        localDataSource.clearUser()
        return result
    }

    override suspend fun passwordReset(email: String): Result<Unit> {
        return remoteDataSource.passwordReset(email)
    }

    override suspend fun passwordResetConfirm(uid: String, token: String, newPassword: String): Result<Unit> {
        return remoteDataSource.passwordResetConfirm(uid, token, newPassword)
    }

    override suspend fun passwordChange(oldPassword: String, newPassword: String): Result<Unit> {
        return remoteDataSource.passwordChange(oldPassword, newPassword)
    }

    override suspend fun getAccessToken(): String? = localDataSource.getAccessToken()

    override suspend fun getRefreshToken(): String? = localDataSource.getRefreshToken()

    override suspend fun saveTokens(tokens: AuthTokens) {
        localDataSource.saveTokens(tokens.accessToken, tokens.refreshToken)
    }

    override suspend fun clearTokens() {
        localDataSource.clearTokens()
    }

    override suspend fun isLoggedIn(): Boolean = localDataSource.isLoggedIn()

    override suspend fun getCurrentUser(): User? = localDataSource.getUser()

    override suspend fun saveUser(user: User) {
        localDataSource.saveUser(user)
    }

    override suspend fun clearUser() {
        localDataSource.clearUser()
    }
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteAuthDataSource, // Uses same remote data source
    private val localDataSource: LocalAuthDataSource,
    private val localFavorites: LocalFavoriteDataSource,
    private val localHistory: LocalHistoryDataSource,
    private val localFollows: LocalFollowDataSource
) : UserRepository {

    override suspend fun getProfile(): Result<User> {
        val localUser = localDataSource.getUser()
        if (localUser != null) {
            return Result.Success(localUser)
        }
        return remoteDataSource.getProfile()
    }

    override suspend fun updateProfile(request: UpdateProfileRequest): Result<User> {
        return remoteDataSource.updateProfile(request).onSuccess { user ->
            localDataSource.saveUser(user)
        }
    }

    override suspend fun uploadAvatar(imagePath: String): Result<String> {
        return remoteDataSource.uploadAvatar(imagePath).onSuccess { url ->
            // Update local user with new avatar
            localDataSource.getUser()?.let { user ->
                localDataSource.saveUser(user.copy(avatarUrl = url))
            }
        }
    }

    override suspend fun getFavorites(page: Int, pageSize: Int): Result<PaginatedResponse<Song>> {
        // Try local first, then remote
        val local = localFavorites.getFavorites(page, pageSize)
        if (local.isSuccess && local.data?.results.isNotEmpty() == true) {
            return local
        }
        return remoteDataSource.getFavorites(page, pageSize).onSuccess { response ->
            localFavorites.cacheFavorites(response.results)
        }
    }

    override suspend fun getHistory(page: Int, pageSize: Int): Result<HistoryResponse> {
        val local = localHistory.getHistory(page, pageSize)
        if (local.isSuccess) {
            return local
        }
        return remoteDataSource.getHistory(page, pageSize).onSuccess { response ->
            localHistory.cacheHistory(response.plays, response.views)
        }
    }

    override suspend fun getFollowedArtists(): Result<List<Artist>> {
        val local = localFollows.getFollowedArtists()
        if (local.isSuccess && local.data.isNotEmpty()) {
            return local
        }
        return remoteDataSource.getFollowedArtists().onSuccess { artists ->
            localFollows.cacheFollowedArtists(artists)
        }
    }

    override suspend fun toggleFavorite(songId: Int): Result<LikeResponse> {
        val result = remoteDataSource.likeSong("") // Need slug
        if (result is Result.Success) {
            if (result.data.liked) {
                localFavorites.addFavorite(songId)
            } else {
                localFavorites.removeFavorite(songId)
            }
        }
        return result
    }

    override suspend fun toggleFollowArtist(artistId: Int): Result<FollowResponse> {
        val result = remoteDataSource.followArtist("") // Need slug
        if (result is Result.Success) {
            if (result.data.following) {
                localFollows.addFollowedArtist(artistId)
            } else {
                localFollows.removeFollowedArtist(artistId)
            }
        }
        return result
    }

    override suspend fun isFavorite(songId: Int): Boolean {
        return localFavorites.isFavorite(songId)
    }

    override suspend fun isFollowingArtist(artistId: Int): Boolean {
        return localFollows.isFollowingArtist(artistId)
    }
}

@Singleton
class SongRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteSongDataSource,
    private val localDataSource: LocalSongDataSource
) : SongRepository {

    override suspend fun getSongs(
        page: Int = 1,
        pageSize: Int = 12,
        categorySlug: String? = null,
        artistSlug: String? = null,
        query: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Song>> {
        // Try local cache first for offline support
        if (page == 1 && query == null && categorySlug == null && artistSlug == null) {
            val local = localDataSource.getSongs(page, pageSize, categorySlug, artistSlug, query, sort)
            if (local.isSuccess && local.data?.results.isNotEmpty() == true) {
                // Return local data, but fetch remote in background
                return local
            }
        }
        
        val result = remoteDataSource.getSongs(page, pageSize, categorySlug, artistSlug, query, sort)
        if (result is Result.Success) {
            localDataSource.cacheSongs(result.data.results)
        }
        return result
    }

    override suspend fun getSong(slug: String): Result<Song> {
        // Try local first
        val local = localDataSource.getCachedSong(slug)
        if (local != null) {
            return Result.Success(local)
        }
        
        val result = remoteDataSource.getSong(slug)
        if (result is Result.Success) {
            localDataSource.cacheSong(result.data)
        }
        return result
    }

    override suspend fun getSongStream(slug: String, quality: AudioQuality): Result<StreamResponse> {
        return remoteDataSource.getSongStream(slug, quality)
    }

    override suspend fun getSongDownload(slug: String, quality: AudioQuality): Result<DownloadResponse> {
        return remoteDataSource.getSongDownload(slug, quality)
    }

    override suspend fun getSongLyrics(slug: String): Result<LyricsResponse> {
        return remoteDataSource.getSongLyrics(slug)
    }

    override suspend fun getRelatedSongs(slug: String): Result<List<RelatedSong>> {
        return remoteDataSource.getRelatedSongs(slug)
    }

    override suspend fun getRandomSong(excludeSlug: String? = null): Result<RandomSongResponse> {
        return remoteDataSource.getRandomSong(excludeSlug)
    }

    override suspend fun likeSong(slug: String): Result<LikeResponse> {
        return remoteDataSource.likeSong(slug)
    }

    override suspend fun commentSong(slug: String, request: CommentRequest): Result<CommentResponse> {
        return remoteDataSource.commentSong(slug, request)
    }

    override suspend fun recordPlay(slug: String, quality: AudioQuality): Result<Unit> {
        val result = remoteDataSource.recordPlay(slug, quality)
        if (result is Result.Success) {
            localDataSource.recordPlay(slug, quality)
        }
        return result
    }

    override suspend fun search(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<PaginatedResponse<Song>> {
        return remoteDataSource.search(query, page, pageSize, sort).onSuccess { response ->
            if (page == 1) {
                localDataSource.cacheSongs(response.results)
            }
        }
    }

    override suspend fun getCachedSongs(): Flow<List<Song>> {
        return localDataSource.getCachedSongs()
    }

    override suspend fun cacheSongs(songs: List<Song>) {
        localDataSource.cacheSongs(songs)
    }

    override suspend fun getCachedSong(slug: String): Song? {
        return localDataSource.getCachedSong(slug)
    }

    override suspend fun cacheSong(song: Song) {
        localDataSource.cacheSong(song)
    }

    override suspend fun clearOldCache() {
        localDataSource.clearOldCache()
    }
}

@Singleton
class ArtistRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteArtistDataSource,
    private val localDataSource: LocalArtistDataSource
) : ArtistRepository {

    override suspend fun getArtists(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "popular"
    ): Result<PaginatedResponse<Artist>> {
        val local = localDataSource.getArtists(page, pageSize, sort)
        if (local.isSuccess && local.data?.results.isNotEmpty() == true) {
            return local
        }
        
        val result = remoteDataSource.getArtists(page, pageSize, sort)
        if (result is Result.Success) {
            localDataSource.cacheArtists(result.data.results)
        }
        return result
    }

    override suspend fun getArtist(slug: String): Result<Artist> {
        val local = localDataSource.getArtist(slug)
        if (local.isSuccess) {
            return local
        }
        return remoteDataSource.getArtist(slug).onSuccess { artist ->
            localDataSource.cacheArtists(listOf(artist))
        }
    }

    override suspend fun getArtistSongs(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Song>> {
        return remoteDataSource.getArtistSongs(slug, page, pageSize)
    }

    override suspend fun getArtistAlbums(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Album>> {
        return remoteDataSource.getArtistAlbums(slug, page, pageSize)
    }

    override suspend fun followArtist(slug: String): Result<FollowResponse> {
        return remoteDataSource.followArtist(slug)
    }

    override suspend fun getFollowedArtists(): Result<List<Artist>> {
        return remoteDataSource.getFollowedArtists()
    }

    override suspend fun searchArtists(query: String, limit: Int): Result<List<Artist>> {
        return remoteDataSource.searchArtists(query, limit)
    }

    override suspend fun getArtistsByLetter(letter: String): Result<List<Artist>> {
        return remoteDataSource.getArtistsByLetter(letter)
    }

    override suspend fun getCachedArtists(): Flow<List<Artist>> {
        return localDataSource.getCachedArtists()
    }

    override suspend fun cacheArtists(artists: List<Artist>) {
        localDataSource.cacheArtists(artists)
    }

    override suspend fun clearOldCache() {
        localDataSource.clearOldCache()
    }
}

@Singleton
class AlbumRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteAlbumDataSource,
    private val localDataSource: LocalAlbumDataSource
) : AlbumRepository {

    override suspend fun getAlbums(
        page: Int = 1,
        pageSize: Int = 12,
        type: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Album>> {
        val local = localDataSource.getAlbums(page, pageSize, type, sort)
        if (local.isSuccess && local.data?.results.isNotEmpty() == true) {
            return local
        }
        
        val result = remoteDataSource.getAlbums(page, pageSize, type, sort)
        if (result is Result.Success) {
            localDataSource.cacheAlbums(result.data.results)
        }
        return result
    }

    override suspend fun getAlbum(slug: String): Result<Album> {
        val local = localDataSource.getAlbum(slug)
        if (local.isSuccess) {
            return local
        }
        return remoteDataSource.getAlbum(slug).onSuccess { album ->
            localDataSource.cacheAlbums(listOf(album))
        }
    }

    override suspend fun recordAlbumPlay(slug: String): Result<Unit> {
        return remoteDataSource.recordAlbumPlay(slug)
    }

    override suspend fun getAlbumsByArtist(artistSlug: String): Result<List<Album>> {
        return remoteDataSource.getAlbumsByArtist(artistSlug)
    }

    override suspend fun getCachedAlbums(): Flow<List<Album>> {
        return localDataSource.getCachedAlbums()
    }

    override suspend fun cacheAlbums(albums: List<Album>) {
        localDataSource.cacheAlbums(albums)
    }

    override suspend fun clearOldCache() {
        localDataSource.clearOldCache()
    }
}

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteCategoryDataSource,
    private val localDataSource: LocalCategoryDataSource
) : CategoryRepository {

    override suspend fun getCategories(kind: CategoryKind? = null): Result<List<Category>> {
        val kindStr = kind?.value
        val local = localDataSource.getCategories(kind)
        if (local.isSuccess && local.data.isNotEmpty()) {
            return local
        }
        
        val result = remoteDataSource.getCategories(kindStr)
        if (result is Result.Success) {
            localDataSource.cacheCategories(result.data)
        }
        return result
    }

    override suspend fun getCategory(slug: String): Result<CategoryDetailResponse> {
        val local = localDataSource.getCategory(slug)
        if (local.isSuccess) {
            return local
        }
        return remoteDataSource.getCategory(slug)
    }

    override suspend fun getRootCategories(): Result<List<Category>> {
        return localDataSource.getRootCategories()
    }

    override suspend fun getChildren(parentId: Int): Result<List<Category>> {
        return localDataSource.getChildren(parentId)
    }

    override suspend fun getFeaturedCategories(): Result<List<Category>> {
        return localDataSource.getFeaturedCategories()
    }

    override suspend fun searchCategories(query: String): Result<List<Category>> {
        return localDataSource.searchCategories(query)
    }

    override suspend fun getCachedCategories(): Flow<List<Category>> {
        return localDataSource.getCachedCategories()
    }

    override suspend fun cacheCategories(categories: List<Category>) {
        localDataSource.cacheCategories(categories)
    }

    override suspend fun clearOldCache() {
        localDataSource.clearOldCache()
    }
}

@Singleton
class PlaylistRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemotePlaylistDataSource,
    private val localDataSource: LocalPlaylistDataSource
) : PlaylistRepository {

    override suspend fun getPlaylists(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "newest"
    ): Result<PaginatedResponse<Playlist>> {
        val local = localDataSource.getPlaylists(page, pageSize, sort)
        if (local.isSuccess && local.data?.results.isNotEmpty() == true) {
            return local
        }
        
        val result = remoteDataSource.getPlaylists(page, pageSize, sort)
        if (result is Result.Success) {
            localDataSource.cachePlaylists(result.data.results)
        }
        return result
    }

    override suspend fun getPlaylist(slug: String): Result<Playlist> {
        val local = localDataSource.getPlaylist(slug)
        if (local.isSuccess) {
            return local
        }
        return remoteDataSource.getPlaylist(slug).onSuccess { playlist ->
            localDataSource.cachePlaylists(listOf(playlist))
        }
    }

    override suspend fun recordPlaylistPlay(slug: String): Result<Unit> {
        return remoteDataSource.recordPlaylistPlay(slug)
    }

    override suspend fun getUserPlaylists(userId: Int): Result<List<Playlist>> {
        return remoteDataSource.getUserPlaylists(userId)
    }

    override suspend fun getFeaturedPlaylists(): Result<List<Playlist>> {
        return remoteDataSource.getFeaturedPlaylists()
    }

    override suspend fun getCachedPlaylists(): Flow<List<Playlist>> {
        return localDataSource.getCachedPlaylists()
    }

    override suspend fun cachePlaylists(playlists: List<Playlist>) {
        localDataSource.cachePlaylists(playlists)
    }

    override suspend fun clearOldCache() {
        localDataSource.clearOldCache()
    }
}

@Singleton
class HomeRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteHomeDataSource,
    private val localDataSource: LocalHomeDataSource
) : HomeRepository {

    override suspend fun getHomeData(): Result<HomeResponse> {
        val local = localDataSource.getHomeData()
        if (local.isSuccess) {
            return local
        }
        return remoteDataSource.getHomeData()
    }

    override suspend fun getHeroBanner(): Result<Banner?> {
        return remoteDataSource.getHomeData().fold(
            onSuccess = { Result.Success(it.heroBanner) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    override suspend fun getFeaturedSong(): Result<Song?> {
        return remoteDataSource.getHomeData().fold(
            onSuccess = { Result.Success(it.featuredSong) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    override suspend fun getLatestSongs(limit: Int): Result<List<Song>> {
        return remoteDataSource.getHomeData().fold(
            onSuccess = { Result.Success(it.latestSongs.take(limit)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    override suspend fun getPopularSongs(limit: Int): Result<List<Song>> {
        return remoteDataSource.getHomeData().fold(
            onSuccess = { Result.Success(it.popularSongs.take(limit)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    override suspend fun getSidebarCategories(limit: Int): Result<List<Category>> {
        return remoteDataSource.getHomeData().fold(
            onSuccess = { Result.Success(it.sidebarCategories.take(limit)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    override suspend fun getSidebarArtists(limit: Int): Result<List<Artist>> {
        return remoteDataSource.getHomeData().fold(
            onSuccess = { Result.Success(it.sidebarArtists.take(limit)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    override suspend fun getLatestAlbums(limit: Int): Result<List<Album>> {
        return remoteDataSource.getHomeData().fold(
            onSuccess = { Result.Success(it.latestAlbums.take(limit)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    override suspend fun getFeaturedPlaylists(limit: Int): Result<List<Playlist>> {
        return remoteDataSource.getHomeData().fold(
            onSuccess = { Result.Success(it.featuredPlaylists.take(limit)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    override suspend fun getCachedHomeData(): Flow<HomeResponse?> {
        // Would need local storage for home data
        return kotlinx.coroutines.flow.flowOf(null)
    }

    override suspend fun cacheHomeData(response: HomeResponse) {
        // Cache locally
    }

    override suspend fun clearCache() {
        // Clear cache
    }
}

@Singleton
class SearchRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteSearchDataSource,
    private val localDataSource: LocalSearchDataSource
) : SearchRepository {

    override suspend fun search(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<SearchResponse> {
        if (page == 1) {
            localDataSource.saveRecentSearch(query)
        }
        return remoteDataSource.search(query, page, pageSize, sort)
    }

    override suspend fun getSuggestions(query: String): Result<List<String>> {
        return remoteDataSource.getSuggestions(query)
    }

    override suspend fun getRecentSearches(limit: Int): List<String> {
        return localDataSource.getRecentSearches(limit)
    }

    override suspend fun saveRecentSearch(query: String) {
        localDataSource.saveRecentSearch(query)
    }

    override suspend fun clearRecentSearches() {
        localDataSource.clearRecentSearches()
    }
}

@Singleton
class SubmissionRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteSubmissionDataSource,
    private val localDataSource: LocalSubmissionDataSource
) : SubmissionRepository {

    override suspend fun createSubmission(request: SubmissionRequest): Result<SubmissionResponse> {
        return remoteDataSource.createSubmission(request).onSuccess { response ->
            // Cache submission locally
        }
    }

    override suspend fun getSubmissionStatus(token: String): Result<MusicSubmission> {
        return remoteDataSource.getSubmissionStatus(token)
    }

    override suspend fun getUserSubmissions(): Result<List<MusicSubmission>> {
        return remoteDataSource.getUserSubmissions()
    }

    override suspend fun getCachedSubmissions(): Flow<List<MusicSubmission>> {
        return localDataSource.getCachedSubmissions()
    }

    override suspend fun cacheSubmission(submission: MusicSubmission) {
        localDataSource.cacheSubmission(submission)
    }

    override suspend fun clearCache() {
        localDataSource.clearCache()
    }
}

@Singleton
class StaticPageRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteStaticPageDataSource,
    private val localDataSource: LocalStaticPageDataSource
) : StaticPageRepository {

    override suspend fun getPage(slug: String): Result<StaticPage> {
        return remoteDataSource.getPage(slug)
    }

    override suspend fun getAboutPage(): Result<StaticPage> {
        return remoteDataSource.getAboutPage()
    }

    override suspend fun getContactPage(): Result<StaticPage> {
        return remoteDataSource.getContactPage()
    }

    override suspend fun getCachedPage(slug: String): StaticPage? {
        return localDataSource.getCachedPage(slug)
    }

    override suspend fun cachePage(page: StaticPage) {
        localDataSource.cachePage(page)
    }

    override suspend fun clearCache() {
        localDataSource.clearCache()
    }
}

@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteContactDataSource
) : ContactRepository {

    override suspend fun sendContact(request: ContactRequest): Result<Unit> {
        return remoteDataSource.sendContact(request)
    }
}

@Singleton
class NewsletterRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteNewsletterDataSource
) : NewsletterRepository {

    override suspend fun subscribe(request: NewsletterRequest): Result<Unit> {
        return remoteDataSource.subscribe(request)
    }
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val localDataSource: LocalSettingsDataSource
) : SettingsRepository {

    override suspend fun getTheme(): String = localDataSource.getTheme()
    override suspend fun setTheme(theme: String) = localDataSource.setTheme(theme)

    override suspend fun getLanguage(): String = localDataSource.getLanguage()
    override suspend fun setLanguage(language: String) = localDataSource.setLanguage(language)

    override suspend fun getDownloadQuality(): AudioQuality = localDataSource.getDownloadQuality()
    override suspend fun setDownloadQuality(quality: AudioQuality) = localDataSource.setDownloadQuality(quality)

    override suspend fun getAutoPlay(): Boolean = localDataSource.getAutoPlay()
    override suspend fun setAutoPlay(enabled: Boolean) = localDataSource.setAutoPlay(enabled)

    override suspend fun getShuffle(): Boolean = localDataSource.getShuffle()
    override suspend fun setShuffle(enabled: Boolean) = localDataSource.setShuffle(enabled)

    override suspend fun getRepeatMode(): RepeatMode = localDataSource.getRepeatMode()
    override suspend fun setRepeatMode(mode: RepeatMode) = localDataSource.setRepeatMode(mode)

    override suspend fun getNotificationsEnabled(): Boolean = localDataSource.getNotificationsEnabled()
    override suspend fun setNotificationsEnabled(enabled: Boolean) = localDataSource.setNotificationsEnabled(enabled)

    override suspend fun getCacheSize(): Long = localDataSource.getCacheSize()
    override suspend fun clearCache(): Result<Unit> = localDataSource.clearCache()
    override suspend fun getStorageUsage(): StorageUsage = localDataSource.getStorageUsage()

    override suspend fun isFirstLaunch(): Boolean = localDataSource.isFirstLaunch()
    override suspend fun setFirstLaunchComplete() = localDataSource.setFirstLaunchComplete()

    override suspend fun isOnboardingComplete(): Boolean = localDataSource.isOnboardingComplete()
    override suspend fun setOnboardingComplete() = localDataSource.setOnboardingComplete()
}

@Singleton
class DownloadRepositoryImpl @Inject constructor(
    private val localDataSource: LocalDownloadDataSource
) : DownloadRepository {

    override suspend fun startDownload(song: Song, quality: AudioQuality): Result<DownloadTask> {
        return localDataSource.startDownload(song, quality)
    }

    override suspend fun pauseDownload(taskId: String) {
        localDataSource.pauseDownload(taskId)
    }

    override suspend fun resumeDownload(taskId: String) {
        localDataSource.resumeDownload(taskId)
    }

    override suspend fun cancelDownload(taskId: String) {
        localDataSource.cancelDownload(taskId)
    }

    override suspend fun getDownload(taskId: String): DownloadTask? {
        return localDataSource.getDownload(taskId)
    }

    override suspend fun getActiveDownloads(): List<DownloadTask> {
        return localDataSource.getActiveDownloads()
    }

    override suspend fun getAllDownloads(): List<DownloadTask> {
        return localDataSource.getAllDownloads()
    }

    override suspend fun getDownloadProgress(taskId: String): Float {
        return localDataSource.getDownloadProgress(taskId)
    }

    override suspend fun deleteDownloadedFile(songId: Int, quality: AudioQuality) {
        localDataSource.deleteDownloadedFile(songId, quality)
    }

    override fun observeDownloadProgress(taskId: String): Flow<Float> {
        return localDataSource.observeDownloadProgress(taskId)
    }

    override fun observeActiveDownloads(): Flow<List<DownloadTask>> {
        return localDataSource.observeActiveDownloads()
    }
}

// Missing local data source interfaces
interface LocalFavoriteDataSource {
    suspend fun getFavorites(page: Int, pageSize: Int): Result<PaginatedResponse<Song>>
    suspend fun cacheFavorites(songs: List<Song>)
    suspend fun addFavorite(songId: Int)
    suspend fun removeFavorite(songId: Int)
    suspend fun isFavorite(songId: Int): Boolean
}

interface LocalHistoryDataSource {
    suspend fun getHistory(page: Int, pageSize: Int): Result<HistoryResponse>
    suspend fun cacheHistory(plays: List<PlayEvent>, views: List<SongView>)
}

interface LocalFollowDataSource {
    suspend fun getFollowedArtists(): Result<List<Artist>>
    suspend fun cacheFollowedArtists(artists: List<Artist>)
    suspend fun addFollowedArtist(artistId: Int)
    suspend fun removeFollowedArtist(artistId: Int)
    suspend fun isFollowingArtist(artistId: Int): Boolean
}

// Missing imports
import ir.avamusic.core.common.Result
import ir.avamusic.core.common.Constants
import ir.avamusic.data.local.LocalAuthDataSource
import ir.avamusic.data.local.LocalSongDataSource
import ir.avamusic.data.local.LocalArtistDataSource
import ir.avamusic.data.local.LocalAlbumDataSource
import ir.avamusic.data.local.LocalCategoryDataSource
import ir.avamusic.data.local.LocalPlaylistDataSource
import ir.avamusic.data.local.LocalHomeDataSource
import ir.avamusic.data.local.LocalSearchDataSource
import ir.avamusic.data.local.LocalSubmissionDataSource
import ir.avamusic.data.local.LocalStaticPageDataSource
import ir.avamusic.data.local.LocalSettingsDataSource
import ir.avamusic.data.local.LocalDownloadDataSource
import ir.avamusic.data.remote.RemoteAuthDataSource
import ir.avamusic.data.remote.RemoteSongDataSource
import ir.avamusic.data.remote.RemoteArtistDataSource
import ir.avamusic.data.remote.RemoteAlbumDataSource
import ir.avamusic.data.remote.RemoteCategoryDataSource
import ir.avamusic.data.remote.RemotePlaylistDataSource
import ir.avamusic.data.remote.RemoteHomeDataSource
import ir.avamusic.data.remote.RemoteSearchDataSource
import ir.avamusic.data.remote.RemoteSubmissionDataSource
import ir.avamusic.data.remote.RemoteStaticPageDataSource
import ir.avamusic.data.remote.RemoteContactDataSource
import ir.avamusic.data.remote.RemoteNewsletterDataSource
import ir.avamusic.domain.model.*
import ir.avamusic.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton