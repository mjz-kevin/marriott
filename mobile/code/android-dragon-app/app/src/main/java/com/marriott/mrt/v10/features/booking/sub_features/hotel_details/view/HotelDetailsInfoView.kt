package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor

@Composable
fun HotelDetailsInfoView(
        title: String, @DrawableRes icon: Int?, message: String?, modifier: Modifier = Modifier, brandCode: String? = null,
        onClick: (() -> Unit)? = null
) {
    Column(modifier
                   .fillMaxWidth()
                   .clickable(onClick != null) { onClick!!() }) {
        Row(
                Modifier.padding(top = 20.dp, bottom = BonvoyTheme.generalDimens.space_large),
                verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.let {
                Image(
                        painterResource(it),
                        null,
                        Modifier
                                .padding(end = 20.dp)
                                .size(18.dp)
                                .testTag("hotelDetailFeatureInfoImage"),
                        colorFilter = brandCode?.let {
                            ColorFilter.tint(BonvoyTheme.brandColor(it).icon)
                        }
                )
            }
            Text(
                    title, Text.Type.SUB_TITLE, Text.Size.LARGE, Modifier.weight(1f).testTag("hotelDetailFeatureInfoLabel")
            )
            if (onClick != null) {
                Image(
                        painterResource(R.drawable.ic_arrow_right),
                        null,
                        colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAction)
                )
            }
        }
        message?.let {
            Text(
                    it, Text.Type.BODY, Text.Size.SMALL, Modifier.padding(
                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
            )
            )
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsInfoViewPreview() {
    BonvoyTheme {
        HotelDetailsInfoView(
                "What to Expect",
                null,
                "We've made a few changes. Here's what to expect during your stay."
        )
    }
}

@MrtPreview
@Composable
private fun HotelDetailsInfoViewPreview_clickable() {
    BonvoyTheme {
        HotelDetailsInfoView(
                "What to Expect",
                null,
                "We've made a few changes. Here's what to expect during your stay."
        ) {}
    }
}

@MrtPreview
@Composable
private fun HotelDetailsInfoViewPreview_noMessage() {
    BonvoyTheme {
        HotelDetailsInfoView(
                "What to Expect",
                R.drawable.ic_bed_10,
                null
        ) {}
    }
}