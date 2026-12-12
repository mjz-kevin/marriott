package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.ui.common.compose.safePainterResource
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.HotelAmenitiesCardHeaderView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.HotelAmenitiesCardTileItemView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.RetryView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.DiningTile
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.HotelDiningState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.HotelDiningViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.ImageGalleryCardItem

@Composable
fun HotelDiningView(viewModel: HotelDiningViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    HotelDiningViewContent(
            state, viewModel::onAmenityActionClicked, viewModel::onDineAndDrinkOptionClicked, viewModel::onRetryClicked,
            viewModel::onBackClicked
    )
}

@Composable
private fun HotelDiningViewContent(
        state: HotelDiningState,
        onAmenitiesTileClicked: (title: Int, name: String) -> Unit,
        onImageGalleryTileClicked: (diningId: String) -> Unit,
        onRetryClicked: () -> Unit,
        onUp: () -> Unit
) {
    AmenitiesView(
            R.string.DINE_AND_DRINK_TITLE, isLoading = state.isLoading,
            useCardSkeletonLoader = true, onUp = onUp
    ) {
        if (state.showRetryErrorMessage) {
            RetryView(onRetryClicked)
        } else {
            LazyColumn {
                state.headerToDiningTileItemMap?.forEach { (header, spaItems) ->
                    item {
                        HotelAmenitiesCardHeaderView(header)
                    }
                    items(spaItems) {
                        when (it) {
                            is DiningTile.AmenitiesDiningTile -> HotelAmenitiesCardTileItemView(
                                    it.tile, onAmenitiesTileClicked
                            )

                            is DiningTile.ImageGalleryDiningTile -> ImageGalleryCardItemView(
                                    it.tile, onImageGalleryTileClicked
                            )
                        }
                        Spacer(Modifier.height(generalDimens.space_xlarge))
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageGalleryCardItemView(
        item: ImageGalleryCardItem, onClick: (diningId: String) -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp
    val pagerHeight = remember {
        (screenHeight * 0.4f).dp
    }
    Card(Card.Type.TYPE_1, onClick = { onClick(item.diningId) }) {
        Column(Modifier.padding(bottom = generalDimens.space_large)) {
            Box(
                    Modifier
                            .height(pagerHeight)
                            .fillMaxWidth()

            ) {
                if (item.imageModels.isEmpty() && item.defaultImageRes != null) {
                    Image(
                            painter = safePainterResource(item.defaultImageRes),
                            stringResource(R.string.PLACE_HOLDER_DINING_IMAGE_ADA),
                            Modifier.fillMaxSize().testTag("defaultImage"),
                            contentScale = ContentScale.Crop
                    )
                } else {
                    val pagerState = rememberPagerState { item.imageModels.size }
                    HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            beyondViewportPageCount = 1
                    ) { page ->
                        val image = item.imageModels[page]
                        Box(Modifier.fillMaxSize()) {
                            SkeletonLoader(Modifier.fillMaxSize())
                            DynamicImage(
                                    image.imageUrl,
                                    stringResource(R.string.PLACE_HOLDER_DINING_IMAGE_ADA),
                                    loadingPainter = ColorPainter(Color.Transparent),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().testTag("dynamicImage")
                            )
                        }
                    }
                    CarouselIndicator(
                            item.imageModels.size, modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(
                                    bottom = generalDimens.space_medium
                            ),
                            pagerState = pagerState
                    )
                }
            }
            Text(
                    item.title, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                    modifier = Modifier
                            .padding(horizontal = generalDimens.space_demi_xlarge)
                            .padding(top = generalDimens.space_large)
                            .fillMaxWidth()
                            .testTag("hotelName"),
                    overflow = TextOverflow.Ellipsis
            )
            Text(
                    item.description, Text.Type.LABEL, Text.Size.X_SMALL,
                    modifier = Modifier
                            .padding(horizontal = generalDimens.space_demi_xlarge)
                            .padding(top = generalDimens.space_medium)
                            .fillMaxWidth()
                            .testTag("foodType"),
                    overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
private fun HotelDiningViewContentPreview() {
    BonvoyTheme {
        HotelDiningViewContent(
                HotelDiningState(
                        mapOf(
                                R.string.HOTEL_INFO_DINING_AT_THIS_HOTEL to listOf(
                                        DiningTile.AmenitiesDiningTile(
                                                HotelAmenitiesCardTileItem(
                                                        "Bar Moxy",
                                                        "International • Casual • On Property",
                                                        "OX",
                                                        "Plug in and get to work or unplug and start socializing at Bar Moxy, a meeting place for all in NYC—am to pm. Part bar, part lounge, and part office space, this bar sits at the center of our modern Times Square hotel.",
                                                        R.string.DRESS_CODE,
                                                        "Casual",
                                                        R.string.HOTEL_INFO_SPA_TREATMENT_AND_AMENITIES,
                                                        "State-of-the-art equipment by Technogym",
                                                        "Open for breakfast, lunch and dinner",
                                                        R.string.CALL_RESTAURANT_LABEL,
                                                        R.string.RESTAURANT_VISIT_WEBSITE,
                                                        R.string.STAY_MOBILE_DINING_MAKE_RESERVATION
                                                )
                                        )
                                )
                        )
                ), { _, _ -> }, {}, {}, {})
    }
}