package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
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
import com.marriott.mrt.bonvoy_components.composables.ChipFilter
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.formatToDecimalPlaces
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.features.booking.common.SearchResultsReason
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun SearchResultsHotelContent(
    tileItem: SearchResultsHotelTileItem,
    onHotelInfoTileClick: (SearchResultsHotelTileItem) -> Unit,
    onViewRateButtonClick: (SearchResultsHotelTileItem) -> Unit,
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
            SearchResultHotelInformationView(
                    tileItem = tileItem,
                    modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable(role = Role.Button) {
                                onHotelInfoTileClick(tileItem)
                            })
            when (tileItem.permutation) {
                SearchResultsReason.HAS_RATES,
                SearchResultsReason.FLEX_DATES -> {
                    SearchResultRateInfoView(
                            tileItem = tileItem,
                            modifier = Modifier
                                    .clickable { onViewRateButtonClick(tileItem) }
                                    .align(Alignment.Bottom)
                    )
                }

                else -> {
                    tileItem.permutation.listButtonText?.let {
                        PermutationButtonView(
                                label = stringResource(it),
                                onButtonClicked = { onViewRateButtonClick(tileItem) },
                                modifier = Modifier.align(Alignment.Bottom).testTag("viewHotelButton")
                        )
                    }
                }
            }
        }
        PromotionSpecialRatesView(
                tileItem = tileItem,
                modifier = Modifier.clickable {
                    onViewRateButtonClick(tileItem)
                }
        )
    }
}

@Composable
private fun PermutationButtonView(
        label: String,
        onButtonClicked: () -> Unit,
        modifier: Modifier = Modifier
) {
    Box(
            modifier = modifier.width(96.dp),
            contentAlignment = Alignment.BottomEnd
    ) {
        PrimaryButton(
                label = label,
                type = PrimaryButton.Type.SMALL
        ) { onButtonClicked() }
    }
}

@Composable
private fun PromotionSpecialRatesView(
        tileItem: SearchResultsHotelTileItem,
        modifier: Modifier = Modifier
) {
    if (tileItem.permutation == SearchResultsReason.HAS_RATES
        || tileItem.permutation == SearchResultsReason.FLEX_DATES
    ) {
        Column(
                modifier = modifier
                        .fillMaxWidth()
                        .applyIf(
                                tileItem.isOfferAvailable || tileItem.rateLabel.isNullOrEmpty().not()
                        ) {
                            padding(top = generalDimens.space_medium)
                        }
        ) {
            tileItem.rateLabel.nullIfEmpty()?.let {
                Row(
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    if (tileItem.isOfferAvailable) {
                        Icon(
                                painterResource(R.drawable.ic_tag_10),
                                contentDescription = null,
                                modifier = Modifier
                                        .padding(end = generalDimens.space_small)
                                        .size(12.dp),
                                tint = colors.iconActionAlt
                        )
                    }
                    Text(
                            text = it,
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            colorType = Text.ColorType.CUSTOM(
                                    colorResource(tileItem.rateLabelColor)
                            ),
                            modifier = Modifier.testTag("tileAvailableOfferLabel")
                    )
                }
            }
        }
    } else {
        if (tileItem.permutation != SearchResultsReason.CALL_TO_BOOK) {
            tileItem.markerPermutation?.let {
                Text(
                        text = it,
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.CUSTOM(
                                colorResource(tileItem.rateLabelColor)
                        ),
                        modifier = Modifier.padding(top = generalDimens.space_medium)
                )
            }
        }
    }
}

@Composable
private fun SearchResultRateInfoView(
        tileItem: SearchResultsHotelTileItem,
        modifier: Modifier = Modifier
) {
    Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.End
    ) {
        val selectedRateText by tileItem.selectedRateLD.observeAsState()
        selectedRateText?.priceText.nullIfEmpty()?.let {
            Row(
                    horizontalArrangement = Arrangement.spacedBy(generalDimens.space_small),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                        text = if (tileItem.pointsLabel != null) it else String.format(
                                "${tileItem.currencySymbol}%s",
                                it
                        ),
                        type = Text.Type.PRICE,
                        textSize = Text.Size.LARGE,
                        modifier = Modifier.testTag("tileRoomRate")
                )
                if (selectedRateText?.showTenThousandUnit == true) {
                    Text(
                            text = stringResource(R.string.CURRENCY_UNIT_TEN_THOUSANDS),
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.SMALL
                    )
                }
            }
        }
        if (tileItem.currencyLabel.isNotEmpty() || tileItem.pointsLabel != null) {
            Row(
                    verticalAlignment = Alignment.CenterVertically
            ) {
                if (tileItem.permutation == SearchResultsReason.FLEX_DATES) {
                    Icon(
                            painter = painterResource(R.drawable.ic_shop_calendar),
                            contentDescription = null,
                            modifier = Modifier
                                    .padding(end = generalDimens.space_small)
                                    .size(12.dp),
                            tint = colors.iconAlt
                    )
                }
                Text(
                        text = tileItem.pointsLabel?.let { stringResource(it) }
                                ?: tileItem.currencyLabel,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("tileCurrencyLabel")

                )
            }
        }

        Row(
                modifier = Modifier.wrapContentHeight(),
                verticalAlignment = Alignment.CenterVertically

        ) {
            if (tileItem.showSecondaryRate) {
                val secondaryRateLD by tileItem.secondaryRateLD.observeAsState()
                Text(
                        text = String.format(
                                "${tileItem.currencySymbol}%s", secondaryRateLD ?: ""
                        ),
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE
                )
                Spacer(Modifier.width(2.dp))
            }
            if (tileItem.pointValue != null) {
                Text(
                        text = tileItem.currencyLabel,
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE
                )
            }
        }
        val shouldDisplayTaxesAndFees by tileItem.shouldDisplayTaxesAndFees.observeAsState()

        if (shouldDisplayTaxesAndFees == true) {
            Text(
                    text = stringResource(R.string.FULL_PRICE_DISPLAY_LABEL),
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier.testTag("taxesFeesIncludedLabel")
            )
        }
    }
}

@Composable
private fun SearchResultHotelInformationView(
        tileItem: SearchResultsHotelTileItem,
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
                modifier = Modifier.fillMaxWidth()
                        .testTag("tileHotelName")
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            tileItem.ratingText.nullIfEmpty()?.let {
                Box {
                    Row(
                            modifier = Modifier
                                    .clickable { showTooltipPopup = true },
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        tileItem.ratingDrawable?.let {
                            Icon(
                                    modifier = Modifier.padding(end = generalDimens.space_small)
                                            .testTag("ratingStarIcon"),
                                    painter = painterResource(it),
                                    contentDescription = null, tint = colors.actionDisabledAlternate
                            )
                        }
                        Text(
                                text = it, type = Text.Type.LABEL, textSize = Text.Size.X_SMALL,
                                modifier = Modifier.testTag("hotelRating")
                        )
                        Icon(
                                painter = painterResource(id = R.drawable.ic_icp_tooltip_10),
                                contentDescription = stringResource(R.string.BUTTON_ADA),
                                tint = colors.alternateTextInverse,
                                modifier = Modifier
                                        .padding(start = generalDimens.space_small)
                                        .size(generalDimens.space_demi_large)
                                        .testTag("ratingInfoButton")
                        )
                    }

                    if (showTooltipPopup) {
                        Popup(
                                alignment = Alignment.TopStart,
                                offset = IntOffset(0, -(offset + tooltipHeightPx)),
                                onDismissRequest = { showTooltipPopup = false }
                        ) {
                            RateToolTipsMessageView(
                                    modifier = Modifier.onSizeChanged {
                                        tooltipHeightPx = it.height
                                    }.testTag("ratingMessage"),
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
            tileItem.locationDescription.nullIfEmpty()?.let {
                if (tileItem.ratingText != null) {
                    Image(
                            painter = painterResource(R.drawable.ic_three_dot_vertical_10),
                            contentDescription = null,
                            modifier = Modifier.padding(horizontal = generalDimens.space_demi_large)
                    )
                }
                Image(
                        painter = painterResource(R.drawable.ic_location_10),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.actionDisabledAlternate),
                        modifier = Modifier
                                .size(generalDimens.space_demi_large)
                                .testTag("locationIcon")
                )
                Text(
                        text = it,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        modifier = Modifier.padding(
                                start = generalDimens.space_small
                        ).testTag("locationDistance")
                )
            }
            tileItem.brandTierResId?.let {
                if (tileItem.ratingText.isNullOrEmpty().not() || tileItem.locationDescription.isNullOrEmpty().not()) {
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
                        modifier = Modifier.testTag("tileHotelTier")
                )
            }
        }
//Requirement change - to hide tags, so comment first
//        HotelTagsView(
//                tileItem = tileItem
//        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HotelTagsView(
        tileItem: SearchResultsHotelTileItem,
        modifier: Modifier = Modifier
) {
    if (tileItem.amenityTags.isNotEmpty()) {
        FlowRow(
                modifier = modifier,
                maxLines = 1,
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_small)
        ) {
            tileItem.amenityTags.forEach { amenity ->
                amenity.textResId?.let {
                    if (amenity == Amenity.NEW_HOTEL) {
                        ChipFilter(
                                label = stringResource(it),
                                labelColor = colors.iconBasic,
                                borderColor = colors.iconBasic
                        )
                    } else {
                        ChipFilter(
                                label = stringResource(it),
                        )
                    }
                }
            }
        }
    }
}

@Preview(uiMode = UI_MODE_NIGHT_NO, showBackground = true, locale = "zh")
@Composable
private fun SearchResultsHotelContentPreview() {
    BonvoyTheme {
        SearchResultsHotelContent(
            tileItem = SearchResultsHotelTileItem(
                propertyCode = "propertyCode",
                hotelName = "Le Meridian Piccadilly",
                brandCode = "brandCode",
                brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                subheading = "subheading",
                rateLabel = "Lowest Regular Rate",
                rateLabelColor = R.color.default_text,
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
                isMandatoryFeeTooltipFFEnabled = true,
                amenityTags = listOf(
                    Amenity.NEW_HOTEL, Amenity.FREE_BREAKFAST,
                    Amenity.EV_CHARGING_STATION, Amenity.NEW_HOTEL,
                    Amenity.FREE_BREAKFAST, Amenity.EV_CHARGING_STATION
                )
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