package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model

sealed class RequestToCancelAndDeleteEvents {
    data object NavigateBackEvent : RequestToCancelAndDeleteEvents()
    data class NavigateToVisitHelpCenter(val url: String) : RequestToCancelAndDeleteEvents()
    data class NavigateToDeleteAccount(val url: String) : RequestToCancelAndDeleteEvents()
    data class NavigateToCancelAccount(val url: String) : RequestToCancelAndDeleteEvents()
    data class NavigateToDialer(val phoneNumber: String) : RequestToCancelAndDeleteEvents()

}
