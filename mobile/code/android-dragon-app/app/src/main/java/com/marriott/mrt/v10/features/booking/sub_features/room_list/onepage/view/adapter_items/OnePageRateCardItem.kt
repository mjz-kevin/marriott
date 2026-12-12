package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.v10.core.persistence.models.booking.GrandTotalLabelParts
import com.marriott.mrt.v10.core.persistence.models.booking.PriceData
import com.marriott.mrt.v10.core.persistence.models.room_product.QualifiedRateRestriction
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateType
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.OnePageRateCardView
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class OnePageRateCardItem(
    rate: RateProduct,
    priceData: PriceData,
    val rateDetailsLabel: String,
    val qualifiedRateRestriction: QualifiedRateRestriction?,
    private val cancellationLabel: String?,
    private val isFullPrice: Boolean,
    private val mandatoryFeeLabel: String?,
    private val roomRateUtils: RoomRateUtils,
    private val isMarshaGroupBooking: Boolean,
    val roomTypeLowestRate: RoomTypeLowestRate,
    private val productsRepository: ProductsRepository,
    private val rateCategory: RateType,
) : RoomListComposeItem {

    val rateId = rate.id
    val rateTitle = rate.rateName
    val rateDescription = rate.rateDescription
    val rateLabel = priceData.rateLabel
    val basePrice = priceData.basePrice
    val fullPrice = priceData.fullPrice
    val grandTotalInclTax = priceData.grandTotal
    val grandTotalExclTax = priceData.grandTotalExclTax
    val secondaryRate = priceData.secondaryRate
    val isMemberRate = rate.isMembersOnly
    val isPointsRate = rate.isPointsRate
    val totalPointsRate = rate.grandTotalPointsRate?.points

    private var uiState by mutableStateOf(buildRateCardState())
    private var lifecycleScope: LifecycleCoroutineScope? = null

    private fun onItemCreated() {
        if (cancellationLabel.isNullOrBlank() && !isMarshaGroupBooking) {
            lifecycleScope?.launch {
                val cancellationDate = productsRepository.getProductTerms(
                    productId = rateId
                ).observeProducts().filterTerminalValues().first().successValue()
                    ?.getNoFeeCancellationByDate()
                val resolvedCancellation = roomRateUtils.getCancellationInfoIfEligible(
                    dateString = cancellationDate,
                    isGroupBooking = false,
                )
                uiState = uiState.copy(
                    cancellationLabel = resolvedCancellation,
                    rateContentDescription = uiState.rateContentDescription?.plus(
                        ", $resolvedCancellation",
                    ),
                )
            }
        }
    }

    @Composable
    override fun Content(processIntent: (RoomListIntent) -> Unit) {
        lifecycleScope = LocalLifecycleOwner.current.lifecycleScope

        LaunchedEffect(Unit) {
            onItemCreated()
        }

        OnePageRateCardView(
            modifier = Modifier,
            uiState = uiState,
            rateTitle = rateTitle,
            rateDescription = rateDescription,
            rateLabel = rateLabel,
            onRateSelected = { processIntent(RoomListIntent.OnRateSelected(this)) },
            onRateDetailsSelected = { processIntent(RoomListIntent.OnRateDetailsSelected(this)) },
            hasOffer = rateCategory == RateType.OFFERS
        )

        DisposableEffect(Unit) {
            onDispose {
                lifecycleScope = null
            }
        }
    }

    /**
     * Set new price to rate item based on the taxes and fees
     * toggle
     *
     * @param isFullPrice - value on taxes and fees switch
     */
    fun setPrice(isFullPrice: Boolean) {
        val selectedRate = roomRateUtils.getSelectedRate(isFullPrice, fullPrice, basePrice)

        val priceIncludesLabel = roomRateUtils.getPriceIncludesLabel(
            isFullPrice,
            isPointsRate,
            secondaryRate,
            mandatoryFeeLabel
        )

        val rateContentDescription = buildRateContentDescription(
            selectedRate,
            priceIncludesLabel,
            uiState.cancellationLabel
        )
        val rateDetailContentDescription = buildRateDetailContentDescription()

        val selectedGrandTotal = if (isFullPrice) grandTotalInclTax else grandTotalExclTax
        uiState = uiState.copy(
            isFullPrice = isFullPrice,
            selectedRate = selectedRate,
            priceIncludesLabel = priceIncludesLabel,
            rateContentDescription = rateContentDescription,
            rateDetailContentDescription = rateDetailContentDescription,
            grandTotal = selectedGrandTotal
        )
    }

    private fun buildRateCardState(): OnePageRateCardState {
        val selectedRate = roomRateUtils.getSelectedRate(isFullPrice, fullPrice, basePrice)

        val priceIncludesLabel = roomRateUtils.getPriceIncludesLabel(
            isFullPrice,
            isPointsRate,
            secondaryRate,
            mandatoryFeeLabel
        )

        val rateContentDescription =
            buildRateContentDescription(selectedRate, priceIncludesLabel, cancellationLabel)
        val rateDetailContentDescription = buildRateDetailContentDescription()

        val selectedGrandTotal = if (isFullPrice) grandTotalInclTax else grandTotalExclTax

        return OnePageRateCardState(
            isFullPrice = isFullPrice,
            selectedRate = selectedRate,
            priceIncludesLabel = priceIncludesLabel,
            secondaryRate = secondaryRate,
            rateContentDescription = rateContentDescription,
            rateDetailContentDescription = rateDetailContentDescription,
            cancellationLabel = cancellationLabel,
            grandTotal = selectedGrandTotal
        )
    }

    private fun buildRateContentDescription(
        selectedRate: String?,
        priceIncludesLabel: String?,
        cancellationLabel: String?
    ): String {
        return mutableListOf<String>().apply {
            add(rateTitle)
            rateDescription?.let { add(it) }
            selectedRate?.let { add(it) }
            secondaryRate?.let { add(it) }
            rateLabel?.let { add(it) }
            priceIncludesLabel?.let { add(it) }
            cancellationLabel?.let { add(it) }
        }.joinToString()
    }

    private fun buildRateDetailContentDescription(): String {
        return mutableListOf<String>().apply {
            add(rateDetailsLabel)
            add(rateTitle)
            rateDescription?.let { add(it) }
        }.joinToString()
    }
}

data class OnePageRateCardState(
    private val isFullPrice: Boolean,
    val selectedRate: String?,
    val priceIncludesLabel: String? = null,
    val rateContentDescription: String? = null,
    val rateDetailContentDescription: String? = null,
    val secondaryRate: String? = null,
    val cancellationLabel: String? = null,
    val grandTotal: GrandTotalLabelParts? = null
)
