package ir.avamusic.app

import android.app.Application
import android.content.Context
import dagger.hilt.android.HiltAndroidApp
import ir.avamusic.core.common.Constants
import ir.avamusic.core.datastore.DataStoreModule
import ir.avamusic.core.database.DatabaseModule
import ir.avamusic.core.network.NetworkModule
import ir.avamusic.core.security.SecurityModule
import ir.avamusic.di.RepositoryModule
import ir.avamusic.di.UseCaseModule
import timber.log.Timber

@HiltAndroidApp
class AvaMusicApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        
        // Initialize any other global configurations
        initializeApp()
    }

    private fun initializeApp() {
        // Set default locale for Persian
        val locale = java.util.Locale("fa", "IR")
        java.util.Locale.setDefault(locale)
        
        // Initialize any required singletons
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // MultiDex.install(this) // If needed
    }
}