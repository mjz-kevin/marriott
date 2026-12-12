package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem

/**
 * Check in State
 *
 * @property checkInItemList the adapter items used on check-in page.
 * @property checkInHeaderText the title for check-in selection page.
 * @property staySelectionItems the adapter items used on stay selection page.
 * @property checkInConfirmationList the adapter items used on check-in confirmation page.
 * @property page CheckInPage selection by user.
 * @property headerIcon backButton icon
 * @property backgroundColor color used for view's background color
 * @property headerIconContentDescription content description used for ADA
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class CheckInState(
        val checkInItemList: List<GenericItem>,
        val checkInHeaderText: Int,
        val staySelectionItems: List<GenericItem>,
        val checkInConfirmationList: List<GenericItem>,
        val page: CheckInPage = CheckInPage.CHECK_IN,
        @DrawableRes val headerIcon: Int,
        @ColorRes val backgroundColor: Int,
        val headerIconContentDescription: Int,
)

enum class CheckInPage {
    CHECK_IN,
    CHECK_IN_CONFIRMATION,
    STAY_SELECTION
}
