package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent

private const val CONTENT_HEIGHT = 118

/**
 * Rate List Best Rate Footer Tile Item with two text.
 */
class RateListBestRateMessageItem : RateListComposeItem {
    @Composable
    override fun Content(processIntent: (RateListIntent) -> Unit) {
        RateListBestRateMessageItemView()
    }
}

@Composable
private fun RateListBestRateMessageItemView() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_xlarge)
            .height(CONTENT_HEIGHT.dp)
            .background(color = BonvoyTheme.colors.divider),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_book_direct_shield_10),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(color = BonvoyTheme.colors.iconDefault),
                modifier = Modifier.size(generalDimens.space_xlarge)
            )
            Spacer(Modifier.width(generalDimens.space_large))
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = stringResource(R.string.BEST_RATE_GUARANTEED_TITLE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.DEFAULT
                )
                Text(
                    text = stringResource(R.string.BEST_RATE_GUARANTEED_BODY),
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.ALTERNATE
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun RateListBestRateMessageItemPreview() {
    RateListBestRateMessageItemView()
}
