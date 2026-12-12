package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences.RoomPreferenceUiItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesUiItem
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeState
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUAStatusItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem

data class ReservationConfirmationState(
        val brandCode: String? = null,
        val customBrand: Boolean = false,
        val confirmationNumber: String? = null,
        val confirmationText: String? = null,
        val hotelImageUrl: String? = null,
        val hotelName: String? = null,
        val propertyAddress: String = "",
        val propertyPhoneNo: String = "",
        val cardNumber: String? = null,
        val cardType: String? = null,
        val cardLabel: String? = null,
        @DrawableRes val cardTypeIconResId: Int = R.drawable.ic_card_art_unidentified_card_10,
        val bookingDate: String? = null,
        val roomDetails: String? = null,
        val roomType: String? = null,
        val favoriteIconStatus: Boolean? = null,
        val coBrandMarketingTileItem: CoBrandMarketingTileItem? = null,
        val displayModifyBooking: Boolean = false,
        val nuaStatusItem: NUAStatusItem? = null,
        val isDoneButtonLoading: Boolean = false,
        val balancePointsMessage: String? = null,
        val balancePointsLoadingState: Boolean = false,
        val summaryOfChargeListItems: List<SummaryOfChargesUiItem> = emptyList(),
        val preferenceListItems: List<RoomPreferenceUiItem> = emptyList(),
        val preferenceHeading: Int? = null,
        val favoriteButtonAda: String? = null,
        val isGroupBooking: Boolean = false,
        val isLoading: Boolean = true,
        val roomUpgradeState: RoomUpgradeState = RoomUpgradeState(),
        val showCancelNuaDialog: Boolean = false,
) {
    @DrawableRes
    val favoriteIconRes = if (favoriteIconStatus == true) R.drawable.ic_heart_filled_10 else R.drawable.ic_heart_outlined_10

    @StringRes
    val favoriteIconText = if (favoriteIconStatus == true) R.string.RES_CONFIRMATION_SAVED_HOTEL else R.string.RES_CONFIRMATION_SAVE

}
