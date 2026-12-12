package com.marriott.mrt.v10.core.repositories.group_reservations

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGroupsReslinkEventByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkEventByIdInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.mapToGQLLoadingState
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.services.GroupReservationsGQLService
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventImage
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventLink
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationHotel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationMiniHotelInfo
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationModel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationRate
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationRateAmount
import com.marriott.mrt.v10.core.persistence.models.reservation.formatToDecimalPlaces
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GroupReservationsBuilder @Inject constructor(
        private val groupReservationsGQLService: GroupReservationsGQLService,
        private val dateResolver: MRTDateResolver
) {
    /**
     * Builds a [GroupReservationModel] by calling the [AndroidGroupsReslinkEventByIdQuery] and parsing the result.
     */
    suspend fun buildEventDetails(
            eventId: String,
            eventType: GroupsReslinkType
    ): Either<GroupReservationModel, ApiError> = withContext(Dispatchers.IO) {
        return@withContext buildEventDetailsFromEventByIdQuery(
                eventId = eventId,
                eventType = eventType
        )
    }

    private suspend fun buildEventDetailsFromEventByIdQuery(
            eventId: String,
            eventType: GroupsReslinkType
    ): Either<GroupReservationModel, ApiError> = withContext(Dispatchers.IO) {
        val eventByIdInput = GroupsReslinkEventByIdInput(
                eventId = eventId,
                reslinkType = eventType
        )
        val eventDetailsResponse = groupReservationsGQLService.getEventDetails(
                input = eventByIdInput
        ).mapToGQLLoadingState()

        eventDetailsResponse.successValue()?.response?.groupsReslinkEventById?.let { event ->
            buildGroupReservationModel(
                    eventId = eventId,
                    eventType = eventType,
                    groupsReslinkEvent = event
            )?.let {
                return@withContext Either.Success(it)
            }
        }

        val defaultErrorMessage = "AndroidGroupsReslinkEventByIdQuery: Failed to fetch event details for event ID: $eventId"
        val apiError = eventDetailsResponse.getApiError() ?: ApiError(defaultErrorMessage)
        logGroupReservationsErrors(
                apiError = apiError,
                eventId = eventId,
                errorTitle = "Error on AndroidOfferByIdQuery Query",
                message = apiError.message ?: defaultErrorMessage
        )
        return@withContext Either.Failure(apiError)
    }

    /**
     * @param eventId - the id of the event we receive from the deep link
     */
    private fun buildGroupReservationModel(
            eventId: String,
            eventType: GroupsReslinkType,
            groupsReslinkEvent: AndroidGroupsReslinkEventByIdQuery.GroupsReslinkEventById
    ): GroupReservationModel? =
            groupsReslinkEvent.onGroupsReslinkEvent?.let { event ->
                val eventName = event.eventName
                val isActive = event.isActive
                val hotels = event.hotelDetails.mapToGroupReservationHotels()
                if (
                    eventName != null &&
                    isActive != null
                ) {
                    GroupReservationModel(
                            eventId = eventId, // use the eventId we pass in to the request - the one we receive back is formatted differently
                            eventType = eventType,
                            eventName = eventName,
                            eventDescription = event.eventDescription,
                            eventLinks = event.eventCustomLinks.mapToGroupReservationEventLinks(),
                            eventImages = event.customImageURLs.mapToGroupReservationEventImages(),
                            eventStartDate = event.startDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            eventEndDate = event.endDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            isActive = isActive,
                            hotels = hotels
                    )
                } else {
                    null
                }
            }

    private fun List<AndroidGroupsReslinkEventByIdQuery.EventCustomLink>.mapToGroupReservationEventLinks(): List<GroupReservationEventLink> =
        this.mapNotNull { link ->
            val name = link.name
            val url = link.link
            if (name != null && url != null) {
                GroupReservationEventLink(
                        name = name,
                        link = url
                )
            } else {
                null
            }
        }

    private fun List<AndroidGroupsReslinkEventByIdQuery.CustomImageURL>.mapToGroupReservationEventImages(): List<GroupReservationEventImage> =
        this.mapNotNull { link ->
            val name = link.name
            val url = link.link
            if (name != null && url != null) {
                GroupReservationEventImage(
                        name = name,
                        link = url
                )
            } else {
                null
            }
        }

    private fun List<AndroidGroupsReslinkEventByIdQuery.HotelDetail>.mapToGroupReservationHotels(): List<GroupReservationHotel> =
        this.mapNotNull { hotel ->
            val propertyId = hotel.property?.id
            val groupCodes = hotel.groupCodes
            val miniHotelInfo = hotel.miniHotelInfo?.mapToMiniHotelInfo()
            if (
                    propertyId != null &&
                    groupCodes != null &&
                    !miniHotelInfo.isNullOrEmpty()
            ) {
                GroupReservationHotel(
                        propertyId = propertyId,
                        groupCodes = groupCodes,
                        overriddenStartDate = hotel.overriddenStartDate?.toString()?.let { date ->
                            dateResolver.stringToCalendar(date)?.timeInMillis
                        },
                        overriddenEndDate = hotel.overriddenEndDate?.toString()?.let { date ->
                            dateResolver.stringToCalendar(date)?.timeInMillis
                        },
                        miniHotelDetails = miniHotelInfo
                )
            } else {
                null
            }
        }

    private fun List<AndroidGroupsReslinkEventByIdQuery.MiniHotelInfo?>.mapToMiniHotelInfo(): List<GroupReservationMiniHotelInfo> =
        this.mapNotNull { info ->
            val rateNode = info?.node
            val rates = rateNode?.rates
            if (rateNode != null && rates != null) {
                val groupReservationRates = rates.mapToGroupReservationRates()
                if (groupReservationRates != null) {
                    GroupReservationMiniHotelInfo(
                            bookByDate = rateNode.basicInformation?.cutoffDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            isHousingProtected = rateNode.isHousingProtected.getOrFalse(),
                            rates = groupReservationRates
                    )
                } else {
                    null
                }
            } else {
                null
            }
        }

    private fun List<AndroidGroupsReslinkEventByIdQuery.Rate?>.mapToGroupReservationRates(): List<GroupReservationRate>? =
        this.mapNotNull { rate ->
            val rateAmounts = rate?.rateAmounts
            val groupCode = rate?.groupCode
            if (
                rateAmounts != null &&
                groupCode != null
            ) {
                val groupRateAmounts = rateAmounts.mapToGroupReservationRateAmounts()
                if (groupRateAmounts != null) {
                    GroupReservationRate(
                            amounts = groupRateAmounts,
                            groupCode = groupCode,
                            startDate = rate.startDate.toString().let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            endDate = rate.endDate.toString().let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault()
                    )
                } else {
                    null
                }
            } else {
                null
            }
        }.emptyToNull()

    private fun List<AndroidGroupsReslinkEventByIdQuery.RateAmount?>.mapToGroupReservationRateAmounts(): List<GroupReservationRateAmount>? =
        this.mapNotNull { amount ->
            val currency = amount?.amount?.currency
            val rateAmount = amount?.amount?.amount as? Int
            val decimal = amount?.amount?.valueDecimalPoint
            if (
                currency != null &&
                rateAmount != null &&
                decimal != null
            ) {
                GroupReservationRateAmount(
                        currency = currency,
                        amount = formatToDecimalPlaces(rateAmount, decimal),
                        decimal = decimal
                )
            } else {
                null
            }
        }.emptyToNull()

    private fun logGroupReservationsErrors(
            apiError: ApiError,
            errorTitle: String,
            message: String,
            eventId: String? = null,
    ) {
        CrashReporter.logWarning(
                title = errorTitle,
                message = message,
                properties = mutableMapOf<String, Any>().apply {
                    apiError.code?.let { this["errorCode"] = it }
                    apiError.httpStatus.toString().let { this["httpStatusCode"] = it }
                    apiError.system?.let { this["operationName"] = it }
                    eventId?.let { this["eventId"] = it }
                }
        )
    }

}
