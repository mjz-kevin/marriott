package com.marriott.mrt.v10.core.repositories.group_reservations

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidReslinkEventByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsGetReslinkEventByIdInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.mapToGQLLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.services.GroupReservationsGQLService
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupEventType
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

/**
 * Builder class used to map values from the DTT response to the GroupReservationModel used in the app
 */
class DTTGroupReservationsBuilder @Inject constructor(
    private val groupReservationsGQLService: GroupReservationsGQLService,
    private val dateResolver: MRTDateResolver,
) {

    /**
     * Builds a [GroupReservationModel] by calling the [AndroidReslinkEventByIdQuery] and parsing the result.
     */
    suspend fun buildEventDetails(
        eventId: String,
        eventType: GroupEventType
    ): Either<GroupReservationModel, ApiError> = withContext(Dispatchers.IO) {
        return@withContext buildEventDetailsFromEventByIdQuery(
            eventId = eventId,
            eventType = eventType
        )
    }

    private suspend fun buildEventDetailsFromEventByIdQuery(
        eventId: String,
        eventType: GroupEventType
    ): Either<GroupReservationModel, ApiError> = withContext(Dispatchers.IO) {
        val eventByIdInput = GroupsGetReslinkEventByIdInput(
            eventId = eventId,
            reslinkType = eventType.toGroupsReslinkEventType()
        )
        val eventDetailsResponse = groupReservationsGQLService.getDttEventDetails(
            input = eventByIdInput
        ).mapToGQLLoadingState()

        eventDetailsResponse.successValue()?.response?.let { event ->
            buildGroupReservationModel(
                eventId = eventId,
                eventType = eventType,
                groupsReslinkEvent = event
            )?.let {
                return@withContext Either.Success(it)
            }
        }

        val defaultErrorMessage =
            "AndroidReslinkEventByIdQuery: Failed to fetch event details for event ID: $eventId"
        val apiError = eventDetailsResponse.getApiError() ?: ApiError(defaultErrorMessage)
        logGroupReservationsErrors(
            apiError = apiError,
            eventId = eventId,
            message = apiError.message ?: defaultErrorMessage
        )
        return@withContext Either.Failure(apiError)
    }

    /**
     * @param eventId - the id of the event we receive from the deep link
     */
    private fun buildGroupReservationModel(
        eventId: String,
        eventType: GroupEventType,
        groupsReslinkEvent: AndroidReslinkEventByIdQuery.Data
    ): GroupReservationModel? =
        groupsReslinkEvent.sales.groupSales.reslinkEventById.onGroupsReslinkGuestEventRecord?.let { event ->
            val eventName = event.eventName
            val isActive = event.isActive
            val hotels = event.hotelGroupEventDetails.mapToGroupReservationHotels()
            if (
                eventName != null &&
                isActive != null
            ) {
                GroupReservationModel(
                    eventId = eventId, // use the eventId we pass in to the request - the one we receive back is formatted differently
                    eventType = eventType.toGroupsReslinkType(),
                    eventName = eventName,
                    eventDescription = event.eventDescription,
                    eventLinks = event.eventCustomLinks.mapToGroupReservationEventLinks(),
                    eventImages = event.customImageURLs.mapToGroupReservationEventImages(),
                    eventStartDate = event.startDate?.toString()?.let { date ->
                        dateResolver.stringToCalendar(
                            dateString = date,
                            formatResolver = R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE
                        )?.timeInMillis
                    }.getOrDefault(),
                    eventEndDate = event.endDate?.toString()?.let { date ->
                        dateResolver.stringToCalendar(
                            dateString = date,
                            formatResolver = R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE
                        )?.timeInMillis
                    }.getOrDefault(),
                    isActive = isActive,
                    hotels = hotels
                )
            } else {
                null
            }
        }

    private fun List<AndroidReslinkEventByIdQuery.EventCustomLink>.mapToGroupReservationEventLinks(): List<GroupReservationEventLink> =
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

    private fun List<AndroidReslinkEventByIdQuery.CustomImageURL>.mapToGroupReservationEventImages(): List<GroupReservationEventImage> =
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

    /**
     * ACRS property uses `groupBlockCode`
     * Marsha property uses `inventoryTypeCodes`
     */
    private fun getGroupCodes(
        hotel: AndroidReslinkEventByIdQuery.HotelGroupEventDetail
    ): List<String>? {
        val sourceCRS = hotel.groupEventDetails?.groupBlock?.sourceCRS
        return if (sourceCRS.equals("ACRS", true)) {
            val groupBlockCode = hotel.groupBlockCode
            if (groupBlockCode != null) {
                listOf(groupBlockCode)
            } else {
                null
            }
        } else {
            hotel.inventoryTypeCodes
        }
    }

    private fun List<AndroidReslinkEventByIdQuery.HotelGroupEventDetail>.mapToGroupReservationHotels(): List<GroupReservationHotel> =
        this.mapNotNull { hotel ->
            val propertyId = hotel.groupEventDetails?.groupBlock?.propertyId
            val groupCodes = getGroupCodes(hotel)
            val miniHotelInfo = hotel.mapToMiniHotelInfo()
            if (
                propertyId != null &&
                groupCodes != null &&
                miniHotelInfo.isNotEmpty()
            ) {
                GroupReservationHotel(
                    propertyId = propertyId,
                    groupCodes = groupCodes,
                    overriddenStartDate = hotel.overriddenEventStartDate?.toString()
                        ?.let { date ->
                            dateResolver.stringToCalendar(
                                dateString = date,
                                formatResolver = R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE
                            )?.timeInMillis
                        },
                    overriddenEndDate = hotel.overriddenEventEndDate?.toString()
                        ?.let { date ->
                            dateResolver.stringToCalendar(
                                dateString = date,
                                formatResolver = R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE
                            )?.timeInMillis
                        },
                    miniHotelDetails = miniHotelInfo
                )
            } else {
                null
            }
        }

    private fun AndroidReslinkEventByIdQuery.HotelGroupEventDetail.mapToMiniHotelInfo(): List<GroupReservationMiniHotelInfo> =
        this.groupEventDetails?.groupBlock?.groupContract.let { groupContract ->
            val timeSpan = groupContract?.timespans?.firstOrNull()
            val groupReservationRates = groupContract?.pricePlans?.mapToGroupReservationRates(timeSpan)
            if (groupContract != null && groupReservationRates?.isNotEmpty() == true) {
                val isHousingProtected =
                    groupContract.derivedFields?.isHousingProtected.getOrFalse()
                val bookByDate = groupContract.releaseInventory.releaseInfo?.date?.toString()
                    ?.let { date ->
                        dateResolver.stringToCalendar(
                            dateString = date,
                            formatResolver = R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE
                        )?.timeInMillis
                    }.getOrDefault()
                groupReservationRates.map {
                    GroupReservationMiniHotelInfo(
                        bookByDate = bookByDate,
                        isHousingProtected = isHousingProtected,
                        rates = groupReservationRates
                    )
                }
            } else {
                emptyList()
            }
        }

    private fun List<AndroidReslinkEventByIdQuery.PricePlan?>.mapToGroupReservationRates(
        timespans: AndroidReslinkEventByIdQuery.Timespan?
    ): List<GroupReservationRate> =
        this.mapNotNull { pricePlan -> pricePlan?.priceGridDetails?.amountRules }
            .flatten()
            .flatMap { rule ->
                val amounts = rule.inventoryTypes
                    .map { inventoryType -> inventoryType.amountValue }
                    .mapToGroupReservationRateAmounts()

                val startDate = timespans?.start.toString()
                    .let { date ->
                        dateResolver.stringToCalendar(
                            dateString = date,
                            formatResolver = R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE
                        )?.timeInMillis
                    }
                    .getOrDefault()
                val endDate = timespans?.end.toString()
                    .let { date ->
                        dateResolver.stringToCalendar(
                            dateString = date,
                            formatResolver = R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE
                        )?.timeInMillis
                    }
                    .getOrDefault()

                listOf(
                    GroupReservationRate(
                        amounts = amounts,
                        groupCode = "",
                        startDate = startDate,
                        endDate = endDate
                    )
                )
            }

    private fun List<AndroidReslinkEventByIdQuery.AmountValue?>.mapToGroupReservationRateAmounts(): List<GroupReservationRateAmount> =
        this.mapNotNull { amountValue ->
            val currency = amountValue?.currencyCode
            val rateAmount = amountValue?.value
            val decimal = amountValue?.numberOfDecimals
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
        }.sortedBy { it.amount }

    private fun logGroupReservationsErrors(
        apiError: ApiError,
        message: String,
        eventId: String? = null,
    ) {
        CrashReporter.logWarning(
            title = "Error on AndroidReslinkEventByIdQuery Query",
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
