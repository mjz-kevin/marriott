package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.isAvailable

private const val CARD_OFFSET_DP = 58

private const val CARD_VISIBLE_HEIGHT_DP = 72

private const val EXPANDED_ARROW_ROTATION = -90f
private const val COLLAPSED_ARROW_ROTATION = 90f
private const val ARROW_ROTATION_ANIMATION_DURATION_MS = 300

/**
 * Cascading gift card list UI
 * Cards are vertically stacked with 58dp offset between each card, creating a cascading effect
 * Card at index 0 is on top, subsequent cards are layered below
 *
 * Sorting rules:
 * AC1: Active cards (Active + ExpiringSoon)
 *   - With expiration date: ascending by date (earlier dates first)
 *   - Without expiration date: descending by add time (newer cards first)
 *
 * AC2: Unavailable cards
 *   - Locked → NoBalance → Expired → ReportedLost
 *   - Within each category, sorted by rules above
 *
 * @param giftCards List of gift cards to display in the stack
 * @param onGiftCardClick Callback invoked when a gift card is clicked, passing the selected card
 * @param isUnavailableCardsExpanded Whether the unavailable cards section is expanded (true) or collapsed (false).
 *                                   When false and available cards exist, only available cards are shown.
 *                                   When true or no available cards exist, all cards including unavailable ones are shown.
 * @param onClickUnavailableCardsVisibility Callback invoked when the expand/collapse toggle button is clicked
 */
@Composable
fun GiftCardStackList(
    giftCards: List<GiftCardItem>,
    onGiftCardClick: (GiftCardItem) -> Unit,
    isUnavailableCardsExpanded: Boolean = false,
    onClickUnavailableCardsVisibility: () -> Unit = {},
) {
    // Partition cards into available and unavailable (grouped by status)
    val cardGroupsPair by remember(giftCards) {
        derivedStateOf {
            val (available, unavailable) = giftCards.partition { it.isAvailable }
            available to partitionUnavailableCardsByStatus(unavailable)
        }
    }

    val totalCardCount = giftCards.size
    val availableCardCount = cardGroupsPair.first.size
    val unavailableCardCount = cardGroupsPair.second.size

    // Determine if unavailable cards section should be expanded:
    // - When no available cards exist: always expand to show unavailable cards
    // - When available cards exist: expand based on user toggle
    val isUnavailableSectionVisible = availableCardCount == 0 || isUnavailableCardsExpanded
    val maxOffsetIndex = if (isUnavailableSectionVisible) totalCardCount - 1 else availableCardCount - 1
    // Check if unavailable cards should be rendered
    val shouldRenderUnavailableCards = unavailableCardCount != 0 && isUnavailableSectionVisible
    Column(
        modifier = Modifier
            .background(color = colors.contentBackground)
            .fillMaxWidth()
            .padding(
                top = generalDimens.space_large,
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            cardGroupsPair.first.forEachIndexed { index, giftCard ->
                StackedGiftCard(
                    offsetIndex = index,
                    onGiftCardClick = onGiftCardClick,
                    giftCard = giftCard,
                    maxOffsetIndex = maxOffsetIndex
                )
            }

            if (shouldRenderUnavailableCards) {
                cardGroupsPair.second.forEachIndexed { index, giftCard ->
                    StackedGiftCard(
                        offsetIndex = availableCardCount + index,
                        onGiftCardClick = onGiftCardClick,
                        giftCard = giftCard,
                        maxOffsetIndex = maxOffsetIndex
                    )
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(
                modifier = if (shouldRenderUnavailableCards) {
                    Modifier.height(((totalCardCount - 1) * CARD_OFFSET_DP).dp)
                } else {
                    Modifier.height(((availableCardCount - 1) * CARD_OFFSET_DP).dp)
                }
            )
            if (availableCardCount != 0 && unavailableCardCount != 0) {
                ClickUnavailableCardsVisibilityButton(
                    modifier = Modifier.padding(top = generalDimens.space_large),
                    isExpanded = isUnavailableCardsExpanded,
                    onClickUnavailableCardsVisibility = onClickUnavailableCardsVisibility
                )
            }
        }
    }
}

/**
 * Partition unavailable cards by status order:
 * Locked → NoBalance → Expired → ReportedLost
 */
private fun partitionUnavailableCardsByStatus(cards: List<GiftCardItem>): List<GiftCardItem> {
    val lockedCards = mutableListOf<GiftCardItem>()
    val noBalanceCards = mutableListOf<GiftCardItem>()
    val expiredCards = mutableListOf<GiftCardItem>()
    val reportedLostCards = mutableListOf<GiftCardItem>()
    for (item in cards) {
        when (item.status) {
            GiftCardItemStatus.Locked -> lockedCards.add(item)
            GiftCardItemStatus.NoBalance -> noBalanceCards.add(item)
            GiftCardItemStatus.Expired -> expiredCards.add(item)
            GiftCardItemStatus.ReportedLost -> reportedLostCards.add(item)
            else -> {}
        }
    }
    return lockedCards + noBalanceCards + expiredCards + reportedLostCards
}

@Composable
private fun StackedGiftCard(
    offsetIndex: Int, // availableCardCount + index
    giftCard: GiftCardItem,
    onGiftCardClick: (GiftCardItem) -> Unit,
    maxOffsetIndex: Int
) {
    if (maxOffsetIndex != offsetIndex) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (offsetIndex * CARD_OFFSET_DP).dp)
                .drawWithContent {
                    clipRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = CARD_VISIBLE_HEIGHT_DP.dp.toPx()
                    ) {
                        this@drawWithContent.drawContent()
                    }
                }
                .clickable { onGiftCardClick(giftCard) },
            contentAlignment = Alignment.TopCenter
        ) {
            StackGiftCardView(
                item = giftCard,
                modifier = Modifier
                    .fillMaxWidth(),
                onClick = { onGiftCardClick(giftCard) }
            )
        }
    } else {
        StackGiftCardView(
            item = giftCard,
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (maxOffsetIndex * CARD_OFFSET_DP).dp),
            onClick = { onGiftCardClick(giftCard) }
        )
    }
}

@Composable
private fun ClickUnavailableCardsVisibilityButton(
    isExpanded: Boolean,
    onClickUnavailableCardsVisibility: () -> Unit,
    modifier: Modifier,
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) EXPANDED_ARROW_ROTATION else COLLAPSED_ARROW_ROTATION,
        animationSpec = tween(durationMillis = ARROW_ROTATION_ANIMATION_DURATION_MS),
        label = "arrowRotation"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .wrapContentWidth()
            .clickable(
                indication = null,
                interactionSource = interactionSource,
                onClick = onClickUnavailableCardsVisibility
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(
                if (isExpanded) {
                    R.string.GIFT_CARD_HIDE_UNAVAILABLE
                } else {
                    R.string.GIFT_CARD_SHOW_UNAVAILABLE
                }
            ),
            type = Text.Type.BUTTON,
            textSize = Text.Size.SMALL, // 13sp
            colorType = Text.ColorType.DEFAULT,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.width(generalDimens.space_small))
        Icon(
            modifier = Modifier.graphicsLayer {
                rotationZ = rotationAngle
            },
            painter = painterResource(R.drawable.ic_arrow_right_10),
            contentDescription = null,
            tint = colors.iconDefault
        )
    }
}
