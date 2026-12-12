package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGroupsReslinkEventByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidReslinkEventByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsGetReslinkEventByIdInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkEventByIdInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkEventType
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import javax.inject.Inject
import javax.inject.Named

class GroupReservationsGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {
    /**
     * Finds offers based on a set of search criteria such as properties or offer types
     */
    suspend fun getEventDetails(input: GroupsReslinkEventByIdInput):
            Either<GQLResponse<AndroidGroupsReslinkEventByIdQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidGroupsReslinkEventByIdQuery(input))

    /**
     * Finds offers based on a set of search criteria such as properties or offer types
     */
    suspend fun getDttEventDetails(input: GroupsGetReslinkEventByIdInput):
            Either<GQLResponse<AndroidReslinkEventByIdQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidReslinkEventByIdQuery(
                            input = input,
                            groupReslink = input.reslinkType == GroupsReslinkEventType.RESLINK_GROUP
                    )
            )
}
