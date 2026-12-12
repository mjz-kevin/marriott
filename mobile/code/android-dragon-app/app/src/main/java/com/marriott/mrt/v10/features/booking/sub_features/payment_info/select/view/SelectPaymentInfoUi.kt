package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.CardActionTileItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.PaymentInfoTileItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.PaymentInfoTileSkeletonItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntentLambda
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoState

internal class SelectPaymentInfoUi(
    private val onBottomBarHeightChanged: (Dp) -> Unit = {},
) : BaseComposeUI<SelectPaymentInfoState, SelectPaymentInfoIntent>() {

    @Composable
    override fun BuildUI(
        state: SelectPaymentInfoState,
        processIntent: SelectPaymentInfoIntentLambda,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.contentBackground,
            bottomBar = {
                SelectPaymentInfoSaveButton(
                    processIntent = processIntent,
                    onBottomBarHeightChanged = onBottomBarHeightChanged,
                )
            },
        ) { innerPadding ->
            CollapsibleHeaderLayout(
                title = stringResource(id = R.string.MANAGE_PAYMENT_HEADER_TITLE),
                onLeftIconClicked = { processIntent(SelectPaymentInfoIntent.OnBackClick) },
            ) {
                SelectPaymentInfoContentList(
                    state = state,
                    processIntent = processIntent,
                    bottomPadding = innerPadding.calculateBottomPadding(),
                )
            }
        }
    }

    @Composable
    private fun SelectPaymentInfoContentList(
        state: SelectPaymentInfoState,
        processIntent: SelectPaymentInfoIntentLambda,
        bottomPadding: Dp,
    ) {
        val scrollState = rememberLazyListState()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.contentBackground),
            state = scrollState,
            contentPadding = PaddingValues(bottom = bottomPadding),
        ) {
            itemsIndexed(
                items = state.listItems,
                key = { index, item -> item.key(index) },
                contentType = { _, item -> item.contentType }
            ) { _, item ->
                if (item is PaymentInfoTileItem) {
                    item.isSelected = state.selectedPaymentMethodId == item.id
                }

                item.Content(processIntent = processIntent)
            }
        }

        if (state.scrollToTop) {
            LaunchedEffect(Unit) {
                scrollState.animateScrollToItem(0)
                processIntent(SelectPaymentInfoIntent.ScrollToTopComplete)
            }
        }
    }

    @Composable
    private fun SelectPaymentInfoSaveButton(
        processIntent: SelectPaymentInfoIntentLambda,
        onBottomBarHeightChanged: (Dp) -> Unit,
    ) {
        val density = LocalDensity.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.contentBackground)
                .onGloballyPositioned { coordinates ->
                    onBottomBarHeightChanged(with(density) { coordinates.size.height.toDp() })
                },
        ) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )
            PrimaryButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = generalDimens.space_xlarge,
                        vertical = generalDimens.space_demi_xlarge,
                    ),
                label = stringResource(R.string.EDIT_PROFILE_SAVE_BUTTON_TITLE),
                onClick = { processIntent(SelectPaymentInfoIntent.OnSaveClick) },
            )
        }
    }
}

@MrtPreview
@Composable
private fun SelectPaymentInfoUiSkeletonPreview() {
    BonvoyTheme {
        SelectPaymentInfoUi()
            .BuildUI(
                state = SelectPaymentInfoState(
                    listItems = listOf(
                        PaymentInfoTileSkeletonItem(),
                        PaymentInfoTileSkeletonItem(hideDivider = true),
                        CardActionTileItem(),
                    ),
                ),
                processIntent = {},
            )
    }
}

@MrtPreview
@Composable
private fun SelectPaymentInfoUiLoadedPreview() {
    BonvoyTheme {
        SelectPaymentInfoUi()
            .BuildUI(
                state = SelectPaymentInfoState(
                    selectedPaymentMethodId = "0",
                    listItems = listOf(
                        PaymentInfoTileItem(
                            id = "0",
                            typeIconResId = R.drawable.ic_card_art_visa_10,
                            cardType = "Visa",
                            cardNumber = "•••• 1234",
                            cardLabel = "Personal",
                            hideDivider = false,
                        ),
                        PaymentInfoTileItem(
                            id = "1",
                            typeIconResId = R.drawable.ic_card_art_american_express_10,
                            cardType = "American Express",
                            cardNumber = "•••• 5678",
                            cardLabel = null,
                            isExpired = true,
                            hideDivider = false,
                        ),
                        PaymentInfoTileItem(
                            id = "2",
                            typeIconResId = R.drawable.ic_card_art_mastercard_10,
                            cardType = "Mastercard",
                            cardNumber = "•••• 9012",
                            cardLabel = "Work",
                            isAcceptedAtProperty = false,
                            hideDivider = true,
                        ),
                        CardActionTileItem(),
                    ),
                ),
                processIntent = {},
            )
    }
}
