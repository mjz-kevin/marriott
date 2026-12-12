package com.marriott.mrt.v10.features.trips.sub_features.charge_summary.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedPointsDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getMultiRoomFormattedDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getNightlyBreakdownText
import com.marriott.mrt.v10.core.persistence.models.reservation.getOriginalPointsPriceAmount
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.BookingTotalPriceTileItem
import com.marriott.mrt.v10.features.booking.adapter_model.RateSplitTileItem
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.BaseMessageDialogViewModel
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogState
import com.marriott.mrt.v10.features.trips.sub_features.charge_summary.view.ChargeSummaryFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import javax.inject.Inject

/**
 *  A viewModel used in MessageDialogSummaryFragment
 */
@HiltViewModel
class ChargeSummaryViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver,
        private val reservationUtils: ReservationUtils,
        private val dateResolver: MRTDateResolver
) : BaseMessageDialogViewModel<ChargeSummaryFragmentArgs, MessageDialogState>() {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private val segmentDateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
    }

    override fun buildInitialState() = MessageDialogState(
            titleRes = R.string.STAY_FOLIO_TEXT_SUMMARY_OF_CHARGES,
            bodyRes = null,
            detailsListItems = emptyList(),
            buttonRes = R.string.RESERVATION_REVIEW_ADDITIONAL_FEES_NOTICE
    )

    override fun initDialog(navArgs: ChargeSummaryFragmentArgs) {
        viewModelScope.launch {
            if (authManager.customerIdOrEmpty.isNotEmpty()) {
                tripsRepository.getTripDetails(navArgs.tripId).observeTripDetails()
                        .filterTerminalValues().first().value(filterExpired = false)
            } else {
                tripsRepository.getTripDetailsFromDB(navArgs.tripId)
            }?.let { tripDetails ->
                updateState {
                    copy(
                            detailsListItems = buildSummaryOfCharges(tripDetails),
                    )
                }
            }
        }
    }

    private fun buildSummaryOfCharges(tripDetails: TripDetailsModel): List<GenericItem> {
        val chargesList = mutableListOf<GenericItem>()
        // nightly breakdown
        tripDetails.productDetails.forEach { productDetails ->
            chargesList += productDetails.rateSegment.getNightlyBreakdownText(
                decimalFormatter = decimalFormatter,
                decimalFormatterBigNumber = decimalFormatterBigNumber,
                dateResolver = dateResolver,
                segmentDateFormatter = segmentDateFormatter,
                contentResolver = contentResolver,
                rateToUse = productDetails.rateSegment.rateProductAmount
            )
        }
        // non room products
        tripDetails.nonRoomProductsSelected.let { nrpsSelected ->
            nrpsSelected.forEach { nrp ->
                val nrpRate = nrp.getNrpRate()?.takeIf { it.originValue > 0.0 }
                    ?.getFormattedDisplay(decimalFormatter)
                    ?: contentResolver.getString(R.string.SUMMARY_OF_CHARGES_TAX_INCLUDED)
                chargesList += RateSplitTileItem(nrp.name.orEmpty(), nrpRate)
            }
        }
        // generic fees
        tripDetails.fees?.let { ratePriceList ->
            ratePriceList.forEach { fees ->
                chargesList += RateSplitTileItem(
                        fees.description.orEmpty(),
                        fees.getMultiRoomFormattedDisplay(
                                decimalFormatter, numberOfRooms = tripDetails.numberOfRooms
                        )
                )
            }
        }
        // total taxes and fees
        chargesList += tripDetails.buildTotalTaxesAndFeeTile()
        // total per room
        var totalStayDivider = false
        if (tripDetails.numberOfRooms > 1 && tripDetails.grandTotal != null) {
            val formattedPricePerRoom =
                    getPricePerRoomText(
                            tripDetails.numberOfRooms,
                            tripDetails.grandTotal,
                            tripDetails.pointsGrandTotal
                    )
            chargesList += RateSplitTileItem(
                    label = contentResolver.getString(
                            R.string.SUMMARY_CHARGES_PRICE_PER_ROOM, tripDetails.numberOfRooms
                    ),
                    rate = formattedPricePerRoom,
                    isDividerVisible = true,
                    textStyleRes = R.style.Text_Label_XSmall_Alternate
            )
            totalStayDivider = true
        }
        tripDetails.grandTotal?.let { total ->
            // grand total row
            chargesList += getGrandTotalRow(tripDetails, totalStayDivider, total)
        }
        return chargesList
    }

    private fun getGrandTotalRow(
            tripDetails: TripDetailsModel,
            totalStayDivider: Boolean,
            grandTotal: RatePrice
    ): GenericItem {
        val rateSegments = mutableListOf<RateSegment>()
        tripDetails.productDetails.forEach { productDetails ->
            rateSegments += productDetails.rateSegment
        }
        val displayText = reservationUtils.getGrandTotalText(
            totalAmount = grandTotal,
            pointsTotal = tripDetails.pointsGrandTotal,
            isRedemption = tripDetails.isRedemption
        )
        val originalPrice = rateSegments.getOriginalPointsPriceAmount(
            pointsFormatter = decimalFormatterBigNumber,
            contentResolver = contentResolver,
            grandTotalPointsRate = tripDetails.pointsGrandTotal,
            numberOfRooms = tripDetails.numberOfRooms,
            fnaAppliedToNights = rateSegments.filter { it.isFreeNight }
                .map { it.startDate }
        )
        return BookingTotalPriceTileItem(
                description = contentResolver.getString(
                        R.string.TOTAL_BEFORE_STATEMENT_CREDIT_LABEL
                ),
                pointsBeforeDiscount = originalPrice,
                pointsBeforeDiscountContentDescription = originalPrice?.let {
                    contentResolver.getString(R.string.SUMMARY_CHARGES_ORIGINAL_PRICE_ALT_TEXT, it)
                },
                amount = displayText,
                isDividerVisible = !totalStayDivider
        )
    }

    private fun TripDetailsModel.buildTotalTaxesAndFeeTile() =
            if (totalTaxes != null && totalTaxes.originValue > 0) {
                RateSplitTileItem(
                        contentResolver.getString(R.string.RESERVATION_REVIEW_TAXES_AND_FEES),
                        totalTaxes.getMultiRoomFormattedDisplay(
                                decimalFormatter,
                                numberOfRooms = numberOfRooms
                        )
                )
            } else {
                RateSplitTileItem(
                        contentResolver.getString(R.string.RESERVATION_REVIEW_TAXES_AND_FEES),
                        contentResolver.getString(R.string.SUMMARY_OF_CHARGES_TAX_INCLUDED)
                )
            }

    private fun getPricePerRoomText(
            numberOfRooms: Int,
            totalAmount: RatePrice,
            pointsPrice: RatePointsPrice?
    ): String {
        val pointsPerRoom = pointsPrice?.points?.getAveragePerRoom(numberOfRooms)
        val pointsSuffix = contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
        val pointsString =
                pointsPerRoom?.getFormattedPointsDisplay(decimalFormatterBigNumber, pointsSuffix)

        val amountString = totalAmount.getMultiRoomFormattedDisplay(
                currencyFormatter = decimalFormatter,
                numberOfRooms = numberOfRooms
        )

        return when {
            // only points
            pointsPerRoom != null && totalAmount.originValue <= 0 -> pointsString.orEmpty()
            // only cash
            pointsPerRoom == null && totalAmount.originValue > 0 -> amountString
            // points + cash
            else -> "$pointsString\n+$amountString"
        }
    }

    private fun Int.getAveragePerRoom(numberOfRooms: Int): Int = this / numberOfRooms
}
