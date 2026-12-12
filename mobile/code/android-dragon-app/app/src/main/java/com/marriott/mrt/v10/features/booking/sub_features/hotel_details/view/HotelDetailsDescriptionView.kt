package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ExpandableText
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsDescriptionTileItem

@Composable
fun HotelDetailsDescriptionView(item: HotelDetailsDescriptionTileItem, modifier: Modifier = Modifier) {
    Column(
            modifier
                    .padding(top = BonvoyTheme.generalDimens.space_xlarge)
    ) {
        Text(item.header, Text.Type.SUB_TITLE, Text.Size.X_LARGE)
        ExpandableText(
                item.description,
                Modifier.padding(top = BonvoyTheme.generalDimens.space_medium),
                actionColor = BonvoyTheme.brandColor(item.brandCode).icon,
                actionIcon = R.drawable.ic_dropdown_down
        )
    }
}

@MrtPreview
@Composable
private fun HotelDetailsDescriptionViewPreview() {
    BonvoyTheme {
        HotelDetailsDescriptionView(
                HotelDetailsDescriptionTileItem(
                        "Tap into the energy of NYC Midtown at our boutique hotel",
                        "Some very ${(0..100).map { "long"}} text",
                        "OX"
                )
        )
    }
}