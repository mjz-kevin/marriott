package com.marriott.mrt.v10.core.repositories.rooms_rates

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchProductsByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidProductSearchByPropertyConnection
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductByPropertySearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductRoomType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductSearchOptionsDisabilityRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductSearchOptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RateRequestType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RateRequestTypeOption
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.getBasicInfoByProductID
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.getCategoryCodeFromAttribute
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.getHotelRoomAttributesByProductId
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.getRateCategoryByProductId
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.toApiError
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.buildRateByProductId
import com.marriott.mrt.v10.core.persistence.models.room_product.sortedByAscPrice
import com.marriott.mrt.v10.core.persistence.models.room_product.toRoomAttribute
import com.marriott.mrt.v10.core.persistence.models.room_product.toRoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.AvailableRoomsModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.DTTUtils.UXL_MIGRATION_STATUS_HEADER_KEY
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_MRM
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.POINTS_ONLY_REDEMPTION_RATES
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Builder to call RLM and convert DTT queries to available rooms.
 */
class DTTRoomRateBuilder @Inject constructor(
    private val authManager: AuthManager,
    private val dateResolver: MRTDateResolver,
    private val contentResolver: MRTContentResolver,
    private val bookingGQLService: BookingGQLService,
    private val dttBookingUtils: DTTBookingUtils,
) {
    companion object {
        private const val LIMIT = 100
    }

    /**
     * Method for building available rooms.
     * Returns back available rooms based on the provided booking model search criteria
     */
    suspend fun buildAvailableRooms(
        search: SearchModel
    ): Either<AvailableRoomsModel, ApiError> {
        return buildRoomRatesGQL(search = search).mapSuccess { it }
    }

    @SuppressWarnings("LongMethod")
    private suspend fun buildRoomRatesGQL(
        search: SearchModel,
    ): Either<AvailableRoomsModel, ApiError> = withContext(Dispatchers.IO) {
        val searchInput = buildProductsRequestGQL(search = search) ?: run {
            return@withContext Either.Failure(
                ApiError(
                    "Invalid request criteria. Please provide start date, end date, and property code."
                )
            )
        }

        // Set up pagination
        val pages = mutableListOf<RoomProductModel>()
        var offSet = 0
        var itemCount = 0
        var hasNextPage = false
        var uxlMigrationStatusHeader: String? = null
        val numberOfRooms = search.numberOfRooms

        do {
            val searchResponse =
                bookingGQLService.searchProductsByProperty(
                    searchInput = searchInput,
                    offset = offSet,
                    limit = LIMIT
                )

            when (searchResponse) {
                is Either.Success -> {
                    val response =
                        searchResponse.value.response?.commerce?.product?.searchProductsByProperty?.androidProductSearchByPropertyConnection
                    val total = response?.total.getOrDefault()
                    itemCount += response?.edges?.size.getOrDefault()
                    hasNextPage = total > itemCount
                    offSet = if (hasNextPage) itemCount else -1

                    mapProductResponses(searchResponse = searchResponse, numberOfRooms = numberOfRooms).mapSuccess {
                        pages += it.first
                        it.second?.run { uxlMigrationStatusHeader = this }
                    }
                }

                is Either.Failure -> {
                    return@withContext Either.Failure(
                        ApiError(
                            contentResolver.getString(
                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                            )
                        )
                    )
                }
            }
        } while (hasNextPage)

        return@withContext if (pages.isNotEmpty()) {
            Either.Success(
                AvailableRoomsModel(
                    searchKey = search.searchSessionKey(),
                    rooms = pages.sortedByAscPrice(),
                    uxlMigrationStatusHeader = uxlMigrationStatusHeader,
                )
            )
        } else {
            Either.Failure(
                ApiError(
                    contentResolver.getString(
                        R.string.API_ERROR_API_IS_DOWN_MESSAGE
                    )
                )
            )
        }
    }

    private fun buildProductsRequestGQL(
        search: SearchModel
    ): ProductByPropertySearchInput? =
        if (search.startDate == null || search.endDate == null || search.area.property == null) {
            null // invalid request - these criteria are required
        } else {
            // build rate types - if this is a group booking, replace normal CLUSTER rate types with GROUP rate types
            val rateTypes: Optional<List<RateRequestTypeOption?>?> =
                if (search.isGroupEventSearch) {
                    search.getGroupRateTypeOptions().toOptional()
                } else {
                    search.getRateRequestTypeOption().toOptional()
                }

            ProductByPropertySearchInput(
                propertyId = search.propertyCode?.uppercase(Locale.ROOT).orEmpty(),
                options = ProductSearchOptionsInput(
                    startDate = dateResolver.dateToString(Date(search.startDate))
                        .orEmpty(),
                    endDate = dateResolver.dateToString(Date(search.endDate))
                        .toOptional(),
                    quantity = search.numberOfRooms.toOptional(),
                    numberInParty = search.numberOfGuests.toOptional(),
                    childAges = search.childAges.emptyToNull().toOptional(),
                    numberOfDays = search.getNumberOfStayNights().toOptional(),
                    customerId = authManager.customerId.toOptional(),
                    productRoomType = listOf(ProductRoomType.ALL).toOptional(),
                    rateRequestTypes = rateTypes,
                    disabilityRequest = ProductSearchOptionsDisabilityRequestInput.ACCESSIBLE_AND_NON_ACCESSIBLE.toOptional()
                )
            )
        }

    private suspend fun mapProductResponses(
        searchResponse: Either<GQLResponse<AndroidSearchProductsByPropertyQuery.Data>, GQLError>,
        numberOfRooms: Int
    ): Either<Pair<List<RoomProductModel>, String?>, ApiError> {
        return if (searchResponse is Either.Success) {
            val response =
                searchResponse.value.response?.commerce?.product?.searchProductsByProperty?.androidProductSearchByPropertyConnection

            if (response != null) {
                val roomProductModelList = processResponse(
                    response = response,
                    numberOfRooms = numberOfRooms
                )

                if (roomProductModelList.isEmpty()) {
                    Either.Failure(
                        ApiError(
                            contentResolver.getString(
                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                            )
                        )
                    )
                } else {
                    val uxlMigrationStatusHeader = searchResponse.value.headers[UXL_MIGRATION_STATUS_HEADER_KEY]

                    dttBookingUtils.storeUXLMigrationStatusHeader(uxlMigrationStatusHeader)

                    Either.Success(roomProductModelList to uxlMigrationStatusHeader)
                }

            } else {
                val error =
                    searchResponse.value.response?.commerce?.product?.searchProductsByProperty?.androidDttResponseStatus?.toApiError()
                        ?: ApiError(
                            contentResolver.getString(
                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                            )
                        )
                Either.Failure(error)
            }

        } else {
            val reason = (searchResponse as? Either.Failure)?.reason?.toApiError() ?: ApiError(
                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
            )
            Either.Failure(reason)
        }
    }

    private fun processResponse(
        response: AndroidProductSearchByPropertyConnection,
        numberOfRooms: Int,
    ): List<RoomProductModel> {
        val mappedProducts: List<Triple<String, String, String>> = response.edges.mapNotNull {
            val id = it?.node?.id

            id?.let {
                val basicInformation = response.edges.getBasicInfoByProductID(id = id)

                val rateCategoryInfo = response.edges.getRateCategoryByProductId(id = id)

                val rateCategoryCode = rateCategoryInfo.getCategoryCodeFromAttribute()

                if (basicInformation?.type != null && rateCategoryCode != null) {
                    Triple(
                        basicInformation.type!!, //Asserting not null as we checked it in the if statement above
                        rateCategoryCode,
                        id
                    ) //room id, category code, product id

                } else {
                    null //This shouldn't happen but if the edge is not null and the node is
                }
            }
        }

        // now group the Triples where the room code and rate category are the same within each triple -
        // This allows us to form a list of Products (rates) that have a specific Room Type and appear under a specific rate category
        val roomGroup = mappedProducts.groupBy { (it.first + it.second) }

        return roomGroup.mapNotNull { group ->
            //inside a specific group with a list of Triples.
            // These triples all have the same Category Code and Room Code with just a bunch of different product ids.

            //Convert the Triple.third (product ID) to Rate objects
            val productRates = group.value.mapNotNull { product ->
                response.edges.buildRateByProductId(
                    productId = product.third,
                    numberOfRooms = numberOfRooms
                ) //.third = productId
            }.distinctBy { it.hashCode() } // remove any rates with different ids but same values

            //If rates is empty for room, do not continue. Can happen if not guest viewable.
            if (productRates.isEmpty()) {
                return@mapNotNull null
            }

            val productId = group.value[0].third

            val roomAttributes = response.edges.getHotelRoomAttributesByProductId(id = productId)
                ?.mapNotNull { it?.toRoomAttribute() }.getOrEmpty()

            //Grab the basic information about the room and category and combine all the previous info to form a room object.
            return@mapNotNull response.edges.getBasicInfoByProductID(
                id = productId
            )?.let {
                val roomsAvailable = it.roomsAvailable
                val roomsRequested = it.roomsRequested
                when {
                    // For marsha properties, roomsAvailable will be null;
                    roomsAvailable == null || roomsRequested == null -> it
                    // DSP or ACRS: non-null
                    roomsAvailable >= roomsRequested -> it
                    else -> null
                }
            }?.toRoomProductModel(
                productRates = productRates,
                roomAttributes = roomAttributes,
                primaryAttributeMetadata = null, // parse and get PrimaryAttribute when need
            )
        }.getOrEmpty()
    }
}

/**
 * Extension function to get rate type options for a group event property search via DTT.
 * No extra / default rate types should be added in this scenario.
 */
fun SearchModel.getGroupRateTypeOptions() = mutableSetOf<RateRequestTypeOption>().apply {
    rateNameCodes.forEach {
        add(
            RateRequestTypeOption(
                type = RateRequestType.GROUP.toOptional(),
                value = it.second.toOptional()
            )
        )
    }
}.toMutableList()

/**
 * Extension function to get rate types added to search and default rate types.
 * If searching with standard points rate (MW1 & MRW) add the redemption and points savers
 * rate type codes for search.
 * Always add Exclusive and Package rate codes
 */
fun SearchModel.getRateRequestTypeOption() = mutableSetOf<RateRequestTypeOption>().apply {
    // add user selected rate types.
    rateNameCodes.forEach {
        if (it.second in POINTS_ONLY_REDEMPTION_RATES) {
            add(RateRequestTypeOption(type = RateRequestType.REDEMPTION.toOptional()))
        } else {
            add(createRateRequestTypeOptionByRateCode(it.second.uppercase()))
        }
    }

    // add cluster code for offer
    area.offer?.clusterCode?.let {
        add(
            RateRequestTypeOption(
                type = RateRequestType.CLUSTER.toOptional(),
                value = it.uppercase().toOptional()
            )
        )
    }

    //always add package rates
    add(RateRequestTypeOption(type = RateRequestType.PACKAGES.toOptional()))
    add(
        RateRequestTypeOption(
            type = RateRequestType.CLUSTER.toOptional(),
            value = CODE_MRM.toOptional()
        )
    )

    // always add exclusive rates
    //Requires the value to be empty string for some reason
    add(
        RateRequestTypeOption(
            type = RateRequestType.EXCLUSIVE.toOptional(),
            value = "".toOptional()
        )
    )
}.toMutableList()

private fun createRateRequestTypeOptionByRateCode(rateCode: String): RateRequestTypeOption {
    val rateRequestType = RateRequestType.safeValueOf(rateCode)

    /**
     * UXL Needs the type to be equal to an ENUM since our rate codes might
     * be codes and not types if the request type is unknown set it to
     * Cluster type and the rate code as the value
     */
    return if (rateRequestType != RateRequestType.UNKNOWN__) {
        RateRequestTypeOption(type = rateRequestType.toOptional())
    } else {
        RateRequestTypeOption(
            type = RateRequestType.CLUSTER.toOptional(),
            value = rateCode.toOptional()
        )
    }
}
