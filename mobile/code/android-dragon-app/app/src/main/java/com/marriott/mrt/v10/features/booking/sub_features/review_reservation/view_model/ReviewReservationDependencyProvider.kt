package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.summary_of_charges.SummaryOfChargesRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface to be used to provide dependencies to Review Reservation content items.
 * Implemented by the ViewModel and passed into item constructors.
 */
interface ReviewReservationDependencyProvider {
    val cartsRepository: CartsRepository
    val bookingRepository: BookingRepository
    val coBrandRepository: CoBrandRepository
    val configRepository: ConfigRepository
    val exchangeRateRepository: ExchangeRateRepository
    val propertyRepository: PropertyRepository
    val paymentMethodsRepository: PaymentMethodsRepository
    val roomRateRepository: RoomRateRepository
    val productsRepository: ProductsRepository
    val featureFlagRepository: FeatureFlagRepository
    val userRepository: UserRepository
    val summaryOfChargesRepository: SummaryOfChargesRepository
    val authManager: AuthManager
    val analytics: ReviewReservationAnalytics
    val tracker: ReviewReservationTracker
    val dateResolver: MRTDateResolver
    val contentResolver: MRTContentResolver
    val tripsContentProvider: TripsContentProvider
    val dttBookingUtils: DTTBookingUtils
    val productRateDetailsFlow: StateFlow<ProductRateDetailsModel?>

    fun isBookingInProgress(): Boolean
    fun processContentIntent(intent: ReviewReservationIntent)
    fun logInfo(methodName: String, message: String, booking: BookingModel)
    suspend fun logContentInfoApiError(methodName: String, message: String, apiError: ApiError? = null)
    suspend fun logContentErrorApiError(methodName: String, message: String, apiError: ApiError? = null)

    fun dispatchEvent(event: ReviewReservationEvents) {
        processContentIntent(ReviewReservationIntent.OnDispatchEvent(event))
    }
}
