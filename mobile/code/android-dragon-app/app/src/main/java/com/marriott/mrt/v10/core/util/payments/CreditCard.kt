package com.marriott.mrt.v10.core.util.payments

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data class used to save camera scan results that are passed back to
 * the AddEditPaymentFragment
 *
 * @property cardNumber
 * @property expirationDate
 * @property type
 */
@Parcelize
data class CreditCard(
        var cardNumber: String? = null,
        var expirationDate: String? = null,
        var type: String? = null
) : Parcelable
