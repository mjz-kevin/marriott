package com.marriott.mrt.v10.features.booking.adapter_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This tile item is a row item that displays feature title and feature details within the Room
 * Details Screen. The addSectionDecorator parameter is used to determine if a section decorator is
 * needed.
 */
data class BookingFeatureExpandableTileItem(
        val featureTitleText: String,
        val featureList: List<GenericItem>,
        val hasPadding: Boolean = false
) : GenericItem() {
    private val _isExpanded = MutableLiveData<Boolean>().apply { value = false }
    val isExpanded: LiveData<Boolean> = _isExpanded
    private val _expandCollapseIconResId = MediatorLiveData<Int?>()
    val expandCollapseIconResId: LiveData<Int?> = _expandCollapseIconResId

    init {
        _expandCollapseIconResId.addSource(isExpanded) {
            if (it) {
                _expandCollapseIconResId.value = R.drawable.ic_button_minus_10
            } else {
                _expandCollapseIconResId.value = R.drawable.ic_button_plus_10
            }
        }
    }

    override fun getLayoutId() = if (hasPadding) {
        R.layout.list_item_booking_feature_padded_expandable_tile_10
    } else {
        R.layout.list_item_booking_feature_expandable_tile_10
    }

    /**
     * Changes icon to expand and collapse appropriately.
     */
    fun toggleVisibility() {
        isExpanded.value?.let { _isExpanded.value = !it }
    }
}
