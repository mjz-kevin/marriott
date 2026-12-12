package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAirportQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAttractionsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAttributeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyBasicInformationListQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyBasicInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyFacilitiesAndServicesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyFitnessQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyMediaQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyMessagesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyPhotoToursQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyPoliciesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyReservationSystemQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyRestaurantsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertySpaQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertySwimmingQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyTransportationQuery
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

/**
 * A GQL interface for all Property related calls
 */
class PropertyGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    suspend fun fetchPropertyBasicInfo(marshaCode: String, useDacMedia: Boolean): Either<GQLResponse<AndroidPropertyBasicInformationQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyBasicInformationQuery(marshaCode, useDacMedia.toOptional())
            )

    suspend fun fetchPropertyBasicInfoList(propertyCodes: List<String>, useDacMedia: Boolean): Either<GQLResponse<AndroidPropertyBasicInformationListQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyBasicInformationListQuery(propertyCodes, useDacMedia.toOptional())
            )

    suspend fun fetchPropertyPolicies(marshaCode: String): Either<GQLResponse<AndroidPropertyPoliciesQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyPoliciesQuery(marshaCode)
            )

    suspend fun fetchPropertyAttributes(marshaCode: String): Either<GQLResponse<AndroidPropertyAttributeQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyAttributeQuery(marshaCode)
            )

    suspend fun fetchPropertyPhotoTours(marshaCode: String): Either<GQLResponse<AndroidPropertyPhotoToursQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyPhotoToursQuery(marshaCode)
            )

    suspend fun fetchPropertyMessages(marshaCode: String): Either<GQLResponse<AndroidPropertyMessagesQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyMessagesQuery(marshaCode)
            )

    suspend fun fetchPropertyTransportation(marshaCode: String): Either<GQLResponse<AndroidPropertyTransportationQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyTransportationQuery(marshaCode)
            )

    suspend fun fetchPropertySpa(marshaCode: String): Either<GQLResponse<AndroidPropertySpaQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertySpaQuery(marshaCode)
            )

    suspend fun fetchPropertySwimming(marshaCode: String): Either<GQLResponse<AndroidPropertySwimmingQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertySwimmingQuery(marshaCode)
            )

    suspend fun fetchPropertyFitness(marshaCode: String): Either<GQLResponse<AndroidPropertyFitnessQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyFitnessQuery(marshaCode)
            )

    suspend fun fetchPropertyAirport(marshaCode: String): Either<GQLResponse<AndroidPropertyAirportQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyAirportQuery(marshaCode)
            )

    suspend fun fetchPropertyRestaurants(marshaCode: String): Either<GQLResponse<AndroidPropertyRestaurantsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyRestaurantsQuery(marshaCode)
            )

    suspend fun fetchPropertyFacilitiesAndServices(marshaCode: String): Either<GQLResponse<AndroidPropertyFacilitiesAndServicesQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyFacilitiesAndServicesQuery(marshaCode)
            )

    suspend fun fetchPropertyMedia(marshaCode: String): Either<GQLResponse<AndroidPropertyMediaQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyMediaQuery(marshaCode)
            )

    suspend fun fetchPropertyAttractions(marshaCode: String): Either<GQLResponse<AndroidPropertyAttractionsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertyAttractionsQuery(marshaCode)
            )

    suspend fun fetchPropertyByCRS(marshaCode: String): Either<GQLResponse<AndroidPropertyReservationSystemQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    queryToExecute = AndroidPropertyReservationSystemQuery(marshaCode),
                    headers = DTTUtils.getDTTHeaders()
            )

}
