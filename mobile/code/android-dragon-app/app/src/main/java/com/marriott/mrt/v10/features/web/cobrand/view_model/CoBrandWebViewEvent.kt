package com.marriott.mrt.v10.features.web.cobrand.view_model

sealed interface CoBrandWebViewEvent {
    object LoadJavaScript : CoBrandWebViewEvent
    object CloseWithError : CoBrandWebViewEvent
}
