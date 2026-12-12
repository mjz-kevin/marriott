package com.marriott.mrt.v10.core.persistence.models.room_product

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment

/**
 * Provides some rate information about a specific product with unique identifier [productId].
 * Typically used to refresh rate details after the cart has been updated (for any reason).
 *
 *
 * From products.rate-details or HotelRoomRateDetails
 * @param rateSegments - typically used to represent the nightly price breakdown
 */
@Entity
data class ProductRateDetailsModel(
        @PrimaryKey val productId: String,
        val rateSegments: List<RateSegment>,
) : BaseModel(currentModelVersion = 1)
