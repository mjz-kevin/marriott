package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import com.marriott.mrt.R
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.MarriottStateGenericItemTest
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Before
import org.junit.Test

class LazyCanceledTripItemTest :
    MarriottStateGenericItemTest<CanceledTripState, LazyCanceledTripItem>() {

    private val dependencies: TripDependencyProvider = mockk()
    private val actions: CanceledTripItemActions = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk()
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)

    private val startDate = "2024-01-02"
    private var propertyName = "propertyName"
    private val endDate = "2024-01-09"
    private var propertyCode: String = "CODE"
    private val tripId = "999999999"
    private val cancellationNumber = "123456"

    override fun genericItemProvider(): LazyCanceledTripItem {
        return LazyCanceledTripItem(
                confirmationNumber = tripId,
                cancellationNumber = cancellationNumber,
                startDate = startDate,
                endDate = endDate,
                propertyCode = propertyCode,
                dependencies = dependencies,
                actions = actions
        )
    }

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        setupMocks()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewModel is initialized when building initial state then check initial state is built correctly`() {
        setupGenericItem()

        genericItem.buildInitialState() isEqualTo CanceledTripState(
                confirmationNumber = tripId,
                cancellationNumber = cancellationNumber,
                confirmationNumberContentDescription = tripId.chunked(1)
                        .joinToString(separator = " "),
                cancellationNumberContentDescription = cancellationNumber.chunked(1)
                        .joinToString(separator = " "),
                reservationDates = mrtDateResolver.stayDateFormatter(
                        startDate = startDate,
                        endDate = endDate,
                        useShortFormat = false
                ),
                propertyCode = propertyCode
        )

        genericItem.getLayoutId() isEqualTo R.layout.trips_item_lazy_canceled_trip_10

        genericItem.onItemCreated()

        genericItem.viewState.value?.propertyName isEqualTo propertyName
        genericItem.viewState.value?.propertyCode isEqualTo propertyCode
        genericItem.viewState.value?.confirmationNumber isEqualTo tripId
        genericItem.viewState.value?.cancellationNumber isEqualTo cancellationNumber
    }

    private fun mockDependencyProvider() {
        every { dependencies.propertyRepository } returns propertyRepository
        every { dependencies.dateResolver } returns mrtDateResolver
    }

    private fun setupMocks() {
        mockDependencyProvider()
        mockkPropertyInformation()
    }

    private fun mockkPropertyInformation() {
        every {
            propertyRepository.getPropertyInformation(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = propertyCode,
                        propertyName = propertyName
                )
        )
    }

}
