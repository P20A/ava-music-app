package ir.avamusic.di

import android.content.Context
import androidx.room.Room
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.avamusic.core.common.Constants
import ir.avamusic.core.database.AppDatabase
import ir.avamusic.core.database.DatabaseModule
import ir.avamusic.core.datastore.DataStoreModule
import ir.avamusic.core.datastore.PreferencesRepository
import ir.avamusic.core.network.NetworkModule
import ir.avamusic.core.network.ApiService
import ir.avamusic.core.security.SecureStorage
import ir.avamusic.core.security.KeyStoreHelper
import ir.avamusic.core.security.BiometricAuthHelper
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
import ir.avamusic.data.repository.*
import ir.avamusic.domain.repository.*
import ir.avamusic.domain.usecase.*
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        remote: RemoteAuthDataSource,
        local: LocalAuthDataSource
    ): AuthRepository = AuthRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideUserRepository(
        remote: RemoteAuthDataSource,
        localAuth: LocalAuthDataSource,
        localFavorites: LocalFavoriteDataSource,
        localHistory: LocalHistoryDataSource,
        localFollows: LocalFollowDataSource
    ): UserRepository = UserRepositoryImpl(remote, localAuth, localFavorites, localHistory, localFollows)

    @Provides
    @Singleton
    fun provideSongRepository(
        remote: RemoteSongDataSource,
        local: LocalSongDataSource
    ): SongRepository = SongRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideArtistRepository(
        remote: RemoteArtistDataSource,
        local: LocalArtistDataSource
    ): ArtistRepository = ArtistRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideAlbumRepository(
        remote: RemoteAlbumDataSource,
        local: LocalAlbumDataSource
    ): AlbumRepository = AlbumRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideCategoryRepository(
        remote: RemoteCategoryDataSource,
        local: LocalCategoryDataSource
    ): CategoryRepository = CategoryRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun providePlaylistRepository(
        remote: RemotePlaylistDataSource,
        local: LocalPlaylistDataSource
    ): PlaylistRepository = PlaylistRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideHomeRepository(
        remote: RemoteHomeDataSource,
        local: LocalHomeDataSource
    ): HomeRepository = HomeRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideSearchRepository(
        remote: RemoteSearchDataSource,
        local: LocalSearchDataSource
    ): SearchRepository = SearchRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideSubmissionRepository(
        remote: RemoteSubmissionDataSource,
        local: LocalSubmissionDataSource
    ): SubmissionRepository = SubmissionRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideStaticPageRepository(
        remote: RemoteStaticPageDataSource,
        local: LocalStaticPageDataSource
    ): StaticPageRepository = StaticPageRepositoryImpl(remote, local)

    @Provides
    @Singleton
    fun provideContactRepository(remote: RemoteContactDataSource): ContactRepository = ContactRepositoryImpl(remote)

    @Provides
    @Singleton
    fun provideNewsletterRepository(remote: RemoteNewsletterDataSource): NewsletterRepository = NewsletterRepositoryImpl(remote)

    @Provides
    @Singleton
    fun provideSettingsRepository(local: LocalSettingsDataSource): SettingsRepository = SettingsRepositoryImpl(local)

    @Provides
    @Singleton
    fun provideDownloadRepository(local: LocalDownloadDataSource): DownloadRepository = DownloadRepositoryImpl(local)
}

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    // Auth Use Cases
    @Provides @Singleton fun provideLoginUseCase(repo: AuthRepository) = LoginUseCase(repo)
    @Provides @Singleton fun provideRegisterUseCase(repo: AuthRepository) = RegisterUseCase(repo)
    @Provides @Singleton fun provideRefreshTokenUseCase(repo: AuthRepository) = RefreshTokenUseCase(repo)
    @Provides @Singleton fun provideLogoutUseCase(repo: AuthRepository) = LogoutUseCase(repo)
    @Provides @Singleton fun providePasswordResetUseCase(repo: AuthRepository) = PasswordResetUseCase(repo)
    @Provides @Singleton fun providePasswordResetConfirmUseCase(repo: AuthRepository) = PasswordResetConfirmUseCase(repo)
    @Provides @Singleton fun providePasswordChangeUseCase(repo: AuthRepository) = PasswordChangeUseCase(repo)
    @Provides @Singleton fun provideGetCurrentUserUseCase(repo: AuthRepository) = GetCurrentUserUseCase(repo)
    @Provides @Singleton fun provideIsLoggedInUseCase(repo: AuthRepository) = IsLoggedInUseCase(repo)

    // User Use Cases
    @Provides @Singleton fun provideGetProfileUseCase(repo: UserRepository) = GetProfileUseCase(repo)
    @Provides @Singleton fun provideUpdateProfileUseCase(repo: UserRepository) = UpdateProfileUseCase(repo)
    @Provides @Singleton fun provideUploadAvatarUseCase(repo: UserRepository) = UploadAvatarUseCase(repo)
    @Provides @Singleton fun provideGetFavoritesUseCase(repo: UserRepository) = GetFavoritesUseCase(repo)
    @Provides @Singleton fun provideGetHistoryUseCase(repo: UserRepository) = GetHistoryUseCase(repo)
    @Provides @Singleton fun provideGetFollowedArtistsUseCase(repo: UserRepository) = GetFollowedArtistsUseCase(repo)
    @Provides @Singleton fun provideToggleFavoriteUseCase(repo: UserRepository) = ToggleFavoriteUseCase(repo)
    @Provides @Singleton fun provideToggleFollowArtistUseCase(repo: UserRepository) = ToggleFollowArtistUseCase(repo)
    @Provides @Singleton fun provideIsFavoriteUseCase(repo: UserRepository) = IsFavoriteUseCase(repo)
    @Provides @Singleton fun provideIsFollowingArtistUseCase(repo: UserRepository) = IsFollowingArtistUseCase(repo)

    // Song Use Cases
    @Provides @Singleton fun provideGetSongsUseCase(repo: SongRepository) = GetSongsUseCase(repo)
    @Provides @Singleton fun provideGetSongUseCase(repo: SongRepository) = GetSongUseCase(repo)
    @Provides @Singleton fun provideGetSongStreamUseCase(repo: SongRepository) = GetSongStreamUseCase(repo)
    @Provides @Singleton fun provideGetSongDownloadUseCase(repo: SongRepository) = GetSongDownloadUseCase(repo)
    @Provides @Singleton fun provideGetSongLyricsUseCase(repo: SongRepository) = GetSongLyricsUseCase(repo)
    @Provides @Singleton fun provideGetRelatedSongsUseCase(repo: SongRepository) = GetRelatedSongsUseCase(repo)
    @Provides @Singleton fun provideGetRandomSongUseCase(repo: SongRepository) = GetRandomSongUseCase(repo)
    @Provides @Singleton fun provideLikeSongUseCase(repo: SongRepository) = LikeSongUseCase(repo)
    @Provides @Singleton fun provideCommentSongUseCase(repo: SongRepository) = CommentSongUseCase(repo)
    @Provides @Singleton fun provideRecordPlayUseCase(repo: SongRepository) = RecordPlayUseCase(repo)
    @Provides @Singleton fun provideSearchSongsUseCase(repo: SongRepository) = SearchSongsUseCase(repo)

    // Artist Use Cases
    @Provides @Singleton fun provideGetArtistsUseCase(repo: ArtistRepository) = GetArtistsUseCase(repo)
    @Provides @Singleton fun provideGetArtistUseCase(repo: ArtistRepository) = GetArtistUseCase(repo)
    @Provides @Singleton fun provideGetArtistSongsUseCase(repo: ArtistRepository) = GetArtistSongsUseCase(repo)
    @Provides @Singleton fun provideGetArtistAlbumsUseCase(repo: ArtistRepository) = GetArtistAlbumsUseCase(repo)
    @Provides @Singleton fun provideFollowArtistUseCase(repo: ArtistRepository) = FollowArtistUseCase(repo)
    @Provides @Singleton fun provideGetFollowedArtistsUseCase(repo: ArtistRepository) = GetFollowedArtistsUseCase(repo)
    @Provides @Singleton fun provideSearchArtistsUseCase(repo: ArtistRepository) = SearchArtistsUseCase(repo)
    @Provides @Singleton fun provideGetArtistsByLetterUseCase(repo: ArtistRepository) = GetArtistsByLetterUseCase(repo)

    // Album Use Cases
    @Provides @Singleton fun provideGetAlbumsUseCase(repo: AlbumRepository) = GetAlbumsUseCase(repo)
    @Provides @Singleton fun provideGetAlbumUseCase(repo: AlbumRepository) = GetAlbumUseCase(repo)
    @Provides @Singleton fun provideRecordAlbumPlayUseCase(repo: AlbumRepository) = RecordAlbumPlayUseCase(repo)
    @Provides @Singleton fun provideGetAlbumsByArtistUseCase(repo: AlbumRepository) = GetAlbumsByArtistUseCase(repo)

    // Category Use Cases
    @Provides @Singleton fun provideGetCategoriesUseCase(repo: CategoryRepository) = GetCategoriesUseCase(repo)
    @Provides @Singleton fun provideGetCategoryUseCase(repo: CategoryRepository) = GetCategoryUseCase(repo)
    @Provides @Singleton fun provideGetRootCategoriesUseCase(repo: CategoryRepository) = GetRootCategoriesUseCase(repo)
    @Provides @Singleton fun provideGetCategoryChildrenUseCase(repo: CategoryRepository) = GetCategoryChildrenUseCase(repo)
    @Provides @Singleton fun provideGetFeaturedCategoriesUseCase(repo: CategoryRepository) = GetFeaturedCategoriesUseCase(repo)
    @Provides @Singleton fun provideSearchCategoriesUseCase(repo: CategoryRepository) = SearchCategoriesUseCase(repo)

    // Playlist Use Cases
    @Provides @Singleton fun provideGetPlaylistsUseCase(repo: PlaylistRepository) = GetPlaylistsUseCase(repo)
    @Provides @Singleton fun provideGetPlaylistUseCase(repo: PlaylistRepository) = GetPlaylistUseCase(repo)
    @Provides @Singleton fun provideRecordPlaylistPlayUseCase(repo: PlaylistRepository) = RecordPlaylistPlayUseCase(repo)
    @Provides @Singleton fun provideGetUserPlaylistsUseCase(repo: PlaylistRepository) = GetUserPlaylistsUseCase(repo)
    @Provides @Singleton fun provideGetFeaturedPlaylistsUseCase(repo: PlaylistRepository) = GetFeaturedPlaylistsUseCase(repo)

    // Home Use Cases
    @Provides @Singleton fun provideGetHomeDataUseCase(repo: HomeRepository) = GetHomeDataUseCase(repo)
    @Provides @Singleton fun provideGetHeroBannerUseCase(repo: HomeRepository) = GetHeroBannerUseCase(repo)
    @Provides @Singleton fun provideGetFeaturedSongUseCase(repo: HomeRepository) = GetFeaturedSongUseCase(repo)
    @Provides @Singleton fun provideGetLatestSongsUseCase(repo: HomeRepository) = GetLatestSongsUseCase(repo)
    @Provides @Singleton fun provideGetPopularSongsUseCase(repo: HomeRepository) = GetPopularSongsUseCase(repo)
    @Provides @Singleton fun provideGetSidebarCategoriesUseCase(repo: HomeRepository) = GetSidebarCategoriesUseCase(repo)
    @Provides @Singleton fun provideGetSidebarArtistsUseCase(repo: HomeRepository) = GetSidebarArtistsUseCase(repo)
    @Provides @Singleton fun provideGetLatestAlbumsUseCase(repo: HomeRepository) = GetLatestAlbumsUseCase(repo)
    @Provides @Singleton fun provideGetFeaturedPlaylistsUseCase(repo: HomeRepository) = GetFeaturedPlaylistsUseCase(repo)

    // Search Use Cases
    @Provides @Singleton fun provideSearchUseCase(repo: SearchRepository) = SearchUseCase(repo)
    @Provides @Singleton fun provideGetSearchSuggestionsUseCase(repo: SearchRepository) = GetSearchSuggestionsUseCase(repo)
    @Provides @Singleton fun provideGetRecentSearchesUseCase(repo: SearchRepository) = GetRecentSearchesUseCase(repo)
    @Provides @Singleton fun provideSaveRecentSearchUseCase(repo: SearchRepository) = SaveRecentSearchUseCase(repo)
    @Provides @Singleton fun provideClearRecentSearchesUseCase(repo: SearchRepository) = ClearRecentSearchesUseCase(repo)

    // Submission Use Cases
    @Provides @Singleton fun provideCreateSubmissionUseCase(repo: SubmissionRepository) = CreateSubmissionUseCase(repo)
    @Provides @Singleton fun provideGetSubmissionStatusUseCase(repo: SubmissionRepository) = GetSubmissionStatusUseCase(repo)
    @Provides @Singleton fun provideGetUserSubmissionsUseCase(repo: SubmissionRepository) = GetUserSubmissionsUseCase(repo)

    // Static Page Use Cases
    @Provides @Singleton fun provideGetStaticPageUseCase(repo: StaticPageRepository) = GetStaticPageUseCase(repo)
    @Provides @Singleton fun provideGetAboutPageUseCase(repo: StaticPageRepository) = GetAboutPageUseCase(repo)
    @Provides @Singleton fun provideGetContactPageUseCase(repo: StaticPageRepository) = GetContactPageUseCase(repo)

    // Contact Use Cases
    @Provides @Singleton fun provideSendContactUseCase(repo: ContactRepository) = SendContactUseCase(repo)

    // Newsletter Use Cases
    @Provides @Singleton fun provideSubscribeNewsletterUseCase(repo: NewsletterRepository) = SubscribeNewsletterUseCase(repo)

    // Settings Use Cases
    @Provides @Singleton fun provideGetThemeUseCase(repo: SettingsRepository) = GetThemeUseCase(repo)
    @Provides @Singleton fun provideSetThemeUseCase(repo: SettingsRepository) = SetThemeUseCase(repo)
    @Provides @Singleton fun provideGetLanguageUseCase(repo: SettingsRepository) = GetLanguageUseCase(repo)
    @Provides @Singleton fun provideSetLanguageUseCase(repo: SettingsRepository) = SetLanguageUseCase(repo)
    @Provides @Singleton fun provideGetDownloadQualityUseCase(repo: SettingsRepository) = GetDownloadQualityUseCase(repo)
    @Provides @Singleton fun provideSetDownloadQualityUseCase(repo: SettingsRepository) = SetDownloadQualityUseCase(repo)
    @Provides @Singleton fun provideGetAutoPlayUseCase(repo: SettingsRepository) = GetAutoPlayUseCase(repo)
    @Provides @Singleton fun provideSetAutoPlayUseCase(repo: SettingsRepository) = SetAutoPlayUseCase(repo)
    @Provides @Singleton fun provideGetShuffleUseCase(repo: SettingsRepository) = GetShuffleUseCase(repo)
    @Provides @Singleton fun provideSetShuffleUseCase(repo: SettingsRepository) = SetShuffleUseCase(repo)
    @Provides @Singleton fun provideGetRepeatModeUseCase(repo: SettingsRepository) = GetRepeatModeUseCase(repo)
    @Provides @Singleton fun provideSetRepeatModeUseCase(repo: SettingsRepository) = SetRepeatModeUseCase(repo)
    @Provides @Singleton fun provideGetNotificationsEnabledUseCase(repo: SettingsRepository) = GetNotificationsEnabledUseCase(repo)
    @Provides @Singleton fun provideSetNotificationsEnabledUseCase(repo: SettingsRepository) = SetNotificationsEnabledUseCase(repo)
    @Provides @Singleton fun provideGetCacheSizeUseCase(repo: SettingsRepository) = GetCacheSizeUseCase(repo)
    @Provides @Singleton fun provideClearCacheUseCase(repo: SettingsRepository) = ClearCacheUseCase(repo)
    @Provides @Singleton fun provideGetStorageUsageUseCase(repo: SettingsRepository) = GetStorageUsageUseCase(repo)
    @Provides @Singleton fun provideIsFirstLaunchUseCase(repo: SettingsRepository) = IsFirstLaunchUseCase(repo)
    @Provides @Singleton fun provideSetFirstLaunchCompleteUseCase(repo: SettingsRepository) = SetFirstLaunchCompleteUseCase(repo)
    @Provides @Singleton fun provideIsOnboardingCompleteUseCase(repo: SettingsRepository) = IsOnboardingCompleteUseCase(repo)
    @Provides @Singleton fun provideSetOnboardingCompleteUseCase(repo: SettingsRepository) = SetOnboardingCompleteUseCase(repo)

    // Download Use Cases
    @Provides @Singleton fun provideStartDownloadUseCase(repo: DownloadRepository) = StartDownloadUseCase(repo)
    @Provides @Singleton fun providePauseDownloadUseCase(repo: DownloadRepository) = PauseDownloadUseCase(repo)
    @Provides @Singleton fun provideResumeDownloadUseCase(repo: DownloadRepository) = ResumeDownloadUseCase(repo)
    @Provides @Singleton fun provideCancelDownloadUseCase(repo: DownloadRepository) = CancelDownloadUseCase(repo)
    @Provides @Singleton fun provideGetDownloadUseCase(repo: DownloadRepository) = GetDownloadUseCase(repo)
    @Provides @Singleton fun provideGetActiveDownloadsUseCase(repo: DownloadRepository) = GetActiveDownloadsUseCase(repo)
    @Provides @Singleton fun provideGetAllDownloadsUseCase(repo: DownloadRepository) = GetAllDownloadsUseCase(repo)
    @Provides @Singleton fun provideGetDownloadProgressUseCase(repo: DownloadRepository) = GetDownloadProgressUseCase(repo)
    @Provides @Singleton fun provideDeleteDownloadedFileUseCase(repo: DownloadRepository) = DeleteDownloadedFileUseCase(repo)
    @Provides @Singleton fun provideObserveDownloadProgressUseCase(repo: DownloadRepository) = ObserveDownloadProgressUseCase(repo)
    @Provides @Singleton fun provideObserveActiveDownloadsUseCase(repo: DownloadRepository) = ObserveActiveDownloadsUseCase(repo)
}