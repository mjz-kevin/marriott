package com.marriott.mrt.v10.core.repositories.ratings_and_reviews

import com.bazaarvoice.bvandroidsdk.BVConversationsClient
import com.bazaarvoice.bvandroidsdk.BulkRatingsRequest
import com.bazaarvoice.bvandroidsdk.BulkRatingsResponse
import com.bazaarvoice.bvandroidsdk.LoadCallDisplay
import com.google.gson.Gson
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.BazaarVoiceService
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.BazaarResponse
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.BazaarResult
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.ProductStatistics
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.ReviewStatistics
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.spyk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BazaarVoiceServiceTest {

    private lateinit var gson: Gson
    private lateinit var conversationsClient: BVConversationsClient
    private lateinit var bazaarVoiceService: BazaarVoiceService
    private lateinit var loadCallDisplay: LoadCallDisplay<BulkRatingsRequest, BulkRatingsResponse>
    private lateinit var bulkRatingsResponse: BulkRatingsResponse

    @Before
    fun setUp() {
        gson = spyk(Gson())
        conversationsClient = mockk()
        loadCallDisplay = mockk()
        bulkRatingsResponse = mockk()
        bazaarVoiceService = BazaarVoiceService(gson, conversationsClient)
    }

    @Test
    fun `given valid property codes when fetchBazaarVoiceContent is called and loadDisplaySync succeeds then it should return success with BazaarResponse`() {
        val propertyCodes = listOf("property1", "property2")
        val requestSlot = slot<BulkRatingsRequest>()
        val bazaarResponse = BazaarResponse(
                limit = 10,
                offset = 1,
                totalResults = 2,
                results = listOf(
                        BazaarResult(
                                productStatistics = ProductStatistics(
                                        productId = "productId",
                                        reviewStatistics = ReviewStatistics(
                                                averageOverallRating = 1.2f,
                                                totalReviewCount = 100
                                        )
                                )
                        )
                )
        )

        every {
            conversationsClient.prepareCall(capture(requestSlot))
        } returns loadCallDisplay

        every {
            loadCallDisplay.loadDisplaySync()
        } returns bulkRatingsResponse

        every {
            gson.toJson(bulkRatingsResponse)
        } returns """{"Limit":10,"Offset":1,"TotalResults":2,"Results":[{"ProductStatistics":{"ProductId":"productId","ReviewStatistics":{"AverageOverallRating":1.2,"TotalReviewCount":100}}}]}"""

        val result = bazaarVoiceService.fetchBazaarVoiceContent(propertyCodes)

        assertTrue(result is Either.Success)
        assertEquals(bazaarResponse, (result as Either.Success).value)

        verify { conversationsClient.prepareCall(any<BulkRatingsRequest>()) }
        verify { loadCallDisplay.loadDisplaySync() }
        verify { gson.toJson(bulkRatingsResponse) }
        verify { gson.fromJson(any<String>(), BazaarResponse::class.java) }
    }

    @Test
    fun `given valid property codes when fetchBazaarVoiceContent is called and loadDisplaySync throws exception then it should return failure with ApiError`() {
        // Arrange
        val propertyCodes = listOf("property1", "property2")
        val requestSlot = slot<BulkRatingsRequest>()
        val exception = RuntimeException("Mocked exception")

        every { conversationsClient.prepareCall(capture(requestSlot)) } returns loadCallDisplay
        every { loadCallDisplay.loadDisplaySync() } throws exception

        // Act
        val result = bazaarVoiceService.fetchBazaarVoiceContent(propertyCodes)

        // Assert
        assert(result is Either.Failure)
        assertEquals(
                "java.lang.RuntimeException: Mocked exception",
                (result as Either.Failure).reason.message
        )

        // Verify interactions
        verify { conversationsClient.prepareCall(any<BulkRatingsRequest>()) }
        verify { loadCallDisplay.loadDisplaySync() }
        confirmVerified(conversationsClient, loadCallDisplay)
    }
}
