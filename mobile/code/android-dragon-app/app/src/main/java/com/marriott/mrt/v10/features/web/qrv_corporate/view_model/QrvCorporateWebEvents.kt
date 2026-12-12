package com.marriott.mrt.v10.features.web.qrv_corporate.view_model

sealed class QrvCorporateWebEvents {
    data class VerificationStatusUpdated(val state: QrvCorporateVerificationState) : QrvCorporateWebEvents()
}

enum class QrvCorporateVerificationState {
    SEAMLESS_AUTH_FAILURE,
    REGISTRATION_FAILURE,
    REGISTRATION_SUCCESS,
}
