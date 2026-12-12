package com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model.adapter_model

import android.text.Spannable
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Item for showing config properties in the Debug Menu's Config Overrides. This will either show
 * a single property with its key and value, or a property that includes a nested model/map.
 */
data class ConfigOverrideItem(
        val configKey: String,
        val configValue: Spannable?,
        val configValueRaw: String?,
        val isEditable: Boolean,
        private val actions: ConfigOverrideActions
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.platform_item_config_override_10

    override fun getItemActionCallback() = actions
}

interface ConfigOverrideActions : GenericItemActionCallback {
    fun onConfigOverrideSelected(item: ConfigOverrideItem)
}
