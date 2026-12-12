package com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.trips.isChatSupported
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsHeaderTileItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsMainServiceTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.adapter_model.MyRequestServiceRequestTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.TimeZone
import javax.inject.Inject

/**
 * ViewModel for handling the services requested by the user.
 */
@HiltViewModel
class MyRequestsViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val mrtDateResolver: MRTDateResolver,
        private val mrtContentResolver: MRTContentResolver,
        private val analytics: MyRequestsAnalytics
) : MarriottBaseViewModel<MyRequestsState, MyRequestsEvents>(analytics) {

    private lateinit var tripId: String

    override fun buildInitialState() = MyRequestsState()

    fun navigateBack() = sendEvent(MyRequestsEvents.NavigateBack)

    internal fun getTripDetails(tripId: String) {
        this.tripId = tripId
        viewModelScope.launch {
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
                            processServiceRequests(
                                    serviceRequests = it.first.value()?.serviceRequests,
                                    isChatSupported = it.first.value()?.isChatSupported(),
                                    brandCode = it.second.value()?.brandCode
                            )
                        }
                    }
        }
    }

    private suspend fun processServiceRequests(
            serviceRequests: List<ServiceRequestModel>?,
            isChatSupported: Boolean?,
            brandCode: String?
    ) {
        val myRequestsItem = mutableListOf<ServiceRequestItem>()
        //Chat
        if (isChatSupported == true) {
            myRequestsItem += ServiceRequestsMainServiceTileItem(
                    titleResourceId = R.string.CHAT_TITLE,
                    iconResourceId = R.drawable.ic_chat_with_us_10,
                    brandCodeForIcon = brandCode,
                    onItemClick = { sendEvent(MyRequestsEvents.NavigateToChat(tripId)) }
            )
        }
        serviceRequests?.takeIf { it.isNotEmpty() }?.let { serviceRequestModelList ->
            //On its way
            val openServiceRequests = getServiceRequestItemList(
                    serviceRequests = serviceRequestModelList,
                    brandCode = brandCode,
                    ServiceRequestStatus.OPEN
            )
            if (openServiceRequests.isNotEmpty()) {
                myRequestsItem += ServiceRequestsHeaderTileItem(R.string.STAY_SERVICES_REQUEST_STATUS_ACTIVE)
                myRequestsItem += openServiceRequests
            }

            //Completed
            val completedServiceRequests = getServiceRequestItemList(
                    serviceRequests = serviceRequestModelList,
                    brandCode = brandCode,
                    ServiceRequestStatus.CLOSED
            )
            if (completedServiceRequests.isNotEmpty()) {
                myRequestsItem += ServiceRequestsHeaderTileItem(R.string.STAY_SERVICES_REQUEST_STATUS_CLOSED)
                myRequestsItem += completedServiceRequests
            }
        }
        updateState {
            copy(
                    myRequestsItem = myRequestsItem
            )
        }
        tripsRepository.updateHasUserSeenAllServiceRequests(
                tripId = tripId
        )
    }

    /**
     * Maps the List<ServiceRequestModel> to tile items for OPEN and CLOSED status
     */
    private fun getServiceRequestItemList(
            serviceRequests: List<ServiceRequestModel>,
            brandCode: String?,
            status: ServiceRequestStatus
    ): MutableList<MyRequestServiceRequestTileItem> {
        val myRequestsItem = mutableListOf<MyRequestServiceRequestTileItem>()
        serviceRequests.filter {
            if (status == ServiceRequestStatus.OPEN) {
                //We should show the Service Requests which are Open and In-Progress under In The Works title.
                it.status == ServiceRequestStatus.OPEN || it.status == ServiceRequestStatus.IN_PROGRESS
            } else {
                it.status == status
            } && TripUtils.isServiceRequest(it.categoryCode)
        }.takeIf { it.isNotEmpty() }?.sortedByDescending { it.issueDate }?.let {
            it.map { serviceRequestModel ->
                myRequestsItem += MyRequestServiceRequestTileItem(
                        iconResourceId = ServiceRequestCategoryType.getServiceCategoryTypeIconResource(serviceRequestModel.serviceId),
                        brandCodeForIcon = brandCode,
                        title = getTitle(serviceRequestModel),
                        requestedDateTime = changeDateFormat(
                                dateTime = serviceRequestModel.issueDate,
                                timeZone = TimeZone.getTimeZone(TimeZone.getDefault().displayName)
                        ),
                        wakeUpCallDateTime = if (isWakeUpCallServiceRequestCategory(serviceRequestModel.categoryCode)) {
                            changeDateFormat(serviceRequestModel.dueDate, isWakeUpCallServiceRequest = true)
                        } else {
                            null
                        }
                )
            }
        }
        //Last item does not show divider
        if (myRequestsItem.isNotEmpty()) {
            myRequestsItem.last().setShowDivider(false)
        }
        return myRequestsItem
    }

    private fun getTitle(serviceRequestModel: ServiceRequestModel) =
            when {
                isValetServiceRequestCategory(serviceRequestModel.categoryCode) ||
                        isWakeUpCallServiceRequestCategory(serviceRequestModel.categoryCode) -> {
                    serviceRequestModel.categoryDescription
                }

                TripUtils.isRequestAdditionalService(serviceRequestModel.categoryCode) ->
                    mrtContentResolver.getString(
                            R.string.STAY_SERVICES_MY_REQUESTS_TITLE,
                            serviceRequestModel.serviceDescription,
                            serviceRequestModel.quantity
                    )

                else ->
                    serviceRequestModel.serviceDescription
            }

    /**
     * Change the date format of the Date string.
     */
    private fun changeDateFormat(
            dateTime: String,
            timeZone: TimeZone? = null,
            isWakeUpCallServiceRequest: Boolean = false
    ) = mrtDateResolver.changeDateStringFormat(
            inputDateString = dateTime,
            inputFormatResolver = R.string.DATE_TIME_WITH_TIME_ZONE,
            outputFormatResolver = when {
                (isWakeUpCallServiceRequest && mrtDateResolver.isDeviceSettings24Hours()) -> R.string.DATE_DAY_WEEK_MONTH_DAY_TIME_SHORT_24H
                (isWakeUpCallServiceRequest && !mrtDateResolver.isDeviceSettings24Hours()) -> R.string.DATE_DAY_WEEK_MONTH_DAY_TIME_SHORT
                (!isWakeUpCallServiceRequest && mrtDateResolver.isDeviceSettings24Hours()) -> R.string.MONTH_DATE_TIME_SHORT_24H
                else -> R.string.MONTH_DATE_TIME_SHORT
            },
            timeZone = timeZone
    ).orEmpty()

    private fun isWakeUpCallServiceRequestCategory(categoryCode: String) =
            (categoryCode == ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY.code)

    private fun isValetServiceRequestCategory(categoryCode: String) =
            (categoryCode == ServiceRequestCategoryType.VALET_CATEGORY.code)

}
