package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model

sealed class ActionableSharingEvents {
    data object NavigateCloseEvent : ActionableSharingEvents()
}
