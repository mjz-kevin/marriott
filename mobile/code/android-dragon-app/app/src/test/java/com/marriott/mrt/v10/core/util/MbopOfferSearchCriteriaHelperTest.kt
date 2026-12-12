package com.marriott.mrt.v10.core.util

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MbopOfferSearchCriteriaHelperTest : MarriottBaseTest() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val bookingModelFlow = MutableStateFlow(
        BookingModel(
            search = SearchModel(
                rateNameCodes = listOf(
                    "Points" to CODE_POINTS,
                    "Government" to "GOV"
                ),
                includeTaxesAndFees = false
            )
        )
    )

    @Test
    fun `applyForHotelDetailsOffer sets offer cluster code lowest regular rate and taxes on`() = runTest {
        val offer = FakeModels.offerModel(id = "OFF-123", clusterCode = "ABC")
        every { contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR) } returns "Lowest Regular Rate"
        every { bookingRepository.booking() } returns bookingModelFlow
        coEvery { bookingRepository.updateStaging(shouldSave = true, update = any()) } coAnswers {
            val update = secondArg<SearchModel.() -> SearchModel>()
            val updated = bookingModelFlow.value.search.update()
            bookingModelFlow.value = bookingModelFlow.value.copy(search = updated, staging = updated)
        }

        MbopOfferSearchCriteriaHelper.applyForHotelDetailsOffer(
            bookingRepository = bookingRepository,
            offer = offer,
            contentResolver = contentResolver,
            shouldSave = true
        )

        coVerify { bookingRepository.updateStaging(shouldSave = true, update = any()) }
        val updatedSearch = bookingModelFlow.value.search
        assertEquals(offer, updatedSearch.area.offer)
        assertEquals(listOf("Lowest Regular Rate" to CODE_STANDARD), updatedSearch.rateNameCodes)
        assertTrue(updatedSearch.includeTaxesAndFees)
        assertTrue(updatedSearch.rateNameCodes.none { it.second == CODE_POINTS })
    }
}
