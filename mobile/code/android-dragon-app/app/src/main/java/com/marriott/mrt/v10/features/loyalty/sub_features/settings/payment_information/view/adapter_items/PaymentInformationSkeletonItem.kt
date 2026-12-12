package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.PaymentInfoTileItemSkeletonView
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationIntentLambda

internal data class PaymentInformationSkeletonItem(
    val hideDivider: Boolean = false,
) : PaymentInformationItem {

    @Composable
    override fun Content(processIntent: PaymentInformationIntentLambda) {
        PaymentInfoTileItemSkeletonView(hideDivider = hideDivider)
    }
}
