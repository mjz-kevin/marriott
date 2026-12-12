package com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.adapter_items

import androidx.annotation.ColorRes
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem

/**
 * An label, and checkbox for a selectable virtual service the user can choose on the
 * [VirtualizedServicesFragment] screen.
 */
data class VirtualServiceCheckboxTileItem(
        private val isChecked: Boolean,
        val serviceName: String,
        private val actions: VirtualServiceActions
) : MarriottStateGenericItem<VirtualServiceItemState>() {

    override fun getLayoutId() = R.layout.list_item_virtual_services_checkbox_tile_10

    override fun getItemActionCallback() = actions

    override fun buildInitialState() = VirtualServiceItemState(
            isChecked = isChecked,
            serviceName = serviceName
    )

    fun onItemClicked() {
        val isChecked = !currentState.isChecked
        updateState {
            copy(
                    isChecked = isChecked
            )
        }
        actions.onItemClicked(serviceName = serviceName, isEnabled = isChecked)
    }

    fun setEnabled(isEnabled: Boolean) {
        val color = if (isEnabled) R.color.base_10 else R.color.neutral_40
        updateState {
            copy(
                    enabled = isEnabled,
                    textColor = color
            )
        }
    }
}

interface VirtualServiceActions : GenericItemActionCallback {
    fun onItemClicked(serviceName: String, isEnabled: Boolean)
}

data class VirtualServiceItemState(
        val isChecked: Boolean,
        val serviceName: String,
        val enabled: Boolean = false,
        @ColorRes val textColor: Int = R.color.neutral_40
)
