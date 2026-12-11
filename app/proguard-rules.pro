# ProGuard rules for Ava Music

# Keep application class
-keep public class ir.avamusic.app.AvaMusicApplication {
    public protected *;
}

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.EntryPoint
-keep class * extends dagger.hilt.InstallIn
-keep class * extends dagger.Module
-keep class * extends dagger.Provides

# Keep Room entities and DAOs
-keep class ir.avamusic.core.database.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.Dao
-keep class * extends androidx.room.Entity
-keep class * extends androidx.room.TypeConverter
-keepclassmembers class * {
    @androidx.room.* *;
}

# Keep Retrofit and OkHttp
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-keep interface retrofit2.Call
-keep interface retrofit2.Callback
-keep interface retrofit2.Converter
-keep interface retrofit2.Converter$Factory

# Keep Kotlin serialization
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}

# Keep Coil
-keep class coil.** { *; }

# Keep Media3/ExoPlayer
-keep class androidx.media3.** { *; }
-keep class com.google.android.exoplayer2.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Biometric
-keep class androidx.biometric.** { *; }

# Keep Security Crypto
-keep class androidx.security.crypto.** { *; }

# Keep Navigation
-keep class androidx.navigation.** { *; }
-keep class * extends androidx.navigation.NavController
-keep class * extends androidx.navigation.NavDestination
-keep class * extends androidx.navigation.NavGraph

# Keep Material3
-keep class androidx.compose.material3.** { *; }
-keep class androidx.compose.foundation.** { *; }
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }

# Keep Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Timber
-keep class timber.log.** { *; }

# Keep BuildConfig
-keep class ir.avamusic.app.BuildConfig { *; }

# Keep R class
-keep class ir.avamusic.app.R { *; }
-keep class ir.avamusic.app.R$* { *; }

# Keep all model classes
-keep class ir.avamusic.domain.model.** { *; }
-keep class ir.avamusic.data.remote.** { *; }
-keep class ir.avamusic.data.local.** { *; }

# Keep repository interfaces and implementations
-keep class ir.avamusic.domain.repository.** { *; }
-keep class ir.avamusic.data.repository.** { *; }

# Keep use cases
-keep class ir.avamusic.domain.usecase.** { *; }

# Keep Hilt modules
-keep class ir.avamusic.di.** { *; }

# Keep feature modules
-keep class ir.avamusic.feature.** { *; }

# Keep core modules
-keep class ir.avamusic.core.** { *; }

# Don't warn about missing classes
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn kotlinx.coroutines.**
-dontwarn kotlinx.serialization.**
-dontwarn androidx.room.**
-dontwarn androidx.work.**
-dontwarn androidx.datastore.**
-dontwarn androidx.biometric.**
-dontwarn androidx.security.crypto.**
-dontwarn coil.**
-dontwarn timber.log.**

# Optimize
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-optimizationpasses 5
-allowaccessmodification

# Keep source file and line number for debugging
-keepattributes SourceFile,LineNumberTable

# Keep annotations
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(java.lang.String, java.lang.String);
    public static int d(java.lang.String, java.lang.String);
    public static int i(java.lang.String, java.lang.String);
    public static int w(java.lang.String, java.lang.String);
    public static int e(java.lang.String, java.lang.String);
}