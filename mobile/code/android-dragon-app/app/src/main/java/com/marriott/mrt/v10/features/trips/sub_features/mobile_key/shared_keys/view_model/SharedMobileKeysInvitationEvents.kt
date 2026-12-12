package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

sealed class SharedMobileKeysInvitationEvents {
    object Close : SharedMobileKeysInvitationEvents()
    object DisplayPhotoIdRequiredDialog : SharedMobileKeysInvitationEvents()
    object DisplaySharedKeyUnavailableDialog : SharedMobileKeysInvitationEvents()
    object DisplayErrorMessage : SharedMobileKeysInvitationEvents()
    data class DisplayTermsOfUse(val url: String?) : SharedMobileKeysInvitationEvents()
    object DisplayAcceptedDialog : SharedMobileKeysInvitationEvents()
    object SuccessDismissDialog : SharedMobileKeysInvitationEvents()
}
