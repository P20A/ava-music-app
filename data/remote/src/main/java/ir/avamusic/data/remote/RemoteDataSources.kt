package ir.avamusic.data.remote

import ir.avamusic.core.common.Result
import ir.avamusic.core.network.ApiService
import ir.avamusic.core.network.NetworkModule
import ir.avamusic.domain.model.*
import ir.avamusic.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote data source implementations
 */

@Singleton
class RemoteAuthDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun login(username: String, password: String, remember: Boolean): Result<AuthTokens> {
        val request = NetworkModule.LoginRequest(username, password, remember)
        val response = apiService.login(request)
        return mapAuthResponse(response)
    }

    suspend fun register(request: RegisterRequest): Result<AuthTokens> {
        val networkRequest = NetworkModule.RegisterRequest(
            username = request.username,
            email = request.email,
            password1 = request.password1,
            password2 = request.password2,
            first_name = request.firstName,
            last_name = request.lastName
        )
        val response = apiService.register(networkRequest)
        return mapAuthResponse(response)
    }

    suspend fun refreshToken(refreshToken: String): Result<AuthTokens> {
        val request = NetworkModule.RefreshTokenRequest(refreshToken)
        val response = apiService.refreshToken(request)
        return mapAuthResponse(response)
    }

    suspend fun logout(): Result<Unit> {
        val response = apiService.logout()
        return mapUnitResponse(response)
    }

    suspend fun passwordReset(email: String): Result<Unit> {
        val request = NetworkModule.PasswordResetRequest(email)
        val response = apiService.passwordReset(request)
        return mapUnitResponse(response)
    }

    suspend fun passwordResetConfirm(uid: String, token: String, newPassword: String): Result<Unit> {
        val request = NetworkModule.PasswordResetConfirmRequest(uid, token, newPassword, newPassword)
        val response = apiService.passwordResetConfirm(request)
        return mapUnitResponse(response)
    }

    suspend fun passwordChange(oldPassword: String, newPassword: String): Result<Unit> {
        val request = NetworkModule.PasswordChangeRequest(oldPassword, newPassword, newPassword)
        val response = apiService.passwordChange(request)
        return mapUnitResponse(response)
    }

    suspend fun getProfile(): Result<User> {
        val response = apiService.getProfile()
        return response.fold(
            onSuccess = { mapUser(it.user) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun updateProfile(request: UpdateProfileRequest): Result<User> {
        val networkRequest = NetworkModule.UpdateProfileRequest(
            first_name = request.firstName,
            last_name = request.lastName,
            bio = request.bio,
            website = request.website,
            instagram = request.instagram,
            telegram = request.telegram,
            newsletter_opt_in = request.newsletterOptIn
        )
        val response = apiService.updateProfile(networkRequest)
        return response.fold(
            onSuccess = { mapUser(it) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun uploadAvatar(imagePath: String): Result<String> {
        // TODO: Implement multipart upload
        return Result.Error("Not implemented")
    }

    private fun mapAuthResponse(response: Result<NetworkModule.AuthResponse>): Result<AuthTokens> {
        return response.fold(
            onSuccess = {
                Result.Success(AuthTokens(
                    accessToken = it.access,
                    refreshToken = it.refresh
                ))
            },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    private fun mapUnitResponse(response: Result<Unit>): Result<Unit> {
        return response.fold(
            onSuccess = { Result.Success(Unit) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    private fun mapUser(networkUser: NetworkModule.UserProfile): User {
        return User(
            id = networkUser.id,
            username = networkUser.username,
            email = networkUser.email,
            firstName = networkUser.first_name,
            lastName = networkUser.last_name,
            role = UserRole.fromString(networkUser.role),
            avatarUrl = networkUser.avatar,
            bio = networkUser.bio,
            website = networkUser.website,
            instagram = networkUser.instagram,
            telegram = networkUser.telegram,
            newsletterOptIn = networkUser.newsletter_opt_in,
            dateJoined = networkUser.date_joined,
            isPublisher = networkUser.is_publisher
        )
    }
}

@Singleton
class RemoteSongDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getSongs(
        page: Int = 1,
        pageSize: Int = 12,
        categorySlug: String? = null,
        artistSlug: String? = null,
        query: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Song>> {
        val response = apiService.getSongs(page, pageSize, categorySlug, artistSlug, query, sort)
        return response.fold(
            onSuccess = { Result.Success(mapPaginatedResponse(it, ::mapSong)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getSong(slug: String): Result<Song> {
        val response = apiService.getSong(slug)
        return response.fold(
            onSuccess = { Result.Success(mapSong(it)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getSongStream(slug: String, quality: AudioQuality): Result<StreamResponse> {
        val qualityValue = when (quality) {
            AudioQuality.HIGH -> Constants.QUALITY_320
            AudioQuality.LOW -> Constants.QUALITY_128
            AudioQuality.PREVIEW -> Constants.QUALITY_PREVIEW
            AudioQuality.INSTRUMENTAL -> Constants.QUALITY_INSTRUMENTAL
        }
        val response = apiService.getSongStream(slug, qualityValue)
        return response.fold(
            onSuccess = { Result.Success(StreamResponse(it.stream_url, it.quality, it.expires_in)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getSongDownload(slug: String, quality: AudioQuality): Result<DownloadResponse> {
        val qualityValue = when (quality) {
            AudioQuality.HIGH -> Constants.QUALITY_320
            AudioQuality.LOW -> Constants.QUALITY_128
            AudioQuality.INSTRUMENTAL -> Constants.QUALITY_INSTRUMENTAL
            else -> Constants.QUALITY_320
        }
        val response = apiService.getSongDownload(slug, qualityValue)
        return response.fold(
            onSuccess = { Result.Success(DownloadResponse(it.download_url, it.filename, it.quality)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getSongLyrics(slug: String): Result<LyricsResponse> {
        val response = apiService.getSongLyrics(slug)
        return response.fold(
            onSuccess = { Result.Success(LyricsResponse(it.lyrics, it.has_lyrics)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getRelatedSongs(slug: String): Result<List<RelatedSong>> {
        val response = apiService.getRelatedSongs(slug)
        return response.fold(
            onSuccess = { Result.Success(it.results.map(::mapRelatedSong)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getRandomSong(excludeSlug: String? = null): Result<RandomSongResponse> {
        val response = apiService.getRandomSong(excludeSlug)
        return response.fold(
            onSuccess = { 
                if (it.ok) {
                    Result.Success(RandomSongResponse(
                        ok = true,
                        slug = it.slug,
                        title = it.title,
                        artist = it.artist,
                        stream = it.stream,
                        url = it.url,
                        detail = it.detail
                    ))
                } else {
                    Result.Error(it.detail ?: "Unknown error")
                }
            },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun likeSong(slug: String): Result<LikeResponse> {
        val response = apiService.likeSong(slug)
        return response.fold(
            onSuccess = { Result.Success(LikeResponse(it.liked, it.count, it.count_fa)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun commentSong(slug: String, request: CommentRequest): Result<CommentResponse> {
        val networkRequest = NetworkModule.CommentRequest(
            body = request.body,
            name = request.name,
            email = request.email
        )
        val response = apiService.commentSong(slug, networkRequest)
        return response.fold(
            onSuccess = { Result.Success(CommentResponse(it.ok, it.name, it.body, it.initial, it.url, it.error)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun recordPlay(slug: String, quality: AudioQuality): Result<Unit> {
        val qualityValue = when (quality) {
            AudioQuality.HIGH -> Constants.QUALITY_320
            AudioQuality.LOW -> Constants.QUALITY_128
            AudioQuality.PREVIEW -> Constants.QUALITY_PREVIEW
            AudioQuality.INSTRUMENTAL -> Constants.QUALITY_INSTRUMENTAL
        }
        val response = apiService.recordPlay(slug, qualityValue)
        return response.fold(
            onSuccess = { Result.Success(Unit) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun search(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<PaginatedResponse<Song>> {
        val response = apiService.search(query, page, pageSize, sort)
        return response.fold(
            onSuccess = { Result.Success(mapPaginatedResponse(it, ::mapSong)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    private fun <T, R> mapPaginatedResponse(
        response: NetworkModule.PaginatedResponse<T>,
        mapper: (T) -> R
    ): PaginatedResponse<R> {
        return PaginatedResponse(
            count = response.count,
            next = response.next,
            previous = response.previous,
            results = response.results.map(mapper)
        )
    }

    private fun mapSong(networkSong: NetworkModule.Song): Song {
        return Song(
            id = networkSong.id,
            title = networkSong.title,
            slug = networkSong.slug,
            primaryArtist = mapArtist(networkSong.primary_artist),
            artists = networkSong.artists.map(::mapArtist),
            coverUrl = networkSong.cover_image,
            audio320Url = networkSong.audio_320,
            audio128Url = networkSong.audio_128,
            previewUrl = networkSong.preview_audio,
            instrumentalUrl = networkSong.instrumental_audio,
            lyrics = networkSong.lyrics,
            description = networkSong.description,
            categories = networkSong.categories.map(::mapCategory),
            releaseDate = networkSong.release_date,
            duration = networkSong.duration,
            language = SongLanguage.fromString(networkSong.language),
            composer = networkSong.composer,
            lyricist = networkSong.lyricist,
            arranger = networkSong.arranger,
            videoUrl = networkSong.video_url,
            isExplicit = networkSong.is_explicit,
            isFeatured = networkSong.is_featured,
            isPublished = networkSong.is_published,
            publishedAt = networkSong.published_at,
            viewCount = networkSong.view_count,
            playCount = networkSong.play_count,
            downloadCount = networkSong.download_count,
            likeCount = networkSong.like_count,
            rightsHolder = networkSong.rights_holder,
            licenseStatus = LicenseStatus.fromString(networkSong.license_status),
            licenseReference = networkSong.license_reference,
            publicationAuthorized = networkSong.publication_authorized,
            contentRemovalRequested = networkSong.content_removal_requested,
            removalNotes = networkSong.removal_notes,
            seoTitle = networkSong.seo_title,
            seoDescription = networkSong.seo_description,
            createdAt = networkSong.created_at,
            updatedAt = networkSong.updated_at,
            artistCredits = networkSong.artist_credits.map(::mapSongArtistCredit),
            albumTracks = networkSong.album_tracks.map(::mapAlbumTrack)
        )
    }

    private fun mapArtist(networkArtist: NetworkModule.Artist): Artist {
        return Artist(
            id = networkArtist.id,
            name = networkArtist.name,
            slug = networkArtist.slug,
            profileImageUrl = networkArtist.profile_image,
            coverImageUrl = networkArtist.cover_image,
            biography = networkArtist.biography,
            description = networkArtist.description,
            city = networkArtist.city,
            country = networkArtist.country,
            activeSince = networkArtist.active_since,
            website = networkArtist.website,
            instagram = networkArtist.instagram,
            telegram = networkArtist.telegram,
            isVerified = networkArtist.is_verified,
            isFeatured = networkArtist.is_featured,
            isActive = networkArtist.is_active,
            seoTitle = networkArtist.seo_title,
            seoDescription = networkArtist.seo_description,
            createdAt = networkArtist.created_at,
            updatedAt = networkArtist.updated_at,
            songCount = networkArtist.song_count,
            albumCount = networkArtist.album_count,
            followerCount = networkArtist.follower_count
        )
    }

    private fun mapCategory(networkCategory: NetworkModule.Category): Category {
        return Category(
            id = networkCategory.id,
            name = networkCategory.name,
            slug = networkCategory.slug,
            kind = CategoryKind.fromString(networkCategory.kind),
            description = networkCategory.description,
            imageUrl = networkCategory.image,
            icon = networkCategory.icon,
            parentId = networkCategory.parent,
            order = networkCategory.order,
            isActive = networkCategory.is_active,
            isFeatured = networkCategory.is_featured,
            seoTitle = networkCategory.seo_title,
            seoDescription = networkCategory.seo_description,
            createdAt = networkCategory.created_at,
            updatedAt = networkCategory.updated_at,
            songCount = networkCategory.song_count,
            children = networkCategory.children.map(::mapCategory)
        )
    }

    private fun mapSongArtistCredit(credit: NetworkModule.SongArtistCredit): SongArtistCredit {
        return SongArtistCredit(
            id = credit.id,
            songId = credit.song,
            artist = mapArtist(credit.artist),
            role = SongArtistRole.fromString(credit.role),
            order = credit.order
        )
    }

    private fun mapAlbumTrack(track: NetworkModule.AlbumTrack): AlbumTrack {
        return AlbumTrack(
            id = track.id,
            albumId = track.album,
            song = mapSong(track.song),
            discNumber = track.disc_number,
            trackNumber = track.track_number,
            order = track.order
        )
    }

    private fun mapRelatedSong(rs: NetworkModule.RelatedSong): RelatedSong {
        return RelatedSong(
            title = rs.title,
            slug = rs.slug,
            artist = rs.artist,
            coverUrl = rs.cover_url,
            duration = rs.duration,
            url = rs.url
        )
    }
}

@Singleton
class RemoteArtistDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getArtists(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "popular"
    ): Result<PaginatedResponse<Artist>> {
        val response = apiService.getArtists(page, pageSize, sort)
        return response.fold(
            onSuccess = { Result.Success(mapPaginatedResponse(it) { mapArtist(it) }) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getArtist(slug: String): Result<Artist> {
        val response = apiService.getArtist(slug)
        return response.fold(
            onSuccess = { Result.Success(mapArtist(it)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getArtistSongs(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Song>> {
        val response = apiService.getArtistSongs(slug, page, pageSize)
        return response.fold(
            onSuccess = { Result.Success(mapPaginatedResponse(it) { mapSong(it) }) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getArtistAlbums(
        slug: String,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<PaginatedResponse<Album>> {
        val response = apiService.getArtistAlbums(slug, page, pageSize)
        return response.fold(
            onSuccess = { Result.Success(mapPaginatedResponse(it) { mapAlbum(it) }) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun followArtist(slug: String): Result<FollowResponse> {
        val response = apiService.followArtist(slug)
        return response.fold(
            onSuccess = { Result.Success(FollowResponse(it.following, it.follower_count)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getFollowedArtists(): Result<List<Artist>> {
        val response = apiService.getFollowedArtists()
        return response.fold(
            onSuccess = { Result.Success(it.map(::mapArtist)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun searchArtists(query: String, limit: Int): Result<List<Artist>> {
        // Use getArtists with search
        val response = apiService.getArtists(1, limit, "name")
        return response.fold(
            onSuccess = { Result.Success(it.results.filter { it.name.contains(query, ignoreCase = true) }.map(::mapArtist)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getArtistsByLetter(letter: String): Result<List<Artist>> {
        // This would need a specific API endpoint
        return Result.Error("Not implemented")
    }

    private fun <T, R> mapPaginatedResponse(
        response: NetworkModule.PaginatedResponse<T>,
        mapper: (T) -> R
    ): PaginatedResponse<R> {
        return PaginatedResponse(
            count = response.count,
            next = response.next,
            previous = response.previous,
            results = response.results.map(mapper)
        )
    }

    private fun mapArtist(networkArtist: NetworkModule.Artist): Artist {
        return Artist(
            id = networkArtist.id,
            name = networkArtist.name,
            slug = networkArtist.slug,
            profileImageUrl = networkArtist.profile_image,
            coverImageUrl = networkArtist.cover_image,
            biography = networkArtist.biography,
            description = networkArtist.description,
            city = networkArtist.city,
            country = networkArtist.country,
            activeSince = networkArtist.active_since,
            website = networkArtist.website,
            instagram = networkArtist.instagram,
            telegram = networkArtist.telegram,
            isVerified = networkArtist.is_verified,
            isFeatured = networkArtist.is_featured,
            isActive = networkArtist.is_active,
            seoTitle = networkArtist.seo_title,
            seoDescription = networkArtist.seo_description,
            createdAt = networkArtist.created_at,
            updatedAt = networkArtist.updated_at,
            songCount = networkArtist.song_count,
            albumCount = networkArtist.album_count,
            followerCount = networkArtist.follower_count
        )
    }

    private fun mapSong(networkSong: NetworkModule.Song): Song {
        return RemoteSongDataSource(apiService).mapSong(networkSong)
    }

    private fun mapAlbum(networkAlbum: NetworkModule.Album): Album {
        return Album(
            id = networkAlbum.id,
            title = networkAlbum.title,
            slug = networkAlbum.slug,
            coverUrl = networkAlbum.cover,
            artists = networkAlbum.artists.map(::mapArtist),
            description = networkAlbum.description,
            releaseDate = networkAlbum.release_date,
            albumType = AlbumType.fromString(networkAlbum.album_type),
            label = networkAlbum.label,
            isPublished = networkAlbum.is_published,
            isFeatured = networkAlbum.is_featured,
            publishedAt = networkAlbum.published_at,
            seoTitle = networkAlbum.seo_title,
            seoDescription = networkAlbum.seo_description,
            createdAt = networkAlbum.created_at,
            updatedAt = networkAlbum.updated_at,
            tracks = networkAlbum.tracks.map { track ->
                AlbumTrack(
                    id = track.id,
                    albumId = track.album,
                    song = mapSong(track.song),
                    discNumber = track.disc_number,
                    trackNumber = track.track_number,
                    order = track.order
                )
            }
        )
    }
}

@Singleton
class RemoteAlbumDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getAlbums(
        page: Int = 1,
        pageSize: Int = 12,
        type: String? = null,
        sort: String = "newest"
    ): Result<PaginatedResponse<Album>> {
        val response = apiService.getAlbums(page, pageSize, type, sort)
        return response.fold(
            onSuccess = { Result.Success(mapPaginatedResponse(it) { mapAlbum(it) }) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getAlbum(slug: String): Result<Album> {
        val response = apiService.getAlbum(slug)
        return response.fold(
            onSuccess = { Result.Success(mapAlbum(it)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun recordAlbumPlay(slug: String): Result<Unit> {
        val response = apiService.recordAlbumPlay(slug)
        return response.fold(
            onSuccess = { Result.Success(Unit) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getAlbumsByArtist(artistSlug: String): Result<List<Album>> {
        // This would need a specific API endpoint
        return Result.Error("Not implemented")
    }

    private fun <T, R> mapPaginatedResponse(
        response: NetworkModule.PaginatedResponse<T>,
        mapper: (T) -> R
    ): PaginatedResponse<R> {
        return PaginatedResponse(
            count = response.count,
            next = response.next,
            previous = response.previous,
            results = response.results.map(mapper)
        )
    }

    private fun mapAlbum(networkAlbum: NetworkModule.Album): Album {
        return Album(
            id = networkAlbum.id,
            title = networkAlbum.title,
            slug = networkAlbum.slug,
            coverUrl = networkAlbum.cover,
            artists = networkAlbum.artists.map { artist ->
                Artist(
                    id = artist.id,
                    name = artist.name,
                    slug = artist.slug,
                    profileImageUrl = artist.profile_image,
                    coverImageUrl = artist.cover_image,
                    biography = artist.biography,
                    description = artist.description,
                    city = artist.city,
                    country = artist.country,
                    activeSince = artist.active_since,
                    website = artist.website,
                    instagram = artist.instagram,
                    telegram = artist.telegram,
                    isVerified = artist.is_verified,
                    isFeatured = artist.is_featured,
                    isActive = artist.is_active,
                    seoTitle = artist.seo_title,
                    seoDescription = artist.seo_description,
                    createdAt = artist.created_at,
                    updatedAt = artist.updated_at,
                    songCount = artist.song_count,
                    albumCount = artist.album_count,
                    followerCount = artist.follower_count
                )
            },
            description = networkAlbum.description,
            releaseDate = networkAlbum.release_date,
            albumType = AlbumType.fromString(networkAlbum.album_type),
            label = networkAlbum.label,
            isPublished = networkAlbum.is_published,
            isFeatured = networkAlbum.is_featured,
            publishedAt = networkAlbum.published_at,
            seoTitle = networkAlbum.seo_title,
            seoDescription = networkAlbum.seo_description,
            createdAt = networkAlbum.created_at,
            updatedAt = networkAlbum.updated_at,
            tracks = networkAlbum.tracks.map { track ->
                AlbumTrack(
                    id = track.id,
                    albumId = track.album,
                    song = RemoteSongDataSource(apiService).mapSong(track.song),
                    discNumber = track.disc_number,
                    trackNumber = track.track_number,
                    order = track.order
                )
            }
        )
    }
}

@Singleton
class RemoteCategoryDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getCategories(kind: String? = null): Result<List<Category>> {
        val response = apiService.getCategories(kind)
        return response.fold(
            onSuccess = { Result.Success(it.map(::mapCategory)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getCategory(slug: String): Result<CategoryDetailResponse> {
        val response = apiService.getCategory(slug)
        return response.fold(
            onSuccess = { 
                Result.Success(CategoryDetailResponse(
                    category = mapCategory(it.category),
                    songs = mapPaginatedResponse(it.songs) { mapSong(it) },
                    children = it.children.map(::mapCategory),
                    currentSort = it.current_sort
                ))
            },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getRootCategories(): Result<List<Category>> {
        val response = apiService.getCategories()
        return response.fold(
            onSuccess = { Result.Success(it.filter { it.parent == null }.map(::mapCategory)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getChildren(parentId: Int): Result<List<Category>> {
        val response = apiService.getCategories()
        return response.fold(
            onSuccess = { Result.Success(it.filter { it.parent == parentId }.map(::mapCategory)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getFeaturedCategories(): Result<List<Category>> {
        val response = apiService.getCategories()
        return response.fold(
            onSuccess = { Result.Success(it.filter { it.is_featured }.map(::mapCategory)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun searchCategories(query: String): Result<List<Category>> {
        val response = apiService.getCategories()
        return response.fold(
            onSuccess = { Result.Success(it.filter { it.name.contains(query, ignoreCase = true) }.map(::mapCategory)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    private fun <T, R> mapPaginatedResponse(
        response: NetworkModule.PaginatedResponse<T>,
        mapper: (T) -> R
    ): PaginatedResponse<R> {
        return PaginatedResponse(
            count = response.count,
            next = response.next,
            previous = response.previous,
            results = response.results.map(mapper)
        )
    }

    private fun mapCategory(networkCategory: NetworkModule.Category): Category {
        return Category(
            id = networkCategory.id,
            name = networkCategory.name,
            slug = networkCategory.slug,
            kind = CategoryKind.fromString(networkCategory.kind),
            description = networkCategory.description,
            imageUrl = networkCategory.image,
            icon = networkCategory.icon,
            parentId = networkCategory.parent,
            order = networkCategory.order,
            isActive = networkCategory.is_active,
            isFeatured = networkCategory.is_featured,
            seoTitle = networkCategory.seo_title,
            seoDescription = networkCategory.seo_description,
            createdAt = networkCategory.created_at,
            updatedAt = networkCategory.updated_at,
            songCount = networkCategory.song_count,
            children = networkCategory.children.map(::mapCategory)
        )
    }

    private fun mapSong(networkSong: NetworkModule.Song): Song {
        return RemoteSongDataSource(apiService).mapSong(networkSong)
    }
}

@Singleton
class RemotePlaylistDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getPlaylists(
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "newest"
    ): Result<PaginatedResponse<Playlist>> {
        val response = apiService.getPlaylists(page, pageSize, sort)
        return response.fold(
            onSuccess = { Result.Success(mapPaginatedResponse(it) { mapPlaylist(it) }) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getPlaylist(slug: String): Result<Playlist> {
        val response = apiService.getPlaylist(slug)
        return response.fold(
            onSuccess = { Result.Success(mapPlaylist(it)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun recordPlaylistPlay(slug: String): Result<Unit> {
        val response = apiService.recordPlaylistPlay(slug)
        return response.fold(
            onSuccess = { Result.Success(Unit) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getUserPlaylists(userId: Int): Result<List<Playlist>> {
        // This would need a specific API endpoint
        return Result.Error("Not implemented")
    }

    suspend fun getFeaturedPlaylists(): Result<List<Playlist>> {
        val response = apiService.getPlaylists(1, 10, "featured")
        return response.fold(
            onSuccess = { Result.Success(it.results.filter { it.is_featured }.map(::mapPlaylist)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    private fun <T, R> mapPaginatedResponse(
        response: NetworkModule.PaginatedResponse<T>,
        mapper: (T) -> R
    ): PaginatedResponse<R> {
        return PaginatedResponse(
            count = response.count,
            next = response.next,
            previous = response.previous,
            results = response.results.map(mapper)
        )
    }

    private fun mapPlaylist(networkPlaylist: NetworkModule.Playlist): Playlist {
        return Playlist(
            id = networkPlaylist.id,
            name = networkPlaylist.name,
            slug = networkPlaylist.slug,
            coverUrl = networkPlaylist.cover,
            description = networkPlaylist.description,
            songs = networkPlaylist.songs.map { RemoteSongDataSource(apiService).mapSong(it) },
            owner = networkPlaylist.owner?.let { RemoteAuthDataSource(apiService).mapUser(it) },
            isPublic = networkPlaylist.is_public,
            isFeatured = networkPlaylist.is_featured,
            seoTitle = networkPlaylist.seo_title,
            seoDescription = networkPlaylist.seo_description,
            createdAt = networkPlaylist.created_at,
            updatedAt = networkPlaylist.updated_at,
            items = networkPlaylist.items.map { item ->
                PlaylistItem(
                    id = item.id,
                    playlistId = item.playlist,
                    song = RemoteSongDataSource(apiService).mapSong(item.song),
                    order = item.order,
                    addedAt = item.added_at
                )
            }
        )
    }
}

@Singleton
class RemoteHomeDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getHomeData(): Result<HomeResponse> {
        val response = apiService.getHomeData()
        return response.fold(
            onSuccess = { Result.Success(mapHomeResponse(it)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    private fun mapHomeResponse(response: NetworkModule.HomeResponse): HomeResponse {
        return HomeResponse(
            homeSections = response.home_sections.map { section ->
                HomeSection(
                    id = section.id,
                    type = HomeSectionType.fromString(section.section_type),
                    title = section.title,
                    subtitle = section.subtitle,
                    linkLabel = section.link_label,
                    linkUrl = section.link_url,
                    limit = section.limit,
                    order = section.order,
                    items = emptyList() // Would need specific mapping based on section type
                )
            },
            heroBanner = response.hero_banner?.let { mapBanner(it) },
            featuredSong = response.featured_song?.let { RemoteSongDataSource(apiService).mapSong(it) },
            latestSongs = response.latest_songs.map { RemoteSongDataSource(apiService).mapSong(it) },
            popularSongs = response.popular_songs.map { RemoteSongDataSource(apiService).mapSong(it) },
            sidebarCategories = response.sidebar_categories.map { RemoteCategoryDataSource(apiService).mapCategory(it) },
            sidebarArtists = response.sidebar_artists.map { RemoteArtistDataSource(apiService).mapArtist(it) },
            latestAlbums = response.latest_albums.map { RemoteAlbumDataSource(apiService).mapAlbum(it) },
            featuredPlaylists = response.featured_playlists.map { RemotePlaylistDataSource(apiService).mapPlaylist(it) }
        )
    }

    private fun mapBanner(banner: NetworkModule.Banner): Banner {
        return Banner(
            id = banner.id,
            title = banner.title,
            description = banner.description,
            imageUrl = banner.image,
            linkUrl = banner.link_url,
            placement = BannerPlacement.fromString(banner.placement),
            isActive = banner.is_active,
            startDate = banner.start_date,
            endDate = banner.end_date
        )
    }
}

@Singleton
class RemoteSearchDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun search(
        query: String,
        page: Int = 1,
        pageSize: Int = 12,
        sort: String = "relevance"
    ): Result<SearchResponse> {
        val songResponse = apiService.search(query, page, pageSize, sort)
        val categoryResponse = apiService.getCategories()
        val artistResponse = apiService.getArtists(1, 10, "name")
        
        return songResponse.fold(
            onSuccess = { songs ->
                categoryResponse.fold(
                    onSuccess = { categories ->
                        artistResponse.fold(
                            onSuccess = { artists ->
                                Result.Success(SearchResponse(
                                    query = query,
                                    results = mapPaginatedResponse(songs) { RemoteSongDataSource(apiService).mapSong(it) },
                                    categories = categories.map { RemoteCategoryDataSource(apiService).mapCategory(it) },
                                    artists = artists.map { RemoteArtistDataSource(apiService).mapArtist(it) },
                                    totalResults = songs.count
                                ))
                            },
                            onError = { Result.Error(it.message, it.code, it.throwable) },
                            onLoading = { Result.Loading }
                        )
                    },
                    onError = { Result.Error(it.message, it.code, it.throwable) },
                    onLoading = { Result.Loading }
                )
            },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getSuggestions(query: String): Result<List<String>> {
        // This would need a specific API endpoint
        return Result.Error("Not implemented")
    }

    private fun <T, R> mapPaginatedResponse(
        response: NetworkModule.PaginatedResponse<T>,
        mapper: (T) -> R
    ): PaginatedResponse<R> {
        return PaginatedResponse(
            count = response.count,
            next = response.next,
            previous = response.previous,
            results = response.results.map(mapper)
        )
    }
}

@Singleton
class RemoteSubmissionDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun createSubmission(request: SubmissionRequest): Result<SubmissionResponse> {
        val networkRequest = NetworkModule.SubmissionRequest(
            artist_name = request.artistName,
            featured_artists = request.featuredArtists,
            title = request.title,
            genre = request.genreId,
            cover_image = request.coverImagePath,
            audio_320 = request.audio320Path,
            audio_128 = request.audio128Path,
            lyrics = request.lyrics,
            description = request.description,
            contact_name = request.contactName,
            contact_email = request.contactEmail,
            contact_phone = request.contactPhone,
            demo_url = request.demoUrl,
            rights_holder = request.rightsHolder,
            license_status = request.licenseStatus.value,
            license_reference = request.licenseReference,
            permission_document = request.permissionDocumentPath,
            is_original = request.isOriginal,
            terms_accepted = request.termsAccepted
        )
        val response = apiService.createSubmission(networkRequest)
        return response.fold(
            onSuccess = { Result.Success(SubmissionResponse(it.token, it.status_url)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getSubmissionStatus(token: String): Result<MusicSubmission> {
        val response = apiService.getSubmissionStatus(token)
        return response.fold(
            onSuccess = { Result.Success(mapSubmission(it.submission)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getUserSubmissions(): Result<List<MusicSubmission>> {
        // This would need a specific API endpoint
        return Result.Error("Not implemented")
    }

    private fun mapSubmission(submission: NetworkModule.MusicSubmission): MusicSubmission {
        return MusicSubmission(
            id = submission.id,
            token = submission.token,
            artistName = submission.artist_name,
            featuredArtists = submission.featured_artists,
            title = submission.title,
            genre = submission.genre?.let { RemoteCategoryDataSource(apiService).mapCategory(it) },
            coverImageUrl = submission.cover_image,
            audio320Url = submission.audio_320,
            audio128Url = submission.audio_128,
            lyrics = submission.lyrics,
            description = submission.description,
            contactName = submission.contact_name,
            contactEmail = submission.contact_email,
            contactPhone = submission.contact_phone,
            demoUrl = submission.demo_url,
            rightsHolder = submission.rights_holder,
            licenseStatus = LicenseStatus.fromString(submission.license_status),
            licenseReference = submission.license_reference,
            permissionDocumentUrl = submission.permission_document,
            isOriginal = submission.is_original,
            termsAccepted = submission.terms_accepted,
            status = SubmissionStatus.fromString(submission.status),
            reviewNotes = submission.review_notes,
            reviewedBy = submission.reviewed_by?.let { RemoteAuthDataSource(apiService).mapUser(it) },
            reviewedAt = submission.reviewed_at,
            createdSong = submission.created_song?.let { RemoteSongDataSource(apiService).mapSong(it) },
            createdAt = submission.created_at,
            updatedAt = submission.updated_at
        )
    }
}

@Singleton
class RemoteStaticPageDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getPage(slug: String): Result<StaticPage> {
        val response = apiService.getStaticPage(slug)
        return response.fold(
            onSuccess = { Result.Success(mapStaticPage(it)) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }

    suspend fun getAboutPage(): Result<StaticPage> {
        return getPage("about")
    }

    suspend fun getContactPage(): Result<StaticPage> {
        return getPage("contact")
    }

    private fun mapStaticPage(page: NetworkModule.StaticPage): StaticPage {
        return StaticPage(
            id = page.id,
            title = page.title,
            slug = page.slug,
            content = page.content,
            isPublished = page.is_published,
            seoTitle = page.seo_title,
            seoDescription = page.seo_description,
            createdAt = page.created_at,
            updatedAt = page.updated_at
        )
    }
}

@Singleton
class RemoteContactDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun sendContact(request: ContactRequest): Result<Unit> {
        val networkRequest = NetworkModule.ContactRequest(
            name = request.name,
            email = request.email,
            subject = request.subject,
            message = request.message
        )
        val response = apiService.sendContact(networkRequest)
        return response.fold(
            onSuccess = { Result.Success(Unit) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }
}

@Singleton
class RemoteNewsletterDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun subscribe(request: NewsletterRequest): Result<Unit> {
        val networkRequest = NetworkModule.NewsletterRequest(
            email = request.email,
            name = request.name
        )
        val response = apiService.subscribeNewsletter(networkRequest)
        return response.fold(
            onSuccess = { Result.Success(Unit) },
            onError = { Result.Error(it.message, it.code, it.throwable) },
            onLoading = { Result.Loading }
        )
    }
}