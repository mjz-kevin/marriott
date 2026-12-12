package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyOffersQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OffersSearchFacetInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OffersSearchInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

class OfferGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {
    /**
     * Finds offers based on a set of search criteria such as properties or offer types
     */
    suspend fun getOffers(input: OffersSearchInput, isMbopImageFromDac: Boolean):
            Either<GQLResponse<AndroidPropertyOffersQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidPropertyOffersQuery(input, isMediaFromDac = isMbopImageFromDac))

    /**
     * Finds specific offer by ID, utilizing the legacy `Offer` query.
     *
     * NOTE: empty facets and 0 offset is added to get more than one participating property.
     */
    suspend fun getOffer(
            offerId: String,
            limit: Int,
            isMbopImageFromDac: Boolean
    ): Either<GQLResponse<AndroidOfferQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidOfferQuery(
                            offerId,
                            limit.toOptional(),
                            isMediaFromDac = isMbopImageFromDac,
                            facets = OffersSearchFacetInput().toOptional(),
                            offset = 0
                    )
            )

    /**
     * Finds specific offer by ID, utilizing the new `OfferById` query.
     *
     * NOTE: empty facets and 0 offset is added to get more than one participating property.
     */
    suspend fun getOfferById(offerId: String, limit: Int, isMbopImageFromDac: Boolean):
            Either<GQLResponse<AndroidOfferByIdQuery.Data>, GQLError> {
        return marriottEndPoint.query(
                AndroidOfferByIdQuery(
                        offerId = offerId,
                        limit = limit.toOptional(),
                        isMediaFromDac = isMbopImageFromDac,
                        facets = OffersSearchFacetInput().toOptional(),
                        offset = 0
                )
        )
    }
}
