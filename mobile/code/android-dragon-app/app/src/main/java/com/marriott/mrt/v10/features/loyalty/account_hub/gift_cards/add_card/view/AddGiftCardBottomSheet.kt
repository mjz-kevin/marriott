package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ModalBottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.input.MOutlinedTextInputClear
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.utils.FourDigitsGroupTransformation
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model.AddGiftCardIntent

@Composable
internal fun AddGiftCardBottomSheet(
    isFailedAddingCard: Boolean,
    cardNumber: String,
    cardPin: String,
    cardNumberErrorMessage: String? = null,
    cardPinErrorMessage: String? = null,
    isSaveButtonLoading: Boolean = false,
    onCardNumberChange: (String) -> Unit,
    onPinChange: (String) -> Unit,
    processIntent: (AddGiftCardIntent) -> Unit,
    onDismiss: () -> Unit,
) {
    @OptIn(ExperimentalMaterial3Api::class)
    ModalBottomSheet(
        title = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_ADD_GIFT_CARDS),
        onDismiss = onDismiss,
        modifier = Modifier.systemBarsPadding()
    ) {
        AddGiftCardContent(
            isFailedAddingCard = isFailedAddingCard,
            cardNumber = cardNumber,
            cardPin = cardPin,
            cardNumberErrorMessage = cardNumberErrorMessage,
            cardPinErrorMessage = cardPinErrorMessage,
            isSaveButtonLoading = isSaveButtonLoading,
            onCardNumberChange = onCardNumberChange,
            onPinChange = onPinChange,
            processIntent = processIntent,
        )
    }
}

@Composable
private fun AddGiftCardContent(
    isFailedAddingCard: Boolean,
    cardNumber: String,
    cardPin: String,
    cardNumberErrorMessage: String? = null,
    cardPinErrorMessage: String? = null,
    isSaveButtonLoading: Boolean = false,
    onCardNumberChange: (String) -> Unit,
    onPinChange: (String) -> Unit,
    processIntent: (AddGiftCardIntent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(top = generalDimens.space_large),
        ) {
            if (isFailedAddingCard) {
                OutlinedErrorMessage()
                Spacer(Modifier.height(generalDimens.space_large))
            }

            MOutlinedTextInputClear(
                value = cardNumber,
                label = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_INPUT_CARD_NUMBER_HINT),
                isError = cardNumberErrorMessage != null,
                supportingText = cardNumberErrorMessage,
                onValueChange = onCardNumberChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = FourDigitsGroupTransformation()
            )
            Spacer(Modifier.height(generalDimens.space_large))
            MOutlinedTextInputClear(
                value = cardPin,
                isError = cardPinErrorMessage != null,
                supportingText = cardPinErrorMessage,
                label = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_INPUT_CARD_PIN_HINT),
                onValueChange = onPinChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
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
            PrimaryButton(
                label = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_ADD_CARD_CONFIRM_LABEL),
                isLoading = isSaveButtonLoading,
                modifier = Modifier
            ) {
                processIntent(AddGiftCardIntent.OnAddCardButtonClick)
            }
            Spacer(Modifier.height(generalDimens.space_large))
        }
    }
}

@Composable
private fun OutlinedErrorMessage() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
            .fillMaxWidth()
            .height(50.dp)
            .border(
                width = 1.dp,
                color = colors.errorText,
                shape = RoundedCornerShape(generalDimens.border_radius_card_default)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = generalDimens.space_large),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(generalDimens.space_large),
                painter = painterResource(R.drawable.ic_info),
                contentDescription = null,
                tint = colors.errorText
            )
            Text(
                text = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_FAILED_TO_ADD_CARD_MESSAGE),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@MrtPreview()
@Composable
private fun AddGiftCardBottomSheetPreview() {
    BonvoyTheme {
        Column {
            AddGiftCardContent(
                isFailedAddingCard = true,
                cardNumber = "",
                cardPin = "",
                cardNumberErrorMessage = "请提供礼品卡号码",
                cardPinErrorMessage = "请提供PIN码",
                onCardNumberChange = {},
                onPinChange = {},
                processIntent = {},
            )
            Spacer(Modifier.height(16.dp))
            AddGiftCardContent(
                isFailedAddingCard = true,
                cardNumber = "1111",
                cardPin = "22",
                cardNumberErrorMessage = "请输入有效礼品卡号码",
                cardPinErrorMessage = "请输入有效PIN码",
                onCardNumberChange = {},
                onPinChange = {},
                processIntent = {},
            )
            AddGiftCardContent(
                isFailedAddingCard = false,
                cardNumber = "1234 5532 3342 2343 3432",
                cardPin = "1234",
                onCardNumberChange = {},
                onPinChange = {},
                processIntent = {},
            )
            Spacer(Modifier.height(16.dp))
        }

    }
}
