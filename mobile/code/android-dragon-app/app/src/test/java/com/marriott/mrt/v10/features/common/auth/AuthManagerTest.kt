package com.marriott.mrt.v10.features.common.auth

import android.content.Context
import android.content.SharedPreferences
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.logging.TLogger.e
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.Encryption
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.EAA
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.util.DeviceUtils
import io.mockk.Called
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Test

class AuthManagerTest : MarriottBaseTest() {

    private val context = mockk<Context>(relaxed = true)
    private val authSharePref = mockk<SharedPreferences>(relaxed = true)
    private val rewardSharePref = mockk<SharedPreferences>(relaxed = true)

    private val customerId = "SomeCustomerID"
    private val encryptedCustomerId = "encryptedCustomerId"
    private val rewardsNumber = "123456789"
    private val encryptedRewardsNumber = "987654321"
    private val expiresIn = "12345678"
    private val encryptedExpiresIn = "encryptedExpiresIn"
    private val accessToken = "accessToken"
    private val refreshToken = "refreshToken"
    private val salesforceToken = "salesforceToken"
    private val password = "password"
    private val encryptedPassword = "encryptedPassword"
    private val encryptedSalesforceToken = "encryptedSalesforceToken"
    private val encryptedRefreshToken = "encryptedRefreshToken"
    private val encryptedAccessToken = "encryptedAccessToken"
    private val clientId = AppConfig.DSAP_HEADER_AUTHORIZATION_BASIC
    private val CNClientId = AppConfig.CN_CLIENT_ID
    private val eaaSignInModel = EAASignInModel(
            accessToken = accessToken,
            altCustomerId = customerId,
            rewardsNumber = rewardsNumber,
            expiresIn = 10,
            refreshToken = refreshToken,
            emailAddress = "some@email.com",
            phoneNumbers = listOf("5555555555"),
            sessionId = "someSessionId",
            mfaOptions = null,
            otpRequired = false
    )

    override fun setup() {
        super.setup()
        mockkObject(MainApplication)
        mockkObject(CrashReporter)
        mockkObject(DeviceUtils.Application)
        mockkStatic(Encryption::class)
        mockkStatic(TLogger::class)
        every { e(any<String>(), any<String>()) } returns Unit
        every { Encryption.getInstance(context) } returns mockk(relaxed = true)
        every { authSharePref.edit() } returns mockk(relaxed = true)
    }

    override fun tearDown() {
        unmockkObject(MainApplication)
        unmockkObject(CrashReporter)
        unmockkObject(DeviceUtils.Application)
        unmockkStatic(Encryption::class)
        unmockkStatic(TLogger::class)
        super.tearDown()
    }

    private fun setUpAuthManager(): AuthManager = AuthManager(
            context = context,
            mAuthSharedPrefs = authSharePref,
            rewardSharedPrefs = rewardSharePref,
            applicationScope = testScope
    )

    /**
     * Verify TLogger.e call
     */
    private fun verifyError() = verify {
        e(any<String>(), any<String>())
    }

    private fun verifyAuthPrefPutStringCall(key: String, value: String) {
        verify {
            authSharePref.edit().putString(key, value)
        }
    }

    private fun setupCustomerId() {
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID, null)
        } returns encryptedCustomerId
        every { Encryption.getInstance(context).decrypt(encryptedCustomerId) } returns customerId
        every { Encryption.getInstance(context).encrypt(customerId) } returns encryptedCustomerId
    }

    @Test
    fun `validate getBasicAuthToken method`() {
        val authManager = setUpAuthManager()
        authManager.getBasicToken() isEqualTo clientId
    }

    @Test
    fun `validate getBasicAuthToken returns cn client id when cn client id flag is enabled`() {
        val authManager = setUpAuthManager()
        authManager.updateBasicToken(useCnClientId = true)
        authManager.getBasicToken() isEqualTo CNClientId
    }

    @Test
    fun `validate getBasicAuthToken returns global client id when cn client id flag is disabled`() {
        val authManager = setUpAuthManager()
        authManager.updateBasicToken(useCnClientId = false)
        authManager.getBasicToken() isEqualTo clientId
    }

    @Test
    fun `validate getBasicAuthToken only updates once per session`() {
        val authManager = setUpAuthManager()
        authManager.updateBasicToken(useCnClientId = true)
        authManager.updateBasicToken(useCnClientId = false)
        authManager.getBasicToken() isEqualTo CNClientId
    }

    @Test
    fun `validate updateBasicToken can be forced in debug refresh`() {
        val authManager = setUpAuthManager()
        authManager.updateBasicToken(useCnClientId = true)
        authManager.updateBasicToken(useCnClientId = false, force = true)
        authManager.getBasicToken() isEqualTo clientId
    }

    @Test
    fun `EAA - Test init when user is signed out and EAA is getting reported to Embrace`() {
        every {
            authSharePref.getString(
                    SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID, null
            )
        } returns ""
        every { CrashReporter.addSessionProperty(EAA.KEY_PROPERTY, any()) } returns Unit

        setUpAuthManager()
        verify {
            CrashReporter.addSessionProperty(EAA.KEY_PROPERTY, EAA.VAL_NONE)
        }
    }

    @Test
    fun `EAA - Test init when user is signed in and EAA is getting reported to Embrace`() {
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID, null)
        } returns "someCustomerId"
        every { CrashReporter.addSessionProperty(EAA.KEY_PROPERTY, any()) } returns Unit

        val authManager = setUpAuthManager()
        authManager.setCustomerId("someCustomerId")
        verify {
            CrashReporter.addSessionProperty(EAA.KEY_PROPERTY, EAA.VAL_ON)
        }
    }

    @Test
    fun `ExpireIn - Test expiresIn`() {
        every {
            authSharePref.getString(
                    SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP, null
            )
        } returns encryptedExpiresIn
        every { Encryption.getInstance(context).decrypt(encryptedExpiresIn) } returns expiresIn
        val authManager = setUpAuthManager()
        val expiresInLong = expiresIn.toLong()
        assertEquals(authManager.expiresInTimestamp, expiresInLong)
    }

    @Test
    fun `ExpireIn - Test expiresIn if an error`() {
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(
                    SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP, null
            )
        } returns encryptedExpiresIn
        every { Encryption.getInstance(context).decrypt(encryptedExpiresIn) } throws Exception(
                "Exception"
        )
        val result = authManager.expiresInTimestamp
        verifyError()
        assertNull(result)
    }

    @Test
    fun `ExpiresIn - Test setExpiresIn in value is present`() {
        val authManager = setUpAuthManager()
        every { DeviceUtils.Application.currentSystemTimeInMillis() } returns 0
        every { Encryption.getInstance(context).encrypt(expiresIn) } returns encryptedExpiresIn
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP,
                    encryptedExpiresIn
            )
        } returns mockk(relaxed = true)
        val result = authManager.setExpiresIn(expiresInSeconds = expiresIn.toInt())
        assertTrue(result)
        verify { DeviceUtils.Application.currentSystemTimeInMillis() }
    }

    @Test
    fun `ExpiresIn - Test setExpiresIn in value is present and error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { DeviceUtils.Application.currentSystemTimeInMillis() } returns 0
        every { Encryption.getInstance(context).encrypt(expiresIn) } throws Exception("Exception")
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP,
                    encryptedExpiresIn
            )
        } returns mockk(relaxed = true)
        val result = authManager.setExpiresIn(expiresInSeconds = expiresIn.toInt())
        verifyError()
        assertFalse(result)
    }

    @Test
    fun `ExpiresIn - Test setExpiresIn if value is null`() {
        val authManager = setUpAuthManager()
        val result = authManager.setExpiresIn(null)
        assertFalse(result)
    }

    @Test
    fun `AccessToken - Test set access token`() {
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(accessToken) } returns encryptedAccessToken
        every { authSharePref.edit() } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN,
                    Encryption.getInstance(context).encrypt(accessToken)
            )
        } returns mockk(relaxed = true)
        assertTrue(authManager.setAccessToken(accessToken))
    }

    @Test
    fun `AccessToken - Test set access token with exception`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(accessToken) } throws Exception()
        every { authSharePref.edit() } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN,
                    Encryption.getInstance(context).encrypt(accessToken)
            )
        } returns mockk(relaxed = true)
        assertFalse(authManager.setAccessToken(accessToken))
    }

    @Test
    fun `AccessToken - Test get access token`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN, null)
        } returns encryptedAccessToken
        every { Encryption.getInstance(context).decrypt(encryptedAccessToken) } returns accessToken
        assertEquals(authManager.accessToken, accessToken)
    }

    @Test
    fun `AccessToken - Test get access token with an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN, null)
        } returns encryptedAccessToken
        every { Encryption.getInstance(context).decrypt(encryptedAccessToken) } throws Exception()
        assertNull(authManager.accessToken)
    }

    @Test
    fun `given AuthManager when set valid reward number then expect true`() {
        val authManager = setUpAuthManager()
        every {
            Encryption.getInstance(context).encrypt(rewardsNumber)
        } returns encryptedRewardsNumber
        every { authSharePref.edit() } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER,
                    Encryption.getInstance(context).encrypt(rewardsNumber)
            )
        } returns mockk(relaxed = true)
        assertTrue(authManager.setRewardsNumber(rewardsNumber))
    }

    @Test
    fun `given AuthManager when encryption fails then expect false`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(rewardsNumber) } throws Exception()
        every { authSharePref.edit() } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER,
                    Encryption.getInstance(context).encrypt(rewardsNumber)
            )
        } returns mockk(relaxed = true)
        assertFalse(authManager.setRewardsNumber(rewardsNumber))
    }

    @Test
    fun `given AuthManager when getting rewardsNumber is successful then expect the decrypted rewardsNumber`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER, null)
        } returns encryptedRewardsNumber
        every {
            Encryption.getInstance(context).decrypt(encryptedRewardsNumber)
        } returns rewardsNumber
        assertEquals(rewardsNumber, authManager.rewardsNumber)
    }

    @Test
    fun `given AuthManager when getting rewardsNumber fails decryption then expect null`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER, null)
        } returns encryptedRewardsNumber
        every { Encryption.getInstance(context).decrypt(encryptedRewardsNumber) } throws Exception()
        assertNull(authManager.rewardsNumber)
    }

    @Test
    fun `Customer Id - Test set customer id`() {
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(customerId) } returns encryptedCustomerId
        every { authSharePref.edit() } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID,
                    Encryption.getInstance(context).encrypt(customerId)
            )
        } returns mockk(relaxed = true)
        assertTrue(authManager.setCustomerId(customerId))
    }

    @Test
    fun `Customer Id - Test set customer id if an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(customerId) } throws Exception()
        every { authSharePref.edit() } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID,
                    Encryption.getInstance(context).encrypt(customerId)
            )
        } returns mockk(relaxed = true)
        val result = authManager.setCustomerId(customerId)
        verifyError()
        assertFalse(result)
    }

    @Test
    fun `Customer Id - Test get customer id`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID, null)
        } returns encryptedCustomerId
        every { Encryption.getInstance(context).decrypt(encryptedCustomerId) } returns customerId
        assertEquals(authManager.customerId, customerId)
    }

    @Test
    fun `Customer Id - Test get customer id if  an error`() {
        setupCustomerId()

        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID, null)
        } returns encryptedCustomerId
        every { Encryption.getInstance(context).decrypt(encryptedCustomerId) } throws Exception()
        val authManager = setUpAuthManager()
        val result = authManager.customerId
        verifyError()
        assertNull(result)
    }

    @Test
    fun `Temp Customer Id - Test set temp customer id`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID,
                    Encryption.getInstance(context).encrypt(customerId)
            )
        } returns mockk(relaxed = true)
        every {
            authSharePref.getString(
                    SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID, ""
            )
        } returns encryptedCustomerId
        every { Encryption.getInstance(context).decrypt(encryptedCustomerId) } returns customerId
        authManager.tempCustomerId = customerId
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID,
                    encryptedCustomerId
            ).apply()
        }
        authManager.tempCustomerId isEqualTo customerId
    }

    @Test
    fun `Temp Customer Id - Test set temp customer id if an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(customerId) } throws Exception("Exception")
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID,
                    Encryption.getInstance(context).encrypt(customerId)
            )
        } returns mockk(relaxed = true)
        authManager.tempCustomerId = customerId
        verifyError()
    }

    @Test
    fun `Temp Customer Id - Test get temp customer id`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(
                    SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID, ""
            )
        } returns encryptedCustomerId
        every { Encryption.getInstance(context).decrypt(encryptedCustomerId) } returns customerId
        assertEquals(authManager.tempCustomerId, customerId)
    }

    @Test
    fun `Temp Customer Id - Test get temp customer id if an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID, null)
        } returns encryptedCustomerId
        every { Encryption.getInstance(context).decrypt(encryptedCustomerId) } throws Exception()
        val result = authManager.tempCustomerId
        verifyError()
        assertNull(result)
    }

    @Test
    fun `CustomerIdOrEmpty - Test customerIdOrEmpty if CustomerId present`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        assertEquals(authManager.customerIdOrEmpty, customerId)
    }

    @Test
    fun `CustomerIdOrEmpty - Test customerIdOrEmpty if CustomerId not present`() {
        val authManager = setUpAuthManager()
        assertEquals(authManager.customerIdOrEmpty, "")
    }

    @Test
    fun `Encrypted Customer Id - Test encrypted customer id`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        assertEquals(authManager.encryptedCustomerId, encryptedCustomerId)
    }

    @Test
    fun `Refresh Token - Test get refresh token`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN, null)
        } returns encryptedRefreshToken
        every {
            Encryption.getInstance(context).decrypt(encryptedRefreshToken)
        } returns refreshToken
        val result = authManager.refreshToken
        assertEquals(result, refreshToken)
    }

    @Test
    fun `Refresh Token - Test get refresh token if an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN, null)
        } returns encryptedRefreshToken
        every { Encryption.getInstance(context).decrypt(encryptedRefreshToken) } throws Exception()
        val result = authManager.refreshToken
        verifyError()
        assertNull(result)
    }

    @Test
    fun `Refresh Token - Test setRefreshToken if refreshToken param is valid`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            Encryption.getInstance(context).encrypt(refreshToken)
        } returns encryptedRefreshToken
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN, encryptedRefreshToken
            )
        } returns mockk(relaxed = true)
        val result = authManager.setRefreshToken(refreshToken)
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN,
                    encryptedRefreshToken
            )
        }
        assertTrue(result)
    }

    @Test
    fun `Refresh Token - Test setRefreshToken if refreshToken param is NULL`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        val result = authManager.setRefreshToken(null)
        assertFalse(result)
    }

    @Test
    fun `Refresh Token - Test setRefreshToken if an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(refreshToken) } throws Exception(
                "Exception"
        )
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN, encryptedRefreshToken
            )
        } returns mockk(relaxed = true)
        val result = authManager.setRefreshToken(refreshToken)
        verifyError()
        assertFalse(result)
    }

    @Test
    fun `Salesforce Token - Test get salesforce token`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN, null)
        } returns encryptedSalesforceToken
        every {
            Encryption.getInstance(context).decrypt(encryptedSalesforceToken)
        } returns salesforceToken
        val result = authManager.salesforceToken
        verify {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN, null)
        }
        assertEquals(result, salesforceToken)
    }

    @Test
    fun `Salesforce Token - Test get salesforce token with an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN, null)
        } returns encryptedSalesforceToken
        every {
            Encryption.getInstance(context).decrypt(encryptedSalesforceToken)
        } throws Exception("Exception")
        val result = authManager.salesforceToken
        verifyError()
        assertNull(result)
    }

    @Test
    fun `Salesforce Token - Test set salesforce token`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            Encryption.getInstance(context).encrypt(salesforceToken)
        } returns encryptedSalesforceToken
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN,
                    encryptedSalesforceToken
            )
        } returns mockk(relaxed = true)
        val result = authManager.setSalesforceToken(salesforceToken)
        verifyAuthPrefPutStringCall(
                SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN,
                encryptedSalesforceToken
        )
        assertTrue(result)
    }

    @Test
    fun `Salesforce Token - Test set salesforce token if an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(salesforceToken) } throws Exception("")
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN,
                    encryptedSalesforceToken
            )
        } returns mockk(relaxed = true)
        val result = authManager.setSalesforceToken(salesforceToken)
        verifyError()
        assertFalse(result)
    }

    @Test
    fun `Salesforce Token - Test set salesforce token expiry when token expiry time is zero`() {
        val authManager = setUpAuthManager()
        val expiryInMillis = 0L
        val currentMillis = 10000L
        authManager.setSalesforceTokenExpiry(expiryInMillis)
        verify {
            authSharePref.edit().putLong(
                    SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN,
                    expiryInMillis + currentMillis
            ) wasNot Called
        }
    }

    @Test
    fun `Salesforce Token - Test set salesforce token expiry when token expiry time greater then zero`() {
        val authManager = setUpAuthManager()
        val expiryInMillis = 1000L
        val currentMillis = 10000L
        mockkObject(DeviceUtils.Application)
        every { DeviceUtils.Application.currentSystemTimeInMillis() } returns currentMillis
        every {
            authSharePref.edit().putLong(
                    SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN,
                    expiryInMillis + currentMillis
            )
        } returns mockk(relaxed = true)
        authManager.setSalesforceTokenExpiry(expiryInMillis)
        verify {
            authSharePref.edit().putLong(
                    SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN,
                    expiryInMillis + currentMillis
            )
        }
    }

    @Test
    fun `Salesforce Token - Test if salesforceToken expired given expiry time is zero`() {
        val authManager = setUpAuthManager()
        val expiryTimeInMillis = 0L
        every {
            authSharePref.getLong(
                    SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN, 0
            )
        } returns (expiryTimeInMillis)
        assertTrue(authManager.isSalesforceTokenExpired)
    }

    @Test
    fun `Salesforce Token - Test if salesforceToken expired given expiry time is greater than current time`() {
        val authManager = setUpAuthManager()
        val expiryTimeInMillis = 11000L
        val currentMillis = 10000L
        mockkObject(DeviceUtils.Application)
        every { DeviceUtils.Application.currentSystemTimeInMillis() } returns currentMillis
        every {
            authSharePref.getLong(
                    SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN, 0
            )
        } returns (expiryTimeInMillis + currentMillis)
        assertFalse(authManager.isSalesforceTokenExpired)
    }

    @Test
    fun `Password - Test get password`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(
                    SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD, null
            )
        } returns encryptedPassword
        every { Encryption.getInstance(context).decrypt(encryptedPassword) } returns password
        val result = authManager.password
        verify { authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD, null) }
        assertEquals(result, password)
    }

    @Test
    fun `Password - Test get password with an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every {
            authSharePref.getString(
                    SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD, null
            )
        } returns encryptedPassword
        every { Encryption.getInstance(context).decrypt(encryptedPassword) } throws Exception()
        val result = authManager.password
        verifyError()
        assertNull(result)
    }

    @Test
    fun `Password - Test set password with valid password`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(password) } returns encryptedPassword
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD, encryptedPassword)
        } returns mockk(relaxed = true)
        val result = authManager.setPassword(password)
        verifyAuthPrefPutStringCall(
                SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD,
                encryptedPassword
        )
        assertTrue(result)
    }

    @Test
    fun `Password - Test set password with empty password`() {
        val authManager = setUpAuthManager()
        val result = authManager.setPassword("")
        assertFalse(result)
    }

    @Test
    fun `Password - Test set password if an error`() {
        setupCustomerId()
        val authManager = setUpAuthManager()
        every { Encryption.getInstance(context).encrypt(password) } throws Exception()
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD, encryptedPassword)
        } returns mockk(relaxed = true)
        val result = authManager.setPassword(password)
        verifyError()
        assertFalse(result)
    }

    @Test
    fun `Sign out - Test user sign out`() {
        val authManager = setUpAuthManager()
        every {
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN)
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID)
        } returns mockk(relaxed = true)
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID, null)
        } returns null
        every {
            authSharePref.edit()
                    .remove(SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP)
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN)
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN)
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit()
                    .remove(SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN)
        } returns mockk(relaxed = true)
        authManager.userSignedOut()
        verify {
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN)
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID)
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER)
            authSharePref.edit()
                    .remove(SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP)
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN)
            authSharePref.edit().remove(SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN)
            authSharePref.edit()
                    .remove(SharedPreferenceConstants.AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN)
        }

        authManager.customerId isEqualTo null
    }

    @Test
    fun `FirstSignIn - Test First Sign In`() {
        val authManager = setUpAuthManager()
        val setFirstSignIn = true
        every {
            authSharePref.edit().putBoolean(
                    SharedPreferenceConstants.AuthPrefs.Keys.IS_FIRST_SIGN_IN, setFirstSignIn
            )
        } returns mockk(relaxed = true)
        authManager.isFirstSignIn = setFirstSignIn
        verify {
            authSharePref.edit().putBoolean(
                    SharedPreferenceConstants.AuthPrefs.Keys.IS_FIRST_SIGN_IN,
                    setFirstSignIn
            )
        }
        every {
            authSharePref.getBoolean(
                    SharedPreferenceConstants.AuthPrefs.Keys.IS_FIRST_SIGN_IN, true
            )
        } returns true
        assertTrue(authManager.isFirstSignIn)
    }

    @Test
    fun `CustomerId Flow`() {
        val authManager = setUpAuthManager()
        assertTrue(authManager.customerIdFlow is Flow)
    }

    @Test
    fun `SignInStatus Flow`() {
        val authManager = setUpAuthManager()
        assertTrue(authManager.signInStatusFlow is StateFlow)
    }

    @Suppress("LongMethod")
    @Test
    fun `Sign In - EAA Sign In Info`() {
        val authManager = setUpAuthManager()
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD, any<String>())
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN, any<String>())
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP, any<String>()
            )
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN, any<String>()
            )
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER, any<String>()
            )
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID, any<String>())
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID, any<String>())
        } returns mockk(relaxed = true)

        authManager.saveEaaSignInInfo(password, eaaSignInModel)
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID,
                    any<String>()
            )
        }
    }

    @Test
    fun `Sign In - EAA Sign In Otp Required Info`() {
        val authManager = setUpAuthManager()
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD, any<String>())
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID, any<String>())
        } returns mockk(relaxed = true)

        authManager.saveEaaSignInOtpRequiredInfo(password, customerId)
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.PASSWORD,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID,
                    any<String>()
            )
        }
    }

    @Suppress("LongMethod")
    @Test
    fun `Sign In - EAA Sign In Otp Complete Info`() {
        val authManager = setUpAuthManager()
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN, any<String>())
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP, any<String>()
            )
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN, any<String>()
            )
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER, any<String>()
            )
        } returns mockk(relaxed = true)
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID, any<String>())
        } returns mockk(relaxed = true)
        every {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID, "")
        } returns customerId
        every {
            authSharePref.edit()
                    .putString(SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID, any<String>())
        } returns mockk(relaxed = true)

        authManager.saveEaaSignInOtpCompleteInfo(accessToken, 10, refreshToken, rewardsNumber)
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.ACCESS_TOKEN,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REFRESH_TOKEN,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.REWARDS_NUMBER,
                    any<String>()
            )
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.CUSTOMER_ID,
                    any<String>()
            )
        }
        verify {
            authSharePref.getString(SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID, "")
        }
        verify {
            authSharePref.edit().putString(
                    SharedPreferenceConstants.AuthPrefs.Keys.TEMP_CUST_ID,
                    any<String>()
            )
        }
    }

    @Test
    fun `Sign In - return true`() {
        //Given that
        setupCustomerId()
        val authManager = setUpAuthManager()

        //When execute
        val result = authManager.isUserSignedIn()

        //Then result
        result isEqualTo true
    }
}
