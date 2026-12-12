package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model

import android.view.View
import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.adapter_model.BookingTotalPriceTileItem

/**
 * The Generic Item for payment information section in Guest Experience
 */
data class ReservationDetailsPaymentInformationListItem(
        val brandCode: String?,
        val cardNumber: String,
        val cardNickname: String,
        val isPaymentModifiable: Boolean,
        val isSummaryDisplayed: Boolean,
        val totalPriceItem: BookingTotalPriceTileItem?,
        val actions: ReservationDetailsPaymentInformationListActions,
        val description: String? = null,
        val paymentInfoAvailable: Boolean = true
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_reservation_details_payment_info_10
    override fun getItemActionCallback(): GenericItemActionCallback = actions
    override fun getHeaderLayoutId(): Int = R.layout.platform_item_divider_section_header_10

    @DrawableRes fun isClickable(value: Boolean): Int? = if (value) {
        R.drawable.ic_arrow_right_10
    } else {
        null
    }

    fun isTotalPriceDisplayed(totalPriceItem: BookingTotalPriceTileItem?): Int {
        return if (totalPriceItem != null) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }
}

/**
 * The actions supported by [ReservationDetailsPaymentInformationListItem].
 */
interface ReservationDetailsPaymentInformationListActions : GenericItemActionCallback {
    fun onSummaryOfChargesClicked()
    fun onPaymentInfoClicked()
}
