package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import java.text.DecimalFormat
import javax.inject.Inject

const val RESERVATION_DETAILS_TRACKING_PAGE_NAME = "reservation_detail"

private const val EVENT_CODE_RESERVATION_CANCELLATION = "reservation_cancellation"
private const val STATUS_SUCCESS = "1"
private const val STATUS_FAILURE = "0"
private const val CHINA_COUNTRY_CODE = "CN"
private const val CHINA_CURRENCY_CODE = "CNY"

class ReservationDetailsTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope,
    contentResolver: MRTContentResolver,
    private val authManager: AuthManager,
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = RESERVATION_DETAILS_TRACKING_PAGE_NAME

    private val marshaFlow = MutableStateFlow("")

    fun trackMarshaCode(marshaCode: String) {
        marshaFlow.value = marshaCode
    }

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS_NO_COMMAS))
    }

    fun trackReservationCancellation(
        trip: Trip,
        tripDetails: TripDetailsModel,
        propertyInfo: PropertyInfoModel?,
        isSuccess: Boolean,
    ) {
        trackEvent(EVENT_CODE_RESERVATION_CANCELLATION) {
            putCancellationParams(trip, tripDetails, propertyInfo, isSuccess)
        }
    }

    private suspend fun TrackingInfoContainer.putCancellationParams(
        trip: Trip,
        tripDetails: TripDetailsModel,
        propertyInfo: PropertyInfoModel?,
        isSuccess: Boolean,
    ) {
        val cancellationStatus = if (isSuccess) STATUS_SUCCESS else STATUS_FAILURE

        put("order_id", trip.confirmationNumber)
        put("cancellation_status", cancellationStatus)
        put("hotel_name", propertyInfo?.propertyName.orEmpty())
        put("payment_type", getPaymentType(tripDetails))
        put("revenue", calculateRevenue(tripDetails, propertyInfo))
        put("currency_code", getCurrencyCode(tripDetails))
        put("taxes", getTaxes(tripDetails))
        put("fees", getFees(tripDetails))
        put("login_status", getLoginStatus())
        put("marsha_code", marshaFlow.first { it.isNotEmpty() })
    }

    private fun getPaymentType(tripDetails: TripDetailsModel): String {
        val hasFNA = tripDetails.productDetails.any { it.rateSegment.isFNAApplied }
        val hasPoints = tripDetails.pointsGrandTotal?.points.getOrDefault() > 0 ||
            (tripDetails.isRedemption && !hasFNA)
        val hasCash = tripDetails.grandTotal?.originValue.getOrDefault() > 0

        return when {
            hasFNA && hasPoints -> "Points and FNA"
            hasFNA -> "FNA"
            hasPoints && hasCash -> "Cash and Points"
            hasPoints -> "Points"
            else -> "Cash"
        }
    }

    private fun calculateRevenue(
        tripDetails: TripDetailsModel,
        propertyInfo: PropertyInfoModel?,
    ): String {
        val grandTotal = tripDetails.grandTotal
        val localCurrency = grandTotal?.localCurrency.orEmpty()
        val revenue = if (isChinaHotel(propertyInfo, localCurrency)) {
            grandTotal?.originValue
        } else {
            val taxes = tripDetails.totalTaxes?.originValue.getOrDefault()
            val fees = tripDetails.fees?.sumOf { it.originValue } ?: 0.0
            grandTotal?.originValue?.minus(taxes)?.minus(fees)
        }

        return revenue?.let { decimalFormatter.format(it).replace(",", ".") } ?: "0"
    }

    private fun getCurrencyCode(tripDetails: TripDetailsModel): String {
        val cash = tripDetails.grandTotal?.originValue.getOrDefault(0.0)
        if (cash == 0.0) {
            return tripDetails.grandTotal?.localCurrency ?: tripDetails.currency.currencyCode
        }
        return tripDetails.grandTotal?.originCurrency ?: tripDetails.currency.currencyCode
    }

    private fun getTaxes(tripDetails: TripDetailsModel): String {
        val taxes = tripDetails.totalTaxes?.originValue.getOrDefault()
        return decimalFormatter.format(taxes).replace(",", ".")
    }

    private fun getFees(tripDetails: TripDetailsModel): String {
        val fees = tripDetails.fees ?: emptyList()
        val sumFee = fees.fold(0.0) { originValue, fee ->
            originValue + fee.originValue
        }
        return decimalFormatter.format(sumFee).replace(",", ".")
    }

    private fun isChinaHotel(propertyInfo: PropertyInfoModel?, localCurrency: String): Boolean {
        val countryCode = propertyInfo?.countryCode
        return if (!countryCode.isNullOrEmpty()) {
            countryCode == CHINA_COUNTRY_CODE
        } else {
            localCurrency == CHINA_CURRENCY_CODE
        }
    }

    private suspend fun getLoginStatus(): String {
        val customerId = authManager.customerIdFlow.firstOrNull()
        return if (customerId.isNullOrEmpty()) "0" else "1"
    }
}
