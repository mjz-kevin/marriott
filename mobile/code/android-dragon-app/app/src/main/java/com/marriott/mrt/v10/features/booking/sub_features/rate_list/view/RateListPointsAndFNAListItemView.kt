package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val INFO_ICON_TXT = " ⓘ"

@Composable
fun RateListPointsAndFNAItemView(
    pointMessage: String,
    rewardMessage: String?,
    headerVisible: Boolean,
    modifier: Modifier = Modifier,
    onRewardToolTipClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
            .applyIf(headerVisible) {
                padding(top = generalDimens.space_demi_xlarge)
            }
    ) {
        if (headerVisible) {
            Text(
                text = stringResource(R.string.POINTS_AND_MORE_LABEL),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                colorType = Text.ColorType.DEFAULT
            )
        }

        // Points message
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_ico_star_filled_10),
                contentDescription = null,
                tint = colors.iconBasic,
                modifier = Modifier
                    .padding(end = generalDimens.space_medium)
                    .size(generalDimens.space_large)
            )
            Text(
                text = pointMessage,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                colorType = Text.ColorType.DEFAULT
            )
        }
        rewardMessage?.let {
            Spacer(modifier = Modifier.height(generalDimens.space_small))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(
                    Modifier
                        .padding(end = generalDimens.space_medium)
                        .width(generalDimens.space_large)
                )
                Text(
                    text = rewardMessage + INFO_ICON_TXT,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.DEFAULT,
                    modifier = Modifier
                        .clickable(onClick = onRewardToolTipClick)
                        .padding(end = generalDimens.space_small)
                )
            }
        }

        // if header is visible, we have the Points Rate tile, and the spacer will be smaller
        Spacer(modifier = Modifier.height(if (headerVisible) generalDimens.space_small else generalDimens.space_medium))
    }
}

@MrtPreview
@Composable
private fun RateListPointsAndFNAItemPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxWidth()) {
            RateListPointsAndFNAItemView(
                pointMessage = "您的奖励：xxx积分",
                rewardMessage = "1晚免费住宿奖励",
                headerVisible = true,
                onRewardToolTipClick = {}
            )
            HorizontalDivider()
            RateListPointsAndFNAItemView(
                pointMessage = "您的奖励：xxx积分",
                rewardMessage = null,
                headerVisible = true,
                onRewardToolTipClick = {}
            )
            HorizontalDivider()
            RateListPointsAndFNAItemView(
                pointMessage = "您的奖励：xxx积分",
                rewardMessage = null,
                headerVisible = false,
                onRewardToolTipClick = {}
            )
        }
    }
}
