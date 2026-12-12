package com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model

sealed class ViewTermsWebViewEvent {
    object AgreeClickEvent : ViewTermsWebViewEvent()
}
