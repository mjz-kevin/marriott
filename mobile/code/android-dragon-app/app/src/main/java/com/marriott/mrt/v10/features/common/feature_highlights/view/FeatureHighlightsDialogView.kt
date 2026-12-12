package com.marriott.mrt.v10.features.common.feature_highlights.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.FeatureHighlightsState
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.FeatureHighlightsViewModel
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.adapter_model.FeatureHighlightsItem
import kotlinx.coroutines.launch

@Composable
fun FeatureHighlightsDialogView(viewModel: FeatureHighlightsViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    FeatureHighlightsDialogViewContent(
            state = state, onCloseClick = viewModel::onClickBack,
            onNextClick = viewModel::onClickNext,
            onScroll = viewModel::handleItemScroll
    )
}

@Composable
fun FeatureHighlightsDialogViewContent(
        state: FeatureHighlightsState,
        onCloseClick: () -> Unit,
        onNextClick: (Int) -> Unit,
        onScroll: (Int) -> Unit
) {
    val pagerState = rememberPagerState { state.featureHighlightsItems.size }
    val coroutine = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        onScroll(pagerState.currentPage)
    }

    BottomSheet(
            title = stringResource(id = R.string.FEATURE_HIGHLIGHTS_TITLE),
            onDismiss = onCloseClick,
            modifier = Modifier.fillMaxSize()
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .padding(horizontal = generalDimens.space_xlarge),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    key = { index ->
                        state.featureHighlightsItems[index].lottieAnimationResId ?: index
                    },
                    verticalAlignment = Alignment.Top,
                    beyondViewportPageCount = 0
            ) { page ->
                FeatureHighlightsItemView(
                        item = state.featureHighlightsItems[page],
                        playAnimation = page == pagerState.currentPage
                )
            }
            Divider(Modifier.padding(bottom = generalDimens.space_large))
            CarouselIndicator(
                    itemCount = state.featureHighlightsItems.size,
                    pagerState = pagerState,
                    indicatorIcon = { selected ->
                        Box(Modifier
                                    .size(if (selected) 7.dp else 5.dp)
                                    .applyIf(!selected) {
                                        graphicsLayer { alpha = 0.7f }
                                    }
                                    .background(
                                            colors.baseBackgroundInverse,
                                            RoundedCornerShape(50)
                                    ))
                    },
                    modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = generalDimens.space_demi_xlarge)
            )
            PrimaryButton(
                    label = stringResource(id = state.nextTextResId),
                    modifier = Modifier.padding(bottom = generalDimens.space_demi_xlarge)
            ) {
                onNextClick(pagerState.currentPage)
                if (pagerState.currentPage != state.featureHighlightsItems.lastIndex) {
                    coroutine.launch {
                        pagerState.scrollToPage(pagerState.currentPage + 1)
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureHighlightsItemView(item: FeatureHighlightsItem, playAnimation: Boolean = true) {
    var isPlaying by remember { mutableStateOf(playAnimation) }

    LaunchedEffect(playAnimation) {
        isPlaying = playAnimation
    }

    Column(Modifier.padding(top = 20.dp, bottom = generalDimens.space_xlarge)) {
        item.lottieAnimationResId?.let {
            val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(item.lottieAnimationResId)
            )
            val animationState by animateLottieCompositionAsState(
                    composition = composition,
                    isPlaying = isPlaying,
                    restartOnPlay = true,
            )

            LaunchedEffect(animationState) {
                if (animationState == 1f) {
                    isPlaying = false
                }
            }
            Box(
                    Modifier
                            .padding(bottom = 20.dp)
                            .fillMaxWidth()
                            .fillMaxHeight(.6f)
            ) {
                LottieAnimation(
                        composition = composition,
                        progress = { animationState },
                        contentScale = ContentScale.Inside,
                        modifier = Modifier
                                .align(Alignment.Center)
                )
            }
        }
        item.titleResId?.let {
            Text(
                    text = stringResource(item.titleResId),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.X_LARGE,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                            .fillMaxWidth()
            )
        }
        item.messageResId?.let {
            Text(
                    text = stringResource(item.messageResId),
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = generalDimens.space_medium)
            )
        }
    }
}

@Preview
@Composable
fun FeatureHighlightsDialogViewPreview() {
    BonvoyTheme {
        Column {
            FeatureHighlightsDialogViewContent(state = FeatureHighlightsState(), {}, {}, {})
        }
    }
}