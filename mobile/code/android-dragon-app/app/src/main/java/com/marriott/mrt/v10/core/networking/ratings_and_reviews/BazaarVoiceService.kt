package com.marriott.mrt.v10.core.networking.ratings_and_reviews

import com.bazaarvoice.bvandroidsdk.BVConversationsClient
import com.bazaarvoice.bvandroidsdk.BulkRatingOptions.StatsType
import com.bazaarvoice.bvandroidsdk.BulkRatingsRequest
import com.bazaarvoice.bvandroidsdk.BulkRatingsResponse
import com.bazaarvoice.bvandroidsdk.LoadCallDisplay
import com.google.gson.Gson
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger.e
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.BazaarResponse
import javax.inject.Inject

/**
 * This class handles interactions with the BazaarVoice API to retrieve ratings and reviews for properties.
 *
 * @author Tim Osborn
 * @param gson The Gson instance used for JSON serialization/deserialization.
 * @param conversationsClient The BazaarVoice Conversations client used to make API requests.
 */
class BazaarVoiceService @Inject constructor(
        val gson: Gson,
        private val conversationsClient: BVConversationsClient,
) {

    /**
     * Fetches ratings and reviews from the BazaarVoice API for the specified properties.
     *
     * @param propertyCodeList List of property MarSHA codes for which to retrieve review data.
     *
     * @return Either a [BazaarResponse] containing the review data if successful,
     *         or an [ApiError] if an error occurs.
     *
     * @since 2025-01-09 This method was refactored to use the new UXL design patterns,
     *                   replacing the deprecated `BazaarRequest`.
     */
    fun fetchBazaarVoiceContent(
            propertyCodeList: List<String>
    ): Either<BazaarResponse, ApiError> {
        val request = BulkRatingsRequest.Builder(propertyCodeList, StatsType.Reviews).build()
        val display: LoadCallDisplay<BulkRatingsRequest, BulkRatingsResponse> =
                conversationsClient.prepareCall(request)
        try {
            val reviewResponse = display.loadDisplaySync()

            return Either.Success(
                    gson.fromJson(
                            gson.toJson(reviewResponse),
                            BazaarResponse::class.java
                    )
            )
        } catch (e: Exception) {
            e(TAG, e.message, e)
            return Either.Failure(ApiError(e.toString()))
        }
    }

    companion object {
        val TAG: String = BazaarVoiceService::class.simpleName!!
    }
}
