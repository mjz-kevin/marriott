package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.annotation.DrawableRes
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import kotlinx.coroutines.flow.first

/**
 * Used to pass payment card information between Review Reservation and Reservation Confirmation
 * for display on the payments section.
 */
data class PaymentCard(
    val cardType: String,
    val cardLabel: String? = null,
    val cardNumber: String,
    @param:DrawableRes val cardTypeIconResId: Int = CreditCardType.UNKNOWN.logoRes,
)

/**
 * Transforms the selected payment method ID to the relevant [UserPaymentMethodModel].
 * If the user is using a temporary payment method, it will return the details of that card.
 * Otherwise, it will return the details for a payment card saved to the profile.
 */
suspend fun ReviewReservationDependencyProvider.mapBookingToPaymentMethod(
    booking: BookingModel,
): UserPaymentMethodModel? =
    when {
        booking.reservation.isUsingTemporaryPaymentMethod() -> {
            paymentMethodsRepository.temporaryPaymentMethod.first()?.paymentMethods?.firstOrNull()
        }

        booking.reservation.paymentMethodId != null -> {
            paymentMethodsRepository.customerPaymentMethods.currentValue.value()?.paymentMethods
                ?.firstOrNull { booking.reservation.paymentMethodId == it.id }
        }

        else -> null
    }
