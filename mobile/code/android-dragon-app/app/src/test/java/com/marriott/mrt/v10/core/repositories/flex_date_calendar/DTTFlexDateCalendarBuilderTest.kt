package com.marriott.mrt.v10.core.repositories.flex_date_calendar

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCalendarSearchByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.DTTFlexDateCalendarBuilder
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DTTFlexDateCalendarBuilderTest : MarriottBaseBuilderTest<DTTFlexDateCalendarBuilder>() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val searchGQLService: SearchGQLService = mockk(relaxed = true)

    override fun builderProvider(): DTTFlexDateCalendarBuilder = DTTFlexDateCalendarBuilder(
        authManager = authManager,
        dateResolver = dateResolver,
        searchGQLService = searchGQLService
    )

    @Test
    fun `Given a calendar search by property is executed, when it is successful, then it returns correct rates`() {
        val mockCalendarRateResponse = createCalendarSearchByPropertyGqlResponse()
        val bookingModel = getBookingModel()
        val expectedRatePrice = RatePrice(
                originCurrency = "USD",
                localCurrency = "USD",
                originValue = 200.0,
                localValue = 200.0
        )

        coEvery {
            searchGQLService.calendarSearchByPropertyIds(any())
        } returns Either.Success(mockCalendarRateResponse)

        setupBuilder()
        runTest {
            val calendarRates = builder.calendarSearchByProperty(bookingModel) as? Either.Success
            val ratePrices = calendarRates?.value?.values?.mapNotNull { it.second }
            ratePrices isEqualTo listOf(expectedRatePrice)
        }
    }

    @Test
    fun `Given a calendar search by property is executed, when it is unsuccessful, then it throws an error`() {
        val bookingModel = getBookingModel()
        coEvery {
            searchGQLService.calendarSearchByPropertyIds(any())
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()
        runTest {
            val result = builder.calendarSearchByProperty(bookingModel)
            result.verifyError()
        }

    }

    private fun getBookingModel(): BookingModel {
        val searchModel = SearchModel(
                startDate = 10,
                endDate = 10
        )
        val bookingModel = BookingModel(
                search = searchModel
        )
        return bookingModel
    }

    private fun createCalendarSearchByPropertyGqlResponse(): GQLResponse<AndroidCalendarSearchByPropertyQuery.Data> {
        val responseStatus = AndroidDttResponseStatus(
                __typename = "ResponseStatus",
                code = "Success",
                httpStatus = 200,
                errors = emptyList(),
                warnings = emptyList()
        )
        val status = AndroidCalendarSearchByPropertyQuery.Status(
                __typename = "Status",
                androidDttResponseStatus = responseStatus
        )
        val calendarNode = AndroidCalendarSearchByPropertyQuery.Node(
                startDate = 10,
                endDate = 10,
                rateModes = createRateModes()
        )
        val calendarEdge = AndroidCalendarSearchByPropertyQuery.Edge(
                node = calendarNode
        )
        val calendarSearchByProperty = AndroidCalendarSearchByPropertyQuery.CalendarSearchByProperty(
                edges = listOf(calendarEdge),
                status = listOf(status),
                total = 1

        )
        val search = AndroidCalendarSearchByPropertyQuery.Search(
                calendarSearchByProperty = calendarSearchByProperty
        )
        val mockSearchResponse = GQLResponse(
                response = AndroidCalendarSearchByPropertyQuery.Data(search = search),
                operationName = "androidCalendarSearchByPropertyIds"
        )

        return mockSearchResponse
    }

    private fun createRateModes(): AndroidCalendarSearchByPropertyQuery.RateModes {
        val amount = AndroidCalendarSearchByPropertyQuery.Amount(
               amount = 20000,
               decimalPoint = 2,
               currency = "USD"
        )
        val totalAmount = AndroidCalendarSearchByPropertyQuery.Amount1(
             amount = 40000,
             decimalPoint = 2,
             currency = "USD"
        )
        val lowestAverageRate = AndroidCalendarSearchByPropertyQuery.LowestAverageRate(
                amount = amount
        )
        val totalRate = AndroidCalendarSearchByPropertyQuery.TotalRate(
                amount = totalAmount
        )

        val rateModes = AndroidCalendarSearchByPropertyQuery.RateModes(
                lowestAverageRate = lowestAverageRate,
                totalRate = totalRate,
                pointsPerQuantity = null
        )

        return rateModes
    }

}
