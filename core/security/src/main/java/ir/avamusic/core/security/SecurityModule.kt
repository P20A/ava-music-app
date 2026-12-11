package ir.avamusic.core.security

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.avamusic.core.common.Constants
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideMasterKey(@ApplicationContext context: Context): MasterKey {
        val masterKeyAlias = "ava_music_master_key"
        
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .setKeyAlias(masterKeyAlias)
            .setUserAuthenticationRequired(false)
            .build()
        
        return masterKey
    }

    @Provides
    @Singleton
    fun provideEncryptedSharedPreferences(
        @ApplicationContext context: Context,
        masterKey: MasterKey
    ): SharedPreferences {
        return EncryptedSharedPreferences.create(
            context,
            "ava_music_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    @Provides
    @Singleton
    fun provideSecureStorage(
        @ApplicationContext context: Context,
        encryptedPrefs: SharedPreferences
    ): SecureStorage {
        return SecureStorageImpl(encryptedPrefs)
    }

    @Provides
    @Singleton
    fun provideBiometricAuthHelper(): BiometricAuthHelper {
        return BiometricAuthHelperImpl()
    }

    @Provides
    @Singleton
    fun provideKeyStoreHelper(@ApplicationContext context: Context): KeyStoreHelper {
        return KeyStoreHelperImpl(context)
    }
}

/**
 * Secure storage interface for sensitive data
 */
interface SecureStorage {
    fun putString(key: String, value: String)
    fun getString(key: String): String?
    fun putBoolean(key: String, value: Boolean)
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putInt(key: String, value: Int)
    fun getInt(key: String, default: Int): Int
    fun putLong(key: String, value: Long)
    fun getLong(key: String, default: Long): Long
    fun remove(key: String)
    fun clear()
    fun contains(key: String): Boolean
}

/**
 * Secure storage implementation using EncryptedSharedPreferences
 */
class SecureStorageImpl @Inject constructor(
    private val encryptedPrefs: SharedPreferences
) : SecureStorage {

    override fun putString(key: String, value: String) {
        encryptedPrefs.edit().putString(key, value).apply()
    }

    override fun getString(key: String): String? {
        return encryptedPrefs.getString(key, null)
    }

    override fun putBoolean(key: String, value: Boolean) {
        encryptedPrefs.edit().putBoolean(key, value).apply()
    }

    override fun getBoolean(key: String, default: Boolean): Boolean {
        return encryptedPrefs.getBoolean(key, default)
    }

    override fun putInt(key: String, value: Int) {
        encryptedPrefs.edit().putInt(key, value).apply()
    }

    override fun getInt(key: String, default: Int): Int {
        return encryptedPrefs.getInt(key, default)
    }

    override fun putLong(key: String, value: Long) {
        encryptedPrefs.edit().putLong(key, value).apply()
    }

    override fun getLong(key: String, default: Long): Long {
        return encryptedPrefs.getLong(key, default)
    }

    override fun remove(key: String) {
        encryptedPrefs.edit().remove(key).apply()
    }

    override fun clear() {
        encryptedPrefs.edit().clear().apply()
    }

    override fun contains(key: String): Boolean {
        return encryptedPrefs.contains(key)
    }
}

/**
 * Biometric authentication helper
 */
interface BiometricAuthHelper {
    fun canAuthenticate(context: Context): BiometricAvailability
    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        description: String,
        onSuccess: () -> Unit,
        onError: (Int, CharSequence) -> Unit
    )
    fun authenticateWithCrypto(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        description: String,
        cryptoObject: BiometricPrompt.CryptoObject,
        onSuccess: (BiometricPrompt.AuthenticationResult) -> Unit,
        onError: (Int, CharSequence) -> Unit
    )
}

sealed class BiometricAvailability {
    object Available : BiometricAvailability()
    data class NotAvailable(val reason: String) : BiometricAvailability()
    data class NotEnrolled(val reason: String) : BiometricAvailability()
    data class PermissionDenied : BiometricAvailability()
    data class Unsupported : BiometricAvailability()
}

class BiometricAuthHelperImpl @Inject constructor() : BiometricAuthHelper {

    override fun canAuthenticate(context: Context): BiometricAvailability {
        val biometricManager = BiometricManager.from(context)
        val canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)

        return when (canAuthenticate) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.Unsupported
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricAvailability.NotAvailable("سخت‌افزار بیومتریک در دسترس نیست")
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled("هیچ اثر انگشتی یا چهره‌ای ثبت نشده است")
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> BiometricAvailability.NotAvailable("به‌روزرسانی امنیتی نیاز است")
            BiometricManager.BIOMETRIC_ERROR_UNABLE_TO_PROCESS -> BiometricAvailability.NotAvailable("امکان پردازش وجود ندارد")
            BiometricManager.BIOMETRIC_ERROR_TIMEOUT -> BiometricAvailability.NotAvailable("مهلت زمان تمام شده")
            BiometricManager.BIOMETRIC_ERROR_LOCKOUT -> BiometricAvailability.NotAvailable("قفل شده است، از روش جایگزین استفاده کنید")
            BiometricManager.BIOMETRIC_ERROR_NO_DEVICE_CREDENTIAL -> BiometricAvailability.NotAvailable("رمز دستگاه تنظیم نشده است")
            BiometricManager.BIOMETRIC_ERROR_NO_BIOMETRICS -> BiometricAvailability.NotAvailable("بیومتریک فعال نیست")
            else -> BiometricAvailability.NotAvailable("خطای ناشناخته: $canAuthenticate")
        }
    }

    override fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        description: String,
        onSuccess: () -> Unit,
        onError: (Int, CharSequence) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onError(errorCode, errString)
            }

            override fun onAuthenticationFailed() {
                onError(BiometricPrompt.ERROR_HW_NOT_PRESENT, "احراز هویت ناموفق بود")
            }
        })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setNegativeButtonText("انصراف")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    override fun authenticateWithCrypto(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        description: String,
        cryptoObject: BiometricPrompt.CryptoObject,
        onSuccess: (BiometricPrompt.AuthenticationResult) -> Unit,
        onError: (Int, CharSequence) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess(result)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onError(errorCode, errString)
            }

            override fun onAuthenticationFailed() {
                onError(BiometricPrompt.ERROR_HW_NOT_PRESENT, "احراز هویت ناموفق بود")
            }
        })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setNegativeButtonText("انصراف")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()

        biometricPrompt.authenticate(promptInfo, cryptoObject)
    }
}

/**
 * Android Keystore helper for encryption keys
 */
interface KeyStoreHelper {
    fun generateKey(alias: String, requireAuth: Boolean): SecretKey?
    fun getKey(alias: String): SecretKey?
    fun deleteKey(alias: String)
    fun encrypt(alias: String, data: String): EncryptedData?
    fun decrypt(alias: String, encryptedData: EncryptedData): String?
}

data class EncryptedData(
    val cipherText: String, // Base64 encoded
    val iv: String // Base64 encoded
)

class KeyStoreHelperImpl @Inject constructor(
    private val context: Context
) : KeyStoreHelper {

    private val ANDROID_KEY_STORE = "AndroidKeyStore"
    private val AES_GCM = "AES/GCM/NoPadding"
    private val KEY_SIZE = 256
    private val IV_SIZE = 12 // GCM recommended IV size

    override fun generateKey(alias: String, requireAuth: Boolean): SecretKey? {
        try {
            val keyStore = java.security.KeyStore.getInstance(ANDROID_KEY_STORE)
            keyStore.load(null)
            
            if (keyStore.containsAlias(alias)) {
                return getKey(alias)
            }

            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
            
            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE)
                .setUserAuthenticationRequired(requireAuth)
                .setUserAuthenticationValidityDurationSeconds(300) // 5 minutes
                .build()

            keyGenerator.init(keyGenParameterSpec)
            return keyGenerator.generateKey()
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    override fun getKey(alias: String): SecretKey? {
        try {
            val keyStore = java.security.KeyStore.getInstance(ANDROID_KEY_STORE)
            keyStore.load(null)
            return keyStore.getKey(alias, null) as SecretKey?
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    override fun deleteKey(alias: String) {
        try {
            val keyStore = java.security.KeyStore.getInstance(ANDROID_KEY_STORE)
            keyStore.load(null)
            keyStore.deleteEntry(alias)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun encrypt(alias: String, data: String): EncryptedData? {
        val key = getKey(alias) ?: return null
        
        try {
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val cipherText = cipher.doFinal(data.toByteArray())
            
            return EncryptedData(
                cipherText = Base64.encodeToString(cipherText, Base64.NO_WRAP),
                iv = Base64.encodeToString(iv, Base64.NO_WRAP)
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    override fun decrypt(alias: String, encryptedData: EncryptedData): String? {
        val key = getKey(alias) ?: return null
        
        try {
            val cipher = Cipher.getInstance(AES_GCM)
            val iv = Base64.decode(encryptedData.iv, Base64.NO_WRAP)
            val cipherText = Base64.decode(encryptedData.cipherText, Base64.NO_WRAP)
            
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, key, spec)
            val decrypted = cipher.doFinal(cipherText)
            
            return String(decrypted)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}

/**
 * Network security config helper
 */
object NetworkSecurity {
    fun isCleartextTrafficPermitted(): Boolean {
        return BuildConfig.DEBUG
    }

    fun getNetworkSecurityConfigResId(): Int {
        return R.xml.network_security_config
    }
}

/**
 * Certificate pinning helper
 */
object CertificatePinning {
    // Add your certificate SHA-256 hashes here
    val PINNED_CERTIFICATES = setOf(
        "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=" // Replace with actual cert hash
    )

    fun isCertificatePinned(hostname: String): Boolean {
        // Implement certificate pinning logic if needed
        return false
    }
}

/**
 * Secure random generator
 */
object SecureRandom {
    private val random = java.security.SecureRandom()

    fun nextBytes(bytes: ByteArray) {
        random.nextBytes(bytes)
    }

    fun nextInt(): Int = random.nextInt()

    fun nextLong(): Long = random.nextLong()

    fun generateToken(length: Int = 32): String {
        val bytes = ByteArray(length)
        nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP)
            .replace("=", "")
            .substring(0, min(length, length))
    }
}

/**
 * Data sanitization helpers
 */
object DataSanitizer {
    fun sanitizeForLog(input: String?): String {
        return input?.replace(Regex("(?i)(password|token|secret|key|auth)=[^&\\s]+"), "$1=***") 
            ?: ""
    }

    fun sanitizeUrl(url: String?): String {
        return url?.replace(Regex("(://)([^:@]+):([^@]+)@"), "$1***:***@") 
            ?: ""
    }

    fun maskEmail(email: String?): String {
        return email?.let {
            val parts = it.split("@")
            if (parts.size == 2) {
                val name = parts[0]
                val domain = parts[1]
                val maskedName = if (name.length > 2) 
                    "${name.substring(0, 2)}${'*'.repeat(name.length - 2)}" 
                else 
                    "*".repeat(name.length)
                "$maskedName@$domain"
            } else it
        } ?: ""
    }

    fun maskPhone(phone: String?): String {
        return phone?.let {
            if (it.length >= 4) {
                "${'*'.repeat(it.length - 4)}${it.substring(it.length - 4)}"
            } else {
                "*".repeat(it.length)
            }
        } ?: ""
    }
}

/**
 * App integrity verification
 */
object AppIntegrity {
    fun verifyAppSignature(context: Context): Boolean {
        try {
            val packageInfo = context.packageManager.getPackageInfo(
                context.packageName,
                android.content.pm.PackageManager.GET_SIGNATURES
            )
            val signatures = packageInfo.signatures
            // Compare with known signature hashes
            return signatures.isNotEmpty()
        } catch (e: Exception) {
            return false
        }
    }

    fun isDebugBuild(): Boolean {
        return BuildConfig.DEBUG
    }

    fun isRooted(): Boolean {
        val rootPaths = listOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su"
        )
        
        return rootPaths.any { java.io.File(it).exists() }
    }

    fun isEmulator(): Boolean {
        return Build.FINGERPRINT.startsWith("generic")
            || Build.FINGERPRINT.startsWith("unknown")
            || Build.MODEL.contains("google_sdk")
            || Build.MODEL.contains("Emulator")
            || Build.MODEL.contains("Android SDK built for x86")
            || Build.MANUFACTURER.contains("Genymotion")
            || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
            || "google_sdk".equals(Build.PRODUCT)
    }
}

// Missing imports
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.avamusic.core.common.Constants
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import ir.avamusic.core.common.BuildConfig
import ir.avamusic.core.common.R
import java.security.KeyStore
import java.security.SecureRandom