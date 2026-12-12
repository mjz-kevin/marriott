package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model

sealed class ProfileRefreshNudgeEvent {
    data object CloseEvent : ProfileRefreshNudgeEvent()
    data object NavigateToMFA : ProfileRefreshNudgeEvent()
    data object NavigateToPersonalInformationEvent : ProfileRefreshNudgeEvent()
    data class NavigateToVerifyMobilePhoneEvent(val phone: String) : ProfileRefreshNudgeEvent()
}
