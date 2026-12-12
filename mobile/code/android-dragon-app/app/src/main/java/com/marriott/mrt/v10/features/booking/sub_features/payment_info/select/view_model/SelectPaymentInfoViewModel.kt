package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ProductPaymentMethods
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.formattedExpiryDate
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.order.OrderRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.CardActionTileItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.CoBrandMarketingTileComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.PaymentInfoTileItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.PaymentInfoTileSkeletonItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

private val TAG = SelectPaymentInfoViewModel::class.java.simpleName

@HiltViewModel
class SelectPaymentInfoViewModel @Inject constructor(
    private val authManager: AuthManager,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver,
    private val accertifyRepository: AccertifyRepository,
    private val bookingRepository: BookingRepository,
    private val cartsRepository: CartsRepository,
    private val orderRepository: OrderRepository,
    private val paymentMethodsRepository: PaymentMethodsRepository,
    private val productsRepository: ProductsRepository,
    private val coBrandRepository: CoBrandRepository,
    private val tripsRepository: TripsRepository,
    private val analytics: SelectPaymentInfoAnalytics,
) : MarriottBaseComposeViewModel<SelectPaymentInfoState, SelectPaymentInfoEvents, SelectPaymentInfoIntent>(
    baseAnalytics = analytics,
) {

    private val paymentMethodsFlow = paymentMethodsRepository.customerPaymentMethods
        .observePaymentMethods().filterTerminalValues()
    private val bookingFlow = bookingRepository.booking()

    private var productExtras: ProductExtrasModel? = null
    private val productExtrasCall: Deferred<ProductExtrasModel?> = viewModelScope.async {
        bookingFlow.first().let {
            val productId = it.roomRate.getRateProductId()
            val propertyCode = it.propertyCode

            return@async if (productId == null || propertyCode == null) {
                null
            } else {
                productsRepository.getProductExtras(
                    productId = productId,
                    propertyId = propertyCode,
                ).observeProducts().filterTerminalValues().first().value()
            }
        }
    }

    var shouldNavigateBackToTrips: Boolean = false

    init {
        if (authManager.customerIdOrEmpty.isNotEmpty()) {
            viewModelScope.launch {
                combine(paymentMethodsFlow, bookingFlow) { paymentMethods, booking ->
                    Pair(paymentMethods, booking)
                }.collectLatest { (paymentMethods, booking) ->
                    val paymentMethodsValue = paymentMethods.value()
                    if (paymentMethods.isSuccess && paymentMethodsValue != null) {
                        processPaymentInfo(
                            paymentMethods = paymentMethodsValue,
                            booking = booking,
                        )
                    } else {
                        sendEvent(
                            SelectPaymentInfoEvents.DisplayErrorMessage(
                                errorMessage = contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                                navigateBack = true,
                            ),
                        )
                    }
                }
            }
            initializeMarketingTile()
        } else {
            TLogger.e(TAG, "User is NOT signed in. Navigating back.")
            sendEvent(SelectPaymentInfoEvents.NavigateBack)
        }
    }

    override fun buildInitialState(): SelectPaymentInfoState = SelectPaymentInfoState(
        listItems = listOf(
            PaymentInfoTileSkeletonItem(),
            PaymentInfoTileSkeletonItem(hideDivider = true),
            CardActionTileItem(),
        ),
    )

    override fun processIntent(intent: SelectPaymentInfoIntent) {
        when (intent) {
            SelectPaymentInfoIntent.OnBackClick -> sendEvent(SelectPaymentInfoEvents.NavigateBack)
            SelectPaymentInfoIntent.OnSaveClick -> onSaveClicked()
            SelectPaymentInfoIntent.OnAddCardClick -> sendEvent(SelectPaymentInfoEvents.NavigateToAddPaymentInfo)
            SelectPaymentInfoIntent.ScrollToTopComplete -> updateState { copy(scrollToTop = false) }
            is SelectPaymentInfoIntent.OnPaymentMethodSelected -> onPaymentMethodSelected(intent.id)
            is SelectPaymentInfoIntent.OnEditPaymentMethod -> sendEvent(
                SelectPaymentInfoEvents.NavigateToEditPaymentInfo(intent.id),
            )

            is SelectPaymentInfoIntent.OnDeletePaymentMethod -> deleteCardFromProfile(intent.id)
            is SelectPaymentInfoIntent.OnCoBrandTileClick -> sendEvent(
                SelectPaymentInfoEvents.NavigateToCoBrandWebView(intent.destinationUrl),
            )
        }
    }

    private fun onPaymentMethodSelected(id: String) {
        updateState { copy(selectedPaymentMethodId = id) }
    }

    private fun deleteCardFromProfile(id: String) {
        viewModelScope.launch {
            generateAccertifyAndAuthIds()

            val model = bookingRepository.booking().first().reservation
            paymentMethodsRepository.deletePaymentMethod(
                paymentMethodId = id,
                accertifyId = model.accertifyTransactionId,
                inAuthId = model.inAuthTransactionId,
            ).collect {
                when (it) {
                    is LoadingState.Loading -> Unit
                    is LoadingState.Success -> setSelectedCardToPreferred(id)
                    is LoadingState.Error -> {
                        TLogger.e(TAG, it.error?.message)
                        sendEvent(
                            SelectPaymentInfoEvents.DisplayErrorMessage(
                                it.error?.message.getOrDefault(
                                    "This payment method could not be deleted at this time.",
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }

    fun initializeBookingFromReservation(confirmationNumber: String) {
        sendEvent(SelectPaymentInfoEvents.DisplayFullScreenProgressLoader(true))
        shouldNavigateBackToTrips = true
        viewModelScope.launch {
            bookingRepository.createDeepLinkBookingModelFromTrip(confirmationNumber).collect {
                when (it) {
                    is LoadingState.Success -> {
                        sendEvent(SelectPaymentInfoEvents.DisplayFullScreenProgressLoader(false))
                    }

                    is LoadingState.Error -> {
                        sendEvent(
                            SelectPaymentInfoEvents.DisplayErrorMessage(
                                errorMessage = contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                                navigateBack = true,
                            ),
                        )
                    }

                    is LoadingState.Loading -> Unit
                }
            }
        }
    }

    private fun onSaveClicked() = viewModelScope.launch {
        val booking: BookingModel = bookingRepository.booking().first()

        getSelectedPaymentMethodId()?.let {
            bookingRepository.updateReservation { copy(paymentMethodId = it) }

            if (booking.reservation.isExistingReservation() && shouldNavigateBackToTrips) {
                modifyReservationPaymentInfo()
            } else {
                sendEvent(SelectPaymentInfoEvents.OnSaveSelection)
            }
        } ?: run {
            sendEvent(
                SelectPaymentInfoEvents.DisplayErrorMessage(
                    errorMessage = contentResolver.getString(R.string.MANAGE_PAYMENT_SELECTION_INVALID),
                ),
            )
        }
    }

    private fun getSelectedPaymentMethodId(): String? {
        val selectedId = currentState.selectedPaymentMethodId
        val selectedTile = selectedId?.let { id ->
            currentState.listItems
                .filterIsInstance<PaymentInfoTileItem>()
                .firstOrNull { it.id == id }
        }
        return selectedId?.takeIf {
            selectedTile != null && !selectedTile.isExpired && selectedTile.isAcceptedAtProperty
        }
    }

    private suspend fun setSelectedCardToPreferred(paymentMethodId: String) {
        val booking = bookingRepository.booking().first()
        if (booking.reservation.paymentMethodId == paymentMethodId) {
            val preferredId = if (authManager.customerIdOrEmpty.isNotEmpty()) {
                paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
                    .filterSuccessfulValues()
                    .first().paymentMethods.firstOrNull(UserPaymentMethodModel::isPreferred)?.id
            } else {
                null
            }
            bookingRepository.updateReservation { copy(paymentMethodId = preferredId) }
            updateState { copy(selectedPaymentMethodId = preferredId) }
        }
    }

    private suspend fun processPaymentInfo(
        paymentMethods: PaymentMethodsModel,
        booking: BookingModel,
    ) {
        val acceptedCardTypes: List<CreditCardType>? =
            cartsRepository.cartFlow.firstOrNull()?.paymentInfo?.acceptedCardTypes
                ?: getProductExtras()?.paymentInfo?.acceptedCardTypes

        val paymentTiles = paymentMethods.toTileItems(acceptedCardTypes)
        val trailingItems = currentState.listItems.filter {
            it !is PaymentInfoTileSkeletonItem && it !is PaymentInfoTileItem
        }
        updateState {
            copy(
                listItems = paymentTiles + trailingItems,
                selectedPaymentMethodId = booking.reservation.paymentMethodId,
            )
        }
        delay(100)
        updateState { copy(scrollToTop = true) }
    }

    private fun PaymentMethodsModel.toTileItems(
        acceptedCardTypes: List<CreditCardType>?,
    ): List<PaymentInfoTileItem> = paymentMethods.mapIndexed { index, model ->
        val isLastItem = paymentMethods.size - 1 == index
        val isAcceptedAtProperty = acceptedCardTypes?.contains(model.creditCardType).getOrTrue()

        PaymentInfoTileItem(
            id = model.id,
            typeIconResId = CreditCardType.getLogoResConsideringCoBrand(
                code = model.issuerType,
                isCoBrand = model.isCoBrand,
            ),
            cardType = contentResolver.getString(
                id = CreditCardType.getCardNameFromCode(model.issuerType),
            ),
            cardNumber = model.formattedLastFourDigits,
            cardLabel = model.getCardLabel(),
            isExpired = model.isExpired(),
            isAcceptedAtProperty = isAcceptedAtProperty,
            expiringDate = if (model.isExpiring()) {
                model.formattedExpiryDate(formatter = dateResolver.getDateFormatter(R.string.DATE_CARD_EXPIRY))
            } else {
                null
            },
            hideDivider = isLastItem,
        )
    }

    private suspend fun getProductExtras(): ProductExtrasModel? {
        if (productExtras == null) {
            productExtras = productExtrasCall.await()
        }
        return productExtras
    }

    private suspend fun generateAccertifyAndAuthIds() {
        val booking = bookingRepository.booking().first()

        when {
            booking.search.startDate == null -> {
                TLogger.e(
                    tag = TAG,
                    message = "generateAccertifyAndAuthIds: null start date",
                )
                sendEvent(
                    SelectPaymentInfoEvents.DisplayErrorMessage(
                        errorMessage = contentResolver.getString(R.string.BOOKING_SELECT_DATES_TEXT),
                    ),
                )
            }

            booking.search.area.property?.propertyCode == null -> {
                TLogger.e(TAG, "generateAccertifyAndAuthIds: null property code")
                sendEvent(
                    SelectPaymentInfoEvents.DisplayErrorMessage(
                        errorMessage = contentResolver.getString(R.string.BOOKING_SELECT_LOCATION_TEXT),
                    ),
                )
            }

            else -> {
                accertifyRepository.requestTransactionIDsForBookingFlow(
                    inAuthTransactionId = booking.reservation.inAuthTransactionId,
                    accertifyTransactionId = booking.reservation.accertifyTransactionId,
                    propertyMarshaCode = booking.search.area.property.propertyCode,
                    startDate = booking.search.startDate.getOrDefault(),
                    orderRevisionNumber = booking.reservation.confirmation?.orderRevisionNumber,
                ).let {
                    bookingRepository.updateReservation {
                        copy(
                            inAuthTransactionId = it.first,
                            accertifyTransactionId = it.second,
                        )
                    }
                }
            }
        }
    }

    private suspend fun modifyReservationPaymentInfo() {
        sendEvent(SelectPaymentInfoEvents.DisplayFullScreenProgressLoader(true))
        val booking: BookingModel = bookingRepository.booking().first()

        val isPayment: Boolean =
            cartsRepository.cartFlow.firstOrNull()?.paymentInfo?.paymentMethods?.firstOrNull {
                ProductPaymentMethods.ccPaymentTypes.contains(it.id)
            }?.asPayment ?: getProductExtras()?.paymentInfo?.paymentMethods
                ?.firstOrNull { ProductPaymentMethods.ccPaymentTypes.contains(it.id) }
                ?.asPayment.getOrFalse()

        val modifyResponse = orderRepository.modifyTripPaymentMethod(
            booking = booking,
            isAdvancePayment = isPayment,
            paymentMethodId = getEncodedPaymentData(
                reservation = booking.reservation,
            ).getOrDefault(booking.reservation.paymentMethodId),
        )

        if (modifyResponse.isSuccess) {
            bookingRepository.updateReservation { copy(confirmation = modifyResponse.value()) }
            booking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber?.let {
                tripsRepository.forceRefreshTripDetails(it)
            }
            paymentMethodsRepository.clearTemporaryPaymentMethod()
            sendEvent(SelectPaymentInfoEvents.DisplayFullScreenProgressLoader(false))
            sendEvent(SelectPaymentInfoEvents.DisplayMessage(R.string.MODIFY_BOOKING_PAYMENT_SUCCESS))
            sendEvent(SelectPaymentInfoEvents.OnSaveSelection)
        } else {
            TLogger.e(
                tag = TAG,
                message = "Failed to modify payment info for reservation: ${booking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber}",
            )
            sendEvent(SelectPaymentInfoEvents.DisplayFullScreenProgressLoader(false))
            sendEvent(
                SelectPaymentInfoEvents.DisplayErrorMessage(
                    errorMessage = contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                ),
            )
        }
    }

    private suspend fun getEncodedPaymentData(
        reservation: ReservationModel,
    ) = suspendCancellableCoroutine {
        viewModelScope.launch {
            val actualPaymentMethodId = if (reservation.isUsingTemporaryPaymentMethod()) {
                paymentMethodsRepository.temporaryPaymentMethod.first()?.paymentMethods?.firstOrNull()?.id
            } else {
                val customerPaymentMethodsResponse = paymentMethodsFlow.first()
                if (customerPaymentMethodsResponse.isSuccess) {
                    customerPaymentMethodsResponse.value()
                        ?.paymentMethods
                        ?.firstOrNull { paymentMethod -> paymentMethod.id == reservation.paymentMethodId }
                        ?.encodedPaymentData
                } else {
                    null
                }
            }
            it.resume(actualPaymentMethodId)
        }
    }

    private fun initializeMarketingTile() = viewModelScope.launch {
        coBrandRepository.loadCoBrandMarketingTile(
            target = TargetMbox.SelectPaymentInfo.SELECT_PAYMENT_INFO_CREDIT_CARD,
            analytics = analytics,
        ) { tile ->
            tile.destinationUrl?.run {
                if (this.isNotEmpty()) {
                    sendEvent(SelectPaymentInfoEvents.NavigateToCoBrandWebView(this))
                }
            }
        }.value()?.let { tile ->
            updateState {
                copy(
                    listItems = currentState.listItems
                        .filter { it !is PaymentInfoTileSkeletonItem } +
                        listOf(CoBrandMarketingTileComposeItem(tile)),
                )
            }
        }
    }
}
