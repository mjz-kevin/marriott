package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntentLambda

internal data class PaymentInfoTileSkeletonItem(
    val hideDivider: Boolean = false,
) : SelectPaymentInfoItem {

    @Composable
    override fun Content(processIntent: SelectPaymentInfoIntentLambda) {
        PaymentInfoTileItemSkeletonView(hideDivider = hideDivider)
    }
}
