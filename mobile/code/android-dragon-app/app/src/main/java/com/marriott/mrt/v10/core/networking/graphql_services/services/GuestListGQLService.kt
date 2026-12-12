package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCommerceCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateGuestListInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CreateGuestListInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import javax.inject.Inject
import javax.inject.Named

class GuestListGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint,
        private val dttBookingUtils: DTTBookingUtils
) {
    /**
     * Create a guest list.
     */
    @Deprecated("Remove when DTT Guest List migration is complete")
    suspend fun createGuestList(
            input: CreateGuestListInput
    ): Either<GQLResponse<AndroidCreateGuestListMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidCreateGuestListMutation(input))

    /**
     * Creates a Guest List using DTT UXL mutation androidCommerceCreateGuestList that takes
     * @param input [CommerceCreateGuestListInput]
     * The response is used to update the Guest Info Model
     */
    suspend fun createCommerceGuestList(
            input: CommerceCreateGuestListInput
    ): Either<GQLResponse<AndroidCommerceCreateGuestListMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidCommerceCreateGuestListMutation(input),
                    headers = dttBookingUtils.generateDTTHeaders(
                            operationName = AndroidCommerceCreateGuestListMutation.OPERATION_NAME
                    )
            )
}
