package com.marriott.mrt.v10.core.repositories.rooms_rates

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductRoomType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.model_requests.search_result_model.RateType
import com.marriott.mrt.core.network.request.IncludeParam
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.common.models.Attributes
import com.marriott.mrt.core.network.services.common.models.RateAmount
import com.marriott.mrt.core.network.services.products.request.ProductsRequest
import com.marriott.mrt.core.network.services.products.request.ProductsRequestBodyParams
import com.marriott.mrt.core.network.services.products.response.ProductsAttributes
import com.marriott.mrt.core.network.services.products.response.ProductsAvailabilityAttributes
import com.marriott.mrt.core.network.services.products.response.ProductsRates
import com.marriott.mrt.core.network.services.products.response.ProductsResponse
import com.marriott.mrt.core.network.services.rate_types.request.RateTypeRequest
import com.marriott.mrt.core.network.services.trips.response.basic_information.ProductsBasicInformation
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getGrandTotalRate
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getGrandTotalTaxesFees
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getMandatoryFees
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getRatePoint
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getSubTotalRate
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getTotalRatePoint
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.toRateProductAmount
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.toRateSegment
import com.marriott.mrt.v10.core.persistence.models.room_product.CashRate
import com.marriott.mrt.v10.core.persistence.models.room_product.MixedRate
import com.marriott.mrt.v10.core.persistence.models.room_product.PointsRate
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.TaxesFeesRate
import com.marriott.mrt.v10.core.persistence.models.room_product.sortedByAscPrice
import com.marriott.mrt.v10.core.persistence.models.room_product.toQualifiedRateRestriction
import com.marriott.mrt.v10.core.persistence.models.room_product.toRoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.AvailableRoomsModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository.Companion.invalidDateErrorCodes
import com.marriott.mrt.v10.core.util.NetworkExtensions.asApiError
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_EXCLUSIVE
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS_SAVERS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_REDEMPTION
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.PACKAGE_RATES
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@Deprecated("Remove when DTT Modify migration is complete")
class RoomRateBuilder @Inject constructor(
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
) {
    /**
     * Method for building available rooms.
     * Returns back available rooms based on the provided booking model search criteria
     */
    suspend fun buildAvailableRooms(
        search: SearchModel,
    ): Either<AvailableRoomsModel, ApiError> =
        buildRoomRatesEApi(search = search).mapSuccess {
            AvailableRoomsModel(
                searchKey = search.searchSessionKey(),
                rooms = it.sortedByAscPrice()
            )
        }

    /**
     * Code below is for eAPI it can be removed when DTT is completed and eAPI is retired
     */
    private suspend fun buildRoomRatesEApi(
            search: SearchModel,
    ): Either<List<RoomProductModel>, ApiError> = withContext(Dispatchers.IO) {
        val includeParams = IncludeParam.Builder().setIncludeParamList(
                listOf(
                        ProductsRequest.INCLUDE_AVAILABILITY_ATTRIBUTES,
                        ProductsRequest.INCLUDE_BASIC_INFORMATION,
                        ProductsRequest.INCLUDE_RATES,
                        ProductsRequest.INCLUDE_RATE_DETAILS,
                        ProductsRequest.INCLUDE_TOTAL_PRICING,
                        ProductsRequest.INCLUDE_ATTRIBUTES
                )
        ).build()

        val productRequestParams: ProductsRequestBodyParams = buildProductsRequest(search) ?: run {
            return@withContext createInvalidRequestAPIError()
        }

        val pages = mutableListOf<ProductsResponse>()
        var offSet = 0
        var itemCount = 0
        var total: Int
        var hasNextPage: Boolean

        // chain requests calls when total is greater than the amount of items from payload
        do {
            val productRequest = ProductsRequest.Builder(null).apply {
                setIncludeParams(includeParams)
                setOffset(offSet.toString())
                addBodyParams(productRequestParams)
            }.build()
            val response = fetchRequest<NetworkResponse>(productRequest)
            val data = response as ProductsResponse

            if (data.isHttpStatusCodeSuccess) {
                total = data.total
                itemCount += data.productBasicInformation?.size.getOrDefault()
                hasNextPage = total > itemCount
                offSet = if (hasNextPage) itemCount else -1
            } else {
                hasNextPage = false
                offSet = -1
            }
            pages += data

        } while (hasNextPage)

        return@withContext mapProductResponses(
            pages = pages,
            quantity = search.numberOfRooms,
            startDate = productRequestParams.startDate,
            endDate = productRequestParams.endDate
        )
    }

    private fun buildProductsRequest(
            search: SearchModel
    ): ProductsRequestBodyParams? {
        if (search.startDate == null || search.endDate == null || search.area.property == null) {
            return null // invalid request - these criteria are required
        }

        // get formatted start and end dates
        val startDate = dateResolver.dateToString(Date(search.startDate.getOrDefault()))
        val endDate = dateResolver.dateToString(Date(search.endDate.getOrDefault()))

        val rateTypes =
                if (search.isGroupEventSearch) search.getGroupRateTypes() else search.getRateTypes()

        return ProductsRequestBodyParams.Builder().apply {
            setStartDate(startDate)
            setEndDate(endDate)
            setNumberInParty(search.numberOfGuests.toString())
            setChildAges(search.childAges)
            setQuantity(search.numberOfRooms.toString())
            setRateTypes(rateTypes, search.isGroupEventSearch)
            setProductRoomType(ProductsRequestBodyParams.VALUE_ROOM_TYPE_ALL_ROOMS)
            setProperties(search.propertyCode?.uppercase(Locale.ROOT).orEmpty())
            setProductRoomType(ProductRoomType.ALL.toString())
        }.build()
    }

    private fun mapProductResponses(
            pages: List<ProductsResponse>,
            quantity: Int,
            startDate: String,
            endDate: String,
    ): Either<List<RoomProductModel>, ApiError> {
        val list = mutableListOf<RoomProductModel>().apply {
            pages.filter { it.isHttpStatusCodeSuccess }.map { productResponse ->
                processResponse(
                    response = productResponse,
                    quantity = quantity,
                    startDate = startDate,
                    endDate = endDate
                )?.let {
                    addAll(it)
                }
            }
        }.toList().filter {
            it.numberAvailable >= quantity
        }

        return if (list.isEmpty()) {
            val errorResponse = pages.firstOrNull { response -> !response.isHttpStatusCodeSuccess }
            errorResponse?.let {
                Either.Failure(it.asApiError(code = it.getErrorCode()))
            } ?: run {
                createDefaultAPIError()
            }
        } else {
            Either.Success(list)
        }
    }

    private fun ProductsResponse.getErrorCode(): String? =
            this.failureMessages.firstOrNull()?.let { error ->
                when {
                    invalidDateErrorCodes.contains(error.id) -> error.id
                    invalidDateErrorCodes.contains(error.field) -> error.field
                    else -> null
                }
            }

    private fun processResponse(
        response: ProductsResponse,
        quantity: Int,
        startDate: String,
        endDate: String
    ): List<RoomProductModel>? {
        // build a list of Triples containing holding the room code, rate category, product id for each one
        val mappedProducts: List<Triple<String, String, String>>? =
                response.productsList?.mapNotNull {
                    val basicInformation =
                            response.productBasicInformation?.getBasicInfoByProductID(
                                    it.id.getId()
                            )
                    val rateCategoryInfo =
                            response.productsAvailabilityAttributesList?.getRateCategoryByProductId(
                                    it.id.getId()
                            )
                    val rateCategoryCode = rateCategoryInfo?.getCategoryCodeFromAttribute()

                    if (basicInformation?.type?.id != null && rateCategoryCode != null && it?.id?.getId() != null) {
                        Triple<String, String, String>(
                                basicInformation.type.id,
                                rateCategoryCode,
                                it.id.getId()
                        ) //room id, category code, product id
                    } else {
                        null
                    }
                }

        // now group the Triples where the room code and rate category are the same within each triple -
        // This allows us to form a list of Products (rates) that have a specific Room Type and appear under a specific rate category
        val roomGroup = mappedProducts?.groupBy { (it.first + it.second) }

        return roomGroup?.mapNotNull { group ->
            //inside a specific group with a list of Triples.
            // These triples all have the same Category Code and Room Code with just a bunch of different product ids.

            //Convert the Triple.third (product ID) to Rate objects
            val productRates = group.value.mapNotNull { product ->
                response.buildRateByProductId(product.third, quantity) //.third = productId
            }.distinctBy { it.hashCode() } // remove any rates with different ids but same values

            //If rates is empty for room, do not continue. Can happen if not guest viewable.
            if (productRates.isEmpty()) {
                return@mapNotNull null
            }

            val roomAttributes = response.attributesList
                    .getAttributesByProductId(group.value[0].third)
                    ?.map { it.toRoomAttribute() }
                    .orEmpty()

            //Grab the basic information about the room and category and combine all the previous info to form a room object.
            return@mapNotNull response.productBasicInformation
                    ?.firstOrNull { it.id.getId() == group.value[0].third }
                    ?.let { productDetails ->
                        productDetails.toRoomProductModel(
                                productRates = productRates,
                                roomAttributes = roomAttributes,
                                numberAvailable = response.productsAvailabilityAttributesList?.getRateCategoryByProductId(
                                        productDetails.id.getId()
                                )?.availableQuantity.getOrDefault(),
                                startDate = startDate,
                                endDate = endDate
                        )
                    }
        }
    }

    /**
     * Build the Rate object based on the provided Product ID.
     * This builds a Rate Object by combining data from both the Rate Details list and Rates List.
     * TODO: APP-27564 - this logic is doing a lot of `firstOrNull` iterations - unnecessary contributions to latency??
     */
    @SuppressWarnings("LongMethod")
    private fun ProductsResponse.buildRateByProductId(productId: String, quantity: Int): RateProduct? {
        val basicInfo = productBasicInformation?.firstOrNull { it.id.getId() == productId }
        val rateDetails = rateDetailsList?.firstOrNull { it.id.getId() == productId }
        val rate = ratesList?.firstOrNull { it.id.getId() == productId }
        val totalPricing = totalRatesList?.firstOrNull { it.id.getId() == productId }

        val avgNightlyRate = rate?.rateAmountList?.getAverageNightlyRate()
        val nightlyPointsRate = rate?.rateAmountList?.getRatePoint()

        val rateCategoryInfo =
            productsAvailabilityAttributesList?.getRateCategoryByProductId(productId)

        val rateType = getRateTypeForEAPI(isPointsRate = nightlyPointsRate != null, rate = rate)
        if (basicInfo == null || rateDetails == null || (avgNightlyRate == null && nightlyPointsRate == null)) {
            return null
        }

        var cashRate: CashRate? = null
        var pointsRate: PointsRate? = null
        var mixedRate: MixedRate? = null

        when (rateType) {
            RateTypeEnum.CASH_ONLY -> {
                cashRate = CashRate(
                        avgNightlyRate = avgNightlyRate,
                        grandTotalRate = totalPricing?.rateAmounts?.getGrandTotalRate()
                )
            }

            RateTypeEnum.POINTS_ONLY -> {
                pointsRate = PointsRate(
                        nightlyPointsRate = nightlyPointsRate,
                        grandTotalPointsRate = totalPricing?.rateAmounts?.getTotalRatePoint()
                )
            }

            RateTypeEnum.MIXED_CASH_AND_POINTS, RateTypeEnum.POINTS_WITH_CASH_UPGRADE -> {
                mixedRate = MixedRate(
                        avgNightlyRate = avgNightlyRate,
                        subTotalRate = totalPricing?.rateAmounts?.getSubTotalRate(),
                        nightlyPointsRate = nightlyPointsRate,
                        grandTotalPointsRate = totalPricing?.rateAmounts?.getTotalRatePoint(),
                        grandTotalRate = totalPricing?.rateAmounts?.getGrandTotalRate()
                )
            }
        }

        return RateProduct(
                id = productId,
                rateName = rate.rateName,
                rateDescription = rate.rateDescription,
                rateSegments = rateDetails.rateDetailsList.map { it.toRateSegment() },
                rateCategoryCode = rateCategoryInfo?.getCategoryCodeFromAttribute(),
                isMembersOnly = basicInfo.isMembersOnly.getOrFalse(),
                rateType = rateType,
                cashRate = cashRate,
                pointsRate = pointsRate,
                mixedRate = mixedRate,
                taxesFeesRate = TaxesFeesRate(
                        totalTaxesFees = totalPricing?.rateAmounts?.getGrandTotalTaxesFees(),
                        dailyMandatoryFees = totalPricing?.rateAmounts?.getMandatoryFees(
                                numberOfNights = basicInfo.lengthOfStay,
                                numberOfRooms = quantity
                        )
                ),
                freeCancellationUntil = basicInfo.freeCancellationUntil?.orNull(),
                ratePlanCode = null, // null for eAPI
                ratePlanType = null, // null for eAPI
                qualifiedRateRestriction = basicInfo.qualifiedRateRestrictions?.firstOrNull()?.toQualifiedRateRestriction()
        )
    }

    /**
     * Utility to grab the average nightly cash rate from the list of rate amounts. Can return null if not found.
     * Will check for the total cash upgrade rate if nightly rate is not present.
     */
    private fun List<RateAmount>.getAverageNightlyRate(): RatePrice? =
            firstOrNull { it.rateMode.code == RateAmount.CODE_AVERAGE_NIGHTLY_RATE_PER_UNIT }
                    ?.toRateProductAmount()
                    ?: firstOrNull { it.rateMode.code == RateAmount.CODE_POINTS_PLUS_CASH_UPGRADE_PER_UNIT }
                            ?.toRateProductAmount()
                    ?: firstOrNull { it.rateMode.code == RateAmount.CODE_CASH_AND_POINTS_PER_UNIT }
                            ?.toRateProductAmount()

    /**
     * Returns the list of AddOns based on the product id.
     */
    private fun List<ProductsAttributes>.getAttributesByProductId(id: String): List<Attributes>? =
            firstOrNull { it.id.getId() == id }?.roomAttributes?.firstOrNull()?.attributes

    /**
     * Transform Attribute from API to usable Room Attribute
     */
    private fun Attributes.toRoomAttribute() = RoomAttribute(
            id = id,
            name = description,
            category = category.description,
            categoryId = category.code
    )

    /**
     * Return back the basic info object for a specific product id.
     */
    private fun List<ProductsBasicInformation>.getBasicInfoByProductID(
            id: String
    ): ProductsBasicInformation? =
            firstOrNull { it.id.getId() == id }

    /**
     * Each product id belongs to a rate category, this function will determine which rate category that is.
     *
     * Rate category can be considered the tabs on rooms and rates.
     */
    private fun List<ProductsAvailabilityAttributes>.getRateCategoryByProductId(
            id: String
    ): ProductsAvailabilityAttributes? =
            firstOrNull { it.id.getId() == id }

    /**
     * Wraps some logic that either uses the value or the type.code to determine the category code.
     */
    private fun ProductsAvailabilityAttributes.getCategoryCodeFromAttribute(): String? =
            rateCategory.value ?: rateCategory.type.code

    /**
     * Created this as we use this in multiple places and Detekt said func too long
     */
    private fun createDefaultAPIError() = Either.Failure(
        ApiError(
            contentResolver.getString(
                R.string.API_ERROR_API_IS_DOWN_MESSAGE
            )
        )
    )

    /**
     * Created this as we use this in multiple places and Detekt said func too long
     */
    private fun createInvalidRequestAPIError() = Either.Failure(
        ApiError(
            "Invalid request criteria. Please provide start date, end date, and property code."
        )
    )

    private fun getRateTypeForEAPI(isPointsRate: Boolean, rate: ProductsRates?): RateTypeEnum {
        val isPointsAndCashRate = rate?.rateAmountList?.firstOrNull {
            it.rateMode.code == RateAmount.CODE_POINTS_PLUS_CASH_UPGRADE_PER_UNIT ||
                    it.rateMode.code == RateAmount.CODE_CASH_AND_POINTS_PER_UNIT
        } != null
        return when {
            isPointsRate && !isPointsAndCashRate -> RateTypeEnum.POINTS_ONLY
            isPointsRate && isPointsAndCashRate -> RateTypeEnum.MIXED_CASH_AND_POINTS
            else -> RateTypeEnum.CASH_ONLY
        }
    }
}

/**
 * Extension function to get rate types added to search and default rate types.
 * If we are searching with group rates associated with a group event, we don't add any extra rates.
 * If searching with standard points rate (MW1 & MRW) add the redemption and points savers
 * rate type codes for search.
 * Always add Exclusive and Package (packages & MRM) rate codes
 */
fun SearchModel.getRateTypes() = mutableSetOf<RateType>().apply {
    // add user selected rate types.
    rateNameCodes.forEach {
        if (RateTypeCode.isInPointsOnlyRedemptionRates(it.second)) {
            add(RateType(null, CODE_REDEMPTION))
            add(RateType(CODE_POINTS_SAVERS, CODE_POINTS_SAVERS)) // add PointsSavers
        } else {
            add(RateType(it.first, it.second))
        }
    }

    // add cluster code for offer
    area.offer?.clusterCode?.let {
        add(RateType(RateTypeRequest.CLUSTER_RATE_TYPE, it))
    }

    //always add package rates
    PACKAGE_RATES.forEach {
        add(RateType(null, it))
    }

    // always add exclusive rates
    add(RateType(null, CODE_EXCLUSIVE))
}.toMutableList()

/**
 * Extension function to get rate types for a group event property search.
 * No extra / default rate types should be added in this scenario.
 */
fun SearchModel.getGroupRateTypes() = mutableSetOf<RateType>().apply {
    rateNameCodes.forEach {
        add(RateType(it.first, it.second))
    }
}.toMutableList()
