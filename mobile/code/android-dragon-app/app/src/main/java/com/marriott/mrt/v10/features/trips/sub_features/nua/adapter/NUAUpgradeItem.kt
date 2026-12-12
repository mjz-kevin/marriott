package com.marriott.mrt.v10.features.trips.sub_features.nua.adapter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.mrt.R

/**
 * NUA Room Options to be displayed on the Request flow to allow the user to select all the items
 * they may want to request.
 */
class NUAUpgradeItem(
        val roomTypeId: String,
        nuaRequestAction: NUARequestActions,
        val initialIsSelected: Boolean = false
) : NUARequestBaseItem(nuaRequestAction) {

    private val _isSelected = MutableLiveData<Boolean>().apply { value = initialIsSelected }
    val isSelected: LiveData<Boolean> = _isSelected

    override fun getLayoutId() = R.layout.trips_item_nua_request_upgrade_10

    /**
     * Function called by RecyclerItem when we want to toggle the check box.
     */
    fun toggleSelection() {
        _isSelected.value = _isSelected.value != true
    }
}
