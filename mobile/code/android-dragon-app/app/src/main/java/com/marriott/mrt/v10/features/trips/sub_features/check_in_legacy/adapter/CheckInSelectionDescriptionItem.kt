package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class CheckInSelectionDescriptionItem(
        val id: String? = null,
        val description: String,
        val toolTip: String? = null,
        val actionCallback: CheckInSelectionDescriptionActionCallback? = null
) : GenericItem() {

    val hideToolTip = toolTip.isNullOrEmpty()

    override fun getLayoutId() = R.layout.nomad_item_check_in_selection_description_old_10
    override fun getItemActionCallback() = actionCallback
}

interface CheckInSelectionDescriptionActionCallback : GenericItemActionCallback {
    fun onToolTipClicked(item: CheckInSelectionDescriptionItem) {}
}
