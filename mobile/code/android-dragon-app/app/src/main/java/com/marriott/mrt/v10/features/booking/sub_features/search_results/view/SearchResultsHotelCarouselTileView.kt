package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.SquareButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.formatToDecimalPlaces
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import kotlinx.coroutines.CoroutineScope

@SuppressWarnings("LongComposableMethod")
@Composable
fun SearchResultsHotelCarouselTileView(
    tileItem: SearchResultsHotelTileItem,
    onGalleryImageClick: (RoomGalleryTileComposeItem) -> Unit,
    onFavoriteClick: (SearchResultsHotelTileItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(tileItem) {
        tileItem.loadImages()
    }

    Box(modifier = modifier) {
        // todo livedata need to get rid from compose in future.
        val galleryTileItems by tileItem.galleryTileItems.observeAsState(emptyList())

        val pagerState = rememberPagerState(tileItem.startingPos) { galleryTileItems.size }
        HorizontalPager(
                state = pagerState,
                modifier = Modifier
                        .fillMaxSize(),
                beyondViewportPageCount = 2
        ) { page ->
            DynamicImage(
                    url = galleryTileItems[page].imageURL,
                    modifier = Modifier
                            .fillMaxSize()
                            .clickable {
                                onGalleryImageClick(galleryTileItems[page])
                            },
                    contentDescription = galleryTileItems[page].contentDescription(),
                    loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                    errorDrawable = R.drawable.default_image_blank_10,
                    contentScale = ContentScale.Crop
            )
        }
        Box(
                modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .fillMaxHeight(0.59375f)
                        .background(
                                Brush.verticalGradient(
                                        listOf(
                                                colorResource(
                                                        R.color.stay_details_property_image_gradient_start
                                                ),
                                                colorResource(
                                                        R.color.stay_details_property_image_gradient_mid
                                                ),
                                                colorResource(
                                                        R.color.stay_details_property_image_gradient_end
                                                )
                                        )
                                )
                        )
        )
        CarouselIndicator(
                itemCount = galleryTileItems.size,
                maximumIndicatorCount = 5,
                startPosition = tileItem.startingPos,
                pagerState = pagerState,
                modifier = Modifier
                        .padding(bottom = generalDimens.space_large)
                        .align(Alignment.BottomCenter)
                        .testTag("carouselIndicator"),
        )

        val badgeTitle by tileItem.badgeTitle.observeAsState()
        val labelTitle = if (tileItem.isNewOpen)
            stringResource(R.string.SEARCH_RESULTS_NEW_OPEN) else badgeTitle
        labelTitle.nullIfEmpty()?.let {
            LabelOverlay(
                    text = it,
                    modifier = Modifier
                            .padding(
                                    start = generalDimens.space_large,
                                    top = generalDimens.space_large
                            )
                            .testTag("viewedLabel")
            )
        }

        val wishListDrawableRes by tileItem.wishlistPropertyLiveData.observeAsState()
        val wishListContentDescriptionStringRes
                by tileItem.wishlistContentDescriptionResID.observeAsState()
        wishListDrawableRes?.let {
            SquareButton(
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_large,
                                    end = generalDimens.space_large
                            )
                            .align(Alignment.TopEnd)
                            .testTag("favoriteButton"),
                    isSizeSmall = true,
                    icon = it,
                    iconContentDescription = wishListContentDescriptionStringRes
                            ?.let {
                                stringResource(it)
                            } ?: "",
                    isInverseMode = false,
                    onClick = { onFavoriteClick(tileItem) },
            )
        }
        tileItem.hotelLogoImageRes?.let {
            Image(
                    painter = painterResource(tileItem.hotelLogoImageRes),
                    contentDescription = null,
                    modifier = Modifier
                            .padding(vertical = generalDimens.space_large)
                            .widthIn(max = generalDimens.brand_logo_overlay_max_width)
                            .heightIn(max = generalDimens.brand_logo_overlay_max_height)
                            .padding(
                                    start = generalDimens.space_large,
                                    bottom = generalDimens.space_large
                            )
                            .align(Alignment.BottomStart)
                            .testTag("hotelLogo"),
                    colorFilter = ColorFilter.tint(
                            StaticBonvoyColors.action_background_inverse
                    ),
                    contentScale = ContentScale.Fit,
            )
        }
    }
}

@Preview(uiMode = UI_MODE_NIGHT_NO)
@Composable
private fun SearchResultsHotelCarouselTileViewPreview() {
    BonvoyTheme {
        SearchResultsHotelCarouselTileView(
            tileItem = SearchResultsHotelTileItem(
                propertyCode = "propertyCode",
                hotelName = "Le Meridian Piccadilly",
                brandCode = "brandCode",
                brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                subheading = "subheading",
                rateLabel = "Lowest Regular Rate",
                rateLabelColor = R.color.ba_30,
                offerName = "offerName",
                rating = 4.4f,
                reviewCount = 288,
                locationDescription = "0.4 Miles",
                isPermutation = false,
                currencyLabel = "USD / Night",
                initialPrice = RatePrice(
                    localCurrency = "USD",
                    originCurrency = "USD",
                    originValue = formatToDecimalPlaces(599, 2),
                    localValue = formatToDecimalPlaces(699, 2),
                    code = "USD",
                    description = "USD"
                ),
                basePrice = 799.8,
                fullPrice = 899.9,
                initialBadgeTitle = "Recently Viewed",
                hotelLogoImageRes = R.drawable.ic_brand_cy_10,
                defaultImageURL = "imageUrl",
                latitude = 120.42,
                longitude = 156.23,
                countryCode = "countryCode",
                imageContentDescription = "imageContentDescription",
                action = object : SearchResultsHotelTileActions {
                    override fun onGalleryImageClick(
                        item: RoomGalleryTileComposeItem,
                        ratePair: Pair<Int, String>?,
                        propertyLARModel: SelectedPropertyModel.PropertyLARModel
                    ) = Unit

                    override fun onViewRateButtonClick(item: SearchResultsHotelTileItem) =
                        Unit

                    override fun onHotelInfoTileClick(item: SearchResultsHotelTileItem) =
                        Unit

                    override suspend fun onLoadGalleryItems(
                        propertyCode: String
                    ): List<ImageModel> = emptyList()

                    override fun onFavoriteClick(item: SearchResultsHotelTileItem) = Unit

                    override fun onMandatoryFeesDetailsSelect(propertyCode: String) = Unit
                },
                contentResolver = MRTContentResolverImpl(LocalContext.current),
                dateResolver = MRTDateResolverImpl(LocalContext.current),
                isFullPrice = true,
                mandatoryFee = "Includes 55 USD Resort Fee",
                isOfferAvailable = true,
                bookable = true,
                searchResultsUtils = SearchResultsUtils(
                    MRTDateResolverImpl(LocalContext.current)
                ),
                searchModel = SearchModel(),
                propertyLARModel = SelectedPropertyModel.PropertyLARModel(
                    points = 1200, openDate = "2023/10/01", true, false, false, 6,
                    "maxOccupancyMessage", hasNoRates = false,
                    allAvailableFullPriceRates = null, didLarFail = false
                ),
                phoneNumber = "+86 18098392819",
                isReviewVisible = true,
                isWishListFFEnabled = true,
                wishlistInfoActions = object : WishListInfoActions {
                    override suspend fun isPropertyWishListed(propertyId: String): Boolean =
                        false

                    override fun CoroutineScope.collectWishListStatus(
                        propertyId: String,
                        wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
                    ) {
                    }

                    override suspend fun collectWishListStatus(
                        coroutineScope: CoroutineScope, propertyId: String,
                        wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
                    ) {
                    }

                    override suspend fun addPropertyToWishlist(
                        propertyId: String
                    ): WishListActionResult = WishListActionResult.Complete("complete")

                    override suspend fun getContextMenuText(propertyId: String): String = ""
                },
                isMaxHotel = false,
                isPointSaversRate = true,
                isMandatoryFeeTooltipFFEnabled = true
            ),
            onGalleryImageClick = {},
            onFavoriteClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
        )
    }
}