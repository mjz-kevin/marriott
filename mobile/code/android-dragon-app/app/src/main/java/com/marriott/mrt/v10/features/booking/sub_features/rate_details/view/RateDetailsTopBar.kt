package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun RateDetailsTopBar(
    title: String,
    onCloseClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // XML: grab bar + collapsable_header_back_image_view (72dp) share top; title is below divider.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = generalDimens.space_medium)
                    .size(47.dp, 4.dp)
                    .background(colors.iconAlt, RoundedCornerShape(generalDimens.border_radius_xxs)),
            )
            Icon(
                painter = painterResource(R.drawable.ic_close_10),
                contentDescription = stringResource(R.string.CLOSE_ADA),
                tint = colors.iconDefault,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(
                        start = generalDimens.space_xlarge,
                        top = generalDimens.space_medium,
                        end = 20.dp,
                        bottom = 12.dp,
                    )
                    .clickable(onClick = onCloseClicked),
            )
        }
        if (title.isNotBlank()) {
            Text(
                text = title,
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = generalDimens.space_xlarge,
                        end = generalDimens.space_xlarge,
                        top = generalDimens.border_width_thin + generalDimens.space_small,
                    ),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RateDetailsTopBarPreview() {
    BonvoyTheme {
        RateDetailsTopBar(
            title = "房价详情",
            onCloseClicked = {},
        )
    }
}
