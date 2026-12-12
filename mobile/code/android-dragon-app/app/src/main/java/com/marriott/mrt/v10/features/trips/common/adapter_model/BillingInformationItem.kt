package com.marriott.mrt.v10.features.trips.common.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.payments.CreditCardType

data class BillingInformationItem(
        val creditCardPurpose: String,
        val creditCardCode: String,
        val creditCardNumber: String,
        val creditCardType: String,
        val isCoBrand: Boolean
) : GenericItem() {

    val creditCardImage: Int = CreditCardType.getLogoResConsideringCoBrand(
            code = creditCardCode,
            isCoBrand = isCoBrand
    )

    override fun getLayoutId() = R.layout.trips_item_trips_billing_information_10
}
