package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items.PaymentInformationSkeletonItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items.PaymentInformationTileItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationIntentLambda
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationState

internal class PaymentInformationUi : BaseComposeUI<PaymentInformationState, PaymentInformationIntent>() {

    @Composable
    override fun BuildUI(
        state: PaymentInformationState,
        processIntent: PaymentInformationIntentLambda,
    ) {
        CollapsibleHeaderLayout(
            title = stringResource(id = R.string.PROFILE_HEADER_CREDIT_CARDS),
            onLeftIconClicked = { processIntent(PaymentInformationIntent.OnBackClick) },
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(colors.contentBackground),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        top = generalDimens.space_large,
                        bottom = generalDimens.space_medium,
                        start = generalDimens.space_xlarge,
                        end = generalDimens.space_xlarge,
                    ),
                    verticalArrangement = Arrangement.spacedBy(generalDimens.space_large),
                ) {
                    if (state.isMaxNumReached) {
                        item(contentType = R.string.SAVE_CARD_MAX) {
                            Text(
                                modifier = Modifier.padding(bottom = generalDimens.space_xlarge),
                                text = stringResource(id = R.string.SAVE_CARD_MAX),
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                            )
                            HorizontalDivider(color = colors.divider)
                        }
                    }

                    itemsIndexed(
                        items = state.listItems,
                        key = { index, item -> item.key(index) },
                        contentType = { _, item -> item.contentType }
                    ) { index, item ->
                        item.Content(processIntent = processIntent)

                        if (index != state.listItems.lastIndex) {
                            HorizontalDivider(color = colors.divider)
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .padding(horizontal = generalDimens.space_xlarge),
                    color = colors.divider,
                )

                PrimaryButton(
                    modifier = Modifier
                        .padding(bottom = generalDimens.space_demi_xlarge)
                        .padding(horizontal = generalDimens.space_xlarge)
                        .testTag("addCreditCardButton"),
                    enabled = !state.isMaxNumReached,
                    label = stringResource(id = R.string.ADD_A_CREDIT_CARD),
                    onClick = { processIntent(PaymentInformationIntent.OnAddCardClick) },
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun PaymentInformationUiSkeletonPreview() {
    BonvoyTheme {
        PaymentInformationUi().BuildUI(
            state = PaymentInformationState(
                listItems = listOf(
                    PaymentInformationSkeletonItem(),
                    PaymentInformationSkeletonItem(),
                    PaymentInformationSkeletonItem(hideDivider = true),
                ),
            ),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInformationUiLoadedPreview() {
    BonvoyTheme {
        PaymentInformationUi().BuildUI(
            state = PaymentInformationState(
                isMaxNumReached = true,
                listItems = listOf(
                    PaymentInformationTileItem(
                        id = "0",
                        typeIconResId = R.drawable.ic_card_art_visa_10,
                        cardType = "Visa",
                        cardNumber = "•••• 1234",
                        cardLabel = "Personal",
                        isPreferred = true,
                        expireDate = "12/26",
                    ),
                    PaymentInformationTileItem(
                        id = "1",
                        typeIconResId = R.drawable.ic_card_art_american_express_10,
                        cardType = "American Express",
                        cardNumber = "•••• 5678",
                        cardLabel = null,
                        isExpired = true,
                    ),
                ),
            ),
            processIntent = {},
        )
    }
}
