package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.tiles

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticButtonDimens.size_button_small_icon
import com.marriott.mrt.bonvoy_components.theme.StaticGeneralDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardStatusInfoItem

@Composable
fun GiftCardInfoTile(statusInfo: GiftCardStatusInfoItem) {
    val borderColor = colors.messageBorderWarning

    Row(
        modifier = Modifier
            .background(color = colors.contentBackground)
            .fillMaxWidth()
            .padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                top = generalDimens.space_large,
                bottom = generalDimens.space_medium
            )
            .border(
                width = StaticGeneralDimens.border_width_thin,
                color = borderColor,
                shape = RoundedCornerShape(generalDimens.space_large)
            )
            .background(
                color = colors.contentBackground,
                shape = RoundedCornerShape(generalDimens.space_large)
            )
            .padding(generalDimens.space_large),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_demi_large)
    ) {
        Icon(
            painter = painterResource(statusInfo.iconResId),
            contentDescription = null,
            modifier = Modifier.size(size_button_small_icon).align(Alignment.Top),
            tint = colors.iconActionAlt
        )

        Text(
            text = stringResource(statusInfo.messageResId),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier.weight(1f).align(Alignment.Top)
        )
    }
}

@MrtPreview
@Composable
private fun GiftCardInfoTilePreview() {
    BonvoyTheme {
        GiftCardInfoTile(
            statusInfo = GiftCardStatusInfoItem(
                iconResId = R.drawable.alert_icon,
                messageResId = R.string.GIFT_CARD_LOCKED_WARNING_MESSAGE,
            )
        )
    }
}

@MrtPreview
@Composable
private fun GiftCardInfoTileReportedLostPreview() {
    BonvoyTheme {
        GiftCardInfoTile(
            statusInfo = GiftCardStatusInfoItem(
                iconResId = R.drawable.alert_icon,
                messageResId = R.string.GIFT_CARD_REPORTED_LOST_INFO_MESSAGE,
            )
        )
    }
}
