package com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model

sealed class FeatureFlagsEvents {
    /**
     * @param flagName the name of the flag being updated
     * @param abValue the current local A/B value for the flag or null if no value is set yet
     */
    data class NavigateToFeatureFlagABValuePicker(val flagName: String, val abValue: String?) : FeatureFlagsEvents()

    /**
     * @param flagName the name of the flag being updated
     * @param remoteValue the formatted remote value to view
     */
    data class NavigateToViewRemoteValue(val flagName: String, val remoteValue: String) : FeatureFlagsEvents()

    data class ShowMessage(val message: String) : FeatureFlagsEvents()

    data class ShowError(val message: String) : FeatureFlagsEvents()
}
