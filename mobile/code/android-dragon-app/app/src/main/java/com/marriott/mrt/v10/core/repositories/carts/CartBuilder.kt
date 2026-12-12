package com.marriott.mrt.v10.core.repositories.carts

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.carts.get.request.GetCartsByIdRequest
import com.marriott.mrt.core.network.services.carts.get.response.GetCartsByIdResponse
import com.marriott.mrt.core.network.services.carts.patch.request.ExtendCartSessionRequest
import com.marriott.mrt.core.network.services.carts.post.request.EditCartRequest
import com.marriott.mrt.core.network.services.carts.post.request.EditCartRequestBodyParams
import com.marriott.mrt.core.network.services.carts.post.request.PostCartsRequest
import com.marriott.mrt.core.network.services.carts.post.request.PostCartsRequestBodyParams
import com.marriott.mrt.core.network.services.carts.post.request.RoomPreference
import com.marriott.mrt.core.network.services.carts.post.response.Certificate
import com.marriott.mrt.core.network.services.carts.post.response.EditCartResponse
import com.marriott.mrt.core.network.services.carts.post.response.Items
import com.marriott.mrt.core.network.services.carts.post.response.MatchingCertificate
import com.marriott.mrt.core.network.services.carts.post.response.PostCartsResponse
import com.marriott.mrt.core.network.services.products.response.AddOns
import com.marriott.mrt.core.network.services.trips.response.total_pricing.Fee
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getDefaultChargeRate
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getDefaultServiceCharge
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getGrandTotalRate
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getGrandTotalTaxesFees
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getSubTotalRate
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getTotalPointCostWithCertificates
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getTotalRatePoint
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.networking.cart.DeleteCartRequest
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.CertificateMatchType
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.toRoomAddOn
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.NetworkExtensions.asApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.asApiErrorWithField
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.HousekeepingUtils
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.isHouseKeepingAddOn
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.NUA_SPECIAL_CODE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject
import kotlin.collections.emptyMap

/**
 * Makes any Carts related network calls to the eAPI backend.
 */
// TODO: APP-41395: remove this when we clean up the eAPI logic after DTT migration complete
@Deprecated("Remove when DTT Carts migration is complete")
class CartBuilder @Inject constructor(
        private val authManager: AuthManager,
        private val dateResolver: MRTDateResolver,
        private val userRepository: UserRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        propertyRepository: PropertyRepository,
        contentResolver: MRTContentResolver
) {
    private val TAG: String by lazy { this.javaClass.name }

    private val housekeepingUtils: HousekeepingUtils = HousekeepingUtils(
            propertyRepository,
            contentResolver
    )

    /**
     * Make an eAPI request to create the cart (POST).
     *
     * If the user is searching with points, will also check for eligible FNAs then
     * immediately edit the cart to "turn off" FNAs.
     */
    suspend fun buildCreateCart(
            booking: BookingModel
    ): Either<CartTotalPricingMetaData, ApiError> = withContext(Dispatchers.IO) {
        val productId = booking.roomRate.getRateProductId().orEmpty()
        val bodyParams: PostCartsRequestBodyParams =
                generateCreateCartBodyParams(productId, booking)

        val postCartsRequest = PostCartsRequest.Builder(null)
                .addBodyParams(bodyParams)
                .build()

        val postCartResponse = fetchRequest<NetworkResponse>(postCartsRequest)

        if (postCartResponse.isHttpStatusCodeSuccess && postCartResponse is PostCartsResponse) {
            // CNAPP-3399 CNAPP-4307 Only treat API_ERROR_GUEST_NOT_AUTHORIZED_FIELD as failure
            postCartResponse.warnings?.firstOrNull { it.field == API_ERROR_GUEST_NOT_AUTHORIZED_FIELD }?.let {
                return@withContext Either.Failure(
                    ApiError(
                        message = it.message,
                        code = null,
                        httpStatus = null,
                        system = null,
                        field = it.field,
                    )
                )
            }

            val eligibleFNAs = postCartResponse.matchingCertificates.toFNAList()

            // if a new cart was just created to fetch eligible FNAs
            // submit PATCH cart to turn off certificates until user chooses to apply one
            if (bodyParams.isCertificateOptionEnabled) {
                buildUpdateCartCertificates(
                        cartId = postCartResponse.id,
                        certificatesToUse = emptyList(),
                        eligibleFNAs = eligibleFNAs
                ).takeIf { it.isFailure }?.let {
                    val message = (it as? Either.Failure)?.reason?.message
                    // log error in case of failure but do NOT block cart flow
                    TLogger.e(TAG, message)
                }
            }

            return@withContext Either.Success(postCartResponse.toCartMetaData(eligibleFNAs))
        }

        return@withContext Either.Failure(postCartResponse.asApiErrorWithField())
    }

    /**
     * eAPI: POST v2/carts/<cartId>/items/<itemId>/total-pricing
     *
     * Fetches the total pricing data related to the cart.
     * Called right after a successful create or edit cart call.
     *
     * @param itemId always hard coded to a value of 1 for eAPI
     *                  corresponds to the lineItemId of the cart, to the backend
     */
    suspend fun buildCartsTotalPricing(
            cartId: String,
            itemId: Int,
            eligibleFNAs: List<FreeNightAwardModel>,
            addOns: Map<String, List<RoomAddOn>>,
            nonRoomProducts: Map<String, List<NonRoomProduct>>,
    ): Either<CartModel, ApiError> = withContext(Dispatchers.IO) {
        val totalPricingRequest = GetCartsByIdRequest.Builder(null).apply {
            setProductId(cartId)
            setItemId(itemId)
        }.build()

        val response = fetchRequest<NetworkResponse>(totalPricingRequest)
        return@withContext when {
            response.isHttpStatusCodeSuccess && response is GetCartsByIdResponse -> {
                Either.Success(processCartResponse(cartId, response, eligibleFNAs, addOns, nonRoomProducts))
            }

            else -> Either.Failure(response.asApiError())
        }
    }

    /**
     * Make an API call to edit an existing cart and apply the [certificatesToUse],
     * or if list is empty, turn OFF the certificates the user may have previously queried for.
     *
     * @param cartId cart id to update certificate choice
     * @param certificatesToUse list of certificates that the user has chosen to use for reservation
     * @param eligibleFNAs list of all eligible FNAs even if user has not chosen to use for reservation
     *
     * @return edit cart response on successful edit cart (POST v2/carts)
     */
    suspend fun buildUpdateCartCertificates(
            cartId: String,
            certificatesToUse: List<FreeNightAwardModel>,
            eligibleFNAs: List<FreeNightAwardModel>,
    ): Either<CartTotalPricingMetaData, ApiError> = withContext(Dispatchers.IO) {
        val postCartsRequestBodyParams = EditCartRequestBodyParams.Builder().apply {
            val enableCertificateOption = certificatesToUse.isNotEmpty()
            setCertificateOption(enableCertificateOption)

            if (certificatesToUse.isNotEmpty()) {
                setCertificates(certificatesToUse.map { it.toCertificate() })
            }

            setFNATopOffOption(enableCertificateOption)
        }.build()

        val editCartRequest = EditCartRequest.Builder(null)
                .addBodyParams(postCartsRequestBodyParams)
                .setCartId(cartId)
                .build()

        return@withContext fetchRequest<EditCartResponse>(editCartRequest)
                .mapToEither("Failed to update cart certificates") {
                    it.toCartMetaData(eligibleFNAs)
                }
    }

    /**
     * Make an eAPI call to edit an existing cart and apply the desired add-ons.
     */
    suspend fun buildUpdateCartAddOns(
            booking: BookingModel,
            existingCart: CartModel
    ): Either<CartTotalPricingMetaData, ApiError> = withContext(Dispatchers.IO) {
        val postCartsRequestBodyParams = EditCartRequestBodyParams.Builder().apply {
            setProductId(booking.roomRate.getRateProductId())
            setQuantity(booking.search.numberOfRooms)
            authManager.customerId?.let {
                setConsumerId(it)
            }
            setLineItem(1)
            setAddOns(booking.toApiReadyAddOns())
            val enableCertificateOption = booking.reservation.appliedCertificates.isNotEmpty()
            setCertificateOption(enableCertificateOption)
            setFNATopOffOption(enableCertificateOption)
            setCertificates(booking.reservation.appliedCertificates.map { it.toCertificate() })
        }.build()

        val editCartRequest = EditCartRequest.Builder(null)
                .addBodyParams(postCartsRequestBodyParams)
                .setCartId(existingCart.id)
                .build()

        val editCartResponse = fetchRequest<EditCartResponse>(editCartRequest)

        return@withContext if (editCartResponse.isHttpStatusCodeSuccess) {
            Either.Success(editCartResponse.toCartMetaData(existingCart.eligibleFNAs))
        } else {
            Either.Failure(editCartResponse.asApiError())
        }
    }

    /**
     * Make API call to extend the cart session, largely used to extend the cart session for instant
     * credit card offers.
     */
    suspend fun buildExtendCart(cartId: String): Either<Unit, ApiError> = withContext(
            Dispatchers.IO
    ) {
        val extendCartSessionRequest = ExtendCartSessionRequest.Builder(null)
                .setCartId(cartId)
                .build()

        fetchRequest<NetworkResponse>(extendCartSessionRequest).mapToEither(null) {}
    }

    /**
     * Delete the cart using eAPI call and release all of the products it may be holding.
     *
     * @param cartId - id of the cart that should be deleted
     */
    suspend fun buildDeleteCart(cartId: String): Either<Unit, ApiError> = withContext(
            Dispatchers.IO
    ) {
        val deleteRequest = DeleteCartRequest.Builder().setCartId(cartId).build()

        return@withContext fetchRequest<NetworkResponse>(deleteRequest).mapToEither(null) {}
    }

    /**
     * Note that [lineItemIds] and [lineItemGroupId] are hard coded to a value of 1
     * and [nightlyRates] to empty list for eAPI
     * but NOT actually used / consumed downstream for Cart/ Order / Modify flows until DTT.
     */
    private fun processCartResponse(
            cartId: String,
            response: GetCartsByIdResponse,
            eligibleFNAs: List<FreeNightAwardModel>,
            addOns: Map<String, List<RoomAddOn>>,
            nonRoomProducts: Map<String, List<NonRoomProduct>>,
    ): CartModel = CartModel(
            id = cartId, // cannot use response.id because it might come with "-1/total-pricing" suffixed
            lineItemGroupId = "1", // see KDoc
            lineItemIds = listOf("1"), // see KDoc
            fees = response.feeList.mapNotNull { it.getRatePrice() },
            totalTaxesAndFees = response.rateAmountsList.getGrandTotalTaxesFees(),
            grandTotalPointsRate = response.rateAmountsList?.getTotalRatePoint(),
            totalPointsCostWithCertsRate = response.rateAmountsList?.getTotalPointCostWithCertificates(),
            grandTotalRate = response.rateAmountsList.getGrandTotalRate(),
            subTotalRate = response.rateAmountsList.getSubTotalRate(),
            defaultCharge = response.rateAmountsList.getDefaultChargeRate(),
            defaultServiceCharge = response.rateAmountsList.getDefaultServiceCharge(),
            additionalContent = response.additionalContentList,
            eligibleFNAs = eligibleFNAs,
            roomAddons = addOns,
            nonRoomProducts = nonRoomProducts,
            nightlyRates = emptyList(), //This will be empty for eAPI this is only needed for DTT
            paymentInfo = null //This will be null for eAPI only needed for DTT
    )

    private fun Fee.getRatePrice(): RatePrice? = rateAmountsList.getOrNull(0)?.amount?.let {
        RatePrice(
                originCurrency = it.originCurrency.orEmpty(),
                localCurrency = it.localeCurrency.orEmpty(),
                originValue = Convert.formatToDecimalPlaces(
                        it.originValue,
                        it.originValueDecimalPoint
                ),
                localValue = Convert.formatToDecimalPlaces(
                        it.localeValue,
                        it.localeValueDecimalPoint
                ),
                code = this.costType.code,
                description = this.costType.description
        )
    }

    private fun List<MatchingCertificate>.toFNAList(): List<FreeNightAwardModel> = this.flatMap {
        it.certificates?.map { cert ->
            val topOffCert = it.topOffCertificates.firstOrNull { topOffCert ->
                topOffCert.associatedCertificateNumber == cert.certificateNumber
            }
            cert.toFreeNightAward(topOffCert?.points)
        }.orEmpty()
    }

    private fun Certificate.toFreeNightAward(
            topOffCertPoints: Int?
    ): FreeNightAwardModel = FreeNightAwardModel(
            matchType = CertificateMatchType.getValue(this.matchType.code),
            certificateKey = this.certificateKey,
            certificateNumber = this.certificateNumber,
            benefitKey = this.benefitKey,
            _issueDate = dateResolver.genericDateParse(this.issueDate)?.time ?: Date().time,
            _expirationDate = dateResolver.genericDateParse(this.expirationDate)?.time
                    ?: Date().time,
            isCancellable = this.cancellable,
            awardTypeCode = this.awardType.code,
            awardTypeDescription = this.awardType.description,
            typeCode = this.types.firstOrNull()?.code,
            typeDescription = this.types.firstOrNull()?.description,
            points = this.points,
            topOffPoints = topOffCertPoints,
            numberOfNights = this.numberOfNights
    )

    /**
     * A list with the refund NUA add-on ("N2") if this is a modify booking flow and if it currently
     * exists.
     * This list will be empty for a regular, new reservation Booking flow. (APP-36509)
     *
     * @return Needed to fix an issue with NUAs not being refunded to users when they modify their trips.
     */
    private suspend fun BookingModel.getTripsFixesAddOns(): List<RoomPreference> =
            if (this.reservation.isExistingReservation() &&
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_MODIFY_TRIP_NUA_REFUND_FEATURE
                )
            ) {
                this.reservation.confirmation?.oldRoomAddOns?.firstOrNull { it.id == NUA_SPECIAL_CODE }
                        ?.let {
                            listOf(it.toRoomPreference())
                        }.orEmpty()
            } else {
                emptyList() // do NOT add anything
            }

    /**
     * @return the list of API ready [RoomPreference] (add-ons) for the Cart Request.
     */
    private suspend fun BookingModel.toApiReadyAddOns() =
            this.reservation.roomAddOns.toRoomPreferences() +
                    this.getHousekeepingRoomPreferences() +
                    this.getTripsFixesAddOns()

    /**
     * Convert from [RoomAddOn] to API ready add-on [RoomPreference] for the Cart request.
     */
    private fun RoomAddOn.toRoomPreference() = RoomPreference(
            this.id,
            this.startDate,
            this.endDate,
            this.ordinal
    )

    /**
     * @return The list of [RoomPreference] add-ons (excluding housekeeping) for submission in the Cart request.
     */
    private fun List<RoomAddOn>.toRoomPreferences(): List<RoomPreference> {
        return filterNot {
            // filter out bed add-ons (not supported by API)
            it.categoryCode == RoomPreferenceCategory.BED.id ||
                    // filter out housekeeping add-ons since they're being added separately
                    isHouseKeepingAddOn(it.id)
        }.map {
            it.toRoomPreference()
        }
    }

    /**
     * @return The Housekeeping Add-Ons based on the Plan Type offered at the property, if available.
     * Does NOT include the fake add-ons used for display.
     */
    private fun BookingModel.getHousekeepingRoomPreferences(): List<RoomPreference> =
            housekeepingUtils.getApiReadyAddOns(this).map { it.toRoomPreference() }

    private fun EditCartResponse.toCartMetaData(eligibleFNAs: List<FreeNightAwardModel>) =
            CartTotalPricingMetaData(
                    id = id,
                    listSize = itemsList.size,
                    eligibleFNAs = eligibleFNAs,
                    addOns = itemsList.toAddons(),
                    nonRoomProducts = emptyMap(),
            )

    private fun PostCartsResponse.toCartMetaData(eligibleFNAs: List<FreeNightAwardModel>) =
            CartTotalPricingMetaData(
                    id = id,
                    listSize = itemsList.size,
                    eligibleFNAs = eligibleFNAs,
                    addOns = itemsList.toAddons(),
                    nonRoomProducts = emptyMap(),
            )

    private suspend fun generateCreateCartBodyParams(
            productId: String,
            booking: BookingModel
    ): PostCartsRequestBodyParams =
            PostCartsRequestBodyParams.Builder().apply {
                setProductId(productId)
                setQuantity(booking.search.numberOfRooms)
                authManager.customerId?.let {
                    setConsumerId(it)
                }
                setLineItem(1)

                setAddOns(booking.toApiReadyAddOns())

                val isSignIn = authManager.customerId != null
                val hasCertificates =
                        userRepository.rewards.observeUser().filterTerminalValues().first()
                                .value()?.certificates?.details?.size.isGreaterThan(0) == true
                val isBookingWithPoints = booking.isBookingWithPoints()
                val isMultiRoom = booking.search.isMultiRoom()
                val isFlagEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.FREE_NIGHT_AWARDS
                )
                val enableCertificationOption =
                        isSignIn && hasCertificates && isBookingWithPoints && !isMultiRoom && isFlagEnabled
                // setting this flag in the request is how we determine if the user has eligible FNAs on their account for this cart
                setCertificateOption(enableCertificationOption)
                setFNATopOffOption(enableCertificationOption)
                setCertificates(emptyList()) // no certificates on initial cart creation

                if (booking.reservation.isExistingReservation()) {
                    setConfirmationNumber(
                            booking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber
                    )
                }
            }.build()
}

/**
 * Converts from List<AddOns> to List<RoomAddOn>.
 */
fun List<AddOns>?.toRoomAddOnsList(): List<RoomAddOn> =
        this?.mapNotNull { it.toRoomAddOn() }.orEmpty()

/**
 * Helper function to map lineItems to addOns
 * associate transforms the list to a map by iterating over each element
 * and creating a key-value pair
 */
private fun List<Items>.toAddons() = this.associate { item ->
    item.lineItem.toString() to item.addOnsList.toRoomAddOnsList()
}
