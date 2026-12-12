package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.ui.common.views.AnnotatedText
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.NewPromotionDetailState
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.NewPromotionDetailViewModel

@Composable
fun NewPromotionDetailsView(viewModel: NewPromotionDetailViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    NewPromotionDetailsViewContent(
            state, viewModel::onSharePromotions, viewModel::onRegisterClicked,
            viewModel::onBackClicked
    )
}

@Composable
private fun NewPromotionDetailsViewContent(
        state: NewPromotionDetailState, onSharePromotions: () -> Unit,
        onRegisterClicked: () -> Unit, onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            title = state.promotionDetailTitle ?: "", onLeftIconClicked = onUpClicked,
            rightActions = {
                Icon(
                        painterResource(R.drawable.ic_share_10), null,
                        Modifier.clickable { onSharePromotions() }.testTag("shareButton"))
            }) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
        ) {
            Column(
                    Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(top = BonvoyTheme.generalDimens.space_medium)
                            .padding(bottom = BonvoyTheme.generalDimens.space_medium)
            ) {
                Text(
                        state.promotionDetailSubTitle ?: "", Text.Type.SUB_TITLE, Text.Size.LARGE,
                        modifier = Modifier.padding(
                                horizontal = BonvoyTheme.generalDimens.space_xlarge
                        ).testTag("promoDescription")
                )
                state.promotionDetailImageUrl?.let { url ->
                    DynamicImage(
                            url, state.promotionDetailImageADA, Modifier
                            .padding(
                                    top = BonvoyTheme.generalDimens.space_demi_xlarge,
                                    bottom = BonvoyTheme.generalDimens.space_xlarge
                            )
                            .height(210.dp)
                            .fillMaxWidth()
                            .testTag("promoImage"),
                            contentScale = ContentScale.FillBounds,
                            errorDrawable = R.drawable.error_image_10
                    )
                }
                AnnotatedText(
                        state.promotionDetailBody ?: "",
                        htmlFlag = Html.FROM_HTML_SEPARATOR_LINE_BREAK_PARAGRAPH,
                        htmlBaseUrl = state.promotionBaseUrl,
                        style = R.style.Text_Body_Small,
                        modifier = Modifier.padding(
                                horizontal = BonvoyTheme.generalDimens.space_xlarge
                        )
                )
                Divider(
                        Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                )
                AnnotatedText(
                        state.promotionDetailSubBody ?: "",
                        modifier = Modifier.padding(
                                horizontal = BonvoyTheme.generalDimens.space_xlarge,
                                vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                        ), htmlFlag = Html.FROM_HTML_SEPARATOR_LINE_BREAK_PARAGRAPH,
                        htmlBaseUrl = state.promotionBaseUrl,
                        style = R.style.Text_Body_Small_Alternate_Inverse
                )
            }
            Divider()
            PrimaryButton(
                    label = stringResource(R.string.PROMOTIONS_BUTTON_REGISTER),
                    modifier = Modifier.padding(
                            horizontal = BonvoyTheme.generalDimens.space_xlarge,
                            vertical = BonvoyTheme.generalDimens.space_large
                    ).testTag("registerButton"),
                    enabled = !state.isRegistered
            ) {
                onRegisterClicked()
            }
        }
    }
}

@Preview
@Composable
private fun NewPromotionDetailsViewContentPreview() {
    BonvoyTheme {
        NewPromotionDetailsViewContent(NewPromotionDetailState(
                "Earn 2,000 Bonus Points",
                "Stay twice. Get 2,000 bonus points. Then unlock your next offer.",
                null, null, ""
        ), {}, {}, {})
    }
}