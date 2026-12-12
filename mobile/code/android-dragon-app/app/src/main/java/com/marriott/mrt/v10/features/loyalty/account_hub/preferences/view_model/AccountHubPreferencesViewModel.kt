package com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.getOptedOutPersonalizationModel
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_METHOD_CODE_EMAIL
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_METHOD_CODE_PUSH
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_METHOD_CODE_SMS
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_MRKT
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_PRGRM
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_PRTNR
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_TRNS
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AccountHubPreferencesViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val authManager: AuthManager,
        analytics: PreferencesHubAnalytics
) : MarriottBaseViewModel<AccountHubPreferencesState, AccountHubPreferencesEvent>(analytics) {

    private var userRewards: UserRewardsModel? = null
    private var userInfo: UserInfoModel? = null
    private var shouldShowKRConsent: Boolean = false
    private var shouldShowKRConsentForGPCPrefs: Boolean = false
    private var isKoreanUser = false

    private val userRewardsModelState by lazy {
        userRepository.rewards.observeUser()
                .addTransactionTimerProperty(
                        CrashReporter.CrashReporterConstants.AccountScreen.TRANSACTION,
                        CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
                )
                .filterTerminalValues()
                .filterSignedIn(authManager)
    }

    private val userInfoModelState by lazy {
        userRepository.userInfo.observeUser()
                .addTransactionTimerProperty(
                        CrashReporter.CrashReporterConstants.AccountScreen.TRANSACTION,
                        CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
                )
                .filterTerminalValues()
                .filterSignedIn(authManager)
    }

    override fun buildInitialState() = AccountHubPreferencesState()

    companion object {
        const val REDIRECT_TO_COMMUNICATION_PREFERENCE = "CommunicationPreference"
        const val REDIRECT_TO_GPC_PREFERENCE = "GPCPreference"
    }

    init {
        loadUserInfo()
        loadPreferenceItems(userRewards)
    }

    fun onPreferencesItemClicked(item: GPCPreferencesItem) {
        when {
            item.labelResId == R.string.PROFILE_HEADER_ITEM_COMMUNICATIONS && shouldShowKRConsent && isKoreanUser -> {
                sendEvent(
                        AccountHubPreferencesEvent.NavigateToKrPreferences(
                                REDIRECT_TO_COMMUNICATION_PREFERENCE
                        )
                )
            }

            (
                item.labelResId == R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES ||
                    item.labelResId == R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
            ) && shouldShowKRConsentForGPCPrefs && isKoreanUser -> {
                sendEvent(
                        AccountHubPreferencesEvent.NavigateToKrPreferences(
                                REDIRECT_TO_GPC_PREFERENCE,
                                item.labelResId
                        )
                )
            }

            else -> {
                sendEvent(
                        AccountHubPreferencesEvent.PreferencesTileClicked(item)
                )
            }
        }
    }

    fun onBackButtonClicked() {
        sendEvent(AccountHubPreferencesEvent.OnBackClicked)
    }

    private fun loadUserInfo() {
        viewModelScope.launch {
            userRewardsModelState.collect {
                userRewards = it.value()
            }
        }
        viewModelScope.launch {
            userInfoModelState.collect {
                userInfo = it.value()
                isToShowKoreanPreferences(userInfo)
            }
        }
    }

    private fun isToShowKoreanPreferences(userInfoModel: UserInfoModel?) {
        (userInfoModel?.addresses?.firstOrNull()?.countryCode == Locale.KOREA.country).also {
            isKoreanUser = it
        }
        var toggle = true
        shouldShowKRConsent =
                userInfoModel?.communicationOptions?.all { communicationOptionsModel ->
                    if (isEmailMethodEnabled(communicationOptionsModel) ||
                        isSMSMethodEnabled(communicationOptionsModel) ||
                        isMarketingPushNotificationEnabled(communicationOptionsModel)
                    ) {
                        toggle = toggle.and(false)
                    }
                    toggle
                }.getOrDefault()

        userInfoModel?.getOptedOutPersonalizationModel()?.let { featureModel ->
            shouldShowKRConsentForGPCPrefs = featureModel.value == CONSENT_YES
        }
    }

    private fun isEmailMethodEnabled(communicationOptionsModel: CommunicationOptionsModel) =
            if (communicationOptionsModel.methodCode.equals(
                        COMMUNICATION_PREFERENCE_METHOD_CODE_EMAIL,
                        true
                ) &&
                (
                        communicationOptionsModel.typeCode.equals(
                                COMMUNICATION_PREFERENCE_TYPE_CODE_PRGRM,
                                true
                        ) ||
                                communicationOptionsModel.typeCode.equals(
                                        COMMUNICATION_PREFERENCE_TYPE_CODE_PRTNR,
                                        true
                                )
                        )
            ) {
                communicationOptionsModel.subscribed
            } else {
                false
            }

    private fun isSMSMethodEnabled(communicationOptionsModel: CommunicationOptionsModel) =
            if (communicationOptionsModel.methodCode.equals(
                        COMMUNICATION_PREFERENCE_METHOD_CODE_SMS,
                        true
                ) &&
                communicationOptionsModel.typeCode.equals(
                        COMMUNICATION_PREFERENCE_TYPE_CODE_TRNS, true
                )
            ) {
                communicationOptionsModel.subscribed
            } else {
                false
            }

    private fun isMarketingPushNotificationEnabled(
            communicationOptionsModel: CommunicationOptionsModel
    ) =
            if (communicationOptionsModel.methodCode.equals(
                        COMMUNICATION_PREFERENCE_METHOD_CODE_PUSH,
                        true
                ) &&
                communicationOptionsModel.typeCode.equals(
                        COMMUNICATION_PREFERENCE_TYPE_CODE_MRKT, true
                )
            ) {
                communicationOptionsModel.subscribed
            } else {
                false
            }

    private fun loadPreferenceItems(userRewardsModel: UserRewardsModel?) {
        val preferenceTileItems =
                listOfNotNull(
                        GPCPreferencesItem(
                                labelResId = R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES,
                                imageId = R.drawable.ic_heart_10
                        ),
                        GPCPreferencesItem(
                                labelResId = R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES,
                                imageId = R.drawable.ic_dining_10
                        ),
                        GPCPreferencesItem(
                                labelResId = R.string.PROFILE_HEADER_ITEM_ROOM_STAY,
                                imageId = R.drawable.ic_room_ready_10
                        ),
                        GPCPreferencesItem(
                                labelResId = R.string.PROFILE_HEADER_ITEM_EARN_REWARDS,
                                imageId = R.drawable.ic_buy_gift_points_10
                        ),
                        GPCPreferencesItem(
                                labelResId = R.string.PROFILE_HEADER_ITEM_COMMUNICATIONS,
                                imageId = R.drawable.ic_chat_with_us_10
                        ),
                        GPCPreferencesItem(
                                labelResId = R.string.FOLIO_DELIVERY_MENU_ITEM,
                                imageId = R.drawable.ic_overview_10
                        ),
                        if (RewardLevelTypes.isAmbassador(userRewardsModel?.currentLevelType)) {
                            GPCPreferencesItem(
                                    labelResId = R.string.PROFILE_HEADER_ITEM_AMBASSADOR,
                                    imageId = R.drawable.ic_ambassador_10
                            )
                        } else null
                )

        updateState {
            copy(preferenceItems = preferenceTileItems)
        }
    }
}
