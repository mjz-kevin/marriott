package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import android.icu.text.BreakIterator
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsFooterNestedViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsFooterState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsViewModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import java.util.Locale
import java.util.regex.Pattern

@Composable
fun HotelDetailsView(
        viewModel: HotelDetailsViewModel, footerViewModel: HotelDetailsFooterNestedViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    val footerState by footerViewModel.viewState.observeAsState(footerViewModel.buildInitialState())

    HotelDetailsViewContent(
            state,
            footerState,
            viewModel::onBackClicked,
            viewModel::onShareClicked,
            viewModel::onFavoriteClicked,
            onImageClicked = viewModel::onGalleryImageClicked,
            viewModel::onSonderCardButtonClicked,
            viewModel::onPhoneNumberClicked,
            viewModel::onNavigateToHotelClicked,
            viewModel::onViewAllClicked,
            viewModel::onCardTileClicked,
            viewModel::onOfferTileClicked,
            viewModel::onFeatureTileClicked,
            footerViewModel::onContinueClicked,
            viewModel::onSelectRoomClicked
    )
}

@SuppressWarnings(
    "LongComposableMethod",
    "CyclomaticComplexMethod",
    "LongParameterList",
)
@Composable
private fun HotelDetailsViewContent(
        state: HotelDetailsState,
        footerState: HotelDetailsFooterState,
        onUpClicked: () -> Unit,
        onShareClicked: () -> Unit,
        onFavoriteClicked: () -> Unit,
        onImageClicked: () -> Unit,
        onSonderCardClicked: () -> Unit,
        onHotelPhoneNumberClicked: (number: String) -> Unit,
        onNavigateToHotelClicked: (lat: Double, long: Double, countryCode: String) -> Unit,
        onViewAllClicked: (titleId: Int) -> Unit,
        onMainGalleryImageClicked: (id: String) -> Unit,
        onOfferClicked: (id: String, fallbackImageRes: Int?) -> Unit,
        onFeatureTileClicked: (title: Int, brandCode: String?) -> Unit,
        footerOnContinueClicked: () -> Unit,
        footerOnSelectRoomClicked: () -> Unit
) {
    var heroHeight by remember { mutableStateOf(0) }
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val statusBarPadding = WindowInsets.statusBars.getTop(density)
    val demiXLargePadding = generalDimens.space_demi_xlarge
    var topPadding by remember { mutableStateOf(0f) }
    val toolbarVisible by remember {
        derivedStateOf(referentialEqualityPolicy()) {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset >= (heroHeight - topPadding)
        }
    }
    val defaultModifier = Modifier.padding(horizontal = generalDimens.space_xlarge)

    LaunchedEffect(statusBarPadding) {
        topPadding = with(density) { (48.dp + demiXLargePadding).toPx() } + statusBarPadding
    }

    Box(
        Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
        ) {
            if (state.isLoading) {
                HotelDetailsSkeletonView()
            } else {
                LazyColumn(
                        Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("HotelDetailPageScroll"),
                        state = listState
                ) {
                    item {
                        Box(
                                Modifier
                                        .fillParentMaxWidth()
                                        .fillParentMaxHeight(if (state.isLuxury) 1f else 0.5f)
                                        .onSizeChanged {
                                            heroHeight = it.height
                                        }
                        ) {
                            HotelDetailsHeroView(
                                isLuxury = state.isLuxury,
                                hotelName = state.hotelName,
                                brandLogo = state.brandLogo,
                                brandTier = state.brandTierResId.takeIf { state.isLuxury },
                                openingDate = state.openingDate.takeIf { state.isLuxury },
                                roomRenovation = state.roomRenovation.takeIf { state.isLuxury },
                                galleryItems = state.heroGalleryItems,
                                rating = state.rating.takeIf { state.isLuxury },
                                onImageClicked = onImageClicked
                            )
                        }
                    }
                    item {
                        if (state.isLuxury) {
                            state.hotelDescription?.let {
                                HotelDetailsDescriptionView(it, defaultModifier)
                            }
                            state.maxTile?.let {
                                HotelDetailsMaxTileView(it, defaultModifier)
                                Spacer(Modifier.height(8.dp))
                            }
                        } else {
                            Text(
                                text = state.hotelName ?: "",
                                type = Text.Type.TITLE,
                                textSize = Text.Size.SMALL,
                                modifier = defaultModifier
                                    .padding(
                                        top = generalDimens.space_xlarge
                                    )
                                    .testTag("hotelName"),
                            )
                            takeIf {
                                state.rating != null || state.brandTierResId != null || state.openingDate != null || state.roomRenovation != null
                            }?.let {
                                HotelDetailsBriefInfoView(
                                    rating = state.rating,
                                    modifier = defaultModifier.padding(
                                        top = generalDimens.space_large
                                    ),
                                    brandCode = state.brandCode,
                                    brandTier = state.brandTierResId,
                                    openingDate = state.openingDate,
                                    roomRenovation = state.roomRenovation
                                )
                            }
                        }
                    }
                    if (state.showSonderCard) {
                        item {
                            HotelDetailsSonderCardView(
                                    defaultModifier.padding(
                                            vertical = generalDimens.space_demi_xlarge
                                    ), onSonderCardClicked
                            )
                        }
                    }
                    state.locationTile?.let {
                        item {
                            HotelDetailsLocationTileView(
                                    it, defaultModifier, onNavigateToHotelClicked,
                                    onHotelPhoneNumberClicked
                            )
                        }
                    }
                    if (!state.isLuxury) {
                        item {
                            Spacer(defaultModifier.height(generalDimens.space_large))
                            state.hotelDescription?.let {
                                HotelDetailsDescriptionView(it, defaultModifier)
                            }
                            state.maxTile?.let {
                                HotelDetailsMaxTileView(it, defaultModifier)
                            }
                        }
                    }
                    if (state.mainGalleryItems.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(generalDimens.space_demi_xlarge))
                            HotelDetailsMainGalleryView(
                                    state.mainGalleryItems,
                                    defaultModifier,
                                    onViewAllClicked = {
                                        onViewAllClicked(R.string.HOTELS_DETAILS_GALLERY)
                                    },
                                    onImageClicked = onMainGalleryImageClicked
                            )
                            Spacer(Modifier.height(generalDimens.space_large))
                            Divider(defaultModifier)
                        }
                    }
                    state.hotelMessage?.let {
                        item {
                            Column(defaultModifier) {
                                HotelDetailsInfoView(
                                        stringResource(R.string.HOTEL_MESSAGES), null, it
                                )
                                Divider()
                            }
                        }
                    }
                    state.offers?.let {
                        item {
                            Column(defaultModifier) {
                                HotelDetailsOfferView(it, onOfferClicked)
                                Spacer(Modifier.height(generalDimens.space_large))
                            }
                        }
                    }
                    item {
                        Column(defaultModifier) {
                            HotelDetailsInfoView(
                                    stringResource(R.string.PLAN_YOUR_STAY_TITLE),
                                    null,
                                    stringResource(R.string.PLAN_YOUR_STAY_DESCRIPTION)
                            ) {
                                onFeatureTileClicked(R.string.PLAN_YOUR_STAY_TITLE, null)
                            }
                            Divider()
                        }
                    }

                    if (state.amenities.isNotEmpty()) {
                        item {
                            Column(defaultModifier) {
                                HotelDetailsSectionHeader(
                                        stringResource(
                                                R.string.PROPERTY_DETAILS_KEY_AMENITIES_TITLE
                                        )
                                ) {
                                    onViewAllClicked(R.string.PROPERTY_DETAILS_KEY_AMENITIES_TITLE)
                                }
                                state.amenities.forEach {
                                    AmenityView(it, state.brandCode)
                                }
                                Spacer(Modifier.height(generalDimens.space_large))
                                Divider()
                            }
                        }
                    }
                    item {
                        HotelDetailsSectionHeader(
                                stringResource(R.string.PROPERTY_DETAILS_EXPLORE_TITLE),
                                defaultModifier
                        )
                    }
                    items(state.exploreItems.size / 2) { index ->
                        Row(
                                defaultModifier,
                                horizontalArrangement = Arrangement.spacedBy(
                                        generalDimens.space_large
                                )
                        ) {
                            state.exploreItems.getOrNull(index * 2)?.let {
                                FeatureCardTileView(it, state.brandCode, Modifier.weight(1f)) {
                                    it.titleRes?.let {
                                        onFeatureTileClicked(it, state.brandCode)
                                    }
                                }
                            }
                            state.exploreItems.getOrNull(index * 2 + 1)?.let {
                                FeatureCardTileView(it, state.brandCode, Modifier.weight(1f)) {
                                    it.titleRes?.let {
                                        onFeatureTileClicked(it, state.brandCode)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(generalDimens.space_large))
                    }
                    items(state.featureItems) {
                        HotelDetailsInfoView(
                                it.titleRes?.let { stringResource(it) } ?: "",
                                it.imageRes,
                                null,
                                defaultModifier,
                                state.brandCode
                        ) {
                            it.titleRes?.let {
                                onFeatureTileClicked(it, state.brandCode)
                            }
                        }
                    }
                }
                if (state.bookingEnabled) {
                    HotelDetailsFooterView(
                            footerState, footerOnContinueClicked, footerOnSelectRoomClicked
                    )
                }
            }
        }
        if (toolbarVisible) {
            HotelDetailsToolbar(
                    state.hotelName ?: "",
                    state.favoriteIconStatus,
                    onUpClicked,
                    onShareClicked,
                    onFavoriteClicked,
                    Modifier.align(Alignment.TopCenter)
            )
        } else {
            Row(
                    Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = generalDimens.space_xlarge)
                            .padding(top = generalDimens.space_demi_xlarge)
            ) {
                PrimaryButton(
                        type = PrimaryButton.Type.SQUARE,
                        icon = R.drawable.ic_arrow_back,
                        modifier = Modifier.testTag("backButton")
                ) {
                    onUpClicked()
                }
                Spacer(Modifier.weight(1f))
                PrimaryButton(
                        type = PrimaryButton.Type.SQUARE,
                        icon = R.drawable.ic_share_10,
                        modifier = Modifier
                            .padding(end = generalDimens.space_large)
                            .testTag("shareButton")
                ) {
                    onShareClicked()
                }
                FavoriteButton(state.favoriteIconStatus, onFavoriteClicked)
            }
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean?, onFavoriteClicked: () -> Unit) {
    Box(
        Modifier
            .clickable { onFavoriteClicked() }
            .testTag("favoriteButton"),
    ) {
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

@Composable
private fun FeatureCardTileView(
        feature: HotelDetailsState.HotelFeature,
        brandCode: String?,
        modifier: Modifier = Modifier,
        onClick: () -> Unit
) {
    Card(
            Card.Type.TYPE_1, onClick = onClick,
            modifier = modifier
                    .heightIn(min = 104.dp)
                    .aspectRatio(1.33f)
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.Start) {
            Image(
                painter = painterResource(feature.imageRes),
                contentDescription = null,
                modifier = Modifier.padding(
                    start = generalDimens.space_demi_xlarge,
                    top = generalDimens.space_large
                ),
                colorFilter = brandCode?.let {
                    ColorFilter.tint(
                        BonvoyTheme.brandColor(it).icon
                    )
                },
            )
            Spacer(Modifier.weight(1f))
            feature.titleRes?.let {
                val title = stringResource(it)
                Text(
                    text = title,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                    modifier = Modifier
                        .padding(
                            horizontal = generalDimens.space_large,
                            vertical = generalDimens.space_demi_large
                        )
                        .fillMaxWidth()
                        .testTag("hotelDetailsCardTitle"),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = getTextWithDynamicMaxLines(title, 2),
                )
            }
        }
    }
}

@Composable
private fun AmenityView(amenity: HotelDetailsState.HotelFeature, brandCode: String?) {
    Row(
            Modifier.padding(vertical = generalDimens.space_demi_large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        Image(
                painterResource(amenity.imageRes), null,
                colorFilter = brandCode?.let { ColorFilter.tint(BonvoyTheme.brandColor(it).icon) }
        )
        amenity.titleRes?.let {
            Text(it, Text.Type.SUB_TITLE, Text.Size.LARGE)
        }
    }
}

private fun getTextWithDynamicMaxLines(str: String, lines: Int): Int {
    val iterator = BreakIterator.getWordInstance(Locale.getDefault())
    iterator.setText(str)
    var wordCount = 0

    val spacesAndPunctuation = Pattern.compile("[\\p{P} \\t\\n\\r]")
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        val wordFound = str.substring(start, end)
        if (!spacesAndPunctuation.matcher(wordFound).matches()) {
            //only add the word count if its not a space/punctuation
            wordCount++
        }

        start = end
        end = iterator.next()
    }

    return kotlin.math.min(wordCount, lines)
}

@MrtPreview
@Composable
private fun HotelDetailsViewContentPreview() {
    BonvoyTheme {
        HotelDetailsViewContent(
            state = HotelDetailsState(
                heroGalleryItems = listOf(
                    RoomGalleryTileComposeItem("")
                ),
                buttonText = R.string.PROPERTY_RESULTS_CHECK_AVAILABILITY
            ),
            footerState = HotelDetailsFooterState(),
            onUpClicked = {},
            onShareClicked = {},
            onFavoriteClicked = {},
            onImageClicked = {},
            onSonderCardClicked = {},
            onHotelPhoneNumberClicked = {},
            onNavigateToHotelClicked = { _, _, _ -> },
            onViewAllClicked = {},
            onMainGalleryImageClicked = {},
            onOfferClicked = { _, _ -> },
            onFeatureTileClicked = { _, _ -> },
            footerOnContinueClicked = {},
            footerOnSelectRoomClicked = {},
        )
    }
}

@MrtPreview
@Composable
private fun FavoriteButtonPreview() {
    BonvoyTheme {
        var isFavorite: Boolean? by remember { mutableStateOf(null) }

        FavoriteButton(isFavorite) {
            isFavorite = !(isFavorite ?: false)
        }
    }
}