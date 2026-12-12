package com.marriott.mrt.v10.features.trips.common.adapter_model

import androidx.annotation.DrawableRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.mrt.R

/**
 * This tile item has following Parameters:
 * @param iconResourceId
 * @param title
 * @param actions
 * @param brandCodeForIcon
 * @param id
 * @param onItemClick
 */
data class MenuListItem(
        @DrawableRes val iconResourceId: Int?,
        val title: String,
        @DrawableRes val endIconResourceId: Int = R.drawable.ic_arrow_right_10,
        val brandCodeForIcon: String?,
        val id: String,
        val onItemClick: () -> Unit
) : ServiceRequestItem {

    private val _showDivider = MutableLiveData(true)
    val showDividerLD: LiveData<Boolean> = _showDivider

    fun setShowDivider(isVisible: Boolean) {
        _showDivider.value = isVisible
    }
}

