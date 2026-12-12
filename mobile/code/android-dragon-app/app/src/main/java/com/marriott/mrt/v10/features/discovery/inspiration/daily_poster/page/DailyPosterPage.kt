package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.OverlayButton
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

private const val BG_IMAGE_ASPECT_RATIO = 327f / 139f

@Composable
fun DailyPosterPage(
        modifier: Modifier = Modifier,
) {
    val viewModel: PosterViewModel = viewModel()
    val state by viewModel.posterState.collectAsState()
    when (state) {
        PosterUiState.Loading -> {
        }

        is PosterUiState.Success -> {
            val successState = state as PosterUiState.Success
            DailyPosterPage(
                    state = successState,
                    modifier = modifier,
                    onFavoriteClick = viewModel::onFavoriteClick,
                    onCtaClick = viewModel::onCtaClick,
                    onBackClick = viewModel::onBackClick
            )
        }

        else -> {}
    }
}

@Composable
fun DailyPosterPage(
        state: PosterUiState.Success,
        modifier: Modifier = Modifier,
        onFavoriteClick: () -> Unit,
        onCtaClick: (PosterUiState.Success) -> Unit,
        onBackClick: () -> Unit
) {
    Box(
            modifier = modifier
                .background(color = StaticBonvoyColors.base_10)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    start = BonvoyTheme.generalDimens.space_xlarge,
                    end = BonvoyTheme.generalDimens.space_xlarge,
                    top = BonvoyTheme.generalDimens.space_demi_xlarge,
                    bottom = BonvoyTheme.generalDimens.space_xlarge
                )
                .semantics { testTagsAsResourceId = true }
    ) {
        Box(
                Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(R.drawable.daily_poster_connector),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(BG_IMAGE_ASPECT_RATIO)
                    .align(alignment = Alignment.BottomCenter)
                    .offset(
                        x = -BonvoyTheme.generalDimens.space_xlarge,
                        y = BonvoyTheme.generalDimens.space_xlarge
                    ),
            )
            if (state.aiContent) {
                Text(
                    modifier = Modifier
                        .align(alignment = Alignment.BottomEnd)
                        .alpha(0.3f),
                    text = stringResource(R.string.DAILY_POSTER_AI_CONTENT),
                    type = Text.Type.BODY,
                    textSize = Text.Size.XX_SMALL,
                    maxLines = 1,
                    colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse)
                )
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                Text(
                        text = state.dateText,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.X_LARGE,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.neutral_35),
                        modifier = Modifier.testTag("currentDate")
                )
                state.description?.let {
                    Spacer(Modifier.height(BonvoyTheme.generalDimens.space_small))
                    Text(
                            text = state.description,
                            type = Text.Type.BODY,
                            textSize = Text.Size.MEDIUM,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                            modifier = Modifier.testTag("posterPageDescription")

                    )
                }
            }

            Spacer(Modifier.height(BonvoyTheme.generalDimens.space_large))

            Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
            ) {
                DynamicImage(
                        url = state.posterImageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                        modifier = Modifier
                            .clip(RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_lg))
                            .fillMaxSize()
                            .testTag("posterImage")

                )

                Box(
                        Modifier
                                .clip(RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_lg))
                                .fillMaxWidth()
                                .height(120.dp)
                                .align(alignment = Alignment.BottomCenter)
                                .background(
                                        Brush.verticalGradient(
                                                listOf(
                                                        Color(0x00000000),
                                                        Color(0x8C000000)
                                                )
                                        )
                                )
                )

                if (state.logoRes != 0) {
                    Image(
                            painter = painterResource(state.logoRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.BottomStart,
                            colorFilter = ColorFilter.tint(StaticBonvoyColors.action_background_inverse),
                            modifier = Modifier
                                    .padding(
                                            start = BonvoyTheme.generalDimens.space_large,
                                            bottom = BonvoyTheme.generalDimens.space_large
                                    )
                                    .size(120.dp, 60.dp)
                                    .align(alignment = Alignment.BottomStart)
                                    .testTag("logoImage"),
                    )
                }

                if (state.showFavoriteIcon) {
                    Box(
                            modifier = Modifier
                                    .align(alignment = Alignment.TopEnd)
                                    .padding(BonvoyTheme.generalDimens.space_demi_large)
                                    .testTag("favoriteButton")
                    ) {
                        FavoriteButton(state.isFavorite, onFavoriteClick)
                    }
                }
            }

            Spacer(Modifier.height(BonvoyTheme.generalDimens.space_large))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                        text = state.hotelName,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                        modifier = Modifier.testTag("hotelName")
                )

                RightArrowTextButton(
                        label = state.ctaText,
                        contentColor = StaticBonvoyColors.accent_10
                ) {
                    onCtaClick(state)
                }

                Spacer(Modifier.height(35.dp))

                Box(modifier = Modifier.fillMaxWidth())
                OverlayButton(
                        label = stringResource(R.string.DAILY_POSTER_BACK),
                        icon = R.drawable.ic_arrow_back_white_10,
                        backgroundColor = StaticBonvoyColors.overlay_solid_inverse,
                        modifier = Modifier.align(alignment = Alignment.CenterHorizontally)
                                .testTag("backToExploreButton")
                ) {
                    onBackClick()
                }
                Spacer(Modifier.height(BonvoyTheme.generalDimens.space_large))
            }
        }
    }
}

@Composable
fun RightArrowTextButton(
        label: String,
        contentColor: Color,
        modifier: Modifier = Modifier,
        clickAction: () -> Unit
) {
    Row(
            modifier = modifier.clickable(onClick = clickAction),
            verticalAlignment = Alignment.CenterVertically
    ) {
        val textStyle = textStyles.textButtonSmall.copy(
                color = contentColor
        )
        Text(
                text = label,
                style = textStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
        )
        Icon(
                painter = painterResource(R.drawable.ic_forward_arrow_10),
                contentDescription = null,
                modifier = Modifier
                        .padding(start = 4.dp)
                        .size(16.dp),
                tint = textStyle.color
        )
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean?, onFavoriteClicked: () -> Unit) {
    Box(
            Modifier
                    .clickable { onFavoriteClicked() }
                    .testTag("favoriteButton")) {
        var previousFavoriteIconStatus: Boolean? by remember { mutableStateOf(null) }
        var animationPlaying by remember { mutableStateOf(false) }
        val composition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.heart_animation)
        )
        val animationState by animateLottieCompositionAsState(
                composition = composition,
                isPlaying = animationPlaying
        )

        LaunchedEffect(animationState) {
            if (animationState == 1f) {
                animationPlaying = false
            }
        }

        LaunchedEffect(isFavorite) {
            if (previousFavoriteIconStatus == false && isFavorite == true) {
                animationPlaying = true
            }
            previousFavoriteIconStatus = isFavorite
        }

        PrimaryButton(
                type = PrimaryButton.Type.SQUARE,
                icon = if (animationPlaying) {
                    null
                } else if (isFavorite == true) {
                    R.drawable.ic_heart_filled_wish_list_10
                } else {
                    R.drawable.ic_heart_outlined_10
                }
        ) {
            onFavoriteClicked()
        }

        if (animationPlaying) {
            LottieAnimation(
                    modifier = Modifier
                            .align(Alignment.Center)
                            .size(48.dp),
                    composition = composition,
                    progress = { animationState },
                    contentScale = ContentScale.Crop,

                    )
        }
    }
}

@Preview
@Composable
fun DailyPosterPagePreview() {
    val state = PosterUiState.Success(
            dateText = "2025.1.1",
            description = "在日赛谷的云雾与山影间，遇见一段静谧而奢雅的时光。",
            posterImageUrl = "https://cache.marriott.com/is/image/marriotts7prod/fi-abefo-exterior-33672:Classic-Hor",
            logoRes = R.drawable.ic_brand_ritz_10,
            hotelName = "上海静安瑞吉酒店",
            ctaText = "查看酒店",
            ctaDestination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            isFavorite = false,
            aiContent = true,
    )
    BonvoyTheme {
        DailyPosterPage(state, Modifier.fillMaxSize(), {}, {}, {})
    }
}
