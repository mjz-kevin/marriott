package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.COMMA_SPACE_STRING
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_NO
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CPOptedOutPersonalizationViewModelTest : MarriottBaseViewModelTest<CPOptedOutPersonalizationState, CPOptedOutPersonalizationEvents, CPOptedOutPersonalizationViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: CPOptedOutPersonalizationAnalytics = mockk(relaxed = true)
    override fun viewModelProvider() = CPOptedOutPersonalizationViewModel(
            userRepository,
            mrtContentResolver,
            analytics
    )

    @Test
    fun `given viewmodel is initialized with OPTED_OUT_PERSONALIZATION value as CONSENT_YES then initial state is built correctly`() {
        //given
        setUpUserInfoModelWithConsentMock(CONSENT_YES)
        every {
            mrtContentResolver.getString(
                    R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPTED_OUT_PERSONALISATION_SUBTITLE
            )
        } returns "switchAdaContentDescription"

        val switchAdaContentDescription = buildString {
            append(COMMA_SPACE_STRING)
            append("switchAdaContentDescription")
        }

        setupViewModel()

        //when
        viewModel.buildInitialState()

        //then
        currentState isEqualTo CPOptedOutPersonalizationState(
                false,
                switchAdaContentDescription, false
        )
    }

    @Test
    fun `given viewmodel is initialized with OPTED_OUT_PERSONALIZATION value as CONSENT_NO then initial state is built correctly`() {
        //given
        setUpUserInfoModelWithConsentMock(CONSENT_NO)
        every {
            mrtContentResolver.getString(
                    R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPTED_OUT_PERSONALISATION_SUBTITLE
            )
        } returns "switchAdaContentDescription"

        val switchAdaContentDescription = buildString {
            append(COMMA_SPACE_STRING)
            append("switchAdaContentDescription")
        }

        setupViewModel()

        //then
        currentState isEqualTo CPOptedOutPersonalizationState(
                true,
                switchAdaContentDescription, false
        )
    }

    @Test
    fun `given viewmodel is initialized when onCloseClicked then close event is sent`() {
        //given
        setupViewModel()

        //when
        viewModel.onCloseClicked()

        //then
        verifyEvent(CPOptedOutPersonalizationEvents.DismissDialog)
    }

    @Test
    fun `given viewmodel is initialized and is opted out when onOptedOutPersonalizationSwitchChange is called then state is properly updated`() {
        //given
        setupViewModel()

        //when
        viewModel.onOptedOutPersonalizationSwitchChange(true)

        //then
        currentState.isOptedOut.isTrue()
    }

    @Test
    fun `given viewmodel is initialized and is not opted out when onOptedOutPersonalizationSwitchChange is called then state is properly updated`() {
        //given
        setupViewModel()

        //when
        viewModel.onOptedOutPersonalizationSwitchChange(false)

        //then
        currentState.isOptedOut.isFalse()
    }

    @Test
    fun `given viewmodel is initialized when saveOptedOutPersonalizationConsentToggle is called then isLoading state is updated to true`() {
        runTest {
            //given
            setUpUserInfoModelWithConsentMock(CONSENT_NO)
            setupViewModel()

            //when
            viewModel.saveOptedOutPersonalizationConsentToggle()

            //then
            currentState.isLoading.isTrue()
        }
    }

    @Test
    fun `given page source is set as AMBASSADOR_ELITE_PAGE_SOURCE when saveOptedOutPersonalizationConsentToggle is called then trackSaveButtonClickForGPC9Preferences analytics event is triggered`() {
        runTest {
            //given
            setupViewModel()
            viewModel.updatePageSource(
                    CPOptedOutPersonalizationViewModel.AMBASSADOR_ELITE_PAGE_SOURCE
            )
            //when
            viewModel.saveOptedOutPersonalizationConsentToggle()

            //then
            verify {
                analytics.trackSaveButtonClickForGPC9Preferences()
            }
        }
    }

    @Test
    fun `given page source is set as GPC_PREFERENCES_PAGE_SOURCE when saveOptedOutPersonalizationConsentToggle is called then trackSaveButtonClickForGPC8Preferences analytics event is triggered`() {
        runTest {
            //given
            setupViewModel()
            viewModel.updatePageSource(
                    CPOptedOutPersonalizationViewModel.GPC_PREFERENCES_PAGE_SOURCE
            )
            //when
            viewModel.saveOptedOutPersonalizationConsentToggle()

            //then
            verify {
                analytics.trackSaveButtonClickForGPC8Preferences()
            }
        }
    }

    @Test
    fun `given updateCustomerFeatures returns success when saveOptedOutPersonalizationConsentToggle is called then DismissDialog is triggered`() {
        runTest {
            //given
            coEvery {
                userRepository.updateCustomerFeatures(buildFeaturesByGroupListMock())
            } returns flowOf(LoadingState.Success(defaultData<FeaturesByGroupModel>()))

            setupViewModel()
            //when
            viewModel.saveOptedOutPersonalizationConsentToggle()

            //then
            verifyEvent(CPOptedOutPersonalizationEvents.DismissDialog)
        }
    }

    @Test
    fun `given updateCustomerFeatures returns error when saveOptedOutPersonalizationConsentToggle is called then DisplayErrorEvent with error message is triggered`() {
        runTest {
            //given
            coEvery {
                userRepository.updateCustomerFeatures(buildFeaturesByGroupListMock())
            } returns flowOf(LoadingState.Error(null))

            every {
                mrtContentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
            } returns "Error message"

            setupViewModel()
            //when
            viewModel.saveOptedOutPersonalizationConsentToggle()

            //then
            verifyEvent(CPOptedOutPersonalizationEvents.DisplayErrorEvent("Error message"))
        }
    }

    private fun setUpUserInfoModelWithConsentMock(consent: String) {
        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<UserInfoModel>().copy(
                                featuresByGroup = defaultData<FeaturesByGroupModel>().copy(
                                        preferencesFeatures = listOf(
                                                defaultData<FeatureModel>().copy(
                                                        feature = defaultData<FeatureDetailModel>().copy(
                                                                code = "code",
                                                                enumCode = OPTED_OUT_PERSONALIZATION.rawValue
                                                        ),
                                                        value = consent
                                                )
                                        )
                                )
                        )
                )
        )
    }

    private fun buildFeaturesByGroupListMock() =
            defaultDataList<CustomerFeatureInput>(1) { _, obj ->
                obj.copy(
                        code = OPTED_OUT_PERSONALIZATION.rawValue,
                        value = CONSENT_YES
                )
            }
}
