package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isZero
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.util.DateUtils.getYear
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.DateUtils.toDate
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.features.booking.common.CurrencyUtils
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.GroupReservationHotelTileView
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import kotlinx.coroutines.launch
import java.text.DecimalFormat

private const val WISHLIST_INITIAL_STATE = 0

/**
 * Generic item representing an individual hotel card on the Group Reservation landing screen.
 *
 * @param eventId - The unique ID for the event
 * @param eventType - The [GroupsReslinkType] of the event
 * @param propertyCode - The code for this property, used as an item identifier as well as for wishlist and image data
 * @param propertyLogoImageRes - Image resource for the property type
 * @param images - Images to display in the carousel
 * @param hotelName - The name of the hotel for display
 * @param bookByDate - Date to be displayed in the overlay label
 * @param startDate - Starting date for which this property can be booked
 * @param endDate - End date for which this property can be booked
 * @param averageRating - Rating value for this property for display
 * @param reviewCount - Review count for this property for display
 * @param amenities - List of [Amenity] for display
 * @param rate - Rate displayed for booking this property
 * @param currencyLabel - Label for the currency used to book this property
 * @
 */
@SuppressWarnings("MultiLineIfElse")
data class GroupReservationHotelTileItem(
    val eventId: String,
    val eventType: GroupsReslinkType,
    val propertyCode: String,
    val propertyLogoImageRes: Int?,
    @StringRes val brandTierStringResId: Int?,
    val images: List<ImageModel>,
    val hotelName: String,
    val bookByDate: Long?,
    val startDate: Long,
    val endDate: Long,
    val averageRating: Float?,
    val reviewCount: Int?,
    val amenities: List<Amenity>,
    val rate: Double,
    val currencyLabel: String,
    val rateCodes: List<String>,
    private val hotelTileActions: GroupReservationHotelTileActions,
    private val wishlistInfoActions: WishListInfoActions,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver,
) : GenericComposeItem<Unit>, WishListInfoActions by wishlistInfoActions {
    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    val sectionHeader: String = StringBuilder().apply {
        val startCalendar = startDate.toCalendar()
        val endCalendar = endDate.toCalendar()
        val currentYear = System.currentTimeMillis().toCalendar().getYear()
        val isSameYear = startCalendar.getYear() == currentYear && endCalendar.getYear() == currentYear
        val startDateStr =
            if (isSameYear)
                dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY).formatMs(startDate)
            else
                dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_SHORT).formatMs(startDate)
        val endDateStr =
            if (isSameYear)
                dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY).formatMs(endDate)
            else
                dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_SHORT).formatMs(endDate)
        append(
            contentResolver.getString(
                R.string.GROUP_RESERVATIONS_BOOK_GROUPED_HOTELS_TITLE,
                startDateStr,
                endDateStr
            )
        )
    }.toString()

    var galleryStartingPos: Int = 0
    private var galleryItemsCollected = false
    private val _galleryTileItems = MutableLiveData<List<RoomGalleryTileComposeItem>>(emptyList())
    val galleryTileItems: LiveData<List<RoomGalleryTileComposeItem>> = _galleryTileItems
    val ratingDrawable = R.drawable.ic_grey_star_10

    val bookByDescription: String? = bookByDate?.let {
        // don't show the book by date if it has passed
        val date = it.toDate()
        if (date.isInFuture()) {
            val dateStr = dateResolver.dateToString(date, R.string.DATE_MONTH_DAY_YEAR_SHORT)
            contentResolver.getString(R.string.GROUP_RESERVATIONS_BOOK_BY_DESCRIPTION, dateStr.getOrDefault())
        } else {
            null
        }
    }

    val ratingText: String? = averageRating?.takeUnless { it.isZero() }?.let {
        contentResolver.getString(R.string.RATING_FORMAT_SHORT, it)
    }
    private val ratingContentDescription: String? = averageRating?.let {
        StringBuilder().apply {
            append(contentResolver.getString(R.string.RATING_FORMAT, it))
            if (reviewCount != null) {
                append(" ${contentResolver.getString(R.string.REVIEW_FORMAT, reviewCount.getOrDefault())}")
            }
        }.toString()
    }

    val primaryAmenityText: String? = amenities.getOrNull(0)?.textResId?.let {
        contentResolver.getString(it)
    }
    val primaryAmenityIconRes: Int? = amenities.getOrNull(0)?.iconResId
    val secondaryAmenityText: String? = amenities.getOrNull(1)?.textResId?.let {
        contentResolver.getString(it)
    }
    val secondaryAmenityIconRes: Int? = amenities.getOrNull(1)?.iconResId

    private val amenitiesContentDescription: String? = primaryAmenityText?.let {
        StringBuilder().apply {
            append(it)
            if (secondaryAmenityText != null) {
                append(secondaryAmenityText)
            }
        }.toString()
    }

    val propertyInfoContentDescription = mutableListOf<String>().apply {
        add(hotelName)
        ratingContentDescription?.let { add(it) }
        amenitiesContentDescription?.let { add(it) }
    }.joinToString()

    val propertyRate: String = StringBuilder().apply {
        append(CurrencyUtils.getCurrencySymbol(currencyLabel))
        append(decimalFormatter.format(rate.toInt()))
    }.toString()

    val currencyPerNightLabel: String = contentResolver.getString(
        R.string.CURRENCY_PER_NIGHT,
        currencyLabel
    )

    val propertyRateContentDescription = mutableListOf<String>().apply {
        add(propertyRate)
        add(currencyLabel)
    }.joinToString()

    private val _wishlistPropertyLiveData: MutableLiveData<Int> by lazy {
        MutableLiveData<Int>().apply {
            postValue(WISHLIST_INITIAL_STATE)
        }
    }
    val wishlistPropertyLiveData: LiveData<Int> = _wishlistPropertyLiveData

    fun onHotelTileCreated(current: LifecycleOwner) {
        updateWishlistStatus(current)
    }

    fun onGalleryImageClicked() {
        hotelTileActions.onHotelCardClicked(this)
    }

    private fun updateWishlistStatus(current: LifecycleOwner) {
        current.lifecycleScope.launch {
            this.collectWishListStatus(propertyCode) { isAdded ->
                _wishlistPropertyLiveData.postValue(
                    WishListUtils.getWishlistPropertyHeartRes(isAdded)
                )
            }
        }
    }

    fun loadCarouselImages(current: LifecycleOwner) {
        if (!galleryItemsCollected) {
            galleryItemsCollected = true
            current.lifecycleScope.launch {
                val updatedImages = mutableListOf<RoomGalleryTileComposeItem>().apply {
                    addAll(
                        List(images.size) { position ->
                            RoomGalleryTileComposeItem(
                                imageURL = images[position].imageUrl,
                                propertyCode = propertyCode,
                                imageCaption = images[position].caption,
                                recyclerPosition = position,
                                listSize = images.size,
                            )
                        }
                    )
                }
                _galleryTileItems.postValue(updatedImages)
            }
        }
    }

    @Composable
    override fun Content(processIntent: (Unit) -> Unit) {
        GroupReservationHotelTileView(
            tileItem = this,
            onHotelInfoTileClick = hotelTileActions::onHotelCardClicked,
            onGalleryImageClick = ::onGalleryImageClicked,
            onFavoriteClick = hotelTileActions::onFavoriteClicked,
            onViewRateButtonClick = hotelTileActions::onViewRateButtonClicked
        )
    }

    override fun key(index: Int) = propertyCode + index
}

interface GroupReservationHotelTileActions : GenericItemActionCallback {
    fun onFavoriteClicked(item: GroupReservationHotelTileItem)
    fun onHotelCardClicked(item: GroupReservationHotelTileItem)
    fun onViewRateButtonClicked(item: GroupReservationHotelTileItem)
}
