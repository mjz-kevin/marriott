package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.tiles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardRedemptionStatusInfoItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsIntent

private const val CARD_NUMBER_CHUNK_SIZE = 4

@Composable
internal fun GiftCardRedemptionStatusTile(
    redemptionInfo: GiftCardRedemptionStatusInfoItem,
    processIntent: GiftCardDetailsIntent.() -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when {
            redemptionInfo.isLoading -> {
                GiftCardInfoSkeleton()
            }
            redemptionInfo.fullCardNumber.isNullOrBlank() && redemptionInfo.pin.isNullOrBlank() -> {
                PrimaryButton(label = stringResource(R.string.USE_GIFT_CARD)) {
                    processIntent(GiftCardDetailsIntent.OnRedeemGiftCardClick)
                }
            }
            redemptionInfo.fullCardNumber.isNullOrBlank().not() && redemptionInfo.pin.isNullOrBlank().not() -> {
                GiftCardInfoSection(
                    cardNumber = redemptionInfo.fullCardNumber,
                    pin = redemptionInfo.pin
                )
            }
        }
    }
}

@Composable
private fun GiftCardInfoSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = colors.baseBackground,
                shape = RoundedCornerShape(generalDimens.border_radius_card_default)
            )
            .padding(generalDimens.space_large),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
    ) {
        repeat(2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonLoaderText(size = SkeletonSize.MEDIUM, length = SkeletonLength.EIGHTH)
                SkeletonLoaderText(size = SkeletonSize.MEDIUM, length = SkeletonLength.HALF)
            }
        }
    }
}

@Composable
private fun GiftCardInfoSection(
    cardNumber: String,
    pin: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = colors.baseBackground,
                shape = RoundedCornerShape(generalDimens.border_radius_card_default)
            )
            .padding(generalDimens.space_large),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        CardNumberRow(cardNumber = cardNumber)
        PinRow(pin = pin)
        InlineRedemptionMessage()
    }
}

@Composable
private fun CardNumberRow(cardNumber: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_INPUT_CARD_NUMBER_HINT),
            type = Text.Type.BODY,
            textSize = Text.Size.MEDIUM,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(generalDimens.space_small)) {
            cardNumber.chunked(CARD_NUMBER_CHUNK_SIZE).forEach { chunk ->
                Text(
                    text = chunk,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                )
            }
        }
    }
}

@Composable
private fun PinRow(pin: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_INPUT_CARD_PIN_HINT),
            type = Text.Type.BODY,
            textSize = Text.Size.MEDIUM,
        )
        Text(
            text = pin,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
        )
    }
}

@Composable
private fun InlineRedemptionMessage() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = colors.contentBackground,
                shape = RoundedCornerShape(generalDimens.border_radius_xs)
            )
            .padding(generalDimens.space_large),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_demi_large),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_check_mark_10),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = colors.iconActionSuccess
        )
        Text(
            text = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_HRT_CARD_INFO_MESSAGE),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            modifier = Modifier.weight(1f)
        )
    }
}

@MrtPreview
@Composable
private fun Preview_RedemptionTile_WithCardInfo() {
    BonvoyTheme {
        GiftCardRedemptionStatusTile(
            redemptionInfo = GiftCardRedemptionStatusInfoItem(
                fullCardNumber = "1234123412341234",
                pin = "1234"
            ),
            processIntent = {},
            modifier = Modifier.padding(horizontal = generalDimens.app_margin)
        )
    }
}

@MrtPreview
@Composable
private fun Preview_RedemptionTile_WithRedeemButton() {
    BonvoyTheme {
        GiftCardRedemptionStatusTile(
            redemptionInfo = GiftCardRedemptionStatusInfoItem(
                fullCardNumber = null,
                pin = null
            ),
            processIntent = {},
            modifier = Modifier.padding(horizontal = generalDimens.app_margin)
        )
    }
}

@MrtPreview
@Composable
private fun Preview_RedemptionTile_Loading() {
    BonvoyTheme {
        GiftCardRedemptionStatusTile(
            redemptionInfo = GiftCardRedemptionStatusInfoItem(
                fullCardNumber = null,
                pin = null,
                isLoading = true
            ),
            processIntent = {},
            modifier = Modifier.padding(horizontal = generalDimens.app_margin)
        )
    }
}
