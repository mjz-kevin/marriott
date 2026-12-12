package com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.room_details.RoomDetailsRepository
import com.marriott.mrt.v10.core.repositories.room_details.observeRoomTypeDetails
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomDetailsViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val bookingRepository: BookingRepository,
        private val roomDetailsRepository: RoomDetailsRepository,
        private val productsRepository: ProductsRepository
) : MarriottBaseComposeViewModel<RoomDetailsState, RoomDetailsEvents, RoomDetailsIntent>() {

    /**
     * Used in both Commerce & Trips flows to determine where to source the Room Details data from.
     */
    private var propertyCode: String? = null
    private var tripId: String? = null
    private var roomTypeId: String? = null

    override fun buildInitialState() = RoomDetailsState(
            roomDetailsItems = listOf(RoomDetailsUiItem.Skeleton)
    )

    override fun processIntent(intent: RoomDetailsIntent) {
        when (intent) {
            RoomDetailsIntent.NavigateBack -> onBackClicked()
            is RoomDetailsIntent.ToggleFeatureExpanded -> toggleFeatureExpanded(intent.featureId)
        }
    }

    fun onBackClicked() {
        sendEvent(RoomDetailsEvents.NavigateBack)
    }

    private fun toggleFeatureExpanded(featureId: String) {
        updateState {
            copy(
                    roomDetailsItems = roomDetailsItems.map { item ->
                        if (item is RoomDetailsUiItem.Feature && item.id == featureId) {
                            item.copy(isExpanded = item.isExpanded.not())
                        } else {
                            item
                        }
                    }
            )
        }
    }

    fun initRoomDetails(tripId: String?, propertyCode: String?, roomTypeId: String?) {
        this.tripId = tripId
        this.propertyCode = propertyCode
        this.roomTypeId = roomTypeId

        loadRoomDetails()
    }

    /**
     * - Build Room Details from the Trips Repository if the trips id has been passed into the VM
     * - Build Room Details with RoomTypeDetails Repo if property code and room type passed into VM
     * - Else build Room Details from rate details using the Booking Repository
     */
    fun loadRoomDetails() {
        viewModelScope.launch {
            if (tripId != null) {
                buildRoomDetailsFromTrip(tripId!!)
            } else if (propertyCode != null && roomTypeId != null) {
                buildRoomTypeDetails(propertyCode!!, roomTypeId!!)
            } else {
                buildRoomDetailsFromBooking()
            }
        }
    }

    /**
     * Build room details from the booking flow.
     */
    private suspend fun buildRoomDetailsFromBooking() {
        val bookingModel = bookingRepository.booking().first()
        bookingModel.roomRate.selectedRate?.let { rateDetails ->
            propertyCode = bookingModel.propertyCode
            val roomDetailsInfoListItem = mutableListOf<RoomDetailsUiItem>()
            bookingModel.search.area.property?.propertyName?.let {
                roomDetailsInfoListItem += buildRoomDetailsHeaderTile(it, rateDetails.description)
            }
            rateDetails.productRates.firstOrNull()?.id?.let {
                roomDetailsInfoListItem += buildRoomDetailInfoTiles(
                    propertyId = propertyCode.orEmpty(),
                    rateId = it,
                    searchModel = bookingModel.search,
                    roomRateModel = bookingModel.roomRate
                )
            }
            updateState { copy(roomDetailsItems = roomDetailsInfoListItem) }
        }
    }

    /**
     * Build room details from trips.
     */
    private suspend fun buildRoomDetailsFromTrip(confirmationNumber: String) {
        listOf(
                tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
                        .filterTerminalValues().first(),
                tripsRepository.getTripDetails(confirmationNumber).observeTrips()
                        .filterTerminalValues().first()
        ).proceedOnSuccess(
                onSuccessCallback = {
                    val trip = (it.firstOrNull() as? TripsModel)?.getTripById(confirmationNumber)
                    val tripDetails = it.getOrNull(1) as? TripDetailsModel

                    if (trip != null && tripDetails != null) {
                        val propertyInfo =
                                propertyRepository.getPropertyInformation(trip.propertyCode)
                                        .observeProperty().filterTerminalValues().first()

                        if (propertyInfo.isSuccess) {
                            val roomDetailsInfoListItem = mutableListOf<RoomDetailsUiItem>()
                            propertyInfo.value()?.getLocalizedPropertyName()?.let { propertyName ->
                                roomDetailsInfoListItem += buildRoomDetailsHeaderTile(
                                        propertyName, tripDetails.roomDetails.roomDescription
                                )
                            }
                            roomDetailsInfoListItem += buildRoomDetailInfoTiles(
                                    propertyId = trip.propertyCode,
                                    rateId = tripDetails.productId
                            )
                            updateState {
                                copy(
                                        roomDetailsItems = roomDetailsInfoListItem
                                )
                            }
                        } else {
                            sendEvent(RoomDetailsEvents.DisplayErrorMessage)
                        }
                    } else {
                        sendEvent(RoomDetailsEvents.DisplayErrorMessage)
                    }
                },
                onFailureCallback = {
                    sendEvent(RoomDetailsEvents.DisplayErrorMessage)
                }
        )
    }

    private suspend fun buildRoomTypeDetails(propertyCode: String, roomTypeId: String) {
        val propertyInfo = propertyRepository.getPropertyInformation(propertyCode)
                .observeProperty().filterTerminalValues().first().value()

        val roomTypeDetails = roomDetailsRepository.getRoomTypeDetails(propertyCode, roomTypeId)
                .observeRoomTypeDetails().filterTerminalValues().first().value()

        if (propertyInfo == null || roomTypeDetails == null) {
            // should never happen but show error and pop back.
            sendEvent(RoomDetailsEvents.DisplayErrorMessage)
            return
        }

        val roomDetailsInfoListItem = mutableListOf<RoomDetailsUiItem>()
        //add header
        roomDetailsInfoListItem += buildRoomDetailsHeaderTile(
                propertyInfo.getLocalizedPropertyName(), roomTypeDetails.description
        )

        //add expandable items
        roomDetailsInfoListItem += buildRoomDetailsInfoTiles(roomTypeDetails.roomDescriptionList)

        updateState { copy(roomDetailsItems = roomDetailsInfoListItem) }
    }

    private suspend fun buildRoomDetailInfoTiles(
        propertyId: String,
        rateId: String,
        searchModel: SearchModel? = null,
        roomRateModel: RoomRateModel? = null
    ): List<RoomDetailsUiItem> {
        val loadingState = productsRepository.getRoomProductDetails(
            propertyId = propertyId,
            productId = rateId,
            searchModel = searchModel,
            roomRateModel = roomRateModel
        ).observeProducts().filterTerminalValues().first()

        return if (loadingState.isSuccess && loadingState.value() != null) {
            buildRoomDetailsInfoTiles(loadingState.value()?.roomDescriptionList ?: emptyList())
        } else {
            sendEvent(RoomDetailsEvents.DisplayErrorMessage)
            listOf(RoomDetailsUiItem.Skeleton)
        }
    }

    /**
     * Populating the header tile with Property Name and Room name
     */
    private fun buildRoomDetailsHeaderTile(propertyName: String, infoTitle: String?) =
            RoomDetailsUiItem.Header(
                    hotelName = propertyName,
                    hotelInfoTextTitle = infoTitle
            )

    /**
     * Populating the room features
     */
    private fun buildRoomDetailsInfoTiles(
            roomFeatures: List<RoomFeature>
    ): List<RoomDetailsUiItem.Feature> =
            roomFeatures.mapIndexed { index, feature ->
                RoomDetailsUiItem.Feature(
                        id = buildFeatureId(index, feature),
                        title = feature.featureTitle,
                        details = feature.featureDetailList
                )
            }

    private fun buildFeatureId(index: Int, feature: RoomFeature): String =
            "$index-${feature.featureTitle.hashCode()}"
}
