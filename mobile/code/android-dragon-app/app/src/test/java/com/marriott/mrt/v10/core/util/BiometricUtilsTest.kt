package com.marriott.mrt.v10.core.util

import android.app.KeyguardManager
import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE
import androidx.biometric.BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED
import androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS
import androidx.core.content.ContextCompat
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.Ignore
import org.junit.Test
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.NoSuchPaddingException
import javax.crypto.SecretKey

class BiometricUtilsTest : MarriottBaseTest() {
    private val context: Context = mockk(relaxed = true)
    private val biometricSharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val keyguardManager: KeyguardManager = mockk(relaxed = true)
    private val biometricManager: BiometricManager = mockk(relaxed = true)
    private val keyStore: KeyStore = mockk(relaxed = true)
    private val secretKey: SecretKey = mockk(relaxed = true)
    private val cipher: Cipher = mockk(relaxed = true)
    private val keyGenerator: KeyGenerator = mockk(relaxed = true)
    private val biometricUtil = BiometricUtil(
            context = context,
            biometricSharedPrefs = biometricSharedPrefs
    )

    override fun setup() {
        super.setup()
        mockkObject(MainApplication)
        mockkStatic(BiometricManager::class)
        mockkStatic(KeyStore::class)
        mockkStatic(KeyGenerator::class)
        mockkStatic(SecretKey::class)
        mockkStatic(Cipher::class)
        mockkStatic(KeyProperties::class)
        mockkStatic(KeyGenParameterSpec::class)
        mockkStatic(KeyGenParameterSpec.Builder::class)
        initInstancesSetup()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given keyguard disabled and biometric hardware unavailable, when check is made then keyguard == disabled, hardware == unavailable, registration == false`() {
        //given
        initializeBiometricSetup()

        //when
        val isBiometricsAvailable = biometricUtil.checkBiometricsAvailabilityOnDevice()

        //then
        isBiometricsAvailable isEqualTo false
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_KEYGUARD,
                    false
            )
        }
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED,
                    false
            )
        }
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                    false
            )
        }
    }

    @Test
    fun `given keyguard enabled and biometric hardware unavailable, when check is made then keyguard == enabled, hardware == unavailable, registration == false`() {
        //given
        initializeBiometricSetup(enableKeyguard = true)

        //when
        val isBiometricsAvailable = biometricUtil.checkBiometricsAvailabilityOnDevice()

        //then
        isBiometricsAvailable isEqualTo false
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_KEYGUARD,
                    true
            )
        }
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED,
                    false
            )
        }
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                    false
            )
        }
    }

    @Test
    fun `given keyguard enabled and biometric hardware available but not registered, when check is made then keyguard == disabled, hardware == unavailable, registration == true`() {
        //given
        initializeBiometricSetup(
                enableKeyguard = true,
                biometricHardwareAvailable = true,
                biometricRegistered = false,
                biometricAuthenticator = BIOMETRIC_ERROR_NONE_ENROLLED
        )

        //when
        val isBiometricsAvailable = biometricUtil.checkBiometricsAvailabilityOnDevice()

        //then
        isBiometricsAvailable isEqualTo true
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_KEYGUARD,
                    true
            )
        }
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED,
                    false
            )
        }
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                    true
            )
        }
    }

    @Test
    fun `given keyguard enabled and biometric hardware available and registered, when check is made then keyguard == enabled, hardware == available, registration == true`() {
        //given
        initializeBiometricSetup(
                enableKeyguard = true,
                biometricHardwareAvailable = true,
                biometricRegistered = true,
                biometricAuthenticator = BIOMETRIC_SUCCESS
        )

        //when
        val biometricUtil = BiometricUtil(
                context = context,
                biometricSharedPrefs = biometricSharedPrefs
        )
        val isBiometricsAvailable = biometricUtil.checkBiometricsAvailabilityOnDevice()

        //then
        isBiometricsAvailable isEqualTo true
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_KEYGUARD,
                    true
            )
        }
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED,
                    true
            )
        }
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                    true
            )
        }
    }

    @Test
    fun `given Biometric is available when User turned on toggle then Biometric should be enabled`() {
        //given
        initializeBiometricSetup()
        //when
        biometricUtil.setEnableBiometric(true)
        //then
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_BIOMETRIC,
                    true
            )
        }
    }

    @Test
    fun `given Biometric is available when User turned off toggle then Biometric should be disabled`() {
        //given
        initializeBiometricSetup()
        //when
        biometricUtil.setEnableBiometric(false)
        //then
        verify {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_BIOMETRIC,
                    false
            )
        }
    }

    @Test
    fun `given biometric is available when biometric is enrolled and requesting the isBiometricRegistered flag value then the registration check should return true`() {
        //given
        every {
            biometricSharedPrefs.getBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED, true
            )
        } returns true
        // when
        val isBiometricRegistered = biometricUtil.isBiometricRegistered()
        //then
        isBiometricRegistered isEqualTo true
    }

    @Test
    fun `given biometric is available when biometric is not enrolled and requesting the isBiometricRegistered flag value then the registration check should return false`() {
        //given
        every {
            biometricSharedPrefs.getBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED, true
            )
        } returns false
        // when
        val isBiometricRegistered = biometricUtil.isBiometricRegistered()
        //then
        isBiometricRegistered isEqualTo false
    }

    @Test
    fun `given biometric feature is available when the hardware is not available and requesting isBiometricHardwareAvailable then returned value be false`() {
        //given
        every {
            biometricSharedPrefs.getBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                    false
            )
        } returns false
        //when
        val isBiometricHardwareAvailable = biometricUtil.isBiometricHardwareAvailable()
        //then
        isBiometricHardwareAvailable isEqualTo false
    }

    @Test
    fun `given biometric feature is available when the hardware is available and requesting isBiometricHardwareAvailable then returned value should be true`() {
        //given
        every {
            biometricSharedPrefs.getBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                    false
            )
        } returns true
        //when
        val isBiometricHardwareAvailable = biometricUtil.isBiometricHardwareAvailable()
        //then
        isBiometricHardwareAvailable isEqualTo true
    }

    @Test
    fun `given biometric feature is available when the keyguard is enabled and requesting isBiometricEnabled then returned value should be true`() {
        //given
        every {
            biometricSharedPrefs.getBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_BIOMETRIC,
                    false
            )
        } returns true
        //when
        val isBiometricEnabled = biometricUtil.isBiometricEnabled()
        //then
        isBiometricEnabled isEqualTo true
    }

    @Test
    fun `given biometric feature is available when the keyguard is not enabled and requesting isBiometricEnabled then returned value should be false`() {
        //given
        every {
            biometricSharedPrefs.getBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_BIOMETRIC,
                    false
            )
        } returns false
        //when
        val isBiometricEnabled = biometricUtil.isBiometricEnabled()
        //then
        isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given biometric feature is available when requesting isBiometricEnabled then default value should be false`() {
        //given
        //when
        val isBiometricEnabled = biometricUtil.isBiometricEnabled()
        //then
        isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given biometric feature is available when KeyGenerator and getInstance fails requesting createKey then the return value should be false`() {
        //given

        //when
        val isKeyCreated = biometricUtil.createKey()
        //then
        isKeyCreated isEqualTo false
    }

    @Test
    fun `given biometric feature is available when KeyGenerator throws exception requesting createKey then the return value should be false`() {
        //given
        every {
            KeyGenerator
                    .getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        } throws Exception()

        //when
        val isKeyCreated = biometricUtil.createKey()
        //then
        isKeyCreated isEqualTo false
    }

    @Test
    fun `given biometric feature is available when KeyGenerator is success and keyStore throws exception requesting createKey then the return value should be false`() {
        //given
        initInstancesSetup(mockedKeyGenerator = keyGenerator)
        every {
            KeyStore.getInstance("AndroidKeyStore")
        } throws KeyStoreException()

        //when
        val isKeyCreated = biometricUtil.createKey()
        //then
        isKeyCreated isEqualTo false
    }

    @Ignore("setBlockModes returns null. Currently ignored for time being")
    @Test
    fun `given biometric feature is available when KeyGenerator and getInstance successful requesting createKey then the return value should be true`() {
        //given
        initInstancesSetup(mockedKeyGenerator = keyGenerator, mockedKeyStore = keyStore)

        //when
        val isKeyCreated = biometricUtil.createKey()
        //then
        isKeyCreated isEqualTo true
    }

    @Test
    fun `given biometric feature is available when cipher instance is not created then check initCipher should return false`() {
        //given
        //when
        val isCipherInitiated = biometricUtil.initCipher()
        //then
        isCipherInitiated isEqualTo false
    }

    @Test
    fun `given biometric feature is available when cipher instance throws exception then check initCipher should return false`() {
        //given
        every {
            Cipher.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES + "/" +
                            KeyProperties.BLOCK_MODE_GCM + "/" +
                            KeyProperties.ENCRYPTION_PADDING_NONE
            )
        } throws Exception()
        //when
        val isCipherInitiated = biometricUtil.initCipher()
        //then
        isCipherInitiated isEqualTo false
    }

    @Test
    fun `given biometric feature is available when cipher instance is success and getKey is null then check initCipher should return false`() {
        //given
        initInstancesSetup(mockedCipher = cipher, mockedKeyStore = keyStore)
        //when
        val isCipherInitiated = biometricUtil.initCipher()
        //then
        isCipherInitiated isEqualTo false
    }

    @Test
    fun `given biometric feature is available when cipher instance is success then check initCipher should return true`() {
        //given
        initInstancesSetup(mockedCipher = cipher, mockedKeyStore = keyStore, mockedSecretKey = secretKey)
        //when
        val isCipherInitiated = biometricUtil.initCipher()
        //then
        isCipherInitiated isEqualTo true
    }

    @Test
    fun `given biometric feature is available when cipher instance is successful then check getCipher should not be null`() {
        // given
        initInstancesSetup(mockedKeyGenerator = keyGenerator, mockedCipher = cipher)
        // when
        val cipherValue = biometricUtil.getCipher()
        // then
        cipherValue isNotEqualTo null
    }

    @Test
    fun `given biometric feature is available when cipher instance is not successful and KeyGenerator instance is not successful then getCipher should be null`() {
        // given
        // when
        val cipherValue = biometricUtil.getCipher()
        // then
        cipherValue isEqualTo null
    }

    @Test
    fun `given biometric feature is available when cipher instance throws NoSuchAlgorithmException exception and KeyGenerator instance is not successful then getCipher should be null`() {
        // given
        every {
            Cipher.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES + "/" +
                            KeyProperties.BLOCK_MODE_GCM + "/" +
                            KeyProperties.ENCRYPTION_PADDING_NONE
            )
        } throws NoSuchAlgorithmException()
        // when
        val cipherValue = biometricUtil.getCipher()
        // then
        cipherValue isEqualTo null
    }

    @Test
    fun `given biometric feature is available when cipher instance throws NoSuchPaddingException exception and KeyGenerator instance is not successful then getCipher should be null`() {
        // given
        every {
            Cipher.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES + "/" +
                            KeyProperties.BLOCK_MODE_GCM + "/" +
                            KeyProperties.ENCRYPTION_PADDING_NONE
            )
        } throws NoSuchPaddingException()
        // when
        val cipherValue = biometricUtil.getCipher()
        // then
        cipherValue isEqualTo null
    }

    private fun initInstancesSetup(
            mockedKeyGenerator: KeyGenerator? = null,
            mockedCipher: Cipher? = null,
            mockedKeyStore: KeyStore? = null,
            mockedSecretKey: SecretKey? = null
            ) {
        every {
            KeyGenerator
                    .getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        } returns mockedKeyGenerator

        every {
            Cipher.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES + "/" +
                            KeyProperties.BLOCK_MODE_GCM + "/" +
                            KeyProperties.ENCRYPTION_PADDING_NONE
            )
        } returns mockedCipher

        every {
            KeyStore.getInstance("AndroidKeyStore")
        } returns mockedKeyStore

        every {
            keyStore.getKey("mrt_android_default_key", null)
        } returns mockedSecretKey
    }

    private fun initializeBiometricSetup(
            enableKeyguard: Boolean = false,
            biometricRegistered: Boolean = false,
            biometricHardwareAvailable: Boolean = false,
            biometricAuthenticator: Int = BIOMETRIC_ERROR_HW_UNAVAILABLE
    ) {
        val mockedApp = mockk<MainApplication>(relaxed = true)
        val mockedContext = mockk<Context>(relaxed = true)
        every { MainApplication.instance } returns mockedApp
        every { mockedApp.applicationContext } returns mockedContext
        every { context.applicationContext } returns mockedContext
        every {
            ContextCompat.getSystemService(context, KeyguardManager::class.java)
        } returns keyguardManager

        every { keyguardManager.isKeyguardSecure } returns enableKeyguard

        every {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.ENABLE_KEYGUARD,
                    enableKeyguard
            )
        } returns mockk(relaxed = true)
        every {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_REGISTERED,
                    biometricRegistered
            )
        } returns mockk(relaxed = true)

        every {
            biometricSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.BiometricPrefs.Keys.BIOMETRIC_HARDWARE_AVAILABLE,
                    biometricHardwareAvailable
            )
        } returns mockk(relaxed = true)

        every { BiometricManager.from(any()) } returns biometricManager
        every {
            biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        } returns biometricAuthenticator
    }
}
