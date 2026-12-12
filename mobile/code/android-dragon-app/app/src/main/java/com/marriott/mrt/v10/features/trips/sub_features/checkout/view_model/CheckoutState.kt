package com.marriott.mrt.v10.features.trips.sub_features.checkout.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.common.adapter_model.TripsSelectionItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInRadioOptionItem

data class CheckoutState(
        val page: CheckoutPage = CheckoutPage.CHECKOUT,
        val headerText: Int = R.string.CHECK_OUT_ACTION,
        val headerIcon: Int = R.drawable.ic_arrow_back_10,
        val headerIconContentDescription: Int = R.string.BACK_ADA,
        val checkoutTime: String? = null,
        val email: String? = null,
        val emailErrorMsg: String? = "",
        val currencySelectionItem: TripsSelectionItem? = null,
        val currencyRadioItems: List<CheckInRadioOptionItem> = emptyList(),
        val currencyDescriptionRes: Int? = null,
        val isSubmitReady: Boolean = false,
        val isSaveButtonLoading: Boolean = false,
)

enum class CheckoutPage {
    CHECKOUT, CURRENCY_SELECTION, CHECKOUT_CONFIRMATION
}
