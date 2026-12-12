package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.GiftCardView

/** ------------- Gift Card Fulfillment Nudge View ------------- */
@Composable
internal fun GiftCardFulfillmentBottomSheet(
    giftCardAmount: String,
    giftCardCurrency: String,
    giftCardExpiry: String,
    receivedFrom: String,
    receivedGiftCardMessage: String,
    onConfirmButtonClick: () -> Unit
) {
    BottomSheet {
        GiftCardFulfillmentContent(
            giftCardAmount = giftCardAmount,
            giftCardCurrency = giftCardCurrency,
            giftCardExpiry = giftCardExpiry,
            receivedFrom = receivedFrom,
            receivedGiftCardMessage = receivedGiftCardMessage,
            onConfirmButtonClick = onConfirmButtonClick
        )
    }
}

@Composable
private fun GiftCardFulfillmentContent(
    giftCardAmount: String,
    giftCardCurrency: String,
    giftCardExpiry: String,
    receivedFrom: String,
    receivedGiftCardMessage: String,
    onConfirmButtonClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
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
                    expirationDate = giftCardExpiry.nullIfEmpty(),
                    serialNumber = "200000001"
                ),
                showStatusTag = false,
                showPromotionalTag = true
            )

            Spacer(Modifier.height(generalDimens.space_demi_xlarge))

            Text(
                text = stringResource(R.string.GIFT_CARD_NUDGE_NEW_CARD_TITLE),
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(generalDimens.space_medium))
            Text(
                text = stringResource(R.string.GIFT_CARD_NUDGE_NEW_CARD_FROM_SUBTITLE, receivedFrom),
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(generalDimens.space_demi_xlarge))
            FulfillmentDetails(
                giftCardMessage = receivedGiftCardMessage,
                giftCardCurrency = giftCardCurrency,
                giftCardAmount = giftCardAmount,
                giftCardExpiry = giftCardExpiry,
            )
            Spacer(Modifier.height(generalDimens.space_demi_xlarge))
        }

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
private fun FulfillmentDetails(
    giftCardMessage: String,
    giftCardCurrency: String,
    giftCardAmount: String,
    giftCardExpiry: String,
) {
    val amountDetailInfo = buildString {
        append(giftCardAmount)
        append(" ")
        append(giftCardCurrency)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(generalDimens.border_radius_lg))
            .background(color = colors.baseBackground)
            .padding(generalDimens.space_large)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(generalDimens.border_radius_lg))
                .background(color = colors.contentBackground)
                .padding(generalDimens.space_large)
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = giftCardMessage,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(generalDimens.space_large))
        DetailedRowItem(
            label = stringResource(R.string.GIFT_CARD_NUDGE_NEW_CARD_AMOUNT_LABEL),
            info = amountDetailInfo
        )
        if (giftCardExpiry.isNotEmpty()) {
            Spacer(Modifier.height(generalDimens.space_large))
            DetailedRowItem(
                label = stringResource(R.string.GIFT_CARD_NUDGE_NEW_CARD_EXPIRY_LABEL),
                info = giftCardExpiry
            )
        }
    }
}

@Composable
private fun DetailedRowItem(label: String, info: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = info,
            type = Text.Type.LABEL,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.CUSTOM(colors.defaultText),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@MrtPreview()
@Composable
private fun GiftCardFulfillmentBottomSheetPreview() {
    BonvoyTheme {
        GiftCardFulfillmentBottomSheet(
            giftCardAmount = "$100.00",
            giftCardCurrency = "USD",
            giftCardExpiry = "2026年6月10日",
            receivedFrom = "发件人姓名",
            receivedGiftCardMessage = "作为万豪旅享家计划的新会员，特为您准备了一份特别礼物",
            onConfirmButtonClick = {}
        )
    }
}

@MrtPreview()
@Composable
private fun GiftCardFulfillmentBottomSheetLongTextPreview() {
    BonvoyTheme {
        GiftCardFulfillmentBottomSheet(
            giftCardAmount = "$100.00",
            giftCardCurrency = "USD",
            giftCardExpiry = "2026年6月10日",
            receivedFrom = "发件人姓名发件人姓名发件人姓名发件人姓名发件人姓名发件人姓名发件人姓名",
            receivedGiftCardMessage = "作为万豪旅享家计划的新会员，特为您准备了一份特别礼物。作为万豪旅享家计划的新会员，特为您准备了一份特别礼物" +
                "作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为" +
                "万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅" +
                "享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员作为万豪旅享家计划的新会员",
            onConfirmButtonClick = {}
        )
    }
}

@MrtPreview()
@Composable
private fun GiftCardFulfillmentBottomSheetEmptyExpiryPreview() {
    BonvoyTheme {
        GiftCardFulfillmentBottomSheet(
            giftCardAmount = "$100.00",
            giftCardCurrency = "USD",
            giftCardExpiry = "",
            receivedFrom = "发件人姓名发件人姓名发件人姓名发件人姓名",
            receivedGiftCardMessage = "为您准备了一份特别礼物",
            onConfirmButtonClick = {}
        )
    }
}
