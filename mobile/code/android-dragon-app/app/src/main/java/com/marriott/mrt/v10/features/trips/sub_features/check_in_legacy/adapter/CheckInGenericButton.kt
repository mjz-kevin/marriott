package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInGenericButton(
        val buttonText: String,
        val loadingButtonText: String,
        val isLoading: Boolean,
        private val actions: GenericItemActionCallback
) : GenericItem() {

    override fun getItemActionCallback() = actions

    override fun getLayoutId(): Int = R.layout.nomad_item_check_in_generic_button_old
}

interface CheckInButtonActionCallback : GenericItemActionCallback {
    fun onCheckInButtonClicked()
}
