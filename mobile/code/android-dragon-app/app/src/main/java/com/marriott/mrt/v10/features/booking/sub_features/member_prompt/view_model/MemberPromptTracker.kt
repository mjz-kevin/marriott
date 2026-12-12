package com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model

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

const val QRV_MEMBER_PROMPT_PAGE_NAME = "one_page_rlm_qrv_sign_in"
private const val PARAM_QRV_TYPE = "qrv_type"
private const val QRV_TYPE_EXPLORE = "qrv_explore"
private const val QRV_TYPE_CORPORATE = "qrv_corporate"
private const val QRV_POPUP_BUTTON_SIGN_IN = "sign_in"
private const val QRV_POPUP_BUTTON_JOIN = "join"

class MemberPromptTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope
) : BaseTracker(trackingService, applicationScope) {

    private var qrvType = ""

    override val pageName = QRV_MEMBER_PROMPT_PAGE_NAME

    @TrackingSurface
    override val trackingSurface = TrackingSurface.DIALOG

    fun setQrvRateType(qrvRateType: HotelRoomRateRestrictedType?) {
        qrvType = when (qrvRateType) {
            HotelRoomRateRestrictedType.EXPLORE -> QRV_TYPE_EXPLORE
            HotelRoomRateRestrictedType.CORPORATE -> QRV_TYPE_CORPORATE
            else -> ""
        }
    }

    fun trackPopupProperty(popupType: String, popupTitle: String) {
        setPageProperty {
            put(PARAM_POPUP_TYPE, popupType)
            put(PARAM_POPUP_TITLE, popupTitle)
            put(PARAM_QRV_TYPE, qrvType)
        }
    }

    fun trackJoinClick() {
        trackClickEvent(QRV_POPUP_BUTTON_JOIN)
    }

    fun trackSignInClick() {
        trackClickEvent(QRV_POPUP_BUTTON_SIGN_IN)
    }

    private fun trackClickEvent(buttonName: String) {
        trackEvent(EVENT_CODE_CLICK) {
            put(PARAM_BUTTON_TYPE, BUTTON_TYPE_POPUP)
            put(PARAM_BUTTON_NAME, buttonName)
            put(PARAM_QRV_TYPE, qrvType)
        }
    }
}
