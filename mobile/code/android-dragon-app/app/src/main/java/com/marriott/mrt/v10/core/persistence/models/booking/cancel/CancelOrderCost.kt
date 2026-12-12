package com.marriott.mrt.v10.core.persistence.models.booking.cancel

import com.marriott.mrt.core.extensions.isGreaterThan

/**
 * Used to store the fee information for cancelling a reservation
 *
 * @param amount Value of the fee
 * @param currency Currency for the value
 * @param decimal Number of decimal points to apply to the amount
 */
data class CancelOrderCost(
    val amount: Double?,
    val currency: String?,
    val decimal: Int?
) {
    fun hasFee() = amount.isGreaterThan(0.0) == true
}
