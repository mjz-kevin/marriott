package com.marriott.mrt.v10.core.util

import android.app.KeyguardManager
import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.core.content.ContextCompat
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.NoSuchPaddingException
import javax.crypto.SecretKey
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class BiometricUtil @Inject constructor(
        @ApplicationContext val context: Context,
        @Named(SharedPreferenceConstants.BiometricPrefs.NAME) val biometricSharedPrefs: SharedPreferences
) {

    companion object {
        val TAG: String = BiometricUtil::class.java.simpleName
        private const val DEFAULT_KEY_NAME = "mrt_android_default_key"
    }

    private var keyStore: KeyStore? = null
    private var keyGenerator: KeyGenerator? = null
    private var cipher: Cipher? = null

    fun checkBiometricsAvailabilityOnDevice(): Boolean {
        try {
            val keyguardManager =
                    ContextCompat.getSystemService(context, KeyguardManager::class.java)
            val biometricManager = BiometricManager.from(context)
            if (keyguardManager != null && !keyguardManager.isKeyguardSecure) {
                setEnableKeyguard(false)
                setBiometricRegistered(false)
            } else {
                setEnableKeyguard(true)
            }

            when (
                biometricManager.canAuthenticate(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG
            )
            ) {
                BiometricManager.BIOMETRIC_SUCCESS -> {
                    // Device has Biometric hardware and also have fingerprint registered
                    setBiometricHardwareAvailable(true)
                    setBiometricRegistered(true)
                    return true
                }

                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                    // Device has Biometric hardware but there are no fingerprint registered
                    setBiometricHardwareAvailable(true)
                    setBiometricRegistered(false)
                    return true
                }

                else -> {
                    // Device doesn't support fingerprint authentication
                    setBiometricHardwareAvailable(false)
                    setBiometricRegistered(false)
                }
            }
        } catch (e: SecurityException) {
            TLogger.e(TAG, "SecurityException while checking for fingerprint availability", e)
        }
        return false
    }

    /**
     * Set the user's toggle state for enabling and disabling biometric authentication.
     *
     * @param enableBiometric
     */
    fun setEnableBiometric(enableBiometric: Boolean) {
        TLogger.d(TAG, "Setting ENABLE_BIOMETRIC")
        biometricSharedPrefs.edit().putBoolean(
                SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_BIOMETRIC,
                enableBiometric
        ).apply()
    }

    /**
     * Get the user's toggle state for enabling and disabling biometric authentication.
     *
     * @return
     */
    fun isBiometricEnabled(): Boolean {
        TLogger.d(TAG, "Getting ENABLE_BIOMETRIC")
        return biometricSharedPrefs.getBoolean(
                SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_BIOMETRIC,
                false
        )
    }

    /**
     * Get whether the user has registered biometrics with the hardware.
     *
     * @return
     */
    fun isBiometricRegistered(): Boolean {
        TLogger.d(TAG, "Getting BIOMETRIC_REGISTERED")
        return biometricSharedPrefs.getBoolean(
                SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED,
                true
        )
    }

    /**
     * Get whether the user's device has biometric hardware available.
     *
     * @return
     */
    fun isBiometricHardwareAvailable(): Boolean {
        TLogger.d(TAG, "Getting BIOMETRIC_HARDWARE_AVAILABLE")
        return biometricSharedPrefs.getBoolean(
                SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                false
        )
    }

    /**
     * Creates a symmetric key in the Android Key Store which can only be used after the user has
     * authenticated with fingerprint.
     */
    fun createKey(): Boolean {
        // The enrolling flow for fingerprint. This is where you ask the user to set up fingerprint
        // for your flow. Use of keys is necessary if you need to know if the set of
        // enrolled fingerprints has changed.
        return try {
            if (getKeyStore() == null || getKeyGenerator() == null) {
                return false
            }
            getKeyStore()?.load(null)
            // Set the alias of the entry in Android KeyStore where the key will appear
            // and the constrains (purposes) in the constructor of the Builder
            val keyProperties = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            val builder = KeyGenParameterSpec.Builder(DEFAULT_KEY_NAME, keyProperties)
                    .setBlockModes(
                            KeyProperties.BLOCK_MODE_GCM
                    ) // Require the user to authenticate with a fingerprint to authorize every use of the key
                    .setUserAuthenticationRequired(true)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)

            getKeyGenerator()?.init(builder.build())
            getKeyGenerator()?.generateKey()
            true
        } catch (e: Exception) {
            TLogger.e(TAG, "Failed to create key", e)
            false
        }
    }

    /**
     * Initialize the [Cipher] instance with the created key in the [.createKey]
     * method.
     *
     * @return `true` if initialization is successful, `false` if the lock screen has
     * been disabled or reset after the key was generated, or if a fingerprint got enrolled after
     * the key was generated.
     */
    fun initCipher(): Boolean {
        return try {
            val keyStore = getKeyStore() ?: return false
            keyStore.load(null)
            val key = keyStore.getKey(DEFAULT_KEY_NAME, null) as SecretKey
            val cipher = getCipher() ?: return false
            cipher.init(Cipher.ENCRYPT_MODE, key)
            true
        } catch (e: Exception) {
            TLogger.e(TAG, "Failed to init Cipher", e)
            false
        }
    }

    fun getCipher(): Cipher? {
        if (cipher == null) {
            cipher = try {
                Cipher.getInstance(
                        KeyProperties.KEY_ALGORITHM_AES + "/" +
                                KeyProperties.BLOCK_MODE_GCM + "/" +
                                KeyProperties.ENCRYPTION_PADDING_NONE
                )
            } catch (e: NoSuchAlgorithmException) {
                TLogger.e(TAG, "Failed to get an instance of Cipher", e)
                null
            } catch (e: NoSuchPaddingException) {
                TLogger.e(TAG, "Failed to get an instance of Cipher", e)
                null
            }
        }
        return cipher
    }

    private fun getKeyStore(): KeyStore? {
        if (keyStore == null) {
            keyStore = try {
                KeyStore.getInstance("AndroidKeyStore")
            } catch (e: KeyStoreException) {
                TLogger.e(TAG, "Failed to get an instance of KeyStore", e)
                null
            }
        }
        return keyStore
    }

    private fun getKeyGenerator(): KeyGenerator? {
        if (keyGenerator == null) {
            keyGenerator = try {
                KeyGenerator
                        .getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            } catch (e: Exception) {
                TLogger.e(TAG, "Failed to get an instance of KeyGenerator", e)
                null
            }
        }
        return keyGenerator
    }

    /**
     * Set whether the user has registered biometrics with the hardware.
     *
     * @param biometricRegistered
     */
    private fun setBiometricRegistered(biometricRegistered: Boolean) {
        TLogger.d(TAG, "Setting BIOMETRIC_REGISTERED")
        biometricSharedPrefs.edit().putBoolean(
                SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED,
                biometricRegistered
        ).apply()
    }

    /**
     * Set whether the user has enabled the keyguard with PIN, pattern or password.
     *
     * @param enableKeyguard
     */
    private fun setEnableKeyguard(enableKeyguard: Boolean) {
        TLogger.d(TAG, "Setting ENABLE_KEYGUARD")
        biometricSharedPrefs.edit().putBoolean(
                SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_KEYGUARD,
                enableKeyguard
        ).apply()
    }

    /**
     * Set whether the user's device has biometric hardware available.
     *
     * @param biometricHardwareAvailable
     */
    private fun setBiometricHardwareAvailable(biometricHardwareAvailable: Boolean) {
        TLogger.d(TAG, "Setting BIOMETRIC_HARDWARE_AVAILABLE")
        biometricSharedPrefs.edit().putBoolean(
                SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                biometricHardwareAvailable
        ).apply()
    }
}
