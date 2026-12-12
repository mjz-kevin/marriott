package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.payments.CreditCardType

data class ReservationDetailsPaymentInfoItem(
        val creditCardCode: String,
        val cardNumber: String,
        val cardNickname: String,
        val cardType: String,
        val isCoBrand: Boolean,
        val isPaymentModifiable: Boolean,
        private val actions: ReservationDetailsPaymentInfoActions
) : GenericItem() {
    val creditCardImage: Int = CreditCardType.getLogoResConsideringCoBrand(
            code = creditCardCode,
            isCoBrand = isCoBrand
    )

    override fun getLayoutId(): Int = R.layout.trips_item_reservation_details_legacy_payment_info_10
    override fun getItemActionCallback(): GenericItemActionCallback = actions
}

interface ReservationDetailsPaymentInfoActions : GenericItemActionCallback {
    fun onPaymentInfoClicked()
}
