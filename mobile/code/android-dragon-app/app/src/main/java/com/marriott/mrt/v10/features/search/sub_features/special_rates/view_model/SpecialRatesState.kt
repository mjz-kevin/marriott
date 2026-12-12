package com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils.MAX_SELECTABLE_RATES_DEFAULT

data class SpecialRatesState(
        // header
        @StringRes val headerTextRes: Int = R.string.SPECIAL_RATES_LABEL,
        val selectedRatesSummary: String = "",

        // edit mode
        @StringRes val editTextResId: Int? = null,

        // manual rate code entry
        val rateCodeInput: String = "",
        val isRateCodeLoading: Boolean = false,
        val errorMessage: String? = null,

        // recyclerview items
        val rateCheckboxItems: List<GenericItem> = emptyList(),

        // remember checkbox
        val shouldSave: Boolean = false,

        val rateCodeProcessed: Boolean = false,

        val maxSelectableRates: Int = MAX_SELECTABLE_RATES_DEFAULT
) {
    val selectedCount
        get() = rateCheckboxItems.count {
            it is SpecialRatesTileItem && it.isChecked && it.isUsePoints.not()
        }
}
