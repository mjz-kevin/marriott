package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerPaymentMethodsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeleteCustomerPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DeleteCustomerPaymentMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerPaymentMethodInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import javax.inject.Inject
import javax.inject.Named

/**
 * Class handles all the payment related qql calls.
 */
class PaymentGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    /**
     * Removes an existing payment method from the user's profile.
     */
    suspend fun deleteCustomerPaymentMethod(
            input: DeleteCustomerPaymentMethodInput
    ): Either<GQLResponse<AndroidDeleteCustomerPaymentMethodMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidDeleteCustomerPaymentMethodMutation(input)
            )

    /**
     * Modifies an existing payment method on the user's profile
     */
    suspend fun updateCustomerPaymentMethod(
            input: UpdateCustomerPaymentMethodInput,
            headers: Map<String, String>
    ): Either<GQLResponse<AndroidUpdateCustomerPaymentMethodMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidUpdateCustomerPaymentMethodMutation(input),
                    headers
            )

    /**
     * Fetches and returns the list of payment methods associated with the user's profile
     */
    suspend fun getCustomerPaymentMethods(
            input: String
    ): Either<GQLResponse<AndroidCustomerPaymentMethodsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidCustomerPaymentMethodsQuery(
                            input
                    )
            )
}
