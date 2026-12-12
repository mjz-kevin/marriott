package com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model

import android.view.View
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.UserWishlistFiltersModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistFilterRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListRetryActionCallback
import com.marriott.mrt.v10.features.wishlist.adapter.WishListRetryItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListTileAction
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import com.marriott.mrt.v10.features.wishlist.wishListDetails.WishListDetailAnalytics
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.MarkerInfo
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListDetailsItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListDetailsPropertiesSavedItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListDetailsTileActions
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListGalleryTileActions
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListGalleryTileItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishlistDetailsEmptyItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishlistDetailsEmptyTileAction
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import javax.inject.Inject

@HiltViewModel
class WishListDetailsViewModel @Inject constructor(
        private val propertyRepository: PropertyRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val wishlistRepository: WishlistRepository,
        private val bookingRepository: BookingRepository,
        private val applicationScope: CoroutineScope,
        private val analytics: WishListDetailAnalytics,
        private val createWishlistAnalytics: CreateWishlistAnalytics,
        private val featureFlagRepository: FeatureFlagRepository,
        private val wishlistFilterRepository: WishlistFilterRepository
) : MarriottBaseViewModel<WishListDetailsState, WishListDetailsEvent>(
        analytics
),
        WishListDetailsTileActions,
        WishListGalleryTileActions,
        WishListTileAction,
        WishlistDetailsEmptyTileAction,
        WishListRetryActionCallback {

    private val decimalFormatter by lazy {
        DecimalFormat(mrtContentResolver.getString(R.string.decimal_format_for_big_numbers))
    }

    private var wishListId: String? = null
    var previouslySelectedMarkerId: Int? = null

    private var allWishLists: List<UserWishlist>? = null
    private var selectedWishList: UserWishlist? = null
    private val mapPropertiesReadyToRemove = mutableSetOf<String>()

    //Stores the old WishlistDetailItems before this screen loads with new set of data if any
    //To be used while cleaning up unhearted properties.
    private var oldWishlistDetailItems: List<WishListDetailsItem>? = null

    var isTalkBackTurnedOn = false
    private var isMGPLocationSearchRedesignEnabled: Boolean = false

    override fun buildInitialState(): WishListDetailsState = WishListDetailsState()

    override fun onGalleryImageClicked(item: WishListGalleryTileItem) {
        clearBookingModel()
        item.propertyCode?.let {
            sendEvent(WishListDetailsEvent.NavigateToHotelDetails(it))
        }
    }

    override fun onWishListClicked(wishListItem: WishListItem) {
        //Need to check on this implementation
    }

    override fun onWishListLongPressed(view: View) {
        selectedWishList?.let {
            sendEvent(
                    WishListDetailsEvent.NavigateToWishlistOptionsDialogFragment(
                            title = it.name,
                            wishListId = it.wishlistId,
                            propertyIds = it.properties.orEmpty()
                    )
            )
        }
    }

    override suspend fun onLoadGalleryItems(propertyCode: String): List<ImageModel> {
        val photos = propertyRepository.getMedia(propertyCode)
                .observeProperty()
                .filterTerminalValues()
                .first()

        return photos.value()?.images.orEmpty()
    }

    override fun onClickWishlistDetailCard(propertyCode: String) {
        clearBookingModel()
        sendEvent(WishListDetailsEvent.NavigateToHotelDetails(propertyCode))
    }

    override fun onClickStartBrowsing() {
        clearBookingModel()
        sendEvent(WishListDetailsEvent.NavigateToHome)
    }

    override fun onClickPropertyHeartWishlist(propertyCode: String) {
        analytics.trackWishlistPropertyHeartClick()
        sendEvent(WishListDetailsEvent.FavoriteIsClicked(propertyCode))
    }

    override fun onRetryClicked() {
        updateState { copy(isDataLoading = true) }
        wishlistRepository.userWishlist.forceUpdate()
    }

    fun removePropertyFromWishList(propertyCode: String) {
        // Keep in propertiesToBeDeleted so that while going back to previous screen we can refresh wishlist @ single shot
        val propertyItems = currentState.wishListDetailsItems
            .filterIsInstance<WishListDetailsItem>()
            .filter { it.propertyCode != propertyCode }

        analytics.trackDeleteWishlistProperty()
        //save the new list for current wishlist
        cleanUpRemovedProperty(propertyItems.map { it.propertyCode })

        if (propertyItems.isEmpty()) {
            updateState {
                copy(
                        isMapViewVisible = false
                )
            }
        }
    }

    /**
     * List of properties to delete from map view and update heart icon.
     */
    fun propertyToBeDeleted(propertyCode: String) {
        mapPropertiesReadyToRemove.contains(propertyCode)
                .let {
                    if (it) {
                        mapPropertiesReadyToRemove.remove(propertyCode)
                    } else {
                        mapPropertiesReadyToRemove.add(propertyCode)
                    }
                    updateState {
                        copy(
                                heartIcon = WishListUtils.getWishlistPropertyHeartRes(it)
                        )
                    }
                }
    }

    fun navigateToHotelDetail(propertyCode: String) {
        sendEvent(WishListDetailsEvent.NavigateToHotelDetail(propertyCode))
    }

    /**
     * Before exiting from map fragment just finish pending task
     * to delete unhearted properties from my wish
     */
    fun cleanUpWork() {
        mapPropertiesReadyToRemove.takeIf { it.isNotEmpty() }?.let { list ->

            val filteredList = oldWishlistDetailItems?.takeIf { it.isNotEmpty() }
                    ?: currentState.wishListDetailsItems.filterIsInstance<WishListDetailsItem>()

            val toSave = filteredList.toMutableList()
                    .filterNot { list.contains(it.propertyCode) }

            cleanUpRemovedProperty(toSave.map { it.propertyCode })
        }
        mapPropertiesReadyToRemove.clear()
        previouslySelectedMarkerId = null
    }

    /**
     * Setting the data that we get from navArgs
     * @param wishListId - id of the wishlist to display
     */
    fun setData(wishListId: String) = viewModelScope.launch {
        val filters = wishlistFilterRepository.getUserFiltersFlow(wishListId).first()
        val selectedAmenities = filters?.amenities.orEmpty()
        setFilterCount(filters)

        isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN)

        //Required when user perform any action in Create Wishlist/Save To modal page name should be existing page.
        createWishlistAnalytics.trackingPageName = WishListDetailAnalytics.WISHLIST_DETAIL_PAGE_NAME

        this@WishListDetailsViewModel.wishListId = wishListId

        getWishListedProperties(selectedAmenities)
    }

    /**
     * This method get called when we come from Filter Screen and reset markers displayed on Map
     * @param filteredPropertyIds: List of properties selected
     * @param count: selected amenity type count
     */
    fun resetMapView(filteredPropertyIds: List<String> = emptyList(), count: String) {
        val badgeVisible = count.toInt().isGreaterThan(0) ?: false

        if (filteredPropertyIds.isNotEmpty()) {
            viewModelScope.launch {
                //Store old WishlistItems before loading new items
                oldWishlistDetailItems = currentState.wishListDetailsItems.filterIsInstance<WishListDetailsItem>()
                updateState {
                    copy(wishListDetailsItems = emptyList())
                }

                // add logs to analyze APP-57873
                CrashReporter.leaveBreadcrumbMessageForPropertyList(
                    this.javaClass.simpleName,
                    "resetMapView>filteredPropertyIds",
                    filteredPropertyIds
                )
                val propertyResults =
                        propertyRepository.getPropertyInformation(filteredPropertyIds)
                                .observeProperties(filteredPropertyIds.size)
                                .filterTerminalValues().first().value()

                if (propertyResults?.size == filteredPropertyIds.size) {
                    val list = propertyResults.mapToWishListDetailsItem()

                    updateState {
                        copy(
                                firstLat = propertyResults.first().latitude.getOrDefault(),
                                firstLong = propertyResults.first().longitude.getOrDefault(),
                                badgeCount = count.getOrDefault(),
                                badgeVisible = badgeVisible,
                                wishListDetailsItems = list
                        )
                    }
                }
            }
        } else {
            updateState {
                copy(
                        wishListDetailsItems = emptyList(),
                        badgeCount = count.getOrDefault(),
                        badgeVisible = badgeVisible,
                )
            }
        }
    }

    /**
     * Navigate back from back button
     */
    fun navigateBack() {
        cleanUpWork()
        sendEvent(WishListDetailsEvent.NavigateBack)
    }

    /**
     * Click action for Map View
     */
    fun onWishlistDetailsMapViewClicked() {
        analytics.trackWishListMapViewButtonClick()
        selectedWishList?.let {
            analytics.trackWishlistMapViewPage()
            WishListDetailsEvent.NavigateToMapView(wishlistId = it.wishlistId)
        }?.let { sendEvent(it) }
    }

    /**
     * click action for options overflow menu
     */
    fun onWishListDetailsOptionClicked() {
        //Don't go to Options Dialog in case of wish list detail not loaded yet
        if (currentState.isDataLoading) {
            return
        }

        selectedWishList?.let {
            sendEvent(
                    WishListDetailsEvent.NavigateToWishlistOptionsDialogFragment(
                            title = it.name,
                            wishListId = it.wishlistId,
                            propertyIds = it.properties.orEmpty()
                    )
            )
        }
    }

    /**
     * Click action for delete wishlist
     */
    fun onDeleteWishListClicked() {
        sendEvent(WishListDetailsEvent.DeleteWishListEvent)
    }

    /**
     * Click action for rename wishlist
     */
    fun onRenameWishListClicked() {
        sendEvent(WishListDetailsEvent.OpenCreateWishListPopup)
        analytics.trackRenameWishlistClick()
    }

    /**
     *  fun to delete wish list and update remaining items to server.
     *  @param wishListId id of selected wishlist.
     */
    fun deleteWishList(wishListId: String) {
        viewModelScope.launch {
            val userWishLists = wishlistRepository.userWishlist
                    .observeUserWishlist().filterTerminalValues().first().value()?.wishlistList

            userWishLists?.let { allWishLists ->
                val toSave = allWishLists.toMutableList()
                        .apply { removeIf { it.wishlistId == wishListId } }
                        .mapUserWishListToWishListItems()

                sendEvent(WishListDetailsEvent.DisplayProgressLoader(true))
                wishlistRepository.updateWishList(wishlist = toSave)
                sendEvent(WishListDetailsEvent.DisplayProgressLoader(false))
                sendEvent(WishListDetailsEvent.NavigateBack)
            }
        }
        analytics.trackWishlistDeleteConfirmation()
    }

    /**
     * Display Property info tile for selected marker in map view
     */
    fun displayMarkerTile(selectedMarkerId: Int) {
        val selectedTilePosition = currentState.wishListDetailsItems
                .filterIsInstance<WishListDetailsItem>().indexOfFirst {
                    it.propertyCode.hashCode() == selectedMarkerId
                }
        val selectedTileItem = currentState.wishListDetailsItems.filterIsInstance<WishListDetailsItem>()[selectedTilePosition]

        updateState {
            copy(
                    showMarkerTile = selectedMarkerId != previouslySelectedMarkerId,
                    selectedMarkerTile = selectedTileItem,
                    heartIcon = WishListUtils.getWishlistPropertyHeartRes(
                            !mapPropertiesReadyToRemove.contains(selectedTileItem.propertyCode)
                    )
            )
        }
        if (selectedMarkerId == previouslySelectedMarkerId) {
            previouslySelectedMarkerId = null
            sendEvent(WishListDetailsEvent.UndoSelectedMarker)
        } else {
            previouslySelectedMarkerId = selectedMarkerId
        }

    }

    /**
     * fun to dismiss property tile on map also reset selected marker.
     */
    fun hideMarkerTile() = updateState {
        previouslySelectedMarkerId = null
        copy(showMarkerTile = false)
    }

    /**
     * Navigate to filter screen
     */
    fun openFilterScreen() = sendEvent(WishListDetailsEvent.NavigateToFilterFragment)

    /**
     * Clear stored filters
     */
    fun clearFilter() {
        applicationScope.launch {
            wishlistFilterRepository.clearFilters(wishListId.orEmpty())
        }
    }

    @SuppressWarnings("LongMethod")
    private fun getWishListedProperties(selectedAmenities: List<Amenity>) = viewModelScope.launch {
        val isWishlistMapViewFFEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_MAP_VIEW)

        //get wishlist
        wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues().collectLatest {
            allWishLists = it.value()?.wishlistList
            //set the found wish list
            selectedWishList = allWishLists?.firstOrNull { it.wishlistId.equals(wishListId, true) }

            val wishListDetailItems = selectedWishList?.let { nonNullWishList ->

                updateState {
                    copy(title = nonNullWishList.name)
                }
                if (nonNullWishList.properties.isNullOrEmpty()) {
                    emptyList()
                } else {
                    val idList = nonNullWishList.properties.orEmpty()
                    // add logs to analyze APP-57873
                    CrashReporter.leaveBreadcrumbMessageForPropertyList(
                        this.javaClass.simpleName,
                        "getWishListedProperties>idList",
                        idList
                    )
                    val propertyResults = propertyRepository.getPropertyInformation(propertyCodeList = idList)
                        .observeProperties(nonNullWishList.properties?.size ?: 0)
                        .filterTerminalValues()
                        .first()
                        .value()
                        ?.sortByIds(idList)

                    // Show only properties matching the applied amenities filter
                    if (selectedAmenities.isNotEmpty()) {
                        val filteredPropertyResults = getFilteredPropertyResults(propertyResults, selectedAmenities)
                        filteredPropertyResults?.mapToWishListDetailsItem()
                    } else {
                        /**
                         *  Below code is to handle when few properties has been removed from property remote API and those property are still exist in wishlist model.
                         */
                        if (propertyResults?.size == nonNullWishList.properties.orEmpty().size) {
                            //This state update required to move camera to favorite location
                            updateState {
                                copy(
                                        firstLat = propertyResults.first().latitude.getOrDefault(),
                                        firstLong = propertyResults.first().longitude.getOrDefault(),
                                        isDataLoading = true
                                )
                            }

                            propertyResults.mapToWishListDetailsItem()
                        } else {
                            // Copy valid property into remote API and return simply and wishlist flow will be collected again with updated info.

                            val propertyInfoAPIPropertyList = propertyResults?.map { propertyResult -> propertyResult.propertyCode }
                            val filteredList = nonNullWishList.properties?.filter { propertyCode ->
                                propertyInfoAPIPropertyList?.contains(propertyCode) == true
                            }
                            cleanUpRemovedProperty(filteredList)

                            return@collectLatest
                        }
                    }
                }
            }

            val resultGenericItems = getGenericItems(wishListDetailItems, isWishlistMapViewFFEnabled, it)
            updateState {
                copy(
                        isDataLoading = false,
                        wishListDetailsItems = currentState.wishListDetailsItems diffUtil resultGenericItems
                )
            }

            if (it.isError) {
                analytics.trackWishlistApiError()
            }
        }
    }

    private fun List<PropertyInfoModel>.sortByIds(ids: List<String>): List<PropertyInfoModel> {
        val orderMap = ids.mapIndexed { index, id -> id to index }.toMap()
        return this.sortedBy { item ->
            orderMap[item.propertyCode] ?: Int.MAX_VALUE
        }
    }

    // This function filters the property having the applied filters
    private suspend fun getFilteredPropertyResults(
            propertyResults: List<PropertyInfoModel>?,
            selectedAmenitiesList: List<Amenity>
    ): List<PropertyInfoModel>? {
        var filteredPropertyResults: List<PropertyInfoModel>? = emptyList()
        val selectedPropertyIdList = mutableListOf<String>()

        propertyResults?.forEach { property ->
            if (property.amenitiesFlags.let { flag ->
                        selectedAmenitiesList.all { it.isAmenitySupported(flag) }
                    }.getOrDefault()
            ) {
                selectedPropertyIdList.add(property.propertyCode)
            }
        }

        if (selectedPropertyIdList.size > 0) {
            // add logs to analyze APP-57873
            CrashReporter.leaveBreadcrumbMessageForPropertyList(
                this.javaClass.simpleName,
                "getFilteredPropertyResults>selectedPropertyIdList",
                selectedPropertyIdList
            )
            filteredPropertyResults =
                    propertyRepository.getPropertyInformation(selectedPropertyIdList)
                            .observeProperties(selectedPropertyIdList.size)
                            .filterTerminalValues().first().value()

            updateState {
                copy(
                        firstLat = filteredPropertyResults?.first()?.latitude.getOrDefault(),
                        firstLong = filteredPropertyResults?.first()?.longitude.getOrDefault(),
                        isDataLoading = true
                )
            }
        }
        return filteredPropertyResults
    }

    private fun Float.getActualRatingOrNull(): Float? = if (this == -1f) null else this

    /**
     * Clear booking model before the user
     * navigates back to the booking flow
     */
    private fun clearBookingModel() {
        viewModelScope.launch {
            bookingRepository.clearBooking()
        }
    }

    /**
     * Click action for the back button
     */
    private fun cleanUpRemovedProperty(properties: List<String>?) = applicationScope.launch {
        //Update remote server with properties deleted from wishlist
        //ApplicationScope needed here to continue Job even fragment finished as this fun getting called during onStop
        val toSave = allWishLists?.map {
            if (it.wishlistId == wishListId) {
                it.copy(properties = properties.orEmpty())
            } else {
                it
            }
        }?.mapUserWishListToWishListItems()

        wishlistRepository.updateWishList(wishlist = toSave)
    }

    private fun PropertyInfoModel.getTop2Amenities(): Pair<Amenity?, Amenity?> {
        val amenityList = Amenity.wishlistAmenityPriorityOrderList.filter { amenity ->
            amenity.isAmenitySupported(amenitiesFlags)
        }

        return when (amenityList.size) {
            0 -> Pair(null, null)
            1 -> Pair(amenityList[0], null)
            else -> Pair(amenityList[0], amenityList[1])
        }
    }

    private fun List<UserWishlist>.mapUserWishListToWishListItems(): List<WishListItem> =
            map {
                WishListItem(
                        id = it.wishlistId,
                        title = it.name,
                        propertyIds = it.properties.orEmpty()
                )
            }

    private fun List<PropertyInfoModel>.mapToWishListDetailsItem(): List<WishListDetailsItem> {
        return map { propertyInfoModel ->
            val reviews = if (propertyInfoModel.isMaxHotel.not()) {
                "${
                    mrtContentResolver.getString(
                            R.string.RATING_FORMAT_SHORT,
                            propertyInfoModel.averageOverallRating?.getActualRatingOrNull() ?: 0f
                    )
                } (${decimalFormatter.format(propertyInfoModel.totalReviewCount ?: 0)})"
            } else {
                ""
            }
            val reviewsRatingADA =
                    mrtContentResolver.getString(R.string.RATING_REVIEWS_ADA, reviews)
            val imageToUse =
                    propertyInfoModel.getPrimaryImage()?.imageUrl.orEmpty()

            val amenities = propertyInfoModel.getTop2Amenities()

            WishListDetailsItem(
                    propertyCode = propertyInfoModel.propertyCode,
                    hotelName = propertyInfoModel.propertyName,
                    reviews = reviews,
                    brandCode = propertyInfoModel.brandCode.orEmpty(),
                    propertyHasUniqueLogo = propertyInfoModel.hasUniqueLogo,
                    firstAmenityImage = amenities.first?.iconResId,
                    firstAmenityText = amenities.first?.textResId?.let { mrtContentResolver.getString(it) },
                    secondAmenityImage = amenities.second?.iconResId,
                    secondAmenityText = amenities.second?.textResId?.let {
                        mrtContentResolver.getString(
                                it
                        )
                    },
                    action = this@WishListDetailsViewModel,
                    galleryActions = this@WishListDetailsViewModel,
                    defaultImageUrl = imageToUse,
                    reviewsRatingADA = reviewsRatingADA,
                    contentResolver = mrtContentResolver,
                    markerInfo = MarkerInfo(
                            id = propertyInfoModel.propertyCode.hashCode(),
                            latitude = propertyInfoModel.latitude.getOrDefault(),
                            longitude = propertyInfoModel.longitude.getOrDefault(),
                            country = propertyInfoModel.countryCode.getOrDefault()
                    )
            )
        }
    }

    private fun getGenericItems(
            wishListDetailItems: List<WishListDetailsItem>?,
            isWishlistMapViewFFEnabled: Boolean,
            loadingState: LoadingState<UserWishlistModel>
    ): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            when {
                loadingState.isSuccess -> {
                    if (wishListDetailItems?.isNotEmpty() == true) {
                        //we have results to show
                        add(
                                WishListDetailsPropertiesSavedItem(
                                        propertiesSaved = mrtContentResolver.getString(
                                                R.string.WISHLIST_PROPERTIES_SAVED,
                                                selectedWishList?.properties?.size.getOrDefault(0)
                                        )
                                )
                        )
                        addAll(wishListDetailItems)

                        // Show MapView CTA
                        updateState { copy(isMapViewVisible = isWishlistMapViewFFEnabled && isTalkBackTurnedOn.not()) }
                    } else {
                        add(WishlistDetailsEmptyItem(this@WishListDetailsViewModel))
                    }
                }

                loadingState.isError -> {
                    //error, show retry
                    add(WishListRetryItem(actionCallback = this@WishListDetailsViewModel))
                }
            }
        }
    }

    // Sets number of applied filter count
    private fun setFilterCount(userWishlistFiltersModel: UserWishlistFiltersModel?) {
        val count = userWishlistFiltersModel?.getNumberOfSelectedFilters()
        val badgeVisible = count.isGreaterThan(0) ?: false
        updateState {
            copy(
                    badgeCount = count.toString().getOrDefault(),
                    badgeVisible = badgeVisible
            )
        }
    }

}
