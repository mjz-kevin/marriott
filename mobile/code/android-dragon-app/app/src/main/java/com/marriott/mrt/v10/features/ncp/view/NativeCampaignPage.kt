package com.marriott.mrt.v10.features.ncp.view

import android.content.res.Configuration
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SquareButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.networking.dem.response.CallToAction
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.core.networking.dem.response.TermsAndConditions
import com.marriott.mrt.v10.features.ncp.CardContent
import com.marriott.mrt.v10.features.ncp.CardContent.Companion.TYPE_BANNER_CARD
import com.marriott.mrt.v10.features.ncp.CardContent.Companion.TYPE_GRID_CARD
import com.marriott.mrt.v10.features.ncp.CardTile
import com.marriott.mrt.v10.features.ncp.view_model.NativeCampaignViewModel

@Composable
fun NativeCampaignPage(viewModel: NativeCampaignViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    if (state.isLoading) {
        NativeCampaignSkeletonView(viewModel, modifier)
    } else {
        val content = state.campaignContent
        NativeCampaignView(
                modifier = modifier,
                heroImages = content?.heroBanner?.mapNotNull { it?.image }.orEmpty(),
                headline = content?.headline.orEmpty(),
                body = content?.body,
                contents = content?.content.orEmpty(),
                termsAndConditions = content?.termsAndConditions,
                callToAction = content?.callToAction,
                onCardClick = remember { viewModel::onCardClick },
                onCardImpression = remember { viewModel::onCardImpression },
                onTermsAndConditionClick = remember { viewModel::onTermsAndConditionClick },
                onCallToActionClick = remember { viewModel::onCallToActionClick },
                onCloseClick = remember { viewModel::onCloseClick }
        )
    }
}

@Composable
private fun NativeCampaignView(
        heroImages: List<String>,
        headline: String,
        body: String?,
        contents: List<CardContent>,
        termsAndConditions: List<TermsAndConditions>?,
        callToAction: CallToAction?,
        modifier: Modifier = Modifier,
        onCardClick: (data: CardTile) -> Unit = {},
        onCardImpression: (data: CardTile) -> Unit = {},
        onTermsAndConditionClick: (TermsAndConditions) -> Unit = {},
        onCallToActionClick: (CallToAction) -> Unit = {},
        onCloseClick: () -> Unit = {},
) {
    Box(
            modifier = modifier.fillMaxSize()
    ) {
        Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = BonvoyTheme.colors.baseBackground)
        ) {
            LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
            ) {
                item {
                    HeroBannerCarousel(heroImages)
                }

                item {
                    Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))
                }

                item {
                    Column(
                            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large),
                            modifier = Modifier
                                .padding(horizontal = generalDimens.space_large)
                                .fillMaxWidth()
                    ) {
                        Text(
                                text = headline,
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.LARGE,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                        )
                        if (body != null) {
                            Text(
                                    text = body,
                                    type = Text.Type.BODY,
                                    textSize = Text.Size.SMALL,
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
                }

                items(contents.size) {
                    if (it != 0) {
                        Spacer(modifier = Modifier.height(generalDimens.space_large))
                    }
                    CardSection(contents[it], onCardClick, onCardImpression)
                }

                if (termsAndConditions != null) {
                    item {
                        Column(
                                modifier = Modifier
                                    .padding(generalDimens.space_large)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            termsAndConditions.forEach { termsAndCond ->
                                TextButton(
                                        termsAndCond.headline.orEmpty(),
                                        rightIcon = R.drawable.ic_forward_arrow_10,
                                        modifier = Modifier
                                            .padding(horizontal = generalDimens.space_large)
                                            .padding(bottom = generalDimens.space_small)
                                ) {
                                    onTermsAndConditionClick(termsAndCond)
                                }
                            }
                        }
                    }
                }
            }

            //Footer
            if (callToAction != null) {
                Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                bottom = generalDimens.space_xlarge
                            ),
                        verticalArrangement = Arrangement.Center
                ) {
                    Divider()
                    Spacer(modifier = Modifier.height(generalDimens.space_large))
                    PrimaryButton(
                        label = callToAction.copy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = generalDimens.space_xlarge)
                    ) {
                        onCallToActionClick(callToAction)
                    }
                }
            }
        }
        Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = generalDimens.space_large)
                    .padding(top = generalDimens.space_large)
        ) {
            Spacer(Modifier.weight(1f))
            SquareButton(
                    icon = R.drawable.ic_close
            ) {
                onCloseClick()
            }
        }
    }
}

@Composable
private fun NativeCampaignPagePreviewWrap() {
    val contentList = listOf(
            CardContent(
                    type = TYPE_BANNER_CARD,
                    sectionName = "banner section",
                    cards = (0..1).map {
                        CardTile(
                                image = "https://cache.marriott.com.cn/content/dam/marriott-renditions/UKYRZ/ukyrz-exterior-0016-hor-wide.jpg",
                                headline = "卡片标题 $it",
                                body = "文字描述 $it",
                                label = "文字标签 $it",
                                destination = "/summer-sale",
                                tracking = TargetTracking(
                                        analyticsName = "summer_sale_banner",
                                        analyticsCategory = "promotion",
                                        metaTags = "summer,sale,discount"
                                )
                        )
                    }), CardContent(
            type = TYPE_GRID_CARD,
            sectionName = "grid section",
            cards = (0..3).map {
                CardTile(
                        image = "https://cache.marriott.com.cn/content/dam/marriott-renditions/UKYRZ/ukyrz-exterior-0016-hor-wide.jpg",
                        headline = "上海静安瑞吉酒店 $it",
                        destination = "/products/headphones",
                        tracking = TargetTracking(
                                analyticsName = "summer_sale_banner",
                                analyticsCategory = "promotion",
                                metaTags = "summer,sale,discount"
                        )
                )
            })
    )

    BonvoyTheme {
        NativeCampaignView(
                heroImages = listOf(
                        "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                        "https://cache.marriott.com/is/image/marriotts7prod/pdt-Beyonce-1x1-674237159602877:Square",
                        "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                        "https://cache.marriott.com/is/image/marriotts7prod/pdt-Beyonce-1x1-674237159602877:Square",
                        "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg"
                ),
                headline = "Headline",
                body = "Text Body",
                contents = contentList,
                termsAndConditions = listOf(
                        TermsAndConditions(
                                headline = "Term & Conditions", "https://www.google.com"
                        ),
                        TermsAndConditions(
                                headline = "Term & Conditions", "https://www.google.com"
                        )
                ),
                callToAction = CallToAction(
                        "Click", "https://www.google.com", TargetTracking(
                        analyticsName = "summer_sale_banner",
                        analyticsCategory = "promotion",
                        metaTags = "summer,sale,discount"
                )
                ),
                modifier = Modifier.fillMaxSize(),
                onCardClick = {},
                onTermsAndConditionClick = {},
                onCallToActionClick = {},
                onCloseClick = {}
        )
    }
}

@Preview(heightDp = 1200, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun NativeCampaignPagePreview() {
    NativeCampaignPagePreviewWrap()
}

@Preview(heightDp = 1200, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun NativeCampaignPageDarkPreview() {
    NativeCampaignPagePreviewWrap()
}

