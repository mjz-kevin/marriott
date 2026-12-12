package com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model

import com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model.adapter_model.ConfigOverrideItem

sealed class ConfigOverridesEvents {

    data class NavigateToConfigMap(val configKeyMapping: String) : ConfigOverridesEvents()

    data class NavigateToEditConfigOverride(val item: ConfigOverrideItem) : ConfigOverridesEvents()

    data class ShowMessage(val message: String) : ConfigOverridesEvents()

    data class ShowErrorMessage(val message: String) : ConfigOverridesEvents()
    object NavigateBack : ConfigOverridesEvents()
}
