package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This function captures the requirements to create a radio group, which
 * consist of a Radio button with text and a material textView
 *
 * @param title - Resource as provided from strings.xml
 * @param description - Resource ss provided from Strings.xml
 * @param descriptionPlaceHolder - used to string replace when needed.
 * @param defaultSelected - provides the default selection for the radioGroup.
 * @param itemCode - unique identifier that is associated with the type of
 * parking
 * @param callBack - provided function that handles User's selection
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class ParkingRadioGroupOptionsItem(
        val title: String,
        val description: String?,
        val descriptionPlaceHolder: String?,
        val defaultSelected: Boolean,
        val itemCode: String?,
        val callBack: (radioOption: ParkingRadioGroupOptionsItem) -> Unit
) : GenericItem() {

    private val _buttonSelected = MutableLiveData<Boolean>()
    val buttonSelected: LiveData<Boolean> = _buttonSelected

    init {
        _buttonSelected.value = defaultSelected
    }

    fun setButtonSelected(selection: Boolean) {
        _buttonSelected.value = selection
    }

    override fun getLayoutId() =
            R.layout.nomad_item_trips_parking_radio_group_options_old_10
}
