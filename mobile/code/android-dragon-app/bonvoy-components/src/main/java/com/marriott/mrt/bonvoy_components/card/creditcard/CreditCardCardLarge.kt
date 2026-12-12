package com.marriott.mrt.bonvoy_components.card.creditcard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.card.ACardType1
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.core.AppPreview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles

private val CardWidth = 311.dp
private val CreditCardImageWidth = 150.dp
private val LargeCreditCardImageHeight = 95.dp
private val CreditCardOverlapOffset = 31.dp
private val CardTopPadding = 80.dp

/**
 * Credit Card Card Large - Organism
 *
 * A single, contained unit uniquely designed for presenting credit card promotions.
 * The entire card and offset image of the credit card are tappable.
 * The card, image and small primary button, if applicable, link to the same screen.
 *
 * Figma Link: https://www.figma.com/file/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?type=design&node-id=9600-5840
 *
 * @param modifier Modifier applied to the outer container.
 * @param creditCardImageUrl URL for the credit card image displayed at the top.
 * @param creditCardImageRes Optional drawable resource for the credit card image (used if URL is not provided).
 * @param creditCardContentDescription Content description for the credit card image for accessibility.
 * @param titleText The main title text displayed on the card (e.g., "Earn 75,000 Points").
 * @param bodyText Optional body text displayed below the title (e.g., "With the Bonvoy Brilliant Amex Card.").
 * @param sideBySideItems Optional list of side-by-side text items to display (e.g., balance info).
 * @param totalItem Optional total item displayed with success color styling.
 * @param buttonText Text for the primary button. If null, button is hidden.
 * @param disclaimerText Optional disclaimer text displayed below the button.
 * @param onCardClick Callback invoked when the card is clicked.
 * @param onButtonClick Callback invoked when the button is clicked.
 */
@Composable
fun CreditCardCardLarge(
    modifier: Modifier = Modifier,
    creditCardImageUrl: String? = null,
    @DrawableRes creditCardImageRes: Int? = null,
    creditCardContentDescription: String? = null,
    titleText: String,
    bodyText: String? = null,
    sideBySideItems: CreditCardSideBySideItems? = null,
    totalItem: CreditCardTotalItem? = null,
    buttonText: String? = null,
    disclaimerText: String? = null,
    onCardClick: () -> Unit = {},
    onButtonClick: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .width(CardWidth),
        contentAlignment = Alignment.TopCenter
    ) {
        CreditCardCardContent(
            modifier = Modifier.padding(top = CreditCardOverlapOffset),
            titleText = titleText,
            bodyText = bodyText,
            sideBySideItems = sideBySideItems,
            totalItem = totalItem,
            buttonText = buttonText,
            disclaimerText = disclaimerText,
            onCardClick = onCardClick,
            onButtonClick = onButtonClick
        )
        AdaptiveImage(
            modifier = Modifier
                .width(CreditCardImageWidth)
                .height(LargeCreditCardImageHeight)
                .clip(RoundedCornerShape(generalDimens.border_radius_m)),
            imageUrl = creditCardImageUrl,
            imageRes = creditCardImageRes,
            contentDescription = creditCardContentDescription
        )
    }
}

@Composable
private fun CreditCardCardContent(
    modifier: Modifier = Modifier,
    titleText: String,
    bodyText: String? = null,
    sideBySideItems: CreditCardSideBySideItems? = null,
    totalItem: CreditCardTotalItem? = null,
    buttonText: String? = null,
    disclaimerText: String? = null,
    onCardClick: () -> Unit = {},
    onButtonClick: () -> Unit = {}
) {
    val dimens = LocalBonvoyGeneralDimens.current

    ACardType1(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = CardTopPadding)
                .padding(bottom = dimens.space_large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextContentSection(
                titleText = titleText,
                bodyText = bodyText
            )
            sideBySideItems?.let { entries ->
                Spacer(modifier = Modifier.height(dimens.space_medium))
                SideBySideItemsSection(
                    modifier = Modifier.padding(bottom = dimens.space_large),
                    sideBySides = entries,
                    totalItem = totalItem
                )
            }
            if (buttonText != null || disclaimerText != null) {
                if (sideBySideItems == null) {
                    Spacer(modifier = Modifier.height(dimens.space_medium))
                }
                ButtonAndDisclaimerSection(
                    buttonText = buttonText,
                    disclaimerText = disclaimerText,
                    onButtonClick = onButtonClick
                )
            }
        }
    }

}

/**
 * Text content section containing title and optional body text.
 */
@Composable
private fun TextContentSection(
    modifier: Modifier = Modifier,
    titleText: String,
    bodyText: String?
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val textStyles = LocalBonvoyTextStyles.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.space_xlarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.space_medium)
    ) {
        Text(
            text = titleText,
            style = textStyles.textSubTitleLarge,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        bodyText?.let {
            Text(
                text = it,
                style = textStyles.textBodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Side-by-side items section displaying label-value pairs.
 */
@Composable
private fun SideBySideItemsSection(
    modifier: Modifier = Modifier,
    sideBySides: CreditCardSideBySideItems,
    totalItem: CreditCardTotalItem?
) {
    val dimens = LocalBonvoyGeneralDimens.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.space_large),
        verticalArrangement = Arrangement.spacedBy(dimens.space_small)
    ) {
        sideBySides.items.forEach { item ->
            SideBySideItemRow(
                label = item.label,
                value = item.value,
                isTotal = false
            )
        }
        totalItem?.let {
            SideBySideItemRow(
                label = it.label,
                value = it.value,
                isTotal = true
            )
        }
    }
}

/**
 * Individual side-by-side item row.
 */
@Composable
private fun SideBySideItemRow(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    isTotal: Boolean
) {
    val textStyles = LocalBonvoyTextStyles.current
    val colors = LocalBonvoyColors.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isTotal) {
                textStyles.textSubTitleMedium
            } else {
                textStyles.textBodyXSmallAlt
            }
        )
        Text(
            text = value,
            style = if (isTotal) {
                textStyles.textPriceCurrencyActiveEN.copy(color = colors.successText)
            } else {
                textStyles.textBodySmall
            }
        )
    }
}

/**
 * Button and disclaimer section.
 */
@Composable
private fun ButtonAndDisclaimerSection(
    modifier: Modifier = Modifier,
    buttonText: String?,
    disclaimerText: String?,
    onButtonClick: () -> Unit
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val textStyles = LocalBonvoyTextStyles.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        buttonText?.let {
            PrimaryButton(
                type = PrimaryButton.Type.SMALL,
                label = it,
                onClick = onButtonClick
            )
        }
        disclaimerText?.let {
            if (buttonText != null) {
                Spacer(modifier = Modifier.height(dimens.space_medium))
            }
            Text(
                text = it,
                style = textStyles.textBodyXSmallAlt,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(dimens.space_medium))
        }
    }
}

/**
 * Data class representing a single side-by-side item.
 */
data class CreditCardSideBySideItem(
    val label: String,
    val value: String
)

/**
 * Wrapper class for side-by-side items to ensure stability.
 */
@Immutable
data class CreditCardSideBySideItems(
    val items: List<CreditCardSideBySideItem>
) {
    companion object {
        fun of(vararg items: CreditCardSideBySideItem): CreditCardSideBySideItems {
            return CreditCardSideBySideItems(items.toList())
        }
    }
}

/**
 * Data class representing the total item with success styling.
 */
@Immutable
data class CreditCardTotalItem(
    val label: String,
    val value: String
)

@Composable
internal fun PreviewCreditCardCardsLarge(ccImageUrl: String) {
    val sectionStyle = LocalBonvoyTextStyles.current.textOverLine
    Text(
        text = "Default",
        style = sectionStyle
    )
    PreviewDefaultConfiguration(ccImageUrl)
    Text(
        text = "Breakdown",
        style = sectionStyle
    )
    PreviewWithSideBySideItems(ccImageUrl)
    Text(
        text = "Full",
        style = sectionStyle
    )
    PreviewFullConfiguration(ccImageUrl)
}

/**
 * Preview: Default configuration
 * isDescriptionVisible = true
 * isSideBySideTextVisible = false
 * isButtonVisible = true
 * isDisclaimerVisible = false
 */
@Composable
private fun PreviewDefaultConfiguration(ccImageUrl: String) {
    CreditCardCardLarge(
        creditCardImageUrl = ccImageUrl,
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card.",
        buttonText = "Learn More",
        onCardClick = {},
        onButtonClick = {}
    )
}

/**
 * Preview: With side-by-side items
 * isDescriptionVisible = true
 * isSideBySideTextVisible = true
 * isButtonVisible = true
 * isDisclaimerVisible = false
 */
@Composable
private fun PreviewWithSideBySideItems(ccImageUrl: String) {
    CreditCardCardLarge(
        creditCardImageUrl = ccImageUrl,
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card.",
        sideBySideItems = CreditCardSideBySideItems.of(
            CreditCardSideBySideItem("Your Balance", "6,570"),
            CreditCardSideBySideItem("Bonus Offer", "+ 75,000")
        ),
        totalItem = CreditCardTotalItem("Your New Total", "106,570"),
        buttonText = "Learn More",
        onCardClick = {},
        onButtonClick = {}
    )
}

/**
 * Preview: Full configuration with disclaimer
 * isDescriptionVisible = true
 * isSideBySideTextVisible = true
 * isButtonVisible = true
 * isDisclaimerVisible = true
 */
@Composable
private fun PreviewFullConfiguration(ccImageUrl: String) {
    CreditCardCardLarge(
        creditCardImageUrl = ccImageUrl,
        titleText = "Earn 75,000 Points",
        bodyText = "With the Bonvoy Brilliant Amex Card.",
        sideBySideItems = CreditCardSideBySideItems.of(
            CreditCardSideBySideItem("Your Balance", "6,570"),
            CreditCardSideBySideItem("Bonus Offer", "+ 75,000")
        ),
        totalItem = CreditCardTotalItem("Your New Total", "106,570"),
        buttonText = "Learn More",
        disclaimerText = "Terms Apply",
        onCardClick = {},
        onButtonClick = {}
    )
}

@AppPreview
@Composable
private fun PreviewCreditCardCardTestLarge() {
    BonvoyTheme {
        val dimens = LocalBonvoyGeneralDimens.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = dimens.space_xlarge),
            verticalArrangement = Arrangement.spacedBy(dimens.space_large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PreviewCreditCardCardsLarge("")
        }
    }
}
