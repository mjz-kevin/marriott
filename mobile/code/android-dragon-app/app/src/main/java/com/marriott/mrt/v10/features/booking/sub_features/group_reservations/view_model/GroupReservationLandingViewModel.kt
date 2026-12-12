package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.core.extensions.withoutHTMLTags
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupEventType
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventImage
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationHotel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.group_reservations.GroupReservationsRepository
import com.marriott.mrt.v10.core.repositories.group_reservations.observeEventDetails
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationGroupedHotelsHeaderItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileActions
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingDetailsItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingDividerViewItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingErrorItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingImageHeaderItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
private const val MAX_GROUP_RESERVATION_LANDING_IMAGE = 3

/**
 * View model for the group reservations landing page.
 */
@HiltViewModel
class GroupReservationViewModel @Inject constructor(
    private val groupReservationsRepository: GroupReservationsRepository,
    private val propertyRepository: PropertyRepository,
    private val bookingRepository: BookingRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val dateResolver: MRTDateResolver,
    private val contentResolver: MRTContentResolver,
    private val wishlistRepository: WishlistRepository,
    private val userRepository: UserRepository,
    private val recentViewedRepository: RecentViewedRepository,
    private val brandInfo: BrandInfo,
    private val authManager: AuthManager,
    private val analytics: GroupReservationLandingAnalytics
) : MarriottBaseViewModel<GroupReservationLandingState, GroupReservationLandingEvents>(analytics),
    GroupReservationHotelTileActions,
    WishListInfoActions by WishListInfoActionImpl(
        wishlistRepository,
        userRepository,
        contentResolver,
        featureFlagRepository
    ) {

    /**
     * Enum used to represent error scenarios we may want to display within a [GroupReservationLandingErrorItem].
     */
    enum class GroupEventError(
        val titleRes: Int,
        val descriptionRes: Int,
        val buttonTitleRes: Int
    ) {
        INACTIVE(
            titleRes = R.string.GROUP_RESERVATIONS_ERROR_INACTIVE_TITLE,
            descriptionRes = R.string.GROUP_RESERVATIONS_ERROR_INACTIVE_DESCRIPTION,
            buttonTitleRes = R.string.SEARCH_LABEL
        ),
        NO_AVAILABILITY(
            titleRes = R.string.GROUP_RESERVATIONS_ERROR_AVAILABILITY_TITLE,
            descriptionRes = R.string.GROUP_RESERVATIONS_ERROR_AVAILABILITY_DESCRIPTION,
            buttonTitleRes = R.string.SEARCH_LABEL
        )
    }

    override fun buildInitialState() = GroupReservationLandingState()

    /**
     * Fire [GroupReservationLandingEvents.NavigateBack] event to navigate back to home screen.
     */
    fun onBackClicked() = sendEvent(GroupReservationLandingEvents.NavigateBack)

    fun onLinkClicked(url: String) {
        sendEvent(
            GroupReservationLandingEvents.OpenLink(url = url)
        )
        analytics.trackLinkClicked()
    }

    override fun onFavoriteClicked(item: GroupReservationHotelTileItem) {
        viewModelScope.launch {
            if (authManager.customerIdFlow.first().isEmpty()) {
                sendEvent(GroupReservationLandingEvents.NavigateToWishListPrompt)
            } else {
                addPropertyToWishlist(item.propertyCode).let { actionResult ->
                    when (actionResult) {
                        is WishListActionResult.LaunchBottomSheet -> sendEvent(
                            GroupReservationLandingEvents.NavigateToCreateWishList(
                                propertyId = item.propertyCode,
                                mode = actionResult.viewMode
                            )
                        )

                        is WishListActionResult.Complete -> displayWishlistConfirmationMessage(
                            message = actionResult.message,
                            propertyId = item.propertyCode
                        )
                    }
                }
            }
        }
    }

    override fun onHotelCardClicked(item: GroupReservationHotelTileItem) {
        viewModelScope.launch {
            bookingRepository.createDeepLinkBookingModelForGroupsReservation(
                eventId = item.eventId,
                eventType = item.eventType,
                propertyCode = item.propertyCode
            )
            sendEvent(GroupReservationLandingEvents.NavigateToHotelDetails)

            analytics.trackHotelClicked()
        }
    }

    override fun onViewRateButtonClicked(item: GroupReservationHotelTileItem) {
        viewModelScope.launch {
            bookingRepository.createDeepLinkBookingModelForGroupsReservation(
                eventId = item.eventId,
                eventType = item.eventType,
                propertyCode = item.propertyCode
            )
            sendEvent(GroupReservationLandingEvents.NavigateToRoomList)

            analytics.trackRateClicked()
        }
    }

    /**
     * Clear the group reservation search event, when we navigate back from Group Booking Flow, so that in other
     * places like Search Hub / Date Selection / Calendar Modal, they will get that it's not a group booking event.
     */
    fun clearGroupReservationEventInBookingModel() {
        viewModelScope.launch {
            val booking = bookingRepository.booking().first()
            if (!booking.staging.isGroupEventSearch) return@launch
            bookingRepository.clearBooking()
        }
    }

    /**
     * Fetches event details for the [eventId] captured from the reslink deep link.
     * On successful receipt of a [GroupReservationModel], proceed to load
     * [PropertyInfoModel] for each property associated with the event and ultimately
     * parse the details in [processEventDetails].
     *
     * @param eventId - the id of the event for which we want to fetch details
     */
    fun fetchEventDetails(eventId: String?, eventType: String?) {
        viewModelScope.launch {
            val reslinkType = GroupEventType.fromString(eventType).groupsReslinkType

            if (eventId != null) {
                // retrieve event details
                groupReservationsRepository.getEventDetails(
                    eventId = eventId,
                    eventType = reslinkType
                ).observeEventDetails().filterTerminalValues().first().let { groupResModelLoadingState ->
                    if (groupResModelLoadingState.isSuccess) {
                        groupResModelLoadingState.value()?.let { groupResModel ->
                            // retrieve details for available property list
                            fetchPropertyInfoList(groupResModel)
                        }
                    } else {
                        groupResModelLoadingState.getApiError()?.let {
                            sendEvent(
                                GroupReservationLandingEvents.DisplayErrorMessage(
                                    contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                                )
                            )
                        }
                    }
                }
            } else {
                sendEvent(
                    GroupReservationLandingEvents.DisplayErrorMessage(
                        contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                    )
                )
            }
        }
    }

    private suspend fun fetchPropertyInfoList(groupReservationModel: GroupReservationModel) {
        // if we don't have hotel info, skip this call and process the empty list for unavailability scenario
        if (groupReservationModel.hotels.isEmpty()) {
            processEventDetails(groupReservationModel, emptyList())
            return
        }

        propertyRepository.getPropertyInformation(
            propertyCodeList = groupReservationModel.hotels.map { groupResHotel ->
                groupResHotel.propertyId
            }
        ).observeProperties(
            groupReservationModel.hotels.size
        ).filterTerminalValues().first().let { propertyInfoLoadingState ->
            if (propertyInfoLoadingState.isSuccess) {
                propertyInfoLoadingState.value()?.let { propertyInfoModelList ->
                    processEventDetails(groupReservationModel, propertyInfoModelList)
                }
            } else {
                propertyInfoLoadingState.getApiError()?.let {
                    sendEvent(
                        GroupReservationLandingEvents.DisplayErrorMessage(
                            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                        )
                    )
                }
            }
        }
    }

    private fun processEventDetails(
        groupReservationModel: GroupReservationModel,
        propertyInfoList: List<PropertyInfoModel>
    ) {
        viewModelScope.launch {
            // build view items from results
            val items = mutableListOf<GenericComposeItem<*>>().apply {
                add(buildEventImageHeaderItem(groupReservationModel))
                add(buildEventDetailsItem(groupReservationModel))
                // handle potential errors before building hotel items
                if (!groupReservationModel.isActive || groupReservationModel.isExpired) {
                    // if the event is inactive or is in the past, display an inactive error
                    add(eventErrorItemFor(GroupEventError.INACTIVE))
                } else if (groupReservationModel.hotels.isEmpty()) {
                    // if no hotel info was provided, display an availability error
                    add(eventErrorItemFor(GroupEventError.NO_AVAILABILITY))
                } else {
                    addAll(buildHotelItems(groupReservationModel, propertyInfoList))
                }
            }

            // update view state
            updateState {
                copy(
                    isLoading = false,
                    eventName = groupReservationModel.eventName,
                    items = items,
                )
            }

            // update recently viewed data
            updateLastViewedTime(groupReservationModel)
        }
    }

    private fun buildEventImageHeaderItem(
        groupReservationModel: GroupReservationModel
    ): GroupReservationLandingImageHeaderItem {
        return GroupReservationLandingImageHeaderItem(
            eventImages = groupReservationModel.eventImages
                .orEmpty()
                .take(MAX_GROUP_RESERVATION_LANDING_IMAGE)
                .ifEmpty {
                    listOf(
                        GroupReservationEventImage(
                            name = "",
                            link = "marriott://drawable/group_reservation_event_image_default",
                        )
                    )
                }
        )
    }

    private fun buildEventDetailsItem(
        groupReservationModel: GroupReservationModel
    ): GroupReservationLandingDetailsItem {
        return GroupReservationLandingDetailsItem(
            eventId = groupReservationModel.eventId,
            eventName = groupReservationModel.eventName,
            eventStartDate = groupReservationModel.formattedEventDate(),
            eventDescription = groupReservationModel.eventDescription?.withoutHTMLTags(),
            primaryEventLink = groupReservationModel.eventLinks?.getOrNull(0),
            secondaryEventLink = groupReservationModel.eventLinks?.getOrNull(1),
            onLinkClicked = ::onLinkClicked,
        )
    }

    private fun buildDividerItem(): GroupReservationLandingDividerViewItem {
        return GroupReservationLandingDividerViewItem()
    }

    @SuppressWarnings("NestedBlockDepth")
    private suspend fun buildHotelItems(
        groupReservationModel: GroupReservationModel,
        propertyInfoList: List<PropertyInfoModel>
    ): List<GenericComposeItem<*>> {
        val items = mutableListOf<GenericComposeItem<*>>()
        val hotelComparator = Comparator<GroupReservationHotel> { hotel1, hotel2 ->
            when {
                hotel1.availableStartDate > hotel2.availableStartDate -> 1
                hotel1.availableStartDate < hotel2.availableStartDate -> -1
                hotel1.availableEndDate < hotel2.availableEndDate -> 1
                hotel1.availableEndDate > hotel2.availableEndDate -> -1
                else -> 0
            }
        }
        var lastHotel: GroupReservationHotel? = null
        val sortedHotels = groupReservationModel.hotels.sortedWith(hotelComparator)
        val sectionHotelItems = mutableListOf<GroupReservationHotelTileItem>()
        sortedHotels.forEach { hotel ->
            val propertyInfoModel = propertyInfoList.firstOrNull {
                it.propertyCode.equals(hotel.propertyId, true)
            }
            propertyInfoModel?.let { matchingPropertyInfoModel ->
                val hotelTitleItem = hotelTileItemFor(
                    eventId = groupReservationModel.eventId,
                    eventType = groupReservationModel.eventType,
                    groupReservationHotel = hotel,
                    propertyInfoModel = matchingPropertyInfoModel
                )
                val lastCheckedHotel = lastHotel
                if (lastCheckedHotel != null &&
                    sectionHotelItems.isNotEmpty() &&
                    lastCheckedHotel.availableDatesId != hotel.availableDatesId
                ) {
                    items.add(GroupReservationGroupedHotelsHeaderItem(sectionHotelItems.first().sectionHeader))
                    sectionHotelItems.sortBy { item -> item.rate }
                    sectionHotelItems.forEach { item ->
                        items.add(item)
                        items.add(buildDividerItem())
                    }
                    sectionHotelItems.clear()
                }
                sectionHotelItems.add(hotelTitleItem)
                lastHotel = hotel
            }
        }
        if (sectionHotelItems.isNotEmpty()) {
            items.add(GroupReservationGroupedHotelsHeaderItem(sectionHotelItems.first().sectionHeader))
            sectionHotelItems.sortBy { item -> item.rate }
            sectionHotelItems.forEach { item ->
                items.add(item)
                items.add(buildDividerItem())
            }
        }
        return items
    }

    @SuppressWarnings("ArgumentListWrapping")
    private suspend fun hotelTileItemFor(
        eventId: String,
        eventType: GroupsReslinkType,
        groupReservationHotel: GroupReservationHotel,
        propertyInfoModel: PropertyInfoModel
    ): GroupReservationHotelTileItem {
        // fetch images
        val imageModels = imagesFor(propertyInfoModel)

        // parse amenities
        var keyAmenities = Amenity.getPrimaryAmenities().filter { amenity ->
            amenity.isAmenitySupported(propertyInfoModel.amenitiesFlags)
        }
        if (keyAmenities.isEmpty()) {
            keyAmenities = Amenity.getSecondaryAmenities().filter { amenity ->
                amenity.isAmenitySupported(propertyInfoModel.amenitiesFlags)
            }
        }

        // parse rate
        val displayedRate = groupReservationHotel.miniHotelDetails.first().rates.first()

        return GroupReservationHotelTileItem(
            eventId = eventId,
            eventType = eventType,
            propertyCode = groupReservationHotel.propertyId,
            propertyLogoImageRes = brandInfo.getBrandLogo(
                propertyInfoModel.brandCode,
                propertyInfoModel.propertyCode,
                propertyInfoModel.hasUniqueLogo
            ),
            brandTierStringResId = brandInfo.getBrandTierResId(
                propertyInfoModel.brandCode
            ),
            images = imageModels,
            hotelName = propertyInfoModel.propertyName,
            bookByDate = groupReservationHotel.miniHotelDetails.firstOrNull()?.bookByDate,
            startDate = groupReservationHotel.availableStartDate,
            endDate = groupReservationHotel.availableEndDate,
            averageRating = propertyInfoModel.averageOverallRating,
            reviewCount = propertyInfoModel.totalReviewCount,
            amenities = keyAmenities,
            rate = displayedRate.amounts.first().amount,
            currencyLabel = displayedRate.amounts.first().currency,
            rateCodes = groupReservationHotel.groupCodes,
            hotelTileActions = this@GroupReservationViewModel,
            wishlistInfoActions = this@GroupReservationViewModel,
            contentResolver = contentResolver,
            dateResolver = dateResolver
        )
    }

    private fun eventErrorItemFor(error: GroupEventError): GroupReservationLandingErrorItem {
        return GroupReservationLandingErrorItem(
            errorTitle = contentResolver.getString(error.titleRes),
            errorDescription = contentResolver.getString(error.descriptionRes),
            buttonTitle = contentResolver.getString(error.buttonTitleRes),
        )
    }

    private suspend fun imagesFor(propertyInfoModel: PropertyInfoModel): List<ImageModel> {
        val photos = propertyRepository.getMedia(propertyInfoModel.propertyCode)
            .observeProperty()
            .filterTerminalValues()
            .first()

        return photos.value()?.images.orEmpty()
    }

    private fun GroupReservationModel.formattedEventDate(): String? {
        val startDate = eventStartDate?.let { Calendar.getInstance().apply { timeInMillis = it } } ?: return null
        val endDate = eventEndDate?.let { Calendar.getInstance().apply { timeInMillis = it } }

        return buildString {
            val isInSameYear = startDate.get(Calendar.YEAR) == endDate?.get(Calendar.YEAR)

            append(
                dateResolver.dateToString(
                    date = startDate.time,
                    formatResolver = if (endDate == null || isInSameYear) {
                        R.string.GROUP_BOOKING_DATE_WITH_YEAR
                    } else {
                        R.string.GROUP_BOOKING_DATE_WITH_YEAR_WITHOUT_WEEKDAY
                    },
                )
            )

            if (endDate != null) {
                append(" - ")
                append(
                    dateResolver.dateToString(
                        date = endDate.time,
                        formatResolver = if (isInSameYear) {
                            R.string.GROUP_BOOKING_DATE
                        } else {
                            R.string.GROUP_BOOKING_DATE_WITH_YEAR_WITHOUT_WEEKDAY
                        },
                    )
                )
            }
        }
    }

    private suspend fun displayWishlistConfirmationMessage(message: String, propertyId: String) {
        val primaryImageUrl = propertyRepository.getPropertyInformation(propertyId)
            .observeProperty()
            .filterTerminalValues()
            .first()
            .value()?.getPrimaryImage()?.imageUrl.orEmpty()

        sendEvent(
            GroupReservationLandingEvents.DisplayWishlistSavedMessage(
                wishlistName = message,
                propertyId = propertyId,
                primaryImageUrl = primaryImageUrl
            )
        )
    }

    private suspend fun updateLastViewedTime(groupReservationModel: GroupReservationModel) {
        recentViewedRepository.updateGroupEventLatestViewTime(
            eventId = groupReservationModel.eventId,
            eventType = groupReservationModel.eventType,
            name = groupReservationModel.eventName,
            eventEndDate = groupReservationModel.eventEndDate,
            imageUrl = groupReservationModel.eventImages?.firstOrNull()?.link,
            isActive = groupReservationModel.isActive,
            isExpired = groupReservationModel.isExpired
        )
    }
}
