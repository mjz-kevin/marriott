package com.marriott.mrt.v10.core.repositories.upsell

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetRoomUpgradeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AmountFields
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.core.util.ImageConstants.Hosts.toAbsoluteImageUrl
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.services.UpsellGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching room upgrades and building model
 */
class RoomUpgradeBuilder @Inject constructor(
        private val upsellGQLService: UpsellGQLService,
        private val featureFlagRepository: FeatureFlagRepository
) {
    private val tag: String by lazy { RoomUpgradeBuilder::class.java.simpleName }
    private var isMediaFromDac: Boolean = false
    suspend fun build(
            confirmationNumber: String,
            isAuthenticatedUser: Boolean
    ): Either<List<RoomUpgradeModel>, ApiError> = withContext(Dispatchers.IO) {
        isMediaFromDac = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_PROPERTY_MEDIA_DAC)
        return@withContext when (
            val result = upsellGQLService.getRoomUpgrade(
                    confirmationNumber,
                    isAuthenticatedUser,
                    useDacMedia = isMediaFromDac
            )
        ) {
            is Either.Success -> {
                result.value.response?.order?.items?.firstOrNull()?.let { item ->
                    item.buildRoomUpgradeList()?.let { Either.Success(it) }
                } ?: run {
                    Either.Failure(ApiError("No room upgrades available"))
                }
            }

            is Either.Failure -> {
                val apiError = result.reason.toApiError()
                // TODO APP-20214 will replace TLogger with embrace logging
                TLogger.w(tag, "Failed to get room upgrade data : ${apiError.message}")
                Either.Failure(ApiError(apiError.message))
            }
        }
    }

    /**
     * Builds a [RoomUpgradeOptionsModel] for the given tripId.
     * This will fetch available Room Upgrade options for the trip.
     *
     * @param confirmationNumber the tripId
     * @param isAuthenticatedUser true for logged in user
     */
    suspend fun buildRoomUpgradeOptions(
            confirmationNumber: String,
            isAuthenticatedUser: Boolean
    ): Either<RoomUpgradeOptionsModel, ApiError> = withContext(Dispatchers.IO) {
        isMediaFromDac =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_PROPERTY_MEDIA_DAC)
        return@withContext when (
            val result = upsellGQLService.getRoomUpgrade(
                    confirmationNumber,
                    isAuthenticatedUser,
                    useDacMedia = isMediaFromDac
            )
        ) {
            is Either.Success -> {
                result.value.response?.order?.items?.firstOrNull()?.let { item ->
                    item.buildRoomUpgradeList()?.let {
                        Either.Success(
                                RoomUpgradeOptionsModel(
                                        tripId = confirmationNumber,
                                        roomUpgradeOptions = it
                                )
                        )
                    }
                } ?: run {
                    Either.Failure(ApiError("No room upgrades available"))
                }
            }

            is Either.Failure -> {
                val apiError = result.reason.toApiError()
                Either.Failure(ApiError(apiError.message))
            }
        }
    }

    private fun AmountFields.toRatePrice() = this.origin?.currencyFields?.let { origin ->
        this.locale?.currencyFields?.let { locale ->
            RatePrice(
                    originCurrency = origin.currency,
                    localCurrency = locale.currency,
                    originValue = Convert.formatToDecimalPlaces(origin.value.toDouble(), origin.valueDecimalPoint),
                    localValue = Convert.formatToDecimalPlaces(locale.value.toDouble(), locale.valueDecimalPoint),
                    // TODO: MVP+ error handling for this - better understand what the correct value should be
                    // TODO: what does "null" here really mean in terms of how this gets used?
                    code = null,
                    description = null
            )
        }
    }

    private fun AndroidGetRoomUpgradeQuery.Item.buildRoomUpgradeList(): List<RoomUpgradeModel>? =
            upsellConnection?.edges?.mapNotNull { edge ->
                edge?.node?.rates?.let { rates ->
                    val averageNightlyAmountFields: RatePrice? = rates.getNightlyAverageRate()
                    if (averageNightlyAmountFields?.originCurrency != CurrencyType.USD.name) {
                        // Do NOT support any non-USD currencies for Room Upgrade for initial MVP launch.
                        // By returning to the [let] and not the [mapNotNull] it will ONLY
                        // remove the non-USD rates that are returned.
                        return@let null
                    }
                    val originalRate: RatePrice? = getOriginalRate()
                    val grandTotal: RatePrice? = edge.node?.totalPricing?.getGrandTotalRate()
                    val totalTaxesFees: RatePrice? = edge.node?.totalPricing?.getTotalTaxesFeesRate()
                    val subTotal: RatePrice? = edge.node?.totalPricing?.getSubTotalRate()
                    val propertyBasicInfo = property?.onHotel?.basicInformation
                    val edgeBasicInfo = edge.node?.basicInformation
                    val productBasicInfo = product?.onHotelRoom?.basicInformation
                    val description = edgeBasicInfo?.description?.orNull()
                    val productId = edge.node?.productId?.orNull()
                    val requiredFields = listOf(
                            originalRate,
                            averageNightlyAmountFields,
                            grandTotal,
                            totalTaxesFees,
                            subTotal,
                            propertyBasicInfo,
                            edgeBasicInfo,
                            productBasicInfo,
                            description,
                            productId
                    )
                    // TODO: enhance MVP+ error handling + tracking for when data is missing (everything .orEmpty()) below
                    // TODO: some of these fields should either be nullable (if optional)
                    // TODO: OR if all truly non-null then continue to enforce that here
                    if (requiredFields.any { it == null }) {
                        // log warning to embrace when data is missing from room upgrade response
                        CrashReporter.logWarning(
                                title = "Room Upgrade data missing required fields",
                                message = edge.node.toString()
                        )
                        return@mapNotNull null
                    }
                    // NOTE: that for ALL the force unwrap !! operators below
                    // null should NOT be possible here because of above null checks
                    RoomUpgradeModel(
                            // TODO: APP-22358 - imageURL should be nullable, remove the .orEmpty() below
                            imageURL = edge.node?.roomType?.getImage().getOrDefault(),
                            description = description.orEmpty(),
                            rate = averageNightlyAmountFields,
                            originalRate = originalRate!!,
                            rateName = rates.rateName.orEmpty(),
                            roomType = edgeBasicInfo?.type?.id.orEmpty(),
                            roomTypeName = edgeBasicInfo?.name.orEmpty(),
                            productId = productId!!, // null not possible here because of above null check
                            propertyCode = property?.onHotel?.id.orEmpty(),
                            propertyName = propertyBasicInfo?.onHotelBasicInformation?.name.orEmpty(),
                            grandTotalRate = grandTotal!!,
                            totalTaxesFeesRate = totalTaxesFees!!,
                            subTotalRate = subTotal!!,
                            // if missing, assume that this is NOT a member only rate to be LESS restrictive
                            isMembersOnly = edgeBasicInfo?.membersOnly.getOrFalse(),
                            freeCancellationUntil = edgeBasicInfo?.freeCancellationUntil?.toString()?.orNull(),
                            isERS = edgeBasicInfo?.oldRates == false,
                            actualRoomsAvailable = productBasicInfo?.actualRoomsAvailable,
                            numberAvailable = productBasicInfo?.roomsAvailable.getOrDefault()
                    )
                }
            }?.emptyToNull()

    /**
     * Returns the original rate for the reservation that the user has already booked.
     * Used to compare and calculate the price difference to display on the Room Upgrade cards UI.
     */
    private fun AndroidGetRoomUpgradeQuery.Item.getOriginalRate() =
            product?.onHotelRoom?.rates?.rateAmountsByMode?.averageNightlyRatePerUnit
                    ?.amount?.amountFields?.toRatePrice()

    /**
     * Returns the [averageNightlyRatePerUnit]: the average nightly cost for the upgraded room.
     */
    private fun AndroidGetRoomUpgradeQuery.Rates.getNightlyAverageRate(): RatePrice? =
            rateAmountsByMode?.averageNightlyRatePerUnit?.amount?.amountFields?.toRatePrice()
                    .takeIf { it?.originValue?.zeroOrNegativeToNull() != null }

    /**
     * Returns the [grandTotal]: the TOTAL cost of the entire reservation (including T&T)
     */
    private fun AndroidGetRoomUpgradeQuery.TotalPricing.getGrandTotalRate(): RatePrice? =
            rateAmountsByMode?.grandTotal?.amount?.amountFields?.toRatePrice().takeIf {
                it?.originValue?.zeroOrNegativeToNull() != null
            }

    /**
     * Returns the [totalTaxesPerQuantity] - the cost of ALL taxes & fees
     */
    private fun AndroidGetRoomUpgradeQuery.TotalPricing.getTotalTaxesFeesRate(): RatePrice? =
            rateAmountsByMode?.totalTaxesPerQuantity?.amount?.amountFields?.toRatePrice().takeIf {
                it?.originValue?.zeroOrNegativeToNull() != null
            }

    /**
     * Returns the [subTotalPerQuantity] - the TOTAL base cost of the reservation EXCLUDING ALL T&F
     */
    private fun AndroidGetRoomUpgradeQuery.TotalPricing.getSubTotalRate(): RatePrice? =
            rateAmountsByMode?.subTotalPerQuantity?.amount?.amountFields?.toRatePrice().takeIf {
                it?.originValue?.zeroOrNegativeToNull() != null
            }

    private fun AndroidGetRoomUpgradeQuery.RoomType.getImage(): String? = if (isMediaFromDac) {
        photoGallery?.onHotelRoomProductImageConnection?.edges?.firstOrNull()?.node?.imageUrls?.classicHorizontal?.toAbsoluteImageUrl()
    } else {
        photoTour?.metadata?.firstOrNull()?.imageFile
    }

}
