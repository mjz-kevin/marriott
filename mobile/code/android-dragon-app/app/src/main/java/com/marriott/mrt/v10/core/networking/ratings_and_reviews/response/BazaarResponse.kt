package com.marriott.mrt.v10.core.networking.ratings_and_reviews.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

/**
 * @author Tim Osborn
 *
 * Represents the response from the BazaarVoice API containing a list of results and pagination information.
 *
 * This data class encapsulates the overall structure of the data returned when fetching ratings and reviews
 * from BazaarVoice. It includes details about the current page (limit, offset), the total number of results,
 * and a list of individual [BazaarResult] objects.
 *
 * @property limit The maximum number of results returned per page.
 * @property offset The starting index (offset) of the results within the total result set.
 * @property totalResults The total number of results available for the given query.
 * @property results The list of [BazaarResult] objects representing the individual ratings and reviews.
 *                   Defaults to an empty list if no results are found.
 * @constructor Creates a new instance of [BazaarResponse].
 */
@Parcelize
data class BazaarResponse(
    @SerializedName("Limit")
    val limit: Int?,

    @SerializedName("Offset")
    val offset: Int?,

    @SerializedName("TotalResults")
    val totalResults: Int?,

    @SerializedName("Results")
    val results: List<BazaarResult> = ArrayList()
) : Parcelable
