package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import android.content.res.Configuration
import android.content.res.Configuration.UI_MODE_NIGHT_NO
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileActions
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import kotlinx.coroutines.CoroutineScope

@Composable
fun GroupReservationHotelTileView(
    modifier: Modifier = Modifier,
    tileItem: GroupReservationHotelTileItem,
    onHotelInfoTileClick: (GroupReservationHotelTileItem) -> Unit,
    onGalleryImageClick: () -> Unit,
    onFavoriteClick: (GroupReservationHotelTileItem) -> Unit,
    onViewRateButtonClick: (GroupReservationHotelTileItem) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        tileItem.onHotelTileCreated(lifecycleOwner)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.contentBackground)
            .focusable(false)
            .clickable {
                onHotelInfoTileClick(tileItem)
            }
    ) {
        GroupReservationHotelCarouselTileView(
            tileItem = tileItem,
            onGalleryImageClick = onGalleryImageClick,
            onFavoriteClick = onFavoriteClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
        )
        GroupReservationHotelContentView(
            tileItem = tileItem,
            onHotelInfoTileClick = onHotelInfoTileClick,
            onViewRateButtonClick = onViewRateButtonClick
        )
    }
}

@SuppressWarnings("EmptyFunctionBlock", "Indentation")
@Preview(uiMode = UI_MODE_NIGHT_NO, showBackground = true, locale = "zh")
@Composable
private fun GroupReservationHotelContentPreview() {
    BonvoyTheme {
        GroupReservationHotelTileView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_large)
                .padding(vertical = generalDimens.space_large),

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
                rate = 2233.31,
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
            {},
            {}
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, locale = "zh")
@Composable
private fun GroupReservationHotelContentDarkPreview() {
    GroupReservationHotelContentPreview()
}
