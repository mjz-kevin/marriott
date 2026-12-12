package com.marriott.mrt.bonvoy_components.card.creditcard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintLayoutScope
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.bonvoy_components.card.ACardType1
import com.marriott.mrt.bonvoy_components.core.AppPreview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles
import com.marriott.mrt.bonvoy_components.theme.loyalty.LoyaltyConstants
import com.marriott.mrt.bonvoy_components.theme.loyalty.loyaltyColor

private val CardWidth = 311.dp
private val CardHeightVertical = 88.dp
internal val CreditCardImageHeight = 50.67.dp
internal val DecorativeBarThickness = 6.dp

/**
 * Displays a small credit card promotional card with a vertical side accent bar.
 *
 * This composable presents credit card promotions in a compact horizontal layout with the
 * credit card image on the left, title and optional body text in the center, and an optional
 * loyalty-colored accent bar on the right edge.
 *
 * **Figma:** [Credit Card Card Small](https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=16668-28456)
 *
 * @param modifier [Modifier] applied to the outer container.
 * @param creditCardImageUrl URL for the credit card image displayed on the left. Takes precedence
 *   over [creditCardImageRes] if both are provided.
 * @param creditCardImageRes Drawable resource ID for the credit card image. Used as a fallback
 *   when [creditCardImageUrl] is null.
 * @param creditCardContentDescription Accessibility content description for the credit card image.
 * @param titleText The main title text displayed on the card (e.g., "Earn 75,000 Points").
 *   Limited to 2 lines with ellipsis overflow.
 * @param bodyText Optional body text displayed below the title. Limited to 2 lines with
 *   ellipsis overflow.
 * @param loyaltyLevelCode Optional loyalty level code (e.g., "BASIC", "GOLD") used to determine
 *   the color of the vertical accent bar on the right edge. If null, no accent bar is displayed.
 * @param onCardClick Callback invoked when the card is clicked.
 *
 * @see CreditCardCardSmallHorizontalBottom for the variant with a horizontal bottom accent bar.
 */
@Composable
fun CreditCardCardSmallVerticalSide(
    modifier: Modifier = Modifier,
    creditCardImageUrl: String? = null,
    @DrawableRes creditCardImageRes: Int? = null,
    creditCardContentDescription: String? = null,
    titleText: String,
    bodyText: String? = null,
    loyaltyLevelCode: String? = null,
    onCardClick: () -> Unit = {},
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val textStyles = LocalBonvoyTextStyles.current
    val cardVerticalPadding = dimens.space_xlarge

    CreditCardSmallFrame(
        modifier = modifier,
        creditCardImageUrl = creditCardImageUrl,
        creditCardImageRes = creditCardImageRes,
        creditCardContentDescription = creditCardContentDescription,
        onCardClick = onCardClick,
        textContent = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        end = dimens.space_large,
                        top = cardVerticalPadding,
                        bottom = cardVerticalPadding
                    ),
                verticalArrangement = Arrangement.spacedBy(
                    space = dimens.space_small,
                    alignment = Alignment.CenterVertically
                )
            ) {
                Text(
                    text = titleText,
                    style = textStyles.textSubTitleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                bodyText?.let {
                    Text(
                        text = it,
                        style = textStyles.textBodyXSmallAlt,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        decorativeContent = {
            loyaltyLevelCode?.let {
                val barColor = loyaltyColor(levelCodeType = it).gradient.middle
                Box(
                    modifier = Modifier
                        .constrainAs(createRef()) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            end.linkTo(parent.end)
                        }
                        .fillMaxHeight()
                        .width(DecorativeBarThickness)
                        .clip(
                            RoundedCornerShape(
                                topEnd = dimens.border_radius_card_default,
                                bottomEnd = dimens.border_radius_card_default
                            )
                        )
                        .background(barColor)
                )
            }
        }
    )
}

/**
 * Displays a small credit card promotional card with a horizontal bottom accent bar.
 *
 * This composable presents credit card promotions in a compact layout with the credit card
 * image on the left, title, optional body text, and optional CTA in the center, and a
 * loyalty-colored accent bar along the bottom edge.
 *
 * **Figma:** [Credit Card Card Small](https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=16668-28456)
 *
 * @param modifier [Modifier] applied to the outer container.
 * @param creditCardImageUrl URL for the credit card image displayed on the left. Takes precedence
 *   over [creditCardImageRes] if both are provided.
 * @param creditCardImageRes Drawable resource ID for the credit card image. Used as a fallback
 *   when [creditCardImageUrl] is null.
 * @param creditCardContentDescription Accessibility content description for the credit card image.
 * @param titleText The main title text displayed on the card (e.g., "Earn 100,000 Bonus Points").
 *   Limited to 2 lines with ellipsis overflow.
 * @param bodyText Optional body text displayed below the title. Limited to 2 lines with
 *   ellipsis overflow.
 * @param ctaText Optional call-to-action text displayed below the body text. Rendered as a
 *   clickable button-styled text. Limited to 1 line with ellipsis overflow.
 * @param loyaltyLevelCode Loyalty level code (e.g., "BASIC", "GOLD") used to determine the color
 *   of the horizontal accent bar along the bottom edge.
 * @param onCardClick Callback invoked when the card is clicked.
 * @param onCtaClick Callback invoked when the CTA text is clicked. Only relevant when [ctaText]
 *   is provided.
 *
 * @see CreditCardCardSmallVerticalSide for the variant with a vertical side accent bar.
 */
@Composable
fun CreditCardCardSmallHorizontalBottom(
    modifier: Modifier = Modifier,
    creditCardImageUrl: String? = null,
    @DrawableRes creditCardImageRes: Int? = null,
    creditCardContentDescription: String? = null,
    titleText: String,
    bodyText: String? = null,
    ctaText: String? = null,
    loyaltyLevelCode: String,
    onCardClick: () -> Unit = {},
    onCtaClick: () -> Unit = {},
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val textStyles = LocalBonvoyTextStyles.current
    val barColor = loyaltyColor(levelCodeType = loyaltyLevelCode).solid

    CreditCardSmallFrame(
        modifier = modifier,
        creditCardImageUrl = creditCardImageUrl,
        creditCardImageRes = creditCardImageRes,
        creditCardContentDescription = creditCardContentDescription,
        onCardClick = onCardClick,
        textContent = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        end = dimens.space_large,
                        top = dimens.space_large,
                        bottom = dimens.space_demi_large + DecorativeBarThickness
                    ),
                verticalArrangement = Arrangement.spacedBy(dimens.space_small)
            ) {
                CreditCardCardSmallText(
                    titleText = titleText,
                    bodyText = bodyText
                )
                ctaText?.let {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .padding(top = dimens.space_small)
                            .clickable(
                                onClick = onCtaClick
                            ),
                        text = it,
                        style = textStyles.textBodyXSmall,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        decorativeContent = {
            Box(
                modifier = Modifier
                    .constrainAs(createRef()) {
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
                    .height(DecorativeBarThickness)
                    .clip(
                        RoundedCornerShape(
                            bottomStart = dimens.border_radius_card_default,
                            bottomEnd = dimens.border_radius_card_default
                        )
                    )
                    .background(barColor)
            )
        }
    )
}

/**
 * Shared frame layout for small credit card promotional cards.
 *
 * Provides the common structure including the card container, credit card image positioning,
 * and click handling. Uses ConstraintLayout to ensure the text content is always positioned
 * with a fixed 12dp spacing from the credit card image, regardless of the image's variable width.
 * Additionally, ensures a minimum 24dp padding from the card background's start edge for edge
 * cases where the credit card image is very small.
 *
 * @param modifier [Modifier] applied to the outer container.
 * @param creditCardImageUrl URL for the credit card image.
 * @param creditCardImageRes Drawable resource ID for the credit card image fallback.
 * @param creditCardContentDescription Accessibility content description for the credit card image.
 * @param onCardClick Callback invoked when the card is clicked.
 * @param textContent Composable content slot for the card's text content.
 * @param decorativeContent Optional composable content slot for decorative elements like accent bars,
 *   scoped to [ConstraintLayoutScope] for positioning.
 */
@Composable
private fun CreditCardSmallFrame(
    modifier: Modifier = Modifier,
    creditCardImageUrl: String? = null,
    @DrawableRes creditCardImageRes: Int? = null,
    creditCardContentDescription: String? = null,
    onCardClick: () -> Unit = {},
    textContent: @Composable () -> Unit,
    decorativeContent: @Composable (ConstraintLayoutScope.() -> Unit)? = null
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val cardStartInset = dimens.space_demi_xlarge
    val cardHeight = CardHeightVertical + dimens.space_xlarge

    ConstraintLayout(
        modifier = modifier
            .width(CardWidth)
            .height(cardHeight)
    ) {
        val (cardBackground, creditCardImage) = createRefs()
        val (textContentRef, minTextStartGuide) = createRefs()

        Box(
            modifier = Modifier
                .constrainAs(cardBackground) {
                    start.linkTo(parent.start, margin = cardStartInset)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
        ) {
            ACardType1(onClick = onCardClick, modifier = Modifier.fillMaxSize()) {
                ConstraintLayout(modifier = Modifier.fillMaxSize()) {
                    decorativeContent?.invoke(this)
                }
            }
        }

        AdaptiveImage(
            modifier = Modifier
                .constrainAs(creditCardImage) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
                .height(CreditCardImageHeight),
            imageUrl = creditCardImageUrl,
            imageRes = creditCardImageRes,
            contentDescription = creditCardContentDescription
        )

        Box(
            modifier = Modifier
                .constrainAs(minTextStartGuide) {
                    start.linkTo(
                        cardBackground.start,
                        margin = dimens.space_demi_large
                    )
                    width = Dimension.value(dimens.space_none)
                }
        )
        val textStartBarrier =
            createEndBarrier(
                creditCardImage,
                minTextStartGuide,
                margin = dimens.space_demi_large
            )

        Box(
            modifier = Modifier
                .constrainAs(textContentRef) {
                    start.linkTo(textStartBarrier)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
        ) {
            textContent()
        }
    }
}

/**
 * Displays the title and optional body text for small credit card cards.
 *
 * @param modifier [Modifier] applied to the text column.
 * @param titleText The main title text. Limited to 2 lines with ellipsis overflow.
 * @param bodyText Optional body text displayed below the title. Limited to 2 lines with
 *   ellipsis overflow.
 */
@Composable
private fun CreditCardCardSmallText(
    modifier: Modifier = Modifier,
    titleText: String,
    bodyText: String?
) {
    val textStyles = LocalBonvoyTextStyles.current
    val dimens = LocalBonvoyGeneralDimens.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimens.space_small)
    ) {
        Text(
            text = titleText,
            style = textStyles.textSubTitleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        bodyText?.let {
            Text(
                text = it,
                style = textStyles.textBodyXSmallAlt,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Previews all small credit card card variants in a scrollable column. */
@Composable
internal fun PreviewCreditCardCardsSmall(ccImageUrl: String) {
    PreviewVerticalSideCreditCardCardSmall(ccImageUrl)
    PreviewHorizontalBottomCreditCardCardSmall(ccImageUrl)
}

/** Previews [CreditCardCardSmallVerticalSide] variants with different configurations. */
@Composable
private fun PreviewVerticalSideCreditCardCardSmall(ccImageUrl: String) {
    val sectionStyle = LocalBonvoyTextStyles.current.textOverLine
    Text(
        text = "Vertical Side - Header + Body + No Loyalty",
        style = sectionStyle
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card.",
        creditCardImageUrl = ccImageUrl
    )
    Text(
        text = "Vertical Side - Header + 2 Line Body + No Loyalty",
        style = sectionStyle
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
        creditCardImageUrl = ccImageUrl
    )
    Text(
        text = "Vertical Side - 2 Line Header + 1 Line Body + No Loyalty",
        style = sectionStyle
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 100,000 Points Lorem Ipsum Dolor Sit Amet",
        bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
        creditCardImageUrl = ccImageUrl
    )
    Text(
        text = "Vertical Side - Header Only + No Loyalty",
        style = sectionStyle
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 75,000 Points",
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 100,000 Points Lorem Ipsum Dolor Sit Amet",
        creditCardImageUrl = ccImageUrl
    )
    Text(
        text = "Vertical Side - Header + Body + Loyalty",
        style = sectionStyle
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_BASIC,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_SILVER,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_GOLD,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallVerticalSide(
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_PLATINUM,
        creditCardImageUrl = ccImageUrl
    )
}

/** Previews [CreditCardCardSmallHorizontalBottom] variants with different loyalty levels. */
@Composable
private fun PreviewHorizontalBottomCreditCardCardSmall(ccImageUrl: String) {
    Text(
        text = "Horizontal Bottom - With CTA",
        style = LocalBonvoyTextStyles.current.textOverLine
    )
    CreditCardCardSmallHorizontalBottom(
        titleText = "Earn 100,000 Bonus Points",
        bodyText = "Unlock your next trip.",
        ctaText = "Explore the benefits",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_BASIC,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallHorizontalBottom(
        titleText = "Earn 100,000 Bonus Points",
        bodyText = "Unlock your next trip.",
        ctaText = "Explore the benefits",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_SILVER,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallHorizontalBottom(
        titleText = "Earn 100,000 Bonus Points",
        bodyText = "Unlock your next trip.",
        ctaText = "Explore the benefits",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_GOLD,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallHorizontalBottom(
        titleText = "Earn 100,000 Bonus Points",
        bodyText = "Unlock your next trip.",
        ctaText = "Explore the benefits",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_PLATINUM,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallHorizontalBottom(
        titleText = "Earn 100,000 Bonus Points",
        bodyText = "Unlock your next trip.",
        ctaText = "Explore the benefits",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_TYPE_TITANIUM_ACHIEVER_MEMBER,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardSmallHorizontalBottom(
        titleText = "Earn 100,000 Bonus Points",
        bodyText = "Unlock your next trip.",
        ctaText = "Explore the benefits",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_TYPE_AMBASSADOR_ACHIEVER_MEMBER,
        creditCardImageUrl = ccImageUrl
    )
}

@AppPreview
@Composable
private fun PreviewCreditCardCardSmallTest() {
    BonvoyTheme {
        val dimens = LocalBonvoyGeneralDimens.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = dimens.space_xlarge),
            verticalArrangement = Arrangement.spacedBy(dimens.space_large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PreviewCreditCardCardsSmall("")
        }
    }
}
