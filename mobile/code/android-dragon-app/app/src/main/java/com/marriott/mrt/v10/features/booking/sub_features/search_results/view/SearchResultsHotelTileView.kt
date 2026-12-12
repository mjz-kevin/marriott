package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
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

@Composable
fun SearchResultsHotelTileView(
    tileItem: SearchResultsHotelTileItem,
    onHotelInfoTileClick: (SearchResultsHotelTileItem) -> Unit,
    onGalleryImageClick: (RoomGalleryTileComposeItem) -> Unit,
    onFavoriteClick: (SearchResultsHotelTileItem) -> Unit,
    onViewRateButtonClick: (SearchResultsHotelTileItem) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        tileItem.onHotelTileCreated(lifecycleOwner)
    }

    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.contentBackground)
                    .focusable(false)
                    .clickable {
                        onHotelInfoTileClick(tileItem)
                    }
    ) {
        SearchResultsHotelCarouselTileView(
                tileItem = tileItem,
                onGalleryImageClick = onGalleryImageClick,
                onFavoriteClick = onFavoriteClick,
                modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
        )
        SearchResultsHotelContent(
                tileItem = tileItem,
                onHotelInfoTileClick = onHotelInfoTileClick,
                onViewRateButtonClick = onViewRateButtonClick
        )
    }
}

@Preview(
        locale = "zh"
)
@Composable
private fun SearchResultsHotelTileViewPreview() {
    BonvoyTheme {
        SearchResultsHotelTileView(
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
                    originValue = formatToDecimalPlaces(599 as? Int, 2),
                    localValue = formatToDecimalPlaces(699 as? Int, 2),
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
            onHotelInfoTileClick = {},
            onGalleryImageClick = {},
            onFavoriteClick = {},
            onViewRateButtonClick = {}
        )
    }
}
