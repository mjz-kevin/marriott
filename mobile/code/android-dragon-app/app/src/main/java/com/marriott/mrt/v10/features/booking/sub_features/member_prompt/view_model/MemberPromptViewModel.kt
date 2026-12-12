package com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.POPUP_TYPE_BOTTOM_SHEET
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view.MemberPromptFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemberPromptViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val authManager: AuthManager,
        private val analytics: MemberPromptFragmentAnalytics,
        private val tracker: MemberPromptTracker,
        private val savedStateHandle: SavedStateHandle
) : MarriottBaseViewModel<MemberPromptState, MemberPromptEvents>() {

    private var pageSourceAnalytics: String = ""

    // rateType can be QRV EXPLORE or CORPORATE
    private var qrvRateType: HotelRoomRateRestrictedType? = null
    private var popUpTitle: String? = null

    init {
        viewModelScope.launch {
            initArgs()
            authManager.customerIdFlow.collect {
                if (it.isNotEmpty()) {
                    sendEvent(MemberPromptEvents.NavigateBack)
                }
            }
        }
    }

    private fun initArgs() {
        val args = MemberPromptFragmentArgs.fromSavedStateHandle(savedStateHandle)
        qrvRateType = args.qrvRateType
        tracker.setQrvRateType(qrvRateType)
        updateMemberPromptState(args)
        updatePageSource(args.pageSource)
    }

    override fun buildInitialState(): MemberPromptState = MemberPromptState(
            title = contentResolver.getString(R.string.RATE_TYPE_EXCLUSIVE_MEMBER_RATE_TITLE),
            body = contentResolver.getString(R.string.RATE_TYPE_EXCLUSIVE_MEMBER_RATE_DESCRIPTION)
    )

    fun updateMemberPromptState(memberPromptArgs: MemberPromptFragmentArgs) {
        updateState {
            popUpTitle = memberPromptArgs.title ?: title
            trackPopupProperty()
            copy(
                title = popUpTitle.orEmpty(),
                body = memberPromptArgs.body ?: body,
                isQrvMemberRate = memberPromptArgs.isQrvMemberRate
            )
        }
    }

    fun trackPopupProperty() {
        tracker.trackPopupProperty(
            popupType = POPUP_TYPE_BOTTOM_SHEET,
            popupTitle = popUpTitle.orEmpty(),
        )
    }

    /**
     * Updating pageSourceAnalytics with the page source from where this page is redirecting.
     * This is necessary for the analytics purpose
     */
    fun updatePageSource(pageSource: String) {
        pageSourceAnalytics = pageSource
        if (pageSourceAnalytics.isNotEmpty()) {
            analytics.trackMemberPromptState(pageSourceAnalytics)
        }
    }

    fun onCloseClicked() {
        if (pageSourceAnalytics.isNotEmpty()) {
            analytics.trackMemberPromptCancelClick(pageSourceAnalytics)
        }
        sendEvent(MemberPromptEvents.NavigateBack)
    }

    fun onJoinMarriottClicked() {
        sendEvent(MemberPromptEvents.NavigateToJoinMarriott)
        tracker.trackJoinClick()

        /**
         * To track join click
         */
        if (pageSourceAnalytics.isNotEmpty()) {
            analytics.trackMemberPromptJoinClick(pageSourceAnalytics)
        }
    }

    fun onSignInButtonClicked() {
        tracker.trackSignInClick()
        if (pageSourceAnalytics.isNotEmpty()) {
            analytics.trackMemberPromptSignInClick(pageSourceAnalytics)
        }
        sendEvent(MemberPromptEvents.NavigateToSignIn)
    }
}
