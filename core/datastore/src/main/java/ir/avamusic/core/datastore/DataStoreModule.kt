package ir.avamusic.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.getString
import androidx.datastore.preferences.core.getBoolean
import androidx.datastore.preferences.core.getInt
import androidx.datastore.preferences.core.getLong
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.avamusic.core.common.Constants
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.preferencesDataStore(Constants.PREF_FILE_NAME)
    }

    @Provides
    @Singleton
    fun providePreferencesRepository(dataStore: DataStore<Preferences>): PreferencesRepository {
        return DataStorePreferencesRepository(dataStore)
    }
}

/**
 * Preferences repository implementation using DataStore
 */
class DataStorePreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : PreferencesRepository {

    // String keys
    private val themeKey = stringPreferencesKey(Constants.PREF_THEME)
    private val languageKey = stringPreferencesKey(Constants.PREF_LANGUAGE)
    private val downloadQualityKey = stringPreferencesKey(Constants.PREF_DOWNLOAD_QUALITY)
    private val userTokenKey = stringPreferencesKey(Constants.PREF_USER_TOKEN)
    private val userRefreshTokenKey = stringPreferencesKey(Constants.PREF_USER_REFRESH_TOKEN)
    private val userProfileKey = stringPreferencesKey(Constants.PREF_USER_PROFILE)
    private val lastPlayedSongKey = stringPreferencesKey(Constants.PREF_LAST_PLAYED_SONG)
    private val playHistoryKey = stringPreferencesKey(Constants.PREF_PLAY_HISTORY)
    private val searchHistoryKey = stringPreferencesKey(Constants.PREF_SEARCH_HISTORY)

    // Boolean keys
    private val autoPlayKey = booleanPreferencesKey(Constants.PREF_AUTO_PLAY)
    private val shuffleKey = booleanPreferencesKey(Constants.PREF_SHUFFLE)
    private val firstLaunchKey = booleanPreferencesKey(Constants.PREF_FIRST_LAUNCH)
    private val onboardingCompleteKey = booleanPreferencesKey(Constants.PREF_ONBOARDING_COMPLETE)

    // Int keys
    private val repeatModeKey = intPreferencesKey(Constants.PREF_REPEAT_MODE)

    // Long keys
    // None for now

    override suspend fun getString(key: String): String? {
        return dataStore.data
            .map { preferences ->
                when (key) {
                    Constants.PREF_THEME -> preferences[themeKey]
                    Constants.PREF_LANGUAGE -> preferences[languageKey]
                    Constants.PREF_DOWNLOAD_QUALITY -> preferences[downloadQualityKey]
                    Constants.PREF_USER_TOKEN -> preferences[userTokenKey]
                    Constants.PREF_USER_REFRESH_TOKEN -> preferences[userRefreshTokenKey]
                    Constants.PREF_USER_PROFILE -> preferences[userProfileKey]
                    Constants.PREF_LAST_PLAYED_SONG -> preferences[lastPlayedSongKey]
                    Constants.PREF_PLAY_HISTORY -> preferences[playHistoryKey]
                    Constants.PREF_SEARCH_HISTORY -> preferences[searchHistoryKey]
                    else -> null
                }
            }
            .first()
    }

    override suspend fun putString(key: String, value: String) {
        dataStore.edit { preferences ->
            when (key) {
                Constants.PREF_THEME -> preferences[themeKey] = value
                Constants.PREF_LANGUAGE -> preferences[languageKey] = value
                Constants.PREF_DOWNLOAD_QUALITY -> preferences[downloadQualityKey] = value
                Constants.PREF_USER_TOKEN -> preferences[userTokenKey] = value
                Constants.PREF_USER_REFRESH_TOKEN -> preferences[userRefreshTokenKey] = value
                Constants.PREF_USER_PROFILE -> preferences[userProfileKey] = value
                Constants.PREF_LAST_PLAYED_SONG -> preferences[lastPlayedSongKey] = value
                Constants.PREF_PLAY_HISTORY -> preferences[playHistoryKey] = value
                Constants.PREF_SEARCH_HISTORY -> preferences[searchHistoryKey] = value
            }
        }
    }

    override suspend fun remove(key: String) {
        dataStore.edit { preferences ->
            when (key) {
                Constants.PREF_THEME -> preferences.remove(themeKey)
                Constants.PREF_LANGUAGE -> preferences.remove(languageKey)
                Constants.PREF_DOWNLOAD_QUALITY -> preferences.remove(downloadQualityKey)
                Constants.PREF_USER_TOKEN -> preferences.remove(userTokenKey)
                Constants.PREF_USER_REFRESH_TOKEN -> preferences.remove(userRefreshTokenKey)
                Constants.PREF_USER_PROFILE -> preferences.remove(userProfileKey)
                Constants.PREF_LAST_PLAYED_SONG -> preferences.remove(lastPlayedSongKey)
                Constants.PREF_PLAY_HISTORY -> preferences.remove(playHistoryKey)
                Constants.PREF_SEARCH_HISTORY -> preferences.remove(searchHistoryKey)
            }
        }
    }

    override suspend fun getBoolean(key: String, default: Boolean): Boolean {
        return dataStore.data
            .map { preferences ->
                when (key) {
                    Constants.PREF_AUTO_PLAY -> preferences[autoPlayKey] ?: default
                    Constants.PREF_SHUFFLE -> preferences[shuffleKey] ?: default
                    Constants.PREF_FIRST_LAUNCH -> preferences[firstLaunchKey] ?: default
                    Constants.PREF_ONBOARDING_COMPLETE -> preferences[onboardingCompleteKey] ?: default
                    else -> default
                }
            }
            .first()
    }

    override suspend fun putBoolean(key: String, value: Boolean) {
        dataStore.edit { preferences ->
            when (key) {
                Constants.PREF_AUTO_PLAY -> preferences[autoPlayKey] = value
                Constants.PREF_SHUFFLE -> preferences[shuffleKey] = value
                Constants.PREF_FIRST_LAUNCH -> preferences[firstLaunchKey] = value
                Constants.PREF_ONBOARDING_COMPLETE -> preferences[onboardingCompleteKey] = value
            }
        }
    }

    override suspend fun getInt(key: String, default: Int): Int {
        return dataStore.data
            .map { preferences ->
                when (key) {
                    Constants.PREF_REPEAT_MODE -> preferences[repeatModeKey] ?: default
                    else -> default
                }
            }
            .first()
    }

    override suspend fun putInt(key: String, value: Int) {
        dataStore.edit { preferences ->
            when (key) {
                Constants.PREF_REPEAT_MODE -> preferences[repeatModeKey] = value
            }
        }
    }

    override suspend fun getLong(key: String, default: Long): Long {
        return default // No long keys defined yet
    }

    override suspend fun putLong(key: String, value: Long) {
        // No long keys defined yet
    }

    // Convenience methods for typed access
    suspend fun getTheme(): String = getString(Constants.PREF_THEME) ?: Constants.THEME_DARK
    suspend fun setTheme(theme: String) = putString(Constants.PREF_THEME, theme)

    suspend fun getLanguage(): String = getString(Constants.PREF_LANGUAGE) ?: "fa"
    suspend fun setLanguage(language: String) = putString(Constants.PREF_LANGUAGE, language)

    suspend fun getDownloadQuality(): String = getString(Constants.PREF_DOWNLOAD_QUALITY) ?: Constants.QUALITY_320
    suspend fun setDownloadQuality(quality: String) = putString(Constants.PREF_DOWNLOAD_QUALITY, quality)

    suspend fun getAutoPlay(): Boolean = getBoolean(Constants.PREF_AUTO_PLAY, true)
    suspend fun setAutoPlay(autoPlay: Boolean) = putBoolean(Constants.PREF_AUTO_PLAY, autoPlay)

    suspend fun getShuffle(): Boolean = getBoolean(Constants.PREF_SHUFFLE, false)
    suspend fun setShuffle(shuffle: Boolean) = putBoolean(Constants.PREF_SHUFFLE, shuffle)

    suspend fun getRepeatMode(): Int = getInt(Constants.PREF_REPEAT_MODE, Constants.REPEAT_OFF)
    suspend fun setRepeatMode(mode: Int) = putInt(Constants.PREF_REPEAT_MODE, mode)

    suspend fun isFirstLaunch(): Boolean = getBoolean(Constants.PREF_FIRST_LAUNCH, true)
    suspend fun setFirstLaunchComplete() = putBoolean(Constants.PREF_FIRST_LAUNCH, false)

    suspend fun isOnboardingComplete(): Boolean = getBoolean(Constants.PREF_ONBOARDING_COMPLETE, false)
    suspend fun setOnboardingComplete() = putBoolean(Constants.PREF_ONBOARDING_COMPLETE, true)

    suspend fun getLastPlayedSong(): String? = getString(Constants.PREF_LAST_PLAYED_SONG)
    suspend fun setLastPlayedSong(songJson: String) = putString(Constants.PREF_LAST_PLAYED_SONG, songJson)

    suspend fun getPlayHistory(): String? = getString(Constants.PREF_PLAY_HISTORY)
    suspend fun setPlayHistory(historyJson: String) = putString(Constants.PREF_PLAY_HISTORY, historyJson)

    suspend fun getSearchHistory(): String? = getString(Constants.PREF_SEARCH_HISTORY)
    suspend fun setSearchHistory(historyJson: String) = putString(Constants.PREF_SEARCH_HISTORY, historyJson)
}

/**
 * Flow extensions for DataStore
 */
fun DataStore<Preferences>.stringPreferencesFlow(key: String): kotlinx.coroutines.flow.Flow<String?> {
    return data.map { it.getString(key) }
}

fun DataStore<Preferences>.booleanPreferencesFlow(key: String, default: Boolean): kotlinx.coroutines.flow.Flow<Boolean> {
    return data.map { it.getBoolean(key, default) }
}

fun DataStore<Preferences>.intPreferencesFlow(key: String, default: Int): kotlinx.coroutines.flow.Flow<Int> {
    return data.map { it.getInt(key, default) }
}