package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.GiftCardView

@Composable
internal fun AddedGiftCardResultBottomSheet(
    giftCardAmount: String,
    giftCardCurrency: String,
    giftCardExpiry: String,
    onConfirmButtonClick: () -> Unit
) {
    BottomSheet {
        AddedGiftCardResultContent(
            giftCardAmount = giftCardAmount,
            giftCardCurrency = giftCardCurrency,
            giftCardExpiry = giftCardExpiry,
            onConfirmButtonClick = onConfirmButtonClick
        )
    }
}

@Composable
private fun AddedGiftCardResultContent(
    giftCardAmount: String,
    giftCardCurrency: String,
    giftCardExpiry: String,
    onConfirmButtonClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(top = generalDimens.space_large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GiftCardView(
                item = GiftCardItem(
                    cardKey = null,
                    status = GiftCardItemStatus.Available,
                    balance = giftCardAmount,
                    currency = giftCardCurrency,
                    expirationDate = giftCardExpiry,
                    serialNumber = "200000001"
                ),
                showStatusTag = false,
                showPromotionalTag = true
            )

            Spacer(Modifier.height(generalDimens.space_demi_xlarge))

            Text(
                text = stringResource(R.string.ADD_GIFT_CARD_SUCCESS_HEADER_TITLE),
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(generalDimens.space_medium))
            Text(
                text = stringResource(R.string.ADD_GIFT_CARD_SUCCESS_HEADER_LABEL),
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(generalDimens.space_demi_xlarge))
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_demi_large),
                color = colors.divider
            )
            Spacer(Modifier.height(generalDimens.space_demi_xlarge))

            GroupedDetails(
                title = R.string.ADD_GIFT_CARD_SUCCESS_REDEEM_BODY_TITLE,
                label = R.string.ADD_GIFT_CARD_SUCCESS_REDEEM_BODY_LABEL,
                iconRes = R.drawable.ic_homes_and_villas_10
            )
            Spacer(Modifier.height(generalDimens.space_demi_xlarge))
            GroupedDetails(
                title = R.string.ADD_GIFT_CARD_SUCCESS_SHOW_CARD_BODY_TITLE,
                label = R.string.ADD_GIFT_CARD_SUCCESS_SHOW_CARD_BODY_LABEL,
                iconRes = R.drawable.ic_ambassador_10
            )
            Spacer(Modifier.height(generalDimens.space_demi_xlarge))
            Text(
                text = stringResource(R.string.ADD_GIFT_CARD_SUCCESS_FOOTER_INFO_LABEL),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(generalDimens.space_demi_xlarge))
        HorizontalDivider(color = colors.divider)
        Spacer(Modifier.height(generalDimens.space_large))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
        ) {
            PrimaryButton(label = stringResource(R.string.ADD_GIFT_CARD_SUCCESS_FOOTER_BUTTON_LABEL)) {
                onConfirmButtonClick()
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun GroupedDetails(
    @StringRes title: Int,
    @StringRes label: Int,
    @DrawableRes iconRes: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            modifier = Modifier
                .clip(RoundedCornerShape(generalDimens.border_radius_m))
                .size(generalDimens.space_demi_xxlarge)
                .background(color = colors.baseBackground)
                .padding(12.dp),
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = colors.iconDefault
        )
        Spacer(Modifier.width(generalDimens.space_large))
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(title),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(generalDimens.space_small))
            Text(
                text = stringResource(label),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@MrtPreview()
@Composable
private fun AddedGiftCardResultContentPreview() {
    BonvoyTheme {
        AddedGiftCardResultContent(
            giftCardAmount = "100.00",
            giftCardCurrency = "USD",
            giftCardExpiry = "2026年6月10日",
            onConfirmButtonClick = {}
        )
    }
}

@MrtPreview()
@Composable
private fun AddedGiftCardResultEmptyExpiryContentPreview() {
    BonvoyTheme {
        AddedGiftCardResultContent(
            giftCardAmount = "100.00",
            giftCardCurrency = "USD",
            giftCardExpiry = "",
            onConfirmButtonClick = {}
        )
    }
}
