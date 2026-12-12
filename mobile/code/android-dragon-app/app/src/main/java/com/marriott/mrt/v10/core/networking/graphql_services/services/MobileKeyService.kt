package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmDeviceRegistrationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeviceRegistrationTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateDigitalKeyDownloadMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateDigitalKeyUsedMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsConfirmDeviceRegistrationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceRegistrationTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsUpdateDigitalKeyDownloadInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsUpdateDigitalKeyUsedInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.DTTUtils
import javax.inject.Inject
import javax.inject.Named

/**
 * This class is used to make the digital key DTT calls.
 */
class MobileKeyService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    /**
     * This confirms the device registration with DTT and also handles reporting on the backend.
     * @param input: The required data to send when confirming device registration with dtt
     */
    suspend fun confirmDeviceRegistration(
            input: HotelOpsConfirmDeviceRegistrationInput
    ): Either<GQLResponse<AndroidConfirmDeviceRegistrationMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    headers = DTTUtils.getDTTHeaders(),
                    mutationToExecute = AndroidConfirmDeviceRegistrationMutation(input)
            )

    /**
     * This performs reporting when a digital key is downloaded during a guest stay.
     * @param input: The required data to send when reporting digital key download
     */
    suspend fun updateDigitalKeyDownload(
            input: HotelOpsUpdateDigitalKeyDownloadInput
    ): Either<GQLResponse<AndroidUpdateDigitalKeyDownloadMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    headers = DTTUtils.getDTTHeaders(),
                    mutationToExecute = AndroidUpdateDigitalKeyDownloadMutation(input)
            )

    /**
     * Gets the device registration token utilizing the new DTT flow.
     *
     * @param input - The generated GraphQL input used to send a query
     */
    suspend fun getDeviceRegistrationToken(
            input: HotelOpsDeviceRegistrationTokenInput
    ): Either<GQLResponse<AndroidDeviceRegistrationTokenQuery.Data>, GQLError> {
        return marriottEndPoint.query(
                headers = DTTUtils.getDTTHeaders(),
                queryToExecute = AndroidDeviceRegistrationTokenQuery(input)
        )
    }

    /**
     * This performs reporting when a digital key is used during a guest stay.
     * @param input: The required data to send when reporting digital key used
     */
    suspend fun updateDigitalKeyUsed(input: HotelOpsUpdateDigitalKeyUsedInput):
            Either<GQLResponse<AndroidUpdateDigitalKeyUsedMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    headers = DTTUtils.getDTTHeaders(),
                    mutationToExecute = AndroidUpdateDigitalKeyUsedMutation(input)
            )
}
