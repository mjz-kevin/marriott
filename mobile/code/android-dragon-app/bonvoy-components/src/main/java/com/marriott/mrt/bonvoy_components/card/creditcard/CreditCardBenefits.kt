package com.marriott.mrt.bonvoy_components.card.creditcard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.card.creditcard.CreditCardBenefits.Companion.of
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles
import com.marriott.mrt.bonvoy_components.theme.loyalty.loyaltyColor

private const val BENEFIT_ICON_SIZE = 16

/**
 * Benefits section containing the card name and list of benefits.
 *
 * Displays the credit card name centered at the top, followed by a list of benefits
 * with loyalty-colored icons. The entire section is clickable to collapse the accordion.
 *
 * @param modifier [Modifier] applied to the benefits section container.
 * @param cardName The name of the credit card.
 * @param benefits List of [CreditCardBenefit] items to display.
 * @param loyaltyLevelCode Loyalty level code used to color the benefit icons.
 * @param onCollapseClick Callback invoked when the section is clicked.
 */
@Composable
internal fun BenefitsSection(
    modifier: Modifier = Modifier,
    cardName: String,
    benefits: CreditCardBenefits,
    loyaltyLevelCode: String,
    onCollapseClick: () -> Unit
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val textStyles = LocalBonvoyTextStyles.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCollapseClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(
            modifier = Modifier
                .height(dimens.space_large)
        )
        Divider(isHorizontal = true)
        Spacer(modifier = Modifier.height(dimens.space_large))
        Text(
            text = cardName,
            style = textStyles.textLabelXSmallAlt,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(dimens.space_large))
        BenefitsList(
            benefits = benefits,
            loyaltyLevelCode = loyaltyLevelCode
        )
        Spacer(modifier = Modifier.height(dimens.space_large))
    }
}

/**
 * List of benefits displayed in the expanded section.
 *
 * Renders each benefit as a row with a loyalty-colored icon and description text.
 *
 * @param modifier [Modifier] applied to the benefits list container.
 * @param benefits The [CreditCardBenefits] wrapper containing the list of benefits.
 * @param loyaltyLevelCode Loyalty level code used to determine the icon accent color.
 */
@Composable
private fun BenefitsList(
    modifier: Modifier = Modifier,
    benefits: CreditCardBenefits,
    loyaltyLevelCode: String
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val loyaltyColor = loyaltyColor(levelCodeType = loyaltyLevelCode).solid

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.space_large)
    ) {
        benefits.items.forEach { benefit ->
            BenefitItem(
                benefit = benefit,
                accentColor = loyaltyColor
            )
        }
    }
}

/**
 * Individual benefit item with icon and description.
 *
 * Displays a single benefit as a horizontal row with a colored icon on the left
 * and description text on the right.
 *
 * @param modifier [Modifier] applied to the benefit item row.
 * @param benefit The [CreditCardBenefit] data containing icon and description.
 * @param accentColor The color to apply to the benefit icon.
 */
@Composable
private fun BenefitItem(
    modifier: Modifier = Modifier,
    benefit: CreditCardBenefit,
    accentColor: Color
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val textStyles = LocalBonvoyTextStyles.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.space_large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = benefit.iconRes),
            contentDescription = null,
            modifier = Modifier.size(BENEFIT_ICON_SIZE.dp),
            tint = accentColor
        )
        Text(
            text = benefit.description,
            style = textStyles.textBodyXSmall,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Data class representing a single credit card benefit.
 *
 * Used within [CreditCardBenefits] to display benefit items in the accordion's expanded section.
 *
 * @property iconRes Drawable resource ID for the benefit icon (e.g., star, clock).
 * @property description Description text explaining the benefit.
 */
data class CreditCardBenefit(
    @get:DrawableRes val iconRes: Int,
    val description: String
)

/**
 * Immutable wrapper class for a list of credit card benefits.
 *
 * Marked with [@Immutable] to ensure Compose stability and prevent unnecessary recompositions.
 * Use the [of] factory method for convenient construction from vararg items.
 *
 * @property items List of [CreditCardBenefit] items to display in the accordion.
 *
 * @see CreditCardBenefit
 */
@Immutable
data class CreditCardBenefits(
    val items: List<CreditCardBenefit>
) {
    companion object {
        /**
         * Creates a [CreditCardBenefits] instance from vararg items.
         *
         * @param items Variable number of [CreditCardBenefit] items.
         * @return A new [CreditCardBenefits] instance containing the provided items.
         */
        fun of(vararg items: CreditCardBenefit): CreditCardBenefits {
            return CreditCardBenefits(items.toList())
        }
    }
}
