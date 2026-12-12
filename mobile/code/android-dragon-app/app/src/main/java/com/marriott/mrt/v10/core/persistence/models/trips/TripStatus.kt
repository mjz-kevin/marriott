package com.marriott.mrt.v10.core.persistence.models.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderStatus

/**
 * The status of a trip.
 */
enum class TripStatus {
    ACTIVE, CANCELLED;

    val apiValue: OrderStatus
        get() = when (this) {
            ACTIVE -> OrderStatus.ACTIVE
            CANCELLED -> OrderStatus.CANCELLED
        }
}
