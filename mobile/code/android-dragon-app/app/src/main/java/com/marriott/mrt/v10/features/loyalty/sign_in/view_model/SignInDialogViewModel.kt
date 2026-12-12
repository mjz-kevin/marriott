package com.marriott.mrt.v10.features.loyalty.sign_in.view_model

import android.content.Context
import android.content.SharedPreferences
import android.widget.CompoundButton
import androidx.core.text.isDigitsOnly
import androidx.core.util.PatternsCompat
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.core.extensions.extractUrl
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.persistence.SharedPreferencesConstants
import com.marriott.mrt.core.persistence.SharedPreferencesConstants.RewardsNumberPrefs.Keys.EMAIL_OR_REWARDS_NUMBER
import com.marriott.mrt.core.persistence.SharedPreferencesConstants.RewardsNumberPrefs.Keys.REWARDS_NUMBER
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.util.Encryption
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.core.util.StringConstants.APIErrorReasonConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.LoginScreen.PROPERTY_TIMER_EAA_SIGN_IN
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.LoginScreen.TRANSACTION
import com.marriott.mrt.v10.core.persistence.Converters
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.quick_login.QuickLoginCredentialModel
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.quick_login.QuickLoginRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.gqlToEmbraceProperties
import com.marriott.mrt.v10.core.util.PhoneUtils.formatChinesePhoneNumber
import com.marriott.mrt.v10.core.util.PhoneUtils.isChinesePhoneNumber
import com.marriott.mrt.v10.features.common.mfa.utils.HRTMFAEvent
import com.marriott.mrt.v10.features.common.mfa.utils.MFAUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.QuickLoginItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class SignInDialogViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val signInRepository: SignInRepository,
        private val configRepository: ConfigRepository,
        private val quickLoginRepository: QuickLoginRepository,
        private val debugRepository: DebugRepository,
        @ApplicationContext context: Context,
        @param:Named(
                SharedPreferencesConstants.RewardsNumberPrefs.NAME
        ) private val mRewardSharedPrefs: SharedPreferences,
        private val contentResolver: MRTContentResolver,
        private val biometricUtil: BiometricUtil,
        private val analytics: SignInDialogAnalytics,
        private val mfaUtils: MFAUtils
) : MarriottBaseViewModel<SignInDialogState, SignInDialogEvent>(analytics) {

    companion object {
        private val TAG = SignInDialogViewModel::class.java.simpleName
        private const val REWARDS_NUMBER_NO_OF_CHARS_MASKED = 5
        private const val QUICK_LOGIN_IMPORT = "Import"
        private const val QUICK_LOGIN_EXPORT = "Export"
        private const val QUICK_LOGIN_USER = "User"
    }

    private var aboutPrivacyUrl: String = ""
    private var isRewardMasked: Boolean = false
    private var hasSignedIn: Boolean = false
    private var observeSignInJob: Job? = null
    private var hasUserTappedSignInButton = false

    private val mEncryption: Encryption by lazy {
        Encryption.getInstance(context)
    }

    init {
        enableBiometric(biometricUtil.isBiometricEnabled())
        setQuickLoginList()

        viewModelScope.launch {
            configRepository.config().collect { configModel ->
                aboutPrivacyUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                        contentResolver = contentResolver
                )
            }
        }
        viewModelScope.launch {
            mfaUtils.mfaEvent.collectLatest { mfaEvent ->
                when (mfaEvent) {
                    is HRTMFAEvent.HRTMFASuccess -> {
                        onDialogDismiss()
                    }

                    HRTMFAEvent.HRTMFAFailure -> {

                    }
                }
            }
        }

        try {
            val rewardsNumber = mRewardSharedPrefs.getString(REWARDS_NUMBER, null)
            if (rewardsNumber.isNullOrEmpty()) {
                val storedUserName = mRewardSharedPrefs.getString(EMAIL_OR_REWARDS_NUMBER, null)
                mEncryption.decrypt(storedUserName).also {
                    updateViewState(rewardsNumber = it)
                }
            } else {
                updateViewState(rewardsNumber = rewardsNumber)
            }
        } catch (e: Exception) {
            TLogger.e(TAG, "Decryption failed: ${e.message}")
        }

        initializeUserNameHint()

    }

    fun onClickQuickLoginItems(item: QuickLoginItem?) {
        item?.let {
            when (it.username) {
                QUICK_LOGIN_IMPORT -> {
                    sendEvent(SignInDialogEvent.NavigateToImportQuickLoginList)
                }
                QUICK_LOGIN_USER -> {
                    sendEvent(SignInDialogEvent.NavigateToAddCustomerEvent)
                }
                QUICK_LOGIN_EXPORT -> {
                    sendEvent(SignInDialogEvent.NavigateToExportQuickLoginList)
                }
                else -> {
                    updateState {
                        copy(
                                userName = it.username,
                                password = it.password,
                                isSubmitReady = true
                        )
                    }

                    handleSignInButtonClick()
                }
            }
        }
    }

    /**
     * Initialize the placeholder for user name edit text.
     * Because it will display different text between China and non-China.
     */
    private fun initializeUserNameHint() {
        updateState {
            copy(
                    userNameHint = if (LocaleUtils.isMainlandChinaLocale()) {
                        contentResolver.getString(
                                R.string.CN_LOGIN_PAGE_PHONE_OR_EMAIL_OR_REWARDS_NUMBER_TITLE
                        )
                    } else {
                        contentResolver.getString(R.string.LOGIN_PAGE_EMAIL_OR_REWARDS_NUMBER_TITLE)
                    }
            )
        }
    }

    private fun String.validateEmail(): Boolean =
            when {
                isNullOrEmpty() -> {
                    false
                }

                isDigitsOnly() -> {
                    count() >= 2
                }

                else -> {
                    PatternsCompat.EMAIL_ADDRESS.matcher(this).matches()
                }
            }

    private fun String.validatePassword(): Boolean = count() >= 2

    override fun buildInitialState(): SignInDialogState = SignInDialogState()

    fun closeDialog(userCancelled: Boolean) {
        if (userCancelled) {
            CrashReporter.cancelledTransaction(TRANSACTION)
        }
        sendEvent(SignInDialogEvent.NavigateBackEvent)
    }

    fun onDialogDismiss() {
        viewModelScope.launch {
            when {
                hasSignedIn -> {
                    authManager.postSignInStatus(AuthStatus.UserSignedInSuccess)
                }

                authManager.signInStatusFlow.firstOrNull() is AuthStatus.SignInRequired -> {
                    // the user failed to signed in again when it was required - sign them out
                    authManager.postSignInStatus(AuthStatus.UserSignedOut)
                }
            }
        }
    }

    /***
     * Send NeedHelp Event
     */
    fun onNeedHelpClicked() {
        val userName = (currentState.maskedUserName ?: currentState.userName).let {
            if (it.isNotEmpty() && it.contains(StringConstants.ASTERISK_CHAR)) {
                ""
            } else {
                it
            }
        }
        sendEvent(SignInDialogEvent.NavigateNeedHelpEvent(userName))
    }

    fun onJoinMarriottClicked() {
        cancelSignInStateChangeJob()
        sendEvent(SignInDialogEvent.NavigateJoinEvent)
    }

    fun onDataPrivacyCenterClicked() {
        sendEvent(SignInDialogEvent.NavigateDataPrivacyCenter(aboutPrivacyUrl))
    }

    fun onActivateAccountClicked() {
        analytics.trackActiveYourAccountButtonClick()
        sendEvent(SignInDialogEvent.NavigateActivateAccountEvent)
    }

    /**
     * This function performs signIn when user resets their password in logged out state
     */
    fun performAutoSignIn() {
        updateState {
            copy(
                    password = authManager.password.getOrDefault()
            )
        }

        signInPerform()
    }

    fun onUsernameChanged(userName: String) {
        updateState {
            // User Name got focus and masked data is cleared
            if (isRewardMasked) {
                isRewardMasked = false
            }

            val errorMsg = if (userName.validateEmail().not()) {
                contentResolver.getString(R.string.LOGIN_PAGE_INVALID_USERNAME)
            } else {
                null
            }

            copy(
                    userName = userName,
                    userNameErrorMsg = errorMsg,
                    isSubmitReady = userName.validateEmail() and currentState.password.validatePassword(),
                    maskedUserName = null
            )
        }
    }

    fun onPasswordChanged(password: String) {
        updateState {
            val errorMsg = if (password.validatePassword().not()) {
                contentResolver.getString(R.string.LOGIN_PAGE_INVALID_PASSWORD)
            } else {
                null
            }

            copy(
                    password = password,
                    passErrorMsg = errorMsg,
                    isSubmitReady = currentState.userName.validateEmail() and password.validatePassword()
            )
        }
    }

    private fun signInPerform() {
        updateState { copy(isSignInButtonLoading = true) }
        viewModelScope.launch {
            val userName =
                    if (LocaleUtils.isMainlandChinaLocale() && currentState.userName.isChinesePhoneNumber()) {
                        currentState.userName.formatChinesePhoneNumber()
                    } else {
                        currentState.userName
                    }
            val state = CrashReporter.addTransactionTimerProperty(
                    transactionTag = TRANSACTION,
                    timerPropertyKey = PROPERTY_TIMER_EAA_SIGN_IN,
                    trackWithTrace = true
            ) {
                signInRepository.signInUserViaEAA(
                        userName = userName,
                        password = currentState.password
                )
            }
            handleEAASignInState(state, currentState.password)

        }
    }

    private fun handleEAASignInState(state: LoadingState<EAASignInModel>, password: String) {
        state.proceedOnSuccess(
                onSuccessCallback = { eaaSignInModel ->
                    updateState {
                        copy(sigInApiError = null, isSignInButtonLoading = false)
                    }

                    addLoginSuccessBreadCrumb(
                            "handleEAASignInLoadingState",
                            "EAA Sign In Without MFA is SUCCESS"
                    )

                    if (eaaSignInModel.otpRequired) {
                        authManager.saveEaaSignInOtpRequiredInfo(
                                password = password,
                                tempCustomerId = eaaSignInModel.altCustomerId
                        )
                        CrashReporter.startTransaction(
                                CrashReporterConstants.MFAOptInScreen.TRANSACTION
                        )
                        cancelSignInStateChangeJob()
                        sendEvent(SignInDialogEvent.EAASignInDialogFragment(eaaSignInModel, hasUserTappedSignInButton))
                    } else {
                        CrashReporter.endTransaction(TRANSACTION)
                        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                        analytics.trackSignInSuccess(hasUserTappedSignInButton)
                        hasSignedIn = true
                        observeSignInStateChanges()
                        authManager.saveEaaSignInInfo(
                                password,
                                eaaSignInModel
                        )
                    }
                },
                onFailureCallback = {
                    addLoginFailureBreadCrumb(
                            "handleEAASignInLoadingState",
                        "EAA Sign In Without MFA is FAIL",
                        it
                    )
                    handleSignInError(it)
                    updateAutoSignIn(false)
                }
        )
    }

    private fun handleSignInError(apiError: ApiError?) {
        CrashReporter.failTransaction(
                tag = CrashReporterConstants.MFAOptInScreen.TRANSACTION,
                properties = apiError?.gqlToEmbraceProperties(),
                reason = apiError?.message
        )
        val properties = mutableMapOf<String, Any>().apply {
            this["apiError"] =
                    apiError?.message.orEmpty()
        }
        CrashReporter.endTransaction(
                tag = TRANSACTION,
                endReason = CrashReporterConstants.TRANSACTION_FAILED,
                properties = properties
        )
        if (apiError?.code == APIErrorReasonConstants.REASON_FORCE_CHANGE_PASSWORD_WITHOUT_HURDLE ||
            apiError?.code == APIErrorReasonConstants.REASON_FORCE_CHANGE_PASSWORD_WITH_HURDLE
        ) {
            analytics.trackFCPError()
            updateState {
                //Todo: This is a temp fix Until UXL team fixes this in next release.
                copy(
                        sigInApiError = apiError.message
                                ?: contentResolver.getString(R.string.FORCE_CHANGE_PASSWORD_ERROR),
                        messageInlineErrorTitle = contentResolver.getString(
                                R.string.FORCE_CHANGE_PASSWORD_TITLE
                        ),
                        messageInlineErrorButtonText = contentResolver.getString(
                                R.string.FORCE_CHANGE_PASSWORD_TITLE
                        ),
                        isSignInButtonLoading = false
                )
            }
        } else {
            analytics.trackAPIError(hasUserTappedSignInButton, apiError?.code.orEmpty())
            apiError?.message.let {
                val errorMessage =
                        if (LocaleUtils.isMainlandChinaLocale() && apiError?.code == APIErrorReasonConstants.REASON_PASSWORD_USERNAME_INVALID) {
                            contentResolver.getString(
                                    R.string.CN_LOGIN_PAGE_USERNAME_OR_PASSWORD_ERROR
                            )
                        } else {
                            it
                        }
                updateState {
                    copy(sigInApiError = errorMessage, isSignInButtonLoading = false)
                }
            }
        }
    }

    /**
     * Ensures only one coroutine is observing changes to authenticated state.
     */
    private fun observeSignInStateChanges() {
        if (observeSignInJob?.isActive != true) {
            observeSignInJob = viewModelScope.launch {
                // if successful user sign-in detected, close this dialog
                authManager.customerIdFlow.collect {
                    if (it.isNotEmpty()) {
                        closeDialog(false)
                    }
                }
            }
        }
    }

    /**
     * Cancel observeSignInJob if it's active so AuthManager state changes won't be observed. This
     * is used to ensure this doesn't continue to collect when this screen is in the background
     * behind other Dialog windows.
     */
    private fun cancelSignInStateChangeJob() {
        observeSignInJob?.cancel()
    }

    /**
     * Returns the masked rewards number
     *
     * @param rewardsNumber
     * the rewards number
     */
    private fun getMaskedRewardsNumber(rewardsNumber: String?) =
            when (rewardsNumber) {
                null -> {
                    StringConstants.EMPTY_STRING
                }

                else -> {
                    val maskedRewardsNumberBuilder = StringBuilder(rewardsNumber)
                    val maxSizeToBeMasked = when {
                        REWARDS_NUMBER_NO_OF_CHARS_MASKED > maskedRewardsNumberBuilder.length -> maskedRewardsNumberBuilder.length
                        else -> REWARDS_NUMBER_NO_OF_CHARS_MASKED
                    }
                    for (i in 0 until maxSizeToBeMasked) {
                        maskedRewardsNumberBuilder.setCharAt(i, StringConstants.ASTERISK_CHAR)
                    }
                    isRewardMasked = true
                    maskedRewardsNumberBuilder.toString()
                }
            }

    //Clear the Username field once got focus
    fun userNameFocused() {
        if (isRewardMasked) {
            sendEvent(SignInDialogEvent.RequestUserNameFocus)
        }
    }

    /***
     * For init username from navArgs
     */
    fun initUserName(userName: String?) {
        if (userName?.isNotEmpty() == true) {
            updateState {
                copy(
                        userName = userName,
                        maskedUserName = userName
                )
            }
            sendEvent(SignInDialogEvent.RequestPasswordFocus)
        }
    }

    //Update the UI with saved username by masking and give focus to password field
    private fun updateViewState(rewardsNumber: String) {
        updateState {
            copy(
                    userName = rewardsNumber,
                    maskedUserName = getMaskedRewardsNumber(rewardsNumber)
            )
        }
        sendEvent(SignInDialogEvent.RequestPasswordFocus)

    }

    /**
     * This function checks biometric option availability on device and displays biometric prompt
     * to authenticate. if IS_AUTO_SIGN_IN is true then no biometric prompt is shown as app
     * need not show biometric authentication prompt in Reset password flow while auto signing-in user.
     */
    fun setBiometricOptions() {
        biometricUtil.checkBiometricsAvailabilityOnDevice()

        if (!biometricUtil.isBiometricHardwareAvailable()) {
            enableBiometric(false)
        } else if (biometricUtil.isBiometricRegistered()) {
            if (!biometricUtil.createKey()) {
                updateState {
                    copy(
                            sigInApiError = contentResolver.getString(
                                    R.string.FINGERPRINT_AUTH_ERROR
                            )
                    )
                }
                CrashReporter.leaveBreadCrumb(
                        currentClass = SignInDialogViewModel::class.java,
                        methodName = "setBiometricOptions",
                        details = "Failed to createKey"
                )
                biometricUtil.setEnableBiometric(false)
            } else if (authManager.password != null) {
                if (biometricUtil.initCipher()) {
                    if (currentState.isBiometricEnabled) {
                        sendEvent(SignInDialogEvent.NavigateToBiometricDialog)
                    }
                } else {
                    updateState {
                        copy(
                                sigInApiError = contentResolver.getString(
                                        R.string.FINGERPRINT_AUTH_ERROR
                                )
                        )
                    }
                    CrashReporter.leaveBreadCrumb(
                            currentClass = SignInDialogViewModel::class.java,
                            methodName = "setBiometricOptions",
                            details = "Lock screen disabled"
                    )
                    biometricUtil.setEnableBiometric(false)
                }
            }
        }
    }

    /**
     * Click action for changePassword button in inline error message
     * which we get when an forceChangePassword error is seen
     */
    fun onClickChangePassword() {
        val changePasswordUrl = currentState.sigInApiError.orEmpty().extractUrl()
        if (changePasswordUrl?.isNotEmpty() == true) {
            sendEvent(SignInDialogEvent.NavigateToChangePasswordWebView(changePasswordUrl))
        }
    }

    fun handleSignInButtonClick() {
        CrashReporter.leaveBreadCrumb(
                currentClass = SignInDialogViewModel::class.java,
                methodName = "handleSignInButtonClick",
                details = "Sign In Clicked Manually"
        )
        if (currentState.userName.isBlank()) {
            onUsernameChanged(currentState.userName)
        }
        if (currentState.password.isBlank()) {
            onPasswordChanged(currentState.password)
        }
        sendEvent(SignInDialogEvent.DismissKeyboard)
        if (currentState.isSubmitReady) {
            CrashReporter.startTransaction(TRANSACTION)
            analytics.trackSignInButtonClick()
            handleSignIn()
        }
    }

    private fun handleBiometricSignIn() {
        if (biometricUtil.isBiometricRegistered()) {
            if (biometricUtil.initCipher()) {
                sendEvent(SignInDialogEvent.NavigateToBiometricDialog)
            } else {
                enableBiometric(false)
                updateState {
                    copy(
                            sigInApiError = contentResolver.getString(
                                    R.string.FINGERPRINT_AUTH_ERROR
                            )
                    )
                }
                CrashReporter.leaveBreadCrumb(
                        currentClass = SignInDialogViewModel::class.java,
                        methodName = "handleSignInButtonClick",
                        details = "Lock screen disabled"
                )
                CrashReporter.failTransaction(TRANSACTION, "Lock screen disabled")
                biometricUtil.setEnableBiometric(false)
            }

        } else {
            updateState {
                copy(
                        sigInApiError = contentResolver.getString(
                                R.string.FINGERPRINT_NOT_ENROLLED_ERROR
                        )
                )
            }
            CrashReporter.leaveBreadCrumb(
                    currentClass = SignInDialogViewModel::class.java,
                    methodName = "handleSignInButtonClick",
                    details = "Biometric not registered"
            )
            CrashReporter.failTransaction(TRANSACTION, "Biometric not registered")
        }
    }

    /**
     * For handling touch id
     */
    fun onEnableTouchIdCheckedChanged(switch: CompoundButton, isChecked: Boolean) {
        biometricUtil.setEnableBiometric(isChecked)
        enableBiometric(isChecked)
        if (!isChecked) {
            authManager.setPassword("")
        }
    }

    fun onTouchIdToggled(isToggled: Boolean) {
        biometricUtil.setEnableBiometric(isToggled)
        enableBiometric(isToggled)
        if (!isToggled) {
            authManager.setPassword("")
        }
    }

    fun onBiometricAuthenticated() {
        onBiometricAuthenticated(currentState.password)
    }

    fun onBiometricAuthenticated(passwordText: String) {
        if (authManager.password != null && passwordText.isBlank()) {
            updateState {
                copy(
                        password = authManager.password.getOrDefault()
                )
            }
        } else {
            updateState {
                copy(
                        password = passwordText
                )
            }

        }
        signInPerform()
        analytics.trackLogin(hasUserTapped = false)
        hasUserTappedSignInButton = false
    }

    fun onBiometricCancelled() {
        CrashReporter.cancelledTransaction(TRANSACTION)
        enableBiometric(false)
        biometricUtil.setEnableBiometric(false)
    }

    fun onBiometricError() {
        CrashReporter.failTransaction(TRANSACTION, "Biometric Error")
        enableBiometric(false)
        updateState {
            copy(
                    sigInApiError = contentResolver.getString(R.string.FINGERPRINT_AUTH_ERROR)
            )
        }
        biometricUtil.setEnableBiometric(false)
    }

    fun updateTouchId(isEnabled: Boolean) {
        enableBiometric(isEnabled)
    }

    fun updateAutoSignIn(isAutoSignIn: Boolean) {
        updateState {
            copy(
                    isAutoSignIn = isAutoSignIn
            )
        }
    }

    fun addImportedData(jsonString: String) = viewModelScope.launch {
        try {
            val json = Converters.restoreQuickLoginCredential(jsonString)

            withContext(Dispatchers.IO) {
                quickLoginRepository.importQuickLoginCredentials(
                        json.map {
                            QuickLoginCredentialModel(
                                    it.username,
                                    it.password,
                                    it.description
                            )
                        }
                )
            }
            setQuickLoginList()
            sendEvent(SignInDialogEvent.QuickLoginImportSuccess)
        } catch (e: Exception) {
            sendEvent(SignInDialogEvent.QuickLoginImportFailure(e.message.orEmpty()))
        }
    }

    private fun enableBiometric(enable: Boolean) =
            updateState {
                copy(
                        isBiometricEnabled = enable
                )
            }

    private fun addLoginFailureBreadCrumb(
            methodName: String,
        message: String,
        apiError: ApiError? = null
    ) {
        CrashReporter.logFailureBreadCrumb(
                SignInDialogViewModel::class.java,
            methodName,
            message,
            apiError
        )
    }

    private fun addLoginSuccessBreadCrumb(methodName: String, details: String) {
        CrashReporter.leaveBreadCrumb(SignInDialogViewModel::class.java, methodName, details)
    }

    /**
     * Check if using debug build and quick login is allowed
     * Populate the list of user credentials for dropdown menu
     */
    private fun setQuickLoginList() = viewModelScope.launch {
        debugRepository.isDebugMenuEnabled.collect { enabled ->
            if (enabled) {
                quickLoginRepository.getQuickLoginCredentials()
                        .collectLatest { loginList ->
                            val listWithAddElement =
                                    mutableListOf(
                                            QuickLoginCredentialModel(
                                                    QUICK_LOGIN_USER,
                                                "",
                                                "Add User Credential"
                                            ),
                                            QuickLoginCredentialModel(
                                                    QUICK_LOGIN_IMPORT,
                                                "",
                                                "Import Credential"
                                            ),
                                            QuickLoginCredentialModel(
                                                    QUICK_LOGIN_EXPORT,
                                                "",
                                                "Export Credential"
                                            )
                                    )
                            listWithAddElement.addAll(loginList)

                            updateState {
                                copy(
                                        quickLoginEnabled = true,
                                        quickLogins = listWithAddElement.map {
                                            QuickLoginItem(
                                                    username = it.username,
                                                    password = it.password,
                                                    description = it.description
                                            )
                                        },
                                        quickLoginDescriptions = listWithAddElement.map {
                                            it.description
                                        }
                                )
                            }
                        }
            } else {
                updateState {
                    copy(
                            quickLoginEnabled = false,
                    )
                }
            }
        }
    }

    private fun handleSignIn() {
        if (!biometricUtil.isBiometricHardwareAvailable()) {
            signInPerform()
            analytics.trackLogin(hasUserTapped = true)
            hasUserTappedSignInButton = true
        } else {
            if (biometricUtil.isBiometricEnabled()) {
                handleBiometricSignIn()
            } else {
                signInPerform()
                analytics.trackLogin(hasUserTapped = true)
                hasUserTappedSignInButton = true
            }
        }
    }
}
