package com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model

sealed class LifetimeStatusEvents {
    data object NavigateBackEvent : LifetimeStatusEvents()
    data object NavigateShareFragment : LifetimeStatusEvents()

}
