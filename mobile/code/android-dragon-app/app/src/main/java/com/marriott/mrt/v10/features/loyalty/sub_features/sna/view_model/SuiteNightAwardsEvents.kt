package com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model

sealed class SuiteNightAwardsEvents {
    object NavigateBack : SuiteNightAwardsEvents()
    data class ChangeStatusBarIconColors(val isLightColor: Boolean) : SuiteNightAwardsEvents()
}
