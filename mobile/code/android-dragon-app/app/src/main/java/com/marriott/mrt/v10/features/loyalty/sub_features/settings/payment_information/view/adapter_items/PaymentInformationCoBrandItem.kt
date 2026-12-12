package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationIntentLambda
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItemView

internal data class PaymentInformationCoBrandItem(
    val tileItem: CoBrandMarketingTileItem,
) : PaymentInformationItem {

    override fun key(index: Int): Any = tileItem.getItemId()

    @Composable
    override fun Content(processIntent: PaymentInformationIntentLambda) {
        CoBrandMarketingTileItemView(
            item = tileItem,
            onClick = {
                processIntent(PaymentInformationIntent.OnCoBrandTileClick(tileItem.destinationUrl))
            },
        )
    }
}
