package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.adapter_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.mrt.R

data class NightsDetailsPreviousYearsItem(
        val year: String,
        val isYearSelected: Boolean = false,
        val textColor: Int = R.color.neutral_20
) {
    private val _yearSelected = MutableLiveData<Boolean>().apply { value = isYearSelected }
    val yearSelected: LiveData<Boolean> = _yearSelected
    private val _selectedYearTextColor = MutableLiveData<Int>().apply { value = textColor }
    val selectedYearTextColor: LiveData<Int> = _selectedYearTextColor

    /**
     * Updating the value for selected item by passing
     * @param selection and updating the LiveData object
     * @see _yearSelected
     */
    fun setYearSelected(selection: Boolean) {
        _yearSelected.value = selection
    }

    /**
     * Updating the value for selected item by passing
     * @param textColor and updating the LiveData object
     * @see _selectedYearTextColor
     */
    fun setSelectedYearTextColor(textColor: Int) {
        _selectedYearTextColor.value = textColor
    }
}
