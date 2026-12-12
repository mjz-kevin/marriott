package com.marriott.mrt.v10.features.loyalty.sub_features.one_click_join.view_model

import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo

sealed class OneClickJoinEvents {
    data object NavigateBack : OneClickJoinEvents()
    data object NavigateToSignIn : OneClickJoinEvents()
    data class ViewTermsEvent(val termsUrl: String) : OneClickJoinEvents()
    data class OpenWebViewEvent(val destinationUrl: String) : OneClickJoinEvents()
    data class ShowErrorEvent(val message: String?) : OneClickJoinEvents()
    data class ShowSuccessEvent(val successMessage: String?) : OneClickJoinEvents()
    data class NavigateToJoinMarriott(val prefillJoinUserInfo: PrefillJoinUserInfo) : OneClickJoinEvents()
    data class NavigateToDialer(val phoneNumber: String) : OneClickJoinEvents()
    data class DuplicatePhoneAndEmailAddressErrorEvent(
            val username: String,
            val errorMessage: String
    ) : OneClickJoinEvents()
}
