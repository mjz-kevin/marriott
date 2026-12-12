package com.marriott.mrt.v10.features.common.mfa

import android.telephony.PhoneNumberUtils
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.features.common.mfa.view_model.UpdateMobileAnalytics
import com.marriott.mrt.v10.features.common.mfa.view_model.UpdateMobileNumberEvent
import com.marriott.mrt.v10.features.common.mfa.view_model.UpdateMobileNumberState
import com.marriott.mrt.v10.features.common.mfa.view_model.UpdateMobileNumberViewModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class UpdateMobileNumberViewModelTest :
    MarriottBaseViewModelTest<UpdateMobileNumberState, UpdateMobileNumberEvent, UpdateMobileNumberViewModel>() {

    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val analytics: UpdateMobileAnalytics = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    override fun viewModelProvider(): UpdateMobileNumberViewModel = UpdateMobileNumberViewModel(
            lookupsRepository,
            userRepository,
            analytics,
            mrtContentResolver,
            authManager
    )

    override fun setup() {
        super.setup()
        setUpMock()
        mockkStatic(PhoneNumberUtils::class)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkStatic(PhoneNumberUtils::class)
    }

    @Test
    fun `given viewModel is initialized when onCloseClicked with successMessage MFA_TWO_STEP_VERIFICATION_TURNED_ON then expect NavigateCloseEvent is triggered`() {
        // given
        every {
            authManager.customerIdOrEmpty
        } returns "id"
        every {
            mrtContentResolver.getString(
                    R.string.MFA_TWO_STEP_VERIFICATION_TURNED_ON
            )
        } returns "Two-step verification is now turned on."

        every {
            mrtContentResolver.getString(R.string.MFA_ADD_MOBILE_NUMBER_CONFIRMATION)
        } returns "You've added a mobile phone number."
        setupViewModel()

        // when
        viewModel.setArgs(shouldUpdateAuthPref = true, isMFAEnabled = true)
        viewModel.mobileTextWatcher("1234567890")
        viewModel.onCloseClicked()

        // then
        verifyEvent(
                UpdateMobileNumberEvent.NavigateCloseEvent(
                        "You've added a mobile phone number. Two-step verification is now turned on."
                )
        )
    }

    @Test
    fun `given viewModel is initialized when onCloseClicked with successMessage MFA_TWO_STEP_VERIFICATION_TURNED_OFF then expect NavigateCloseEvent is triggered`() {
        // given
        every {
            authManager.customerIdOrEmpty
        } returns "id"
        every {
            mrtContentResolver.getString(
                    R.string.MFA_TWO_STEP_VERIFICATION_TURNED_OFF
            )
        } returns "Two-step verification is now turned off."

        every {
            mrtContentResolver.getString(R.string.MFA_ADD_MOBILE_NUMBER_CONFIRMATION)
        } returns "You've added a mobile phone number."
        setupViewModel()

        // when
        viewModel.setArgs(shouldUpdateAuthPref = true, isMFAEnabled = false)
        viewModel.mobileTextWatcher("1234567890")
        viewModel.onCloseClicked()

        // then
        verifyEvent(
                UpdateMobileNumberEvent.NavigateCloseEvent(
                        "You've added a mobile phone number. Two-step verification is now turned off."
                )
        )
    }

    @Test
    fun `given viewModel is initialized when openDialingCodeDropDown is triggered then verify ShowDialingCode event is triggered`() {
        //given
        var dropDownList = listOf(
                "USA (+1)",
            "Armenia (+374)",
            "Philippines (+63)",
            "Syrian Arab Republic (+963)",
                "India (+91)",
            "Canada (+1)"
        )
        setupViewModel()

        //when
        viewModel.openDialingCodeDropDown()

        //then
        verifyEvent(UpdateMobileNumberEvent.ShowDialingCode(dropDownList))
    }

    @Test
    fun `given viewModel is initialized when mobileTextWatcher is triggered then check state is updated`() {
        //given
        setupViewModel()

        //when
        viewModel.mobileTextWatcher("")

        //then
        currentState.phoneNumberErrorMsg isEqualTo R.string.EDIT_GUEST_INFO_PHONE_ERROR_TITLE
    }

    @Test
    fun `given viewModel is initialized when updateUserPhoneNumber is Error then check event is triggered`() {
        //given
        every { PhoneNumberUtils.normalizeNumber("7777777777") } returns "7777777777"
        updateUserPhoneNumberErrorMock()
        setupViewModel()

        //when
        viewModel.mobileTextWatcher("7777777777")
        viewModel.handleSubmitButtonClick()

        //then
        verifyEvent(UpdateMobileNumberEvent.ShowErrorEvent("error"))
    }

    @Test
    fun `given viewModel is initialized when updateUserPhoneNumber is Success then check event is triggered`() {
        //given
        every {
            authManager.customerIdOrEmpty
        } returns "id"
        every {
            mrtContentResolver.getString(
                    R.string.MFA_TWO_STEP_VERIFICATION_TURNED_ON
            )
        } returns "Two-step verification is now turned on."

        every {
            mrtContentResolver.getString(R.string.MFA_ADD_MOBILE_NUMBER_CONFIRMATION)
        } returns "You've added a mobile phone number."
        every { PhoneNumberUtils.normalizeNumber("7777777777") } returns "7777777777"
        updatePhoneNumberSuccessMock()
        setupViewModel()

        //when
        viewModel.mobileTextWatcher("7777777777")
        viewModel.setArgs(shouldUpdateAuthPref = true, isMFAEnabled = true)
        viewModel.handleSubmitButtonClick()

        // then
        verifyEvent(
                UpdateMobileNumberEvent.NavigateCloseEvent(
                        "You've added a mobile phone number. Two-step verification is now turned on."
                )
        )
    }

    private fun setUpMock() {
        val countryDialingCodeLookUpModel = defaultData<LookupModel>().copy(
                typeId = "countryDialingLookup",
                dataItemList = listOf(
                        DataItem("1", "US", "USA"),
                        DataItem("374", "ZW", "Armenia"),
                        DataItem("63", "ZW", "Philippines"),
                        DataItem("963", "ZW", "Syrian Arab Republic"),
                        DataItem("91", "IN", "India"),
                        DataItem("1", "CA", "Canada")
                ),
                label = "countryDialingLookup"
        )

        every { lookupsRepository.countryDialingCode } returns mockModelStateSuccess(
                countryDialingCodeLookUpModel
        )

        val countryCodeList = defaultData<LookupModel>().copy(
                typeId = "countryNameLookup",
                dataItemList = listOf(
                        DataItem("CN", "China", "China"),
                        DataItem("BT", "Bhutan", "Bhutan"),
                        DataItem("CA", "Canada", "Canada"),
                        DataItem("IN", "India", "India"),
                        DataItem("US", "USA", "USA"),
                ),
                label = "countryNameLookup"
        )

        every { lookupsRepository.sortedCountryList } returns mockModelStateSuccess(countryCodeList)
    }

    private fun updateUserPhoneNumberErrorMock() {
        coEvery {
            userRepository.updateUserPhoneNumber(any(), any(), any())
        } returns flowOf(
                LoadingState.Error(
                        error = ApiError(message = "error", httpStatus = 401)
                )
        )
    }

    private fun updatePhoneNumberSuccessMock() {
        coEvery { userRepository.updateUserPhoneNumber(any(), any(), any()) } returns flowOf(
                LoadingState.Success(Unit)
        )
    }
}
