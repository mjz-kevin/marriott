package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntentLambda
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItemView

internal data class CoBrandMarketingTileComposeItem(
    val tileItem: CoBrandMarketingTileItem,
) : SelectPaymentInfoItem {

    override fun key(index: Int): Any = tileItem.getItemId()

    @Composable
    override fun Content(processIntent: SelectPaymentInfoIntentLambda) {
        CoBrandMarketingTileItemView(
            item = tileItem,
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
            onClick = { tileItem.event(tileItem) },
        )
    }
}
