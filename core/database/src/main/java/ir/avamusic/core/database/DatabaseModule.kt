package ir.avamusic.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.avamusic.core.common.Constants
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "ava_music.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideSongDao(database: AppDatabase): SongDao = database.songDao()

    @Provides
    @Singleton
    fun provideArtistDao(database: AppDatabase): ArtistDao = database.artistDao()

    @Provides
    @Singleton
    fun provideAlbumDao(database: AppDatabase): AlbumDao = database.albumDao()

    @Provides
    @Singleton
    fun provideCategoryDao(database: AppDatabase): CategoryDao = database.categoryDao()

    @Provides
    @Singleton
    fun providePlaylistDao(database: AppDatabase): PlaylistDao = database.playlistDao()

    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()

    @Provides
    @Singleton
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    @Singleton
    fun provideHistoryDao(database: AppDatabase): HistoryDao = database.historyDao()

    @Provides
    @Singleton
    fun provideFollowedArtistDao(database: AppDatabase): FollowedArtistDao = database.followedArtistDao()

    @Provides
    @Singleton
    fun provideDownloadDao(database: AppDatabase): DownloadDao = database.downloadDao()

    @Provides
    @Singleton
    fun provideSearchHistoryDao(database: AppDatabase): SearchHistoryDao = database.searchHistoryDao()

    @Provides
    @Singleton
    fun provideSubmissionDao(database: AppDatabase): SubmissionDao = database.submissionDao()
}

@Database(
    entities = [
        SongEntity::class,
        ArtistEntity::class,
        AlbumEntity::class,
        CategoryEntity::class,
        PlaylistEntity::class,
        UserEntity::class,
        FavoriteEntity::class,
        HistoryEntity::class,
        FollowedArtistEntity::class,
        DownloadEntity::class,
        SearchHistoryEntity::class,
        SubmissionEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun artistDao(): ArtistDao
    abstract fun albumDao(): AlbumDao
    abstract fun categoryDao(): CategoryDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun historyDao(): HistoryDao
    abstract fun followedArtistDao(): FollowedArtistDao
    abstract fun downloadDao(): DownloadDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun submissionDao(): SubmissionDao
}

/**
 * Type converters for Room
 */
class Converters {
    @androidx.room.TypeConverter
    fun fromStringList(value: String?): List<String> {
        return value?.split(",") ?: emptyList()
    }

    @androidx.room.TypeConverter
    fun toStringList(list: List<String>?): String? {
        return list?.joinToString(",")
    }

    @androidx.room.TypeConverter
    fun fromArtistList(value: String?): List<ArtistEntity> {
        // This would need a JSON parser like Moshi/Gson
        return emptyList()
    }

    @androidx.room.TypeConverter
    fun toArtistList(list: List<ArtistEntity>?): String? {
        return null
    }
}

/**
 * Song Entity
 */
@Entity(tableName = "songs", indices = [
    androidx.room.Index(value = ["slug"], unique = true),
    androidx.room.Index(value = ["primary_artist_id"]),
    androidx.room.Index(value = ["is_published", "published_at"]),
    androidx.room.Index(value = ["view_count"]),
    androidx.room.Index(value = ["play_count"]),
    androidx.room.Index(value = ["download_count"])
])
data class SongEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val slug: String,
    val primaryArtistId: Int,
    val coverImage: String?,
    val audio320: String?,
    val audio128: String?,
    val previewAudio: String?,
    val instrumentalAudio: String?,
    val lyrics: String?,
    val description: String?,
    val releaseDate: String?,
    val duration: Int,
    val language: String,
    val composer: String?,
    val lyricist: String?,
    val arranger: String?,
    val videoUrl: String?,
    val isExplicit: Boolean,
    val isFeatured: Boolean,
    val isPublished: Boolean,
    val publishedAt: String?,
    val viewCount: Int,
    val playCount: Int,
    val downloadCount: Int,
    val likeCount: Int,
    val rightsHolder: String?,
    val licenseStatus: String,
    val licenseReference: String?,
    val publicationAuthorized: Boolean,
    val contentRemovalRequested: Boolean,
    val removalNotes: String?,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String,
    val artistIds: String = "", // comma-separated artist IDs
    val categoryIds: String = "", // comma-separated category IDs
    val albumIds: String = "" // comma-separated album IDs
) {
    companion object {
        fun fromNetwork(song: Song, primaryArtistId: Int, artistIds: List<Int>, categoryIds: List<Int>, albumIds: List<Int>): SongEntity {
            return SongEntity(
                id = song.id,
                title = song.title,
                slug = song.slug,
                primaryArtistId = primaryArtistId,
                coverImage = song.cover_image,
                audio320 = song.audio_320,
                audio128 = song.audio_128,
                previewAudio = song.preview_audio,
                instrumentalAudio = song.instrumental_audio,
                lyrics = song.lyrics,
                description = song.description,
                releaseDate = song.release_date,
                duration = song.duration,
                language = song.language,
                composer = song.composer,
                lyricist = song.lyricist,
                arranger = song.arranger,
                videoUrl = song.video_url,
                isExplicit = song.is_explicit,
                isFeatured = song.is_featured,
                isPublished = song.is_published,
                publishedAt = song.published_at,
                viewCount = song.view_count,
                playCount = song.play_count,
                downloadCount = song.download_count,
                likeCount = song.like_count,
                rightsHolder = song.rights_holder,
                licenseStatus = song.license_status,
                licenseReference = song.license_reference,
                publicationAuthorized = song.publication_authorized,
                contentRemovalRequested = song.content_removal_requested,
                removalNotes = song.removal_notes,
                seoTitle = song.seo_title,
                seoDescription = song.seo_description,
                createdAt = song.created_at,
                updatedAt = song.updated_at,
                artistIds = artistIds.joinToString(","),
                categoryIds = categoryIds.joinToString(","),
                albumIds = albumIds.joinToString(",")
            )
        }
    }
}

/**
 * Artist Entity
 */
@Entity(tableName = "artists", indices = [
    androidx.room.Index(value = ["slug"], unique = true),
    androidx.room.Index(value = ["is_active", "is_featured"])
])
data class ArtistEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val slug: String,
    val profileImage: String?,
    val coverImage: String?,
    val biography: String?,
    val description: String?,
    val city: String?,
    val country: String?,
    val activeSince: String?,
    val website: String?,
    val instagram: String?,
    val telegram: String?,
    val isVerified: Boolean,
    val isFeatured: Boolean,
    val isActive: Boolean,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String,
    val songCount: Int = 0,
    val albumCount: Int = 0,
    val followerCount: Int = 0
) {
    companion object {
        fun fromNetwork(artist: Artist): ArtistEntity {
            return ArtistEntity(
                id = artist.id,
                name = artist.name,
                slug = artist.slug,
                profileImage = artist.profile_image,
                coverImage = artist.cover_image,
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
        }
    }
}

/**
 * Album Entity
 */
@Entity(tableName = "albums", indices = [
    androidx.room.Index(value = ["slug"], unique = true),
    androidx.room.Index(value = ["is_published", "release_date"])
])
data class AlbumEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val slug: String,
    val cover: String?,
    val artistIds: String, // comma-separated artist IDs
    val description: String?,
    val releaseDate: String?,
    val albumType: String,
    val label: String?,
    val isPublished: Boolean,
    val isFeatured: Boolean,
    val publishedAt: String?,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String,
    val trackIds: String = "", // comma-separated track IDs
    val trackTotal: Int = 0,
    val totalDuration: Long = 0
) {
    companion object {
        fun fromNetwork(album: Album, artistIds: List<Int>, trackIds: List<Int>): AlbumEntity {
            return AlbumEntity(
                id = album.id,
                title = album.title,
                slug = album.slug,
                cover = album.cover,
                artistIds = artistIds.joinToString(","),
                description = album.description,
                releaseDate = album.release_date,
                albumType = album.album_type,
                label = album.label,
                isPublished = album.is_published,
                isFeatured = album.is_featured,
                publishedAt = album.published_at,
                seoTitle = album.seo_title,
                seoDescription = album.seo_description,
                createdAt = album.created_at,
                updatedAt = album.updated_at,
                trackIds = trackIds.joinToString(","),
                trackTotal = album.trackTotal,
                totalDuration = album.totalDuration
            )
        }
    }
}

/**
 * Category Entity
 */
@Entity(tableName = "categories", indices = [
    androidx.room.Index(value = ["slug"], unique = true),
    androidx.room.Index(value = ["is_active", "kind"])
])
data class CategoryEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val slug: String,
    val kind: String,
    val description: String?,
    val image: String?,
    val icon: String?,
    val parentId: Int?,
    val order: Int,
    val isActive: Boolean,
    val isFeatured: Boolean,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String,
    val songCount: Int = 0,
    val childIds: String = ""
) {
    companion object {
        fun fromNetwork(category: Category): CategoryEntity {
            return CategoryEntity(
                id = category.id,
                name = category.name,
                slug = category.slug,
                kind = category.kind,
                description = category.description,
                image = category.image,
                icon = category.icon,
                parentId = category.parent,
                order = category.order,
                isActive = category.is_active,
                isFeatured = category.is_featured,
                seoTitle = category.seo_title,
                seoDescription = category.seo_description,
                createdAt = category.created_at,
                updatedAt = category.updated_at,
                songCount = category.song_count,
                childIds = category.children.map { it.id }.joinToString(",")
            )
        }
    }
}

/**
 * Playlist Entity
 */
@Entity(tableName = "playlists", indices = [
    androidx.room.Index(value = ["slug"], unique = true),
    androidx.room.Index(value = ["is_public", "is_featured"])
])
data class PlaylistEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val slug: String,
    val cover: String?,
    val description: String?,
    val ownerId: Int?,
    val isPublic: Boolean,
    val isFeatured: Boolean,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String,
    val songIds: String = "",
    val trackTotal: Int = 0,
    val totalDuration: Long = 0
) {
    companion object {
        fun fromNetwork(playlist: Playlist, songIds: List<Int>): PlaylistEntity {
            return PlaylistEntity(
                id = playlist.id,
                name = playlist.name,
                slug = playlist.slug,
                cover = playlist.cover,
                description = playlist.description,
                ownerId = playlist.owner?.id,
                isPublic = playlist.is_public,
                isFeatured = playlist.is_featured,
                seoTitle = playlist.seo_title,
                seoDescription = playlist.seo_description,
                createdAt = playlist.created_at,
                updatedAt = playlist.updated_at,
                songIds = songIds.joinToString(","),
                trackTotal = playlist.trackTotal,
                totalDuration = playlist.totalDuration
            )
        }
    }
}

/**
 * User Entity
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val role: String,
    val avatar: String?,
    val bio: String?,
    val website: String?,
    val instagram: String?,
    val telegram: String?,
    val newsletterOptIn: Boolean,
    val dateJoined: String,
    val isPublisher: Boolean
) {
    companion object {
        fun fromNetwork(profile: UserProfile): UserEntity {
            return UserEntity(
                id = profile.id,
                username = profile.username,
                email = profile.email,
                firstName = profile.first_name,
                lastName = profile.last_name,
                role = profile.role,
                avatar = profile.avatar,
                bio = profile.bio,
                website = profile.website,
                instagram = profile.instagram,
                telegram = profile.telegram,
                newsletterOptIn = profile.newsletter_opt_in,
                dateJoined = profile.date_joined,
                isPublisher = profile.is_publisher
            )
        }
    }
}

/**
 * Favorite Entity
 */
@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "songId"],
    indices = [androidx.room.Index(value = ["createdAt"])]
)
data class FavoriteEntity(
    val userId: Int,
    val songId: Int,
    val createdAt: String
)

/**
 * History Entity
 */
@Entity(
    tableName = "history",
    primaryKeys = ["userId", "songId", "type"],
    indices = [androidx.room.Index(value = ["createdAt"])]
)
data class HistoryEntity(
    val userId: Int,
    val songId: Int,
    val type: String, // "play" or "view"
    val quality: String?,
    val createdAt: String
)

/**
 * Followed Artist Entity
 */
@Entity(
    tableName = "followed_artists",
    primaryKeys = ["userId", "artistId"],
    indices = [androidx.room.Index(value = ["createdAt"])]
)
data class FollowedArtistEntity(
    val userId: Int,
    val artistId: Int,
    val createdAt: String
)

/**
 * Download Entity
 */
@Entity(
    tableName = "downloads",
    primaryKeys = ["songId", "quality"],
    indices = [androidx.room.Index(value = ["status"])]
)
data class DownloadEntity(
    val songId: Int,
    val quality: String,
    val localPath: String?,
    val fileSize: Long,
    val downloadedBytes: Long,
    val status: String, // "pending", "downloading", "completed", "failed", "paused"
    val progress: Float,
    val createdAt: String,
    val updatedAt: String,
    val errorMessage: String?
)

/**
 * Search History Entity
 */
@Entity(
    tableName = "search_history",
    primaryKeys = ["query"]
)
data class SearchHistoryEntity(
    val query: String,
    val timestamp: Long,
    val resultCount: Int
)

/**
 * Submission Entity
 */
@Entity(tableName = "submissions", indices = [
    androidx.room.Index(value = ["token"], unique = true),
    androidx.room.Index(value = ["status"])
])
data class SubmissionEntity(
    @PrimaryKey val id: Int,
    val token: String,
    val artistName: String,
    val featuredArtists: String?,
    val title: String,
    val genreId: Int?,
    val coverImage: String?,
    val audio320: String?,
    val audio128: String?,
    val lyrics: String?,
    val description: String?,
    val contactName: String,
    val contactEmail: String,
    val contactPhone: String?,
    val demoUrl: String?,
    val rightsHolder: String,
    val licenseStatus: String,
    val licenseReference: String?,
    val permissionDocument: String?,
    val isOriginal: Boolean,
    val termsAccepted: Boolean,
    val status: String,
    val reviewNotes: String?,
    val reviewedById: Int?,
    val reviewedAt: String?,
    val createdSongId: Int?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromNetwork(submission: MusicSubmission): SubmissionEntity {
            return SubmissionEntity(
                id = submission.id,
                token = submission.token,
                artistName = submission.artist_name,
                featuredArtists = submission.featured_artists,
                title = submission.title,
                genreId = submission.genre?.id,
                coverImage = submission.cover_image,
                audio320 = submission.audio_320,
                audio128 = submission.audio_128,
                lyrics = submission.lyrics,
                description = submission.description,
                contactName = submission.contact_name,
                contactEmail = submission.contact_email,
                contactPhone = submission.contact_phone,
                demoUrl = submission.demo_url,
                rightsHolder = submission.rights_holder,
                licenseStatus = submission.license_status,
                licenseReference = submission.license_reference,
                permissionDocument = submission.permission_document,
                isOriginal = submission.is_original,
                termsAccepted = submission.terms_accepted,
                status = submission.status,
                reviewNotes = submission.review_notes,
                reviewedById = submission.reviewed_by?.id,
                reviewedAt = submission.reviewed_at,
                createdSongId = submission.created_song?.id,
                createdAt = submission.created_at,
                updatedAt = submission.updated_at
            )
        }
    }
}

// DAOs
@Dao
interface SongDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(songs: List<SongEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(song: SongEntity)

    @Query("SELECT * FROM songs WHERE slug = :slug")
    suspend fun getBySlug(slug: String): SongEntity?

    @Query("SELECT * FROM songs WHERE id = :id")
    suspend fun getById(id: Int): SongEntity?

    @Query("SELECT * FROM songs WHERE is_published = 1 ORDER BY published_at DESC LIMIT :limit")
    suspend fun getLatest(limit: Int): List<SongEntity>

    @Query("SELECT * FROM songs WHERE is_published = 1 ORDER BY view_count DESC LIMIT :limit")
    suspend fun getMostViewed(limit: Int): List<SongEntity>

    @Query("SELECT * FROM songs WHERE is_published = 1 ORDER BY play_count DESC LIMIT :limit")
    suspend fun getMostPlayed(limit: Int): List<SongEntity>

    @Query("SELECT * FROM songs WHERE is_published = 1 ORDER BY download_count DESC LIMIT :limit")
    suspend fun getMostDownloaded(limit: Int): List<SongEntity>

    @Query("SELECT * FROM songs WHERE is_published = 1 AND is_featured = 1 ORDER BY published_at DESC LIMIT :limit")
    suspend fun getFeatured(limit: Int): List<SongEntity>

    @Query("SELECT * FROM songs WHERE primary_artist_id = :artistId AND is_published = 1 ORDER BY published_at DESC")
    suspend fun getByArtist(artistId: Int): List<SongEntity>

    @Query("SELECT * FROM songs WHERE :categoryId IN (SELECT value FROM json_each(category_ids)) AND is_published = 1 ORDER BY published_at DESC")
    suspend fun getByCategory(categoryId: Int): List<SongEntity>

    @Query("SELECT * FROM songs WHERE :albumId IN (SELECT value FROM json_each(album_ids)) AND is_published = 1 ORDER BY published_at DESC")
    suspend fun getByAlbum(albumId: Int): List<SongEntity>

    @Query("SELECT * FROM songs WHERE title LIKE '%' || :query || '%' OR slug LIKE '%' || :query || '%' ORDER BY published_at DESC LIMIT :limit")
    suspend fun search(query: String, limit: Int): List<SongEntity>

    @Query("DELETE FROM songs WHERE id NOT IN (SELECT id FROM songs ORDER BY published_at DESC LIMIT :keepCount)")
    suspend fun cleanupOldSongs(keepCount: Int)

    @Query("DELETE FROM songs WHERE updated_at < :cutoffDate")
    suspend fun deleteOlderThan(cutoffDate: String)
}

@Dao
interface ArtistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(artists: List<ArtistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(artist: ArtistEntity)

    @Query("SELECT * FROM artists WHERE slug = :slug")
    suspend fun getBySlug(slug: String): ArtistEntity?

    @Query("SELECT * FROM artists WHERE id = :id")
    suspend fun getById(id: Int): ArtistEntity?

    @Query("SELECT * FROM artists WHERE is_active = 1 ORDER BY is_featured DESC, is_verified DESC, name ASC LIMIT :limit")
    suspend fun getFeatured(limit: Int): List<ArtistEntity>

    @Query("SELECT * FROM artists WHERE is_active = 1 ORDER BY name ASC")
    suspend fun getAll(): List<ArtistEntity>

    @Query("SELECT * FROM artists WHERE is_active = 1 ORDER BY song_count DESC LIMIT :limit")
    suspend fun getTopBySongCount(limit: Int): List<ArtistEntity>

    @Query("SELECT * FROM artists WHERE name LIKE '%' || :query || '%' ORDER BY is_featured DESC, song_count DESC LIMIT :limit")
    suspend fun search(query: String, limit: Int): List<ArtistEntity>

    @Query("SELECT * FROM artists WHERE name >= :letter AND name < :nextLetter AND is_active = 1 ORDER BY name ASC")
    suspend fun getByLetter(letter: String, nextLetter: String): List<ArtistEntity>
}

@Dao
interface AlbumDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(albums: List<AlbumEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(album: AlbumEntity)

    @Query("SELECT * FROM albums WHERE slug = :slug")
    suspend fun getBySlug(slug: String): AlbumEntity?

    @Query("SELECT * FROM albums WHERE id = :id")
    suspend fun getById(id: Int): AlbumEntity?

    @Query("SELECT * FROM albums WHERE is_published = 1 ORDER BY release_date DESC LIMIT :limit")
    suspend fun getLatest(limit: Int): List<AlbumEntity>

    @Query("SELECT * FROM albums WHERE is_published = 1 AND album_type = :type ORDER BY release_date DESC")
    suspend fun getByType(type: String): List<AlbumEntity>

    @Query("SELECT * FROM albums WHERE :artistId IN (SELECT value FROM json_each(artist_ids)) AND is_published = 1 ORDER BY release_date DESC")
    suspend fun getByArtist(artistId: Int): List<AlbumEntity>

    @Query("SELECT * FROM albums WHERE is_published = 1 ORDER BY track_total DESC LIMIT :limit")
    suspend fun getMostTracks(limit: Int): List<AlbumEntity>
}

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    @Query("SELECT * FROM categories WHERE slug = :slug")
    suspend fun getBySlug(slug: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Int): CategoryEntity?

    @Query("SELECT * FROM categories WHERE is_active = 1 ORDER BY order ASC, name ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE is_active = 1 AND kind = :kind ORDER BY order ASC, name ASC")
    suspend fun getByKind(kind: String): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE is_active = 1 AND parent_id IS NULL ORDER BY order ASC, name ASC")
    suspend fun getRootCategories(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE is_active = 1 AND parent_id = :parentId ORDER BY order ASC, name ASC")
    suspend fun getChildren(parentId: Int): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE is_active = 1 AND is_featured = 1 ORDER BY order ASC, name ASC")
    suspend fun getFeatured(): List<CategoryEntity>
}

@Dao
interface PlaylistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(playlists: List<PlaylistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlists WHERE slug = :slug")
    suspend fun getBySlug(slug: String): PlaylistEntity?

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun getById(id: Int): PlaylistEntity?

    @Query("SELECT * FROM playlists WHERE is_public = 1 ORDER BY is_featured DESC, created_at DESC LIMIT :limit")
    suspend fun getPublic(limit: Int): List<PlaylistEntity>

    @Query("SELECT * FROM playlists WHERE is_public = 1 AND owner_id = :ownerId ORDER BY created_at DESC")
    suspend fun getByOwner(ownerId: Int): List<PlaylistEntity>

    @Query("SELECT * FROM playlists WHERE is_public = 1 ORDER BY created_at DESC LIMIT :limit")
    suspend fun getLatest(limit: Int): List<PlaylistEntity>

    @Query("SELECT * FROM playlists WHERE :songId IN (SELECT value FROM json_each(song_ids)) AND is_public = 1")
    suspend fun getContainingSong(songId: Int): List<PlaylistEntity>
}

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Int): UserEntity?

    @Query("DELETE FROM users")
    suspend fun clearAll()
}

@Dao
interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(favorites: List<FavoriteEntity>)

    @Query("SELECT * FROM favorites WHERE user_id = :userId ORDER BY created_at DESC")
    suspend fun getByUser(userId: Int): List<FavoriteEntity>

    @Query("SELECT song_id FROM favorites WHERE user_id = :userId")
    suspend fun getSongIdsByUser(userId: Int): List<Int>

    @Query("DELETE FROM favorites WHERE user_id = :userId AND song_id = :songId")
    suspend fun delete(userId: Int, songId: Int)

    @Query("SELECT COUNT(*) FROM favorites WHERE user_id = :userId AND song_id = :songId")
    suspend fun isFavorite(userId: Int, songId: Int): Int
}

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: HistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(histories: List<HistoryEntity>)

    @Query("SELECT * FROM history WHERE user_id = :userId AND type = :type ORDER BY created_at DESC LIMIT :limit")
    suspend fun getByUserAndType(userId: Int, type: String, limit: Int): List<HistoryEntity>

    @Query("SELECT * FROM history WHERE user_id = :userId ORDER BY created_at DESC LIMIT :limit")
    suspend fun getByUser(userId: Int, limit: Int): List<HistoryEntity>

    @Query("DELETE FROM history WHERE user_id = :userId AND type = :type AND created_at < :cutoffDate")
    suspend fun deleteOldByType(userId: Int, type: String, cutoffDate: String)

    @Query("DELETE FROM history WHERE user_id = :userId AND id NOT IN (SELECT id FROM history WHERE user_id = :userId ORDER BY created_at DESC LIMIT :keepCount)")
    suspend fun cleanupOldHistory(userId: Int, keepCount: Int)
}

@Dao
interface FollowedArtistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(follow: FollowedArtistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(follows: List<FollowedArtistEntity>)

    @Query("SELECT * FROM followed_artists WHERE user_id = :userId ORDER BY created_at DESC")
    suspend fun getByUser(userId: Int): List<FollowedArtistEntity>

    @Query("SELECT artist_id FROM followed_artists WHERE user_id = :userId")
    suspend fun getArtistIdsByUser(userId: Int): List<Int>

    @Query("DELETE FROM followed_artists WHERE user_id = :userId AND artist_id = :artistId")
    suspend fun delete(userId: Int, artistId: Int)

    @Query("SELECT COUNT(*) FROM followed_artists WHERE user_id = :userId AND artist_id = :artistId")
    suspend fun isFollowing(userId: Int, artistId: Int): Int
}

@Dao
interface DownloadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: DownloadEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(downloads: List<DownloadEntity>)

    @Query("SELECT * FROM downloads WHERE song_id = :songId AND quality = :quality")
    suspend fun getBySongAndQuality(songId: Int, quality: String): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE status = :status")
    suspend fun getByStatus(status: String): List<DownloadEntity>

    @Query("SELECT * FROM downloads WHERE status IN ('pending', 'downloading', 'paused')")
    suspend fun getActiveDownloads(): List<DownloadEntity>

    @Query("SELECT * FROM downloads ORDER BY updated_at DESC")
    suspend fun getAll(): List<DownloadEntity>

    @Query("UPDATE downloads SET status = :status, progress = :progress, downloaded_bytes = :downloadedBytes, updated_at = :updatedAt WHERE song_id = :songId AND quality = :quality")
    suspend fun updateProgress(songId: Int, quality: String, status: String, progress: Float, downloadedBytes: Long, updatedAt: String)

    @Query("UPDATE downloads SET local_path = :localPath, status = 'completed', progress = 1.0, updated_at = :updatedAt WHERE song_id = :songId AND quality = :quality")
    suspend fun markCompleted(songId: Int, quality: String, localPath: String, updatedAt: String)

    @Query("UPDATE downloads SET status = 'failed', error_message = :errorMessage, updated_at = :updatedAt WHERE song_id = :songId AND quality = :quality")
    suspend fun markFailed(songId: Int, quality: String, errorMessage: String, updatedAt: String)

    @Query("DELETE FROM downloads WHERE song_id = :songId AND quality = :quality")
    suspend fun delete(songId: Int, quality: String)

    @Query("DELETE FROM downloads WHERE status = 'completed' AND updated_at < :cutoffDate")
    suspend fun cleanupCompleted(cutoffDate: String)
}

@Dao
interface SearchHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: SearchHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(histories: List<SearchHistoryEntity>)

    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<SearchHistoryEntity>

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun delete(query: String)

    @Query("DELETE FROM search_history WHERE id NOT IN (SELECT id FROM search_history ORDER BY timestamp DESC LIMIT :keepCount)")
    suspend fun cleanupOld(keepCount: Int)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}

@Dao
interface SubmissionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(submission: SubmissionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(submissions: List<SubmissionEntity>)

    @Query("SELECT * FROM submissions WHERE token = :token")
    suspend fun getByToken(token: String): SubmissionEntity?

    @Query("SELECT * FROM submissions WHERE id = :id")
    suspend fun getById(id: Int): SubmissionEntity?

    @Query("SELECT * FROM submissions WHERE submitter_id = :userId ORDER BY created_at DESC")
    suspend fun getByUser(userId: Int): List<SubmissionEntity>

    @Query("SELECT * FROM submissions WHERE status = :status ORDER BY created_at DESC")
    suspend fun getByStatus(status: String): List<SubmissionEntity>
}

// Missing imports
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.TypeConverter
import ir.avamusic.core.network.Song
import ir.avamusic.core.network.Artist
import ir.avamusic.core.network.Album
import ir.avamusic.core.network.Category
import ir.avamusic.core.network.Playlist
import ir.avamusic.core.network.UserProfile
import ir.avamusic.core.network.MusicSubmission