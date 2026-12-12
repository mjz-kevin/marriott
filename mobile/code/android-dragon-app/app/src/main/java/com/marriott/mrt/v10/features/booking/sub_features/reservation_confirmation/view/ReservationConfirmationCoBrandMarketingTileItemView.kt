package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import android.view.View
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem

@Composable
fun ReservationConfirmationCoBrandMarketingTileItemView(
    item: CoBrandMarketingTileItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(item.paddingTop))
            .padding(
                start = generalDimens.space_demi_xlarge,
                end = generalDimens.space_demi_xlarge,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (item.isTopDividerVisible) {
            Divider()
        }
        Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
        val cardShape = RoundedCornerShape(generalDimens.border_radius_card_default)
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_xlarge)
                    .background(colors.cardBackground, cardShape)
                    .border(
                        width = generalDimens.border_width_thin,
                        color = colors.cardBorderDefault,
                        shape = cardShape,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ReservationConfirmationCoBrandMarketingCardBody(
                    item = item,
                    onClick = onClick,
                )
            }
            item.imageUrl?.let { imageUrl ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = generalDimens.space_medium)
                        .shadow(
                            elevation = generalDimens.shadow_03,
                            shape = RoundedCornerShape(generalDimens.border_radius_lg),
                        ),
                ) {
                    CoBrandMarketingImage(
                        imageUrl = imageUrl,
                        modifier = Modifier.size(150.dp, 94.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReservationConfirmationCoBrandMarketingCardBody(
    item: CoBrandMarketingTileItem,
    onClick: () -> Unit,
) {
    Column(
        Modifier.padding(
            start = generalDimens.space_demi_xlarge,
            end = generalDimens.space_demi_xlarge,
            top = 79.dp,
            bottom = generalDimens.space_demi_xlarge,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = item.headlineText.orEmpty(),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
            textAlign = TextAlign.Center,
        )
        Text(
            text = item.bodyText.orEmpty(),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = generalDimens.space_medium),
        )
        if (item.eGiftCardVisibility == View.VISIBLE) {
            ReservationConfirmationCoBrandPricingRow(
                label = stringResource(id = R.string.TOTAL_BEFORE_STATEMENT_CREDIT_LABEL),
                value = item.grandTotalString.orEmpty(),
                labelType = Text.Type.BODY,
                labelSize = Text.Size.X_SMALL,
                valueSize = Text.Size.SMALL,
                labelColorType = Text.ColorType.ALTERNATE,
                topPadding = generalDimens.space_large,
            )
            ReservationConfirmationCoBrandPricingRow(
                label = item.statementCreditLabel.orEmpty(),
                value = item.statementCreditString.orEmpty(),
                labelType = Text.Type.BODY,
                labelSize = Text.Size.X_SMALL,
                valueSize = Text.Size.SMALL,
                labelColorType = Text.ColorType.ALTERNATE,
                topPadding = generalDimens.space_medium,
            )
            ReservationConfirmationCoBrandPricingRow(
                label = item.totalAfterStatementCreditLabel.orEmpty(),
                value = item.totalAfterStatementCreditString.orEmpty(),
                labelType = Text.Type.SUB_TITLE,
                labelSize = Text.Size.MEDIUM,
                valueType = Text.Type.PRICE_SAVINGS,
                valueSize = Text.Size.MEDIUM,
                topPadding = generalDimens.space_medium,
            )
        }
        PrimaryButton(
            type = PrimaryButton.Type.SMALL,
            label = item.callToActionText.orEmpty(),
            modifier = Modifier.padding(
                top = generalDimens.space_large,
                start = generalDimens.space_large,
                end = generalDimens.space_large,
            ),
            onClick = onClick,
        )
        if (item.eGiftCardVisibility == View.VISIBLE) {
            Text(
                text = item.termsAndConditions.orEmpty(),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.padding(top = generalDimens.space_large),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ReservationConfirmationCoBrandPricingRow(
    label: String,
    value: String,
    labelType: Text.Type,
    labelSize: Text.Size,
    valueSize: Text.Size,
    topPadding: Dp,
    labelColorType: Text.ColorType = Text.ColorType.DEFAULT,
    valueType: Text.Type = Text.Type.BODY,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            type = labelType,
            textSize = labelSize,
            colorType = labelColorType,
            modifier = Modifier.padding(
                top = topPadding,
                end = generalDimens.space_small,
            ),
        )
        Text(
            text = value,
            type = valueType,
            textSize = valueSize,
            modifier = Modifier.padding(top = topPadding),
        )
    }
}

@Composable
private fun CoBrandMarketingImage(
    imageUrl: String,
    modifier: Modifier = Modifier,
) {
    val imageModifier = modifier.clip(RoundedCornerShape(generalDimens.border_radius_lg))

    if (LocalInspectionMode.current) {
        Image(
            painter = painterResource(R.drawable.default_image_blank_10),
            contentDescription = "",
            modifier = imageModifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        DynamicImage(
            url = imageUrl,
            contentDescription = "",
            modifier = imageModifier,
            loadingDrawable = R.drawable.ic_gray_loading,
            errorDrawable = R.drawable.default_image_blank_10,
            contentScale = ContentScale.Crop,
        )
    }
}

@MrtPreview
@Composable
private fun ReservationConfirmationCoBrandMarketingTileItemPreview() {
    BonvoyTheme {
        ReservationConfirmationCoBrandMarketingTileItemView(
            item = CoBrandMarketingTileItem(
                adobeTargetKey = "preview-cobrand",
                analyticsName = "preview-cobrand",
                category = "cobrand",
                metaTags = "preview",
                headlineText = "Earn 75,000 Points",
                bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
                imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/SHATJ/shatj-exterior-0024-hor-clsc.jpg",
                callToActionText = stringResource(id = R.string.LEARN_MORE),
                destinationUrl = "https://www.marriott.com/credit-cards.mi",
                imageAltTag = "Marriott Bonvoy credit card",
                grandTotalString = "513.54 USD",
                statementCreditLabel = "Statement credit",
                statementCreditString = "-250.00 USD",
                totalAfterStatementCreditLabel = "Total after credit",
                totalAfterStatementCreditString = "263.54 USD",
                termsAndConditions = "*Total for stay and statement credit may post on separate statements",
                event = {},
                analytics = null,
            ),
            onClick = {},
        )
    }
}
