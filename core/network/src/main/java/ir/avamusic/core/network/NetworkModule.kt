package ir.avamusic.core.network

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.squareup.okhttp3.Cache
import com.squareup.okhttp3.Interceptor
import com.squareup.okhttp3.OkHttpClient
import com.squareup.okhttp3.Request
import com.squareup.okhttp3.Response
import com.squareup.okhttp3.logging.HttpLoggingInterceptor
import com.squareup.retrofit2.Retrofit
import com.squareup.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.squareup.retrofit2.converter.kotlinx.serialization.KotlinxSerializationConverterFactory
import kotlinx.serialization.json.Json
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.avamusic.core.common.Constants

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            isLenient = true
            allowStructuredMapKeys = true
            coerceInputValues = true
            useArrayPolymorphism = true
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        authInterceptor: AuthInterceptor,
        json: Json
    ): OkHttpClient {
        val cacheSize = 10 * 1024 * 1024L // 10 MB
        val cache = Cache(context.cacheDir, cacheSize)

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .cache(cache)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .addNetworkInterceptor(CacheInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(KotlinxSerializationConverterFactory(json))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}

/**
 * Auth interceptor to add Bearer token
 */
class AuthInterceptor @Inject constructor(
    private val tokenProvider: TokenProvider
) : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = tokenProvider.getAccessToken()

        return if (token != null && token.isNotBlank()) {
            val authenticatedRequest = request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
            chain.proceed(authenticatedRequest)
        } else {
            chain.proceed(request)
        }
    }
}

/**
 * Cache interceptor for offline support
 */
class CacheInterceptor : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        // Cache successful responses for 5 minutes
        return if (response.isSuccessful) {
            response.newBuilder()
                .header("Cache-Control", "public, max-age=300")
                .build()
        } else {
            response
        }
    }
}

/**
 * Token provider interface
 */
interface TokenProvider {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun saveTokens(accessToken: String, refreshToken: String)
    fun clearTokens()
}

/**
 * Token provider implementation using DataStore
 */
class DataStoreTokenProvider @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) : TokenProvider {

    override suspend fun getAccessToken(): String? = preferencesRepository.getString(Constants.PREF_USER_TOKEN)

    override suspend fun getRefreshToken(): String? = preferencesRepository.getString(Constants.PREF_USER_REFRESH_TOKEN)

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        preferencesRepository.putString(Constants.PREF_USER_TOKEN, accessToken)
        preferencesRepository.putString(Constants.PREF_USER_REFRESH_TOKEN, refreshToken)
    }

    override suspend fun clearTokens() {
        preferencesRepository.remove(Constants.PREF_USER_TOKEN)
        preferencesRepository.remove(Constants.PREF_USER_REFRESH_TOKEN)
    }
}

/**
 * Preferences repository interface
 */
interface PreferencesRepository {
    suspend fun getString(key: String): String?
    suspend fun putString(key: String, value: String)
    suspend fun remove(key: String)
    suspend fun getBoolean(key: String, default: Boolean): Boolean
    suspend fun putBoolean(key: String, value: Boolean)
    suspend fun getInt(key: String, default: Int): Int
    suspend fun putInt(key: String, value: Int)
    suspend fun getLong(key: String, default: Long): Long
    suspend fun putLong(key: String, value: Long)
}

/**
 * API Service interface
 */
interface ApiService {
    // Auth
    @retrofit2.http.POST("auth/login/")
    suspend fun login(@retrofit2.http.Body request: LoginRequest): Result<AuthResponse>

    @retrofit2.http.POST("auth/register/")
    suspend fun register(@retrofit2.http.Body request: RegisterRequest): Result<AuthResponse>

    @retrofit2.http.POST("auth/refresh/")
    suspend fun refreshToken(@retrofit2.http.Body request: RefreshTokenRequest): Result<AuthResponse>

    @retrofit2.http.POST("auth/logout/")
    suspend fun logout(): Result<Unit>

    @retrofit2.http.POST("auth/password/reset/")
    suspend fun passwordReset(@retrofit2.http.Body request: PasswordResetRequest): Result<Unit>

    @retrofit2.http.POST("auth/password/reset/confirm/")
    suspend fun passwordResetConfirm(@retrofit2.http.Body request: PasswordResetConfirmRequest): Result<Unit>

    @retrofit2.http.POST("auth/password/change/")
    suspend fun passwordChange(@retrofit2.http.Body request: PasswordChangeRequest): Result<Unit>

    // User profile
    @retrofit2.http.GET("users/profile/")
    suspend fun getProfile(): Result<UserProfile>

    @retrofit2.http.PATCH("users/profile/")
    suspend fun updateProfile(@retrofit2.http.Body request: UpdateProfileRequest): Result<UserProfile>

    @retrofit2.http.POST("users/profile/picture/")
    suspend fun uploadAvatar(@retrofit2.http.Part file: retrofit2.http.MultipartBody.Part): Result<AvatarUploadResponse>

    // Songs
    @retrofit2.http.GET("songs/")
    suspend fun getSongs(
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE,
        @retrofit2.http.Query("category") category: String? = null,
        @retrofit2.http.Query("artist") artist: String? = null,
        @retrofit2.http.Query("q") query: String? = null,
        @retrofit2.http.Query("sort") sort: String? = null
    ): Result<PaginatedResponse<Song>>

    @retrofit2.http.GET("songs/{slug}/")
    suspend fun getSong(@retrofit2.http.Path("slug") slug: String): Result<Song>

    @retrofit2.http.GET("songs/{slug}/stream/")
    suspend fun getSongStream(
        @retrofit2.http.Path("slug") slug: String,
        @retrofit2.http.Query("quality") quality: String = Constants.QUALITY_320
    ): Result<StreamResponse>

    @retrofit2.http.GET("songs/{slug}/download/{quality}/")
    suspend fun getSongDownload(
        @retrofit2.http.Path("slug") slug: String,
        @retrofit2.http.Path("quality") quality: String
    ): Result<DownloadResponse>

    @retrofit2.http.GET("songs/{slug}/lyrics/")
    suspend fun getSongLyrics(@retrofit2.http.Path("slug") slug: String): Result<LyricsResponse>

    @retrofit2.http.POST("songs/{slug}/like/")
    suspend fun likeSong(@retrofit2.http.Path("slug") slug: String): Result<LikeResponse>

    @retrofit2.http.POST("songs/{slug}/comment/")
    suspend fun commentSong(
        @retrofit2.http.Path("slug") slug: String,
        @retrofit2.http.Body request: CommentRequest
    ): Result<CommentResponse>

    @retrofit2.http.GET("songs/api/related/{slug}/")
    suspend fun getRelatedSongs(@retrofit2.http.Path("slug") slug: String): Result<RelatedSongsResponse>

    @retrofit2.http.GET("songs/api/random/")
    suspend fun getRandomSong(@retrofit2.http.Query("exclude") exclude: String? = null): Result<RandomSongResponse>

    @retrofit2.http.POST("songs/{slug}/play/")
    suspend fun recordPlay(
        @retrofit2.http.Path("slug") slug: String,
        @retrofit2.http.Query("quality") quality: String = Constants.QUALITY_320
    ): Result<Unit>

    // Artists
    @retrofit2.http.GET("artists/")
    suspend fun getArtists(
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE,
        @retrofit2.http.Query("sort") sort: String? = null
    ): Result<PaginatedResponse<Artist>>

    @retrofit2.http.GET("artists/{slug}/")
    suspend fun getArtist(@retrofit2.http.Path("slug") slug: String): Result<Artist>

    @retrofit2.http.GET("artists/{slug}/songs/")
    suspend fun getArtistSongs(
        @retrofit2.http.Path("slug") slug: String,
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE
    ): Result<PaginatedResponse<Song>>

    @retrofit2.http.GET("artists/{slug}/albums/")
    suspend fun getArtistAlbums(
        @retrofit2.http.Path("slug") slug: String,
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE
    ): Result<PaginatedResponse<Album>>

    @retrofit2.http.POST("artists/{slug}/follow/")
    suspend fun followArtist(@retrofit2.http.Path("slug") slug: String): Result<FollowResponse>

    // Albums
    @retrofit2.http.GET("albums/")
    suspend fun getAlbums(
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE,
        @retrofit2.http.Query("type") type: String? = null,
        @retrofit2.http.Query("sort") sort: String? = null
    ): Result<PaginatedResponse<Album>>

    @retrofit2.http.GET("albums/{slug}/")
    suspend fun getAlbum(@retrofit2.http.Path("slug") slug: String): Result<Album>

    @retrofit2.http.POST("albums/{slug}/play/")
    suspend fun recordAlbumPlay(@retrofit2.http.Path("slug") slug: String): Result<Unit>

    // Categories
    @retrofit2.http.GET("categories/")
    suspend fun getCategories(
        @retrofit2.http.Query("kind") kind: String? = null
    ): Result<List<Category>>

    @retrofit2.http.GET("categories/{slug}/")
    suspend fun getCategory(
        @retrofit2.http.Path("slug") slug: String,
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE,
        @retrofit2.http.Query("sort") sort: String? = null
    ): Result<CategoryDetailResponse>

    // Playlists
    @retrofit2.http.GET("playlists/")
    suspend fun getPlaylists(
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE,
        @retrofit2.http.Query("sort") sort: String? = null
    ): Result<PaginatedResponse<Playlist>>

    @retrofit2.http.GET("playlists/{slug}/")
    suspend fun getPlaylist(@retrofit2.http.Path("slug") slug: String): Result<Playlist>

    @retrofit2.http.POST("playlists/{slug}/play/")
    suspend fun recordPlaylistPlay(@retrofit2.http.Path("slug") slug: String): Result<Unit>

    // Search
    @retrofit2.http.GET("search/")
    suspend fun search(
        @retrofit2.http.Query("q") query: String,
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE,
        @retrofit2.http.Query("sort") sort: String? = null
    ): Result<PaginatedResponse<Song>>

    // User favorites/history
    @retrofit2.http.GET("users/favorites/")
    suspend fun getFavorites(
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE
    ): Result<PaginatedResponse<Song>>

    @retrofit2.http.GET("users/history/")
    suspend fun getHistory(
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("page_size") pageSize: Int = Constants.DEFAULT_PAGE_SIZE
    ): Result<HistoryResponse>

    @retrofit2.http.GET("users/followed-artists/")
    suspend fun getFollowedArtists(): Result<List<Artist>>

    // Submissions
    @retrofit2.http.POST("submissions/")
    suspend fun createSubmission(@retrofit2.http.Body request: SubmissionRequest): Result<SubmissionResponse>

    @retrofit2.http.GET("submissions/status/{token}/")
    suspend fun getSubmissionStatus(@retrofit2.http.Path("token") token: String): Result<SubmissionStatusResponse>

    // Home sections
    @retrofit2.http.GET("home/")
    suspend fun getHomeData(): Result<HomeResponse>

    // Static pages
    @retrofit2.http.GET("pages/{slug}/")
    suspend fun getStaticPage(@retrofit2.http.Path("slug") slug: String): Result<StaticPage>

    // Contact
    @retrofit2.http.POST("contact/")
    suspend fun sendContact(@retrofit2.http.Body request: ContactRequest): Result<Unit>

    // Newsletter
    @retrofit2.http.POST("newsletter/subscribe/")
    suspend fun subscribeNewsletter(@retrofit2.http.Body request: NewsletterRequest): Result<Unit>
}

// Request/Response data classes
@kotlinx.serialization.Serializable
data class LoginRequest(
    val username: String,
    val password: String,
    val remember: Boolean = false
)

@kotlinx.serialization.Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password1: String,
    val password2: String,
    val first_name: String = "",
    val last_name: String = ""
)

@kotlinx.serialization.Serializable
data class RefreshTokenRequest(
    val refresh: String
)

@kotlinx.serialization.Serializable
data class PasswordResetRequest(
    val email: String
)

@kotlinx.serialization.Serializable
data class PasswordResetConfirmRequest(
    val uid: String,
    val token: String,
    val new_password1: String,
    val new_password2: String
)

@kotlinx.serialization.Serializable
data class PasswordChangeRequest(
    val old_password: String,
    val new_password1: String,
    val new_password2: String
)

@kotlinx.serialization.Serializable
data class AuthResponse(
    val access: String,
    val refresh: String,
    val user: UserProfile
)

@kotlinx.serialization.Serializable
data class UserProfile(
    val id: Int,
    val username: String,
    val email: String,
    val first_name: String,
    val last_name: String,
    val role: String,
    val avatar: String?,
    val bio: String?,
    val website: String?,
    val instagram: String?,
    val telegram: String?,
    val newsletter_opt_in: Boolean,
    val date_joined: String,
    val is_publisher: Boolean
) {
    val displayName: String
        get() = if (first_name.isNotBlank() || last_name.isNotBlank()) "$first_name $last_name".trim() else username
}

@kotlinx.serialization.Serializable
data class UpdateProfileRequest(
    val first_name: String? = null,
    val last_name: String? = null,
    val bio: String? = null,
    val website: String? = null,
    val instagram: String? = null,
    val telegram: String? = null,
    val newsletter_opt_in: Boolean? = null
)

@kotlinx.serialization.Serializable
data class AvatarUploadResponse(
    val url: String
)

@kotlinx.serialization.Serializable
data class PaginatedResponse<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)

@kotlinx.serialization.Serializable
data class Song(
    val id: Int,
    val title: String,
    val slug: String,
    val primary_artist: Artist,
    val artists: List<Artist>,
    val cover_image: String?,
    val audio_320: String?,
    val audio_128: String?,
    val preview_audio: String?,
    val instrumental_audio: String?,
    val lyrics: String?,
    val description: String?,
    val categories: List<Category>,
    val release_date: String?,
    val duration: Int,
    val language: String,
    val composer: String?,
    val lyricist: String?,
    val arranger: String?,
    val video_url: String?,
    val is_explicit: Boolean,
    val is_featured: Boolean,
    val is_published: Boolean,
    val published_at: String?,
    val view_count: Int,
    val play_count: Int,
    val download_count: Int,
    val like_count: Int,
    val rights_holder: String?,
    val license_status: String,
    val license_reference: String?,
    val publication_authorized: Boolean,
    val content_removal_requested: Boolean,
    val removal_notes: String?,
    val seo_title: String?,
    val seo_description: String?,
    val created_at: String,
    val updated_at: String,
    val artist_credits: List<SongArtistCredit> = emptyList(),
    val album_tracks: List<AlbumTrack> = emptyList()
) {
    val isPlayable: Boolean
        get() = preview_audio != null || audio_320 != null || audio_128 != null

    val bestAudioUrl: String?
        get() = preview_audio ?: audio_320 ?: audio_128

    val streamFieldName: String
        get() = when {
            preview_audio != null -> Constants.QUALITY_PREVIEW
            audio_320 != null -> Constants.QUALITY_320
            else -> Constants.QUALITY_128
        }

    val has320: Boolean
        get() = audio_320 != null

    val has128: Boolean
        get() = audio_128 != null

    val featuredArtists: List<Artist>
        get() = artist_credits.filter { it.role != "primary" }.map { it.artist }

    val allArtistNames: String
        get() = (listOf(primary_artist.name) + featuredArtists.map { it.name }.filter { it != primary_artist.name })
            .joinToString("، ")

    val shortDescription: String
        get() = description?.take(150) ?: seo_description?.take(150) ?: ""

    val tagLabel: String
        get() = if (is_featured) "ویژه" else categories.firstOrNull()?.name ?: "آهنگ جدید"

    val publishedYear: Int?
        get() = release_date?.substringBefore("-")?.toIntOrNull()
}

@kotlinx.serialization.Serializable
data class SongArtistCredit(
    val id: Int,
    val song: Int,
    val artist: Artist,
    val role: String,
    val order: Int
)

@kotlinx.serialization.Serializable
data class AlbumTrack(
    val id: Int,
    val album: Int,
    val song: Song,
    val disc_number: Int,
    val track_number: Int,
    val order: Int
)

@kotlinx.serialization.Serializable
data class Artist(
    val id: Int,
    val name: String,
    val slug: String,
    val profile_image: String?,
    val cover_image: String?,
    val biography: String?,
    val description: String?,
    val city: String?,
    val country: String?,
    val active_since: String?,
    val website: String?,
    val instagram: String?,
    val telegram: String?,
    val is_verified: Boolean,
    val is_featured: Boolean,
    val is_active: Boolean,
    val seo_title: String?,
    val seo_description: String?,
    val created_at: String,
    val updated_at: String,
    val song_count: Int = 0,
    val album_count: Int = 0,
    val follower_count: Int = 0
) {
    val displayName: String = name
}

@kotlinx.serialization.Serializable
data class Album(
    val id: Int,
    val title: String,
    val slug: String,
    val cover: String?,
    val artists: List<Artist>,
    val description: String?,
    val release_date: String?,
    val album_type: String,
    val label: String?,
    val is_published: Boolean,
    val is_featured: Boolean,
    val published_at: String?,
    val seo_title: String?,
    val seo_description: String?,
    val created_at: String,
    val updated_at: String,
    val tracks: List<AlbumTrack> = emptyList()
) {
    val primaryArtist: Artist? = artists.firstOrNull()
    val year: Int? = release_date?.substringBefore("-")?.toIntOrNull()
    val trackTotal: Int = tracks.size
    val totalDuration: Long = tracks.sumOf { it.song.duration.toLong() }
}

@kotlinx.serialization.Serializable
data class Category(
    val id: Int,
    val name: String,
    val slug: String,
    val kind: String,
    val description: String?,
    val image: String?,
    val icon: String?,
    val parent: Int?,
    val order: Int,
    val is_active: Boolean,
    val is_featured: Boolean,
    val seo_title: String?,
    val seo_description: String?,
    val created_at: String,
    val updated_at: String,
    val song_count: Int = 0,
    val children: List<Category> = emptyList()
)

@kotlinx.serialization.Serializable
data class Playlist(
    val id: Int,
    val name: String,
    val slug: String,
    val cover: String?,
    val description: String?,
    val songs: List<Song> = emptyList(),
    val owner: UserProfile? = null,
    val is_public: Boolean,
    val is_featured: Boolean,
    val seo_title: String?,
    val seo_description: String?,
    val created_at: String,
    val updated_at: String,
    val items: List<PlaylistItem> = emptyList()
) {
    val trackTotal: Int = items.size
    val totalDuration: Long = items.sumOf { it.song.duration.toLong() }
}

@kotlinx.serialization.Serializable
data class PlaylistItem(
    val id: Int,
    val playlist: Int,
    val song: Song,
    val order: Int,
    val added_at: String
)

@kotlinx.serialization.Serializable
data class StreamResponse(
    val stream_url: String,
    val quality: String,
    val expires_in: Int?
)

@kotlinx.serialization.Serializable
data class DownloadResponse(
    val download_url: String,
    val filename: String,
    val quality: String
)

@kotlinx.serialization.Serializable
data class LyricsResponse(
    val lyrics: String?,
    val has_lyrics: Boolean
)

@kotlinx.serialization.Serializable
data class LikeResponse(
    val liked: Boolean,
    val count: Int,
    val count_fa: String
)

@kotlinx.serialization.Serializable
data class CommentRequest(
    val body: String,
    val name: String? = null,
    val email: String? = null
)

@kotlinx.serialization.Serializable
data class CommentResponse(
    val ok: Boolean,
    val name: String?,
    val body: String?,
    val initial: String?,
    val url: String?,
    val error: String?
)

@kotlinx.serialization.Serializable
data class RelatedSongsResponse(
    val results: List<RelatedSong>
)

@kotlinx.serialization.Serializable
data class RelatedSong(
    val title: String,
    val slug: String,
    val artist: String,
    val cover_url: String?,
    val duration: Int,
    val url: String
)

@kotlinx.serialization.Serializable
data class RandomSongResponse(
    val ok: Boolean,
    val slug: String?,
    val title: String?,
    val artist: String?,
    val stream: String?,
    val url: String?,
    val detail: String?
)

@kotlinx.serialization.Serializable
data class FollowResponse(
    val following: Boolean,
    val follower_count: Int
)

@kotlinx.serialization.Serializable
data class CategoryDetailResponse(
    val category: Category,
    val songs: PaginatedResponse<Song>,
    val children: List<Category>,
    val current_sort: String
)

@kotlinx.serialization.Serializable
data class HistoryResponse(
    val plays: List<PlayEvent>,
    val views: List<SongView>
)

@kotlinx.serialization.Serializable
data class PlayEvent(
    val id: Int,
    val song: Song,
    val quality: String,
    val played_at: String
)

@kotlinx.serialization.Serializable
data class SongView(
    val id: Int,
    val song: Song,
    val viewed_at: String
)

@kotlinx.serialization.Serializable
data class SubmissionRequest(
    val artist_name: String,
    val featured_artists: String? = null,
    val title: String,
    val genre: Int? = null,
    val cover_image: String? = null,
    val audio_320: String? = null,
    val audio_128: String? = null,
    val lyrics: String? = null,
    val description: String? = null,
    val contact_name: String,
    val contact_email: String,
    val contact_phone: String? = null,
    val demo_url: String? = null,
    val rights_holder: String,
    val license_status: String,
    val license_reference: String? = null,
    val permission_document: String? = null,
    val is_original: Boolean = true,
    val terms_accepted: Boolean = true
)

@kotlinx.serialization.Serializable
data class SubmissionResponse(
    val token: String,
    val status_url: String
)

@kotlinx.serialization.Serializable
data class SubmissionStatusResponse(
    val submission: MusicSubmission
)

@kotlinx.serialization.Serializable
data class MusicSubmission(
    val id: Int,
    val artist_name: String,
    val featured_artists: String?,
    val title: String,
    val genre: Category?,
    val cover_image: String?,
    val audio_320: String?,
    val audio_128: String?,
    val lyrics: String?,
    val description: String?,
    val contact_name: String,
    val contact_email: String,
    val contact_phone: String?,
    val demo_url: String?,
    val rights_holder: String,
    val license_status: String,
    val license_reference: String?,
    val permission_document: String?,
    val is_original: Boolean,
    val terms_accepted: Boolean,
    val status: String,
    val review_notes: String?,
    val reviewed_by: UserProfile?,
    val reviewed_at: String?,
    val created_song: Song?,
    val token: String,
    val created_at: String,
    val updated_at: String
)

@kotlinx.serialization.Serializable
data class HomeResponse(
    val home_sections: List<HomeSection>,
    val hero_banner: Banner?,
    val featured_song: Song?,
    val latest_songs: List<Song>,
    val popular_songs: List<Song>,
    val sidebar_categories: List<Category>,
    val sidebar_artists: List<Artist>,
    val latest_albums: List<Album>,
    val featured_playlists: List<Playlist>
)

@kotlinx.serialization.Serializable
data class HomeSection(
    val id: Int,
    val section_type: String,
    val title: String,
    val subtitle: String?,
    val link_label: String?,
    val link_url: String?,
    val limit: Int,
    val order: Int,
    val items: List<Any> = emptyList()
)

@kotlinx.serialization.Serializable
data class Banner(
    val id: Int,
    val title: String,
    val description: String?,
    val image: String?,
    val link_url: String?,
    val placement: String,
    val is_active: Boolean,
    val start_date: String?,
    val end_date: String?
)

@kotlinx.serialization.Serializable
data class StaticPage(
    val id: Int,
    val title: String,
    val slug: String,
    val content: String,
    val is_published: Boolean,
    val seo_title: String?,
    val seo_description: String?,
    val created_at: String,
    val updated_at: String
)

@kotlinx.serialization.Serializable
data class ContactRequest(
    val name: String,
    val email: String,
    val subject: String,
    val message: String
)

@kotlinx.serialization.Serializable
data class NewsletterRequest(
    val email: String,
    val name: String? = null
)