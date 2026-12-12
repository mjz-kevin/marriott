package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.lockframework.v2.KeyManager
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.v10.core.persistence.daos.shared_key.RecipientSharedKeyDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.shared_key.RecipientSharedKeysDao
import com.marriott.mrt.v10.core.persistence.daos.shared_key.SharedKeyInvitesDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.shared_key.PendingInvite
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyInvitesModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyTokenData
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.ReservationInfo
import com.marriott.mrt.v10.core.repositories.observeList
import com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy.LegacyAssignRecipientSharedMobileKeyTokenBuilder
import com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy.LegacyCreateSharedMobileKeyTokenBuilder
import com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy.LegacyRecipientSharedKeyDetailsBuilder
import com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy.LegacyUpdateRecipientSharedMobileKeyBuilder
import com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy.LegacyUpdateSenderSharedMobileKeyStatusBuilder
import com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy.LegacyValidateSharedKeyTokenBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyRecipientSharedKeysBuilder
import com.marriott.mrt.v10.core.util.DeviceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Default policies for [SharedKeyRepository].
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicyFifteenMinutes

/**
 * This observer when retrieving a recipients shared keys
 */
fun <T : BaseModel> MRTModelState<T>.observeSharedKeys(): Flow<LoadingState<T>> =
        observe(expirePolicy, refreshPolicy)

/**
 * This observer when retrieving a recipient shared key details.
 */
fun <T : BaseModel> MRTModelState<T>.observeSharedKeyDetails(): Flow<LoadingState<T>> =
        observe(expirePolicy, refreshPolicy)

/**
 * This observer should only be used when retrieving a list of recipient shared key details.
 */
fun <T : List<U>, U : BaseModel> MRTModelState<T>.observeSharedKeyDetailsList(
        expectedSize: Int? = null,
        forceRefresh: Boolean = false
): Flow<LoadingState<T>> {
    val hasExpired = if (forceRefresh) cachePolicyNoCache else expirePolicy
    return observeList(hasExpired, refreshPolicy, expectedSize)
}

/**
 * This observer should only be used when retrieving a single recipient shared key detail.
 * Emits Shared Key Details if key ready.
 */
fun Flow<LoadingState<RecipientSharedKeyDetailsModel>>.filterMobileKeyReadyValues() =
        this.filter {
            it.value(filterExpired = false)?.digitalKeyStatus == MobileKeyStatus.KEY_READY
        }.mapNotNull {
            it.value(filterExpired = false)
        }.distinctUntilChanged()

/**
 * Repository that provides accessors for Shared Key Mobile Key basic functions.
 */
class SharedKeyRepository @Inject constructor(
        private val mrtModelStateManager: MRTModelStateManager,
        //DAOs
        private val recipientSharedKeyDetailsDao: RecipientSharedKeyDetailsDao,
        private val recipientSharedKeysDao: RecipientSharedKeysDao,
        private val pendingSharedKeyDetailsDao: SharedKeyInvitesDao,
        //Builders
        private val legacyCreateSharedMobileKeyTokenBuilder: LegacyCreateSharedMobileKeyTokenBuilder,
        private val legacyAssignRecipientSharedMobileKeyTokenBuilder: LegacyAssignRecipientSharedMobileKeyTokenBuilder,
        private val legacyValidateSharedKeyTokenBuilder: LegacyValidateSharedKeyTokenBuilder,
        private val legacyUpdateSenderSharedMobileKeyStatusBuilder: LegacyUpdateSenderSharedMobileKeyStatusBuilder,
        private val legacyUpdateRecipientSharedMobileKeyBuilder: LegacyUpdateRecipientSharedMobileKeyBuilder,
        private val legacyRecipientSharedKeyDetailsBuilder: LegacyRecipientSharedKeyDetailsBuilder,
        private val legacyRecipientSharedKeysBuilder: LegacyRecipientSharedKeysBuilder,
        private val featureFlagRepository: FeatureFlagRepository,
        private val createSharedMobileKeyTokenBuilder: CreateSharedMobileKeyTokenBuilder,
        private val confirmSharedKeyInvitationSentBuilder: ConfirmSharedKeyInvitationSentBuilder,
        private val validateSharedKeyTokenBuilder: ValidateSharedKeyTokenBuilder,
        private val recipientSharedKeyDetailsBuilder: RecipientSharedKeyDetailsBuilder,
        private val recipientSharedKeyTokensBuilder: RecipientSharedKeyTokensBuilder,
        private val acceptSharedKeyInvitationBuilder: AcceptSharedKeyInvitationBuilder,
        private val updateSharedKeyStatusBuilder: UpdateSharedKeyStatusBuilder,
        private val keyManager: KeyManager
) {

    /**
     * (Recipient flow) Updates the Room tracked room visibility for the given shared key
     *
     * @param sharedKeyToken - the shared key associated with the room visibility
     * @param isVisible - if the room number is visible
     */
    suspend fun setSharedKeyRoomVisibility(sharedKeyToken: String, isVisible: Boolean) =
            recipientSharedKeyDetailsDao.updateIsRoomNumberHidden(sharedKeyToken, isVisible)

    /**
     * (Recipient flow) The flow for room visibility associated to the given shared key.
     *
     * @param sharedKeyToken - the shared key for the visibility flag
     */
    fun recipientSharedKeyRoomVisibilityFlow(sharedKeyToken: String): Flow<Boolean?> =
            recipientSharedKeyDetailsDao.recipientSharedKeyRoomVisibilityFlow(sharedKeyToken)

    /**
     * This call creates a shared key token.
     *
     * @param tripId - confirmation number of trip.
     * @param itemId - base 64 encoded value.
     * @param propertyCode - 5 digit code to represent property.
     * @param startDate - start date of reservation.
     * @param endDate - end date of reservation.
     */
    suspend fun createSharedKeyToken(
            tripId: String,
            itemId: String,
            propertyCode: String,
            startDate: String,
            endDate: String
    ): LoadingState<SharedKeyTokenData> = if (featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_DTT_SMK_ENABLED
        )
    ) {
        createSharedMobileKeyTokenBuilder.createDigitalKeyShareToken(
                CreateDigitalKeyShareTokenParams(
                        deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                        confirmationNumber = tripId,
                        orderId = itemId,
                        propertyCode = propertyCode,
                        arrivalDate = startDate,
                        departureDate = endDate,
                )
        ).mapToLoadingState()
    } else {
        legacyCreateSharedMobileKeyTokenBuilder.createSharedKeyToken(
                tripId = tripId,
                itemId = itemId,
                propertyCode = propertyCode,
                startDate = startDate,
                endDate = endDate
        ).mapToLoadingState()
    }

    /**
     * Clearing data from SharedKey Database on Signout
     */
    suspend fun signOut() {
        recipientSharedKeyDetailsDao.clearRecipientSharedKeyDetails()
        recipientSharedKeysDao.clearRecipientSharedKeys()
    }

    /**
     * Gets the list of shared keys from DB
     */
    suspend fun getPendingSharedKeys(confirmationNumber: String): Flow<SharedKeyInvitesModel?> {
        return pendingSharedKeyDetailsDao.getSharedKeyInvites(confirmationNumber)
    }

    /**
     * Adds an individual shared key to the repo
     *
     * @param tripId: Confirmation Number
     * @param pendingInvite: Newly added invite
     */
    suspend fun addInvitedSharedKey(tripId: String, pendingInvite: PendingInvite) = withContext(Dispatchers.IO) {
        val sharedKeyInvite = pendingSharedKeyDetailsDao.getSharedKeyInvites(tripId).firstOrNull()
        if (sharedKeyInvite == null) {
            val defaultKeyInviteModel = SharedKeyInvitesModel(tripId, listOf(pendingInvite))
            populateDefaultModelData(defaultKeyInviteModel)
            pendingSharedKeyDetailsDao.insert(defaultKeyInviteModel)
        } else {
            val keyInvite = sharedKeyInvite.copy(pendingInvites = sharedKeyInvite.pendingInvites + pendingInvite)
            keyInvite.addDefaultModelData()
            pendingSharedKeyDetailsDao.update(keyInvite)
        }
    }

    /**
     * This function gets the total number of PendingSharedKeys
     */
    suspend fun getPendingSharedKeyCount(): Int = withContext(Dispatchers.IO) {
        pendingSharedKeyDetailsDao.getSharedKeyCount()
    }

    /**
     * This function deletes all pendingSharedKeys
     */
    suspend fun deletePendingShareKeyInviteModels() = withContext(Dispatchers.IO) {
        pendingSharedKeyDetailsDao.clearAll()
    }

    /**
     * (Recipient flow) Validates a shared key token and returns associated trip data.
     *
     * @param sharedKeyToken the token provided in the shared key invitation.
     */
    suspend fun validateToken(
            sharedKeyToken: String
    ): LoadingState<RecipientSharedKey> {
        return if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_SMK_ENABLED)) {
            validateSharedKeyTokenBuilder.validateToken(
                    token = sharedKeyToken,
                    deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
            ).mapToLoadingState()
        } else {
            legacyValidateSharedKeyTokenBuilder.validateToken(
                    sharedKeyToken = sharedKeyToken,
                    deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
            ).mapToLoadingState()
        }
    }

    /**
     * This call confirms the invitation is sent using the previously created shared key token.
     * This is used to assign the recipient to the shared mobile key during the sender flow.
     *
     * @param trip - the trip information for this shared key invitation
     * @param acceptedSharedKeyTermsAndConditions - flag to show whether terms & conditions are agreed.
     * @param recipientNickName - nick name of the user that sender is intended to share key.
     * @param sharedKeyToken - base 64 encoded representation.
     * @param tokenExpiryTime - token expiry time.
     */
    suspend fun confirmSharedKeyInvitationSent(
            trip: Trip,
            acceptedSharedKeyTermsAndConditions: Boolean,
            recipientNickName: String,
            sharedKeyToken: String,
            tokenExpiryTime: String
    ): LoadingState<Unit> = if (featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_SMK_ENABLED
            )
    ) {
        confirmSharedKeyInvitationSentBuilder.confirmSharedKeyInvitationSent(
                trip = trip,
                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                token = sharedKeyToken,
                expiryTime = tokenExpiryTime,
                recipientNickname = recipientNickName,
                termsAndConditionsAccepted = acceptedSharedKeyTermsAndConditions
        ).mapToLoadingState()
    } else {
        legacyAssignRecipientSharedMobileKeyTokenBuilder.assignSharedMobileKeyToken(
                tripId = trip.confirmationNumber,
                itemId = trip.itemId,
                acceptedSharedKeyTermsAndConditions = acceptedSharedKeyTermsAndConditions,
                recipientNickName = recipientNickName,
                sharedKeyToken = sharedKeyToken,
                tokenExpiryTime = tokenExpiryTime
        ).mapToLoadingState()
    }

    /**
     * Updates the status of an individual shared mobile key.
     *
     * @param trip the trip information
     * @param sharedKeyToken the token of the shared key
     * @param sharedKeyStatus the updated status
     */
    suspend fun updateSharedMobileKeyStatus(
            trip: Trip,
            sharedKeyToken: String,
            sharedKeyStatus: SharedKeyStatus,
            mobileKeyVendor: MobileKeyVendor?
    ): LoadingState<Unit> {
        return if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_SMK_ENABLED)) {
            if (mobileKeyVendor == null) {
                return LoadingState.Error()
            }
            updateSharedKeyStatusBuilder.updateSharedKeyStatus(
                    deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                    trip = trip,
                    sharedKeyToken = sharedKeyToken,
                    sharedKeyStatus = sharedKeyStatus,
                    mobileKeyVendor = mobileKeyVendor,
                    keyManager.vendorSDKVersion(mobileKeyVendor)
            ).mapToLoadingState()
        } else {
            legacyUpdateSenderSharedMobileKeyStatusBuilder.postSharedKeyStatus(
                    tripId = trip.confirmationNumber,
                    itemId = trip.itemId,
                    sharedKeyToken = sharedKeyToken,
                    sharedKeyStatus = sharedKeyStatus
            ).mapToLoadingState()
        }
    }

    /**
     * (Recipient flow) Accepts a shared mobile key during recipient flow.
     */
    suspend fun updateAcceptMobileKeyInvitation(
            params: AcceptMobileKeyInvitationParams
    ): LoadingState<Unit> {
        with(params) {
            return if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_SMK_ENABLED)) {
                if (mobileKeyVendor == null) {
                    return LoadingState.Error(
                            error = ApiError(
                                    message = "Error accepting mobile key invitation. Mobile key vendor is null"
                            )
                    )
                }

                acceptSharedKeyInvitationBuilder.acceptKey(
                        AcceptSharedKeyInvitationParams(
                                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                                sharedKeyToken = sharedKey.sharedKeyToken,
                                recipientGivenName = recipientGivenName,
                                recipientRewardsLevel = recipientRewardsLevel,
                                recipientRewardsLevelDescription = recipientRewardsLevelDescription,
                                recipientRewardsNumber = recipientRewardsNumber,
                                recipientSurname = recipientSurname,
                                reservationInfo = ReservationInfo(
                                        confirmationNumber = sharedKey.tripId,
                                        propertyCode = sharedKey.propertyCode,
                                        arrivalDate = sharedKey.startDate,
                                        departureDate = sharedKey.endDate,
                                ),
                                vendor = mobileKeyVendor,
                                vendorSdkVersion = keyManager.vendorSDKVersion(mobileKeyVendor),
                                customerId = customerId
                        )
                ).mapToLoadingState()
            } else {
                legacyUpdateRecipientSharedMobileKeyBuilder.postAcceptSharedMobileKey(
                        sharedKey = sharedKey,
                        deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                        recipientGivenName = recipientGivenName,
                        recipientRewardsLevel = recipientRewardsLevel,
                        recipientRewardsNumber = recipientRewardsNumber,
                        recipientSurname = recipientSurname
                ).mapToLoadingState()
            }
        }
    }

    /**
     * (Recipient flow) Fetches the shared keys for a given recipient.
     */
    fun getRecipientSharedKeys(): MRTModelState<RecipientSharedKeysModel> = mrtModelStateManager.mrtModelState(
            model = {
                recipientSharedKeysDao.recipientSharedKeysFlow()
            },
            modelBuilder = {
                if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_SMK_ENABLED)) {
                    recipientSharedKeyTokensBuilder.build(
                            deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
                    )
                } else {
                    legacyRecipientSharedKeysBuilder.build(DeviceUtils.Application.getGuestServiceDeviceId())
                }
            },
            persist = {
                recipientSharedKeysDao.insert(it)
            },
            cacheKey = "RecipientSharedKeysModel"
    )

    /**
     * (Recipient flow) Fetches details of individual shared mobile key during recipient flow.
     *
     * @param rewardsNumber the reward number of the user
     * @param sharedKey the shared key whose details to fetch
     */
    fun getRecipientSharedKeyDetails(
            rewardsNumber: String,
            sharedKey: RecipientSharedKey
    ): MRTModelState<RecipientSharedKeyDetailsModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    recipientSharedKeyDetailsDao.recipientSharedKeyDetailsFlow(
                            sharedKeyToken = sharedKey.sharedKeyToken
                    )
                },
                modelBuilder = { existingModel ->
                    if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_SMK_ENABLED)) {
                        recipientSharedKeyDetailsBuilder.build(
                                params = RecipientSharedKeyDetailsParams(
                                        deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                                        rewardsNumber = rewardsNumber,
                                        orderId = sharedKey.itemId,
                                        confirmationNumber = sharedKey.tripId,
                                        arrivalDate = sharedKey.startDate,
                                        departureDate = sharedKey.endDate,
                                        propertyCode = sharedKey.propertyCode,
                                        sharedKeyToken = sharedKey.sharedKeyToken,
                                        isRoomNumberHidden = existingModel?.isRoomNumberHidden.getOrTrue()
                                )
                        )
                    } else {
                        legacyRecipientSharedKeyDetailsBuilder.build(
                                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                                rewardsNumber = rewardsNumber,
                                tripId = sharedKey.tripId,
                                itemId = sharedKey.itemId,
                                sharedKeyToken = sharedKey.sharedKeyToken,
                                isRoomNumberHidden = existingModel?.isRoomNumberHidden.getOrTrue()
                        )
                    }
                },
                persist = {
                    recipientSharedKeyDetailsDao.insert(it)
                },
                cacheKey = "${sharedKey.sharedKeyToken} RecipientSharedKeyDetailsModel"
        )
    }

    /**
     * (Recipient flow) Fetches shared mobile key details for the list of shared keys in [RecipientSharedKeysModel]
     *
     * @param rewardsNumber - the rewards number of the user
     * @param recipientSharedKeys - recipient shared keys
     */
    fun getRecipientSharedKeyDetails(
            rewardsNumber: String,
            recipientSharedKeys: RecipientSharedKeysModel
    ): MRTModelState<List<RecipientSharedKeyDetailsModel>> {
        //Map to Triple - 1. Trip ID  2. Item ID  3.Shared Key Token
        val sharedKeyInfoList = recipientSharedKeys.sharedKeys.map {
            Triple(it.tripId, it.itemId, it.sharedKeyToken)
        }
        val sharedKeyTokens = recipientSharedKeys.sharedKeys.map { it.sharedKeyToken }
        return mrtModelStateManager.mrtModelStateList(
                sort = { it },
                model = {
                    recipientSharedKeyDetailsDao.recipientSharedKeyDetailsFlow(
                            sharedKeyTokenList = sharedKeyTokens
                    )
                },
                modelBuilder = { existingModels ->
                    if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_SMK_ENABLED)) {
                        val params = recipientSharedKeys.sharedKeys.toParams(
                                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                                rewardsNumber = rewardsNumber,
                                existingModels = existingModels
                        )
                        recipientSharedKeyDetailsBuilder.buildList(params = params)
                    } else {
                        legacyRecipientSharedKeyDetailsBuilder.buildList(
                                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                                rewardsNumber = rewardsNumber,
                                sharedKeyInfoList = sharedKeyInfoList,
                                existingModels = existingModels,
                        )
                    }
                },
                persist = {
                    val invalidTokenList = sharedKeyTokens.minus(it.map { item -> item.sharedKeyToken }.toSet())
                    recipientSharedKeyDetailsDao.deleteRecipientSharedKeyDetailsList(invalidTokenList)
                    recipientSharedKeyDetailsDao.insert(it)
                },
                cacheKey = "$rewardsNumber ${sharedKeyInfoList.sortedBy { it.first }.hashCode()} RecipientSharedKeyDetailsModel"
        )
    }

    /**
     * Maps a list of [RecipientSharedKey] to [RecipientSharedKeyDetailsParams].
     *
     * @param rewardsNumber the guest's rewards number.
     * @param deviceId the guest service device ID.
     * @param existingModels the list of existing models.
     */
    private fun List<RecipientSharedKey>.toParams(
            rewardsNumber: String,
            deviceId: String,
            existingModels: List<RecipientSharedKeyDetailsModel>?
    ): List<RecipientSharedKeyDetailsParams> {
        return map { sharedKey ->
            // Retain the room number visibility preference from the existing model.
            // This state is only persisted on device.
            val isRoomNumberHidden = existingModels?.find {
                it.sharedKeyToken == sharedKey.sharedKeyToken
            }?.isRoomNumberHidden.getOrTrue()

            RecipientSharedKeyDetailsParams(
                    deviceId = deviceId,
                    rewardsNumber = rewardsNumber,
                    orderId = sharedKey.itemId,
                    confirmationNumber = sharedKey.tripId,
                    arrivalDate = sharedKey.startDate,
                    departureDate = sharedKey.endDate,
                    propertyCode = sharedKey.propertyCode,
                    sharedKeyToken = sharedKey.sharedKeyToken,
                    isRoomNumberHidden = isRoomNumberHidden
            )
        }
    }
}

/**
 * Required data for Recipient flow to accept the shared mobile key invitation
 *
 * @property sharedKey the shared key to accept.
 * @property recipientGivenName the recipient's first name.
 * @property recipientSurname the recipient's last name.
 * @property recipientRewardsNumber the recipient's rewards number.
 * @property recipientRewardsLevel the recipient's rewards level.
 * @property recipientRewardsLevelDescription the recipient's rewards level description.
 * @property mobileKeyVendor the lock vendor associated with the mobile key invitation
 * @property customerId recipient's customer id
 */
data class AcceptMobileKeyInvitationParams(
        val sharedKey: RecipientSharedKey,
        val recipientGivenName: String,
        val recipientSurname: String,
        val recipientRewardsNumber: String,
        val recipientRewardsLevel: String,
        val recipientRewardsLevelDescription: String,
        val mobileKeyVendor: MobileKeyVendor?,
        val customerId: String
)
