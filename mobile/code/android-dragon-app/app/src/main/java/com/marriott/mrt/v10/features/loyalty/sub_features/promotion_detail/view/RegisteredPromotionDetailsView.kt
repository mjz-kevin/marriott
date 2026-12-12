package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.ui.common.views.AnnotatedText
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getAccountMemberGradient
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredPromotionDetailState
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredPromotionDetailViewModel
import kotlin.math.max

@Composable
fun RegisteredPromotionDetailsView(viewModel: RegisteredPromotionDetailViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    RegisteredPromotionDetailsViewContent(
            state = state, viewModel::onBackClicked, viewModel::onSharePromotions
    )
}

@Composable
fun RegisteredPromotionDetailsViewContent(
        state: RegisteredPromotionDetailState, onBackClicked: () -> Unit,
        onSharePromotions: () -> Unit
) {
    CollapsibleHeaderLayout(
            title = state.promotionDetailTitle ?: "", onLeftIconClicked = onBackClicked,
            rightActions = {
                Icon(painter = painterResource(id = R.drawable.ic_share_10),
                     contentDescription = stringResource(
                             id = R.string.ACTIONABLE_SHARE_ADA
                     ), modifier = Modifier.clickable { onSharePromotions() })
            }) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(colors.contentBackground)
        ) {
            Column(
                    Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = generalDimens.space_xxlarge)
                            .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                        text = state.promotionDetailSubTitle ?: "", type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        modifier = Modifier
                                .padding(top = generalDimens.space_demi_xlarge)
                                .padding(horizontal = generalDimens.space_xlarge)
                )
                state.promotionDetailImageUrl?.let {
                    DynamicImage(
                            url = state.promotionDetailImageUrl,
                            loadingDrawable = R.drawable.mbop_default_01,
                            errorDrawable = R.drawable.error_image_10,
                            contentDescription = state.promotionDetailImageADA,
                            modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(top = generalDimens.space_xlarge)
                                    .height(210.dp)
                                    .fillMaxWidth(),
                            contentScale = ContentScale.Crop
                    )
                }
                if (state.shouldDisplayPromotionDetailBody) {
                    state.promotionDetailBody?.let {
                        AnnotatedText(
                                html = state.promotionDetailBody,
                                style = R.style.Text_Body_Small,
                                modifier = Modifier
                                        .padding(top = generalDimens.space_xlarge)
                                        .padding(horizontal = generalDimens.space_xlarge)

                        )
                        Divider(Modifier.padding(top = generalDimens.space_demi_xlarge).padding(horizontal = generalDimens.space_xlarge))
                    }
                }
                state.promotionDetailSubBody?.let {
                    AnnotatedText(
                            html = state.promotionDetailSubBody,
                            htmlFlag = Html.FROM_HTML_SEPARATOR_LINE_BREAK_PARAGRAPH,
                            htmlBaseUrl = state.promotionBaseUrl,
                            style = R.style.Text_Body_Small_Alternate,
                            modifier = Modifier.padding(top = generalDimens.space_demi_xlarge).padding(horizontal = generalDimens.space_xlarge)
                    )
                }
            }
            Column(
                    Modifier
                            .fillMaxWidth()
                            .padding(
                                    horizontal = generalDimens.space_xlarge,
                                    vertical = generalDimens.space_large
                            )
            ) {
                state.promotionNoOfStays?.let {
                    Text(
                            text = it, type = Text.Type.OVERLINE, textSize = Text.Size.LARGE,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier.padding(top = generalDimens.space_large)
                    )
                }
                PromoProgressBar(
                        progress = state.promotionDetailHurdleAchieved ?: 0,
                        max = state.promotionDetailMaxHurdle ?: 0,
                        progressGradient = state.rewardLevelType?.getAccountMemberGradient(),
                        modifier = Modifier.padding(top = generalDimens.space_medium)
                )
                if (state.promotionDetailIsProgressTracked) {
                    state.promotionDetailEarnedPointsTitle?.let {
                        Text(
                                text = stringResource(state.promotionDetailEarnedPointsTitle),
                                type = Text.Type.OVERLINE,
                                textSize = Text.Size.LARGE,
                                colorType = Text.ColorType.ALTERNATE,
                                modifier = Modifier.padding(top = generalDimens.space_large)
                        )
                    }
                    Text(
                            text = state.promotionDetailEarnedPoints ?: "",
                            type = Text.Type.NUMERIC,
                            textSize = Text.Size.SMALL,
                            modifier = Modifier.padding(top = generalDimens.space_medium)
                    )
                }
                if (state.isGlobalPromotion) {
                    Text(
                            text = stringResource(id = R.string.PROMOTIONS_ELITE_NIGHTS_CREDIT),
                            type = Text.Type.OVERLINE,
                            textSize = Text.Size.LARGE,
                            modifier = Modifier.padding(
                                    top = generalDimens.space_large, end = generalDimens.space_large
                            )
                    )
                    Text(
                            text = state.promotionDetailHurdleAchievedString ?: "",
                            type = Text.Type.NUMERIC,
                            textSize = Text.Size.SMALL,
                            modifier = Modifier.padding(top = generalDimens.space_small)
                    )
                }
            }
        }
    }
}

@Composable
fun PromoProgressBar(
        progress: Int, max: Int, progressGradient: Brush?, modifier: Modifier = Modifier
) {
    Box(
            modifier
                    .fillMaxWidth()
                    .height(8.dp)
    ) {
        Box(
                Modifier
                        .fillMaxSize()
                        .background(
                                BonvoyTheme.colors.progressBarGradient, RoundedCornerShape(4.dp)
                        )
        ) {
            Box(
                    Modifier
                            .fillMaxWidth(progress.toFloat() / max(max, 1))
                            .fillMaxHeight()
                            .applyIf(progressGradient != null) {
                                background(progressGradient!!, RoundedCornerShape(4.dp))
                            })
        }
    }
}

@Preview
@Composable
fun RegisteredPromotionDetailsViewPreview() {
    BonvoyTheme {
        RegisteredPromotionDetailsViewContent(
                state = RegisteredPromotionDetailState(
                        promotionDetailSubTitle = "Fast-Track Your Status. Plus, Bonus Points Each Night",
                        promotionNoOfStays = "77 Nights Maximum",
                        promotionDetailTitle = "Earn 1,000 bonus points and 1 bonus Elite Night Credit each night.",
                        shouldDisplayPromotionDetailBody = true,
                        promotionDetailBody = "Register by December 31, 2019.\n" + "Stay twice to earn 2,000 bonus points.\n" + "Two to three days after your second qualifying stay has been posted, you’ll automatically unlock an additional offer with Unlock More. Your additional offer will appear in your online member account and you’ll recieve an email with offer details.",
                        promotionDetailEarnedPointsTitle = R.string.BONUS_POINTS_EARNED,
                        promotionDetailEarnedPoints = "4000",
                        promotionDetailImageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/dm-static-renditions/mc/apec/hws/b/bthmc/en_us/photo/unlimited/assets/mc-bthmc-altitude-rooftop-exterior-26517-feature-hor.jpg",
                        isGlobalPromotion = true,
                        promotionDetailIsProgressTracked = true,
                        promotionDetailHurdleAchievedString = "4000",
                        promotionDetailHurdleAchieved = 50,
                        promotionDetailMaxHurdle = 100,
                        rewardLevelType = RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER
                ),
                {},
                {}
        )
    }
}