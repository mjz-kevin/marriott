package com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.RedDotInPrivacyCenterRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PrivacyAccountMgmtViewModel @Inject constructor(
        private val configRepository: ConfigRepository,
        private val userRepository: UserRepository,
        private val redDotInPrivacyCenterRepository: RedDotInPrivacyCenterRepository,
        private val contentResolver: MRTContentResolver,
        private val analytics: PrivacyAccountMgmtAnalytics,
        private val authManager: AuthManager
) : MarriottBaseViewModel<PrivacyAccountMgmtState, PrivacyAccountMgmtEvents>(analytics) {

    private var yourPrivacyRightsUrl: String? = null
    private var ccpaUrl: String? = null
    private var privacyUrl: String? = null
    private var countryCode: String? = null

    init {
        viewModelScope.launch {
            onConfigFetch(configRepository.config().first())
            countryCode = userRepository.userInfo.observeUser().filterTerminalValues().first().value()?.addresses?.firstOrNull()?.countryCode
        }
    }

    override fun buildInitialState(): PrivacyAccountMgmtState = PrivacyAccountMgmtState(
            isUsMember = countryCode.equals(Locale.US.country),
            isChineseMainland = LocaleUtils.isMainlandChinaLocale()
    )

    fun onBackClicked() {
        sendEvent(PrivacyAccountMgmtEvents.NavigateBack)
    }

    fun onClickTermsAndConditions() {
        sendEvent(PrivacyAccountMgmtEvents.NavigateToTermsAndCondition)
    }

    fun onClickDataPrivacyCenter() {
        saveRedDotInfo()
        sendEvent(PrivacyAccountMgmtEvents.NavigateToDataPrivacyCenter(privacyUrl.toString()))
    }

    /***
     * to CnPrivacySummaryFragment page
     */
    fun onClickDataCnPrivacySummary() {
        sendEvent(PrivacyAccountMgmtEvents.NavigateToCnPrivacySummary(privacyUrl.toString()))
    }

    fun onClickYourPrivacyRights() {
        sendEvent(PrivacyAccountMgmtEvents.NavigateToYourPrivacyRights(yourPrivacyRightsUrl.toString()))
    }

    fun onClickCCPA() {
        sendEvent(PrivacyAccountMgmtEvents.NavigateToCaliforniaStatement(ccpaUrl.toString()))
    }

    fun onClickOpenSourceLicensing() {
        sendEvent(PrivacyAccountMgmtEvents.NavigateOpenSourceLicenses)
    }

    fun onClickCancelOrDeleteAccount() {
        sendEvent(PrivacyAccountMgmtEvents.NavigateToCancelOrDeleteAccount)
    }

    fun onClickCnPersonalizedRecommendation() {
        sendEvent(PrivacyAccountMgmtEvents.NavigateToCnPersonalizedRecommendation)
    }

    private fun saveRedDotInfo() {
        if (currentState.isShowRedDotOnPrivacyCenterItem) {
            viewModelScope.launch {
                redDotInPrivacyCenterRepository.saveRedDotInfoInPrivacyCenter(
                        authManager.customerId,
                        configRepository.config().first().privacyCenterUrlVersion
                )
            }
            updateState { copy(isShowRedDotOnPrivacyCenterItem = false) }
        }
    }

    private fun updateRedDotInCnPrivacyCenter(model: ConfigModel) {
        if (!LocaleUtils.isMainlandChinaLocale()) {
            return
        }
        viewModelScope.launch {
            val isShowRedDotOnPrivacyCenterItem = redDotInPrivacyCenterRepository.isShowRedDotInPrivacyCenter(
                    authManager.customerId,
                    model.privacyCenterUrlVersion
            )
            updateState {
                copy(isShowRedDotOnPrivacyCenterItem = isShowRedDotOnPrivacyCenterItem)
            }
        }
    }

    private fun onConfigFetch(model: ConfigModel) {
        yourPrivacyRightsUrl = model.getGenericMobileNativeAppLink(
                key = ConfigModelKeys.KEY_YOUR_PRIVACY_RIGHTS,
                contentResolver = contentResolver
        )
        ccpaUrl = model.californiaPrivacyActStmtUrl
        privacyUrl = model.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                contentResolver = contentResolver
        )
        updateRedDotInCnPrivacyCenter(model)
    }
}
