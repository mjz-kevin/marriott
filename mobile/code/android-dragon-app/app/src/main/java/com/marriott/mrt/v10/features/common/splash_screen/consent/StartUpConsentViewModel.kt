package com.marriott.mrt.v10.features.common.splash_screen.consent

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.startup_consent.StartUpConsentModel
import com.marriott.mrt.v10.core.repositories.startup_consent.StartUpConsentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * View Model Class for ConsentFragment.
 */
@HiltViewModel
class StartUpConsentViewModel @Inject constructor(
    private val startUpConsentRepository: StartUpConsentRepository,
) : MarriottBaseViewModel<StartUpConsentState, StartUpConsentEvents>() {
    override fun buildInitialState() = StartUpConsentState()

    companion object {
        private const val START_UP_CONSENT_AGREE_CN: String = "我同意"
        private const val START_UP_CONSENT_REJECT_CN: String = "我不同意"
    }

    init {
        viewModelScope.launch {
            updateState {
                copy(
                    consentRequired = isConsentRequired()
                )
            }
            val responseMap = startUpConsentRepository.getStartUpConsentData()
            processConsentResponse(responseMap)
        }
    }

    fun onAgreeButtonClicked() {
        sendEvent(StartUpConsentEvents.AgreeButtonClicked)
    }

    fun onRejectButtonClicked() {
        sendEvent(StartUpConsentEvents.RejectButtonClicked)
    }

    fun gotoSplashFragment(firstTime: Boolean) {
        sendEvent(StartUpConsentEvents.GoToSplashFragment(firstTime))
    }

    /**
     * To store the flag true that the user agreed the consent
     */
    fun agreeConsent() {
        startUpConsentRepository.setConsentAccepted(true)
        updateState {
            copy(consentRequired = false)
        }
    }

    fun isConsentRequired() = startUpConsentRepository.isConsentRequired()

    /**
     * Process the consent response
     * Adds base url to the terms urls and and href to title
     * Creates Tile items, based on whether the consent body is a numbered string or plain string. Needed for alignment.
     */
    private fun processConsentResponse(
        response: Pair<String, List<StartUpConsentModel>>
    ) {
        val startUpConsentTileItemList = mutableListOf<StartUpConsentTileItem>()

        response.second.forEach {
            startUpConsentTileItemList += StartUpConsentTileItem(
                bulletPoint = it.bulletPoint,
                content = it.content
            )
        }

        //Hardcoding the Agree and Reject Button Text for CN Build, as the consent copy is available
        // in CN. CN Consent for all locale in CN Build.
        val agreeText: String = START_UP_CONSENT_AGREE_CN
        val rejectText: String = START_UP_CONSENT_REJECT_CN
        updateState {
            copy(
                startUpConsentTileItems = startUpConsentTileItemList,
                headerString = response.first,
                agreeButtonText = agreeText,
                rejectButtonText = rejectText,
            )
        }
    }
}