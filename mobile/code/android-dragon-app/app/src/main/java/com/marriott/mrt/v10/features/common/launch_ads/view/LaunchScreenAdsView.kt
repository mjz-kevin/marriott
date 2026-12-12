package com.marriott.mrt.v10.features.common.launch_ads.view

import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.OverlayButton
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.darkTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBrandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyGradientColors
import com.marriott.mrt.bonvoy_components.theme.brand.BrandColorOverrides
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.features.common.launch_ads.view_model.LaunchScreenAdsViewModel
import com.marriott.mrt.v10.features.common.launch_ads.view_model.LaunchScreenAdsViewState
import com.marriott.mrt.v10.features.common.launch_ads.view_model.LaunchScreenAdsViewState.LayoutTemplate.FULL_SCREEN_CENTER_ALIGN
import com.marriott.mrt.v10.features.common.launch_ads.view_model.LaunchScreenAdsViewState.LayoutTemplate.LOGO
import kotlinx.coroutines.delay


@Composable
fun LaunchScreenAdsView(viewModel: LaunchScreenAdsViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    LaunchScreenAdsViewContent(
        state = state,
        onSkip = viewModel::onSkipClicked,
        onNavigateToWeb = viewModel::onNavigateToWebClicked,
    )
}

@Composable
fun LaunchScreenAdsViewContent(
    state: LaunchScreenAdsViewState,
    onSkip: () -> Unit,
    onNavigateToWeb: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Column {
            LaunchScreenMainContent(
                state = state,
                onSkip = onSkip,
                onNavigateToWeb = onNavigateToWeb,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            if (state.layoutHint == LOGO) {
                LaunchScreenLogoContent(
                    bonvoyLogo = state.bonvoyLogo,
                    logoUrl = state.logoUrl.nullIfEmpty(),
                    darkModeLogoUrl = state.darkModeLogoUrl.nullIfEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        LaunchAdsLogoAnimation()
    }
}

@Composable
private fun LaunchScreenMainContent(
    state: LaunchScreenAdsViewState,
    onSkip: () -> Unit,
    onNavigateToWeb: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        state.imageUrl?.let {
            DynamicImage(
                url = state.imageUrl,
                needMapUrl = false,
                contentDescription = null,
                contentScale = ContentScale.FillHeight,
                modifier = Modifier.fillMaxSize()
            )
            if (state.headlineText.isNotBlank() || state.bodyText.isNotBlank() || state.ctaText.isNotBlank()) {
                Box(
                    Modifier
                        .height(if (state.layoutHint == LOGO) 185.dp else 234.dp)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(StaticBonvoyGradientColors.gradient_default)
                        )
                        .align(Alignment.BottomCenter)
                )
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = generalDimens.space_demi_large)
                .padding(horizontal = generalDimens.space_xlarge),
        ) {
            if (state.showAdsLabel) {
                Text(
                    text = stringResource(R.string.LAUNCH_ADS_AD_LABLE_TEXT),
                    type = Text.Type.BODY,
                    textSize = Text.Size.XX_SMALL,
                    colorType = Text.ColorType.CUSTOM(colors.defaultTextInverse),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.TopStart),
                )
            }
            OverlayButton(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = generalDimens.space_medium),
                label = state.countDownText,
            ) {
                onSkip()
            }
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.Start,
        ) {
            if (state.headlineText.isNotBlank()) {
                Text(
                    text = state.headlineText,
                    type = Text.Type.TITLE,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.CUSTOM(colors.defaultTextInverse),
                    textAlign = if (state.layoutHint == FULL_SCREEN_CENTER_ALIGN) TextAlign.Center else null,
                    shadow = Shadow(
                        color = colors.shadow03,
                        offset = Offset(x = 0f, y = 4f),
                        blurRadius = 14f,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(bottom = generalDimens.space_medium),
                )
            }
            if (state.bodyText.isNotBlank()) {
                Text(
                    text = state.bodyText,
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    colorType = Text.ColorType.CUSTOM(colors.defaultTextInverse),
                    textAlign = if (state.layoutHint == FULL_SCREEN_CENTER_ALIGN) TextAlign.Center else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(bottom = generalDimens.space_xlarge)
                )
            }
            if (state.ctaText.isNotBlank()) {
                if (state.layoutHint == LOGO) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = generalDimens.app_margin)
                            .padding(bottom = generalDimens.space_xlarge)
                            .align(Alignment.CenterHorizontally)
                            .background(
                                color = StaticBonvoyColors.overlay_solid_inverse,
                                shape = RoundedCornerShape(50),
                            ),
                    ) {
                        TextButton(
                            padding = PaddingValues(
                                horizontal = generalDimens.space_large,
                                vertical = generalDimens.space_medium,
                            ),
                            label = state.ctaText,
                            rightIcon = R.drawable.ic_arrow_forward_10,
                            labelColor = colors.defaultTextInverse,
                        ) {
                            onNavigateToWeb()
                        }
                    }
                } else {
                    val colorOverrides = BrandColorOverrides(
                        background = StaticBonvoyColors.overlay_solid_inverse,
                        text = colors.defaultTextInverse,
                    )
                    CompositionLocalProvider(LocalBrandColorOverrides provides colorOverrides) {
                        PrimaryButton(
                            modifier = Modifier
                                .padding(horizontal = generalDimens.app_margin)
                                .padding(bottom = generalDimens.space_xxlarge)
                                .navigationBarsPadding(),
                            label = state.ctaText,
                        ) {
                            onNavigateToWeb()
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun LaunchScreenLogoContent(
    bonvoyLogo: Boolean,
    logoUrl: String?,
    darkModeLogoUrl: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.background(colors.contentBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
        if (bonvoyLogo) {
            Image(
                painter = painterResource(
                    if (darkTheme) R.drawable.ic_launch_ads_bonvoy_logo_dark else R.drawable.ic_launch_ads_bonvoy_logo_light
                ),
                contentDescription = null,
                contentScale = ContentScale.FillHeight,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
            )
        } else {
            logoUrl?.takeIf { darkTheme.not() }?.let {
                DynamicImage(
                    url = it,
                    needMapUrl = false,
                    contentDescription = null,
                    contentScale = ContentScale.FillHeight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                )
            }
            darkModeLogoUrl?.takeIf { darkTheme }?.let {
                DynamicImage(
                    url = it,
                    needMapUrl = false,
                    contentDescription = null,
                    contentScale = ContentScale.FillHeight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                )
            }
        }
        Spacer(
            modifier = Modifier
                .navigationBarsPadding()
                .height(generalDimens.space_xlarge),
        )
    }
}

@Composable
private fun BoxScope.LaunchAdsLogoAnimation() {
    var atEnd by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(true) }

    val animatedVector = AnimatedImageVector.animatedVectorResource(
        R.drawable.ic_marriott_full_logo_reveal_10
    )

    val vectorPainter = rememberAnimatedVectorPainter(animatedVector, atEnd = atEnd)

    LaunchedEffect(Unit) {
        atEnd = true
        val duration = animatedVector.totalDuration
        delay(duration.toLong())
        visible = false
    }
    if (visible) {
        Image(
            painter = vectorPainter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LaunchScreenAdsViewPreview() {
    BonvoyTheme {
        LaunchScreenAdsViewContent(
            state = LaunchScreenAdsViewState(
                layoutHint = LOGO,
                bonvoyLogo = true,
                countDownText = "跳过 3",
                ctaText = "立即前往",
                headlineText = "HeadlineText",
                bodyText = "BodyText",
                showAdsLabel = true,
            ),
            onSkip = {},
            onNavigateToWeb = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LaunchScreenMainContentPreview() {
    BonvoyTheme {
        LaunchScreenMainContent(
            state = LaunchScreenAdsViewState(
                layoutHint = LOGO,
                bonvoyLogo = true,
                countDownText = "跳过 3",
                ctaText = "立即前往",
                headlineText = "HeadlineText",
                bodyText = "BodyText",
                showAdsLabel = true,
            ),
            onSkip = {},
            onNavigateToWeb = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
