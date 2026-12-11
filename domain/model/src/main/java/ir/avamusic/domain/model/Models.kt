package ir.avamusic.domain.model

import ir.avamusic.core.common.Constants
import kotlinx.serialization.Serializable

/**
 * Domain models - clean representations of data without framework dependencies
 */

@Serializable
data class User(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val role: UserRole,
    val avatarUrl: String?,
    val bio: String?,
    val website: String?,
    val instagram: String?,
    val telegram: String?,
    val newsletterOptIn: Boolean,
    val dateJoined: String,
    val isPublisher: Boolean
) {
    val displayName: String
        get() = if (firstName.isNotBlank() || lastName.isNotBlank()) "$firstName $lastName".trim() else username

    val hasAvatar: Boolean
        get() = avatarUrl != null && avatarUrl!.isNotBlank()
}

enum class UserRole(val value: String) {
    ADMIN("admin"),
    EDITOR("editor"),
    PUBLISHER("publisher"),
    LISTENER("listener"),
    UNKNOWN("unknown")
    
    companion object {
        fun fromString(value: String): UserRole = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

@Serializable
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class Song(
    val id: Int,
    val title: String,
    val slug: String,
    val primaryArtist: Artist,
    val artists: List<Artist>,
    val coverUrl: String?,
    val audio320Url: String?,
    val audio128Url: String?,
    val previewUrl: String?,
    val instrumentalUrl: String?,
    val lyrics: String?,
    val description: String?,
    val categories: List<Category>,
    val releaseDate: String?,
    val duration: Int,
    val language: SongLanguage,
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
    val licenseStatus: LicenseStatus,
    val licenseReference: String?,
    val publicationAuthorized: Boolean,
    val contentRemovalRequested: Boolean,
    val removalNotes: String?,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String,
    val artistCredits: List<SongArtistCredit> = emptyList(),
    val albumTracks: List<AlbumTrack> = emptyList()
) {
    val isPlayable: Boolean
        get() = previewUrl != null || audio320Url != null || audio128Url != null

    val bestAudioUrl: String?
        get() = previewUrl ?: audio320Url ?: audio128Url

    val streamQuality: AudioQuality
        get() = when {
            previewUrl != null -> AudioQuality.PREVIEW
            audio320Url != null -> AudioQuality.HIGH
            else -> AudioQuality.LOW
        }

    val hasHighQuality: Boolean
        get() = audio320Url != null

    val hasLowQuality: Boolean
        get() = audio128Url != null

    val featuredArtists: List<Artist>
        get() = artistCredits.filter { it.role != SongArtistRole.PRIMARY }.map { it.artist }

    val allArtistNames: String
        get() = (listOf(primaryArtist.name) + featuredArtists.map { it.name }.filter { it != primaryArtist.name })
            .joinToString("، ")

    val shortDescription: String
        get() = description?.take(150) ?: seoDescription?.take(150) ?: ""

    val tagLabel: String
        get() = if (isFeatured) "ویژه" else categories.firstOrNull()?.name ?: "آهنگ جدید"

    val publishedYear: Int?
        get() = releaseDate?.substringBefore("-")?.toIntOrNull()

    val formattedDuration: String
        get() = formatDuration(duration.toLong())

    val formattedDurationFa: String
        get() = formatDurationFa(duration.toLong())
}

enum class SongLanguage(val value: String, val label: String) {
    PERSIAN("fa", "فارسی"),
    TURKISH("tr", "ترکی"),
    KURDISH("ku", "کردی"),
    ENGLISH("en", "انگلیسی"),
    ARABIC("ar", "عربی"),
    INSTRUMENTAL("instrumental", "بی‌کلام"),
    OTHER("other", "سایر"),
    UNKNOWN("unknown", "نامشخص")
    
    companion object {
        fun fromString(value: String): SongLanguage = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

enum class LicenseStatus(val value: String, val label: String) {
    OWNED("owned", "مالکیت کامل اثر"),
    LICENSED("licensed", "دارای مجوز رسمی"),
    PERMITTED("permitted", "اجازه کتبی صاحب اثر"),
    PUBLIC_DOMAIN("public_domain", "مالکیت عمومی"),
    UNKNOWN("unknown", "نامشخص / در انتظار بررسی")
    
    companion object {
        fun fromString(value: String): LicenseStatus = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

enum class AudioQuality(val value: String, val label: String, val bitrate: Int) {
    HIGH(Constants.QUALITY_320, "۳۲۰ کیلوبیت", 320),
    LOW(Constants.QUALITY_128, "۱۲۸ کیلوبیت", 128),
    PREVIEW(Constants.QUALITY_PREVIEW, "پیش‌نمایش", 64),
    INSTRUMENTAL(Constants.QUALITY_INSTRUMENTAL, "بی‌کلام", 320)
}

@Serializable
data class SongArtistCredit(
    val id: Int,
    val songId: Int,
    val artist: Artist,
    val role: SongArtistRole,
    val order: Int
)

enum class SongArtistRole(val value: String, val label: String) {
    PRIMARY("primary", "هنرمند اصلی"),
    FEATURED("featured", "هنرمند همراه"),
    COMPOSER("composer", "آهنگساز"),
    LYRICIST("lyricist", "ترانه‌سرا"),
    ARRANGER("arranger", "تنظیم‌کننده"),
    PRODUCER("producer", "تهیه‌کننده"),
    UNKNOWN("unknown", "نامشخص")
    
    companion object {
        fun fromString(value: String): SongArtistRole = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

@Serializable
data class AlbumTrack(
    val id: Int,
    val albumId: Int,
    val song: Song,
    val discNumber: Int,
    val trackNumber: Int,
    val order: Int
)

@Serializable
data class Artist(
    val id: Int,
    val name: String,
    val slug: String,
    val profileImageUrl: String?,
    val coverImageUrl: String?,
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
    val displayName: String = name
    
    val hasProfileImage: Boolean
        get() = profileImageUrl != null && profileImageUrl!.isNotBlank()
    
    val hasCoverImage: Boolean
        get() = coverImageUrl != null && coverImageUrl!.isNotBlank()
}

@Serializable
data class Album(
    val id: Int,
    val title: String,
    val slug: String,
    val coverUrl: String?,
    val artists: List<Artist>,
    val description: String?,
    val releaseDate: String?,
    val albumType: AlbumType,
    val label: String?,
    val isPublished: Boolean,
    val isFeatured: Boolean,
    val publishedAt: String?,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String,
    val tracks: List<AlbumTrack> = emptyList()
) {
    val primaryArtist: Artist? = artists.firstOrNull()
    
    val year: Int?
        get() = releaseDate?.substringBefore("-")?.toIntOrNull()
    
    val trackTotal: Int = tracks.size
    
    val totalDuration: Long = tracks.sumOf { it.song.duration.toLong() }
    
    val formattedTotalDuration: String
        get() = formatDuration(totalDuration)
    
    val formattedTotalDurationFa: String
        get() = formatDurationFa(totalDuration)
    
    val hasCover: Boolean
        get() = coverUrl != null && coverUrl!.isNotBlank()
}

enum class AlbumType(val value: String, val label: String) {
    ALBUM("album", "آلبوم رسمی"),
    EP("ep", "ئی‌پی"),
    SINGLE("single", "تک‌آهنگ"),
    COMPILATION("compilation", "گردآوری"),
    SOUNDTRACK("soundtrack", "موسیقی متن"),
    LIVE("live", "اجرای زنده"),
    UNKNOWN("unknown", "نامشخص")
    
    companion object {
        fun fromString(value: String): AlbumType = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

@Serializable
data class Category(
    val id: Int,
    val name: String,
    val slug: String,
    val kind: CategoryKind,
    val description: String?,
    val imageUrl: String?,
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
    val children: List<Category> = emptyList()
) {
    val hasImage: Boolean
        get() = imageUrl != null && imageUrl!.isNotBlank()
    
    val hasIcon: Boolean
        get() = icon != null && icon!.isNotBlank()
    
    val isRoot: Boolean
        get() = parentId == null
}

enum class CategoryKind(val value: String, val label: String) {
    GENRE("genre", "سبک موسیقی"),
    CATEGORY("category", "دسته‌بندی"),
    MOOD("mood", "حال‌وهوا"),
    LANGUAGE("language", "زبان"),
    UNKNOWN("unknown", "نامشخص")
    
    companion object {
        fun fromString(value: String): CategoryKind = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

@Serializable
data class Playlist(
    val id: Int,
    val name: String,
    val slug: String,
    val coverUrl: String?,
    val description: String?,
    val songs: List<Song> = emptyList(),
    val owner: User? = null,
    val isPublic: Boolean,
    val isFeatured: Boolean,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String,
    val items: List<PlaylistItem> = emptyList()
) {
    val trackTotal: Int = items.size
    
    val totalDuration: Long = items.sumOf { it.song.duration.toLong() }
    
    val formattedTotalDuration: String
        get() = formatDuration(totalDuration)
    
    val formattedTotalDurationFa: String
        get() = formatDurationFa(totalDuration)
    
    val hasCover: Boolean
        get() = coverUrl != null && coverUrl!.isNotBlank()
}

@Serializable
data class PlaylistItem(
    val id: Int,
    val playlistId: Int,
    val song: Song,
    val order: Int,
    val addedAt: String
)

@Serializable
data class HomeSection(
    val id: Int,
    val type: HomeSectionType,
    val title: String,
    val subtitle: String?,
    val linkLabel: String?,
    val linkUrl: String?,
    val limit: Int,
    val order: Int,
    val items: List<Any> = emptyList()
)

enum class HomeSectionType(val value: String, val label: String) {
    LATEST("latest", "تازه‌ترین"),
    FEATURED("featured", "ویژه"),
    POPULAR("popular", "پربازدیدترین"),
    MOST_DOWNLOADED("most_downloaded", "پرینزولودترین"),
    MOST_PLAYED("most_played", "پرپخش‌ترین"),
    ALBUMS("albums", "آلبوم‌ها"),
    PLAYLISTS("playlists", "پلی‌لیست‌ها"),
    ARTISTS("artists", "هنرمندان"),
    CATEGORIES("categories", "دسته‌بندی‌ها"),
    UNKNOWN("unknown", "نامشخص")
    
    companion object {
        fun fromString(value: String): HomeSectionType = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

@Serializable
data class Banner(
    val id: Int,
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val linkUrl: String?,
    val placement: BannerPlacement,
    val isActive: Boolean,
    val startDate: String?,
    val endDate: String?
)

enum class BannerPlacement(val value: String, val label: String) {
    HERO("hero", "بنر اصلی"),
    HEADER("header", "نوار بالا"),
    HOME_TOP("home_top", "بالای خانه"),
    HOME_SIDEBAR("home_sidebar", "کنار خانه"),
    ARCHIVE("archive", "آرشیو"),
    SONG_SIDEBAR("song_sidebar", "کنار آهنگ"),
    ARTISTS("artists", "هنرمندان"),
    ALBUMS("albums", "آلبوم‌ها"),
    PLAYLISTS("playlists", "پلی‌لیست‌ها"),
    CATEGORY("category", "دسته‌بندی"),
    FOOTER("footer", "فوتر"),
    UNKNOWN("unknown", "نامشخص")
    
    companion object {
        fun fromString(value: String): BannerPlacement = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

@Serializable
data class StaticPage(
    val id: Int,
    val title: String,
    val slug: String,
    val content: String,
    val isPublished: Boolean,
    val seoTitle: String?,
    val seoDescription: String?,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class MusicSubmission(
    val id: Int,
    val token: String,
    val artistName: String,
    val featuredArtists: String?,
    val title: String,
    val genre: Category?,
    val coverImageUrl: String?,
    val audio320Url: String?,
    val audio128Url: String?,
    val lyrics: String?,
    val description: String?,
    val contactName: String,
    val contactEmail: String,
    val contactPhone: String?,
    val demoUrl: String?,
    val rightsHolder: String,
    val licenseStatus: LicenseStatus,
    val licenseReference: String?,
    val permissionDocumentUrl: String?,
    val isOriginal: Boolean,
    val termsAccepted: Boolean,
    val status: SubmissionStatus,
    val reviewNotes: String?,
    val reviewedBy: User?,
    val reviewedAt: String?,
    val createdSong: Song?,
    val createdAt: String,
    val updatedAt: String
)

enum class SubmissionStatus(val value: String, val label: String) {
    PENDING("pending", "در انتظار بررسی"),
    REVIEWING("reviewing", "در حال بررسی"),
    APPROVED("approved", "تأیید شده"),
    REJECTED("rejected", "رد شده"),
    PUBLISHED("published", "منتشر شده"),
    UNKNOWN("unknown", "نامشخص")
    
    companion object {
        fun fromString(value: String): SubmissionStatus = values().firstOrNull { it.value == value } ?: UNKNOWN
    }
}

@Serializable
data class PlayEvent(
    val id: Int,
    val song: Song,
    val quality: String,
    val playedAt: String
)

@Serializable
data class SongView(
    val id: Int,
    val song: Song,
    val viewedAt: String
)

@Serializable
data class HistoryResponse(
    val plays: List<PlayEvent>,
    val views: List<SongView>
)

@Serializable
data class PaginatedResponse<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
) {
    val hasNextPage: Boolean
        get() = next != null
    
    val hasPreviousPage: Boolean
        get() = previous != null
}

@Serializable
data class RelatedSongsResponse(
    val results: List<RelatedSong>
)

@Serializable
data class RelatedSong(
    val title: String,
    val slug: String,
    val artist: String,
    val coverUrl: String?,
    val duration: Int,
    val url: String
)

@Serializable
data class RandomSongResponse(
    val ok: Boolean,
    val slug: String?,
    val title: String?,
    val artist: String?,
    val stream: String?,
    val url: String?,
    val detail: String?
)

@Serializable
data class LikeResponse(
    val liked: Boolean,
    val count: Int,
    val countFa: String
)

@Serializable
data class CommentRequest(
    val body: String,
    val name: String? = null,
    val email: String? = null
)

@Serializable
data class CommentResponse(
    val ok: Boolean,
    val name: String?,
    val body: String?,
    val initial: String?,
    val url: String?,
    val error: String?
)

@Serializable
data class FollowResponse(
    val following: Boolean,
    val followerCount: Int
)

@Serializable
data class CategoryDetailResponse(
    val category: Category,
    val songs: PaginatedResponse<Song>,
    val children: List<Category>,
    val currentSort: String
)

@Serializable
data class HomeResponse(
    val homeSections: List<HomeSection>,
    val heroBanner: Banner?,
    val featuredSong: Song?,
    val latestSongs: List<Song>,
    val popularSongs: List<Song>,
    val sidebarCategories: List<Category>,
    val sidebarArtists: List<Artist>,
    val latestAlbums: List<Album>,
    val featuredPlaylists: List<Playlist>
)

@Serializable
data class StreamResponse(
    val streamUrl: String,
    val quality: String,
    val expiresIn: Int?
)

@Serializable
data class DownloadResponse(
    val downloadUrl: String,
    val filename: String,
    val quality: String
)

@Serializable
data class LyricsResponse(
    val lyrics: String?,
    val hasLyrics: Boolean
)

@Serializable
data class SearchResponse(
    val query: String,
    val results: PaginatedResponse<Song>,
    val categories: List<Category>,
    val artists: List<Artist>,
    val totalResults: Int
)

// Utility functions
private fun formatDuration(seconds: Long): String {
    return when {
        seconds >= 3600 -> String.format("%d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60)
        else -> String.format("%d:%02d", seconds / 60, seconds % 60)
    }
}

private fun formatDurationFa(seconds: Long): String {
    val formatted = formatDuration(seconds)
    return toPersianDigits(formatted)
}

private fun toPersianDigits(text: String): String {
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    return text.map { c ->
        if (c in '0'..'9') persianDigits[c - '0'] else c
    }.joinToString("")
}