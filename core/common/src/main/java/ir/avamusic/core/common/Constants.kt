package ir.avamusic.core.common

import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import android.text.format.DateUtils
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Application constants
 */
object Constants {
    const val APP_NAME = "آوا موزیک"
    const val APP_NAME_EN = "AVA Music Archive"
    const val PACKAGE_NAME = "ir.avamusic.app"
    const val BASE_URL = "https://avamusic.ir/api/" // Replace with actual API base URL
    const val MEDIA_BASE_URL = "https://avamusic.ir/media/"
    const val IMAGE_BASE_URL = "https://avamusic.ir/static/images/"

    const val DEFAULT_PAGE_SIZE = 12
    const val MAX_SEARCH_HISTORY = 20
    const val MAX_PLAY_HISTORY = 100
    const val CACHE_DURATION_HOURS = 24
    const val AUDIO_PRELOAD_BUFFER_MS = 30000

    const val PREF_THEME = "theme"
    const val PREF_LANGUAGE = "language"
    const val PREF_DOWNLOAD_QUALITY = "download_quality"
    const val PREF_AUTO_PLAY = "auto_play"
    const val PREF_SHUFFLE = "shuffle"
    const val PREF_REPEAT_MODE = "repeat_mode"
    const val PREF_LAST_PLAYED_SONG = "last_played_song"
    const val PREF_PLAY_HISTORY = "play_history"
    const val PREF_SEARCH_HISTORY = "search_history"
    const val PREF_USER_TOKEN = "user_token"
    const val PREF_USER_REFRESH_TOKEN = "user_refresh_token"
    const val PREF_USER_PROFILE = "user_profile"
    const val PREF_FIRST_LAUNCH = "first_launch"
    const val PREF_ONBOARDING_COMPLETE = "onboarding_complete"

    const val THEME_DARK = "dark"
    const val THEME_LIGHT = "light"
    const val THEME_SYSTEM = "system"

    const val QUALITY_320 = "320"
    const val QUALITY_128 = "128"
    const val QUALITY_PREVIEW = "preview"
    const val QUALITY_INSTRUMENTAL = "instrumental"

    const val REPEAT_OFF = 0
    const val REPEAT_ALL = 1
    const val REPEAT_ONE = 2

    const val INTENT_EXTRA_SONG_SLUG = "song_slug"
    const val INTENT_EXTRA_ARTIST_SLUG = "artist_slug"
    const val INTENT_EXTRA_ALBUM_SLUG = "album_slug"
    const val INTENT_EXTRA_CATEGORY_SLUG = "category_slug"
    const val INTENT_EXTRA_PLAYLIST_SLUG = "playlist_slug"
    const val INTENT_EXTRA_QUALITY = "quality"
    const val INTENT_EXTRA_DEEP_LINK = "deep_link"

    const val NOTIFICATION_CHANNEL_PLAYER = "player_channel"
    const val NOTIFICATION_CHANNEL_DOWNLOADS = "downloads_channel"
    const val NOTIFICATION_ID_PLAYER = 1
    const val NOTIFICATION_ID_DOWNLOAD = 2

    const val WORK_TAG_SYNC_FAVORITES = "sync_favorites"
    const val WORK_TAG_SYNC_HISTORY = "sync_history"
    const val WORK_TAG_DOWNLOAD = "download_work"

    object Intents {
        const val ACTION_PLAY = "ir.avamusic.app.ACTION_PLAY"
        const val ACTION_PAUSE = "ir.avamusic.app.ACTION_PAUSE"
        const val ACTION_NEXT = "ir.avamusic.app.ACTION_NEXT"
        const val ACTION_PREVIOUS = "ir.avamusic.app.ACTION_PREVIOUS"
        const val ACTION_SEEK = "ir.avamusic.app.ACTION_SEEK"
        const val ACTION_SHUFFLE = "ir.avamusic.app.ACTION_SHUFFLE"
        const val ACTION_REPEAT = "ir.avamusic.app.ACTION_REPEAT"
    }
}

/**
 * Theme modes
 */
enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

/**
 * Audio quality options
 */
enum class AudioQuality(val value: String, val label: String, val bitrate: Int) {
    QUALITY_320(Constants.QUALITY_320, "۳۲۰ کیلوبیت", 320),
    QUALITY_128(Constants.QUALITY_128, "۱۲۸ کیلوبیت", 128),
    QUALITY_PREVIEW(Constants.QUALITY_PREVIEW, "پیش‌نمایش", 64),
    QUALITY_INSTRUMENTAL(Constants.QUALITY_INSTRUMENTAL, "بی‌کلام", 320)
}

/**
 * Repeat mode options
 */
enum class RepeatMode(val value: Int, val label: String) {
    OFF(Constants.REPEAT_OFF, "تکرار غیرفعال"),
    ALL(Constants.REPEAT_ALL, "تکرار همه"),
    ONE(Constants.REPEAT_ONE, "تکرار یک")
}

/**
 * Sort options for lists
 */
enum class SortOption(val value: String, val label: String) {
    NEWEST("newest", "جدیدترین"),
    OLDEST("oldest", "قدیمی‌ترین"),
    MOST_VIEWED("views", "پربازدیدترین"),
    MOST_PLAYED("popular", "پرپخش‌ترین"),
    MOST_DOWNLOADED("downloads", "پرینزولودترین"),
    TITLE_ASC("title", "عنوان (الف-ی)"),
    TITLE_DESC("-title", "عنوان (ی-الف)"),
    ARTIST("artist", "هنرمند")
}

/**
 * Result wrapper for operations
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable, val message: String? = null) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

/**
 * Pagination state
 */
data class PaginationState(
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalItems: Long = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = false
) {
    companion object {
        val EMPTY = PaginationState()
    }
}

/**
 * Resource wrapper for UI state
 */
sealed class Resource<T>(val data: T? = null, val message: String? = null) {
    class Success<T>(data: T) : Resource<T>(data)
    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
    class Loading<T>(data: T? = null) : Resource<T>(data)
}

/**
 * Network state
 */
sealed class NetworkState {
    object Connected : NetworkState()
    data class Disconnected(val reason: String? = null) : NetworkState()
    data class Metered(val isMetered: Boolean) : NetworkState()
}

/**
 * Media item for playlist/queue
 */
@kotlin.Parcelize
data class MediaQueueItem(
    val id: String,
    val title: String,
    val artist: String,
    val coverUrl: String?,
    val streamUrl: String,
    val duration: Long,
    val quality: String = Constants.QUALITY_320,
    val songSlug: String,
    val artistSlug: String?
) : Parcelable

/**
 * Deep link types
 */
sealed class DeepLink {
    data class Song(val slug: String) : DeepLink()
    data class Artist(val slug: String) : DeepLink()
    data class Album(val slug: String) : DeepLink()
    data class Category(val slug: String) : DeepLink()
    data class Playlist(val slug: String) : DeepLink()
    data class Search(val query: String) : DeepLink()
    data class Profile : DeepLink()
    data class Settings : DeepLink()
    data class Submissions : DeepLink()
    object Home : DeepLink()
    object Unknown : DeepLink()
}

/**
 * Format duration to mm:ss or hh:mm:ss
 */
fun formatDuration(seconds: Long): String {
    return when {
        seconds >= 3600 -> String.format("%d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60)
        else -> String.format("%d:%02d", seconds / 60, seconds % 60)
    }
}

/**
 * Format duration using Persian/Arabic-Indic digits
 */
fun formatDurationFa(seconds: Long): String {
    val formatted = formatDuration(seconds)
    return toPersianDigits(formatted)
}

/**
 * Format number with Persian/Arabic-Indic digits
 */
fun toPersianDigits(input: String): String {
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    return input.map { c ->
        if (c in '0'..'9') persianDigits[c - '0'] else c
    }.joinToString("")
}

/**
 * Format number with Persian digits
 */
fun Long.toPersianString(): String = toPersianDigits(toString())

fun Int.toPersianString(): String = toPersianDigits(toString())

/**
 * Format file size
 */
fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "${bytes} بایت"
        bytes < 1024 * 1024 -> "${(bytes / 1024.0).roundToInt()} کیلوبایت"
        bytes < 1024 * 1024 * 1024 -> String.format("%.1f مگابایت", bytes / (1024.0 * 1024))
        else -> String.format("%.1f گیگابایت", bytes / (1024.0 * 1024 * 1024))
    }
}

/**
 * Format relative time (e.g., "۲ ساعت پیش")
 */
fun formatRelativeTime(timestamp: Long, context: Context): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < DateUtils.MINUTE_IN_MILLIS -> "لحظاتی پیش"
        diff < DateUtils.HOUR_IN_MILLIS -> "${(diff / DateUtils.MINUTE_IN_MILLIS).toPersianString()} دقیقه پیش"
        diff < DateUtils.DAY_IN_MILLIS -> "${(diff / DateUtils.HOUR_IN_MILLIS).toPersianString()} ساعت پیش"
        diff < DateUtils.WEEK_IN_MILLIS -> "${(diff / DateUtils.DAY_IN_MILLIS).toPersianString()} روز پیش"
        else -> android.text.format.DateFormat.format("yyyy/MM/dd", timestamp).toString().toPersianDigits()
    }
}

/**
 * Normalize Persian/Arabic text
 */
fun normalizePersianText(text: String): String {
    return text
        .replace("ي", "ی")
        .replace("ك", "ک")
        .replace("َ", "")
        .replace("ُ", "")
        .replace("ِ", "")
        .replace("ً", "")
        .replace("ٌ", "")
        .replace("ٍ", "")
        .replace("ْ", "")
        .replace("ّ", "")
        .trim()
}

/**
 * Generate slug from title
 */
fun generateSlug(title: String): String {
    return Normalizer.normalize(title, Normalizer.Form.NFKD)
        .replace(Regex("[^\\p{L}\\p{N}\\s-]"), "")
        .replace(Regex("\\s+"), "-")
        .replace(Regex("-+"), "-")
        .trim('-')
        .lowercase(Locale.ROOT)
}

/**
 * Check if network is available
 */
fun isNetworkAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
    val network = connectivityManager.activeNetwork
    return network != null
}

/**
 * Check if on metered network
 */
fun isMeteredNetwork(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
    return connectivityManager.isActiveNetworkMetered
}

/**
 * Get screen width in dp
 */
fun getScreenWidthDp(context: Context): Int {
    val displayMetrics = context.resources.displayMetrics
    return (displayMetrics.widthPixels / displayMetrics.density).roundToInt()
}

/**
 * Get screen height in dp
 */
fun getScreenHeightDp(context: Context): Int {
    val displayMetrics = context.resources.displayMetrics
    return (displayMetrics.heightPixels / displayMetrics.density).roundToInt()
}

/**
 * Check if device is tablet
 */
fun isTablet(context: Context): Boolean {
    return (context.resources.configuration.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK) >= Configuration.SCREENLAYOUT_SIZE_LARGE
}

/**
 * Check if RTL layout
 */
fun isRtl(context: Context): Boolean {
    return context.resources.configuration.layoutDirection == Configuration.LAYOUT_DIRECTION_RTL
}

/**
 * Hide keyboard
 */
fun hideKeyboard(context: Context, view: android.view.View) {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
    imm.hideSoftInputFromWindow(view.windowToken, 0)
}

/**
 * Show keyboard
 */
fun showKeyboard(context: Context, view: android.view.View) {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
    view.requestFocus()
    imm.showSoftInput(view, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
}

/**
 * Copy text to clipboard
 */
fun copyToClipboard(context: Context, text: String, label: String = "کپی شده") {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clip = android.content.ClipData.newPlainText(label, text)
    clipboard.primaryClip = clip
}

/**
 * Open URL in browser
 */
fun openUrl(context: Context, url: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url))
    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

/**
 * Share content
 */
fun shareContent(context: Context, title: String, text: String, url: String? = null) {
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND)
    intent.type = "text/plain"
    intent.putExtra(android.content.Intent.EXTRA_SUBJECT, title)
    val shareText = if (url != null) "$text\n$url" else text
    intent.putExtra(android.content.Intent.EXTRA_TEXT, shareText)
    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(android.content.Intent.createChooser(intent, "اشتراک‌گذاری"))
}

/**
 * Debounce function
 */
fun <T> debounce(delayMs: Long, action: suspend (T) -> Unit): (T) -> Unit {
    var job: kotlinx.coroutines.Job? = null
    return { value ->
        job?.cancel()
        job = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            kotlinx.coroutines.delay(delayMs)
            action(value)
        }
    }
}

/**
 * Throttle function
 */
fun <T> throttle(intervalMs: Long, action: suspend (T) -> Unit): (T) -> Unit {
    var lastRun = 0L
    return { value ->
        val now = System.currentTimeMillis()
        if (now - lastRun >= intervalMs) {
            lastRun = now
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                action(value)
            }
        }
    }
}

/**
 * Safe string access
 */
fun String?.orEmpty(): String = this ?: ""

/**
 * Safe string null check
 */
fun String?.isNullOrBlank(): Boolean = this.isNullOrBlank()

/**
 * Convert to Int safely
 */
fun String?.toIntOrDefault(default: Int = 0): Int = this?.toIntOrNull() ?: default

/**
 * Convert to Long safely
 */
fun String?.toLongOrDefault(default: Long = 0L): Long = this?.toLongOrNull() ?: default

/**
 * Parse boolean from string
 */
fun String?.toBooleanOrDefault(default: Boolean = false): Boolean = this?.toBoolean() ?: default