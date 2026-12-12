package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmDigitalKeyInvitationSentMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalKeyShareTokenMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeviceSharedKeyStaysQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDigitalKeyShareTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSharedDigitalKeyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateSharedKeyStatusMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsConfirmDigitalKeyInvitationSentInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyShareTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceSharedKeyStaysInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyShareTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsUpdateDigitalKeyStatusInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.DTTUtils
import javax.inject.Inject
import javax.inject.Named

class SharedKeyService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndpoint: GQLEndpoint
) {

    /**
     * (Sender flow) DTT call to create a shared key token.
     * @param input: The input class required to make this mutation.
     * @see HotelOpsCreateDigitalKeyShareTokenInput
     */
    suspend fun createDigitalKeyShareToken(
            input: HotelOpsCreateDigitalKeyShareTokenInput
    ): Either<GQLResponse<AndroidCreateDigitalKeyShareTokenMutation.Data>, GQLError> =
            marriottEndpoint.mutate(
                    headers = DTTUtils.getDTTHeaders(),
                    mutationToExecute = AndroidCreateDigitalKeyShareTokenMutation(input)
            )

    /**
     * (Sender flow) DTT call to confirm the shared key invitation has been sent.
     * @param input: The input class required to confirm the token is sent.
     * @see HotelOpsConfirmDigitalKeyInvitationSentInput
     */
    suspend fun confirmDigitalKeyInvitationSent(
            input: HotelOpsConfirmDigitalKeyInvitationSentInput
    ): Either<GQLResponse<AndroidConfirmDigitalKeyInvitationSentMutation.Data>, GQLError> =
            marriottEndpoint.mutate(
                    headers = DTTUtils.getDTTHeaders(),
                    mutationToExecute = AndroidConfirmDigitalKeyInvitationSentMutation(input)
            )

    /**
     * (Recipient flow) DTT call to validate a shared key token.
     * @param input: The input class required to make this query.
     * @see HotelOpsDigitalKeyShareTokenInput
     */
    suspend fun digitalKeyShareToken(
            input: HotelOpsDigitalKeyShareTokenInput
    ): Either<GQLResponse<AndroidDigitalKeyShareTokenQuery.Data>, GQLError> =
            marriottEndpoint.query(
                    headers = DTTUtils.getDTTHeaders(),
                    queryToExecute = AndroidDigitalKeyShareTokenQuery(input)
            )

    /**
     * (Recipient flow) DTT call to fetch shared key details.
     * @param input: The input class required to make this query.
     * @see HotelOpsSharedDigitalKeyInput
     */
    suspend fun sharedDigitalKey(
            input: HotelOpsSharedDigitalKeyInput
    ): Either<GQLResponse<AndroidSharedDigitalKeyQuery.Data>, GQLError> =
            marriottEndpoint.query(
                    headers = DTTUtils.getDTTHeaders(),
                    queryToExecute = AndroidSharedDigitalKeyQuery(input)
            )

    /**
     * (Recipient flow) DTT call to fetch shared keys associated to device ID.
     * @param input: The input class required to make this query.
     * @see HotelOpsDeviceSharedKeyStaysInput
     */
    suspend fun sharedDigitalKeyTokens(
            input: HotelOpsDeviceSharedKeyStaysInput
    ): Either<GQLResponse<AndroidDeviceSharedKeyStaysQuery.Data>, GQLError> =
            marriottEndpoint.query(
                    headers = DTTUtils.getDTTHeaders(),
                    queryToExecute = AndroidDeviceSharedKeyStaysQuery(input)
            )

    /**
     * (Recipient & Sender flow) DTT call to update the status of a shared key.
     * @param input: The input class required to make this mutation.
     * @see HotelOpsUpdateDigitalKeyStatusInput
     */
    suspend fun updateDigitalKeyStatus(
            input: HotelOpsUpdateDigitalKeyStatusInput
    ): Either<GQLResponse<AndroidUpdateSharedKeyStatusMutation.Data>, GQLError> =
            marriottEndpoint.mutate(
                    headers = DTTUtils.getDTTHeaders(),
                    mutationToExecute = AndroidUpdateSharedKeyStatusMutation(input)
            )
}
