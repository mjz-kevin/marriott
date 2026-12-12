package com.marriott.mrt.bonvoy_components.card.creditcard

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.card.ACardType1
import com.marriott.mrt.bonvoy_components.card.creditcard.CreditCardBenefits.Companion.of
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.core.AppPreview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles
import com.marriott.mrt.bonvoy_components.theme.loyalty.LoyaltyConstants
import com.marriott.mrt.bonvoy_components.theme.loyalty.loyaltyColor

private val CardWidth = 311.dp
private val CardBottomMargin = 20.dp
private val DropDownIconSize = 16.dp
private const val HalfTurnAngle = 180f
private const val DefaultAngle = 0f

/**
 * Displays an expandable credit card promotional card (accordion style).
 *
 * This composable presents credit card promotions in a compact layout when collapsed,
 * showing the credit card image, title, and body text with a chevron indicator.
 * When expanded, it reveals additional benefits, a CTA button, and disclaimer text.
 *
 * **Figma:** [Credit Card Card Accordion](https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=20861-11765)
 *
 * @param modifier [Modifier] applied to the outer container.
 * @param creditCardImageUrl URL for the credit card image displayed on the left. Takes precedence
 *   over [creditCardImageRes] if both are provided.
 * @param creditCardImageRes Drawable resource ID for the credit card image. Used as a fallback
 *   when [creditCardImageUrl] is null.
 * @param creditCardContentDescription Accessibility content description for the credit card image.
 * @param titleText The main title text displayed on the card (e.g., "Earn 185,000 Bonus Points").
 *   Limited to 2 lines with ellipsis overflow.
 * @param bodyText Body text displayed below the title (e.g., "Unlock Your Trip & More Benefits").
 *   Limited to 1 line with ellipsis overflow.
 * @param cardName The name of the credit card displayed in the expanded section
 *   (e.g., "Marriott Bonvoy Brilliant® Card by American Express").
 * @param benefits List of benefits to display in the expanded section.
 * @param buttonText Text for the primary CTA button (e.g., "Apply Now").
 * @param disclaimerText Optional disclaimer text displayed below the button (e.g., "Terms apply.").
 * @param offerEndText Optional offer end date text (e.g., "Offer Ends May 1, 2024").
 * @param loyaltyLevelCode Loyalty level code (e.g., "BASIC", "GOLD") used to determine the color
 *   of the horizontal accent bar along the bottom edge.
 * @param isExpanded Whether the accordion is initially expanded. Defaults to false.
 * @param onExpandedChange Callback invoked when the expanded state changes.
 * @param onCardClick Callback invoked when the card header is clicked (toggles expansion).
 * @param onButtonClick Callback invoked when the CTA button is clicked.
 *
 * @see CreditCardCardSmallVerticalSide for a non-expandable variant.
 * @see CreditCardCardSmallHorizontalBottom for a non-expandable variant with bottom accent.
 */
@Suppress("LongComposableMethod")
@Composable
fun CreditCardCardAccordion(
    modifier: Modifier = Modifier,
    creditCardImageUrl: String? = null,
    @DrawableRes creditCardImageRes: Int? = null,
    creditCardContentDescription: String? = null,
    titleText: String,
    bodyText: String,
    cardName: String,
    benefits: CreditCardBenefits,
    buttonText: String,
    disclaimerText: String? = null,
    offerEndText: String? = null,
    loyaltyLevelCode: String = LoyaltyConstants.LEVEL_CODE_BASIC,
    isExpanded: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    onCardClick: () -> Unit = {},
    onButtonClick: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(isExpanded) }
    /*
     * If the accordion starts expanded, skip the first enter animation frame.
     * This addresses a potential race condition between ConstraintLayout barrier + AnimatedVisibility
     * where the background card would be shorter than the expanded content.
     */
    var shouldBypassInitialExpandedAnimation by remember { mutableStateOf(isExpanded) }
    // Keep a transition state so later user toggles still animate normally.
    val expandedVisibilityState = remember {
        MutableTransitionState(isExpanded).apply {
            targetState = isExpanded
        }
    }
    // Sync local state when parent drives expansion.
    LaunchedEffect(isExpanded) {
        expanded = isExpanded
    }
    expandedVisibilityState.targetState = expanded
    SideEffect {
        // Disable the bypass after the first successful composition.
        if (shouldBypassInitialExpandedAnimation) {
            shouldBypassInitialExpandedAnimation = false
        }
    }
    val dimens = LocalBonvoyGeneralDimens.current
    val onHeaderClick = {
        expanded = !expanded
        onExpandedChange(expanded)
        onCardClick()
    }
    ConstraintLayout(
        modifier = modifier
            .width(CardWidth)
    ) {
        val (cardBackground, cardHeader, creditCardImage) = createRefs()
        val (expandedCardContent, minTextStartGuide) = createRefs()
        val bottomCardBarrier =
            createBottomBarrier(
                cardHeader,
                expandedCardContent,
                margin = CardBottomMargin
            )
        val textStartBarrier =
            createEndBarrier(
                creditCardImage,
                minTextStartGuide,
                margin = dimens.space_demi_large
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
        CardSurface(
            modifier = Modifier
                .zIndex(0f)
                .constrainAs(cardBackground) {
                    start.linkTo(parent.start, margin = dimens.space_demi_xlarge)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(bottomCardBarrier)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                },
            loyaltyLevelCode = loyaltyLevelCode
        )
        AccordionHeader(
            modifier = Modifier
                .zIndex(1f)
                .constrainAs(cardHeader) {
                    top.linkTo(parent.top, margin = dimens.space_large)
                    start.linkTo(textStartBarrier)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.wrapContent
                },
            titleText = titleText,
            bodyText = bodyText,
            isExpanded = expanded,
            onHeaderClick = onHeaderClick
        )
        val expandedContentModifier = Modifier
            .constrainAs(expandedCardContent) {
                top.linkTo(cardHeader.bottom)
                start.linkTo(cardBackground.start)
                end.linkTo(cardBackground.end)
                width = Dimension.fillToConstraints
            }
            .zIndex(1f)

        if (shouldBypassInitialExpandedAnimation && expanded) {
            // If starting expanded, render full content directly for stable height.
            Column(modifier = expandedContentModifier) {
                AccordionExpandedContent(
                    cardName = cardName,
                    benefits = benefits,
                    buttonText = buttonText,
                    disclaimerText = disclaimerText,
                    offerEndText = offerEndText,
                    loyaltyLevelCode = loyaltyLevelCode,
                    onCollapseClick = onHeaderClick,
                    onButtonClick = onButtonClick
                )
            }
        } else {
            AnimatedVisibility(
                modifier = expandedContentModifier,
                visibleState = expandedVisibilityState,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                AccordionExpandedContent(
                    cardName = cardName,
                    benefits = benefits,
                    buttonText = buttonText,
                    disclaimerText = disclaimerText,
                    offerEndText = offerEndText,
                    loyaltyLevelCode = loyaltyLevelCode,
                    onCollapseClick = onHeaderClick,
                    onButtonClick = onButtonClick
                )
            }
        }
        AdaptiveImage(
            modifier = Modifier
                .zIndex(2f)
                .constrainAs(creditCardImage) {
                    start.linkTo(parent.start)
                    top.linkTo(cardHeader.top)
                    bottom.linkTo(cardHeader.bottom)
                }
                .height(CreditCardImageHeight),
            imageUrl = creditCardImageUrl,
            imageRes = creditCardImageRes,
            contentDescription = creditCardContentDescription
        )
    }
}

/**
 * Main content surface for the accordion card.
 *
 * Provides the card background with a loyalty-colored horizontal accent bar along the bottom edge.
 * Uses [ACardType1] as the base card surface.
 *
 * @param modifier [Modifier] applied to the card surface.
 * @param loyaltyLevelCode Loyalty level code used to determine the accent bar color.
 */
@Composable
private fun CardSurface(
    modifier: Modifier = Modifier,
    loyaltyLevelCode: String
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val barColor = loyaltyColor(levelCodeType = loyaltyLevelCode).solid

    ACardType1(modifier = modifier.fillMaxWidth()) {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            val accent = createRef()
            Box(
                modifier = Modifier
                    .constrainAs(accent) {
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
    }
}

/**
 * Header section of the accordion containing title, body text, and animated chevron indicator.
 *
 * The chevron rotates 180 degrees when the accordion expands/collapses. The entire header
 * is clickable to toggle the accordion state.
 *
 * @param modifier [Modifier] applied to the header container.
 * @param titleText The main title text. Limited to 2 lines with ellipsis overflow.
 * @param bodyText Body text displayed below the title. Limited to 2 lines with ellipsis overflow.
 * @param isExpanded Current expansion state, used to animate the chevron rotation.
 * @param onHeaderClick Callback invoked when the header is clicked.
 */
@Composable
private fun AccordionHeader(
    modifier: Modifier = Modifier,
    titleText: String,
    bodyText: String,
    isExpanded: Boolean,
    onHeaderClick: () -> Unit
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val textStyles = LocalBonvoyTextStyles.current
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) HalfTurnAngle else DefaultAngle,
        label = "ChevronRotation"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClick = onHeaderClick,
                role = Role.Button
            )
            .padding(
                end = dimens.space_large
            ),
        verticalArrangement = Arrangement.spacedBy(
            dimens.space_small,
            alignment = Alignment.CenterVertically
        )
    ) {
        Text(
            text = titleText,
            style = textStyles.textSubTitleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = bodyText,
                style = textStyles.textBodyXSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_dropdown_down),
                contentDescription = null,
                modifier = Modifier
                    .size(DropDownIconSize)
                    .rotate(rotationAngle),
                tint = LocalBonvoyColors.current.iconDefault
            )
        }
    }
}

/**
 * Expanded content section containing card name, benefits list, CTA button, and optional disclaimer.
 *
 * This section is revealed with an expand/shrink animation when the accordion is toggled.
 * Clicking on the benefits section will collapse the accordion.
 *
 * @param modifier [Modifier] applied to the expanded content container.
 * @param cardName The name of the credit card displayed at the top of the expanded section.
 * @param benefits List of [CreditCardBenefit] items to display.
 * @param buttonText Text for the primary CTA button.
 * @param disclaimerText Optional disclaimer text displayed below the button.
 * @param offerEndText Optional offer end date text displayed below the disclaimer.
 * @param loyaltyLevelCode Loyalty level code used to color the benefit icons.
 * @param onCollapseClick Callback invoked when the collapsible area is clicked.
 * @param onButtonClick Callback invoked when the CTA button is clicked.
 */
@Composable
private fun AccordionExpandedContent(
    modifier: Modifier = Modifier,
    cardName: String,
    benefits: CreditCardBenefits,
    buttonText: String,
    disclaimerText: String? = null,
    offerEndText: String? = null,
    loyaltyLevelCode: String,
    onCollapseClick: () -> Unit,
    onButtonClick: () -> Unit
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val textStyles = LocalBonvoyTextStyles.current

    Column(
        modifier = modifier
            .padding(horizontal = dimens.space_demi_xlarge)
            .padding(bottom = dimens.space_small)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BenefitsSection(
            cardName = cardName,
            benefits = benefits,
            loyaltyLevelCode = loyaltyLevelCode,
            onCollapseClick = onCollapseClick
        )
        Divider(isHorizontal = true)
        PrimaryButton(
            type = PrimaryButton.Type.SMALL,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = dimens.space_medium, top = dimens.space_demi_large),
            label = buttonText,
            onClick = onButtonClick
        )

        if (disclaimerText != null || offerEndText != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimens.space_small)
            ) {
                disclaimerText?.let {
                    Text(
                        text = it,
                        style = textStyles.textBodyXSmallAlt,
                        textAlign = TextAlign.Center
                    )
                }
                offerEndText?.let {
                    Text(
                        text = it,
                        style = textStyles.textLabelXSmallAlt,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Previews all accordion credit card card variants in a scrollable column.
 *
 * Displays accordion cards in various states:
 * - Collapsed state
 * - Expanded state with different loyalty levels (Member, Silver, Gold, Platinum, Titanium, Ambassador)
 *
 * @param ccImageUrl URL for the credit card image to use in previews.
 */
@Composable
internal fun PreviewCreditCardCardsAccordion(ccImageUrl: String) {
    val sectionStyle = LocalBonvoyTextStyles.current.textOverLine
    Text(
        text = "Accordion - Collapsed",
        style = sectionStyle
    )
    PreviewAccordionCollapsed(ccImageUrl)
    Text(
        text = "Accordion - Expanded (Member)",
        style = sectionStyle
    )
    PreviewAccordionExpandedMember(ccImageUrl)
    Text(
        text = "Accordion - Expanded (Silver)",
        style = sectionStyle
    )
    PreviewAccordionExpandedSilver(ccImageUrl)
    Text(
        text = "Accordion - Expanded (Gold)",
        style = sectionStyle
    )
    PreviewAccordionExpandedGold(ccImageUrl)
    Text(
        text = "Accordion - Expanded (Platinum)",
        style = sectionStyle
    )
    PreviewAccordionExpandedPlatinum(ccImageUrl)
    Text(
        text = "Accordion - Expanded (Titanium)",
        style = sectionStyle
    )
    PreviewAccordionExpandedTitanium(ccImageUrl)
    Text(
        text = "Accordion - Expanded (Ambassador)",
        style = sectionStyle
    )
    PreviewAccordionExpandedAmbassador(ccImageUrl)
}

/**
 * Preview: Collapsed accordion state.
 *
 * Shows multiple collapsed accordion cards with varying text lengths to demonstrate
 * text truncation behavior.
 */
@Composable
private fun PreviewAccordionCollapsed(ccImageUrl: String) {
    CreditCardCardAccordion(
        titleText = "Earn 185,000 Bonus",
        bodyText = "Unlock Your Trip & More Benefits",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_BASIC,
        isExpanded = false,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardAccordion(
        titleText = "Earn 185,000 Bonus Points Onto 2 Lines",
        bodyText = "Unlock Your Trip & More Benefits",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_SILVER,
        isExpanded = false,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardAccordion(
        titleText = "Earn up to 185,000 Bonus",
        bodyText = "Unlock Your Trip & More Benefits Onto 2 Lines",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_GOLD,
        isExpanded = false,
        creditCardImageUrl = ccImageUrl
    )
    CreditCardCardAccordion(
        titleText = "Earn up to 185,000 Bonus Points Onto 2 Lines",
        bodyText = "Unlock Your Trip & More Benefits Onto 2 Lines",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_PLATINUM,
        isExpanded = false,
        creditCardImageUrl = ccImageUrl
    )
}

/** Preview: Expanded accordion with Member (Basic) loyalty level. */
@Composable
private fun PreviewAccordionExpandedMember(ccImageUrl: String) {
    CreditCardCardAccordion(
        titleText = "Earn 185,000 Bonus Points Onto 2 Lines",
        bodyText = "Unlock Your Trip & More Benefits",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_BASIC,
        isExpanded = true,
        creditCardImageUrl = ccImageUrl
    )
}

/** Preview: Expanded accordion with Silver loyalty level. */
@Composable
private fun PreviewAccordionExpandedSilver(ccImageUrl: String) {
    CreditCardCardAccordion(
        titleText = "Earn 185,000 Bonus Points",
        bodyText = "Unlock Your Trip & More Benefits",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_SILVER,
        isExpanded = true,
        creditCardImageUrl = ccImageUrl
    )
}

/** Preview: Expanded accordion with Gold loyalty level. */
@Composable
private fun PreviewAccordionExpandedGold(ccImageUrl: String) {
    CreditCardCardAccordion(
        titleText = "Earn 185,000 Bonus Points",
        bodyText = "Unlock Your Trip & More Benefits",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_GOLD,
        isExpanded = true,
        creditCardImageUrl = ccImageUrl
    )
}

/** Preview: Expanded accordion with Platinum loyalty level. */
@Composable
private fun PreviewAccordionExpandedPlatinum(ccImageUrl: String) {
    CreditCardCardAccordion(
        titleText = "Earn 185,000 Bonus Points",
        bodyText = "Unlock Your Trip & More Benefits",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_CODE_PLATINUM,
        isExpanded = true,
        creditCardImageUrl = ccImageUrl
    )
}

/** Preview: Expanded accordion with Titanium loyalty level. */
@Composable
private fun PreviewAccordionExpandedTitanium(ccImageUrl: String) {
    CreditCardCardAccordion(
        titleText = "Earn 185,000 Bonus Points",
        bodyText = "Unlock Your Trip & More Benefits",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_TYPE_TITANIUM_ACHIEVER_MEMBER,
        isExpanded = true,
        creditCardImageUrl = ccImageUrl
    )
}

/** Preview: Expanded accordion with Ambassador loyalty level. */
@Composable
private fun PreviewAccordionExpandedAmbassador(ccImageUrl: String) {
    CreditCardCardAccordion(
        titleText = "Earn 185,000 Bonus Points",
        bodyText = "Unlock Your Trip & More Benefits",
        cardName = "Marriott Bonvoy Brilliant® Card by American Express",
        benefits = createPreviewBenefits(),
        buttonText = "Apply Now",
        disclaimerText = "Terms apply.",
        offerEndText = "Offer Ends May 1, 2024",
        loyaltyLevelCode = LoyaltyConstants.LEVEL_TYPE_AMBASSADOR_ACHIEVER_MEMBER,
        isExpanded = true,
        creditCardImageUrl = ccImageUrl
    )
}

/**
 * Creates sample benefits for preview composables.
 *
 * @return A [CreditCardBenefits] instance with sample benefit items.
 */
@Composable
private fun createPreviewBenefits(): CreditCardBenefits {
    return of(
        CreditCardBenefit(
            iconRes = R.drawable.ic_clock,
            description = "Annual Free Night Award every year after your account anniversary"
        ),
        CreditCardBenefit(
            iconRes = R.drawable.ic_clock,
            description = "Earn up to 5X faster on credit card spend"
        ),
        CreditCardBenefit(
            iconRes = R.drawable.ic_clock,
            description = "Receive 25 Elite Night Credits each calendar year"
        )
    )
}

@AppPreview
@Composable
private fun PreviewCreditCardCardAccordionTest() {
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
            PreviewCreditCardCardsAccordion("")
        }
    }
}
