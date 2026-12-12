package com.marriott.mrt.v10.core.repositories.guest

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCommerceCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateGuestListInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.GuestListGQLService
import com.marriott.mrt.v10.core.util.GuestInfoUtils.getUpdatedGuestInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * APIs related to GuestInfo
 */
class DTTGuestListBuilder @Inject constructor(
        private val guestListGQLService: GuestListGQLService,
) {
    /**
     * Creates a temporary GuestInfo object on the server using the DTT Commerce Input and
     * returns the guestsId associated with this guest data.
     */
    suspend fun createCommerceGuestInfo(
            cartId: String,
            cartLineItemGroupId: String,
            cartLineItemId: String,
            guestInfo: TemporaryGuestInfo,
            rewardsNumber: String?
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        val updatedGuestInfo = getUpdatedGuestInfo(guestInfo)

        val guestResponse = guestListGQLService.createCommerceGuestList(
                CommerceCreateGuestListInput(
                        guests = updatedGuestInfo.toCommerceGuestInput(
                            cartId = cartId,
                            cartLineItemGroupId = cartLineItemGroupId,
                            cartLineItemId = cartLineItemId,
                            rewardsNumber = rewardsNumber
                        )
                )
        )

        when {
            guestResponse is Either.Success && returnResponseError(guestResponse.value.response) == null ->
                returnGuestInfo(guestResponse.value.response)?.guest?.let { successResponseBody ->
                    successResponseBody.id.let {
                        return@withContext Either.Success(it)
                    }
                }
            guestResponse is Either.Success && returnResponseError(guestResponse.value.response) != null ->
                returnResponseError(guestResponse.value.response)?.let { errorResponseBody ->
                    errorResponseBody.toApiError().let { error ->
                        return@withContext Either.Failure(error)
                    }
                }
            guestResponse is Either.Failure ->
                return@withContext Either.Failure(guestResponse.reason.toApiError())
        }

        // we shouldn't see this error unless our error parsing isn't set up correctly
        Either.Failure(ApiError("Missing guestId in response body for CreateGuestList"))
    }

    /**
     * Helper functions to help hide the json structure
     */
    private fun returnGuestInfo(response: AndroidCommerceCreateGuestListMutation.Data?) =
            response?.commerce?.guestList?.createGuestList?.androidCommerceCreateGuestListSuccessResponse?.guests?.firstOrNull()?.androidCommerceCreateGuestInfo

    private fun returnResponseError(response: AndroidCommerceCreateGuestListMutation.Data?) =
            response?.commerce?.guestList?.createGuestList?.androidDttResponseStatus
}

private fun AndroidDttResponseStatus.toApiError() = ApiError(
        message = this.errors?.firstOrNull()?.message,
        code = this.code,
        httpStatus = this.httpStatus,
        system = AndroidCommerceCreateGuestListMutation::class.java.name
)
