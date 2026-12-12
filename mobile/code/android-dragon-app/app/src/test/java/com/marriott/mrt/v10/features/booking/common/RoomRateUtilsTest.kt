package com.marriott.mrt.v10.features.booking.common

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.runs
import org.junit.Before
import org.junit.Test
import java.util.Date

class RoomRateUtilsTest : MarriottBaseTest() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val reservationUtils: ReservationUtils = mockk(relaxed = true)
    private val mandatoryFeesUtils: MandatoryFeesUtils = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    val utils = RoomRateUtils(
            bookingRepository = bookingRepository,
            productsRepository = productsRepository,
            exchangeRateRepository = exchangeRateRepository,
            propertyRepository = propertyRepository,
            userRepository = userRepository,
            reservationUtils = reservationUtils,
            authManager = authManager,
            mandatoryFeesUtils = mandatoryFeesUtils,
            dateResolver = dateResolver,
            contentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
    )

    @Before
    fun setUp() {
        // static Embrace mocks don't do anything
        mockkObject(CrashReporter)
        every { CrashReporter.leaveBreadCrumb(any(), any(), any()) } just runs
        every { CrashReporter.logInfo(any(), any(), any()) } just runs
    }

    @Test
    fun `GIVEN SearchModel has all required inputs WHEN verifyValidSearchCriteria() invoked THEN return TRUE`() {
        val searchModel = generateSearch()

        val newRLMResult = utils.verifyValidSearchCriteria(searchModel, true)
        newRLMResult isEqualTo true

        val oldRLMResult = utils.verifyValidSearchCriteria(searchModel, false)
        oldRLMResult isEqualTo true
    }

    @Test
    fun `GIVEN SearchModel is missing property ID WHEN verifyValidSearchCriteria() invoked THEN return FALSE`() {
        val searchModel = generateSearch(propertyCode = null)

        val newRLMResult = utils.verifyValidSearchCriteria(searchModel, true)
        newRLMResult isEqualTo false

        val oldRLMResult = utils.verifyValidSearchCriteria(searchModel, false)
        oldRLMResult isEqualTo false
    }

    @Test
    fun `GIVEN SearchModel is missing start date AND user is on old RLM WHEN verifyValidSearchCriteria() invoked THEN return FALSE`() {
        val searchModel = generateSearch(startDate = null)

        val newRLMResult = utils.verifyValidSearchCriteria(searchModel, true)
        newRLMResult isEqualTo false

        val oldRLMResult = utils.verifyValidSearchCriteria(searchModel, false)
        oldRLMResult isEqualTo false
    }

    @Test
    fun `GIVEN SearchModel is missing end date AND user is on old RLM WHEN verifyValidSearchCriteria() invoked THEN return FALSE`() {
        val searchModel = generateSearch(numberOfDaysOfStay = null)

        val newRLMResult = utils.verifyValidSearchCriteria(searchModel, true)
        newRLMResult isEqualTo false

        val oldRLMResult = utils.verifyValidSearchCriteria(searchModel, false)
        oldRLMResult isEqualTo false
    }

    @Test
    fun `GIVEN SearchModel has invalid start date AND user is on old RLM WHEN verifyValidSearchCriteria() invoked THEN return FALSE`() {
        val searchModel = generateSearch(startDate = 0)

        val newRLMResult = utils.verifyValidSearchCriteria(searchModel, true)
        newRLMResult isEqualTo false

        val oldRLMResult = utils.verifyValidSearchCriteria(searchModel, false)
        oldRLMResult isEqualTo false
    }

    private fun generateSearch(
            propertyCode: String? = "ABCDE",
            numberOfDaysOfStay: Int? = 2,
            startDate: Long? = Date().time,
    ): SearchModel = defaultData<SearchModel>().copy(
            area = generateArea(propertyCode),
            startDate = startDate,
            endDate = startDate?.let {
                numberOfDaysOfStay?.let {
                    generateDateXDays(startDate, numberOfDaysOfStay)
                }
            }
    )

    private fun generateArea(propertyCode: String?): AreaModel {
        val property = propertyCode?.let {
            defaultData<SelectedPropertyModel>()
                    .copy(propertyCode = it)
        }
        return defaultData<AreaModel>().copy(property = property)
    }

    private fun generateDateXDays(dateToAddTo: Long, daysInFuture: Int): Long =
            dateToAddTo + (daysInFuture * 1000 * 60 * 60 * 24)

}
