package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType

/**
 * StepperListItem is a UI Component which has following params
 * @param categoryType - category type
 * @param title - Title
 * @param brandCodeForIcon - used to tint icon
 * @param isDecrementStepperEnabled - determines when the decrement be disabled/enabled
 * @param isIncrementStepperEnabled  - determines when the incrementer button be disabled/enabled
 * @param maxItemCount - maximum selection count that user can select
 */
data class ServiceOptionsStepperListItem(
        val categoryType: ServiceRequestCategoryType?,
        val title: String,
        val brandCodeForIcon: String?,
        val isIncrementStepperEnabled: Boolean = true,
        val isDecrementStepperEnabled: Boolean = false,
        val maxItemCount: Int
) : ServiceOptionsItem {
    private val _itemCount = MutableLiveData<Int>()
    private val _showDivider = MutableLiveData(true)

    val itemCountLD: LiveData<Int> = _itemCount
    val showDividerLD: LiveData<Boolean> = _showDivider

    fun setShowDivider(isVisible: Boolean) {
        _showDivider.value = isVisible
    }

    fun isItemSelected() = itemCountLD.value.getOrDefault() > 0

    fun onPlusClick() {
        _itemCount.value = itemCountLD.value.getOrDefault().plus(other = 1)
    }

    fun onMinusClick() {
        _itemCount.value = itemCountLD.value.getOrDefault().minus(other = 1)
    }
}
