package com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view.adapter_model.EligibleAwardTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.util.Date
import javax.inject.Inject
import kotlin.math.absoluteValue

@HiltViewModel
class EligibleAwardsViewModel @Inject constructor(
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val bookingRepository: BookingRepository,
        private val cartsRepository: CartsRepository,
        private val productsRepository: ProductsRepository,
) : MarriottBaseViewModel<EligibleAwardsState, EligibleAwardsEvents>() {

    companion object {
        private val TAG by lazy { EligibleAwardsViewModel::class.simpleName }
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private var cartId: String? = null
    private var eligibleFNAs: List<FreeNightAwardModel> = emptyList()
    private var isFreeNight: Boolean = false

    private val bookingFlow = bookingRepository.booking()

    init {
        viewModelScope.launch {
            val booking = bookingFlow.first()
            val roomRate = booking.roomRate
            val productId: String = roomRate.getRateProductId() ?: run {
                sendEvent(
                        EligibleAwardsEvents.DisplayErrorMessage(
                                R.string.RESERVATION_REVIEW_MISSING_PRODUCT_ID_ERROR_MESSAGE,
                                true
                        )
                )
                return@launch
            }
            val rateDetails = productsRepository.getProductRateDetails(productId)
                    .observeProducts().filterTerminalValues().first().successValue()
            isFreeNight = rateDetails?.rateSegments?.any { it.isFreeNight }.getOrFalse()
        }
    }

    override fun buildInitialState() = EligibleAwardsState()

    fun onAllAwardsClicked() {
        sendEvent(EligibleAwardsEvents.NavigateToAllAwards)
    }

    fun onAwardClicked(awardIndex: Int) {
        if (!currentState.awardItems.get(awardIndex).awardApplied) {
            if (isFreeNight) {
                sendEvent(
                        EligibleAwardsEvents.DisplayMessage(
                                contentResolver.getString(
                                        R.string.REWARDS_FREE_NIGHT_AWARDS_FORFEIT_MESSAGE
                                )
                        )
                )
            }
        }
        updateState {
            copy(
                    awardItems = currentState.awardItems.mapIndexed { index, item ->
                        if (index != awardIndex) item else item.copy(
                                awardApplied = !item.awardApplied
                        )
                    })
        }
    }

    fun initializeAwardList(list: List<FreeNightAwardModel>, cartID: String) {
        eligibleFNAs = list
        cartId = cartID
        initializeAwardItems()
    }

    fun onDoneClicked() {
        cartId?.let { id ->
            val awardsToApply: List<FreeNightAwardModel> = getCertificatesToApply()

            viewModelScope.launch {
                updateState { copy(isSaveButtonLoading = true) }
                when (
                    cartsRepository.applyCertificatesToCart(
                            cartId = id,
                            certificatesToUse = awardsToApply,
                            booking = bookingFlow.first()
                    )
                ) {
                    is LoadingState.Success -> {
                        handleSuccessfulApplyToCart(awardsToApply)
                    }

                    is LoadingState.Error -> {
                        updateState { copy(isSaveButtonLoading = false) }
                        sendEvent(
                                EligibleAwardsEvents.DisplayErrorMessage(
                                        R.string.RESERVATION_REVIEW_USE_FREE_NIGHT_AWARDS_ERROR,
                                        true
                                )
                        )
                    }

                    is LoadingState.Loading -> {
                        // just wait
                    }
                }
            }
        } ?: run {
            TLogger.e(TAG, "Missing cartId in EligibleAwards screen")
            sendEvent(
                    EligibleAwardsEvents.DisplayErrorMessage(
                            R.string.RESERVATION_REVIEW_FREE_NIGHT_NOT_ELIGIBLE_TEXT, true
                    )
            )
        }
    }

    /**
     * When Certificates are successfully applied to cart update booking model and messages the UI will display
     */
    private suspend fun handleSuccessfulApplyToCart(awardsToApply: List<FreeNightAwardModel>) {
        val booking = bookingFlow.first()
        val numberOfCertsChange =
                awardsToApply.size - booking.reservation.appliedCertificates.size
        // save newly applied FNAs in booking model
        bookingRepository.updateReservation {
            copy(
                    appliedCertificates = awardsToApply
            )
        }

        val successMsgResId: Int? = when {
            numberOfCertsChange > 0 -> R.string.REWARDS_FREE_NIGHT_AWARDS_APPLIED
            numberOfCertsChange < 0 -> R.string.REWARDS_FREE_NIGHT_AWARDS_REMOVED
            else -> null
        }

        // display success message if # certificates applied has changed
        successMsgResId?.let {
            sendEvent(
                    EligibleAwardsEvents.DisplayMessage(
                            contentResolver.getString(
                                    successMsgResId,
                                    numberOfCertsChange.absoluteValue
                            )
                    )
            )
        }

        updateState { copy(isSaveButtonLoading = false) }
        sendEvent(EligibleAwardsEvents.NavigateBack)
    }

    private fun initializeAwardItems() {
        viewModelScope.launch {
            val appliedFNAs = bookingFlow.first().reservation.appliedCertificates
            val awardList = eligibleFNAs.map { award ->
                EligibleAwardTileItem(
                        awardTitle = award.awardTypeDescription,
                        awardCode = award.awardTypeCode,
                        expiry = formatExpirationDate(award.expirationDate),
                        certificateNumber = award.certificateNumber,
                        topOffPointsMessage = award.topOffPoints?.let {
                            contentResolver.getString(
                                    R.string.REWARDS_FREE_NIGHT_TOP_OFF_MESSAGE,
                                    decimalFormatterBigNumber.format(it)
                            )
                        },
                        awardApplied = appliedFNAs.find {
                            it.certificateNumber == award.certificateNumber
                        } != null
                )
            }
            updateState { copy(awardItems = awardList) }
        }
    }

    /**
     * Returns list of certificates that are marked "Redeem" that should be applied to cart
     * when the user saves their changes.
     */
    private fun getCertificatesToApply(): List<FreeNightAwardModel> {
        val certificatesApplied = currentState.awardItems
                .filter { it.awardApplied }.map { it.certificateNumber }
        return eligibleFNAs.filter { certificatesApplied.contains(it.certificateNumber) }
    }

    /**
     * Formats the Date like  "Expires Aug 31, 2022"
     *  */
    private fun formatExpirationDate(expirationDate: Date) =
            String.format(
                    contentResolver.getString(R.string.REWARDS_SUITE_NIGHT_AWARDS_EXPIRATION_DATE),
                    dateResolver.dateToString(expirationDate, R.string.DATE_MONTH_DAY_YEAR_SHORT)
            )
}
