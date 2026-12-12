package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileActions
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileItem
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view.RateToolTipsMessageView
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun GroupReservationHotelContentView(
    tileItem: GroupReservationHotelTileItem,
    onHotelInfoTileClick: (GroupReservationHotelTileItem) -> Unit,
    onViewRateButtonClick: (GroupReservationHotelTileItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(generalDimens.space_large)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
        ) {
            GroupReservationHotelInformationView(
                tileItem = tileItem,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable(role = Role.Button) {
                        onHotelInfoTileClick(tileItem)
                    }
            )
            GroupReservationRateInfoView(
                tileItem = tileItem,
                modifier = Modifier
                    .clickable { onViewRateButtonClick(tileItem) }
                    .width(96.dp)
                    .align(Alignment.Bottom)
            )
        }
        HotelBookableByInfoView(
            text = tileItem.bookByDescription.getOrDefault()
        )
    }
}

@Composable
private fun HotelBookableByInfoView(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        type = Text.Type.BODY,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.CUSTOM(
            colorResource(R.color.alternate_text)
        ),
        modifier = modifier.padding(top = generalDimens.space_medium)
    )
}

@Composable
private fun GroupReservationRateInfoView(
    tileItem: GroupReservationHotelTileItem,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.End
    ) {
        tileItem.propertyRate.nullIfEmpty()?.let {
            Row(
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = it,
                    type = Text.Type.PRICE,
                    textSize = Text.Size.LARGE,
                    modifier = Modifier
                )
            }
        }
        if (tileItem.currencyLabel.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tileItem.currencyPerNightLabel,
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier

                )
            }
        }

        Text(
            text = stringResource(R.string.GROUP_RESERVATIONS_TAX_FEE_NOT_INCLUDED),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.ALTERNATE,
            modifier = Modifier
        )
    }

}

@SuppressWarnings("LongMethod", "MagicNumber")
@Composable
private fun GroupReservationHotelInformationView(
    tileItem: GroupReservationHotelTileItem,
    modifier: Modifier = Modifier
) {
    var showTooltipPopup by remember { mutableStateOf(false) }
    var tooltipHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val offset = with(density) { 4.dp.toPx().roundToInt() }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
    ) {
        Text(
            text = tileItem.hotelName,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            tileItem.ratingText.nullIfEmpty()?.let {
                Box {
                    Row(
                        modifier = Modifier
                            .clickable { showTooltipPopup = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier
                                .padding(end = generalDimens.space_small),
                            painter = painterResource(tileItem.ratingDrawable),
                            contentDescription = null,
                            tint = colors.actionDisabledAlternate
                        )
                        Text(
                            text = it,
                            type = Text.Type.LABEL,
                            textSize = Text.Size.X_SMALL,
                            modifier = Modifier
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_icp_tooltip_10),
                            contentDescription = stringResource(R.string.BUTTON_ADA),
                            tint = colors.alternateTextInverse,
                            modifier = Modifier
                                .padding(start = generalDimens.space_small)
                                .size(generalDimens.space_demi_large)
                        )
                    }

                    if (showTooltipPopup) {
                        Popup(
                            alignment = Alignment.TopStart,
                            offset = IntOffset(0, -(offset + tooltipHeightPx)),
                            onDismissRequest = { showTooltipPopup = false }
                        ) {
                            RateToolTipsMessageView(
                                modifier = Modifier
                                    .onSizeChanged {
                                        tooltipHeightPx = it.height
                                    },
                                message = stringResource(
                                    R.string.PROPERTY_SEARCH_RATING_TOOLTIPS_SOURCE
                                )
                            )
                        }

                        LaunchedEffect(showTooltipPopup) {
                            delay(3000)
                            showTooltipPopup = false
                        }
                    }
                }
            }
            tileItem.brandTierStringResId?.let {
                if (tileItem.ratingText.isNullOrEmpty().not()) {
                    Image(
                        painter = painterResource(R.drawable.ic_three_dot_vertical_10),
                        contentDescription = null,
                        modifier = Modifier.padding(horizontal = generalDimens.space_demi_large)
                    )
                }
                Text(
                    text = it,
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    modifier = Modifier
                )
            }
        }
    }
}

@SuppressWarnings("EmptyFunctionBlock", "MagicNumber", "Indentation")
@Preview(uiMode = UI_MODE_NIGHT_NO, showBackground = true, locale = "zh")
@Composable
private fun GroupReservationHotelContentPreview() {
    BonvoyTheme {
        GroupReservationHotelContentView(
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
            onHotelInfoTileClick = {},
            onViewRateButtonClick = {},

            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_large)
                .padding(vertical = generalDimens.space_large)
        )
    }
}
