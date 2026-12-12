package com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model

sealed class MemberPromptEvents {
    object NavigateBack : MemberPromptEvents()
    object NavigateToJoinMarriott : MemberPromptEvents()
    object NavigateToSignIn : MemberPromptEvents()
}
