# آوا موزیک (Ava Music) - Native Android Application

A production-ready native Android application for the Persian music archive website **آوا موزیک** (Ava Music Archive).

## Overview

This project is a complete native Android implementation of the Django-based Ava Music Archive website. It preserves all the original features, design language, and functionality while providing a truly native mobile experience.

### Key Features

- **Music Streaming**: Full audio playback with 128/320 kbps quality, preview, and instrumental versions
- **Persistent Mini-Player**: Always-accessible audio dock with play history, shuffle, repeat
- **Song Discovery**: Browse songs, albums, artists, categories, and playlists
- **Search**: Full-text search with filters and sorting
- **User Authentication**: Login, register, password reset, profile management
- **Social Features**: Like songs, follow artists, create playlists
- **Submissions**: Submit music for publication
- **Offline Support**: Caching, downloads, offline playback
- **Dark/Light Theme**: System-aware theming matching the website
- **RTL Support**: Full Persian RTL layout
- **Accessibility**: TalkBack support, font scaling

## Technology Stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin 1.9+ |
| UI Framework | Jetpack Compose (Material 3) |
| Architecture | MVVM + Clean Architecture |
| Dependency Injection | Hilt |
| Navigation | Navigation Compose |
| Networking | Retrofit + OkHttp + Kotlin Serialization |
| Local Database | Room |
| Preferences | DataStore |
| Image Loading | Coil |
| Audio Playback | Media3/ExoPlayer |
| Background Tasks | WorkManager |
| Secure Storage | EncryptedSharedPreferences + Android Keystore |
| Biometric Auth | BiometricPrompt |
| Testing | JUnit, MockK, Compose UI Testing |

## Project Structure

```
AvaMusic/
├── app/                          # Main application module
├── core/
│   ├── common/                   # Constants, extensions, utilities
│   ├── network/                  # Retrofit, API service, interceptors
│   ├── database/                 # Room database, entities, DAOs
│   ├── datastore/                # DataStore preferences
│   ├── designsystem/             # Colors, typography, components
│   ├── navigation/               # Navigation graph, deep links
│   └── security/                 # Encrypted storage, biometric, keystore
├── domain/
│   ├── model/                    # Domain models (pure Kotlin)
│   ├── repository/               # Repository interfaces
│   └── usecase/                  # Business logic use cases
├── data/
│   ├── remote/                   # API implementations
│   ├── local/                    # Room/DataStore implementations
│   └── repository/               # Repository implementations
├── feature/
│   ├── authentication/           # Login, register, password reset
│   ├── home/                     # Home screen with sections
│   ├── music/                    # Song list, detail, player
│   ├── artists/                  # Artist list, detail, follow
│   ├── albums/                   # Album list, detail
│   ├── categories/               # Category list, detail
│   ├── playlists/                # Playlist list, detail
│   ├── profile/                  # Profile, favorites, history
│   ├── settings/                 # App settings
│   ├── search/                   # Search with suggestions
│   └── submissions/              # Music submissions
└── di/                           # Hilt dependency injection
```

## Requirements

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34 (compile), min SDK 24 (Android 7.0)
- Gradle 8.5+

## Setup

1. Clone the repository
2. Open in Android Studio
3. Configure API base URL in `core/network/src/main/java/ir/avamusic/core/network/NetworkModule.kt`
4. Add your keystore credentials to `local.properties` or environment variables:
   ```properties
   KEYSTORE_PATH=path/to/keystore.jks
   KEYSTORE_PASSWORD=your_password
   KEY_ALIAS=your_alias
   KEY_PASSWORD=your_password
   ```
5. Sync Gradle and build

## Configuration

### API Endpoints

The app expects a Django REST API with the following endpoints (matching the original website):

- **Auth**: `/api/auth/login/`, `/api/auth/register/`, `/api/auth/refresh/`, etc.
- **Songs**: `/api/songs/`, `/api/songs/{slug}/`, `/api/songs/{slug}/stream/`, etc.
- **Artists**: `/api/artists/`, `/api/artists/{slug}/`, etc.
- **Albums**: `/api/albums/`, `/api/albums/{slug}/`, etc.
- **Categories**: `/api/categories/`, `/api/categories/{slug}/`, etc.
- **Playlists**: `/api/playlists/`, `/api/playlists/{slug}/`, etc.
- **Search**: `/api/search/`
- **User**: `/api/users/profile/`, `/api/users/favorites/`, etc.
- **Submissions**: `/api/submissions/`, `/api/submissions/status/{token}/`
- **Home**: `/api/home/`
- **Pages**: `/api/pages/{slug}/`

### Theme Colors

The app uses the exact color palette from the website:

**Light Theme** (Default)
- Primary: `#1A4870` (Royal Blue)
- Background: `#F9DBBA` (Amber/Ice)
- Surface: `#FFF7EC` (Paper)
- Text: `#1F316F` (Navy/Ink)

**Dark Theme**
- Primary: `#7692FF` (Royal Blue Light)
- Background: `#091540` (Dark Navy)
- Surface: `#101F56` (Dark Paper)
- Text: `#EEF3FF` (Light Ink)

### Typography

- **Font**: Vazirmatn (Persian) with system fallback
- **Weights**: 400, 500, 600, 700, 800, 900

## Building

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
# or for App Bundle
./gradlew bundleRelease
```

### Run Tests
```bash
./gradlew test
./gradlew connectedAndroidTest
```

## Architecture Details

### Clean Architecture Layers

1. **Domain Layer** (`domain/`)
   - Pure Kotlin models
   - Repository interfaces
   - Use cases (business logic)

2. **Data Layer** (`data/`)
   - Remote: Retrofit API implementations
   - Local: Room database, DataStore
   - Repository implementations combining remote + local

3. **Presentation Layer** (`feature/`, `core/designsystem/`)
   - Compose UI components
   - ViewModels using use cases
   - Navigation

### State Management

- **UI State**: `StateFlow` in ViewModels
- **Reactive UI**: `collectAsStateWithLifecycle()` in Compose
- **Navigation**: `NavController` with type-safe routes

### Offline Strategy

- **Cache-First**: Show local data immediately, sync in background
- **Room Database**: Full offline access to songs, artists, albums, etc.
- **DataStore**: User preferences, auth tokens, playback state
- **WorkManager**: Background sync, downloads

### Security

- **EncryptedSharedPreferences**: Tokens, sensitive settings
- **Android Keystore**: Encryption keys with biometric protection
- **Network Security Config**: Certificate pinning, no cleartext
- **ProGuard/R8**: Code obfuscation and shrinking

## Key Components

### Audio Player

The persistent mini-player (`AudioDock`) features:
- Play/pause, next/previous, shuffle, repeat
- Play history with swipe-to-previous
- Random song playback
- Progress bar with seeking
- Media3/ExoPlayer backend
- Foreground service with notification

### Navigation

- Single Activity with Navigation Compose
- Deep link support (`avamusic://`, `https://avamusic.ir/`)
- Bottom navigation with 4 tabs
- Type-safe route arguments

### Image Loading

Coil with:
- Memory/disk caching
- Placeholders and error images
- RTL-aware loading
- Animated image support

## Testing

- **Unit Tests**: ViewModels, Use Cases, Repositories
- **Integration Tests**: Room DAOs, DataStore
- **UI Tests**: Compose UI testing for critical flows
- **MockK**: Mocking framework
- **Turbine**: Flow testing

## Performance

- **Paging 3**: Efficient list loading
- **LazyColumn**: Compose lazy lists
- **Image Caching**: Coil memory/disk cache
- **Database Indexes**: Optimized Room queries
- **Coroutines**: Structured concurrency
- **R8/ProGuard**: Code shrinking

## Accessibility

- RTL layout throughout
- TalkBack support
- Dynamic font scaling
- Sufficient color contrast
- Semantic content descriptions

## Localization

- **Persian (fa-IR)**: Primary language
- **English**: Fallback
- All strings in `values/` and `values-fa/`

## Deployment

### Google Play Store

1. Generate signed AAB: `./gradlew bundleRelease`
2. Upload to Play Console
3. Configure signing by Google Play (recommended)

### Direct Distribution

1. Generate signed APK: `./gradlew assembleRelease`
2. Distribute via website or other channels

## Contributing

1. Fork the repository
2. Create feature branch
3. Follow Kotlin/Compose style guide
4. Add tests for new features
5. Submit PR

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Credits

- Original website: **آوا موزیک** (Ava Music Archive)
- Django backend by the Ava Music team
- Android implementation following Material Design 3 guidelines
- Font: Vazirmatn by Rastikerdar

## Support

For issues and feature requests, please use the GitHub issue tracker.