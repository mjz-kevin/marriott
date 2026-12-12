package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent

private const val SKELETON_CORNER_RADIUS = 12

@Composable
fun RateListHeaderContentView(
    roomName: String?,
    processIntent: (RateListIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                processIntent(RateListIntent.OnRoomDetailsClicked)
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        roomName?.let {
            Text(
                text = it,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                colorType = Text.ColorType.DEFAULT,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = generalDimens.space_demi_xlarge)
                    .padding(horizontal = generalDimens.space_xlarge)
            )
            Spacer(Modifier.height(generalDimens.space_large))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
        ) {
            Text(
                text = stringResource(R.string.ROOM_DETAILS_HEADER),
                type = Text.Type.BUTTON,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.DEFAULT,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow_10),
                contentDescription = null,
                tint = colors.defaultText,
                modifier = Modifier
                    .size(generalDimens.space_large)
            )
        }

        Spacer(Modifier.height(generalDimens.space_large))
        HorizontalDivider(Modifier.padding(horizontal = generalDimens.space_large))
    }
}

@Composable
fun RateListHeaderSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_demi_xlarge)
                .padding(horizontal = generalDimens.space_xlarge)
                .height(BonvoyTheme.generalDimens.space_xlarge),
            cornerRadius = SKELETON_CORNER_RADIUS.dp
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = generalDimens.space_large)
                .size(generalDimens.space_demi_xxlarge, generalDimens.space_demi_large),
            cornerRadius = SKELETON_CORNER_RADIUS.dp
        )
        Spacer(Modifier.height(generalDimens.space_large))
    }
}

@MrtPreview
@Composable
private fun RateListHeaderPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            RateListHeaderContentView(
                roomName = "高级大床房",
                processIntent = {}
            )
            RateListHeaderContentView(
                roomName = "高级大床房高级大床房高级大床房高级大床房高级大床房高级大床房",
                processIntent = {}
            )
            RateListHeaderContentView(
                roomName = "高级大床房, 高级大床房, 高级大床房, 高级大床房, 高级大床房, 高级大床房, 高级大床房, 高级大床房, 高级大床房, 高级大床房, 高级大床房, 高级大床房",
                processIntent = {}
            )
            RateListHeaderSkeleton()
        }
    }
}
