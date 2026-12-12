package com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model

import androidx.annotation.Px
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.DeviceUtils.px

/**
 * Tile item used for displaying rate code option sub headers.
 * Class consists of a sub header, optional editText which is clickable and modifiable.
 * TODO: APP-17821 - rename and move to special_rates package
 */
data class SpecialRatesSubHeaderTileItem(
        val subHeader: Int,
        val isEditable: Boolean = false,
        val editTextRes: Int? = null,
        val maxSelectableRates: String? = null
) : GenericItem() {
    override fun getLayoutId() = 0

    @Px
    val paddingTop = when (subHeader) {
        R.string.SPECIAL_RATES_LABEL -> 0.px()
        else -> 16.px()
    }

    private val _editTextRes = MutableLiveData<Int?>().apply {
        value = editTextRes
    }
    val editTextResLD: LiveData<Int?> = _editTextRes

    fun setEditTextRes(resId: Int?) {
        _editTextRes.value = resId
    }
}