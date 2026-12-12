package com.marriott.mrt.v10.ui.common.auto_complete_text_view

import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.databinding.BindingAdapter
import com.marriott.mrt.R
import com.marriott.mrt.v10.ui.common.adapter.SelectedArrayAdapter

@BindingAdapter("dropDownItemList")
fun AutoCompleteTextView.setItems(dropDownItemList: List<String>?) {
    setAdapter(
            ArrayAdapter(
                    context,
                    R.layout.list_item_drop_down_10,
                    dropDownItemList ?: emptyList()
            )
    )
}

@BindingAdapter("dropDownItemList")
fun AutoCompleteTextView.setDropdownItemList(dropDownItemList: Array<String>?) {
    setAdapter(
            ArrayAdapter(
                    context,
                    R.layout.list_item_drop_down_10,
                    dropDownItemList ?: emptyArray()
            )
    )
}

@BindingAdapter(value = ["dropDownTimePickerItemList", "selectedPos"])
fun AutoCompleteTextView.setDropDownTimePickerItemList(
        dropDownItemList: Array<String>?,
        selectedPos: Int
) {
    setAdapter(
            SelectedArrayAdapter(
                    context = context,
                    resource = R.layout.list_item_drop_down_10,
                    selectedResource = R.layout.list_item_drop_down_picker_selected_10,
                    selectedIndex = selectedPos,
                    dropDownItemList?.asList() ?: emptyList()
            )
    )
}

@BindingAdapter(value = ["dropDownTimePickerItemList", "selectedPos"])
fun AutoCompleteTextView.setDropDownTimePickerItems(
        dropDownItemList: List<String>?,
        selectedPos: Int
) {
    setAdapter(
            SelectedArrayAdapter(
                    context = context,
                    resource = R.layout.list_item_drop_down_10,
                    selectedResource = R.layout.list_item_drop_down_picker_selected_10,
                    selectedIndex = selectedPos,
                    dropDownItemList ?: emptyList()
            )
    )
}
