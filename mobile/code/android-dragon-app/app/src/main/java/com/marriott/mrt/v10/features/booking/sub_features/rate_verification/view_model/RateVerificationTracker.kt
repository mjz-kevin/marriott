package com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.BUTTON_TYPE_POPUP
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.EVENT_CODE_CLICK
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_BUTTON_NAME
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_BUTTON_TYPE
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_POPUP_TITLE
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_POPUP_TYPE
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.analytics.tracker.TrackingSurface
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

const val QRV_VERIFICATION_PAGE_NAME = "one_page_rlm_qrv_verification"
private const val QRV_POPUP_BUTTON_VERIFY_CORPORATE = "verify_corporate"

private const val PARAM_QRV_TYPE = "qrv_type"
private const val QRV_TYPE_EXPLORE = "qrv_explore"
private const val QRV_TYPE_CORPORATE = "qrv_corporate"

class RateVerificationTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope
) : BaseTracker(trackingService, applicationScope) {

    private var qrvType = ""

    override val pageName = QRV_VERIFICATION_PAGE_NAME

    @TrackingSurface
    override val trackingSurface = TrackingSurface.DIALOG

    fun trackPopupProperty(popupType: String, popupTitle: String, rateType: HotelRoomRateRestrictedType?) {
        setQrvRateType(rateType)
        setPageProperty {
            put(PARAM_POPUP_TYPE, popupType)
            put(PARAM_POPUP_TITLE, popupTitle)
            put(PARAM_QRV_TYPE, qrvType)
        }
    }

    fun trackVerifyCorporateClick() {
        trackEvent(EVENT_CODE_CLICK) {
            put(PARAM_BUTTON_TYPE, BUTTON_TYPE_POPUP)
            put(PARAM_BUTTON_NAME, QRV_POPUP_BUTTON_VERIFY_CORPORATE)
            put(PARAM_QRV_TYPE, qrvType)
        }
    }

    private fun setQrvRateType(qrvRateType: HotelRoomRateRestrictedType?) {
        qrvType = when (qrvRateType) {
            HotelRoomRateRestrictedType.EXPLORE -> QRV_TYPE_EXPLORE
            HotelRoomRateRestrictedType.CORPORATE -> QRV_TYPE_CORPORATE
            else -> ""
        }
    }

}
