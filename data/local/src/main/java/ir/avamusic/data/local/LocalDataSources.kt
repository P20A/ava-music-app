package ir.avamusic.data.local

import ir.avamusic.core.common.Result
import ir.avamusic.core.database.*
import ir.avamusic.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local data source implementations using Room database
 */

@Singleton
class LocalAuthDataSource @Inject constructor(
    private val userDao: UserDao,
    private val preferencesRepository: PreferencesRepository
) {
    suspend fun saveUser(user: User) {
        val entity = UserEntity.fromDomain(user)
        userDao.insert(entity)
    }

    suspend fun getUser(): User? {
        val entity = userDao.getById(1) // Assuming single user
        return entity?.toDomain()
    }

    suspend fun clearUser() {
        userDao.clearAll()
    }

    // Token management via PreferencesRepository
    suspend fun getAccessToken(): String? = preferencesRepository.getString(Constants.PREF_USER_TOKEN)
    suspend fun getRefreshToken(): String? = preferencesRepository.getString(Constants.PREF_USER_REFRESH_TOKEN)
    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        preferencesRepository.putString(Constants.PREF_USER_TOKEN, accessToken)
        preferencesRepository.putString(Constants.PREF_USER_REFRESH_TOKEN, refreshToken)
    }
    suspend fun clearTokens() {
        preferencesRepository.remove(Constants.PREF_USER_TOKEN)
        preferencesRepository.remove(Constants.PREF_USER_REFRESH_TOKEN)
    }

    suspend fun isLoggedIn(): Boolean {
        return getAccessToken() != null
    }
}

@Singleton
class LocalSongDataSource @Inject constructor(
    private val songDao: SongDao,
    private val artistDao: ArtistDao,
    private val categoryDao: CategoryDao,
    private val albumDao: AlbumDao
) {
    suspend fun getSongs(
        page: Int = 1,
        pageSize: Int = 12,
        categorySlug: String? = null,
        artistSlug: String? = null,
        query: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Song>> {
        // For local DB, we'll implement basic pagination
        val offset = (page - 1) * pageSize
        val songs = when {
            categorySlug != null -> {
                val category = categoryDao.getBySlug(categorySlug)
                if (category != null) songDao.getByCategory(category.id) else emptyList()
            }
            artistSlug != null -> {
                val artist = artistDao.getBySlug(artistSlug)
                if (artist != null) songDao.getByArtist(artist.id) else emptyList()
            }
            query != null && query.isNotBlank() -> songDao.search(query, pageSize)
            else -> songDao.getLatest(pageSize + offset) // Simplified
        }
        
        val paginatedSongs = songs.drop(offset).take(pageSize)
        return Result.Success(PaginatedResponse(
            count = songs.size,
            next = if (offset + pageSize < songs.size) "next" else null,
            previous = if (page > 1) "prev" else null,
            results = paginatedSongs.map { it.toDomain() }
        ))
    }

    suspend fun getSong(slug: String): Result<Song> {
        val entity = songDao.getBySlug(slug)
        return if (entity != null) {
            Result.Success(entity.toDomain())
        } else {
            Result.Error("Song not found")
        }
    }

    suspend fun getCachedSongs(): Flow<List<Song>> {
        return songDao.getAllAsFlow().map { it.map { it.toDomain() } }
    }

    suspend fun cacheSongs(songs: List<Song>) {
        val entities = songs.map { SongEntity.fromDomain(it) }
        songDao.insertAll(entities)
    }

    suspend fun getCachedSong(slug: String): Song? {
        return songDao.getBySlug(slug)?.toDomain()
    }

    suspend fun cacheSong(song: Song) {
        val entity = SongEntity.fromDomain(song)
        songDao.insert(entity)
    }

    suspend fun clearOldCache() {
        // Keep only last 500 songs
        songDao.cleanupOldSongs(500)
    }

    suspend fun likeSong(slug: String): Result<LikeResponse> {
        // This would need a local favorites table
        return Result.Error("Not implemented locally")
    }

    suspend fun recordPlay(slug: String, quality: AudioQuality): Result<Unit> {
        // Update play count locally
        val entity = songDao.getBySlug(slug)
        entity?.let {
            val updated = it.copy(playCount = it.playCount + 1)
            songDao.insert(updated)
        }
        return Result.Success(Unit)
    }
}

@Singleton
class LocalArtistDataSource @Inject constructor(
    private val artistDao: ArtistDao,
    private val songDao: SongDao,
    private val albumDao: AlbumDao
) {
    suspend fun getArtists(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "popular"
    ): Result<PaginatedResponse<Artist>> {
        val artists = when (sort) {
            "popular" -> artistDao.getTopBySongCount(pageSize)
            "newest" -> artistDao.getAll() // Would need ordering
            else -> artistDao.getFeatured(pageSize)
        }
        
        return Result.Success(PaginatedResponse(
            count = artists.size,
            next = null,
            previous = null,
            results = artists.map { it.toDomain() }
        ))
    }

    suspend fun getArtist(slug: String): Result<Artist> {
        val entity = artistDao.getBySlug(slug)
        return if (entity != null) {
            Result.Success(entity.toDomain())
        } else {
            Result.Error("Artist not found")
        }
    }

    suspend fun getArtistSongs(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Song>> {
        val artist = artistDao.getBySlug(slug)
        if (artist != null) {
            val songs = songDao.getByArtist(artist.id)
            return Result.Success(PaginatedResponse(
                count = songs.size,
                next = null,
                previous = null,
                results = songs.map { it.toDomain() }
            ))
        }
        return Result.Error("Artist not found")
    }

    suspend fun getArtistAlbums(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Album>> {
        val artist = artistDao.getBySlug(slug)
        if (artist != null) {
            val albums = albumDao.getByArtist(artist.id)
            return Result.Success(PaginatedResponse(
                count = albums.size,
                next = null,
                previous = null,
                results = albums.map { it.toDomain() }
            ))
        }
        return Result.Error("Artist not found")
    }

    suspend fun getFollowedArtists(): Result<List<Artist>> {
        // Would need user ID and followed artists table
        return Result.Success(emptyList())
    }

    suspend fun getCachedArtists(): Flow<List<Artist>> {
        return artistDao.getAllAsFlow().map { it.map { it.toDomain() } }
    }

    suspend fun cacheArtists(artists: List<Artist>) {
        val entities = artists.map { ArtistEntity.fromDomain(it) }
        artistDao.insertAll(entities)
    }

    suspend fun clearOldCache() {
        // Cleanup logic
    }

    suspend fun searchArtists(query: String, limit: Int): Result<List<Artist>> {
        val artists = artistDao.search(query, limit)
        return Result.Success(artists.map { it.toDomain() })
    }

    suspend fun getArtistsByLetter(letter: String): Result<List<Artist>> {
        val nextLetter = String(letter.getOrNull(0)?.let { (it + 1).toChar() } ?: ' ')
        val artists = artistDao.getByLetter(letter, nextLetter)
        return Result.Success(artists.map { it.toDomain() })
    }
}

@Singleton
class LocalAlbumDataSource @Inject constructor(
    private val albumDao: AlbumDao,
    private val artistDao: ArtistDao,
    private val songDao: SongDao
) {
    suspend fun getAlbums(
        page: Int = 1,
        pageSize: Int = 12,
        type: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Album>> {
        val albums = albumDao.getLatest(pageSize)
        return Result.Success(PaginatedResponse(
            count = albums.size,
            next = null,
            previous = null,
            results = albums.map { it.toDomain() }
        ))
    }

    suspend fun getAlbum(slug: String): Result<Album> {
        val entity = albumDao.getBySlug(slug)
        return if (entity != null) {
            Result.Success(entity.toDomain())
        } else {
            Result.Error("Album not found")
        }
    }

    suspend fun recordAlbumPlay(slug: String): Result<Unit> {
        // Update play count
        return Result.Success(Unit)
    }

    suspend fun getAlbumsByArtist(artistSlug: String): Result<List<Album>> {
        val artist = artistDao.getBySlug(artistSlug)
        if (artist != null) {
            val albums = albumDao.getByArtist(artist.id)
            return Result.Success(albums.map { it.toDomain() })
        }
        return Result.Error("Artist not found")
    }

    suspend fun getCachedAlbums(): Flow<List<Album>> {
        return albumDao.getAllAsFlow().map { it.map { it.toDomain() } }
    }

    suspend fun cacheAlbums(albums: List<Album>) {
        val entities = albums.map { AlbumEntity.fromDomain(it) }
        albumDao.insertAll(entities)
    }

    suspend fun clearOldCache() {
        // Cleanup logic
    }
}

@Singleton
class LocalCategoryDataSource @Inject constructor(
    private val categoryDao: CategoryDao
) {
    suspend fun getCategories(kind: CategoryKind? = null): Result<List<Category>> {
        val categories = if (kind != null) {
            categoryDao.getByKind(kind.value)
        } else {
            categoryDao.getAll()
        }
        return Result.Success(categories.map { it.toDomain() })
    }

    suspend fun getCategory(slug: String): Result<CategoryDetailResponse> {
        val entity = categoryDao.getBySlug(slug)
        return if (entity != null) {
            val songs = categoryDao.getSongsByCategory(entity.id) // Would need this DAO method
            Result.Success(CategoryDetailResponse(
                category = entity.toDomain(),
                songs = PaginatedResponse(count = songs.size, next = null, previous = null, results = songs.map { it.toDomain() }),
                children = categoryDao.getChildren(entity.id).map { it.toDomain() },
                currentSort = "newest"
            ))
        } else {
            Result.Error("Category not found")
        }
    }

    suspend fun getRootCategories(): Result<List<Category>> {
        val categories = categoryDao.getRootCategories()
        return Result.Success(categories.map { it.toDomain() })
    }

    suspend fun getChildren(parentId: Int): Result<List<Category>> {
        val categories = categoryDao.getChildren(parentId)
        return Result.Success(categories.map { it.toDomain() })
    }

    suspend fun getFeaturedCategories(): Result<List<Category>> {
        val categories = categoryDao.getFeatured()
        return Result.Success(categories.map { it.toDomain() })
    }

    suspend fun searchCategories(query: String): Result<List<Category>> {
        // Simple search
        val all = categoryDao.getAll()
        return Result.Success(all.filter { it.name.contains(query, ignoreCase = true) }.map { it.toDomain() })
    }

    suspend fun getCachedCategories(): Flow<List<Category>> {
        return categoryDao.getAllAsFlow().map { it.map { it.toDomain() } }
    }

    suspend fun cacheCategories(categories: List<Category>) {
        val entities = categories.map { CategoryEntity.fromDomain(it) }
        categoryDao.insertAll(entities)
    }

    suspend fun clearOldCache() {
        // Cleanup logic
    }
}

@Singleton
class LocalPlaylistDataSource @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val songDao: SongDao
) {
    suspend fun getPlaylists(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "newest"
    ): Result<PaginatedResponse<Playlist>> {
        val playlists = playlistDao.getPublic(pageSize)
        return Result.Success(PaginatedResponse(
            count = playlists.size,
            next = null,
            previous = null,
            results = playlists.map { it.toDomain() }
        ))
    }

    suspend fun getPlaylist(slug: String): Result<Playlist> {
        val entity = playlistDao.getBySlug(slug)
        return if (entity != null) {
            Result.Success(entity.toDomain())
        } else {
            Result.Error("Playlist not found")
        }
    }

    suspend fun recordPlaylistPlay(slug: String): Result<Unit> {
        return Result.Success(Unit)
    }

    suspend fun getUserPlaylists(userId: Int): Result<List<Playlist>> {
        val playlists = playlistDao.getByOwner(userId)
        return Result.Success(playlists.map { it.toDomain() })
    }

    suspend fun getFeaturedPlaylists(): Result<List<Playlist>> {
        // Would need featured flag
        return Result.Success(emptyList())
    }

    suspend fun getCachedPlaylists(): Flow<List<Playlist>> {
        return playlistDao.getAllAsFlow().map { it.map { it.toDomain() } }
    }

    suspend fun cachePlaylists(playlists: List<Playlist>) {
        val entities = playlists.map { PlaylistEntity.fromDomain(it) }
        playlistDao.insertAll(entities)
    }

    suspend fun clearOldCache() {
        // Cleanup logic
    }
}

@Singleton
class LocalHomeDataSource @Inject constructor(
    private val songDao: SongDao,
    private val artistDao: ArtistDao,
    private val albumDao: AlbumDao,
    private val categoryDao: CategoryDao,
    private val playlistDao: PlaylistDao
) {
    suspend fun getHomeData(): Result<HomeResponse> {
        // Build home data from local cache
        return Result.Success(HomeResponse(
            homeSections = emptyList(),
            heroBanner = null,
            featuredSong = songDao.getFeatured(1).firstOrNull()?.toDomain(),
            latestSongs = songDao.getLatest(6).map { it.toDomain() },
            popularSongs = songDao.getMostViewed(5).map { it.toDomain() },
            sidebarCategories = categoryDao.getFeatured().map { it.toDomain() },
            sidebarArtists = artistDao.getFeatured(4).map { it.toDomain() },
            latestAlbums = albumDao.getLatest(3).map { it.toDomain() },
            featuredPlaylists = playlistDao.getPublic(3).map { it.toDomain() }
        ))
    }
}

@Singleton
class LocalSearchDataSource @Inject constructor(
    private val songDao: SongDao,
    private val artistDao: ArtistDao,
    private val categoryDao: CategoryDao,
    private val preferencesRepository: PreferencesRepository
) {
    suspend fun search(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<SearchResponse> {
        val songs = songDao.search(query, pageSize)
        val categories = categoryDao.getAll().filter { it.name.contains(query, ignoreCase = true) }
        val artists = artistDao.search(query, 10)
        
        return Result.Success(SearchResponse(
            query = query,
            results = PaginatedResponse(
                count = songs.size,
                next = null,
                previous = null,
                results = songs.map { it.toDomain() }
            ),
            categories = categories.map { it.toDomain() },
            artists = artists.map { it.toDomain() },
            totalResults = songs.size
        ))
    }

    suspend fun getSuggestions(query: String): Result<List<String>> {
        // Return recent searches that match
        val history = preferencesRepository.getString(Constants.PREF_SEARCH_HISTORY)
        return Result.Success(emptyList())
    }

    suspend fun getRecentSearches(limit: Int): List<String> {
        return emptyList()
    }

    suspend fun saveRecentSearch(query: String) {
        // Save to preferences
    }

    suspend fun clearRecentSearches() {
        preferencesRepository.remove(Constants.PREF_SEARCH_HISTORY)
    }
}

@Singleton
class LocalSubmissionDataSource @Inject constructor(
    private val submissionDao: SubmissionDao
) {
    suspend fun createSubmission(request: SubmissionRequest): Result<SubmissionResponse> {
        // Submissions are typically server-side only
        return Result.Error("Not implemented locally")
    }

    suspend fun getSubmissionStatus(token: String): Result<MusicSubmission> {
        val entity = submissionDao.getByToken(token)
        return if (entity != null) {
            Result.Success(entity.toDomain())
        } else {
            Result.Error("Submission not found")
        }
    }

    suspend fun getUserSubmissions(): Result<List<MusicSubmission>> {
        // Would need user ID
        return Result.Success(emptyList())
    }

    suspend fun getCachedSubmissions(): Flow<List<MusicSubmission>> {
        return submissionDao.getAllAsFlow().map { it.map { it.toDomain() } }
    }

    suspend fun cacheSubmission(submission: MusicSubmission) {
        val entity = SubmissionEntity.fromDomain(submission)
        submissionDao.insert(entity)
    }

    suspend fun clearCache() {
        // Cleanup
    }
}

@Singleton
class LocalStaticPageDataSource @Inject constructor(
    private val database: AppDatabase
) {
    // Would need a StaticPageDao
    suspend fun getPage(slug: String): Result<StaticPage> {
        return Result.Error("Not implemented")
    }

    suspend fun getAboutPage(): Result<StaticPage> {
        return Result.Error("Not implemented")
    }

    suspend fun getContactPage(): Result<StaticPage> {
        return Result.Error("Not implemented")
    }
}

@Singleton
class LocalSettingsDataSource @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) {
    suspend fun getTheme(): String = preferencesRepository.getString(Constants.PREF_THEME) ?: Constants.THEME_DARK
    suspend fun setTheme(theme: String) = preferencesRepository.putString(Constants.PREF_THEME, theme)

    suspend fun getLanguage(): String = preferencesRepository.getString(Constants.PREF_LANGUAGE) ?: "fa"
    suspend fun setLanguage(language: String) = preferencesRepository.putString(Constants.PREF_LANGUAGE, language)

    suspend fun getDownloadQuality(): AudioQuality {
        val quality = preferencesRepository.getString(Constants.PREF_DOWNLOAD_QUALITY) ?: Constants.QUALITY_320
        return AudioQuality.values().firstOrNull { it.value == quality } ?: AudioQuality.HIGH
    }
    suspend fun setDownloadQuality(quality: AudioQuality) = preferencesRepository.putString(Constants.PREF_DOWNLOAD_QUALITY, quality.value)

    suspend fun getAutoPlay(): Boolean = preferencesRepository.getBoolean(Constants.PREF_AUTO_PLAY, true)
    suspend fun setAutoPlay(enabled: Boolean) = preferencesRepository.putBoolean(Constants.PREF_AUTO_PLAY, enabled)

    suspend fun getShuffle(): Boolean = preferencesRepository.getBoolean(Constants.PREF_SHUFFLE, false)
    suspend fun setShuffle(enabled: Boolean) = preferencesRepository.putBoolean(Constants.PREF_SHUFFLE, enabled)

    suspend fun getRepeatMode(): RepeatMode {
        val mode = preferencesRepository.getInt(Constants.PREF_REPEAT_MODE, Constants.REPEAT_OFF)
        return RepeatMode.values().firstOrNull { it.value == mode } ?: RepeatMode.OFF
    }
    suspend fun setRepeatMode(mode: RepeatMode) = preferencesRepository.putInt(Constants.PREF_REPEAT_MODE, mode.value)

    suspend fun getNotificationsEnabled(): Boolean = preferencesRepository.getBoolean("notifications_enabled", true)
    suspend fun setNotificationsEnabled(enabled: Boolean) = preferencesRepository.putBoolean("notifications_enabled", enabled)

    suspend fun getCacheSize(): Long {
        // Calculate cache size
        return 0L
    }

    suspend fun clearCache(): Result<Unit> {
        // Clear Room database cache
        return Result.Success(Unit)
    }

    suspend fun getStorageUsage(): StorageUsage {
        return StorageUsage(0, 0, 0, 0, 0)
    }

    suspend fun isFirstLaunch(): Boolean = preferencesRepository.getBoolean(Constants.PREF_FIRST_LAUNCH, true)
    suspend fun setFirstLaunchComplete() = preferencesRepository.putBoolean(Constants.PREF_FIRST_LAUNCH, false)

    suspend fun isOnboardingComplete(): Boolean = preferencesRepository.getBoolean(Constants.PREF_ONBOARDING_COMPLETE, false)
    suspend fun setOnboardingComplete() = preferencesRepository.putBoolean(Constants.PREF_ONBOARDING_COMPLETE, true)
}

@Singleton
class LocalDownloadDataSource @Inject constructor(
    private val downloadDao: DownloadDao
) {
    suspend fun startDownload(song: Song, quality: AudioQuality): Result<DownloadTask> {
        val entity = DownloadEntity(
            songId = song.id,
            quality = quality.value,
            localPath = null,
            fileSize = 0,
            downloadedBytes = 0,
            status = DownloadStatus.DOWNLOADING.name,
            progress = 0f,
            createdAt = java.time.Instant.now().toString(),
            updatedAt = java.time.Instant.now().toString(),
            errorMessage = null
        )
        downloadDao.insert(entity)
        return Result.Success(entity.toDomain())
    }

    suspend fun pauseDownload(taskId: String) {
        // Parse taskId to get songId and quality
        // Update status to PAUSED
    }

    suspend fun resumeDownload(taskId: String) {
        // Update status to DOWNLOADING
    }

    suspend fun cancelDownload(taskId: String) {
        // Update status to CANCELLED
    }

    suspend fun getDownload(taskId: String): DownloadTask? {
        return null
    }

    suspend fun getActiveDownloads(): List<DownloadTask> {
        return downloadDao.getActiveDownloads().map { it.toDomain() }
    }

    suspend fun getAllDownloads(): List<DownloadTask> {
        return downloadDao.getAll().map { it.toDomain() }
    }

    suspend fun getDownloadProgress(taskId: String): Float {
        return 0f
    }

    suspend fun deleteDownloadedFile(songId: Int, quality: AudioQuality) {
        downloadDao.delete(songId, quality.value)
    }

    fun observeDownloadProgress(taskId: String): Flow<Float> {
        // Would need specific flow
        return kotlinx.coroutines.flow.flowOf(0f)
    }

    fun observeActiveDownloads(): Flow<List<DownloadTask>> {
        return downloadDao.getActiveDownloadsAsFlow().map { it.map { it.toDomain() } }
    }
}

// Extension functions for entity to domain conversion
private fun SongEntity.toDomain(): Song {
    // This would need related data from other tables
    return Song(
        id = this.id,
        title = this.title,
        slug = this.slug,
        primaryArtist = Artist(
            id = this.primaryArtistId,
            name = "",
            slug = "",
            profileImageUrl = null,
            coverImageUrl = null,
            biography = null,
            description = null,
            city = null,
            country = null,
            activeSince = null,
            website = null,
            instagram = null,
            telegram = null,
            isVerified = false,
            isFeatured = false,
            isActive = true,
            seoTitle = null,
            seoDescription = null,
            createdAt = "",
            updatedAt = ""
        ),
        artists = emptyList(),
        coverUrl = this.coverImage,
        audio320Url = this.audio320,
        audio128Url = this.audio128,
        previewUrl = this.previewAudio,
        instrumentalUrl = this.instrumentalAudio,
        lyrics = this.lyrics,
        description = this.description,
        categories = emptyList(),
        releaseDate = this.releaseDate,
        duration = this.duration,
        language = SongLanguage.fromString(this.language),
        composer = this.composer,
        lyricist = this.lyricist,
        arranger = this.arranger,
        videoUrl = this.videoUrl,
        isExplicit = this.isExplicit,
        isFeatured = this.isFeatured,
        isPublished = this.isPublished,
        publishedAt = this.publishedAt,
        viewCount = this.viewCount,
        playCount = this.playCount,
        downloadCount = this.downloadCount,
        likeCount = this.likeCount,
        rightsHolder = this.rightsHolder,
        licenseStatus = LicenseStatus.fromString(this.licenseStatus),
        licenseReference = this.licenseReference,
        publicationAuthorized = this.publicationAuthorized,
        contentRemovalRequested = this.contentRemovalRequested,
        removalNotes = this.removalNotes,
        seoTitle = this.seoTitle,
        seoDescription = this.seoDescription,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

private fun ArtistEntity.toDomain(): Artist {
    return Artist(
        id = this.id,
        name = this.name,
        slug = this.slug,
        profileImageUrl = this.profileImage,
        coverImageUrl = this.coverImage,
        biography = this.biography,
        description = this.description,
        city = this.city,
        country = this.country,
        activeSince = this.activeSince,
        website = this.website,
        instagram = this.instagram,
        telegram = this.telegram,
        isVerified = this.isVerified,
        isFeatured = this.isFeatured,
        isActive = this.isActive,
        seoTitle = this.seoTitle,
        seoDescription = this.seoDescription,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        songCount = this.songCount,
        albumCount = this.albumCount,
        followerCount = this.followerCount
    )
}

private fun AlbumEntity.toDomain(): Album {
    return Album(
        id = this.id,
        title = this.title,
        slug = this.slug,
        coverUrl = this.cover,
        artists = emptyList(), // Would need to parse artistIds
        description = this.description,
        releaseDate = this.releaseDate,
        albumType = AlbumType.fromString(this.albumType),
        label = this.label,
        isPublished = this.isPublished,
        isFeatured = this.isFeatured,
        publishedAt = this.publishedAt,
        seoTitle = this.seoTitle,
        seoDescription = this.seoDescription,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        tracks = emptyList()
    )
}

private fun CategoryEntity.toDomain(): Category {
    return Category(
        id = this.id,
        name = this.name,
        slug = this.slug,
        kind = CategoryKind.fromString(this.kind),
        description = this.description,
        imageUrl = this.image,
        icon = this.icon,
        parentId = this.parentId,
        order = this.order,
        isActive = this.isActive,
        isFeatured = this.isFeatured,
        seoTitle = this.seoTitle,
        seoDescription = this.seoDescription,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        songCount = this.songCount,
        children = emptyList()
    )
}

private fun PlaylistEntity.toDomain(): Playlist {
    return Playlist(
        id = this.id,
        name = this.name,
        slug = this.slug,
        coverUrl = this.cover,
        description = this.description,
        songs = emptyList(),
        owner = null,
        isPublic = this.isPublic,
        isFeatured = this.isFeatured,
        seoTitle = this.seoTitle,
        seoDescription = this.seoDescription,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        items = emptyList()
    )
}

private fun UserEntity.toDomain(): User {
    return User(
        id = this.id,
        username = this.username,
        email = this.email,
        firstName = this.firstName,
        lastName = this.lastName,
        role = UserRole.fromString(this.role),
        avatarUrl = this.avatar,
        bio = this.bio,
        website = this.website,
        instagram = this.instagram,
        telegram = this.telegram,
        newsletterOptIn = this.newsletterOptIn,
        dateJoined = this.dateJoined,
        isPublisher = this.isPublisher
    )
}

private fun DownloadEntity.toDomain(): DownloadTask {
    return DownloadTask(
        id = "${this.songId}_${this.quality}",
        songId = this.songId,
        songTitle = "",
        artistName = "",
        coverUrl = null,
        quality = AudioQuality.values().firstOrNull { it.value == this.quality } ?: AudioQuality.HIGH,
        status = DownloadStatus.valueOf(this.status),
        progress = this.progress,
        downloadedBytes = this.downloadedBytes,
        totalBytes = this.fileSize,
        localPath = this.localPath,
        errorMessage = this.errorMessage,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

private fun SubmissionEntity.toDomain(): MusicSubmission {
    return MusicSubmission(
        id = this.id,
        token = this.token,
        artistName = this.artistName,
        featuredArtists = this.featuredArtists,
        title = this.title,
        genre = null,
        coverImageUrl = this.coverImage,
        audio320Url = this.audio320,
        audio128Url = this.audio128,
        lyrics = this.lyrics,
        description = this.description,
        contactName = this.contactName,
        contactEmail = this.contactEmail,
        contactPhone = this.contactPhone,
        demoUrl = this.demoUrl,
        rightsHolder = this.rightsHolder,
        licenseStatus = LicenseStatus.fromString(this.licenseStatus),
        licenseReference = this.licenseReference,
        permissionDocumentUrl = this.permissionDocument,
        isOriginal = this.isOriginal,
        termsAccepted = this.termsAccepted,
        status = SubmissionStatus.fromString(this.status),
        reviewNotes = this.reviewNotes,
        reviewedBy = null,
        reviewedAt = this.reviewedAt,
        createdSong = null,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

// Missing imports
import ir.avamusic.core.common.Constants
import ir.avamusic.core.database.AppDatabase
import ir.avamusic.core.database.DownloadDao
import ir.avamusic.core.database.SubmissionDao
import ir.avamusic.core.datastore.PreferencesRepository
import ir.avamusic.domain.model.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import ir.avamusic.core.database.SongDao
import ir.avamusic.core.database.ArtistDao
import ir.avamusic.core.database.AlbumDao
import ir.avamusic.core.database.CategoryDao
import ir.avamusic.core.database.PlaylistDao
import ir.avamusic.core.database.UserDao
import ir.avamusic.core.database.DownloadStatus
import ir.avamusic.core.database.AudioQuality
import ir.avamusic.core.database.RepeatMode