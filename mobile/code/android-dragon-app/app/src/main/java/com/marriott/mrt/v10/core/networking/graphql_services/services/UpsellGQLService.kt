package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetRoomUpgradeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderLineItemUpsellSort
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SortDirection
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpsellRateMode
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

class UpsellGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {
    /**
     * Get room upgrade options
     *
     * @param confirmationNumber confirmationNumber of the trip
     * @param authenticated false if user is not logged in
     */
    suspend fun getRoomUpgrade(
            confirmationNumber: String,
            authenticated: Boolean,
            limit: Int = 5,
            offset: Int = 0,
            useDacMedia: Boolean
    ): Either<GQLResponse<AndroidGetRoomUpgradeQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidGetRoomUpgradeQuery(
                            orderId = confirmationNumber,
                            membersOnly = authenticated.toOptional(),
                            limit = limit.toOptional(),
                            offset = offset.toOptional(),
                            sort = OrderLineItemUpsellSort(
                                    direction = SortDirection.ASC,
                                    rateAmountMode = UpsellRateMode.AVERAGE_NIGHTLY_RATE_PER_UNIT,
                            ).toOptional(),
                            useDacMedia = useDacMedia.toOptional()

                    )
            )
}
