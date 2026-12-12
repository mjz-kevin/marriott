package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.COMMA_SPACE_STRING
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_NO
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.getOptedOutPersonalizationModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CPOptedOutPersonalizationViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val analytics: CPOptedOutPersonalizationAnalytics
) : MarriottBaseViewModel<CPOptedOutPersonalizationState, CPOptedOutPersonalizationEvents>() {

    private val userInfo = userRepository.userInfo.observeUser().filterSuccessfulValues()
    private val switchAdaContentDescription = buildString {
        append(COMMA_SPACE_STRING)
        append(
                mrtContentResolver.getString(
                    R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPTED_OUT_PERSONALISATION_SUBTITLE
                )
        )
    }
    private var pageSourceAnalytics: String = ""

    companion object {
        const val AMBASSADOR_ELITE_PAGE_SOURCE = "Ambassador Elite page source"
        const val GPC_PREFERENCES_PAGE_SOURCE = "GPC preferences page source"
    }

    init {
        loadIsOptedOutPersonalization()
    }

    override fun buildInitialState(): CPOptedOutPersonalizationState = CPOptedOutPersonalizationState(
            switchAdaContentDescription = switchAdaContentDescription
    )

    /**
     * Updating pageSourceAnalytics with the page source from where this page is redirecting.
     * This is necessary for the analytics purpose
     */
    fun updatePageSource(pageSource: String) {
        pageSourceAnalytics = pageSource
    }

    /**
     * Personalization toggle switch ON/OFF
     * @param isOptedOut
     */
    fun onOptedOutPersonalizationSwitchChange(isOptedOut: Boolean) {
        updateState { copy(isOptedOut = isOptedOut) }
    }

    /**
     * This function is to save the Personalization Consent flag value to server
     */
    fun saveOptedOutPersonalizationConsentToggle() {
        viewModelScope.launch {
            updateState {
                copy(isLoading = true)
            }
            val featuresByGroupList = listOf(
                    CustomerFeatureInput(
                            code = ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.rawValue,
                            value = if (currentState.isOptedOut.not()) {
                                CONSENT_YES
                            } else {
                                CONSENT_NO
                            }
                    )
            )
            userRepository.updateCustomerFeatures(featuresByGroupList).filterTerminalValues().collect {
                updateState {
                    copy(isLoading = false)
                }
                if (it.isError) {
                    sendEvent(
                            CPOptedOutPersonalizationEvents.DisplayErrorEvent(
                                    mrtContentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                            )
                    )
                } else {
                    sendEvent(CPOptedOutPersonalizationEvents.DismissDialog)
                }
            }

            /**
             * Tracking analytics for the save button click, depending on page source.
             */
            when (pageSourceAnalytics) {
                AMBASSADOR_ELITE_PAGE_SOURCE -> {
                    analytics.trackSaveButtonClickForGPC9Preferences()
                }

                GPC_PREFERENCES_PAGE_SOURCE -> {
                    analytics.trackSaveButtonClickForGPC8Preferences()
                }
            }
        }
    }

    fun onCloseClicked() {
        sendEvent(CPOptedOutPersonalizationEvents.DismissDialog)
    }

    private fun loadIsOptedOutPersonalization() {
        viewModelScope.launch {
            userInfo.firstOrNull()?.let {
                it.getOptedOutPersonalizationModel()?.let { featureModel ->
                    updateState { copy(isOptedOut = featureModel.value == CONSENT_NO) }
                }
            }
        }
    }
}
