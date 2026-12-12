package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model

import android.view.View
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.ADAUtils.buildSectionContentDescription
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.CarouselIndicatorHelper
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import kotlin.math.roundToInt

/**
 * LEGAL REQUIREMENT:
 * (1) English locale
 * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
 * (3) Mandatory Fees FF is ON
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
 */
data class SearchResultsHotelTileItem(
        val propertyCode: String,
        val hotelName: String,
        val brandCode: String,
        @StringRes val brandTierResId: Int?,
        val subheading: String?,
        val rateLabel: String?,
        @ColorRes val rateLabelColor: Int,
        val offerName: String?,
        val rating: Float?,
        val reviewCount: Int?,
        val locationDescription: String?,
        val currencyLabel: String, // ex. "USD / Night" or "Points / Stay"
        val currencyPrefix: String? = null,
        val initialBadgeTitle: String? = null,
        @DrawableRes val hotelLogoImageRes: Int?,
        val defaultImageURL: String,
        val latitude: Double,
        val longitude: Double,
        val mandatoryFee: String?,
        val isOfferAvailable: Boolean,
        private val imageContentDescription: String,
        val initialPrice: RatePrice?,
        val basePrice: Double?,
        val fullPrice: Double?,
        private val isFullPrice: Boolean,
        private val bookable: Boolean,
        val searchModel: SearchModel,
        val propertyLARModel: SelectedPropertyModel.PropertyLARModel,
        val phoneNumber: String,
        val countryCode: String,
        val isReviewVisible: Boolean,
        val isPermutation: Boolean,
        val isMaxHotel: Boolean,
        val isPointSaversRate: Boolean,
        val isMandatoryFeeTooltipFFEnabled: Boolean,
        val amenityTags: List<Amenity> = emptyList(),
        private val action: SearchResultsHotelTileActions,
        private val searchResultsUtils: SearchResultsUtils,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val isWishListFFEnabled: Boolean,
        private val wishlistInfoActions: WishListInfoActions
) : GenericItem(), WishListInfoActions by wishlistInfoActions {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }
    private val tenThousandsUnit by lazy {
        contentResolver.getString(R.string.CURRENCY_UNIT_TEN_THOUSANDS)
    }
    var startingPos: Int = 0
    private var galleryItemsCollected = false
    val pointValue: Int? = if (!isPermutation) propertyLARModel.points else null
    val initialRate = initialPrice?.originValue?.zeroOrNegativeToNull()?.toInt()

    val isNewOpen = amenityTags.contains(Amenity.NEW_HOTEL)

    /**
     * Used to initialize the Booking.SelectedProperty.LarModel for HotelDetails footer
     * ex. Pair(125, "USD / Night")
     */
    val ratePair: Pair<Int, String>? by lazy {
        initialRate?.let { Pair(it, currencyLabel) }
    }
    val baseRate = basePrice?.let { price ->
        getFormattedRateOrPoint(price.toInt())
    }
    val fullRate = fullPrice?.let { price ->
        getFormattedRateOrPoint(price.toInt())
    }
    val formattedPoints = pointValue?.let { point ->
        getFormattedRateOrPoint(point)
    }
    val pointsRateOnly: Boolean = pointValue != null && basePrice == null && fullPrice == null

    val permutation = searchResultsUtils.getSearchResultsReason(propertyLARModel, searchModel)
    val permutationListCopy =
            permutation.getListCopy(contentResolver, dateResolver, propertyLARModel)

    val currencySymbol = initialPrice?.getCurrencyType()?.symbol.orEmpty()

    /**
     * Even though the marker logic is not used directly by this list tile item,
     * the way the map card GenericItem is built is by mapping a list of list items
     * to the map cards. This is so that the logic to init both can be more easily reused.
     * TODO: In a later PR we can rework the way these GenericItems are being init so that
     * TODO: we don't have to use the list items as a passthrough to init the map cards.
     */
    val markerPermutation = permutation.getMapCopy(
            contentResolver = contentResolver,
            dateResolver = dateResolver,
            propertyLARModel = propertyLARModel
    )

    val markerTitle = when {
        !markerPermutation.isNullOrBlank() -> Pair(markerPermutation, markerPermutation)
        !formattedPoints?.priceText.isNullOrBlank() ->
            "${getFormattedUIRateOrPointString(formattedPoints)} ${
                contentResolver.getString(
                        R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE
                )
            }".let {
                Pair(it, it)
            }

        else -> {
            val firstUIRate = getFormattedUIRateOrPointString(fullRate)
            val secondUIRate = getFormattedUIRateOrPointString(baseRate)
            Pair(
                    "$currencySymbol${firstUIRate.orEmpty()} ${initialPrice?.originCurrency.orEmpty()}",
                    "$currencySymbol${secondUIRate.orEmpty()} ${initialPrice?.originCurrency.orEmpty()}"
            )
        }
    }

    val pointsLabel = formattedPoints?.let { R.string.SEARCH_RESULTS_POINTS_STAY }
    val showSecondaryRate = pointValue != null && initialRate != null && !isPermutation

    @StringRes
    val buttonLabelRes = permutation.listButtonText

    val goToEditGuests = propertyLARModel.isMaxOccupancyExceeded()
    val goToFlexCalendar = buttonLabelRes == R.string.PROPERTY_SEARCH_RESULTS_BROWSE_DATES
    val goToDialer = buttonLabelRes == R.string.PROPERTY_CALL_TO_BOOK
    val notActionable = buttonLabelRes == null

    private val ratingLabel =
            contentResolver.getString(R.string.REVIEW_FORMAT, reviewCount.getOrDefault())

    private val ratingReviewAda: String? = rating?.takeIf { !isMaxHotel }?.let {
        StringBuilder().apply {
            append(contentResolver.getString(R.string.RATING_FORMAT, it))
            if (isReviewVisible && reviewCount != null) {
                append(" $ratingLabel")
            }
        }.toString()
    }

    val ratingText: String? = rating?.takeIf { !isMaxHotel }?.let {
        StringBuilder().apply {
            append(contentResolver.getString(R.string.RATING_FORMAT_SHORT, it))
            if (isReviewVisible && reviewCount != null) {
                append(" ($reviewCount)")
            }
        }.toString()
    }

    val ratingDrawable = R.drawable.ic_grey_star_10.takeIf { !isMaxHotel }

    private val _isFullPrice = MutableLiveData<Boolean>().apply { postValue(isFullPrice) }
    val isFullPriceLD: LiveData<Boolean> = _isFullPrice

    private val _shouldDisplayTaxesAndFees = MediatorLiveData<Boolean>()
    val shouldDisplayTaxesAndFees: LiveData<Boolean> = _shouldDisplayTaxesAndFees

    private val _selectedRate = MediatorLiveData<UiRate?>()
    val selectedRateLD: LiveData<UiRate?> = _selectedRate

    private val _mandatoryFeeDescription = MediatorLiveData<String?>()
    val mandatoryFeeDescription: LiveData<String?> = _mandatoryFeeDescription

    private val _taxesAndFeesContentDescription = MediatorLiveData<String?>()
    val taxesAndFeesContentDescription: LiveData<String?> = _taxesAndFeesContentDescription

    private val _secondaryRate = MediatorLiveData<String?>()
    val secondaryRateLD: LiveData<String?> = _secondaryRate

    private val _rateContentDescription = MediatorLiveData<String?>()
    val rateContentDescription: LiveData<String?> = _rateContentDescription

    private val _badgeTitle = MutableLiveData<String?>().apply { postValue(initialBadgeTitle) }
    val badgeTitle: LiveData<String?> = _badgeTitle

    private val _wishlistLiveData: MutableLiveData<Boolean?> = MutableLiveData<Boolean?>(null)
    val wishlistLiveData: LiveData<Boolean?> = _wishlistLiveData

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

    private val _hideTaxesAndFeesAccessibilityRole = MediatorLiveData<Boolean>()
    val hideTaxesAndFeesAccessibilityRole: LiveData<Boolean> = _hideTaxesAndFeesAccessibilityRole

    private val _showMandatoryFeeClickableView = MediatorLiveData<Boolean>()
    val showMandatoryFeeClickableView: LiveData<Boolean> = _showMandatoryFeeClickableView

    init {
        _shouldDisplayTaxesAndFees.addSource(isFullPriceLD) { taxesAndFeesLabelToggled ->
            val taxesAndFeesLabelEligible = !isPermutation && !pointsRateOnly
            _shouldDisplayTaxesAndFees.postValue(
                    taxesAndFeesLabelEligible && taxesAndFeesLabelToggled
            )
        }

        _mandatoryFeeDescription.addSource(isFullPriceLD) { fullPrice ->
            val description = when {
                isPermutation || fullPrice -> null
                else -> mandatoryFee
            }
            _mandatoryFeeDescription.postValue(description)
        }

        _taxesAndFeesContentDescription.addSource(isFullPriceLD) { fullPrice ->
            val contentDesc = when {
                isPermutation -> null
                fullPrice -> contentResolver.getString(R.string.FULL_PRICE_DISPLAY_LABEL)
                !isMandatoryFeeTooltipFFEnabled && !fullPrice -> mandatoryFee
                isMandatoryFeeTooltipFFEnabled && mandatoryFee != null && !fullPrice ->
                    "$mandatoryFee, ${
                        contentResolver.getString(
                                R.string.MANDATORY_FEE_DETAILS
                        )
                    }"

                else -> null
            }
            _taxesAndFeesContentDescription.postValue(contentDesc)
        }

        _selectedRate.addSource(isFullPriceLD) { fullPrice ->
            val selected = when {
                isPermutation -> null
                formattedPoints?.priceText != null -> formattedPoints
                fullPrice -> fullRate
                else -> baseRate
            }
            _selectedRate.postValue(selected)
        }

        _secondaryRate.addSource(isFullPriceLD) { fullPrice ->
            val secondary = when {
                isPermutation -> null
                fullPrice -> fullRate
                else -> baseRate
            }
            val uiSecondary = getFormattedUIRateOrPointString(secondary)
            _secondaryRate.postValue(uiSecondary)
        }

        _hideTaxesAndFeesAccessibilityRole.addSource(
                mandatoryFeeDescription
        ) { mandatoryFeeDescription ->
            _hideTaxesAndFeesAccessibilityRole.postValue(
                    !isMandatoryFeeTooltipFFEnabled || mandatoryFeeDescription == null
            )
        }

        _showMandatoryFeeClickableView.addSource(
                mandatoryFeeDescription
        ) { mandatoryFeeDescription ->
            _showMandatoryFeeClickableView.postValue(
                    isMandatoryFeeTooltipFFEnabled && mandatoryFeeDescription != null
            )
        }
    }

    fun onHotelTileCreated(current: LifecycleOwner) {
        if (isWishListFFEnabled) {
            current.lifecycleScope.launchWhenCreated {
                this.collectWishListStatus(propertyCode) { isAdded ->
                    _wishlistLiveData.postValue(isAdded)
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

    val hotelInfoContentDescription = mutableListOf<String>().apply {
        add(hotelName)
        ratingReviewAda?.let { add(it) }
        locationDescription?.let { add(it) }
    }.joinToString()

    private val _galleryTileItems = MutableLiveData<List<RoomGalleryTileComposeItem>>().apply {
        val galleryList = listOf(
                buildGalleryItem(0, defaultImageURL),
                buildGalleryItem(1, altText = imageContentDescription),
                buildGalleryItem(2, altText = imageContentDescription),
                buildGalleryItem(3, altText = imageContentDescription),
                buildGalleryItem(4, altText = imageContentDescription)
        )
        postValue(galleryList)
    }
    val galleryTileItems: LiveData<List<RoomGalleryTileComposeItem>> = _galleryTileItems

    override fun getLayoutId() = 0
    override fun getItemActionCallback(): GenericItemActionCallback = action
    override fun getItemId() = propertyCode.hashCode()
    override fun sectionMatcher(): Int = subheading.hashCode()

    override fun getHeaderLayoutId(): Int? = subheading?.let {
        R.layout.list_item_search_results_sub_header_tile_10
    }

    override fun bindHeaderLayout(view: View, sectionCount: Int): String? {
        subheading?.let {
            view.findViewById<TextView>(R.id.item_search_results_sub_header_title_text_view)?.text =
                    it
            return view.buildSectionContentDescription(it, sectionCount)
        }

        return null
    }

    fun loadImages(indicatorHelper: CarouselIndicatorHelper? = null) {
        if (!galleryItemsCollected) {
            galleryItemsCollected = true
            lifecycleScope.launch {
                val imageModels =
                        action.onLoadGalleryItems(propertyCode).filterNot { model ->
                            model.imageUrl.equals(defaultImageURL, ignoreCase = true)
                        }

                val updatedImages = mutableListOf<RoomGalleryTileComposeItem>().apply {
                    _galleryTileItems.value?.let { existingItems ->
                        add(
                                existingItems.first()
                        )
                    }
                    addAll(
                            imageModels.mapIndexed { position, model ->
                                buildGalleryItem(
                                        position + 1,
                                        model.imageUrl,
                                        model.alternateText.orEmpty(),
                                        model.title.orEmpty(),
                                        imageModels.size
                                )
                            }
                    )
                }

                _galleryTileItems.postValue(updatedImages)
                indicatorHelper?.updateIndicatorCount(updatedImages.size)
            }
        }
    }

    fun onGalleryImageClicked(item: RoomGalleryTileComposeItem) {
        action.onGalleryImageClick(item, ratePair, propertyLARModel)
    }

    /**
     * Changes the fullPrice state and verifies the correct _secondaryRate, _selectedRate, _priceDescription
     * with respect to _isFullPrice value
     */
    fun setFullPrice(isChecked: Boolean) {
        _isFullPrice.postValue(isChecked)
    }

    /**
     * Updates the recently viewed badge title on hotel tile state
     */
    fun setBadgeTitle(badgeTitle: String?) {
        _badgeTitle.postValue(badgeTitle)
    }

    /**
     * Creates the Gallery Item for a room, containing an image, title, brand info etc.
     */
    private fun buildGalleryItem(
            position: Int,
            url: String = "",
            altText: String = "",
            title: String = "",
            galleryTileItemsSize: Int? = null
    ): RoomGalleryTileComposeItem =
        RoomGalleryTileComposeItem(
                    imageURL = url,
                    propertyCode = propertyCode,
                    imageCaption = hotelName,
                    brandCode = brandCode,
                    pointValue = pointValue,
                    goToFlexCalendar = goToFlexCalendar,
                    goToDialer = goToDialer,
                    recyclerPosition = position,
                    altText = altText,
                    title = title,
                    areAllItemsFocusable = false,
                    listSize = galleryTileItemsSize,
            )

    private fun getFormattedRateOrPoint(intValue: Int) = when {
        intValue < 100_000 -> UiRate(decimalFormatter.format(intValue), false)
        else -> UiRate("${(intValue / 10_000f).roundToInt()}", true)
    }

    fun getFormattedUIRateOrPointString(value: UiRate?): String? {
        return value?.let { (value, showTenThousandsUnit) ->
            value + if (showTenThousandsUnit) tenThousandsUnit else ""
        }
    }
}

interface SearchResultsHotelTileActions : GenericItemActionCallback {
    fun onGalleryImageClick(
            item: RoomGalleryTileComposeItem,
            ratePair: Pair<Int, String>?,
            propertyLARModel: SelectedPropertyModel.PropertyLARModel
    )

    fun onViewRateButtonClick(item: SearchResultsHotelTileItem)
    fun onHotelInfoTileClick(item: SearchResultsHotelTileItem)
    suspend fun onLoadGalleryItems(propertyCode: String): List<ImageModel>
    fun onFavoriteClick(item: SearchResultsHotelTileItem)
    fun onMandatoryFeesDetailsSelect(propertyCode: String)
}

/**
 * [priceText] price or point text string
 * [showTenThousandUnit] Chinese Number Unit 万
 */
data class UiRate(
        val priceText: String,
        val showTenThousandUnit: Boolean
)
