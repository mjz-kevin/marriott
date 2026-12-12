package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCalendarSearchByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLowestAvailableRateByGeolocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLowestAvailableRateByLocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLowestAvailableRateByPropertyIdsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductsByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLocationAutoSuggestionsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByGeolocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByLocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByPropertyIdsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CalendarSearchByPropertyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesGeolocationSearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesLocationSearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesPropertyIdsSearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LowestAvailableRatesSearchSort
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductByPropertySearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RateMode
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesByGeolocationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesByLocationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesByPropertyIdsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SearchLowestAvailableRatesSort
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import javax.inject.Inject
import javax.inject.Named

class SearchGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint,
        private val dttBookingUtils: DTTBookingUtils
) {

    companion object {
        /**
         * The maximum number of property rates to fetch for LAR.
         *
         * This is also used to set a maximum number of participating property IDs for an offer.
         * Even if this offer is available at more properties, only return this many due to
         * performance and latency concerns around the API.
         *
         * Change 199 to 249, as per ticket CNAPP-3659.
         * After the long-term solution is implemented, this may change back to 199.
         */
        const val MAX_LAR_QUERY = 249

        const val LAR_OFFSET = 0

        const val UXL_MGP_HEADER_VALUE = "true"
    }

    /**
     * Find the products for the property based on the provided search input
     *
     * modes filter is used for including specific rate types.
     * ex : amount + mandatory fee
     *
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed on Flex calender rates when
     * (1) English locale
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees FF is ON
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    suspend fun searchProductsByProperty(
            searchInput: ProductByPropertySearchInput
    ): Either<GQLResponse<AndroidProductsByPropertyQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidProductsByPropertyQuery(
                            search = searchInput.toOptional(),
                            offset = LAR_OFFSET.toOptional(),
                            limit = 31.toOptional(),
                            modes = listOf(
                                    RateMode.SUBTOTAL_PLUS_MANDATORY_FEES_PER_QUANTITY
                            ).toOptional(),
                    )
            )

    /**
     * Find the Lowest Available Rate based on the provided search criteria and the provided GeoLocation
     */
    suspend fun searchLowestAvailableRatesByGeolocation(
            searchInput: LowestAvailableRatesGeolocationSearchInput,
            sort: LowestAvailableRatesSearchSort
    ): Either<GQLResponse<AndroidLowestAvailableRateByGeolocationQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidLowestAvailableRateByGeolocationQuery(
                            MAX_LAR_QUERY,
                            LAR_OFFSET,
                            searchInput,
                            sort
                    )
            )

    /**
     * Find the Lowest Available Rate based on the provided search criteria and the provided GeoLocation.
     * This uses the Digital Technology Transformation endpoint
     */
    suspend fun searchLowestAvailableRatesByGeolocationDTT(
            searchInput: SearchLowestAvailableRatesByGeolocationInput,
            sort: SearchLowestAvailableRatesSort
    ): Either<GQLResponse<AndroidSearchLowestAvailableRateByGeolocationQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidSearchLowestAvailableRateByGeolocationQuery(
                            search = searchInput,
                            sort = sort.toOptional(),
                            limit = MAX_LAR_QUERY.toOptional(),
                            offset = LAR_OFFSET.toOptional()
                    ),
                    headers = dttBookingUtils.getLowestAvailableRateHeaders(UXL_MGP_HEADER_VALUE)
            )

    /**
     * Find the Lowest Available Rate based on the provided search criteria and the provided list of property IDs.
     * This uses the Digital Technology Transformation endpoint
     */
    suspend fun searchLowestAvailableRatesByPropertyIdsDTT(
            searchInput: SearchLowestAvailableRatesByPropertyIdsInput,
            sort: SearchLowestAvailableRatesSort
    ): Either<GQLResponse<AndroidSearchLowestAvailableRateByPropertyIdsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidSearchLowestAvailableRateByPropertyIdsQuery(
                            search = searchInput,
                            sort = sort.toOptional(),
                            limit = MAX_LAR_QUERY.toOptional(),
                            offset = LAR_OFFSET.toOptional()
                    ),
                    headers = dttBookingUtils.getLowestAvailableRateHeaders(UXL_MGP_HEADER_VALUE)
            )

    /**
     * Find the Lowest Available Rate based on the provided search criteria and the provided location.
     * This uses the DTT endpoint.
     */
    suspend fun searchLowestAvailableRatesByLocationDTT(
            searchInput: SearchLowestAvailableRatesByLocationInput,
            sort: SearchLowestAvailableRatesSort
    ): Either<GQLResponse<AndroidSearchLowestAvailableRateByLocationQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidSearchLowestAvailableRateByLocationQuery(
                            search = searchInput,
                            sort = sort.toOptional(),
                            limit = MAX_LAR_QUERY.toOptional(),
                            offset = LAR_OFFSET.toOptional()
                    ),
                    headers = dttBookingUtils.getLowestAvailableRateHeaders(UXL_MGP_HEADER_VALUE)
            )

    /**
     * Fetches the Autosuggestion results based on the user query
     * */
    suspend fun searchLocationsAutoSuggestions(
            location: String? = null,
            radius: Int? = null,
            query: String,
            sessionId: String
    ): Either<GQLResponse<AndroidSearchLocationAutoSuggestionsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidSearchLocationAutoSuggestionsQuery(
                            location.toOptional(),
                            query.toOptional(),
                            radius.toOptional(),
                            sessionId.toOptional()
                    )
            )

    /**
     * Find the Lowest Available Rate based on the provided search criteria and the provided location
     */
    suspend fun searchLowestAvailableRatesByLocation(
            searchInput: LowestAvailableRatesLocationSearchInput,
            sort: LowestAvailableRatesSearchSort
    ): Either<GQLResponse<AndroidLowestAvailableRateByLocationQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidLowestAvailableRateByLocationQuery(
                            MAX_LAR_QUERY,
                            LAR_OFFSET,
                            searchInput,
                            sort
                    )
            )

    /**
     * Find the Lowest Available Rate for the property ids based on the provided search criteria and ids
     */
    suspend fun searchLowestAvailableRateForPropertyIds(
            searchInput: LowestAvailableRatesPropertyIdsSearchInput,
            sort: LowestAvailableRatesSearchSort
    ): Either<GQLResponse<AndroidLowestAvailableRateByPropertyIdsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidLowestAvailableRateByPropertyIdsQuery(
                            MAX_LAR_QUERY,
                            LAR_OFFSET,
                            searchInput,
                            sort
                    )
            )

    /**
     * Find the Lowest Available Rates on the flex date calendar based on the property ID.
     * This uses the Digital Technology Transformation endpoint
     */
    suspend fun calendarSearchByPropertyIds(
            searchInput: CalendarSearchByPropertyInput
    ): Either<GQLResponse<AndroidCalendarSearchByPropertyQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidCalendarSearchByPropertyQuery(
                            search = searchInput
                    ),
                    headers = dttBookingUtils.getLowestAvailableRateHeaders(UXL_MGP_HEADER_VALUE)
            )
}
