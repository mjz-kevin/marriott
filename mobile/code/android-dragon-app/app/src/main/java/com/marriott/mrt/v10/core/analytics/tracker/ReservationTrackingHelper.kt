package com.marriott.mrt.v10.core.analytics.tracker

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.toBinary
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import kotlinx.coroutines.flow.firstOrNull
import java.text.DecimalFormat
import java.util.Date
import javax.inject.Inject

private const val CHINA_COUNTRY_CODE = "CN"
private const val CHINA_CURRENCY_CODE = "CNY"

class ReservationTrackingHelper @Inject constructor(
    contentResolver: MRTContentResolver,
    dateResolver: MRTDateResolver,
    private val authManager: AuthManager,
    private val propertyRepository: PropertyRepository,
) {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS_NO_COMMAS))
    }

    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }

    suspend fun putReservationParams(
        container: BaseTracker.TrackingInfoContainer,
        bookingModel: BookingModel,
        cart: CartModel?,
        usedPoints: Boolean,
        includePointsAndFnaAttributes: Boolean = false
    ) {
        val searchModel = bookingModel.staging
        val startDate = searchModel.startDate.getOrDefault().toCalendar()
        val endDate = searchModel.endDate.getOrDefault().toCalendar()
        val currentDate = Date()
        val children = searchModel.childAges.size
        val isSearchingWithPets = searchModel.isSearchingWithPets
        val adults = searchModel.numberOfGuests - children

        val confirmationModel = bookingModel.reservation.confirmation
        val property = searchModel.property
        val propertyCode = property?.propertyCode.orEmpty()
        val selectedRate = bookingModel.roomRate.selectedRate

        with(container) {
            put("order_id", confirmationModel?.getPrimaryConfirmationNumber().orEmpty())
            put("hotel_name", property?.propertyName.orEmpty())
            put("marsha_code", propertyCode)
            put("room_type", selectedRate?.roomDescription.orEmpty())

            put("checkin_time", dateFormatter.formatMs(searchModel.startDate))
            put("booking_time", dateFormatter.formatMs(currentDate.time))
            put("advance_booking_window", "${currentDate.toCalendar().calculateNumberOfNights(startDate)}")

            put("staylength", "${startDate.calculateNumberOfNights(endDate)}")
            put("roomcount", "${searchModel.numberOfRooms}")
            put("adults", "$adults")
            put("children", "$children")
            put("pet", "${isSearchingWithPets.toBinary()}")

            put("payment_type", getPaymentType(bookingModel, usedPoints))

            put("revenue", calculateRevenue(cart, propertyCode))
            put("currency_code", getCurrencyCode(cart))
            put("fees", getFees(cart))
            put("taxes", getTaxes(cart))

            put("rate_code", selectedRate?.roomTypeId.orEmpty())
            put("cluster_code", selectedRate?.rateCategoryCode.orEmpty())
            put("login_status", getLoginStatus())

            if (includePointsAndFnaAttributes) {
                put("point_amount", cart?.grandTotalPointsRate?.points?.toString().orEmpty())
                put("fna_amount", getFnaAmount(bookingModel, cart))
                put("fna_number", bookingModel.reservation.appliedCertificates.size.toString())
            }
        }
    }

    private fun getFnaAmount(bookingModel: BookingModel, cart: CartModel?): String {
        val appliedFNA = bookingModel.reservation.appliedCertificates.isNotEmpty()
        val nightlyRate = cart?.nightlyRates
        return when {
            !appliedFNA || nightlyRate.isNullOrEmpty() -> "0"
            else -> cart.nightlyRates.filter { it.pointsRate?.isFreeNightAward.getOrDefault(false) }.sumOf {
                it.pointsRate?.originalPoints?.minus(it.pointsRate.fnaTopOff.getOrDefault(0)).getOrDefault(0)
            }.toString()
        }
    }

    private fun getCurrencyCode(cart: CartModel?): String {
        val cash = cart?.grandTotalRate?.originValue.getOrDefault(0.0)
        if (cash == 0.0) return cart?.grandTotalRate?.localCurrency.orEmpty()
        return cart?.grandTotalRate?.originCurrency.orEmpty()
    }

    private fun getFees(cart: CartModel?): String {
        val fees = cart?.fees ?: emptyList()
        val sumFee = fees.fold(0.0) { originValue, fee ->
            originValue + fee.originValue
        }
        return decimalFormatter.format(sumFee).replace(",", ".")
    }

    private fun getPaymentType(bookingModel: BookingModel, usedPoints: Boolean): String {
        val appliedFNA = bookingModel.reservation.appliedCertificates.isNotEmpty()
        val isCashAndPoints = usedPoints && bookingModel.isBookingWithCashAndPoints()
        return when {
            appliedFNA && usedPoints -> "Points and FNA"
            appliedFNA -> "FNA"
            isCashAndPoints -> "Cash and Points"
            usedPoints -> "Points"
            else -> "Cash"
        }
    }

    private fun getTaxes(cart: CartModel?): String {
        val originalTaxesAndFees = cart?.totalTaxesAndFees?.originValue.getOrDefault()
        return decimalFormatter.format(originalTaxesAndFees)
    }

    private suspend fun calculateRevenue(cart: CartModel?, propertyCode: String): String {
        val localCurrency = cart?.grandTotalRate?.localCurrency.orEmpty()

        val revenue = if (isChinaHotel(propertyCode, localCurrency)) {
            cart?.grandTotalRate?.originValue
        } else {
            cart?.subTotalRate?.originValue
        }

        return revenue?.let { decimalFormatter.format(it).replace(",", ".") } ?: "0"
    }

    private suspend fun isChinaHotel(propertyCode: String, localCurrency: String): Boolean {
        val propertyInfo = propertyRepository.getPropertyInformationFromDB(propertyCode)
        return if (propertyInfo != null) {
            propertyInfo.countryCode == CHINA_COUNTRY_CODE
        } else {
            localCurrency == CHINA_CURRENCY_CODE
        }
    }

    private suspend fun getLoginStatus(): String {
        val customerId = authManager.customerIdFlow.firstOrNull()
        return if (customerId.isNullOrEmpty()) "0" else "1"
    }
}
