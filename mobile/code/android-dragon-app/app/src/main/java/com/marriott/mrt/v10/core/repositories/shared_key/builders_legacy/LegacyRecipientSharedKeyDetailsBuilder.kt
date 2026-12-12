package com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.GetRecipientSharedKeyDetailsRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.RecipientSharedKeyDetailsNetworkParams
import com.marriott.mrt.v10.core.networking.shared_key.response.GetRecipientSharedKeyDetailsResponse
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.util.NetworkExtensions.asApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching shared mobile key details during recipient flow.
 */
@Deprecated("Use the RecipientSharedKeyDetailsBuilder outside of the builders_legacy package")
class LegacyRecipientSharedKeyDetailsBuilder @Inject constructor() {

    companion object {
        private const val KEY_ROOM_INFO_LOCK_VENDOR = "lockvendor"
        private const val KEY_ROOM_INFO_ROOM_NUMBER = "room"
        private const val KEY_ROOM_INFO_DIRECTIONS = "direction"
        private const val KEY_ROOM_INFO_KEY_ISSUED_TIMESTAMP = "keyissuedtimestamp"
        private const val API_ERROR_TOKEN_NOT_FOUND = "Share_Token_Not_Found"
        private const val API_ERROR_RESERVATION_NOT_FOUND = "Reservation_Not_Found"
    }

    /**
     * Fetches details of individual shared key during recipient flow.
     *
     * @param deviceId the device id for MPG
     * @param rewardsNumber the rewards number of the user
     * @param tripId the trip's confirmation number
     * @param itemId the trip's item ID
     * @param sharedKeyToken the shared key token
     */
    suspend fun build(
            deviceId: String,
            rewardsNumber: String,
            tripId: String,
            itemId: String,
            sharedKeyToken: String,
            isRoomNumberHidden: Boolean
    ): Either<RecipientSharedKeyDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        val request = GetRecipientSharedKeyDetailsRequest(
                RecipientSharedKeyDetailsNetworkParams(
                        tripId = tripId,
                        rewardsNumber = rewardsNumber,
                        itemId = itemId,
                        deviceId = deviceId,
                        sharedKeyToken = sharedKeyToken,
                )
        )

        val response = fetchRequest<GetRecipientSharedKeyDetailsResponse>(request)
        when {
            //API sends token not found in some cases when room number is changed.
            //API sends Reservation Not Found if the sender cancels the reservation.
            response.httpStatusCode == HttpResponseStatus.ERROR_NOT_FOUND &&
                    response.failureMessages.any {
                        it.type.contains(API_ERROR_TOKEN_NOT_FOUND) ||
                                it.type.contains(API_ERROR_RESERVATION_NOT_FOUND)
                    } -> {
                Either.Failure(response.asApiError(API_ERROR_TOKEN_NOT_FOUND))
            }

            !response.isHttpStatusCodeSuccess -> {
                Either.Failure(response.asApiError(response.appErrorMessage))
            }

            else -> {
                mapResponseToRecipientSharedKeyDetails(sharedKeyToken, isRoomNumberHidden, response)?.let { result ->
                    Either.Success(result)
                } ?: Either.Failure(response.asApiError())
            }
        }
    }

    suspend fun buildList(
            existingModels: List<RecipientSharedKeyDetailsModel>?,
            rewardsNumber: String,
            deviceId: String,
            sharedKeyInfoList: List<Triple<String, String, String>>
    ): Either<List<RecipientSharedKeyDetailsModel>, ApiError> =
            withContext(Dispatchers.IO) {
                val isRoomNumberHiddenList = existingModels?.associate { it.sharedKeyToken to it.isRoomNumberHidden }
                val sharedKeyDetailsDeferredResponses = sharedKeyInfoList.map { sharedKeyInfo ->
                    async {
                        val isRoomNumberHidden = isRoomNumberHiddenList?.get(sharedKeyInfo.third).getOrTrue()
                        build(
                                deviceId = deviceId,
                                rewardsNumber = rewardsNumber,
                                tripId = sharedKeyInfo.first,
                                itemId = sharedKeyInfo.second,
                                sharedKeyToken = sharedKeyInfo.third,
                                isRoomNumberHidden = isRoomNumberHidden
                        )
                    }
                }

                val responses = sharedKeyDetailsDeferredResponses.awaitAll()
                val keyDetails = responses.mapNotNull {
                    (it as? Either.Success)?.value
                }

                return@withContext if (keyDetails.isEmpty() && sharedKeyInfoList.isNotEmpty()) {
                    val failure = responses.firstOrNull() as? Either.Failure
                    if (failure?.reason?.message.equals(API_ERROR_TOKEN_NOT_FOUND)) {
                        //Token is invalid, Return an empty list so that it gets deleted from db
                        //API sends token not found in some cases when room number is changed.
                        Either.Success(keyDetails)
                    } else {
                        Either.Failure(
                                failure?.reason
                                        ?: ApiError("Failure to get Recipient Shared Key Details List for $sharedKeyInfoList")
                        )
                    }
                } else {
                    Either.Success(keyDetails)
                }
            }

    /**
     * Maps api response to recipient share key details result.
     *
     * @param response the api response.
     */
    private fun mapResponseToRecipientSharedKeyDetails(
            sharedKeyToken: String,
            isRoomNumberHidden: Boolean,
            response: GetRecipientSharedKeyDetailsResponse
    ): RecipientSharedKeyDetailsModel? {
        val roomInfoMap: Map<String, String?> = response.roomInformationList.associateBy(
                keySelector = { it.roomInformationCode.lowercase() },
                valueTransform = { it.value }
        )
        val roomNumber = roomInfoMap[KEY_ROOM_INFO_ROOM_NUMBER]
        val directions = roomInfoMap[KEY_ROOM_INFO_DIRECTIONS]
        val keyIssueTimestamp = roomInfoMap[KEY_ROOM_INFO_KEY_ISSUED_TIMESTAMP]
        val lockVendor = MobileKeyVendor.from(name = roomInfoMap[KEY_ROOM_INFO_LOCK_VENDOR])
        val mobileKeyStatus = MobileKeyStatus.from(apiValue = response.digitalKeyStatus.code)
        val registrationStatus =
                DeviceRegistrationStatus.from(apiValue = response.sharedKeyRegistrationStatus.code)

        return if (lockVendor == null || registrationStatus == null) {
            null
        } else {
            RecipientSharedKeyDetailsModel(
                    sharedKeyToken = sharedKeyToken,
                    roomNumber = roomNumber,
                    lockVendor = lockVendor,
                    isPhotoIdRequired = response.photoIdCheckRequired.getOrFalse(),
                    digitalKeyStatus = mobileKeyStatus,
                    keyIssuedTimestamp = keyIssueTimestamp,
                    sharedKeyRegistrationStatus = registrationStatus,
                    sharedKeyStatus = SharedKeyStatus.from(response.sharedKeyStatus),
                    isRoomNumberHidden = isRoomNumberHidden,
                    nonRoomAccessInformation = response.nonRoomAccessInfo.orEmpty(),
                    directions = directions
            )
        }
    }
}
