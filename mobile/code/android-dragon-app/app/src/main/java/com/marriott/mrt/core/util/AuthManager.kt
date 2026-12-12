package com.marriott.mrt.core.util

import android.content.Context
import android.content.SharedPreferences
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.logging.TLogger.d
import com.marriott.mrt.core.logging.TLogger.e
import com.marriott.mrt.core.util.AuthStatus.UserNotSignedIn
import com.marriott.mrt.core.util.AuthStatus.UserSignedIn
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.EAA
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.AuthPrefs
import com.marriott.mrt.v10.core.persistence.models.hrt.HrtRequiredModel
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.util.DeviceUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Named

class AuthManager @Inject constructor(
        @ApplicationContext private val context: Context,
        @param:Named(AuthPrefs.NAME) private val mAuthSharedPrefs: SharedPreferences,
        @param:Named(
                SharedPreferenceConstants.RewardsNumberPrefs.NAME
        ) private val rewardSharedPrefs:
        SharedPreferences,
        applicationScope: CoroutineScope
) {

    companion object {
        private val TAG = AuthManager::class.java.simpleName
        private const val ONE_MIN: Long = 60
    }

    private var cachedBasicToken: String = AppConfig.DSAP_HEADER_AUTHORIZATION_BASIC
    private var isBasicTokenUpdatedForSession = false

    /**
     * Local encryption reference used to encrypt/decrypt values in transport
     */
    private val mEncryption: Encryption by lazy {
        Encryption.getInstance(context)
    }

    /**
     * Get the encrypted customer ID. This can be used when we want to identify different users
     * without exposing/storing their unencrypted customer ID.
     */
    val encryptedCustomerId: String?
        get() = mAuthSharedPrefs.getString(AuthPrefs.Keys.CUSTOMER_ID, null)

    //local reference to prevent having to decrypt repeatedly
    private var _customerId: String? = null

    /**
     * Decrypted Customer ID from Auth Preferences. Customer ID is held onto in memory until it is
     * cleared manually to prevent frequent decryption calls.
     */
    val customerId: String?
        get() = try {
            if (_customerId == null) {
                _customerId = mAuthSharedPrefs.getString(AuthPrefs.Keys.CUSTOMER_ID, null)?.let {
                    mEncryption.decrypt(it)
                }
            }
            _customerId
        } catch (e: Exception) {
            e(TAG, e.message)
            null
        }

    /**
     * channel to monitor the Customer ID as a Flow as it changes.
     */
    private val _customerIdFlow: MutableStateFlow<String> = MutableStateFlow(customerId.orEmpty())
    val customerIdFlow: Flow<String> = _customerIdFlow

    /**
     * utility for Kotlin access to return a null safe string instead of having to provide defaults everywhere.
     *
     * @return customer id or empty string
     */
    val customerIdOrEmpty: String
        get() = customerId ?: ""

    /**
     * Channel created to send the sign-in/authentication events to the
     * receiver
     */
    private val signInStatusChannel = MutableStateFlow<AuthStatus>(UserNotSignedIn)
    val signInStatusFlow: StateFlow<AuthStatus>
        get() = signInStatusChannel

    /**
     * Get the Rewards Number from memory or shared prefs
     */
    private var _rewardsNumber: String? = null
    val rewardsNumber: String?
        get() {
            if (_rewardsNumber == null) {
                _rewardsNumber = try {
                    mAuthSharedPrefs.getString(AuthPrefs.Keys.REWARDS_NUMBER, null)
                            ?.let { mEncryption.decrypt(it) }
                } catch (e: Exception) {
                    e(TAG, e.message)
                    null
                }
            }

            return _rewardsNumber
        }

    /**
     * Access Token pulled from the prefs and decrypted each time it is accessed.
     */
    private var _accessToken: String? = null
    val accessToken: String?
        get() {
            if (_accessToken == null) {
                _accessToken = try {
                    mAuthSharedPrefs.getString(AuthPrefs.Keys.ACCESS_TOKEN, null)
                            ?.let { mEncryption.decrypt(it) }
                } catch (e: Exception) {
                    e(TAG, e.message)
                    null
                }
            }

            return _accessToken
        }

    /**
     * Return the expiration time of Access token in milliseconds
     */
    val expiresInTimestamp: Long?
        get() = try {
            mAuthSharedPrefs.getString(AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP, null)?.let {
                mEncryption.decrypt(it).toLong()
            }
        } catch (e: Exception) {
            e(TAG, e.message)
            null
        }

    /**
     * Return false if the [expiresInTimestamp] value is greater than the current system time or is
     * null/unknown
     */
    val isAccessTokenExpired: Boolean
        get() = expiresInTimestamp?.let { timestamp ->
            DeviceUtils.Application.currentSystemTimeInMillis() >= timestamp
        } ?: false

    /** Returns refresh token */
    private var _refreshToken: String? = null
    val refreshToken: String?
        get() {
            if (_refreshToken == null) {
                d(TAG, "Getting REFRESH_TOKEN")
                _refreshToken = try {
                    mAuthSharedPrefs.getString(AuthPrefs.Keys.REFRESH_TOKEN, null)?.let {
                        mEncryption.decrypt(it)
                    }

                } catch (e: Exception) {
                    e(TAG, e.message)
                    null
                }
            }

            return _refreshToken
        }

    /** Returns salesforce token. */
    private var _salesforceToken: String? = null
    val salesforceToken: String?
        get() {
            if (_salesforceToken == null) {
                _salesforceToken = try {
                    mAuthSharedPrefs.getString(AuthPrefs.Keys.SALESFORCE_TOKEN, null)?.let {
                        mEncryption.decrypt(it)
                    }

                } catch (e: Exception) {
                    e(TAG, e.message)
                    null
                }
            }

            return _salesforceToken
        }

    /** Returns the user password. */
    val password: String?
        get() {
            d(TAG, "Getting PASSWORD")
            val encryptedPassword = mAuthSharedPrefs.getString(AuthPrefs.Keys.PASSWORD, null)
            return try {
                mEncryption.decrypt(encryptedPassword)
            } catch (e: Exception) {
                e(TAG, e.message)
                null
            }
        }

    /**
     * Adding this for MFA, user should not be signed in until MFA is done.
     * So to avoid user from being signed in creating this new temp customer id
     */
    var tempCustomerId: String?
        get() = try {
            mAuthSharedPrefs.getString(AuthPrefs.Keys.TEMP_CUST_ID, "")?.let {
                mEncryption.decrypt(
                        it
                )
            }
        } catch (e: Exception) {
            e(TAG, e.message)
            null
        }
        set(tempCustomerId) {
            try {
                mAuthSharedPrefs.edit().putString(
                        AuthPrefs.Keys.TEMP_CUST_ID,
                        mEncryption.encrypt(tempCustomerId)
                ).apply()
            } catch (e: Exception) {
                e(TAG, e.message)
            }
        }

    /**
     * Check if a user has signed in on this device before
     *
     * @return true if no user has signed in on this device before
     */
    var isFirstSignIn: Boolean
        get() = mAuthSharedPrefs.getBoolean(AuthPrefs.Keys.IS_FIRST_SIGN_IN, true)
        set(isFirstSignIn) {
            mAuthSharedPrefs.edit().putBoolean(AuthPrefs.Keys.IS_FIRST_SIGN_IN, isFirstSignIn)
                    .apply()
        }

    /**
     * A Check to see if the Salesforce token is expired or not. Checks prefs for expiration time
     * and compares that against current device time.
     */
    val isSalesforceTokenExpired: Boolean
        get() {
            val time = mAuthSharedPrefs.getLong(AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN, 0)
            return if (time == 0L) {
                true
            } else {
                time < DeviceUtils.Application.currentSystemTimeInMillis()
            }
        }

    init {
        postCustomerId(customerId)
        postSignInStatus(
                if (customerId.isNullOrEmpty()) UserNotSignedIn else UserSignedIn
        )
        applicationScope.launch {
            collectCustomerIDChanges()
        }
    }

    /**
     * Encrypt and store the access token to the auth shared prefs.
     * @return true if [accessToken] was persisted successfully
     */
    fun setAccessToken(accessToken: String): Boolean = try {
        _accessToken = accessToken
        mAuthSharedPrefs.edit().putString(
                AuthPrefs.Keys.ACCESS_TOKEN,
                mEncryption.encrypt(accessToken)
        ).apply()
        true
    } catch (e: Exception) {
        e(TAG, e.message)
        false
    }

    /**
     * Encrypt and store the customer to the auth shared prefs and post the update to the
     * local value and flow.
     * @return true if [customerId] was persisted successfully
     */
    fun setCustomerId(customerId: String?): Boolean = try {
        mAuthSharedPrefs.edit().putString(
                AuthPrefs.Keys.CUSTOMER_ID,
                mEncryption.encrypt(customerId)
        ).apply()
        postCustomerId(customerId)
        true
    } catch (e: Exception) {
        e(TAG, e.message)
        false
    }

    /**
     * Encrypt and store the rewards number to the auth shared preferences.
     * @return true if [rewardsNumber] was persisted successfully
     */
    fun setRewardsNumber(rewardsNumber: String?): Boolean = try {
        mAuthSharedPrefs.edit().putString(
                AuthPrefs.Keys.REWARDS_NUMBER,
                mEncryption.encrypt(rewardsNumber)
        ).apply()
        true
    } catch (e: Exception) {
        e(TAG, e.message)
        false
    }

    /**
     * Encrypt and store the token expiration time to the auth preferences. This will store the
     * system time in milliseconds when the access token should be considered expired. To account
     * for network delays, one minute will be subtracted from the provided [expiresInSeconds] time
     * so the app will be more likely to avoid 401 error handling.
     * @param expiresInSeconds The duration the token is valid for in seconds. This will be added to
     * the current system time minus one minute so the expiration time instead of duration will be
     * saved.
     * @return true if [expiresInSeconds] was persisted successfully
     */
    fun setExpiresIn(expiresInSeconds: Int?): Boolean = try {
        expiresInSeconds?.let {
            mAuthSharedPrefs.edit().putString(
                    AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP,
                    mEncryption.encrypt(
                            (
                                DeviceUtils.Application.currentSystemTimeInMillis() +
                                    TimeUnit.SECONDS.toMillis(it.toLong() - ONE_MIN)
                                    ).toString()
                    )
            ).apply()
            true
        } ?: false
    } catch (e: Exception) {
        e(TAG, e.message)
        false
    }

    /**
     * Encrypt and store the refresh token to the auth shared prefs.
     * @return true if [refreshToken] was persisted successfully
     */
    fun setRefreshToken(refreshToken: String?): Boolean = try {
        _refreshToken = refreshToken
        refreshToken?.let {
            mAuthSharedPrefs.edit().putString(
                    AuthPrefs.Keys.REFRESH_TOKEN,
                    mEncryption.encrypt(it)
            ).apply()
            true
        } ?: false
    } catch (e: Exception) {
        e(TAG, e.message)
        false
    }

    /**
     * Encrypt and store the salesforce token to the auth shared prefs.
     * @return true if [salesforceToken] was persisted successfully
     */
    fun setSalesforceToken(salesforceToken: String): Boolean = try {
        _salesforceToken = salesforceToken
        mAuthSharedPrefs.edit().putString(
                AuthPrefs.Keys.SALESFORCE_TOKEN,
                mEncryption.encrypt(salesforceToken)
        ).apply()
        true
    } catch (e: Exception) {
        e(TAG, e.message)
        false
    }

    /**
     * Set salesforce token expiry time and store it in auth shared prefs.
     */
    fun setSalesforceTokenExpiry(tokenExpiry: Long) {
        if (tokenExpiry <= 0) {
            return
        }
        val totalTime = DeviceUtils.Application.currentSystemTimeInMillis() + tokenExpiry
        mAuthSharedPrefs.edit().putLong(
                AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN,
                totalTime
        ).apply()
    }

    /**
     * Encrypts and stores the given [userName] to SharedPreferences so we can show while re-signing.
     * [userName] can either be an e-mail or a reward number.
     *
     * @param userName the given e-mail or reward number
     */
    fun rememberUserName(userName: String) {
        val rewardNumber = rewardSharedPrefs.getString(
                SharedPreferenceConstants.RewardsNumberPrefs.Keys.REWARDS_NUMBER,
                null
        )

        if (rewardNumber.isNullOrEmpty()) {
            try {
                rewardSharedPrefs.edit().apply {
                    val encryptedUseName = mEncryption.encrypt(userName)
                    putString(
                            SharedPreferenceConstants.RewardsNumberPrefs.Keys.EMAIL_OR_REWARDS_NUMBER,
                            encryptedUseName
                    )
                }.apply()
            } catch (e: Exception) {
                e(TAG, "Encryption failed: ${e.message}")
            }
        }
    }

    /**
     * Encrypt and store the user's password to the auth shared prefs to be used for
     * biometrics.
     */
    fun setPassword(password: String): Boolean = if (password.isEmpty()) {
        false
    } else {
        try {
            mAuthSharedPrefs.edit().putString(
                    AuthPrefs.Keys.PASSWORD,
                    mEncryption.encrypt(password)
            ).apply()
            true
        } catch (e: Exception) {
            e(TAG, e.message)
            false
        }
    }

    /**
     * Save the EAA signing information to preferences when sign in is complete and no OTP is required.
     */
    fun saveEaaSignInInfo(password: String, eaaSignInModel: EAASignInModel) {
        setPassword(password)
        setAccessToken(eaaSignInModel.accessToken)
        setExpiresIn(eaaSignInModel.expiresIn)
        setRefreshToken(eaaSignInModel.refreshToken)
        isFirstSignIn = false
        setRewardsNumber(eaaSignInModel.rewardsNumber)
        setCustomerId(eaaSignInModel.altCustomerId)
        tempCustomerId = ""
    }

    /**
     * Save the first step of EAA sign in information to preferences when OTP is required. Once
     * OTP is passed, call [saveEaaSignInOtpCompleteInfo] to complete sign in.
     */
    fun saveEaaSignInOtpRequiredInfo(password: String, tempCustomerId: String) {
        setPassword(password)
        this.tempCustomerId = tempCustomerId
    }

    /**
     * Save the second and final step of EAA sign in information to preferences when OTP is passed.
     * This completes the users EAA OTP sign in and clears the temporary customerId.
     */
    fun saveEaaSignInOtpCompleteInfo(
            accessToken: String,
            expiresIn: Int?,
            refreshToken: String,
            rewardsNumber: String
    ) {
        setAccessToken(accessToken)
        setExpiresIn(expiresIn)
        setRefreshToken(refreshToken)
        isFirstSignIn = false
        setRewardsNumber(rewardsNumber)
        setCustomerId(tempCustomerId)
        tempCustomerId = ""
    }

    /**
     * This method returns the Basic Auth cached in memory.
     */
    fun getBasicToken(): String = cachedBasicToken

    /**
     * Updates the cached basic auth token once per app session after feature flag refresh.
     *
     * @param force When true, bypasses the once-per-session guard (debug force refresh only).
     */
    fun updateBasicToken(useCnClientId: Boolean, force: Boolean = false) {
        if (!force && isBasicTokenUpdatedForSession) {
            return
        }
        cachedBasicToken = resolveBasicToken(useCnClientId)
        isBasicTokenUpdatedForSession = true
    }

    private fun resolveBasicToken(useCnClientId: Boolean): String =
        if (useCnClientId) {
            AppConfig.CN_CLIENT_ID
        } else {
            AppConfig.DSAP_HEADER_AUTHORIZATION_BASIC
        }

    /**
     * function to be called to update the SignIn Status channel to emit to all collectors.
     */
    fun postSignInStatus(status: AuthStatus) {
        signInStatusChannel.value = status
    }

    /**
     * Called when the user should be logged out and everything should be cleared from memory and
     * preferences.
     */
    fun userSignedOut() {
        mAuthSharedPrefs.edit().apply {
            remove(AuthPrefs.Keys.ACCESS_TOKEN)
            remove(AuthPrefs.Keys.CUSTOMER_ID)
            remove(AuthPrefs.Keys.REWARDS_NUMBER)
            remove(AuthPrefs.Keys.TEMP_CUST_ID)
            remove(AuthPrefs.Keys.EXPIRES_IN_TIMESTAMP)
            remove(AuthPrefs.Keys.REFRESH_TOKEN)
            remove(AuthPrefs.Keys.SALESFORCE_TOKEN)
            remove(AuthPrefs.Keys.SALESFORCE_TOKEN_EXPIRES_IN)
        }.apply()
        postCustomerId(null)
        _accessToken = null
        _refreshToken = null
        _salesforceToken = null
    }

    /**
     * Return true if the customerId is not null or empty
     * Else false
     */
    fun isUserSignedIn(): Boolean = customerId.isNullOrEmpty().not()

    private fun postCustomerId(customerId: String?) {
        _customerId = customerId
        _customerIdFlow.value = customerId.orEmpty()
    }

    private suspend fun collectCustomerIDChanges() {
        customerIdFlow.collect {
            if (it.isEmpty()) {
                // signed out user
                CrashReporter.addSessionProperty(EAA.KEY_PROPERTY, EAA.VAL_NONE)
            } else {
                // signed in EAA/ForgeRock user
                CrashReporter.addSessionProperty(EAA.KEY_PROPERTY, EAA.VAL_ON)
            }
        }
    }
}

/**
 * Used to represent the current authentication status of the app. For example, [UserNotSignedIn]
 * would indicate that no user is signed in to the app, [UserSignedIn] would inciate that a user is
 * signed in to the app, [SignInRequired] would indicate that we should prompt the user to sign in,
 * etc.
 *
 * AuthManager's "signInStatusFlow" value acts as the source of truth for accessing this state.
 */
sealed class AuthStatus {
    /**
     * This flag tells the observer to show the sign-in screen.
     */
    data object SignInRequired : AuthStatus()

    /**
     * This Flag tells the observer that the user has just been signed out. This can occur when
     * the user fails to sign in again when [SignInRequired] is
     * the status. After this is handled, their status will usually be updated to
     * [UserNotSignedIn].
     */
    data object UserSignedOut : AuthStatus()

    /**
     * This flag notifies the observer that the user is signed in. This occurs if the user was
     * already signed in, has just signed in, joined, or created an account.
     */
    data object UserSignedInSuccess : AuthStatus()

    /**
     * This flag notifies the observer for User's sign-in status.Flag is used as parameter.
     *
     * Posting this status will force the app to show the signed-in screen for screens that
     * require sign in.
     */
    data object UserSignedIn : AuthStatus()

    /**
     * This Flag tells the observer that the user has just been signed out and
     * push notification should be revoked. This can occur when the user manually
     * signs out. After this is handled, their status will usually be updated to
     * [UserNotSignedIn].
     */
    data object UserSignedOutManually : AuthStatus()

    /**
     * This flag tells the observer when an elevated token is required. This is posted from
     * HRTInterceptor and can occur when any high risk transaction returns a specific 403
     * response. The app will show a dialog from AuthViewModel to prompt the user to
     * authenticate for the elevated token.
     */
    data class ElevatedTokenRequired(val hrtRequiredModel: HrtRequiredModel?) : AuthStatus()

    /**
     * This flag tells the observer when the user has successfully authenticated to receive an
     * elevated token. HRTInterceptor will receive this status and retry the original call that
     * required the elevated token.
     */
    data object ElevatedTokenSuccess : AuthStatus()

    /**
     * This flag tells the observer when the user failed to authenticate to receive an elevated
     * token. HRTInterceptor will receive this status and let the original failed HRT 403
     * response pass through.
     */
    data object ElevatedTokenFailure : AuthStatus()

    /**
     * Indicates that there is no signed in user.
     *
     * Posting this status will force the app to show the signed-out screen for screens that
     * require sign in.
     */
    data object UserNotSignedIn : AuthStatus()
}
