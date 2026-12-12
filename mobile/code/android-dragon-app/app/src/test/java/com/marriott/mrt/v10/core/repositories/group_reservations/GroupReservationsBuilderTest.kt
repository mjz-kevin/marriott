package com.marriott.mrt.v10.core.repositories.group_reservations

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGroupsReslinkEventByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkEventByIdInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.GroupReservationsGQLService
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationHotel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationMiniHotelInfo
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationModel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationRate
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationRateAmount
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GroupReservationsBuilderTest : MarriottBaseBuilderTest<GroupReservationsBuilder>() {
    private val groupService = mockk<GroupReservationsGQLService>()
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)

    override fun builderProvider(): GroupReservationsBuilder =
        GroupReservationsBuilder(groupService, mrtDateResolver)

    private val model = GroupReservationModel(
        eventId = "1234",
        eventType = GroupsReslinkType.RESLINK_GROUP,
        eventName = "",
        eventDescription = "",
        eventLinks = emptyList(),
        eventImages = emptyList(),
        eventStartDate = 0,
        eventEndDate = 0,
        isActive = true,
        hotels = listOf(
            GroupReservationHotel(
                propertyId = "5678",
                groupCodes = emptyList(),
                overriddenStartDate = 0,
                overriddenEndDate = 0,
                miniHotelDetails = listOf(
                    GroupReservationMiniHotelInfo(
                        bookByDate = 0,
                        isHousingProtected = true,
                        rates = listOf(
                            GroupReservationRate(
                                amounts = listOf(
                                    GroupReservationRateAmount(
                                        currency = "",
                                        amount = 0.0,
                                        decimal = 0
                                    )
                                ),
                                groupCode = "",
                                startDate = 0,
                                endDate = 0
                            )
                        )
                    )
                )
            )
        )
    )

    private val modelWithTwoHotels = GroupReservationModel(
        eventId = "1234",
        eventType = GroupsReslinkType.RESLINK_GROUP,
        eventName = "",
        eventDescription = "",
        eventLinks = emptyList(),
        eventImages = emptyList(),
        eventStartDate = 0,
        eventEndDate = 0,
        isActive = true,
        hotels = listOf(
            GroupReservationHotel(
                propertyId = "5678",
                groupCodes = emptyList(),
                overriddenStartDate = 0,
                overriddenEndDate = 0,
                miniHotelDetails = listOf(
                    GroupReservationMiniHotelInfo(
                        bookByDate = 0,
                        isHousingProtected = true,
                        rates = listOf(
                            GroupReservationRate(
                                amounts = listOf(
                                    GroupReservationRateAmount(
                                        currency = "",
                                        amount = 0.0,
                                        decimal = 0
                                    )
                                ),
                                groupCode = "",
                                startDate = 0,
                                endDate = 0
                            )
                        )
                    )
                )
            ),
            GroupReservationHotel(
                propertyId = "121314",
                groupCodes = emptyList(),
                overriddenStartDate = 0,
                overriddenEndDate = 0,
                miniHotelDetails = listOf(
                    GroupReservationMiniHotelInfo(
                        bookByDate = 0,
                        isHousingProtected = true,
                        rates = listOf(
                            GroupReservationRate(
                                amounts = listOf(
                                    GroupReservationRateAmount(
                                        currency = "",
                                        amount = 0.0,
                                        decimal = 0
                                    )
                                ),
                                groupCode = "",
                                startDate = 0,
                                endDate = 0
                            )
                        )
                    )
                )
            )
        )
    )

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `given reslink data is valid when getEventDetails is called then a successful response with correct model is returned`() {
        coEvery {
            groupService.getEventDetails(
                GroupsReslinkEventByIdInput(
                    eventId = "1234",
                    reslinkType = GroupsReslinkType.RESLINK_GROUP
                )
            )
        } returns buildGQLReslinkData()

        runTest {
            val result = builder.buildEventDetails("1234", GroupsReslinkType.RESLINK_GROUP)

            result.verifySuccess {
                this isEqualTo model
            }
        }
    }

    @Test
    fun `given reslink data has a property with no miniHotelInfo when getEventDetails is called then return only hotel with miniHotelInfo`() {
        coEvery {
            groupService.getEventDetails(
                GroupsReslinkEventByIdInput(
                    eventId = "1234",
                    reslinkType = GroupsReslinkType.RESLINK_GROUP
                )
            )
        } returns buildGQLReslinkDataMiniHotelInfoEmpty()

        runTest {
            val result = builder.buildEventDetails("1234", GroupsReslinkType.RESLINK_GROUP)

            result.verifySuccess {
                this isEqualTo modelWithTwoHotels
            }
        }
    }

    @Test
    fun `given reslink data has a null eventName when getEventDetails is called then an ApiError is returned`() {
        coEvery {
            groupService.getEventDetails(
                GroupsReslinkEventByIdInput(
                    eventId = "1234",
                    reslinkType = GroupsReslinkType.RESLINK_GROUP
                )
            )
        } returns buildGQLReslinkDataEventNameNull()

        runTest {
            val result = builder.buildEventDetails("1234", GroupsReslinkType.RESLINK_GROUP)

            result.verifyFailure()
        }
    }

    @Test
    fun `given reslink data has a null isActive value when getEventDetails is called then an ApiError is returned`() {
        coEvery {
            groupService.getEventDetails(
                GroupsReslinkEventByIdInput(
                    eventId = "1234",
                    reslinkType = GroupsReslinkType.RESLINK_GROUP
                )
            )
        } returns buildGQLReslinkDataIsActiveNull()

        runTest {
            val result = builder.buildEventDetails("1234", GroupsReslinkType.RESLINK_GROUP)

            result.verifyFailure()
        }
    }

    @Test
    fun `given reslink data has empty hotelDetails value when getEventDetails is called then we return success to show error UI`() {
        coEvery {
            groupService.getEventDetails(
                GroupsReslinkEventByIdInput(
                    eventId = "1234",
                    reslinkType = GroupsReslinkType.RESLINK_GROUP
                )
            )
        } returns buildGQLReslinkDataHotelDetailsEmpty()

        runTest {
            val result = builder.buildEventDetails("1234", GroupsReslinkType.RESLINK_GROUP)

            result.verifySuccess()
        }
    }

    @Test
    fun `given reslink type is a corp event type when the data comes back with no mini hotel data (this is expected for corp events) then we return success to show error UI`() {
        coEvery {
            groupService.getEventDetails(
                    GroupsReslinkEventByIdInput(
                            eventId = "1234",
                            reslinkType = GroupsReslinkType.RESLINK_CORPORATE
                    )
            )
        } returns buildGQLReslinkCORPTypeData()

        runTest {
            val result = builder.buildEventDetails("1234", GroupsReslinkType.RESLINK_CORPORATE)

            result.verifySuccess()
        }
    }

    /** Functions for building valid data **/
    private fun buildGQLReslinkData(): Either.Success<GQLResponse<AndroidGroupsReslinkEventByIdQuery.Data>> {
        val reslinkEvent = AndroidGroupsReslinkEventByIdQuery.GroupsReslinkEventById(
            "",
            AndroidGroupsReslinkEventByIdQuery.OnGroupsReslinkEvent(
                eventName = "",
                eventDescription = "",
                id = "1234",
                eventCustomLinks = emptyList(),
                customImageURLs = emptyList(),
                startDate = 0,
                endDate = 0,
                isActive = true,
                hotelDetails = listOf(
                    AndroidGroupsReslinkEventByIdQuery.HotelDetail(
                        property = AndroidGroupsReslinkEventByIdQuery.Property(
                            "5678"
                        ),
                        groupCodes = emptyList(),
                        overriddenStartDate = 0,
                        overriddenEndDate = 0,
                        miniHotelInfo = getMiniHotelInfo()
                    )
                )
            )
        )

        val responseData = AndroidGroupsReslinkEventByIdQuery.Data(reslinkEvent)
        return EitherUtils.buildGQLSuccessEither(responseData, "Groups Service")
    }

    /** Functions for creating data when one has empty miniHotelInfo **/
    private fun buildGQLReslinkDataMiniHotelInfoEmpty():
        Either.Success<GQLResponse<AndroidGroupsReslinkEventByIdQuery.Data>> {
        val reslinkEvent = AndroidGroupsReslinkEventByIdQuery.GroupsReslinkEventById(
            "",
            AndroidGroupsReslinkEventByIdQuery.OnGroupsReslinkEvent(
                eventName = "",
                eventDescription = "",
                id = "1234",
                eventCustomLinks = emptyList(),
                customImageURLs = emptyList(),
                startDate = 0,
                endDate = 0,
                isActive = true,
                hotelDetails = listOf(
                    getHotelDetailValid1(),
                    getHotelDetailNoMiniHotelInfo(),
                    getHotelDetailValid2()
                )
            )
        )

        val responseData = AndroidGroupsReslinkEventByIdQuery.Data(reslinkEvent)
        return EitherUtils.buildGQLSuccessEither(responseData, "Groups Service")
    }

    private fun getHotelDetailValid1() = AndroidGroupsReslinkEventByIdQuery.HotelDetail(
        property = AndroidGroupsReslinkEventByIdQuery.Property(
            "5678"
        ),
        groupCodes = emptyList(),
        overriddenStartDate = 0,
        overriddenEndDate = 0,
        miniHotelInfo = getMiniHotelInfo()
    )

    private fun getHotelDetailValid2() = AndroidGroupsReslinkEventByIdQuery.HotelDetail(
        property = AndroidGroupsReslinkEventByIdQuery.Property(
            "121314"
        ),
        groupCodes = emptyList(),
        overriddenStartDate = 0,
        overriddenEndDate = 0,
        miniHotelInfo = getMiniHotelInfo()
    )

    private fun getHotelDetailNoMiniHotelInfo() = AndroidGroupsReslinkEventByIdQuery.HotelDetail(
        property = AndroidGroupsReslinkEventByIdQuery.Property(
            "91011"
        ),
        groupCodes = emptyList(),
        overriddenStartDate = 0,
        overriddenEndDate = 0,
        miniHotelInfo = emptyList()
    )

    /** Functions for building data when event name is null **/
    private fun buildGQLReslinkDataEventNameNull(): Either.Success<GQLResponse<AndroidGroupsReslinkEventByIdQuery.Data>> {
        val reslinkEvent = AndroidGroupsReslinkEventByIdQuery.GroupsReslinkEventById(
            "",
            AndroidGroupsReslinkEventByIdQuery.OnGroupsReslinkEvent(
                eventName = null,
                eventDescription = "",
                id = "1234",
                eventCustomLinks = emptyList(),
                customImageURLs = emptyList(),
                startDate = 0,
                endDate = 0,
                isActive = true,
                hotelDetails = listOf(
                    AndroidGroupsReslinkEventByIdQuery.HotelDetail(
                        property = AndroidGroupsReslinkEventByIdQuery.Property(
                            "5678"
                        ),
                        groupCodes = emptyList(),
                        overriddenStartDate = 0,
                        overriddenEndDate = 0,
                        miniHotelInfo = getMiniHotelInfo()
                    )
                )
            )
        )

        val responseData = AndroidGroupsReslinkEventByIdQuery.Data(reslinkEvent)
        return EitherUtils.buildGQLSuccessEither(responseData, "Groups Service")
    }

    /** Functions for building data when isActive is null **/
    private fun buildGQLReslinkDataIsActiveNull(): Either.Success<GQLResponse<AndroidGroupsReslinkEventByIdQuery.Data>> {
        val reslinkEvent = AndroidGroupsReslinkEventByIdQuery.GroupsReslinkEventById(
            "",
            AndroidGroupsReslinkEventByIdQuery.OnGroupsReslinkEvent(
                eventName = "",
                eventDescription = "",
                id = "1234",
                eventCustomLinks = emptyList(),
                customImageURLs = emptyList(),
                startDate = 0,
                endDate = 0,
                isActive = null,
                hotelDetails = listOf(
                    AndroidGroupsReslinkEventByIdQuery.HotelDetail(
                        property = AndroidGroupsReslinkEventByIdQuery.Property(
                            "5678"
                        ),
                        groupCodes = emptyList(),
                        overriddenStartDate = 0,
                        overriddenEndDate = 0,
                        miniHotelInfo = getMiniHotelInfo()
                    )
                )
            )
        )

        val responseData = AndroidGroupsReslinkEventByIdQuery.Data(reslinkEvent)
        return EitherUtils.buildGQLSuccessEither(responseData, "Groups Service")
    }

    /** Functions for building data with empty hotelDetails **/
    private fun buildGQLReslinkDataHotelDetailsEmpty():
        Either.Success<GQLResponse<AndroidGroupsReslinkEventByIdQuery.Data>> {
        val reslinkEvent = AndroidGroupsReslinkEventByIdQuery.GroupsReslinkEventById(
            "",
            AndroidGroupsReslinkEventByIdQuery.OnGroupsReslinkEvent(
                eventName = "",
                eventDescription = "",
                id = "1234",
                eventCustomLinks = emptyList(),
                customImageURLs = emptyList(),
                startDate = 0,
                endDate = 0,
                isActive = true,
                hotelDetails = emptyList()
            )
        )

        val responseData = AndroidGroupsReslinkEventByIdQuery.Data(reslinkEvent)
        return EitherUtils.buildGQLSuccessEither(responseData, "Groups Service")
    }

    /**
     * CORP type events are not supported for MVP but the key difference is that the corp event
     * comes with a corp rate (just a special rate) and not group rates in the response. So for now,
     * if we ever get a corp event since there are no corp rates, we will return an error.
     */
    private fun buildGQLReslinkCORPTypeData(): Either.Success<GQLResponse<AndroidGroupsReslinkEventByIdQuery.Data>> {
        val reslinkEvent = AndroidGroupsReslinkEventByIdQuery.GroupsReslinkEventById(
                "",
                AndroidGroupsReslinkEventByIdQuery.OnGroupsReslinkEvent(
                        eventName = "",
                        eventDescription = "",
                        id = "1234",
                        eventCustomLinks = emptyList(),
                        customImageURLs = emptyList(),
                        startDate = 0,
                        endDate = 0,
                        isActive = true,
                        hotelDetails = listOf(getHotelDetailNoMiniHotelInfo())
                )
        )

        val responseData = AndroidGroupsReslinkEventByIdQuery.Data(reslinkEvent)
        return EitherUtils.buildGQLSuccessEither(responseData, "Groups Service")
    }

    /** Functions used in more than one scenario **/
    private fun getMiniHotelInfo() = listOf(
        AndroidGroupsReslinkEventByIdQuery.MiniHotelInfo(
            node = AndroidGroupsReslinkEventByIdQuery.Node(
                basicInformation = AndroidGroupsReslinkEventByIdQuery.BasicInformation(
                    cutoffDate = 0
                ),
                rates = listOf(
                    AndroidGroupsReslinkEventByIdQuery.Rate(
                        rateAmounts = listOf(
                            AndroidGroupsReslinkEventByIdQuery.RateAmount(
                                amount = AndroidGroupsReslinkEventByIdQuery.Amount(
                                    currency = "",
                                    amount = 0,
                                    valueDecimalPoint = 0
                                )
                            )
                        ),
                        groupCode = "",
                        startDate = 0,
                        endDate = 0
                    )
                ),
                isHousingProtected = true
            )
        )
    )
}
