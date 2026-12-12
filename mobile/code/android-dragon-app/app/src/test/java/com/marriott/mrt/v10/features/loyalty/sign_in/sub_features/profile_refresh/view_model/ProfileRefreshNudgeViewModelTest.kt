package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale

class ProfileRefreshNudgeViewModelTest :
    MarriottBaseViewModelTest<ProfileRefreshNudgeState, ProfileRefreshNudgeEvent, ProfileRefreshNudgeViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val nudgeUtils: NudgeUtils = mockk(relaxed = true)
    private val profileRefreshUtils: ProfileRefreshUtils = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val profileRefreshNudgeAnalytics: ProfileRefreshNudgeAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): ProfileRefreshNudgeViewModel = ProfileRefreshNudgeViewModel(
            userRepository,
            contentResolver,
            nudgeUtils,
            profileRefreshUtils,
            featureFlagRepository,
            profileRefreshNudgeAnalytics
    )

    @Test
    fun `initial state check`() {
        //when
        setupViewModel()

        //then
        viewModel.buildInitialState() isEqualTo ProfileRefreshNudgeState()
    }

    @Test
    fun `given phone and email and country code is cn and phone is auth enabled when set data then display phone and email and unverified tag`() {
        //Given
        every { contentResolver.getString(any()) } returns "testString"
        val addressModelMock = FakeModels.userAddressModel(countryCode = Locale.CHINA.country)
        val userInfoModelMock = FakeModels.userInfoModel(
                addresses = listOf(addressModelMock)
        )
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(userInfoModelMock)
        )
        setupViewModel()

        // when
        viewModel.setData(false)

        //then
        currentState.phoneNumberText isEqualTo "testString: 2345678901"
        currentState.emailAddressText isEqualTo "testString: unit-test@marriott.com"
        currentState.isPhoneNumberAuthEnabled isEqualTo false
    }

    @Test
    fun `given country code is cn and phone is empty when set data then hide phone and email and edit button`() {
        //given
        Locale.setDefault(Locale.CHINA)
        every { contentResolver.getString(any()) } returns "testString"
        val userPhoneModelMock = FakeModels.userPhoneModel(phoneNumber = "")
        val addressModelMock = FakeModels.userAddressModel(countryCode = Locale.CHINA.country)
        val userInfoModelMock = FakeModels.userInfoModel(
                phones = listOf(userPhoneModelMock),
                addresses = listOf(addressModelMock)
        )
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(userInfoModelMock)
        )
        setupViewModel()

        //when
        viewModel.setData(false)

        //then
        currentState.showPhoneNumber isEqualTo false
        currentState.showEmailAddress isEqualTo false
        currentState.showEditPersonalInformationButton isEqualTo false
    }

    @Test
    fun `given phone and email and country code is cn and phone is auth enabled when set data then phone number auth status is enabled`() {
        //Given
        every { contentResolver.getString(any()) } returns "testString"
        val addressModelMock = FakeModels.userAddressModel(countryCode = Locale.CHINA.country)
        val userInfoModelMock = FakeModels.userInfoModel(
                addresses = listOf(addressModelMock)
        )
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(userInfoModelMock)
        )
        setupViewModel()

        // when
        viewModel.setData(true)

        //then
        currentState.isPhoneNumberAuthEnabled isEqualTo true
    }

    @Test
    fun `given closed button clicked when method is called then event is sent`() {
        //given
        setupViewModel()

        //when
        viewModel.onCloseClicked()

        //then
        verifyEvent(ProfileRefreshNudgeEvent.CloseEvent)
    }

    @Test
    fun `given hrt is enabled when method is called then personal information event is sent`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        setupViewModel()

        //when
        viewModel.onEditPersonalInformationClicked()

        //then
        verifyEvent(ProfileRefreshNudgeEvent.NavigateToPersonalInformationEvent)
    }

    @Test
    fun `given hrt is disabled when method is called then mfa event is sent and profile refresh is doing`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false
        setupViewModel()

        //when
        viewModel.onEditPersonalInformationClicked()

        //then
        verifyEvent(ProfileRefreshNudgeEvent.NavigateToMFA)
    }

    @Test
    fun `given profile refresh nudge is displayed and phone is auth when method is called then reset profile refresh time and sent profile refresh successfully event and close event`() {
        //given
        Locale.setDefault(Locale.CHINA)
        every {
            contentResolver.getString(
                    R.string.PROFILE_REFRESH_EDIT_ADD_PHONE_NUMBER_BUTTON_TEXT
            )
        } returns "add phone number"
        every {
            contentResolver.getString(
                    R.string.PROFILE_REFRESH_CONFIRM_BUTTON_TEXT
            )
        } returns "confirm"
        val addressModelMock = FakeModels.userAddressModel(countryCode = Locale.CHINA.country)
        val userInfoModelMock = FakeModels.userInfoModel(
                addresses = listOf(addressModelMock)
        )
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(userInfoModelMock)
        )
        setupViewModel()
        viewModel.setData(isPhoneNumberAuthEnabled = true)

        //when
        viewModel.onConfirmClicked()

        //then
        verify { nudgeUtils.resetProfileRefreshTime() }
        verify {
            profileRefreshUtils.sendProfileRefreshEvent(
                    ProfileRefreshEvent.ProfileRefreshSuccess
            )
        }
        verifyEvent(ProfileRefreshNudgeEvent.CloseEvent)
    }

    @Test
    fun `given profile refresh nudge is displayed and phone is unAuth when method is called then sent verify mobile phone event`() {
        //given
        Locale.setDefault(Locale.CHINA)
        every {
            contentResolver.getString(
                    R.string.PROFILE_REFRESH_EDIT_VERIFY_BUTTON_TEXT
            )
        } returns "Verify"
        every {
            contentResolver.getString(
                    R.string.PROFILE_REFRESH_CONFIRM_BUTTON_TEXT
            )
        } returns "confirm"

        val userInfoModelMock = defaultData<UserInfoModel>().copy(
                addresses = listOf(
                        defaultData<UserAddressModel>().copy(
                                countryCode = Locale.CHINA.country,
                        )
                ),
                emails = listOf(
                        defaultData<UserEmailModel>().copy(
                                emailAddress = "email@email.com"
                        )
                ),
                phones = listOf(
                        defaultData<UserPhoneModel>().copy(
                                phoneNumber = "2345678901"
                        )
                )
        )

        every { userRepository.userInfo } returns mockCustomerModelStateSuccess(userInfoModelMock)

        setupViewModel()
        viewModel.setData(isPhoneNumberAuthEnabled = false)

        //when
        viewModel.onConfirmClicked()

        //then
        verifyEvent(ProfileRefreshNudgeEvent.NavigateToVerifyMobilePhoneEvent("2345678901"))
    }
}
