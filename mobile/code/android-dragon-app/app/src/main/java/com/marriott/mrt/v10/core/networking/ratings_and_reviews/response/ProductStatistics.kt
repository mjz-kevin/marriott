package com.marriott.mrt.v10.core.networking.ratings_and_reviews.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

/**
 * @author Tim Osborn
 *
 * Represents product statistics within a [BazaarResult] from the BazaarVoice API.
 *
 * This data class holds information about a specific product, including its ID and
 * associated review statistics.
 *
 * @property productId The unique identifier of the product.
 * @property reviewStatistics The [ReviewStatistics] object containing aggregated review data
 *                            for this product. It can be null if no review statistics are available.
 * @constructor Creates a new instance of [ProductStatistics].
 */
@Parcelize
data class ProductStatistics(
    @SerializedName("ProductId")
    val productId: String?,

    @SerializedName("ReviewStatistics")
    val reviewStatistics: ReviewStatistics?
) : Parcelable
