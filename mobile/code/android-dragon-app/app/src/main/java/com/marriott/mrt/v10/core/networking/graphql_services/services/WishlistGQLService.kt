package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCustomerWishlistMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerWishlistQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CreateCustomerWishlistInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerWishlistInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

/**
 * GQL service class to handle all wishlist related GQL queries and mutations
 */
class WishlistGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    /**
     * Function to get all wishlists that user has created from GQL
     * @param customerId - altCustomerId of User
     * @param headers - Map of override headers params
     * @return - Wishlist response which includes list of all wishlists
     */
    suspend fun getCustomerWishlist(
            customerId: String,
            headers: Map<String, String>
    ): Either<GQLResponse<AndroidCustomerWishlistQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidCustomerWishlistQuery(customerId), headers)

    /**
     * Function to create or update the wishlist in remote
     * @param customerId - altCustomerId of User
     * @param wishList - wishlist modified
     * @param headers - Map of override headers params
     * @return - Wishlist response which includes list of all wishlists
     */
    suspend fun createOrUpdateWishlist(
            customerId: String,
            wishList: UserWishlistModel,
            headers: Map<String, String>
    ): Either<GQLResponse<AndroidCreateCustomerWishlistMutation.Data>, GQLError> {
        val mutation = AndroidCreateCustomerWishlistMutation(
                CreateCustomerWishlistInput(
                        customerId = customerId,
                        wishlists =
                        wishList.wishlistList.orEmpty().map { wishItem ->
                            CustomerWishlistInput(
                                    id = wishItem.wishlistId.toOptional(),
                                    name = wishItem.name.toOptional(),
                                    properties = wishItem.properties.orEmpty().toOptional()
                            )
                        }
                )
        )

        return marriottEndPoint.mutate(mutation, headers)
    }
}
