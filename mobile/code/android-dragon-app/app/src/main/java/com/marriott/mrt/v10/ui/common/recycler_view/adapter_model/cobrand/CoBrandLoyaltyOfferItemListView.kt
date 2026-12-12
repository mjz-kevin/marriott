package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun CoBrandLoyaltyOfferItemListView(
    modifier: Modifier = Modifier,
    offerItems: List<CoBrandLoyaltyOfferItem>? = null,
    onClicked: (String?) -> Unit = {},
) {
    if (offerItems?.isNotEmpty() == true) {
        LazyRow(modifier.fillMaxWidth()) {
            items(
                items = offerItems,
                key = CoBrandLoyaltyOfferItem::adobeTargetKey,
            ) { item ->
                CoBrandLoyaltyOfferItemView(
                    offer = item,
                    onClicked = { url ->
                        onClicked(url)
                        item.trackAnalyticsClick()
                    },
                    modifier = Modifier.fillParentMaxWidth(),
                )
            }
        }
    }
}
