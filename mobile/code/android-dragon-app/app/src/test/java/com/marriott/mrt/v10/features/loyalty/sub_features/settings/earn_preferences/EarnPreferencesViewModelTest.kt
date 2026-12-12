package com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.Partner
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model.EarnPreferencesAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model.EarnPreferencesEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model.EarnPreferencesState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model.EarnPreferencesViewModel
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Ignore
import org.junit.Test

class EarnPreferencesViewModelTest :
    MarriottBaseViewModelTest<EarnPreferencesState, EarnPreferencesEvents, EarnPreferencesViewModel>() {
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val analytics: EarnPreferencesAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): EarnPreferencesViewModel = EarnPreferencesViewModel(
            contentResolver = contentResolver,
            lookupsRepository = lookupsRepository,
            userRepository = userRepository,
            analytics = analytics
    )

    override fun setup() {
        super.setup()
        setupLookUpsMocks()
        setupUserRewardsMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given preferredEarnCurrencyCode is HP when viewModel is initialized then verify the isPointsCurrencySelected is TRUE`() {
        // given
        setupUserRewardsMocks("HP")

        // when
        setupViewModel()

        // then
        currentState.isPointsCurrencySelected.isEqualTo(true)
    }

    @Test
    fun `given preferredEarnCurrencyCode is HP when viewModel is initialized then verify displayMilesEntryFields is TRUE`() {
        // given
        setupUserRewardsMocks("MI")

        // when
        setupViewModel()

        // then
        currentState.displayMilesEntryFields.isEqualTo(true)
    }

    @Test
    fun `given preferredEarnCurrencyCode is MI when viewModel is initialized then verify the isMilesCurrencySelected is TRUE`() {
        // given
        setupUserRewardsMocks("MI")

        // when
        setupViewModel()

        // then
        currentState.isMilesCurrencySelected.isEqualTo(true)
    }

    @Test
    fun `given rewards partner account is account when viewModel is initialized then verify freqFlyNumber state is account`() {
        // given
        setupUserRewardsMocks()

        // when
        setupViewModel()

        // then
        currentState.freqFlyNumber.isEqualTo("account")
    }

    @Test
    fun `given viewModel is initialized when back button is clicked then expect NavigateBack event`() {
        // given
        setupViewModel()

        // when
        viewModel.onBackClicked()

        // then
        verifyEvent(EarnPreferencesEvents.NavigateBack)
    }

    @Test
    fun `given viewModel is initialized when PointsRadioButton is clicked then expect displayMilesEntryFields is FALSE`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickPointsRadioButton()

        // then
        currentState.displayMilesEntryFields.isEqualTo(false)
    }

    @Test
    fun `given viewModel is initialized when PointsRadioButton is clicked then expect isPointsCurrencySelected is TRUE`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickPointsRadioButton()

        // then
        currentState.isPointsCurrencySelected.isEqualTo(true)
    }

    @Test
    fun `given viewModel is initialized when PointsRadioButton is clicked then expect isMilesCurrencySelected is FALSE`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickPointsRadioButton()

        // then
        currentState.isMilesCurrencySelected.isEqualTo(false)
    }

    @Test
    fun `given viewModel is initialized when MilesRadioButton is clicked then expect displayMilesEntryFields is TRUE`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickMilesRadioButton()

        // then
        currentState.displayMilesEntryFields.isEqualTo(true)
    }

    @Test
    fun `given viewModel is initialized when MilesRadioButton is clicked then expect isPointsCurrencySelected is FALSE`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickMilesRadioButton()

        // then
        currentState.isPointsCurrencySelected.isEqualTo(false)
    }

    @Test
    @Ignore(
        "CoroutinesInternalError: Fatal exception in coroutines machinery for DispatchedContinuation[Dispatchers.IO, Continuation at CnPrivacySummaryConsentLoadHelper]"
    )
    fun `given viewModel is initialized when MilesRadioButton is clicked then expect isMilesCurrencySelected is TRUE`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickMilesRadioButton()

        // then
        currentState.isMilesCurrencySelected.isEqualTo(true)
    }

    /*
    TODO - commenting out due to flaky test until Loyalty can update
    @Test
    fun `given viewModel is initialized when selectedPos is ONE then expect milesAirlinesEmptyErrorMsg is Invalid airline program`() {
        // given
        every {
            contentResolver.getString(
                    R.string.INVALID_AIRLINE_PARTNER_PROGRAM_TEXT
            )
        } returns "Invalid airline program"
        setupLookUpsMocks(partnerTypesDataItemList = emptyList())
        setupViewModel()

        // when
        viewModel.selectedAirline(selectedPos = 1)

        // then
        currentState.milesAirlinesEmptyErrorMsg.isEqualTo("Invalid airline program")
    }*/

    @Test
    fun `given viewModel is initialized when freqFlyNumber is ABC123 then expect freqFlyNumber is ABC123 and milesFeqFlyEmptyErrorMsg is null`() {
        // given
        setupViewModel()

        // when
        viewModel.onFreqFlyNumberUpdated("ABC123")

        // then
        currentState.freqFlyNumber.isEqualTo("ABC123")
        currentState.milesFeqFlyEmptyErrorMsg.isEqualTo(null)
    }

    @Test
    fun `given viewModel is initialized when save preference is clicked then expect milesAirlinesEmptyErrorMsg is ABC123 and milesFeqFlyEmptyErrorMsg is null`() {
        // given
        every {
            contentResolver.getString(
                    R.string.INVALID_AIRLINE_PARTNER_PROGRAM_TEXT
            )
        } returns "Invalid airline"

        every {
            contentResolver.getString(R.string.INVALID_FREQUENT_FLYER_PROGRAM_NUMBER_TEXT)
        } returns "Invalid frequent flyer"
        setupLookUpsMocks(emptyList())
        setupViewModel()

        // when
        viewModel.onFreqFlyNumberUpdated("ABC123")
        viewModel.onSavePrefClicked()

        // then
        currentState.milesAirlinesEmptyErrorMsg.isEqualTo("Invalid airline")
        currentState.milesFeqFlyEmptyErrorMsg.isEqualTo(null)
    }

    @Test
    fun `given viewModel is initialized when save preference is clicked then expect milesFeqFlyEmptyErrorMsg is null`() {
        // given
        every {
            contentResolver.getString(R.string.INVALID_FREQUENT_FLYER_PROGRAM_NUMBER_TEXT)
        } returns "Invalid frequent flyer"
        setupLookUpsMocks(emptyList())
        setupViewModel()

        // when
        viewModel.onFreqFlyNumberUpdated("")
        viewModel.onSavePrefClicked()

        // then
        currentState.milesFeqFlyEmptyErrorMsg.isEqualTo("Invalid frequent flyer")
    }

    @Test
    fun `given viewModel is initialized when save preference is clicked then expect ShowSuccessEvent event`() {
        // given
        every {
            contentResolver.getString(
                    R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT
            )
        } returns "Profile updated."
        every {
            contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT)
        } returns "Your changes have been saved."
        updateEarnPreferencesMock()
        setupViewModel()

        // when
        viewModel.onFreqFlyNumberUpdated("AvC123")
        viewModel.onClickPointsRadioButton()
        viewModel.onSavePrefClicked()

        // then
        verifyEvent(
                EarnPreferencesEvents.ShowSuccessEvent(
                        "Profile updated.\nYour changes have been saved."
                )
        )
    }

    @Test
    fun `given loading state for update earn preferences when save preference is clicked then expect isSaveButtonLoading is TRUE`() {
        // given
        updateEarnPreferencesMock(
                LoadingState.Loading()
        )
        setupViewModel()

        // when
        viewModel.onFreqFlyNumberUpdated("AvC123")
        viewModel.onClickPointsRadioButton()
        viewModel.onSavePrefClicked()

        // then
        currentState.isSaveButtonLoading.isEqualTo(true)
    }

    /*
    TODO - commenting out due to flaky test until Loyalty can update
    @Test
    fun `given error state for update earn preferences when save preference is clicked then expect ShowErrorEvent and isSaveButtonLoading is FALSE`() {
        // given
        val errorState = LoadingState.Error<Unit>(
                error = ApiError(message = "Network Error"),
                isValueExpired = false,
                currentTime = System.currentTimeMillis()
        )
        updateEarnPreferencesMock(
                errorState
        )
        setupViewModel()

        // when
        viewModel.onFreqFlyNumberUpdated("AvC123")
        viewModel.onClickPointsRadioButton()
        viewModel.onSavePrefClicked()

        // then
        verifyEvent(EarnPreferencesEvents.ShowErrorEvent("Network Error"))
        currentState.isSaveButtonLoading.isEqualTo(false)
    }*/

    private fun updateEarnPreferencesMock(
            state: LoadingState<Unit> = LoadingState.Success(Unit)
    ) {
        every { contentResolver.getString(R.string.REWARDS_POINTS) } returns "Points"
        every { contentResolver.getString(R.string.REWARDS_MILES) } returns "Miles"
        coEvery {
            userRepository.updateEarnPreferences(
                    customerId = "customerId",
                    isHpCurrencySelected = true,
                    currencyDescription = "Points",
                    currencyCode = "HP",
                    accountNumber = "AvC123",
                    airLineCode = "code"
            )
        } returns flowOf(state)
    }

    private fun setupLookUpsMocks(
            partnerTypesDataItemList: List<DataItem> = listOf(
                    DataItem(
                            code = "code",
                            label = "label",
                            description = "description"
                    )
            )
    ) {
        every { lookupsRepository.partnerTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        dataItemList = partnerTypesDataItemList
                )
        )
        every { lookupsRepository.currencyTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        dataItemList = listOf(
                                DataItem(
                                        code = "HP",
                                        label = "labelHP",
                                        description = "descriptionHP"
                                ),
                                DataItem(
                                        code = "MI",
                                        label = "labelMI",
                                        description = "descriptionMI"
                                )
                        )
                )
        )
    }

    private fun setupUserRewardsMocks(
            preferredEarnCurrencyCode: String = ""
    ) {
        every {
            userRepository.rewards
        } returns mockCustomerModelStateSuccess(
                defaultData<UserRewardsModel>().copy(
                        altCustomerId = "customerId",
                        partner = Partner(
                                code = "code",
                                account = "account"
                        ),
                        preferredEarnCurrencyCode = preferredEarnCurrencyCode,
                )
        )
    }

}
