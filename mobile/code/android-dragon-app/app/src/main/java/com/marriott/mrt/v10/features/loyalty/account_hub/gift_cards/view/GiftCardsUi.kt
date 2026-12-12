package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsFAQHeader
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsFAQsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsPurchaseGiftCard
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model.GiftCardsIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model.GiftCardsState

internal object GiftCardsUi : BaseComposeUI<GiftCardsState, GiftCardsIntent>() {
    @Composable
    override fun BuildUI(
        state: GiftCardsState,
        processIntent: (GiftCardsIntent) -> Unit,
    ) {
        Column(
            modifier = Modifier
                .background(color = colors.contentBackground)
                .statusBarsPadding()
                .fillMaxSize(),
        ) {
            Toolbar(hasEmailSetup = state.hasEmailSetup, processIntent = processIntent)

            // Loading skeleton
            if (state.isLoading) {
                GiftCardsSkeleton()
                return
            }

            // Retry case
            if (state.apiError != null) {
                GiftCardsApiErrorTileView(
                    item = state.apiError,
                    onRetry = {
                        processIntent(GiftCardsIntent.OnRetryButtonClick)
                    }
                )
                return
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = colors.baseBackground),
            ) {
                // Gift cards list or empty state
                item(contentType = "gift_cards") {
                    when {
                        !state.hasEmailSetup -> {
                            GiftCardsRequireEmailView { processIntent(GiftCardsIntent.OnSetupEmailClick) }
                        }

                        state.giftCards.isEmpty() -> {
                            GiftCardsEmptyTileView(processIntent = processIntent)
                        }

                        else -> {
                            GiftCardStackList(
                                giftCards = state.giftCards,
                                onGiftCardClick = { giftCard ->
                                    processIntent(GiftCardsIntent.OnGiftCardClick(giftCard.serialNumber.orEmpty()))
                                },
                                isUnavailableCardsExpanded = state.isUnavailableCardsExpanded,
                                onClickUnavailableCardsVisibility = {
                                    processIntent(GiftCardsIntent.OnToggleUnavailableCards)
                                }
                            )
                        }
                    }
                }

                // Purchase Gift Card Section
                state.purchaseGiftCard?.let { purchaseGiftCard ->
                    item(contentType = "purchase_gift_card") {
                        GiftCardsPurchaseGiftCardTileView(
                            item = purchaseGiftCard,
                            processIntent = processIntent
                        )
                    }
                }

                // FAQ Section — fills remaining space at bottom
                state.fAQHeader?.let { fAQHeader ->
                    item(contentType = "faq") {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                        ) {
                            HorizontalDivider(
                                thickness = generalDimens.space_medium,
                                color = colors.baseBackground,
                            )

                            GiftCardsFAQHeaderView(
                                item = fAQHeader,
                                processIntent = processIntent
                            )

                            state.faqs.forEach { item ->
                                GiftCardsFAQsTileView(item = item, processIntent = processIntent)
                            }

                            HorizontalDivider(
                                thickness = generalDimens.space_medium,
                                color = colors.baseBackground,
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun Toolbar(
        hasEmailSetup: Boolean,
        processIntent: (GiftCardsIntent) -> Unit,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = generalDimens.space_xlarge)
        ) {
            Icon(
                modifier = Modifier
                    .clickable {
                        processIntent(GiftCardsIntent.OnNavigateBackClick)
                    }
                    .wrapContentSize()
                    .align(Alignment.CenterStart),
                painter = painterResource(R.drawable.ic_arrow_back_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )

            Text(
                modifier = Modifier.align(Alignment.Center),
                text = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_TITLE),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
            )

            Icon(
                modifier = Modifier
                    .clickable {
                        if (hasEmailSetup) {
                            processIntent(GiftCardsIntent.OnAddGiftCardClick(isIcon = true))
                        } else {
                            processIntent(GiftCardsIntent.OnSetupEmailClick)
                        }
                    }
                    .wrapContentSize()
                    .align(Alignment.CenterEnd),
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardsPreview() {
    BonvoyTheme {
        GiftCardsUi.BuildUI(GiftCardsState(hasEmailSetup = false)) { }
    }
}

@MrtPreview
@Composable
private fun GiftCardsEmptyPreview() {
    BonvoyTheme {
        GiftCardsUi.BuildUI(GiftCardsState()) { }
    }
}

@MrtPreview
@Composable
private fun GiftCardsOnlyAvailablePreview() {
    BonvoyTheme {
        GiftCardsUi.BuildUI(
            GiftCardsState(
                giftCards = listOf(
                    GiftCardItem(
                        cardKey = "603628259778580",
                        status = GiftCardItemStatus.Available,
                        balance = "$100.00",
                        currency = "USD",
                        expirationDate = "Dec 31, 2026",
                        serialNumber = "200000001"
                    ),
                    GiftCardItem(
                        cardKey = "603628259778581",
                        status = GiftCardItemStatus.ExpiringSoon,
                        balance = "$50.00",
                        currency = "USD",
                        expirationDate = "Mar 15, 2025",
                        serialNumber = "200000001"
                    )
                ),
                purchaseGiftCard = GiftCardsPurchaseGiftCard(
                    title = "Purchase Gift Cards",
                    subTitle = "Share the joy of giving"
                ),
                fAQHeader = GiftCardsFAQHeader(label = "常见问题"),
                faqs = listOf(
                    GiftCardsFAQsTileItem(
                        question = "How do I check my gift card balance?",
                        answer = "You can check your gift card balance by tapping on the card to view its details page."
                    ),
                    GiftCardsFAQsTileItem(
                        question = "Can I reload my gift card?",
                        answer = "Currently, gift cards cannot be reloaded. Please purchase a new gift card to add more funds."
                    ),
                    GiftCardsFAQsTileItem(
                        question = "What happens if my gift card expires?",
                        answer = "Expired gift cards can no longer be used for payments. Please use the balance before the expiration date."
                    )
                ),
                hasEmailSetup = true
            )
        ) { }
    }
}

@MrtPreview
@Composable
private fun GiftCardsOnlyUnavailablePreview() {
    BonvoyTheme {
        GiftCardsUi.BuildUI(
            GiftCardsState(
                giftCards = listOf(
                    GiftCardItem(
                        cardKey = "603628259778582",
                        status = GiftCardItemStatus.Locked,
                        balance = "$200.00",
                        currency = "USD",
                        expirationDate = "Dec 31, 2026",
                        serialNumber = "200000001"
                    ),
                    GiftCardItem(
                        cardKey = "603628259778583",
                        status = GiftCardItemStatus.NoBalance,
                        balance = "$0.00",
                        currency = "USD",
                        expirationDate = "Dec 31, 2026",
                        serialNumber = "200000001"
                    ),
                    GiftCardItem(
                        cardKey = "603628259778584",
                        status = GiftCardItemStatus.Expired,
                        balance = "$75.00",
                        currency = "USD",
                        expirationDate = "Jan 01, 2025",
                        serialNumber = "200000001"
                    ),
                    GiftCardItem(
                        cardKey = "603628259778585",
                        status = GiftCardItemStatus.ReportedLost,
                        balance = "$150.00",
                        currency = "USD",
                        expirationDate = "Dec 31, 2026",
                        serialNumber = "200000001"
                    )
                ),
                isUnavailableCardsExpanded = true,
                purchaseGiftCard = GiftCardsPurchaseGiftCard(
                    title = "Purchase Gift Cards",
                    subTitle = "Share the joy of giving"
                ),
                fAQHeader = GiftCardsFAQHeader(label = "常见问题"),
                faqs = listOf(
                    GiftCardsFAQsTileItem(
                        question = "How do I check my gift card balance?",
                        answer = "You can check your gift card balance by tapping on the card to view its details page."
                    ),
                    GiftCardsFAQsTileItem(
                        question = "Can I reload my gift card?",
                        answer = "Currently, gift cards cannot be reloaded. Please purchase a new gift card to add more funds."
                    ),
                    GiftCardsFAQsTileItem(
                        question = "What happens if my gift card expires?",
                        answer = "Expired gift cards can no longer be used for payments. Please use the balance before the expiration date."
                    )
                ),
                hasEmailSetup = true
            )
        ) { }
    }
}

@MrtPreview
@Composable
private fun GiftCardsBothAvailableAndUnavailablePreview() {
    BonvoyTheme {
        GiftCardsUi.BuildUI(
            GiftCardsState(
                giftCards = listOf(
                    GiftCardItem(
                        cardKey = "603628259778580",
                        status = GiftCardItemStatus.Available,
                        balance = "$100.00",
                        currency = "USD",
                        expirationDate = "Dec 31, 2026",
                        serialNumber = "200000001"
                    ),
                    GiftCardItem(
                        cardKey = "603628259778581",
                        status = GiftCardItemStatus.ExpiringSoon,
                        balance = "$50.00",
                        currency = "USD",
                        expirationDate = "Mar 15, 2025",
                        serialNumber = "200000001"
                    ),
                    GiftCardItem(
                        cardKey = "603628259778582",
                        status = GiftCardItemStatus.Locked,
                        balance = "$200.00",
                        currency = "USD",
                        expirationDate = "Dec 31, 2026",
                        serialNumber = "200000001"
                    ),
                    GiftCardItem(
                        cardKey = "603628259778583",
                        status = GiftCardItemStatus.Expired,
                        balance = "$75.00",
                        currency = "USD",
                        expirationDate = "Jan 01, 2025",
                        serialNumber = "200000001"
                    )
                ),
                isUnavailableCardsExpanded = true,
                purchaseGiftCard = GiftCardsPurchaseGiftCard(
                    title = "Purchase Gift Cards",
                    subTitle = "Share the joy of giving"
                ),
                fAQHeader = GiftCardsFAQHeader(label = "常见问题"),
                faqs = listOf(
                    GiftCardsFAQsTileItem(
                        question = "How do I check my gift card balance?",
                        answer = "You can check your gift card balance by tapping on the card to view its details page.",
                    ),
                    GiftCardsFAQsTileItem(
                        question = "Can I reload my gift card?",
                        answer = "Currently, gift cards cannot be reloaded. Please purchase a new gift card to add more funds."
                    ),
                    GiftCardsFAQsTileItem(
                        question = "What happens if my gift card expires?",
                        answer = "Expired gift cards can no longer be used for payments. Please use the balance before the expiration date."
                    )
                ),
                hasEmailSetup = true
            )
        ) { }
    }
}
