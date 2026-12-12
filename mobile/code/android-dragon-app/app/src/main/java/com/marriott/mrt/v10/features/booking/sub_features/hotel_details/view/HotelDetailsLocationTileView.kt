package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListInlineAddress
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsLocationTileItem
import com.marriott.mrt.v10.ui.common.map_tile.MapTileView

@Composable
fun HotelDetailsLocationTileView(
        item: HotelDetailsLocationTileItem,
        modifier: Modifier = Modifier,
        onNavigateToHotelClicked: (lat: Double, long: Double, countryCode: String) -> Unit,
        onHotelPhoneNumberClicked: (number: String) -> Unit
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)) {
        if (item.isLocationTitleVisible) {
            Text(
                    R.string.LOCATION, Text.Type.OVERLINE, Text.Size.MEDIUM,
                    modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_large)
            )
        }
        ListInlineAddress(
                modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_medium),
                onDirectionClicked = {
                    onNavigateToHotelClicked(item.latitude, item.longitude, item.countryCode)
                },
                addressHeader1Text = item.address,
                addressHeader2Text = item.phoneNumber,
                header2BrandCode = item.brandCode,
                onAddressHeader2Clicked = {
                    onHotelPhoneNumberClicked(item.phoneNumber)
                },
                showDivider = false
        )
        Box(
                Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                        .testTag("mapView")
        ) {
            AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        MapTileView(
                                context, null, 0
                        ).apply {
                            setLatLong(item.latitude, item.longitude, item.countryCode)
                            setOnMapClickListener {
                                onNavigateToHotelClicked(
                                        item.latitude, item.longitude, item.countryCode
                                )
                            }
                        }
                    },
                    update = { view ->
                        view.setLatLong(item.latitude, item.longitude, item.countryCode)
                        view.setOnMapClickListener {
                            onNavigateToHotelClicked(
                                    item.latitude, item.longitude, item.countryCode
                            )
                        }
                    }
            )
            item.hotelLogoResId?.let {
                Box(
                        Modifier
                                .align(Alignment.Center)
                                .size(48.dp)
                                .clip(RoundedCornerShape(50))
                                .shadow(elevation = 12.dp)
                                .background(BonvoyTheme.brandColor(item.brandCode).primaryButton)
                ) {
                    Image(
                            painterResource(item.hotelLogoResId), null,
                            Modifier
                                    .align(Alignment.Center)
                                    .size(24.dp, 36.dp),
                            contentScale = ContentScale.Inside,
                            colorFilter = ColorFilter.tint(
                                    BonvoyTheme.brandColor(item.brandCode).action
                            )
                    )
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsLocationTileViewPreview() {
    BonvoyTheme {
        HotelDetailsLocationTileView(
                HotelDetailsLocationTileItem(
                        address = "1234 Broadway Avenue\nNew York, NY 10036",
                        phoneNumber = "+1 (000) 000-0000",
                        brandCode = "OX",
                        longitude = 1.0,
                        latitude = 1.0,
                        countryCode = "US",
                        hotelLogoResId = R.drawable.ic_brand_moxy_10,
                        isLocationTitleVisible = true
                ), Modifier, { _, _, _ -> }, {})
    }
}