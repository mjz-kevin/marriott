package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory

/**
 * Generic item that loads stay details and displays check-in time, checkout time and primary CTA like check-in, checkout.
 * https://marriottcloud.atlassian.net/browse/APP-18728
 * https://marriott.invisionapp.com/overview/Guest-Stay-Page-cloervhxa521p0152cywt9cmu/screens?sortBy=1&sortOrder=1&viewLayout=2
 */
class GuestExperienceDatesAndCTAItem(
        val checkInDate: String? = null,
        val checkInTime: String? = null,
        val checkOutDate: String? = null,
        val checkOutTime: String? = null,
        val numberOfNights: Int? = null,
        val nightsLabel: String? = null,
        val brandCode: String? = null,
        val primaryActionType: PrimaryActionType? = null,
        val action: GuestExperienceDatesAndCTAActions? = null
) : GenericItem() {
    companion object {
        const val ITEM_ID = 2
    }
    override fun getLayoutId() = R.layout.trips_item_guest_experience_dates_cta_10
    override fun sectionMatcher(): Int = GuestExperienceCategory.STAY_INFO.ordinal
    override fun getItemActionCallback() = action
    override fun getItemId(): Int = ITEM_ID
}

/**
 * The actions supported by [GuestExperienceDatesAndCTAItem].
 */
interface GuestExperienceDatesAndCTAActions : GenericItemActionCallback {
    fun onPrimaryCTAClicked(primaryActionType: PrimaryActionType)
}

enum class PrimaryActionType(@StringRes val titleRes: Int? = null) {
    CHECK_IN(titleRes = R.string.STAY_CHECK_IN_TITLE),
    CHECK_IN_REFRESH(titleRes = R.string.STAY_CHECK_IN_REFRESH_BUTTON_TITLE),
    EDIT_CHECK_IN(titleRes = R.string.STAY_EDIT_CHECK_IN_BUTTON_TITLE),
    CHECK_OUT(titleRes = R.string.CHECK_OUT_ACTION),
    NONE
}
