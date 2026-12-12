package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileRefreshNudgeViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val nudgeUtils: NudgeUtils,
        private val profileRefreshUtils: ProfileRefreshUtils,
        private val featureFlagRepository: FeatureFlagRepository,
        private val profileRefreshNudgeAnalytics: ProfileRefreshNudgeAnalytics
) :
    MarriottBaseViewModel<ProfileRefreshNudgeState, ProfileRefreshNudgeEvent>(profileRefreshNudgeAnalytics) {

    override fun buildInitialState(): ProfileRefreshNudgeState = ProfileRefreshNudgeState()

    private var isHrtEnabled = FeatureFlagEntry.MRT_HRT_403_HANDLING.defaultValueAsBoolean
    private var isClosingNudge: Boolean = true // Used to distinguish different behavioral intentions
    private var phoneNumber: String? = null

    init {
        viewModelScope.launch {
            isHrtEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_HRT_403_HANDLING
            )
        }
    }

    fun setData(isPhoneNumberAuthEnabled: Boolean) {
        viewModelScope.launch {
            userRepository.userInfo.observeUser().filterSuccessfulValues()
                    .collect { userInfoModel ->
                        phoneNumber = userInfoModel.phones.firstOrNull()?.phoneNumber
                        val emailAddress = userInfoModel.emails.firstOrNull()?.emailAddress
                        val isChineseUser = userInfoModel.isChineseUser()

                        val showPhoneNumber: Boolean = phoneNumber.isNullOrEmpty().not()
                        val showEmailAddress: Boolean =
                                (isChineseUser.not() || showPhoneNumber) && emailAddress.isNullOrEmpty().not()

                        updateState {
                            copy(
                                    title = getTitleText(
                                            isChineseUser,
                                            phoneNumber.isNullOrEmpty(),
                                            isPhoneNumberAuthEnabled
                                    ),
                                    body = getBodyText(
                                            isChineseUser,
                                            phoneNumber.isNullOrEmpty(),
                                            isPhoneNumberAuthEnabled
                                    ),
                                    buttonText = getButtonText(
                                            isChineseUser,
                                            phoneNumber.isNullOrEmpty(),
                                            isPhoneNumberAuthEnabled
                                    ),
                                    phoneNumberText = "${
                                        contentResolver.getString(
                                                R.string.PROFILE_REFRESH_MOBILE_PHONE_LABEL
                                        )
                                    }: $phoneNumber",
                                    showPhoneNumber = showPhoneNumber,
                                    showPersonalInformationTitle = isChineseUser && showPhoneNumber || isChineseUser.not(),
                                    emailAddressText = "${
                                        contentResolver.getString(
                                                R.string.PROFILE_REFRESH_EMAIL_ADDRESS_LABEL
                                        )
                                    }: $emailAddress",
                                    showEmailAddress = showEmailAddress,
                                    showEditPersonalInformationButton = !isChineseUser || phoneNumber.isNullOrEmpty().not(),
                                    isPhoneNumberAuthEnabled = isPhoneNumberAuthEnabled
                            )
                        }
                    }
        }
    }

    fun onCloseClicked() {
        profileRefreshNudgeAnalytics.trackProfileRefreshCloseClick()
        sendEvent(ProfileRefreshNudgeEvent.CloseEvent)
    }

    fun onEditPersonalInformationClicked(isEdit: Boolean = true) {
        if (isEdit) {
            profileRefreshNudgeAnalytics.trackProfileRefreshEditButtonClick()
        }
        isClosingNudge = false
        if (isHrtEnabled) {
            sendEvent(ProfileRefreshNudgeEvent.NavigateToPersonalInformationEvent)
        } else {
            sendEvent(ProfileRefreshNudgeEvent.NavigateToMFA)
        }
    }

    /**
     * if the button text is not 'verify your info', then navigate to edit personal information page
     * else reset the profile refresh time
     */
    fun onConfirmClicked() {
        isClosingNudge = false
        when (currentState.buttonText) {
            contentResolver.getString(
                    R.string.PROFILE_REFRESH_CONFIRM_BUTTON_TEXT
            ) -> {
                profileRefreshNudgeAnalytics.trackProfileRefreshConfirmationButtonClick()
                nudgeUtils.resetProfileRefreshTime()
                profileRefreshUtils.sendProfileRefreshEvent(ProfileRefreshEvent.ProfileRefreshSuccess)
                onCloseClicked()
            }
            contentResolver.getString(
                    R.string.PROFILE_REFRESH_EDIT_VERIFY_BUTTON_TEXT
            ) -> {
                phoneNumber?.let {
                    sendEvent(ProfileRefreshNudgeEvent.NavigateToVerifyMobilePhoneEvent(it))
                    profileRefreshNudgeAnalytics.trackProfileRefreshVerifyPhoneButtonClick()
                } ?: onEditPersonalInformationClicked(isEdit = false)
            }
            else -> {
                onEditPersonalInformationClicked(isEdit = false)
                profileRefreshNudgeAnalytics.trackAddMyPhoneNumberButtonClick()
            }
        }
    }

    /**
     * Send an event notifying the observer that this nudge will be closed
     */
    fun handleClosingNudge() {
        if (isClosingNudge) {
            profileRefreshUtils.sendProfileRefreshEvent(ProfileRefreshEvent.CloseNudge)
        }
    }

    private fun getTitleText(
            isChineseUser: Boolean,
            isPhoneEmpty: Boolean,
            isPhoneAuthEnabled: Boolean
    ): String = if (isChineseUser && isPhoneEmpty) {
        contentResolver.getString(R.string.PROFILE_REFRESH_MISSING_PHONE_NUDGE_TITLE)
    } else if (isChineseUser && !isPhoneAuthEnabled) {
        contentResolver.getString(R.string.PROFILE_REFRESH_PHONE_UNVERIFIED_NUDGE_TITLE)
    } else {
        contentResolver.getString(R.string.PROFILE_REFRESH_COMMON_NUDGE_TITLE)
    }

    private fun getBodyText(
            isChineseUser: Boolean,
            isPhoneEmpty: Boolean,
            isPhoneAuthEnabled: Boolean
    ): String = if (isChineseUser && isPhoneEmpty) {
        contentResolver.getString(R.string.PROFILE_REFRESH_MISSING_PHONE_NUDGE_CONTENT)
    } else if (isChineseUser && !isPhoneAuthEnabled) {
        contentResolver.getString(R.string.PROFILE_REFRESH_PHONE_UNVERIFIED_NUDGE_CONTENT)

    } else {
        contentResolver.getString(R.string.PROFILE_REFRESH_COMMON_NUDGE_CONTENT)
    }

    private fun getButtonText(
            isChineseUser: Boolean,
            isPhoneEmpty: Boolean,
            isPhoneAuthEnabled: Boolean
    ): String = if (isChineseUser && isPhoneEmpty) {
        contentResolver.getString(
                R.string.PROFILE_REFRESH_EDIT_ADD_PHONE_NUMBER_BUTTON_TEXT
        )
    } else if (isChineseUser && !isPhoneAuthEnabled) {
        contentResolver.getString(
                R.string.PROFILE_REFRESH_EDIT_VERIFY_BUTTON_TEXT
        )
    } else {
        contentResolver.getString(R.string.PROFILE_REFRESH_CONFIRM_BUTTON_TEXT)
    }
}
