package ir.avamusic.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import ir.avamusic.core.common.Constants
import ir.avamusic.core.common.toPersianDigits
import ir.avamusic.core.designsystem.AvaButtons
import ir.avamusic.core.designsystem.AvaColors
import ir.avamusic.core.designsystem.AvaSpacing
import ir.avamusic.core.designsystem.AvaTypography
import ir.avamusic.core.navigation.Destination
import ir.avamusic.domain.model.AudioQuality
import ir.avamusic.domain.model.RepeatMode
import ir.avamusic.domain.usecase.GetThemeUseCase
import ir.avamusic.domain.usecase.SetThemeUseCase
import ir.avamusic.domain.usecase.GetLanguageUseCase
import ir.avamusic.domain.usecase.SetLanguageUseCase
import ir.avamusic.domain.usecase.GetDownloadQualityUseCase
import ir.avamusic.domain.usecase.SetDownloadQualityUseCase
import ir.avamusic.domain.usecase.GetAutoPlayUseCase
import ir.avamusic.domain.usecase.SetAutoPlayUseCase
import ir.avamusic.domain.usecase.GetShuffleUseCase
import ir.avamusic.domain.usecase.SetShuffleUseCase
import ir.avamusic.domain.usecase.GetRepeatModeUseCase
import ir.avamusic.domain.usecase.SetRepeatModeUseCase
import ir.avamusic.domain.usecase.GetNotificationsEnabledUseCase
import ir.avamusic.domain.usecase.SetNotificationsEnabledUseCase
import ir.avamusic.domain.usecase.GetCacheSizeUseCase
import ir.avamusic.domain.usecase.ClearCacheUseCase
import ir.avamusic.domain.usecase.GetStorageUsageUseCase
import ir.avamusic.domain.usecase.IsFirstLaunchUseCase
import ir.avamusic.domain.usecase.SetFirstLaunchCompleteUseCase
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import javax.inject.Inject

@AndroidEntryPoint
class SettingsViewModel @Inject constructor(
    private val getThemeUseCase: GetThemeUseCase,
    private val setThemeUseCase: SetThemeUseCase,
    private val getLanguageUseCase: GetLanguageUseCase,
    private val setLanguageUseCase: SetLanguageUseCase,
    private val getDownloadQualityUseCase: GetDownloadQualityUseCase,
    private val setDownloadQualityUseCase: SetDownloadQualityUseCase,
    private val getAutoPlayUseCase: GetAutoPlayUseCase,
    private val setAutoPlayUseCase: SetAutoPlayUseCase,
    private val getShuffleUseCase: GetShuffleUseCase,
    private val setShuffleUseCase: SetShuffleUseCase,
    private val getRepeatModeUseCase: GetRepeatModeUseCase,
    private val setRepeatModeUseCase: SetRepeatModeUseCase,
    private val getNotificationsEnabledUseCase: GetNotificationsEnabledUseCase,
    private val setNotificationsEnabledUseCase: SetNotificationsEnabledUseCase,
    private val getCacheSizeUseCase: GetCacheSizeUseCase,
    private val clearCacheUseCase: ClearCacheUseCase,
    private val getStorageUsageUseCase: GetStorageUsageUseCase,
    private val isFirstLaunchUseCase: IsFirstLaunchUseCase,
    private val setFirstLaunchCompleteUseCase: SetFirstLaunchCompleteUseCase
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.lifecycle.MutableStateFlow(SettingsUiState())
    val uiState: androidx.lifecycle.StateFlow<SettingsUiState> = _uiState

    data class SettingsUiState(
        val theme: String = Constants.THEME_SYSTEM,
        val language: String = "fa",
        val downloadQuality: AudioQuality = AudioQuality.HIGH,
        val autoPlay: Boolean = true,
        val shuffle: Boolean = false,
        val repeatMode: RepeatMode = RepeatMode.OFF,
        val notificationsEnabled: Boolean = true,
        val cacheSize: Long = 0,
        val storageUsage: ir.avamusic.domain.repository.StorageUsage = ir.avamusic.domain.repository.StorageUsage(0, 0, 0, 0, 0),
        val isLoading: Boolean = false
    )

    init {
        loadSettings()
    }

    fun loadSettings() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val theme = getThemeUseCase()
            val language = getLanguageUseCase()
            val downloadQuality = getDownloadQualityUseCase()
            val autoPlay = getAutoPlayUseCase()
            val shuffle = getShuffleUseCase()
            val repeatMode = getRepeatModeUseCase()
            val notifications = getNotificationsEnabledUseCase()
            val cacheSize = getCacheSizeUseCase()
            val storage = getStorageUsageUseCase()
            
            _uiState.value = _uiState.value.copy(
                theme = theme,
                language = language,
                downloadQuality = downloadQuality,
                autoPlay = autoPlay,
                shuffle = shuffle,
                repeatMode = repeatMode,
                notificationsEnabled = notifications,
                cacheSize = cacheSize,
                storageUsage = storage,
                isLoading = false
            )
        }
    }

    fun setTheme(theme: String) {
        setThemeUseCase(theme)
        _uiState.value = _uiState.value.copy(theme = theme)
    }

    fun setLanguage(language: String) {
        setLanguageUseCase(language)
        _uiState.value = _uiState.value.copy(language = language)
    }

    fun setDownloadQuality(quality: AudioQuality) {
        setDownloadQualityUseCase(quality)
        _uiState.value = _uiState.value.copy(downloadQuality = quality)
    }

    fun setAutoPlay(enabled: Boolean) {
        setAutoPlayUseCase(enabled)
        _uiState.value = _uiState.value.copy(autoPlay = enabled)
    }

    fun setShuffle(enabled: Boolean) {
        setShuffleUseCase(enabled)
        _uiState.value = _uiState.value.copy(shuffle = enabled)
    }

    fun setRepeatMode(mode: RepeatMode) {
        setRepeatModeUseCase(mode)
        _uiState.value = _uiState.value.copy(repeatMode = mode)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        setNotificationsEnabledUseCase(enabled)
        _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
    }

    fun clearCache() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val result = clearCacheUseCase()
            result.fold(
                onSuccess = { loadSettings() },
                onError = { /* Show error */ },
                onLoading = {}
            )
        }
    }
}

@Composable
fun SettingsScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    if (uiState.isLoading) {
        ir.avamusic.core.designsystem.AvaLoading.FullScreen("در حال بارگذاری تنظیمات...")
        return
    }
    
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
        ) {
            // Appearance section
            SettingsSection(title = "نمایش") {
                SettingsItem(
                    title = "تم",
                    subtitle = when (uiState.theme) {
                        Constants.THEME_DARK -> "تیره"
                        Constants.THEME_LIGHT -> "روشن"
                        else -> "سیستم"
                    },
                    icon = androidx.compose.material.icons.Icons.Filled.Palette,
                    onClick = { /* Show theme dialog */ }
                )
                
                SettingsItem(
                    title = "زبان",
                    subtitle = when (uiState.language) {
                        "fa" -> "فارسی"
                        "en" -> "English"
                        else -> uiState.language
                    },
                    icon = androidx.compose.material.icons.Icons.Filled.Language,
                    onClick = { /* Show language dialog */ }
                )
            }
            
            // Playback section
            SettingsSection(title = "پخش") {
                SettingsItem(
                    title = "کیفیت دانلود پیش‌فرض",
                    subtitle = uiState.downloadQuality.label,
                    icon = androidx.compose.material.icons.Icons.Filled.HighQuality,
                    onClick = { /* Show quality dialog */ }
                )
                
                SettingsItem(
                    title = "پخش خودکار",
                    subtitle = if (uiState.autoPlay) "فعال" else "غیرفعال",
                    icon = androidx.compose.material.icons.Icons.Filled.Autoplay,
                    trailing = {
                        Switch(
                            checked = uiState.autoPlay,
                            onCheckedChange = { viewModel.setAutoPlay(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                )
                
                SettingsItem(
                    title = "پخش تصادفی",
                    subtitle = if (uiState.shuffle) "فعال" else "غیرفعال",
                    icon = androidx.compose.material.icons.Icons.Filled.Shuffle,
                    trailing = {
                        Switch(
                            checked = uiState.shuffle,
                            onCheckedChange = { viewModel.setShuffle(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                )
                
                SettingsItem(
                    title = "حالت تکرار",
                    subtitle = when (uiState.repeatMode) {
                        RepeatMode.OFF -> "غیرفعال"
                        RepeatMode.ALL -> "همه"
                        RepeatMode.ONE -> "یک آهنگ"
                    },
                    icon = androidx.compose.material.icons.Icons.Filled.Repeat,
                    onClick = { /* Show repeat mode dialog */ }
                )
            }
            
            // Notifications section
            SettingsSection(title = "اعلان‌ها") {
                SettingsItem(
                    title = "اعلان‌ها",
                    subtitle = if (uiState.notificationsEnabled) "فعال" else "غیرفعال",
                    icon = androidx.compose.material.icons.Icons.Filled.Notifications,
                    trailing = {
                        Switch(
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = { viewModel.setNotificationsEnabled(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                )
            }
            
            // Storage section
            SettingsSection(title = "حافظه") {
                SettingsItem(
                    title = "حجم کش",
                    subtitle = formatFileSize(uiState.cacheSize),
                    icon = androidx.compose.material.icons.Icons.Filled.Storage,
                    onClick = { viewModel.clearCache() }
                )
                
                SettingsItem(
                    title = "فضای ذخیره‌سازی",
                    subtitle = "${formatFileSize(uiState.storageUsage.availableSpace)} آزاد از ${formatFileSize(uiState.storageUsage.totalSpace)}",
                    icon = androidx.compose.material.icons.Icons.Filled.SdStorage
                )
            }
            
            // About section
            SettingsSection(title = "درباره") {
                SettingsItem(
                    title = "نسخه برنامه",
                    subtitle = "۱.۰.۰",
                    icon = androidx.compose.material.icons.Icons.Filled.Info
                )
                
                SettingsItem(
                    title = "شرایط استفاده",
                    icon = androidx.compose.material.icons.Icons.Filled.Description
                )
                
                SettingsItem(
                    title = "حریم خصوصی",
                    icon = androidx.compose.material.icons.Icons.Filled.PrivacyTip
                )
                
                SettingsItem(
                    title = "تماس با ما",
                    icon = androidx.compose.material.icons.Icons.Filled.ContactMail
                )
            }
        }
        .padding(AvaSpacing.MD)
        .padding(bottom = 100.dp)
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ir.avamusic.core.designsystem.AvaShapes.Medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = toPersianDigits(title),
                style = AvaTypography.TitleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AvaSpacing.MD)
            )
            
            androidx.compose.foundation.layout.Divider(
                modifier = Modifier.padding(horizontal = AvaSpacing.MD)
            )
            
            content()
        }
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String = "",
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val modifier = if (onClick != null) Modifier.fillMaxWidth().clickable(onClick = onClick) else Modifier.fillMaxWidth()
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(AvaSpacing.MD),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(AvaSpacing.MD))
            Column {
                Text(
                    text = toPersianDigits(title),
                    style = AvaTypography.BodyMedium
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = toPersianDigits(subtitle),
                        style = AvaTypography.BodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        trailing?.invoke()
        
        if (onClick != null && trailing == null) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ChevronLeft,
                contentDescription = "بیشتر",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "${bytes} بایت"
        bytes < 1024 * 1024 -> "${(bytes / 1024.0).roundToInt()} کیلوبایت"
        bytes < 1024 * 1024 * 1024 -> String.format("%.1f مگابایت", bytes / (1024.0 * 1024))
        else -> String.format("%.1f گیگابایت", bytes / (1024.0 * 1024 * 1024))
    }
}