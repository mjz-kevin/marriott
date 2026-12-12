package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermRules
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel.Companion.TERMS_AND_CONDITIONS_CODE_CF
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel.Companion.TERMS_AND_CONDITIONS_CODE_CP
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel.Companion.TERMS_AND_CONDITIONS_CODE_CPC
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel.Companion.TERMS_AND_CONDITIONS_CODE_RF
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.RateNavEvent
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Displays the rate details for a reservation which includes the following text:
 *      - Property name
 *      - Rate name
 *      - Rate description
 *      - Product terms & conditions
 *
 * The rate details can be displayed from the booking flow and trips tab (ie. Reservation Details page).
 * How this VM is initialized differs depending on which of these flows we are coming from. In the booking
 * flow, the rate details data comes from booking and product details models. See [buildRateDetailsFromBooking]. In trips,
 * we load the rate details data from the trip details and property info models. See [buildRateDetailsFromTrip].
 */
@HiltViewModel
class RateDetailsViewModel @Inject constructor(
    private val tripsRepository: TripsRepository,
    private val propertyRepository: PropertyRepository,
    private val bookingRepository: BookingRepository,
    private val productsRepository: ProductsRepository,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver,
    private val roomRateUtils: RoomRateUtils,
    private val dttBookingUtils: DTTBookingUtils,
    private val authManager: AuthManager,
) : MarriottBaseComposeViewModel<RateDetailsState, RateDetailsEvents, RateDetailsIntent>() {

    private var tripId: String? = null
    private var isRateListScreen: Boolean = false
    private var isQrvMemberRateSignIn = false

    companion object {
        private const val SPACE_STRING = " "
    }

    init {
        viewModelScope.launch {
            authManager.signInStatusFlow.collectLatest {
                if (it is AuthStatus.UserSignedIn && isQrvMemberRateSignIn) {
                    isQrvMemberRateSignIn = false
                    sendEvent(RateDetailsEvents.NavigateToRoomListAndRefreshRates)
                    return@collectLatest
                }
            }
        }
    }

    override fun buildInitialState(): RateDetailsState = RateDetailsState()

    override fun processIntent(intent: RateDetailsIntent) {
        when (intent) {
            is RateDetailsIntent.InitRateDetails -> initRateDetails(
                isTerms = intent.isTerms,
                confirmationNumber = intent.confirmationNumber,
                isRateListScreen = intent.isRateListScreen,
            )

            RateDetailsIntent.OnBackClicked -> onBackClicked()
            RateDetailsIntent.OnRateSelected -> onRateSelected()
            RateDetailsIntent.OnRetryClicked -> buildRateDetails()
        }
    }

    fun onBackClicked() {
        sendEvent(RateDetailsEvents.NavigateBack)
    }

    fun onRateSelected() {
        viewModelScope.launch {
            val bookingModel = bookingRepository.booking().first()
            val nonRoomProducts = if (
                dttBookingUtils.isNRPEligible(
                    bookingModel.propertyCode.orEmpty(),
                    bookingModel.search.numberOfRooms,
                    bookingModel.reservation.isExistingReservation(),
                    bookingModel.search.isGroupEventSearch,
                )
            ) {
                roomRateUtils.getNonRoomProductAddOns(
                    productId = bookingModel.roomRate.getRateProductId().orEmpty(),
                    propertyId = bookingModel.propertyCode.orEmpty(),
                )
            } else {
                emptyList()
            }

            when (
                roomRateUtils.getOnRateSelectedNavEvent(
                    currentState.isMemberRate,
                    currentState.isPointsRate,
                    currentState.pointsRate,
                    nonRoomProducts,
                    qualifiedRateRestriction = currentState.qualifiedRateRestriction,
                )
            ) {
                RateNavEvent.NAVIGATE_TO_MEMBER_RATE -> sendEvent(RateDetailsEvents.NavigateToMemberRate())
                RateNavEvent.NAVIGATE_TO_QRV_MEMBER_RATE -> {
                    isQrvMemberRateSignIn = true
                    sendEvent(RateDetailsEvents.NavigateToMemberRate(isQrvMemberRateSignIn))
                }

                RateNavEvent.NAVIGATE_TO_QRV_EXPLORE_RATE_VERIFICATION_PAGE -> sendEvent(
                    RateDetailsEvents.NavigateToQrvRateVerification(HotelRoomRateRestrictedType.EXPLORE),
                )

                RateNavEvent.NAVIGATE_TO_QRV_CORPORATE_RATE_VERIFICATION_PAGE -> sendEvent(
                    RateDetailsEvents.NavigateToQrvRateVerification(HotelRoomRateRestrictedType.CORPORATE),
                )

                RateNavEvent.NAVIGATE_TO_REVIEW_RESERVATION -> {
                    bookingRepository.saveToDisk(bookingRepository.booking().first())
                    sendEvent(RateDetailsEvents.NavigateToReviewReservation)
                }

                RateNavEvent.NAVIGATE_TO_CUSTOMIZE_YOUR_STAY -> {
                    sendEvent(RateDetailsEvents.NavigateToCustomizeYourStay)
                }

                RateNavEvent.NAVIGATE_TO_WEB -> {
                    showPopupToContinueBookingInBrowser()
                }
            }
        }
    }

    /**
     * @param isRateListScreen when true shows "Rate Details" otherwise shows "Terms & Conditions"
     */
    fun initRateDetails(isTerms: Boolean, confirmationNumber: String?, isRateListScreen: Boolean) {
        tripId = confirmationNumber
        this.isRateListScreen = isRateListScreen

        updateState {
            copy(
                title = if (isTerms) {
                    R.string.TERMS_AND_CONDITIONS_TITLE
                } else {
                    R.string.RATE_TYPE
                },
            )
        }
        buildRateDetails()
    }

    /**
     * Build Rate Details from the Trips Repository if the
     * trips id has been passed into the VM through safeargs,
     * else build rate details using the Booking Repository
     */
    fun buildRateDetails() = viewModelScope.launch {
        tripId?.let {
            buildRateDetailsFromTrip(it)
        } ?: buildRateDetailsFromBooking()
    }

    /**
     * Build rate details from the booking flow.
     */
    private suspend fun buildRateDetailsFromBooking() {
        updateState { copy(isBookingCTAVisible = isRateListScreen, isLoading = true) }

        val booking = bookingRepository.booking().first()
        booking.roomRate.getRateProductId()?.let { productId ->
            val productTerms =
                productsRepository.getProductTerms(productId)
                    .observeProducts().filterTerminalValues().first().value()
                    ?: return@let null

            booking.roomRate.selectedRate?.productRates?.firstOrNull()?.let { rateDetails ->
                val header = booking.search.area.property?.let { property ->
                    RateDetailsHeader(
                        hotelName = property.propertyName,
                        rateName = rateDetails.rateName,
                        rateDescription = rateDetails.rateDescription,
                    )
                }
                buildRateCTA(booking, rateDetails, productTerms, header)
            }
        } ?: run {
            sendEvent(RateDetailsEvents.DisplayErrorMessage)
            return
        }
    }

    /**
     * Build rate CTA section
     */
    private suspend fun buildRateCTA(
        booking: BookingModel,
        rateDetails: RateProduct,
        productTerms: ProductTermsModel,
        header: RateDetailsHeader?,
    ) {
        val isFullPrice = booking.search.includeTaxesAndFees
        val mandatoryFeeLabel = roomRateUtils.getMandatoryFeeLabel(rateDetails)
        val priceData = roomRateUtils.getPriceData(rateDetails, mandatoryFeeLabel, true)
        val isPointsRate = rateDetails.isPointsRate
        val primaryRate = roomRateUtils.getSelectedRate(
            isFullPrice,
            priceData.fullPrice,
            priceData.basePrice,
        )
        val feeLabel = roomRateUtils.getPriceIncludesLabel(
            isFullPrice,
            isPointsRate,
            priceData.secondaryRate,
            mandatoryFeeLabel,
        )

        val numberOfNights = booking.search.getNumberOfStayNights()
        val numberOfNightsString = contentResolver.getQuantityString(
            R.plurals.NIGHTS_PLURAL,
            numberOfNights,
            numberOfNights,
        )
        val date = dateResolver.stayDateFormatter(
            startDate = booking.search.startDate.getOrDefault(),
            endDate = booking.search.endDate.getOrDefault(),
            showYear = false,
        )
        val dateString = "$date ($numberOfNightsString)"

        val infoSections = productTerms.buildRateDetailsInfoSections()

        val rateSectionContentDescription =
            "$dateString, ${primaryRate.orEmpty()} ${priceData.primaryRateLabel.orEmpty()}," +
                " ${priceData.secondaryRate.orEmpty()} ${priceData.secondaryRateLabel.orEmpty()} ${feeLabel.orEmpty()}"

        updateState {
            copy(
                header = header,
                infoSections = infoSections,
                isLoading = false,
                primaryRate = primaryRate,
                secondaryRate = priceData.secondaryRate,
                feeDescription = feeLabel,
                date = dateString,
                primaryRateLabel = if (priceData.secondaryRate == null) {
                    priceData.rateLabel
                } else {
                    priceData.primaryRateLabel
                },
                secondaryRateLabel = priceData.secondaryRateLabel,
                isMemberRate = rateDetails.isMembersOnly,
                isPointsRate = rateDetails.isPointsRate,
                pointsRate = rateDetails.grandTotalPointsRate?.points,
                rateSectionAda = rateSectionContentDescription,
                qualifiedRateRestriction = rateDetails.qualifiedRateRestriction,
            )
        }
    }

    /**
     * Build Rate Details from trips.
     */
    private suspend fun buildRateDetailsFromTrip(confirmationNumber: String) {
        updateState { copy(isLoading = true) }

        listOf(
            tripsRepository.getTrips(
                status = TripStatus.ACTIVE,
            ).observeTrips().filterTerminalValues().first(),
            tripsRepository.getTripDetails(
                confirmationNumber,
            ).observeTrips().filterTerminalValues().first(),
        ).proceedOnSuccess(
            onSuccessCallback = {
                val trip = (it.firstOrNull() as? TripsModel)?.getTripById(confirmationNumber)
                val tripDetails = it.getOrNull(1) as? TripDetailsModel

                if (trip != null && tripDetails != null) {
                    val propertyInfo = propertyRepository.getPropertyInformation(
                        trip.propertyCode,
                    )
                        .observeProperty().filterTerminalValues().first()

                    if (propertyInfo.isSuccess) {
                        val productDetail = tripDetails.productDetails.firstOrNull()
                        val header = propertyInfo.value()?.getLocalizedPropertyName()?.let { propertyName ->
                            RateDetailsHeader(
                                hotelName = propertyName,
                                rateName = productDetail?.rateName.orEmpty(),
                                rateDescription = productDetail?.rateDescription.orEmpty(),
                            )
                        }
                        val infoSections = productDetail?.productTerms?.buildRateDetailsInfoSections().orEmpty()

                        updateState {
                            copy(
                                header = header,
                                infoSections = infoSections,
                                isLoading = false,
                            )
                        }
                    } else {
                        sendEvent(RateDetailsEvents.DisplayErrorMessage)
                    }
                } else {
                    sendEvent(RateDetailsEvents.DisplayErrorMessage)
                }
            },
            onFailureCallback = {
                sendEvent(RateDetailsEvents.DisplayErrorMessage)
            },
        )
    }

    /**
     * Generates the Rate Details info sections from this [ProductTermsModel].
     */
    private fun ProductTermsModel.buildRateDetailsInfoSections(): List<RateDetailsInfoSection> =
        mutableListOf<RateDetailsInfoSection>().apply {
            addAll(productRules.toInfoSections())

            if (verificationRequired) {
                this += RateDetailsInfoSection(
                    title = contentResolver.getString(
                        R.string.WHEN_YOU_CHECK_IN_TERMS_TITLE,
                    ),
                    description = contentResolver.getString(
                        R.string.WHEN_YOU_CHECK_IN_TERMS_DESCRIPTION,
                    ),
                )
            }

            this += RateDetailsInfoSection(
                title = contentResolver.getString(R.string.MODIFY_RESERVATION_LABEL),
                description = contentResolver.getString(R.string.MODIFY_RESERVATION_TEXT),
            )

            val dateFormatter = dateResolver.getDateFormatter(
                R.string.DATE_MONTH_DAY_YEAR_SHORT,
            )

            buildCancellationPolicy(dateFormatter)?.let { description ->
                this += RateDetailsInfoSection(
                    title = contentResolver.getString(R.string.CANCEL_RESERVATION_LABEL),
                    description = description,
                )
            }
        }

    /**
     * Creates info sections for each product term rule.
     * Multi-line descriptions are joined together.
     * Cancellation Policy Rule (CP, CF, CPC) descriptions are handled separately.
     */
    private fun List<ProductTermRules>.toInfoSections(): List<RateDetailsInfoSection> =
        this.mapNotNull { termsRule ->
            termsRule.takeIf { rule ->
                rule.ruleId != TERMS_AND_CONDITIONS_CODE_CP &&
                    rule.ruleId != TERMS_AND_CONDITIONS_CODE_CF &&
                    rule.ruleId != TERMS_AND_CONDITIONS_CODE_CPC
            }?.let {
                val title = if (TERMS_AND_CONDITIONS_CODE_RF == (it.ruleId) && it.ruleDescriptions.isNotEmpty()) {
                    contentResolver.getString(R.string.ADDITIONAL_RATE_INFO)
                } else {
                    it.ruleTitle
                }
                val description = it.ruleDescriptions.joinToString(separator = SPACE_STRING)

                RateDetailsInfoSection(title = title, description = description)
            }
        }

    private suspend fun showPopupToContinueBookingInBrowser() {
        sendEvent(
            RateDetailsEvents.ShowSnackBarToWebView(
                roomRateUtils.getDeepLinkURL(),
                R.string.INSUFFICIENT_POINTS_FOR_REDEMPTION_BOOKING_WINDOW_TITLE_TEXT_SPECIFIC,
            ),
        )
    }
}
