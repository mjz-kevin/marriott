package com.marriott.mrt.v10.core.repositories.guest

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CreateGuestListInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services.GuestListGQLService
import com.marriott.mrt.v10.core.util.GuestInfoUtils.getUpdatedGuestInfo
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * APIs related to GuestInfo
 */
class GuestListBuilder @Inject constructor(
        private val guestListGQLService: GuestListGQLService,
) {
    /**
     * Creates a temporary GuestInfo object on the server and
     * returns the guestsId associated with this guest data.
     */
    suspend fun createGuestInfo(
            guestInfo: TemporaryGuestInfo,
            rewardsNumber: String?,
            numberInParty: Int,
            childAges: List<Int>
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        val updatedGuestInfo = getUpdatedGuestInfo(guestInfo)

        val guestResponse = guestListGQLService.createGuestList(
                CreateGuestListInput(
                        numberInParty = numberInParty.toOptional(),
                        rewardsNumber = rewardsNumber.toOptional(),
                        childAges = childAges.toOptional(),
                        primaryGuest = updatedGuestInfo.toPrimaryGuestInput()
                )
        )

        if (guestResponse is Either.Success) {
            guestResponse.value.response?.createGuestList?.let { responseBody ->
                responseBody.id?.let {
                    // return successfully if guest ID available
                    return@withContext Either.Success(it)
                }
                responseBody.status?.firstOrNull { !it?.responseStatus?.httpStatus.isHttpStatusCodeSuccess() }
                        ?.responseStatus?.toApiError()?.let {
                            // if underlying eAPI returns failure
                            return@withContext Either.Failure(it)
                        }
            }
        } else if (guestResponse is Either.Failure) {
            return@withContext Either.Failure(guestResponse.reason.toApiError())
        }

        // we shouldn't see this error unless our error parsing isn't set up correctly
        Either.Failure(ApiError("Missing guestId in response body for CreateGuestList"))
    }
}

private fun ResponseStatus.toApiError() = ApiError(
        message = this.messages?.firstOrNull()?.dev?.responseMessage?.message,
        code = this.code,
        httpStatus = this.httpStatus,
        system = AndroidCreateGuestListMutation::class.java.name
)
