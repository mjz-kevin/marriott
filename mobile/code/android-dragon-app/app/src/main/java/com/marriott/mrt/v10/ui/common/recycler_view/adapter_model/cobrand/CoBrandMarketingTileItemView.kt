package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import android.view.View
import androidx.annotation.DimenRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun CoBrandMarketingTileItemView(item: CoBrandMarketingTileItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    CoBrandMarketingTileItemViewContent(
        item.paddingTop,
        item.isTopDividerVisible,
        item.headlineText ?: "",
        item.bodyText ?: "",
        item.grandTotalString ?: "",
        item.statementCreditLabel ?: "",
        item.statementCreditString ?: "",
        item.totalAfterStatementCreditLabel ?: "",
        item.totalAfterStatementCreditString ?: "",
        item.callToActionText ?: "",
        item.termsAndConditions ?: "",
        modifier,
        item.imageUrl,
        item.eGiftCardVisibility,
        onClick
    )
}

@Composable
fun CoBrandMarketingTileItemViewContent(
    @DimenRes paddingTop: Int,
    isTopDividerVisible: Boolean,
    headlineText: String,
    bodyText: String,
    grandTotal: String,
    statementCreditLabel: String,
    statementCreditText: String,
    totalAfterCreditLabel: String,
    totalAfterCreditText: String,
    ctaText: String,
    termsAndConditions: String,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    eGiftCardVisibility: Int,
    onClick: () -> Unit
) {

    Column(
        modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(id = paddingTop)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isTopDividerVisible) {
            Divider()
        }
        Box {
            Card(
                type = Card.Type.TYPE_1, modifier = Modifier.padding(
                top = generalDimens.space_xlarge, bottom = generalDimens.space_demi_xlarge
            )
            ) {
                Column(
                    Modifier.padding(
                        start = generalDimens.space_demi_xlarge,
                        end = generalDimens.space_demi_xlarge, top = 79.dp,
                        bottom = generalDimens.space_demi_xlarge
                    ), horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = headlineText, type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE, textAlign = TextAlign.Center,
                    )
                    Text(
                        text = bodyText, type = Text.Type.BODY, textSize = Text.Size.SMALL,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = generalDimens.space_medium)
                    )
                    if (eGiftCardVisibility == View.VISIBLE) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = stringResource(
                                    id = R.string.TOTAL_BEFORE_STATEMENT_CREDIT_LABEL
                                ), type = Text.Type.BODY, textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE,
                                modifier = Modifier.padding(
                                    top = generalDimens.space_large,
                                    end = generalDimens.space_small
                                )
                            )
                            Text(
                                text = grandTotal, type = Text.Type.BODY,
                                textSize = Text.Size.SMALL,
                                modifier = Modifier.padding(top = generalDimens.space_large)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = statementCreditLabel, type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE,
                                modifier = Modifier.padding(
                                    top = generalDimens.space_medium,
                                    end = generalDimens.space_small
                                )
                            )
                            Text(
                                text = statementCreditText, type = Text.Type.BODY,
                                textSize = Text.Size.SMALL,
                                modifier = Modifier.padding(top = generalDimens.space_medium)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = totalAfterCreditLabel, type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.MEDIUM, modifier = Modifier.padding(
                                top = generalDimens.space_medium,
                                end = generalDimens.space_small
                            )
                            )
                            Text(
                                text = totalAfterCreditText, type = Text.Type.PRICE_SAVINGS,
                                textSize = Text.Size.MEDIUM,
                                modifier = Modifier.padding(top = generalDimens.space_medium)
                            )
                        }
                    }
                    PrimaryButton(
                        type = PrimaryButton.Type.SMALL, label = ctaText,
                        modifier = Modifier.padding(
                            top = generalDimens.space_large,
                            start = generalDimens.space_large,
                            end = generalDimens.space_large
                        ), onClick = onClick
                    )
                    if (eGiftCardVisibility == 0) {
                        Text(
                            text = termsAndConditions, type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL, colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier.padding(top = generalDimens.space_large),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            imageUrl?.let {
                DynamicImage(
                    url = imageUrl, contentDescription = "",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = generalDimens.space_medium)
                        .size(150.dp, 94.dp)
                        .shadow(elevation = generalDimens.shadow_03)

                )
            }
        }
    }
}

@Preview
@Composable
fun CoBrandMarketingTileItemPreview() {
    BonvoyTheme {
        CoBrandMarketingTileItemViewContent(
            paddingTop = R.dimen.space_medium,
            isTopDividerVisible = false,
            headlineText = "Earn 75,000 Points",
            bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
            grandTotal = "513.54 USD",
            statementCreditLabel = "Statement credit",
            statementCreditText = "-250.00 USD",
            totalAfterCreditLabel = "Total after credit",
            totalAfterCreditText = "263.54 USD",
            ctaText = stringResource(id = R.string.LEARN_MORE),
            termsAndConditions = "*Total for stay and statement credit may post on separate statements",
            eGiftCardVisibility = 0,
            onClick = {}
        )
    }
}