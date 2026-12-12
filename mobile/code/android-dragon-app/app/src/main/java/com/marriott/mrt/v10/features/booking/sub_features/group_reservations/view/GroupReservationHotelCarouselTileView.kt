package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.SquareButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileActions
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import kotlinx.coroutines.CoroutineScope

@SuppressWarnings("LongComposableMethod", "MagicNumber")
@Composable
fun GroupReservationHotelCarouselTileView(
    tileItem: GroupReservationHotelTileItem,
    onGalleryImageClick: () -> Unit,
    onFavoriteClick: (GroupReservationHotelTileItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(tileItem) {
        tileItem.loadCarouselImages(lifecycleOwner)
    }

    Box(modifier = modifier) {
        // todo livedata need to get rid from compose in future.
        val galleryTileItems by tileItem.galleryTileItems.observeAsState(emptyList())

        val pagerState = rememberPagerState(tileItem.galleryStartingPos) { galleryTileItems.size }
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
                    .clickable(onClick = onGalleryImageClick),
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
            startPosition = tileItem.galleryStartingPos,
            pagerState = pagerState,
            modifier = Modifier
                .padding(bottom = generalDimens.space_large)
                .align(Alignment.BottomCenter),
        )

        val wishListDrawableRes by tileItem.wishlistPropertyLiveData.observeAsState()
        wishListDrawableRes?.let { drawableRes ->
            if (drawableRes != 0) {
                SquareButton(
                    modifier = Modifier
                        .padding(
                            top = generalDimens.space_large,
                            end = generalDimens.space_large
                        )
                        .align(Alignment.TopEnd),
                    isSizeSmall = true,
                    icon = drawableRes,
                    isInverseMode = false,
                    onClick = { onFavoriteClick(tileItem) },
                )
            }
        }
        tileItem.propertyLogoImageRes?.let {
            Image(
                painter = painterResource(it),
                contentDescription = null,
                modifier = Modifier
                    .padding(vertical = generalDimens.space_large)
                    .widthIn(max = generalDimens.brand_logo_overlay_max_width)
                    .heightIn(max = generalDimens.brand_logo_overlay_max_height)
                    .padding(
                        start = generalDimens.space_large,
                        bottom = generalDimens.space_large
                    )
                    .align(Alignment.BottomStart),
                colorFilter = ColorFilter.tint(
                    StaticBonvoyColors.action_background_inverse
                ),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@SuppressWarnings("EmptyFunctionBlock", "Indentation", "ArgumentListWrapping")
@Preview(uiMode = UI_MODE_NIGHT_NO)
@Composable
private fun GroupReservationHotelCarouselTileViewPreview() {
    BonvoyTheme {
        GroupReservationHotelCarouselTileView(
            GroupReservationHotelTileItem(
                eventId = "testEvent",
                eventType = GroupsReslinkType.RESLINK_GROUP,
                propertyCode = "propertyCode",
                propertyLogoImageRes = R.drawable.ic_brand_cy_10,

                hotelName = "Le Meridian Piccadilly",
                brandTierStringResId = R.string.BRANDS_LUXURY_LABEL,
                images = emptyList(),
                bookByDate = 1788969600000,
                startDate = 1787760000000,
                endDate = 1788969600000,
                averageRating = 4.4f,
                amenities = emptyList(),
                rate = 2232.3,
                reviewCount = 288,
                currencyLabel = "USD",
                rateCodes = emptyList(),

                hotelTileActions = object : GroupReservationHotelTileActions {
                    override fun onFavoriteClicked(
                        item: GroupReservationHotelTileItem
                    ) {
                    }

                    override fun onHotelCardClicked(
                        item: GroupReservationHotelTileItem
                    ) {
                    }

                    override fun onViewRateButtonClicked(
                        item: GroupReservationHotelTileItem
                    ) {
                    }

                },
                contentResolver = MRTContentResolverImpl(LocalContext.current),
                dateResolver = MRTDateResolverImpl(LocalContext.current),

                wishlistInfoActions = object : WishListInfoActions {
                    override suspend fun isPropertyWishListed(propertyId: String): Boolean =
                        false

                    override fun CoroutineScope.collectWishListStatus(
                        propertyId: String,
                        wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
                    ) {
                    }

                    override suspend fun collectWishListStatus(
                        coroutineScope: CoroutineScope,
                        propertyId: String,
                        wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
                    ) {
                    }

                    override suspend fun addPropertyToWishlist(
                        propertyId: String
                    ): WishListActionResult = WishListActionResult.Complete("complete")

                    override suspend fun getContextMenuText(propertyId: String): String = ""
                },

                ),
            {},
            {},
            Modifier
                .fillMaxWidth()
                .height(196.dp)
        )
    }
}
