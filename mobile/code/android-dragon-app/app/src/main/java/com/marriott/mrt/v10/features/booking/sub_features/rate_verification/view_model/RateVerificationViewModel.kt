package com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model

import androidx.lifecycle.viewModelScope
import com.apollographql.apollo3.api.http.DefaultHttpRequestComposer.Companion.appendQueryParameters
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.POPUP_TYPE_BOTTOM_SHEET
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_QRV_PORTAL_CORPORATE_URL
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view.RateVerificationFragmentArgs
import com.marriott.mrt.v10.features.web.seamless_auth.QRV_CORPORATE_LOCALE
import com.marriott.mrt.v10.features.web.seamless_auth.QRV_PORTAL_IS_BOOKING_QUERY_PARAM
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/**
 * View model for the Rate Verification bottom sheet dialog
 */
@HiltViewModel
class RateVerificationViewModel @Inject constructor(
    val contentResolver: MRTContentResolver,
    val configRepository: ConfigRepository,
    analytics: RateVerificationAnalytics,
    val tracker: RateVerificationTracker
) : MarriottBaseComposeViewModel<RateVerificationState, RateVerificationEvents, RateVerificationIntent>(analytics) {

    private var titleResId: Int? = null

    override fun buildInitialState(): RateVerificationState {
        return RateVerificationState()
    }

    override fun processIntent(intent: RateVerificationIntent) {
        when (intent) {
            RateVerificationIntent.NavigateBack -> sendEvent(RateVerificationEvents.NavigateBack)
            RateVerificationIntent.OnVerifyEmploymentClicked -> onVerifyEmployment()
            is RateVerificationIntent.OnButtonLoadingChanged -> updateState { copy(isButtonLoading = intent.isLoading) }
        }
    }

    fun onBackClicked() {
        sendEvent(RateVerificationEvents.NavigateBack)
    }

    fun initRateVerification(args: RateVerificationFragmentArgs) {
        val rateType = args.rateType
        when (rateType) {
            HotelRoomRateRestrictedType.EXPLORE -> setExploreState()
            HotelRoomRateRestrictedType.CORPORATE -> setCorporateState()
            else -> Unit
        }
        trackPopupProperty(rateType)
    }

    fun trackPopupProperty(qrvRateType: HotelRoomRateRestrictedType?) {
        titleResId?.let {
            tracker.trackPopupProperty(
                popupType = POPUP_TYPE_BOTTOM_SHEET,
                popupTitle = contentResolver.getString(it),
                rateType = qrvRateType
            )
        }
    }

    fun onGoToVerifyClicked() {
        // TODO: will implement in separate story: https://marriottcloud.atlassian.net/browse/APP-51787
    }

    fun onVerifyEmployment() {
        viewModelScope.launch {
            tracker.trackVerifyCorporateClick()
            val configModel = configRepository.config().firstOrNull()
            configModel?.getFullMobileNativeAppLink(
                key = KEY_QRV_PORTAL_CORPORATE_URL,
                contentResolver = contentResolver
            )?.let {
                sendEvent(
                    RateVerificationEvents.NavigateToQrvPortal(
                        // Required to append isBooking query parameter for qrv corporate portal front end logic
                        it.appendQueryParameters(
                            mapOf(
                                Pair(QRV_PORTAL_IS_BOOKING_QUERY_PARAM, true.toString()),
                                Pair(QRV_CORPORATE_LOCALE, Locale.getDefault().language),
                            )
                        )
                    )
                )
            }
        }
    }

    private fun setExploreState() {
        titleResId = R.string.EMPLOYEE_VERIFIED_RATE_TITLE
        updateState {
            copy(
                title = titleResId,
                message = R.string.EMPLOYEE_VERIFIED_RATE_MESSAGE,
                subText = R.string.EMPLOYEE_VERIFIED_RATE_SUBTEXT,
            )
        }
    }

    private fun setCorporateState() {
        titleResId = R.string.CORPORATE_VERIFIED_RATE_TITLE
        updateState {
            copy(
                title = titleResId,
                message = R.string.CORPORATE_VERIFIED_RATE_MESSAGE,
                showGoToVerifyButton = true,
            )
        }
    }
}
