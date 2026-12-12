package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.clickableIfNotNull
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.text.MBadge
import com.marriott.mrt.bonvoy_components.text.mBadgeBorderColorDefault
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBrandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.brand.BrandColorOverrides
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view.CARD_RATIO

@Composable
fun GiftCardView(
    item: GiftCardItem,
    modifier: Modifier = Modifier,
    showStatusTag: Boolean = true,
    showPromotionalTag: Boolean = false,
    isHorizontalBalance: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val bgShape = RoundedCornerShape(size = generalDimens.border_radius_card_default)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ratio = CARD_RATIO)
            .shadow02()
            .clip(bgShape)
            .paint(
                painter = item.status.giftCardBackgroundPainter(),
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
            )
            .border(
                width = generalDimens.border_width_thin,
                color = Color.White.copy(alpha = 0.2f),
                shape = bgShape,
            )
            .clickableIfNotNull(onClick = onClick)
            .padding(generalDimens.space_large),
    ) {
        CardTop(
            item = item,
            showStatusTag = showStatusTag,
            isHorizontalBalance = isHorizontalBalance,
        )

        CardBottom(
            item = item,
            showPromotionalTag = showPromotionalTag,
        )
    }
}

@Composable
fun CardTop(
    item: GiftCardItem,
    showStatusTag: Boolean,
    isHorizontalBalance: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = if (isHorizontalBalance) {
            Alignment.CenterVertically
        } else {
            Alignment.Top
        },
    ) {
        if (showStatusTag) {
            CardTopStart(item = item)
        }

        CardTopEnd(
            modifier = Modifier.weight(1f),
            item = item,
            isHorizontalBalance = isHorizontalBalance,
        )
    }
}

@Composable
private fun CardTopStart(item: GiftCardItem) {
    val text: Int
    var leftIcon: Int? = null
    val textColor: Color

    when (item.status) {
        GiftCardItemStatus.Available -> {
            text = R.string.GIFT_CARD_STATUS_ACTIVE
            textColor = colors.defaultTextReverse
        }

        GiftCardItemStatus.ExpiringSoon -> {
            text = R.string.GIFT_CARD_STATUS_EXPIRING_SOON
            textColor = colors.toastButtonText
        }

        GiftCardItemStatus.Expired -> {
            text = R.string.GIFT_CARD_STATUS_EXPIRED
            textColor = colors.actionSecondary
        }

        GiftCardItemStatus.ReportedLost -> {
            text = R.string.GIFT_CARD_STATUS_REPORTED_LOST
            textColor = colors.actionSecondary
        }

        GiftCardItemStatus.Locked -> {
            text = R.string.GIFT_CARD_STATUS_LOCKED
            textColor = colors.actionSecondary
            leftIcon = R.drawable.ic_lock_10
        }

        GiftCardItemStatus.NoBalance -> {
            text = R.string.GIFT_CARD_STATUS_NO_BALANCE
            textColor = colors.actionSecondary
        }

        else -> return
    }

    MBadge(
        text = stringResource(text),
        textColor = textColor,
        leftIcon = leftIcon,
        backgroundColor = if (BonvoyTheme.darkTheme) {
            StaticBonvoyColors.bonvoy_white_light
        } else {
            colors.baseBackgroundInverse
        }
    )
}

@Composable
private fun CardTopEnd(
    modifier: Modifier,
    item: GiftCardItem,
    isHorizontalBalance: Boolean,
) {
    if (isHorizontalBalance) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(
                space = generalDimens.space_small,
                alignment = Alignment.End,
            ),
        ) {
            CardTopEndContent(
                modifier = Modifier.alignByBaseline(),
                item = item,
                isHorizontalBalance = true,
            )
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.End,
        ) {
            CardTopEndContent(
                item = item,
                isHorizontalBalance = false,
            )
        }
    }
}

@Composable
private fun CardTopEndContent(
    item: GiftCardItem,
    isHorizontalBalance: Boolean,
    modifier: Modifier = Modifier,
) {
    val balance = item.balance ?: return

    CompositionLocalProvider(
        LocalBrandColorOverrides provides BrandColorOverrides(
            text = if (item.isAvailableColor) {
                colors.defaultTextReverse
            } else {
                colors.navDisabledText
            }
        )
    ) {
        Text(
            modifier = modifier,
            text = balance,
            type = if (isHorizontalBalance) Text.Type.PRICE_SAVINGS else Text.Type.NUMERIC,
            textSize = if (isHorizontalBalance) Text.Size.X_LARGE else Text.Size.SMALL,
        )
    }

    Text(
        modifier = modifier,
        text = item.currency.orEmpty(),
        type = Text.Type.LABEL,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.CUSTOM(
            color = when {
                item.isAvailableColor.not() -> colors.navDisabledText
                BonvoyTheme.darkTheme -> StaticBonvoyColors.default_text_light
                else -> StaticBonvoyColors.default_text_dark
            }
        ),
    )
}

@Composable
private fun BoxScope.CardBottom(
    item: GiftCardItem,
    showPromotionalTag: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showPromotionalTag && item.expirationDate.isNullOrBlank().not()) {
            CardBottomStart()
        }

        if (item.expirationDate.isNullOrBlank().not()) {
            CardBottomEnd(
                modifier = Modifier.weight(1f),
                item = item,
            )
        }
    }
}

@Composable
fun CardBottomStart() {
    val textColor: Color
    val backgroundColor: Color
    val borderColor: Color?

    if (BonvoyTheme.darkTheme) {
        textColor = StaticBonvoyColors.alert_50
        backgroundColor = StaticBonvoyColors.bonvoy_white_light
        borderColor = mBadgeBorderColorDefault
    } else {
        textColor = StaticBonvoyColors.alert_55
        backgroundColor = mBadgeBorderColorDefault
        borderColor = null
    }

    MBadge(
        text = stringResource(R.string.GIFT_CARD_PROMOTIONAL),
        textColor = textColor,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
    )
}

@Composable
internal fun CardBottomEnd(
    modifier: Modifier,
    item: GiftCardItem,
) {
    val expirationDate = item.expirationDate
    if (expirationDate.isNullOrBlank()) return

    Text(
        modifier = modifier,
        text = stringResource(R.string.REWARDS_POINT_EXPIRE_DATE, expirationDate),
        type = Text.Type.LABEL,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.CUSTOM(
            color = if (BonvoyTheme.darkTheme) {
                StaticBonvoyColors.alternate_text_light
            } else {
                Color.White.copy(alpha = 0.75f)
            }
        ),
        maxLines = 1,
        textAlign = TextAlign.End,
    )
}

@Composable
internal fun GiftCardItemStatus.giftCardBackgroundPainter(): Painter {
    val isAvailable =
        when (this) {
            GiftCardItemStatus.Expired,
            GiftCardItemStatus.ReportedLost -> false

            else -> true
        }

    return painterResource(
        if (isAvailable) {
            if (BonvoyTheme.darkTheme) {
                R.drawable.gift_card_dark_mode_available
            } else {
                R.drawable.gift_card_light_mode_available
            }
        } else {
            if (BonvoyTheme.darkTheme) {
                R.drawable.gift_card_dark_mode_unavailable
            } else {
                R.drawable.gift_card_light_mode_unavailable
            }
        }
    )
}

private val GiftCardItem.isAvailableColor
    get() = when (status) {
        GiftCardItemStatus.Available,
        GiftCardItemStatus.ExpiringSoon -> true

        else -> false
    }

@MrtPreview
@Composable
private fun GiftCardPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            GiftCardItemStatus.entries.forEach {
                GiftCardView(
                    item = mockGiftCardItem.copy(status = it),
                    showStatusTag = true,
                    showPromotionalTag = true,
                    isHorizontalBalance = true,
                )
            }
        }
    }
}

val mockGiftCardItem
    get() = GiftCardItem(
        cardKey = "",
        status = GiftCardItemStatus.Available,
        balance = "$123.45",
        currency = "USD",
        expirationDate = "2026-07-28",
        serialNumber = "200000001"
    )
