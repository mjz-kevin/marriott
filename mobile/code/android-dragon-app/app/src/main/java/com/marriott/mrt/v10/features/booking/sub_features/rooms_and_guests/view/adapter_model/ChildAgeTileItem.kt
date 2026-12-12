package com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.adapter_model

import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This tile item is a dropdown row item that contains hint text, drop down list and position.
 * It enables to select any age from the age options list.
 * */
data class ChildAgeTileItem(
        val ageHeader: String,
        val ageOptions: List<String>,
        val selectedAge: Int = -1
) : GenericItem() {

    val childAgeSelectionLD = MutableLiveData<Int>().apply { value = selectedAge }

    override fun getLayoutId() = R.layout.list_item_rooms_and_guest_child_age_tile_10
}
