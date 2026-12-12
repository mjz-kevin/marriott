package com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.chat.observeChat
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.getFormattedNumber
import com.marriott.mrt.v10.features.trips.common.adapter_model.MenuListItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestSkeletonLoaderItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsHeaderTileItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsMainServiceTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.adapter_model.ServiceRequestsMyRequestTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 */
@HiltViewModel
class ServiceRequestsViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val analytics: ServiceRequestsAnalytics,
        private val chatRepository: ChatRepository
) : MarriottBaseViewModel<ServiceRequestState, ServiceRequestEvents>(analytics)
{

    private lateinit var tripId: String
    private var propertyPhoneNumber: String? = null

    override fun buildInitialState() = ServiceRequestState(
            serviceRequestItems = listOf(ServiceRequestSkeletonLoaderItem())
    )

    fun onMainServiceItemClicked() {
        analytics.trackCallFrontDeskClick()
        propertyPhoneNumber?.let {
            sendEvent(ServiceRequestEvents.NavigateToPhoneCall(it))
        }
    }

    fun navigateBack() = sendEvent(ServiceRequestEvents.NavigateBack)

    /**
     * Main Service Tile Item
     */
    private fun getMainServiceTileItemSkeleton() = SkeletonLoaderItem(
            screenLayoutId = R.layout.nomad_item_service_requests_main_service_skeleton_10
    )

    /**
     *  Header Tile Item
     */
    private fun getHeaderTileItemSkeleton() = SkeletonLoaderItem(
            screenLayoutId = R.layout.nomad_item_service_requests_header_skeleton_10
    )

    /**
     * Service Tile Item with or without the divider
     *
     */
    private fun getServiceTileItemSkeleton() = SkeletonLoaderItem(
            screenLayoutId = R.layout.nomad_item_service_requests_service_skeleton_10
    )

    internal fun getTripDetails(tripId: String) = viewModelScope.launch {
        this@ServiceRequestsViewModel.tripId = tripId
        tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
                .filterSuccessfulValues().firstOrNull()
                ?.getTripById(tripId)
                ?.propertyCode?.takeIf { it.isNotEmpty() }?.let { propertyCode ->
                    val tripsDetailsFlow = tripsRepository.getTripDetails(
                            tripId
                    ).observeTripDetails().distinctUntilChanged().filterTerminalValues()
                    val propertyInfoFlow = propertyRepository.getPropertyInformation(
                            propertyCode
                    ).observeProperty().filterTerminalValues()
                    combine(tripsDetailsFlow, propertyInfoFlow) { tripDetailsModel, propertyInfoModel ->
                        Pair(tripDetailsModel, propertyInfoModel)
                    }.collect {
                        //Fetch brand code from propertyRepository
                        processGuestServices(
                                serviceRequests = it.first.value()?.serviceRequests,
                                guestServices = it.first.value()?.guestServices,
                                phoneNumber = it.second.value()?.let { propertyInfo ->
                                    getFormattedNumber(
                                            propertyInfo.phones.firstOrNull(),
                                            propertyInfo.countryCode
                                    )
                                }.orEmpty(),
                                brandCode = it.second.value()?.brandCode
                        )
                    }
                }
    }

    private suspend fun processGuestServices(
            serviceRequests: List<ServiceRequestModel>?,
            guestServices: List<GuestServiceModel>?,
            phoneNumber: String?,
            brandCode: String?
    ) {
        val serviceRequestItems = mutableListOf<ServiceRequestItem>()
        //My Request Tile
        handleMyRequestsTileItem(
                serviceRequests = serviceRequests
        )
        //Call Front Desk
        if (phoneNumber?.isNotEmpty() == true) {
            propertyPhoneNumber = phoneNumber
            serviceRequestItems += ServiceRequestsMainServiceTileItem(
                    titleResourceId = R.string.CALL_THE_FRONT_DESK,
                    iconResourceId = R.drawable.ic_call_10,
                    brandCodeForIcon = brandCode,
                    onItemClick = { onMainServiceItemClicked() }
            )
        }
        guestServices?.takeIf { it.isNotEmpty() }?.let { guestServiceModelList ->
            //Request Additional
            guestServiceModelList.filter {
                TripUtils.isRequestAdditionalService(it.categoryCode)
            }.distinctBy { it.categoryCode }.takeIf { it.isNotEmpty() }?.let {
                serviceRequestItems += ServiceRequestsHeaderTileItem(R.string.STAY_SERVICES_ROOM_REQUESTS)
                serviceRequestItems += getServiceRequestItemList(it, brandCode)
            }
            //Request Services
            guestServiceModelList.filter {
                TripUtils.isRequestService(it.categoryCode)
            }.distinctBy { it.categoryCode }.takeIf { it.isNotEmpty() }?.let {
                serviceRequestItems += ServiceRequestsHeaderTileItem(R.string.STAY_SERVICES_HOTEL_SERVICES)
                serviceRequestItems += getServiceRequestItemList(it, brandCode)
            }
        }
        //If the service request tile items are already shown then, that means the My Request tile
        // is already there. So, we need to add the Service Request tiles along with that.
        updateServiceRequestTiles(serviceRequestItems)
    }

    private fun handleMyRequestsTileItem(
            serviceRequests: List<ServiceRequestModel>?
    ) = viewModelScope.launch {
        //Show My Request Tile if Chats or SRs are available
        val showMyRequestTile = serviceRequests?.isNotEmpty() == true ||
                chatRepository.getChat(tripId).observeChat().firstOrNull()?.value()?.messages?.isNotEmpty() == true
        if (showMyRequestTile) {
            if (serviceRequests?.isNotEmpty() == true) {
                tripsRepository.isNewServiceRequestsAvailable(
                        tripId = tripId
                ).distinctUntilChanged().collect {
                    updateMyRequestTiles(
                            ServiceRequestsMyRequestTileItem(
                                    showBadgeIcon = it,
                                    onItemClick = { sendEvent(ServiceRequestEvents.NavigateToMyRequests) }
                            )
                    )
                }
            } else {
                updateMyRequestTiles(
                        ServiceRequestsMyRequestTileItem(
                                onItemClick = { sendEvent(ServiceRequestEvents.NavigateToMyRequests) }
                        )
                )
            }
        }
    }

    /**
     * Maps the List<GuestServiceModel> to tile items
     */
    private fun getServiceRequestItemList(
            guestServiceModelList: List<GuestServiceModel>,
            brandCode: String?
    ): List<MenuListItem> {
        val serviceRequestsList = (
                guestServiceModelList.map { item ->
                    MenuListItem(
                            id = item.categoryCode,
                            title = item.categoryDescription,
                            iconResourceId = ServiceRequestCategoryType.getServiceCategoryTypeIconResource(
                                item.categoryCode
                            ),
                            brandCodeForIcon = brandCode,
                            onItemClick = { sendEvent(ServiceRequestEvents.NavigateToServiceOptions(item.categoryCode)) }
                    )
                }
                )
        //Last item does not show divider
        return serviceRequestsList
    }

    /**
     * When we receive the Service Requests tile items, update the UI with the latest SRs.
     */
    private fun updateServiceRequestTiles(
            tilesToUpdate: List<ServiceRequestItem>
    ) {
        val serviceRequestListItems = mutableListOf<ServiceRequestItem>()
        //If the new list item doesn't have MyRequest tile, then it should be added to the list if
        // it already exists in the UI.
        if (tilesToUpdate.filterIsInstance<ServiceRequestsMyRequestTileItem>().isEmpty()) {
            currentState.serviceRequestItems.filterIsInstance<ServiceRequestsMyRequestTileItem>()
                    .firstOrNull()?.let {
                        serviceRequestListItems += it
                    }
        }
        serviceRequestListItems += tilesToUpdate
        updateState {
            copy(
                    serviceRequestItems = serviceRequestListItems
            )
        }
    }

    /**
     * When we receive the My Request tile item, keep that as the first element on the UI.
     */
    private fun updateMyRequestTiles(
            myRequestTileItem: ServiceRequestsMyRequestTileItem
    ) {
        val serviceRequestListItems = mutableListOf<ServiceRequestItem>()
        serviceRequestListItems += myRequestTileItem
        serviceRequestListItems += currentState.serviceRequestItems
                .filter { it !is ServiceRequestsMyRequestTileItem && it !is ServiceRequestSkeletonLoaderItem }
        updateState {
            copy(
                    serviceRequestItems = serviceRequestListItems
            )
        }
    }
}