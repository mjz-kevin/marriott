package com.marriott.mrt.v10.features.discovery.inspiration.view_model

sealed class InspirationEvent {
    data class NavigateToWeb(val url: String = "", val title: String = "") : InspirationEvent()
    data class DisplayErrorMessage(val message: String) : InspirationEvent()
    object NavigateToPoster : InspirationEvent()
    data class ScrollMoved(val scrollMoved: Boolean) : InspirationEvent()
}