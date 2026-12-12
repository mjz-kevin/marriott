package com.marriott.mrt.v10.core.networking.ratings_and_reviews.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

/**
 * @author Tim Osborn
 *
 * Represents review statistics for a product within a [ProductStatistics] object from the BazaarVoice API.
 *
 * This data class holds aggregated data about reviews for a product, including the average rating and
 * the total number of reviews.
 *
 * @property averageOverallRating The average overall rating for the product, calculated from all
 *                               available reviews.
 * @property totalReviewCount The total number of reviews submitted for the product.
 * @constructor Creates a new instance of [ReviewStatistics].
 */
@Parcelize
data class ReviewStatistics(
    @SerializedName("AverageOverallRating")
    val averageOverallRating: Float?,

    @SerializedName("TotalReviewCount")
    val totalReviewCount: Int?
) : Parcelable
