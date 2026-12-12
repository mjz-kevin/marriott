package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

/**
 * A toggle between All Rooms & Valid Offers
 */
@Composable
fun RoomListOfferToggle(
    offerToggled: Boolean,
    modifier: Modifier = Modifier,
    onOfferToggle: (Boolean) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.Absolute.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(shape = RoundedCornerShape(percent = 50))
            .background(color = BonvoyTheme.colors.actionTertiary)
    ) {
        val allRoomsLabel = stringResource(R.string.RLM_MBOP_ALL_ROOMS)
        val offerRoomsLabel: String = stringResource(R.string.RLM_MBOP_OFFER_ROOMS)
        // All rooms toggle
        Box(
            Modifier
                .fillMaxHeight()
                .weight(1f)
                .padding(BonvoyTheme.generalDimens.space_small)
                .clip(shape = RoundedCornerShape(percent = 50))
                .applyIf(offerToggled) {
                    clickable {
                        onOfferToggle(false)
                    }
                }
                .applyIf(!offerToggled) {
                    background(color = BonvoyTheme.colors.actionBackground)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = allRoomsLabel,
                type = Text.Type.BUTTON,
                colorType = if (offerToggled) Text.ColorType.DEFAULT else Text.ColorType.INVERSE,
                textSize = Text.Size.SMALL,
                maxLines = 1,
            )
        }

        // offer toggle
        Box(
            Modifier
                .fillMaxHeight()
                .weight(1f)
                .padding(BonvoyTheme.generalDimens.space_small)
                .clip(shape = RoundedCornerShape(percent = 50))
                .applyIf(!offerToggled) {
                    clickable {
                        onOfferToggle(true)
                    }
                }
                .applyIf(offerToggled) {
                    background(color = BonvoyTheme.colors.actionBackground)
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_tag_10),
                    contentDescription = null,
                    tint = if (offerToggled) colors.iconActionReverse else colors.iconDefault,
                    modifier = Modifier
                        .padding(end = 2.dp)
                        .size(generalDimens.space_large)
                )

                Text(
                    text = offerRoomsLabel,
                    type = Text.Type.BUTTON,
                    colorType = if (offerToggled) Text.ColorType.INVERSE else Text.ColorType.DEFAULT,
                    textSize = Text.Size.SMALL,
                    maxLines = 1,
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun RoomListOfferTogglePreview() {
    BonvoyTheme {
        Column {
            RoomListOfferToggle(false) {}
            Spacer(Modifier.height(8.dp))
            RoomListOfferToggle(true) {}
        }
    }
}
