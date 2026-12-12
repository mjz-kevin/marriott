package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class CheckInRadioOptionItem(
        val initSelectedState: Boolean = false,
        val id: String? = null,
        val overlineText: String? = null,
        val title: String,
        val subtitle: String? = null,
        val description: String? = null,
        val descriptionSubtitle: Int? = null,
        val descriptionSubtitlePlaceHolder: String? = null,
        val bottomDivider: Boolean = false,
        val actionCallback: CheckInRadioOptionItemActionCallback
) : GenericItem() {

    private val _isSelected = MutableLiveData<Boolean>()
    val isSelected: LiveData<Boolean> = _isSelected

    init {
        setSelected(initSelectedState)
    }

    fun setSelected(isSelected: Boolean) {
        _isSelected.value = isSelected
    }

    override fun getLayoutId() = R.layout.nomad_item_check_in_radio_option_old_10
    override fun getItemActionCallback() = actionCallback
}

interface CheckInRadioOptionItemActionCallback : GenericItemActionCallback {
    fun onRadioOptionSelected(item: CheckInRadioOptionItem)
}
