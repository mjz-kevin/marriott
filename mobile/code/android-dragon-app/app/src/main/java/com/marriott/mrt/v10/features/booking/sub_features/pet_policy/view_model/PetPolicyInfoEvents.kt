package com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view_model

sealed class PetPolicyInfoEvents {
    object NavigateBackEvent : PetPolicyInfoEvents()
    object DisplayErrorMessage : PetPolicyInfoEvents()
    data class NavigateToWebView(val url: String) : PetPolicyInfoEvents()
}
