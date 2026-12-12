package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import android.view.View
import android.widget.CheckBox
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Displays a Checkbox with text that can appear on the left or right depending on the
 * [isControlRight] parameter.
 *
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/ckqn0novya96001xexjj6ghgj/play
 */
class MListCheckBoxSmallItem(
        val checkBoxText: String?,
        val isCheckBoxChecked: Boolean,
        val isControlRight: Boolean = true
) : GenericItem() {

    private val _isChecked = MutableLiveData<Boolean>().apply { value = isCheckBoxChecked }
    val isChecked: LiveData<Boolean> = _isChecked

    override fun getLayoutId(): Int = R.layout.platform_layout_m_list_checkbox_small_item

    fun onClick(view: View?) {
        view?.findViewById<CheckBox>(R.id.list_check_box)?.apply {
            this@MListCheckBoxSmallItem._isChecked.value = !isChecked
        }
    }
}
