package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model

import androidx.annotation.DrawableRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceQuickActions

/**
 * Quick Action CTA
 *
 * @param actionType the type of trip action.
 * @param titleString Quick Action CTA title.
 * @param imageRes Quick Action CTA image.
 * @param brandCode brand code.
 * @param action the action callback.
 * @param isPrimaryAction true if it is a primary action
 */
data class GuestExperienceQuickActionItem(
        val actionType: GuestExperienceQuickActions,
        val titleString: String,
        @DrawableRes val imageRes: Int,
        val brandCode: String,
        val action: GuestExperienceQuickAction,
        val isPrimaryAction: Boolean
) : GenericItem() {
    private val _actionImage = MutableLiveData(imageRes)
    val actionImage: LiveData<Int> = _actionImage

    private val _actionTitle = MutableLiveData(titleString)
    val actionTitle: LiveData<String> = _actionTitle

    override fun getItemActionCallback() = action
    override fun getLayoutId() = R.layout.trips_item_guest_experience_quick_action_item_10

    fun setIcon(@DrawableRes imageRes: Int) {
        _actionImage.value = imageRes
    }

    fun setTitle(titleRes: String) {
        _actionTitle.value = titleRes
    }
}

interface GuestExperienceQuickAction : GenericItemActionCallback {
    fun onQuickActionClicked(itemType: GuestExperienceQuickActions)
}
