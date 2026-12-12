package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens


@Composable
fun HotelDetailsToolbar(
        hotelName: String,
        isFavorite: Boolean?,
        onUpClicked: () -> Unit,
        onShareClicked: () -> Unit,
        onFavoriteClicked: () -> Unit,
        modifier: Modifier = Modifier
) {
    Column(
            modifier
                    .fillMaxWidth()
                    .background(BonvoyTheme.colors.contentBackground)
                    .statusBarsPadding()
    ) {
        Row(
                Modifier
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(
                                top = generalDimens.space_medium,
                                bottom = generalDimens.space_demi_large
                        ),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                    painterResource(R.drawable.ic_arrow_back),
                    null,
                    Modifier
                            .padding(end = generalDimens.space_large)
                            .clickable { onUpClicked() }
                            .size(generalDimens.space_demi_xlarge)
                            .testTag("scrolledToolBarBackButton"),
                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
            )
            Text(
                    hotelName, Text.Type.SUB_TITLE, Text.Size.MEDIUM, Modifier.weight(1f).testTag("scrolledToolBarHotelName"),
                    overflow = TextOverflow.Ellipsis
            )

            Image(
                    painterResource(R.drawable.ic_share_10),
                    null,
                    Modifier
                            .padding(end = generalDimens.space_xlarge)
                            .clickable { onShareClicked() }
                            .size(generalDimens.space_large)
                            .testTag("scrolledToolBarShareButton"),
                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
            )
            Image(
                    painterResource(
                            if (isFavorite == true) {
                                R.drawable.ic_heart_filled_wish_list_10
                            } else {
                                R.drawable.ic_heart_outlined_10
                            }
                    ),
                    null,
                    Modifier
                            .clickable { onFavoriteClicked() }
                            .size(generalDimens.space_demi_xlarge)
                            .testTag("scrolledToolBarFavoriteButton"),
                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
            )
        }
        Divider()
    }
}