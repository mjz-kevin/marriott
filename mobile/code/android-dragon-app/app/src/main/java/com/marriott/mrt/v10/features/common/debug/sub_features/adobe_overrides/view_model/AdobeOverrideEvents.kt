package com.marriott.mrt.v10.features.common.debug.sub_features.adobe_overrides.view_model

sealed class AdobeOverrideEvents {
    object NavigateBack : AdobeOverrideEvents()
    object ShowRestartApp : AdobeOverrideEvents()
}
