package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.features.booking.common.CarouselIndicatorHelper
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.model.property.ImageModel
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import kotlin.math.roundToInt

/**
 * A CardView showing basic hotel information, imageview, title, rating, rate or points.
 */
data class SearchResultsHotelCardTileItem(
        val propertyCode: String,
        val hotelName: String,
        @StringRes val brandTierResId: Int?,
        val imageURL: String,
        val rating: Float?,
        val reviewCount: Int?,
        val rate: Int?,
        val points: String?,
        val pointValue: Int?,
        val baseRate: String?,
        val fullRate: String?,
        val initialPrice: RatePrice?,
        val markerPermutation: String?,
        val primaryRateContentDescription: String?,
        val currency: String,
        val brandCode: String,
        val initialBadgeTitle: String? = null,
        val goToFlexCalendar: Boolean,
        val isPermutation: Boolean,
        val goToDialer: Boolean,
        val notActionable: Boolean,
        val phoneNumber: String,
        val isReviewVisible: Boolean,
        val isMaxHotel: Boolean,
        @DrawableRes val hotelLogoImageRes: Int?,
        private val searchResultsUtils: SearchResultsUtils,
        private val searchModel: SearchModel,
        val propertyLARModel: SelectedPropertyModel.PropertyLARModel,
        private val action: SearchResultsHotelCardTileActions,
        private val contentResolver: MRTContentResolver,
        private val isWishListFFEnabled: Boolean,
        private val wishlistInfoActions: WishListInfoActions
) : GenericItem(), WishListInfoActions by wishlistInfoActions {

    fun onHotelCardTileCreated(lifecycleOwner: LifecycleOwner) {
        if (isWishListFFEnabled) {
            lifecycleOwner.lifecycleScope.launchWhenCreated {
                this.collectWishListStatus(propertyCode) { isAdded ->
                    _wishlistPropertyLiveData.postValue(
                            WishListUtils.getWishlistPropertyHeartRes(isAdded)
                    )
                    _wishlistContentDescriptionResID.postValue(
                            WishListUtils.getWishlistAdaRes(isAdded)
                    )
                }
            }
        }
    }

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }
    private val tenThousandsUnit by lazy {
        contentResolver.getString(R.string.CURRENCY_UNIT_TEN_THOUSANDS)
    }

    private val initialRate = rate?.let { intValue ->
        when {
            intValue < 100_000 -> decimalFormatter.format(intValue)
            else -> "${(intValue / 10_000f).roundToInt()}${tenThousandsUnit}"
        }
    }
    val currencySymbol = initialPrice?.getCurrencyType()?.symbol.orEmpty()
    val permutation = searchResultsUtils.getSearchResultsReason(propertyLARModel, searchModel)

    /**
     * Used to initialize the Booking.SelectedProperty.LarModel for HotelDetails footer
     * ex. Pair(125, "USD / Night")
     */
    val ratePair = rate?.let { rate ->
        Pair(rate, currency)
    }

    val pointsLabel = points?.let { R.string.POINTS_STAY }
    val goToEditGuests: Boolean = propertyLARModel.isMaxOccupancyExceeded()

    val ratingText: String? = rating?.takeIf { !isMaxHotel }?.let {
        StringBuilder().apply {
            append(contentResolver.getString(R.string.RATING_FORMAT_SHORT, it))
            if (isReviewVisible && reviewCount != null) {
                append(" ($reviewCount)")
            }
        }.toString()
    }?.takeIf { it.isNotBlank() }

    val permutationDivider = ratingText?.let { R.drawable.ic_vertical_divider_10 }

    private val _wishlistPropertyLiveData: MutableLiveData<Int?> by lazy {
        MutableLiveData<Int?>().apply {
            postValue(null)
        }
    }
    val wishlistPropertyLiveData: LiveData<Int?> = _wishlistPropertyLiveData

    private val _wishlistContentDescriptionResID: MutableLiveData<Int?> by lazy {
        MutableLiveData<Int?>().apply {
            postValue(null)
        }
    }
    val wishlistContentDescriptionResID: LiveData<Int?> = _wishlistContentDescriptionResID

    private val ratingReviewAda: String? = rating?.let {
        StringBuilder().apply {
            append(contentResolver.getString(R.string.RATING_FORMAT, it))
            if (isReviewVisible && reviewCount != null) {
                append(contentResolver.getString(R.string.REVIEW_FORMAT, reviewCount))
            }
        }.toString()
    }

    val cardContentDescription = mutableListOf<String>().apply {
        add(hotelName)
        ratingReviewAda?.let { add(it) }
        markerPermutation?.let { add(it) }
        primaryRateContentDescription?.let { add(it) }
        pointsLabel?.let { add(contentResolver.getString(it)) }
                ?: add(currency) // ex. "Points / Stay" OR "USD / Night"
        add(contentResolver.getString(R.string.IMAGE_GALLERY_SWIPE_TO_LOAD_MORE_ADA))
    }.joinToString()

    val startingPos: Int = 0
    private var galleryItemsCollected = false
    private val _galleryCardItem = MutableLiveData<List<ImageModel>>(buildInitialGallery())
    val galleryCardItem: LiveData<List<ImageModel>> = _galleryCardItem

    private fun buildInitialGallery(): List<ImageModel> {
        val initSize = 5
        val list = mutableListOf<ImageModel>()
        list.add(ImageModel(imageUrl = this.imageURL))
        repeat(initSize - 1) {
            list.add(ImageModel(imageUrl = ""))
        }
        return list
    }

    fun loadImages(indicatorHelper: CarouselIndicatorHelper? = null) {
        if (!galleryItemsCollected) {
            galleryItemsCollected = true
            lifecycleScope.launch {
                val imageModels =
                        action.onLoadGalleryItemsForCardTile(propertyCode).filterNot { model ->
                            model.imageUrl.equals(imageURL, ignoreCase = true)
                        }

                val updatedImages = mutableListOf<ImageModel>().apply {
                    _galleryCardItem.value?.let { existingItems ->
                        add( existingItems.first() )
                    }
                    addAll(imageModels)
                }

                _galleryCardItem.postValue(updatedImages)
                indicatorHelper?.updateIndicatorCount(updatedImages.size)
            }
        }
    }

    private val _dynamicPrice = MutableLiveData<String?>().apply {
        val price = when {
            isPermutation -> null
            points != null -> points
            else -> initialRate
        }
        postValue(price)
    }
    val dynamicPriceLD: LiveData<String?> = _dynamicPrice

    private val _badgeTitle = MutableLiveData<String?>().apply { postValue(initialBadgeTitle) }
    val badgeTitle: LiveData<String?> = _badgeTitle

    override fun getItemActionCallback(): GenericItemActionCallback = action
    override fun getLayoutId() = R.layout.list_item_search_results_hotel_card_tile_10
    override fun sectionMatcher(): Int = this.hashCode()

    /**
     * Displays the price based on priority:
     * If there is a Permutation, the rate option is hidden.
     * Points will be displayed if available, otherwise either fullRate or baseRate is shown.
     */
    fun setFullPrice(isChecked: Boolean) {
        val dPrice = when {
            isPermutation -> null
            points != null -> points
            isChecked -> fullRate
            else -> baseRate
        }
        _dynamicPrice.postValue(dPrice)
    }

    /**
     * Updates the recently viewed badge title on hotel tile state
     */
    fun setBadgeTitle(badgeTitle: String?) {
        _badgeTitle.postValue(badgeTitle)
    }

}

interface SearchResultsHotelCardTileActions : GenericItemActionCallback {
    fun onViewRateClicked(item: SearchResultsHotelCardTileItem)
    fun onFavoriteClick(item: SearchResultsHotelCardTileItem)
    fun onHotelInfoCardClick(item: SearchResultsHotelCardTileItem)
    suspend fun onLoadGalleryItemsForCardTile(propertyCode: String): List<ImageModel>
}

private const val WISHLIST_INITIAL_STATE = 0
