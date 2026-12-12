package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.observeNoCache
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.trips.common.RegistrationResult
import com.marriott.mrt.v10.features.trips.common.VerifyDeviceRegistrationParams
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class SharedMobileKeysInvitationViewModelTest :
    MarriottBaseViewModelTest<SharedMobileKeysInvitationState, SharedMobileKeysInvitationEvents, SharedMobileKeysInvitationViewModel>() {

    private val sharedKeyRepo: SharedKeyRepository = mockk(relaxed = true)
    private val applicationScope: CoroutineScope = testScope
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val mobileKeyRepository: MobileKeyRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val sharedKeyAnalytics: SharedMobileKeyAnalytics = mockk(relaxed = true)
    private val mobileKeyAnalytics: MobileKeyCardAnalytics = mockk(relaxed = true)
    private val userRewardsState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    private val sharedKeyToken = "sharedToken"
    private val tripId = "123456789"
    private val itemId = "123456789_"
    private val propertyCode = "MC"
    private val startDate = "01/12/2024"
    private val endDate = "02/12/2024"
    private val roomNumber = "101A"
    private val lockVendor = MobileKeyVendor.ONITY
    private val givenFirstName = "Taco"

    override fun viewModelProvider(): SharedMobileKeysInvitationViewModel =
            SharedMobileKeysInvitationViewModel(
                    applicationScope,
                    configRepository,
                    userRepository,
                    sharedKeyRepo,
                    mobileKeyRepository,
                    contentResolver,
                    sharedKeyAnalytics,
                    mobileKeyAnalytics,
                    featureFlagRepository,
            )

    @Before
    fun testSetup() {
        mockUserRepo() // Required for init block
        setupViewModel()
    }

    @Test
    fun `test verify viewState is updated to CustomerName on initialize`() {
        viewModel.viewState.value?.customerGivenName isEqualTo givenFirstName
    }

    @Test
    fun `test display terms of use is dispayed`() {
        val nativeAppLink = "https://Marriott"
        val configModel = FakeModels.configModel(
                primaryKey = ConfigModelKeys.KEY_DIGITAL_KEY_TERMS_AND_CONDITIONS_URL
        )
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        every { configModel.getFullMobileNativeAppLink(any(), any()) } returns nativeAppLink

        viewModel.onDisplayTermsOfUse()
        verifyEvent(SharedMobileKeysInvitationEvents.DisplayTermsOfUse(nativeAppLink))
    }

    @Test
    fun `test closeButton, verify closed event triggered`() {
        viewModel.onCloseButton()
        verifyEvent(SharedMobileKeysInvitationEvents.Close)
    }

    @Test
    fun `test attempt mobile key registration failed, display Error`() {
        mockAcceptKey()
        mockGetRecipientSharedKeyDetails()
        viewModel.setToken(sharedKeyToken)
        viewModel.onAcceptKeyButton()
        verifyEvent(SharedMobileKeysInvitationEvents.DisplayErrorMessage)
    }

    @Test
    fun `test onAcceptKeyButton, recipient photo Id Required`() {
        mockAcceptKey()
        mockGetRecipientSharedKeyDetails(photoRequired = true)
        viewModel.setToken(sharedKeyToken)
        viewModel.onAcceptKeyButton()
        verifyEvent(SharedMobileKeysInvitationEvents.DisplayPhotoIdRequiredDialog)
    }

    @Test
    fun `test Accepted Invitation failed, display error message `() {
        mockAcceptKey()
        mockGetRecipientSharedKeyDetails(photoRequired = true)
        viewModel.setToken(sharedKeyToken)
        viewModel.onAcceptKeyButton()
        mockVerifyRegistration()
        mockBindMpg()
        coEvery {
            sharedKeyRepo.updateAcceptMobileKeyInvitation(
                    any()
            )
        } returns LoadingState.Error()
        viewModel.onPhotoIdRequiredDialogClicked(true)
        verifyEvent(SharedMobileKeysInvitationEvents.DisplayErrorMessage)
    }

    @Test
    fun `test display Accepted dialog and Success dismiss dialog when submitAcceptInvite is successful`() {
        mockAcceptKey()
        mockGetRecipientSharedKeyDetails(photoRequired = true)
        viewModel.setToken(sharedKeyToken)
        viewModel.onAcceptKeyButton()
        mockVerifyRegistration()
        mockBindMpg()
        coEvery {
            sharedKeyRepo.updateAcceptMobileKeyInvitation(
                    any()
            )
        } returns LoadingState.Success(Unit)

        coEvery { sharedKeyRepo.getRecipientSharedKeys().observeNoCache() } returns
                flow {
                    LoadingState.Success(
                            RecipientSharedKeysModel(
                                    sharedKeys = listOf(stubbedRecipientSharedKey()),
                                    count = 1
                            )
                    )
                }
        viewModel.onPhotoIdRequiredDialogClicked(true)
        verifyEvent(SharedMobileKeysInvitationEvents.DisplayAcceptedDialog)
        verifyEvent(SharedMobileKeysInvitationEvents.SuccessDismissDialog)
    }

    @Test
    fun `test key status is not invited, show unavailable error`() {
        mockAcceptKey()
        mockGetRecipientSharedKeyDetails(keyStatus = SharedKeyStatus.DENIED)
        viewModel.setToken(sharedKeyToken)
        viewModel.onAcceptKeyButton()
        verifyEvent(SharedMobileKeysInvitationEvents.DisplaySharedKeyUnavailableDialog)
    }

    @Test
    fun `test show unavailable error, when shared key validateToken is in error`() {
        mockAcceptKey()
        coEvery {
            sharedKeyRepo.validateToken(
                    sharedKeyToken = sharedKeyToken
            )
        } returns LoadingState.Error()
        viewModel.setToken(sharedKeyToken)
        viewModel.onAcceptKeyButton()
        verifyEvent(SharedMobileKeysInvitationEvents.DisplaySharedKeyUnavailableDialog)
    }

    private fun mockAcceptKey() {
        val response = recipientSharedKeyTokenResponse()

        val recipientDetailsModel: MRTModelState<RecipientSharedKeyDetailsModel> =
                mockk(relaxed = true)

        every { userRepository.rewards } returns userRewardsState
        every { userRepository.rewards.observeUser() } returns
                flowOf(
                        LoadingState.Success(
                                FakeModels.userRewardsModel()
                        )
                )
        // Shared key repo
        coEvery {
            sharedKeyRepo.validateToken(
                    sharedKeyToken = sharedKeyToken
            )
        } returns
                LoadingState.Success(
                        response
                )
        every {
            sharedKeyRepo.getRecipientSharedKeyDetails(any<String>(), any<RecipientSharedKey>())
        } returns recipientDetailsModel
    }

    private fun mockUserRepo() {
        coEvery { userRepository.userInfo.observeUser() } returns
                flowOf(
                        LoadingState.Success(
                                FakeModels.userInfoModel(
                                        customerId = tripId,
                                        localizedGivenName = givenFirstName
                                )
                        )
                )
    }

    private fun recipientSharedKeyTokenResponse() =
            RecipientSharedKey(
                    sharedKeyToken = sharedKeyToken,
                    tripId = tripId,
                    itemId = itemId,
                    propertyCode = propertyCode,
                    startDate = startDate,
                    endDate = endDate
            )

    private fun mockBindMpg() = coEvery {
        mobileKeyRepository.bindReservationToMPG(
                tripId,
                lockVendor,
                propertyCode,
                startDate,
                sharedKeyToken
        )
    } returns LoadingState.Success(DeviceRegistrationStatus.REGISTERED)

    private fun mockVerifyRegistration() =
            coEvery {
                viewModel.verifyDeviceRegistration(
                        VerifyDeviceRegistrationParams(
                                any(),
                                any(),
                                any(),
                                any(),
                                any(),
                                sharedKeyToken = sharedKeyToken,
                                roomNumber = roomNumber,
                                any(),
                                any()
                        )
                )
            } returns RegistrationResult.Complete

    private fun mockGetRecipientSharedKeyDetails(
            photoRequired: Boolean = false,
            keyStatus: SharedKeyStatus = SharedKeyStatus.INVITED
    ) {
        every {
            sharedKeyRepo.getRecipientSharedKeyDetails(any<String>(), any<RecipientSharedKey>())
                    .observeNoCache()
        } returns flowOf(
                LoadingState.Success(
                        stubbedRecipientSharedKeyDetailsModel(photoRequired, keyStatus)
                )
        )

    }

    private fun stubbedRecipientSharedKey() = RecipientSharedKey(
            sharedKeyToken = sharedKeyToken,
            tripId = tripId,
            itemId = itemId,
            propertyCode = propertyCode,
            startDate = startDate,
            endDate = endDate
    )

    private fun stubbedRecipientSharedKeyDetailsModel(
            isPhotoRequired: Boolean = false,
            sharedKeyStatus: SharedKeyStatus = SharedKeyStatus.INVITED
    ) = RecipientSharedKeyDetailsModel(
            sharedKeyToken = sharedKeyToken,
            roomNumber = roomNumber,
            lockVendor = lockVendor,
            sharedKeyRegistrationStatus = DeviceRegistrationStatus.NOT_REGISTERED,
            sharedKeyStatus = sharedKeyStatus,
            isPhotoIdRequired = isPhotoRequired,
            isRoomNumberHidden = false,
            nonRoomAccessInformation = listOf(""),
            digitalKeyStatus = MobileKeyStatus.NONE,
            directions = "",
            keyIssuedTimestamp = ""
    )
}
