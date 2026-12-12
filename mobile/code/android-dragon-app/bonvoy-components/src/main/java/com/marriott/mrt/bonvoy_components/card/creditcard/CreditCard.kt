package com.marriott.mrt.bonvoy_components.card.creditcard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens

private const val bonvoyBrilliantImageUrl =
    "https://www.marriott.com/content/dam/marriott-digital/global/partner-logo/en_us/logo/internal/assets/bonvoy-cobrand-briliant-dsktptab-33555.png"

/**
 * Previews all credit card card variants in a scrollable column.
 *
 * This internal preview composable displays all credit card card variants including:
 * - Large cards ([CreditCardCardLarge])
 * - Small cards ([CreditCardCardSmallVerticalSide], [CreditCardCardSmallHorizontalBottom])
 * - Accordion cards ([CreditCardCardAccordion])
 */
@Composable
internal fun PreviewCreditCardCards() {
    val dimens = LocalBonvoyGeneralDimens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = dimens.space_xlarge),
        verticalArrangement = Arrangement.spacedBy(dimens.space_large),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PreviewCreditCardCardsLarge(bonvoyBrilliantImageUrl)
        PreviewCreditCardCardsSmall(bonvoyBrilliantImageUrl)
        PreviewCreditCardCardsAccordion(bonvoyBrilliantImageUrl)
    }
}

/**
 * Displays the image from either a URL or drawable resource.
 *
 * If [imageUrl] is provided, it takes precedence
 * over [imageRes]. If neither is provided, nothing is rendered.
 *
 * @param modifier [Modifier] applied to the image.
 * @param imageUrl URL for the credit card image. Takes precedence over [imageRes].
 * @param imageRes Drawable resource ID for the credit card image fallback.
 * @param contentDescription Accessibility content description for the image.
 */
@Composable
internal fun AdaptiveImage(
    modifier: Modifier = Modifier,
    imageUrl: String?,
    @DrawableRes imageRes: Int?,
    contentDescription: String?
) {
    when {
        imageUrl != null -> {
            DynamicImage(
                modifier = modifier,
                url = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit
            )
        }

        imageRes != null -> {
            Image(
                modifier = modifier,
                painter = painterResource(id = imageRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit
            )
        }
    }
}
