package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.tracker

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.service.MarketingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseMarketingTracker
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

private const val EVENT_BOOKING_SUCCESS_PAGE = "booking_success_page"

class ReservationConfirmationMarketingTracker @Inject constructor(
    marketingService: MarketingService,
    applicationScope: CoroutineScope,
    private val propertyRepository: PropertyRepository,
) : BaseMarketingTracker(marketingService, applicationScope) {

    fun trackBookingSuccessPage(bookingModel: BookingModel) {
        trackEvent(EVENT_BOOKING_SUCCESS_PAGE) {
            val searchModel = bookingModel.staging
            val reservationModel = bookingModel.reservation
            val confirmationModel = reservationModel.confirmation
            val property = searchModel.property
            val propertyCode = property?.propertyCode.orEmpty()
            val cart = reservationModel.finalCart
            val propertyInfo = propertyRepository.getPropertyInformationFromDB(propertyCode)

            put("booking_number", searchModel.numberOfRooms.toString())
            put("booking_amount", "${cart?.grandTotalRate?.originValue.getOrDefault(0.00)}")
            put("currency_code", getCurrencyCode(cart))
            put("confirmation_code", confirmationModel?.getPrimaryConfirmationNumber().orEmpty())
            put("property_country", getPropertyCountry(propertyInfo))
            put("property_city", getPropertyCity(propertyInfo))
            put("property_name", property?.propertyName.orEmpty())
            put("property_code", propertyCode)
        }
    }

    private fun getCurrencyCode(cart: CartModel?): String {
        val cash = cart?.grandTotalRate?.originValue.getOrDefault(0.0)
        if (cash == 0.0) return cart?.grandTotalRate?.localCurrency.orEmpty()
        return cart?.grandTotalRate?.originCurrency.orEmpty()
    }

    private fun getPropertyCountry(propertyInfo: PropertyInfoModel?): String {
        return propertyInfo?.addressCountryDescription?.takeIf { it.isNotEmpty() }
            ?: propertyInfo?.countryCode.orEmpty()
    }

    private fun getPropertyCity(propertyInfo: PropertyInfoModel?): String {
        return propertyInfo?.localizedCityName?.takeIf { it.isNotEmpty() }
            ?: propertyInfo?.addressCity.orEmpty()
    }
}
