package com.marriott.mrt.v10.core.networking.ratings_and_reviews.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

/**
 * @author Tim Osborn
 *
 * Represents a single result item within a [BazaarResponse] from the BazaarVoice API.
 *
 * Each `BazaarResult` typically contains statistics related to a specific product,
 * encapsulated within the [productStatistics] property.
 *
 * @property productStatistics The [ProductStatistics] object containing detailed statistics
 *                             about the product associated with this result. It can be null if no product
 *                             statistics are available.
 * @constructor Creates a new instance of [BazaarResult].
 */
@Parcelize
data class BazaarResult(
    @SerializedName("ProductStatistics")
    val productStatistics: ProductStatistics?
) : Parcelable
