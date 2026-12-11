package ir.avamusic.domain.usecase

import ir.avamusic.domain.model.*
import ir.avamusic.domain.repository.*
import kotlinx.coroutines.flow.Flow

/**
 * Use cases - business logic layer
 */

// Auth Use Cases
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(username: String, password: String, remember: Boolean = false): Result<AuthTokens> {
        return authRepository.login(username, password, remember)
    }
}

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(request: RegisterRequest): Result<AuthTokens> {
        return authRepository.register(request)
    }
}

class RefreshTokenUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Result<AuthTokens> {
        return authRepository.refreshToken()
    }
}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Result<Unit> {
        return authRepository.logout()
    }
}

class PasswordResetUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(email: String): Result<Unit> {
        return authRepository.passwordReset(email)
    }
}

class PasswordResetConfirmUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(uid: String, token: String, newPassword: String): Result<Unit> {
        return authRepository.passwordResetConfirm(uid, token, newPassword)
    }
}

class PasswordChangeUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(oldPassword: String, newPassword: String): Result<Unit> {
        return authRepository.passwordChange(oldPassword, newPassword)
    }
}

class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Result<User?> {
        return Result.Success(authRepository.getCurrentUser())
    }
}

class IsLoggedInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Boolean {
        return authRepository.isLoggedIn()
    }
}

// User Use Cases
class GetProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(): Result<User> {
        return userRepository.getProfile()
    }
}

class UpdateProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(request: UpdateProfileRequest): Result<User> {
        return userRepository.updateProfile(request)
    }
}

class UploadAvatarUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(imagePath: String): Result<String> {
        return userRepository.uploadAvatar(imagePath)
    }
}

class GetFavoritesUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(page: Int = 1, pageSize: Int = 12): Result<PaginatedResponse<Song>> {
        return userRepository.getFavorites(page, pageSize)
    }
}

class GetHistoryUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(page: Int = 1, pageSize: Int = 12): Result<HistoryResponse> {
        return userRepository.getHistory(page, pageSize)
    }
}

class GetFollowedArtistsUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(): Result<List<Artist>> {
        return userRepository.getFollowedArtists()
    }
}

class ToggleFavoriteUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(songId: Int): Result<LikeResponse> {
        return userRepository.toggleFavorite(songId)
    }
}

class ToggleFollowArtistUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(artistId: Int): Result<FollowResponse> {
        return userRepository.toggleFollowArtist(artistId)
    }
}

class IsFavoriteUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(songId: Int): Boolean {
        return userRepository.isFavorite(songId)
    }
}

class IsFollowingArtistUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(artistId: Int): Boolean {
        return userRepository.isFollowingArtist(artistId)
    }
}

// Song Use Cases
class GetSongsUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(
        page: Int = 1,
        pageSize: Int = 12,
        categorySlug: String? = null,
        artistSlug: String? = null,
        query: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Song>> {
        return songRepository.getSongs(page, pageSize, categorySlug, artistSlug, query, sort)
    }
}

class GetSongUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(slug: String): Result<Song> {
        return songRepository.getSong(slug)
    }
}

class GetSongStreamUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(slug: String, quality: AudioQuality = AudioQuality.HIGH): Result<StreamResponse> {
        return songRepository.getSongStream(slug, quality)
    }
}

class GetSongDownloadUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(slug: String, quality: AudioQuality = AudioQuality.HIGH): Result<DownloadResponse> {
        return songRepository.getSongDownload(slug, quality)
    }
}

class GetSongLyricsUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(slug: String): Result<LyricsResponse> {
        return songRepository.getSongLyrics(slug)
    }
}

class GetRelatedSongsUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(slug: String): Result<List<RelatedSong>> {
        return songRepository.getRelatedSongs(slug)
    }
}

class GetRandomSongUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(excludeSlug: String? = null): Result<RandomSongResponse> {
        return songRepository.getRandomSong(excludeSlug)
    }
}

class LikeSongUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(slug: String): Result<LikeResponse> {
        return songRepository.likeSong(slug)
    }
}

class CommentSongUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(slug: String, request: CommentRequest): Result<CommentResponse> {
        return songRepository.commentSong(slug, request)
    }
}

class RecordPlayUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(slug: String, quality: AudioQuality = AudioQuality.HIGH): Result<Unit> {
        return songRepository.recordPlay(slug, quality)
    }
}

class SearchSongsUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<PaginatedResponse<Song>> {
        return songRepository.search(query, page, pageSize, sort)
    }
}

// Artist Use Cases
class GetArtistsUseCase @Inject constructor(
    private val artistRepository: ArtistRepository
) {
    operator fun invoke(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "popular"
    ): Result<PaginatedResponse<Artist>> {
        return artistRepository.getArtists(page, pageSize, sort)
    }
}

class GetArtistUseCase @Inject constructor(
    private val artistRepository: ArtistRepository
) {
    operator fun invoke(slug: String): Result<Artist> {
        return artistRepository.getArtist(slug)
    }
}

class GetArtistSongsUseCase @Inject constructor(
    private val artistRepository: ArtistRepository
) {
    operator fun invoke(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Song>> {
        return artistRepository.getArtistSongs(slug, page, pageSize)
    }
}

class GetArtistAlbumsUseCase @Inject constructor(
    private val artistRepository: ArtistRepository
) {
    operator fun invoke(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Album>> {
        return artistRepository.getArtistAlbums(slug, page, pageSize)
    }
}

class FollowArtistUseCase @Inject constructor(
    private val artistRepository: ArtistRepository
) {
    operator fun invoke(slug: String): Result<FollowResponse> {
        return artistRepository.followArtist(slug)
    }
}

class GetFollowedArtistsUseCase @Inject constructor(
    private val artistRepository: ArtistRepository
) {
    operator fun invoke(): Result<List<Artist>> {
        return artistRepository.getFollowedArtists()
    }
}

class SearchArtistsUseCase @Inject constructor(
    private val artistRepository: ArtistRepository
) {
    operator fun invoke(query: String, limit: Int = 10): Result<List<Artist>> {
        return artistRepository.searchArtists(query, limit)
    }
}

class GetArtistsByLetterUseCase @Inject constructor(
    private val artistRepository: ArtistRepository
) {
    operator fun invoke(letter: String): Result<List<Artist>> {
        return artistRepository.getArtistsByLetter(letter)
    }
}

// Album Use Cases
class GetAlbumsUseCase @Inject constructor(
    private val albumRepository: AlbumRepository
) {
    operator fun invoke(
        page: Int = 1,
        pageSize: Int = 12,
        type: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Album>> {
        return albumRepository.getAlbums(page, pageSize, type, sort)
    }
}

class GetAlbumUseCase @Inject constructor(
    private val albumRepository: AlbumRepository
) {
    operator fun invoke(slug: String): Result<Album> {
        return albumRepository.getAlbum(slug)
    }
}

class RecordAlbumPlayUseCase @Inject constructor(
    private val albumRepository: AlbumRepository
) {
    operator fun invoke(slug: String): Result<Unit> {
        return albumRepository.recordAlbumPlay(slug)
    }
}

class GetAlbumsByArtistUseCase @Inject constructor(
    private val albumRepository: AlbumRepository
) {
    operator fun invoke(artistSlug: String): Result<List<Album>> {
        return albumRepository.getAlbumsByArtist(artistSlug)
    }
}

// Category Use Cases
class GetCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(kind: CategoryKind? = null): Result<List<Category>> {
        return categoryRepository.getCategories(kind)
    }
}

class GetCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(slug: String): Result<CategoryDetailResponse> {
        return categoryRepository.getCategory(slug)
    }
}

class GetRootCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(): Result<List<Category>> {
        return categoryRepository.getRootCategories()
    }
}

class GetCategoryChildrenUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(parentId: Int): Result<List<Category>> {
        return categoryRepository.getChildren(parentId)
    }
}

class GetFeaturedCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(): Result<List<Category>> {
        return categoryRepository.getFeaturedCategories()
    }
}

class SearchCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(query: String): Result<List<Category>> {
        return categoryRepository.searchCategories(query)
    }
}

// Playlist Use Cases
class GetPlaylistsUseCase @Inject constructor(
    private val playlistRepository: PlaylistRepository
) {
    operator fun invoke(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "newest"
    ): Result<PaginatedResponse<Playlist>> {
        return playlistRepository.getPlaylists(page, pageSize, sort)
    }
}

class GetPlaylistUseCase @Inject constructor(
    private val playlistRepository: PlaylistRepository
) {
    operator fun invoke(slug: String): Result<Playlist> {
        return playlistRepository.getPlaylist(slug)
    }
}

class RecordPlaylistPlayUseCase @Inject constructor(
    private val playlistRepository: PlaylistRepository
) {
    operator fun invoke(slug: String): Result<Unit> {
        return playlistRepository.recordPlaylistPlay(slug)
    }
}

class GetUserPlaylistsUseCase @Inject constructor(
    private val playlistRepository: PlaylistRepository
) {
    operator fun invoke(userId: Int): Result<List<Playlist>> {
        return playlistRepository.getUserPlaylists(userId)
    }
}

class GetFeaturedPlaylistsUseCase @Inject constructor(
    private val playlistRepository: PlaylistRepository
) {
    operator fun invoke(): Result<List<Playlist>> {
        return playlistRepository.getFeaturedPlaylists()
    }
}

// Home Use Cases
class GetHomeDataUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(): Result<HomeResponse> {
        return homeRepository.getHomeData()
    }
}

class GetHeroBannerUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(): Result<Banner?> {
        return homeRepository.getHeroBanner()
    }
}

class GetFeaturedSongUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(): Result<Song?> {
        return homeRepository.getFeaturedSong()
    }
}

class GetLatestSongsUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(limit: Int = 6): Result<List<Song>> {
        return homeRepository.getLatestSongs(limit)
    }
}

class GetPopularSongsUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(limit: Int = 5): Result<List<Song>> {
        return homeRepository.getPopularSongs(limit)
    }
}

class GetSidebarCategoriesUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(limit: Int = 8): Result<List<Category>> {
        return homeRepository.getSidebarCategories(limit)
    }
}

class GetSidebarArtistsUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(limit: Int = 4): Result<List<Artist>> {
        return homeRepository.getSidebarArtists(limit)
    }
}

class GetLatestAlbumsUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(limit: Int = 3): Result<List<Album>> {
        return homeRepository.getLatestAlbums(limit)
    }
}

class GetFeaturedPlaylistsUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(limit: Int = 3): Result<List<Playlist>> {
        return homeRepository.getFeaturedPlaylists(limit)
    }
}

// Search Use Cases
class SearchUseCase @Inject constructor(
    private val searchRepository: SearchRepository
) {
    operator fun invoke(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<SearchResponse> {
        return searchRepository.search(query, page, pageSize, sort)
    }
}

class GetSearchSuggestionsUseCase @Inject constructor(
    private val searchRepository: SearchRepository
) {
    operator fun invoke(query: String): Result<List<String>> {
        return searchRepository.getSuggestions(query)
    }
}

class GetRecentSearchesUseCase @Inject constructor(
    private val searchRepository: SearchRepository
) {
    operator fun invoke(limit: Int = 10): List<String> {
        return searchRepository.getRecentSearches(limit)
    }
}

class SaveRecentSearchUseCase @Inject constructor(
    private val searchRepository: SearchRepository
) {
    operator fun invoke(query: String) {
        searchRepository.saveRecentSearch(query)
    }
}

class ClearRecentSearchesUseCase @Inject constructor(
    private val searchRepository: SearchRepository
) {
    operator fun invoke() {
        searchRepository.clearRecentSearches()
    }
}

// Submission Use Cases
class CreateSubmissionUseCase @Inject constructor(
    private val submissionRepository: SubmissionRepository
) {
    operator fun invoke(request: SubmissionRequest): Result<SubmissionResponse> {
        return submissionRepository.createSubmission(request)
    }
}

class GetSubmissionStatusUseCase @Inject constructor(
    private val submissionRepository: SubmissionRepository
) {
    operator fun invoke(token: String): Result<MusicSubmission> {
        return submissionRepository.getSubmissionStatus(token)
    }
}

class GetUserSubmissionsUseCase @Inject constructor(
    private val submissionRepository: SubmissionRepository
) {
    operator fun invoke(): Result<List<MusicSubmission>> {
        return submissionRepository.getUserSubmissions()
    }
}

// Static Page Use Cases
class GetStaticPageUseCase @Inject constructor(
    private val staticPageRepository: StaticPageRepository
) {
    operator fun invoke(slug: String): Result<StaticPage> {
        return staticPageRepository.getPage(slug)
    }
}

class GetAboutPageUseCase @Inject constructor(
    private val staticPageRepository: StaticPageRepository
) {
    operator fun invoke(): Result<StaticPage> {
        return staticPageRepository.getAboutPage()
    }
}

class GetContactPageUseCase @Inject constructor(
    private val staticPageRepository: StaticPageRepository
) {
    operator fun invoke(): Result<StaticPage> {
        return staticPageRepository.getContactPage()
    }
}

// Contact Use Cases
class SendContactUseCase @Inject constructor(
    private val contactRepository: ContactRepository
) {
    operator fun invoke(request: ContactRequest): Result<Unit> {
        return contactRepository.sendContact(request)
    }
}

// Newsletter Use Cases
class SubscribeNewsletterUseCase @Inject constructor(
    private val newsletterRepository: NewsletterRepository
) {
    operator fun invoke(request: NewsletterRequest): Result<Unit> {
        return newsletterRepository.subscribe(request)
    }
}

// Settings Use Cases
class GetThemeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): String {
        return settingsRepository.getTheme()
    }
}

class SetThemeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(theme: String) {
        settingsRepository.setTheme(theme)
    }
}

class GetLanguageUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): String {
        return settingsRepository.getLanguage()
    }
}

class SetLanguageUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(language: String) {
        settingsRepository.setLanguage(language)
    }
}

class GetDownloadQualityUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): AudioQuality {
        return settingsRepository.getDownloadQuality()
    }
}

class SetDownloadQualityUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(quality: AudioQuality) {
        settingsRepository.setDownloadQuality(quality)
    }
}

class GetAutoPlayUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Boolean {
        return settingsRepository.getAutoPlay()
    }
}

class SetAutoPlayUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(enabled: Boolean) {
        settingsRepository.setAutoPlay(enabled)
    }
}

class GetShuffleUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Boolean {
        return settingsRepository.getShuffle()
    }
}

class SetShuffleUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(enabled: Boolean) {
        settingsRepository.setShuffle(enabled)
    }
}

class GetRepeatModeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): RepeatMode {
        return settingsRepository.getRepeatMode()
    }
}

class SetRepeatModeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(mode: RepeatMode) {
        settingsRepository.setRepeatMode(mode)
    }
}

class GetNotificationsEnabledUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Boolean {
        return settingsRepository.getNotificationsEnabled()
    }
}

class SetNotificationsEnabledUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(enabled: Boolean) {
        settingsRepository.setNotificationsEnabled(enabled)
    }
}

class GetCacheSizeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Long {
        return settingsRepository.getCacheSize()
    }
}

class ClearCacheUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Result<Unit> {
        return settingsRepository.clearCache()
    }
}

class GetStorageUsageUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): StorageUsage {
        return settingsRepository.getStorageUsage()
    }
}

class IsFirstLaunchUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Boolean {
        return settingsRepository.isFirstLaunch()
    }
}

class SetFirstLaunchCompleteUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke() {
        settingsRepository.setFirstLaunchComplete()
    }
}

class IsOnboardingCompleteUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Boolean {
        return settingsRepository.isOnboardingComplete()
    }
}

class SetOnboardingCompleteUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke() {
        settingsRepository.setOnboardingComplete()
    }
}

// Download Use Cases
class StartDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(song: Song, quality: AudioQuality): Result<DownloadTask> {
        return downloadRepository.startDownload(song, quality)
    }
}

class PauseDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(taskId: String) {
        downloadRepository.pauseDownload(taskId)
    }
}

class ResumeDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(taskId: String) {
        downloadRepository.resumeDownload(taskId)
    }
}

class CancelDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(taskId: String) {
        downloadRepository.cancelDownload(taskId)
    }
}

class GetDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(taskId: String): DownloadTask? {
        return downloadRepository.getDownload(taskId)
    }
}

class GetActiveDownloadsUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(): List<DownloadTask> {
        return downloadRepository.getActiveDownloads()
    }
}

class GetAllDownloadsUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(): List<DownloadTask> {
        return downloadRepository.getAllDownloads()
    }
}

class GetDownloadProgressUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(taskId: String): Float {
        return downloadRepository.getDownloadProgress(taskId)
    }
}

class DeleteDownloadedFileUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(songId: Int, quality: AudioQuality) {
        downloadRepository.deleteDownloadedFile(songId, quality)
    }
}

class ObserveDownloadProgressUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(taskId: String): Flow<Float> {
        return downloadRepository.observeDownloadProgress(taskId)
    }
}

class ObserveActiveDownloadsUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(): Flow<List<DownloadTask>> {
        return downloadRepository.observeActiveDownloads()
    }
}