package com.marriott.mrt.v10.features.loyalty.sub_features.kr_prefernce_consent

import android.content.SharedPreferences
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationTypes
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeCommunicationPreferences
import com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view_model.KrPreferenceConsentEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view_model.KrPreferenceConsentState
import com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view_model.KrPreferenceConsentViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class KrPreferenceConsentViewModelTest :
    MarriottBaseViewModelTest<KrPreferenceConsentState, KrPreferenceConsentEvent, KrPreferenceConsentViewModel>() {

    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val koreanSharedPrefs: SharedPreferences = mockk(relaxed = true)

    override fun viewModelProvider(): KrPreferenceConsentViewModel = KrPreferenceConsentViewModel(
            contentResolver = mrtContentResolver,
            configRepository = configRepository,
            userRepository = userRepository,
            koreanSharedPrefs = koreanSharedPrefs
    )

    override fun setup() {
        super.setup()
        setupUserDataMocks()
        setupUserInfoModelMocks()
    }

    @Test
    fun `given viewmodel is initialized then verify initial state is build correctly`() {
        //given
        setupViewModel()
        //when
        val initialState = viewModel.buildInitialState()
        //then
        initialState.errorMsg.isEmpty()
        initialState.joinKrPrefsAllSelected.isFalse()
        initialState.joinKrConsentCollectionSelected.isFalse()
        initialState.joinKrConsentProvisionSelected.isFalse()
        initialState.joinKrConsentCrossBorderProvisionSelected.isFalse()
        initialState.joinKrConsentElectronicSelected.isFalse()
        initialState.personalDataUseMarketingUrl.isEmpty()
        initialState.marketingChannelUrl.isEmpty()
        initialState.provisionDataUseMarketingUrl.isEmpty()
        initialState.provisionCrossBorderDataUseMarketingUrl.isEmpty()
        initialState.isSaveKrConsentLoading.isFalse()
        initialState.isJoinKrConsentProvisionPersonalizedSelected.isFalse()
        initialState.isJoinKrConsentCollectionPersonalizedSelected.isFalse()
        initialState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected.isFalse()
    }

    @Test
    fun `given krConsentProviderMock is success when viewmodel is initialized then verify state is correct`() {
        //given
        setupKrConsentProviderMocks()

        //when
        setupViewModel()

        //then
        currentState.personalDataUseMarketingUrl isEqualTo "https://www.marriott.com"
        currentState.provisionDataUseMarketingUrl isEqualTo "https://www.marriott.org.com"
        currentState.provisionCrossBorderDataUseMarketingUrl isEqualTo "https://www.marriott.org"
        currentState.marketingChannelUrl isEqualTo "https://www.marriott"
    }

    @Test
    fun `given ViewModel is initialized when on onCloseClicked then verify the CloseEvent is triggered`() {
        //given
        setupViewModel()

        //then
        viewModel.onCloseClicked()

        //when
        verifyEvents(
                KrPreferenceConsentEvent.CloseEvent,
        )
    }

    @Test
    fun `given all consents are not selected when call onKrCollectionCrossBorderPersonalizedSelected function then checked the state value`() {
        //given
        setupViewModel()

        // when call onKrCollectionCrossBorderPersonalizedSelected function
        viewModel.onKrCollectionCrossBorderPersonalizedSelected()

        // then
        currentState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected isEqualTo true
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given only isJoinKrConsentProvisionCrossBorderPersonalizedSelected is not selected when call onKrCollectionCrossBorderPersonalizedSelected function then checked the state value`() {
        //given
        setupViewModel()

        //when
        // personalized services
        viewModel.onKrCollectionPersonalizedSelected()
        viewModel.onKrProvisionPersonalDataPersonalizedSelected()
        // marketing purposes
        viewModel.onKrConsentCollectionSelected()
        viewModel.onKrConsentProvisionSelected()
        viewModel.onKrConsentElectronicSelected()
        viewModel.onKrConsentCrossBorderProvisionSelected()
        viewModel.onKrCollectionCrossBorderPersonalizedSelected()

        // then
        currentState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected isEqualTo true
        currentState.joinKrPrefsAllSelected isEqualTo true
    }

    @Test
    fun `given all consent are not selected when call onKrConsentCrossBorderProvisionSelected function then checked the state value`() {
        //given
        setupViewModel()

        // when call onKrConsentCrossBorderProvisionSelected function
        viewModel.onKrConsentCrossBorderProvisionSelected()

        // then
        currentState.joinKrConsentCrossBorderProvisionSelected isEqualTo true
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given only joinKrConsentCrossBorderProvisionSelected is not selected when call onKrConsentCrossBorderProvisionSelected function then checked the state value`() {
        //given
        setupViewModel()

        //when
        // personalized services
        viewModel.onKrCollectionPersonalizedSelected()
        viewModel.onKrProvisionPersonalDataPersonalizedSelected()
        viewModel.onKrCollectionCrossBorderPersonalizedSelected()
        // marketing purposes
        viewModel.onKrConsentCollectionSelected()
        viewModel.onKrConsentProvisionSelected()
        viewModel.onKrConsentElectronicSelected()
        viewModel.onKrConsentCrossBorderProvisionSelected()

        // then
        currentState.joinKrConsentCrossBorderProvisionSelected isEqualTo true
        currentState.joinKrPrefsAllSelected isEqualTo true
    }

    @Test
    fun `given personalized services are all not selected when one of marketing purposes is selected then checked the return value of function onKrConsentCrossBorderProvisionSelected`() {
        //given
        setupViewModel()

        // when
        viewModel.onKrConsentCollectionSelected()

        // then
        val result = viewModel.isCheckPersonalisedConsentBothDeselected()
        result isEqualTo false
    }

    @Test
    fun `given personalized services are all not selected when marketing purposes are all selected then checked the return value of function onKrConsentCrossBorderProvisionSelected`() {
        //given
        setupViewModel()

        // when
        viewModel.onKrConsentCollectionSelected()
        viewModel.onKrConsentProvisionSelected()
        viewModel.onKrConsentElectronicSelected()
        viewModel.onKrConsentCrossBorderProvisionSelected()

        // then
        val result = viewModel.isCheckPersonalisedConsentBothDeselected()
        result isEqualTo true
    }

    @Test
    fun `given one of personalized services is selected when marketing purposes are all selected then checked the return value of function onKrConsentCrossBorderProvisionSelected`() {
        //given
        setupViewModel()

        // when
        viewModel.onKrCollectionPersonalizedSelected()
        viewModel.onKrConsentCollectionSelected()
        viewModel.onKrConsentProvisionSelected()
        viewModel.onKrConsentElectronicSelected()
        viewModel.onKrConsentCrossBorderProvisionSelected()

        // then
        val result = viewModel.isCheckPersonalisedConsentBothDeselected()
        result isEqualTo false
    }

    @Test
    fun `given one of personalized services is selected when one of marketing purposes is selected then checked the return value of function onKrConsentCrossBorderProvisionSelected`() {
        //given
        setupViewModel()

        //when
        viewModel.onKrCollectionPersonalizedSelected()
        viewModel.onKrConsentCollectionSelected()

        // then
        val result = viewModel.isCheckPersonalisedConsentBothDeselected()
        result isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized when onViewTermsClicked is called then verify ViewTermsEvent is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onViewTermsClicked("www.marriott.com", "", true)

        // then
        verifyEvent(KrPreferenceConsentEvent.ViewTermsEvent("www.marriott.com"))
    }

    @Test
    fun `given viewmodel is initialized and tag = KOREAN_CONSENT_COLLECTION_SWITCH_TEXT when onTermsAgreed is called then verify joinKrConsentProvisionSelected is true`() {
        //given
        setupTermsAndAgreedMocks()
        setupViewModel()

        //when
        viewModel.onViewTermsClicked("www.marriott.com", "korean collection", false)
        viewModel.onTermsAgreed()

        // then
        currentState.errorMsg isEqualTo ""
        currentState.joinKrConsentProvisionSelected isEqualTo false
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized and tag = KOREAN_CONSENT_PROVISION_SWITCH_TEXT when onTermsAgreed is called then verify joinKrConsentProvisionSelected is true`() {
        //given
        setupTermsAndAgreedMocks()
        setupViewModel()

        //when
        viewModel.onViewTermsClicked("www.marriott.com", "korean provision", false)
        viewModel.onTermsAgreed()

        // then
        currentState.errorMsg isEqualTo ""
        currentState.joinKrConsentProvisionSelected isEqualTo true
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized and tag = KOREAN_CONSENT_CROSS_BORDER_MARKETING_SWITCH_TEXT when onTermsAgreed is called then verify joinKrConsentProvisionSelected is false`() {
        //given
        setupTermsAndAgreedMocks()
        setupViewModel()

        //when
        viewModel.onViewTermsClicked("www.marriott.com", "korean cross border", false)
        viewModel.onTermsAgreed()

        // then
        currentState.errorMsg isEqualTo ""
        currentState.joinKrConsentProvisionSelected isEqualTo false
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized and tag = KOREAN_CONSENT_ELECTRONIC_SWITCH_TEXT when onTermsAgreed is called then verify joinKrConsentProvisionSelected is false`() {
        //given
        setupTermsAndAgreedMocks()
        setupViewModel()

        //when
        viewModel.onViewTermsClicked("www.marriott.com", "korean electronic", false)
        viewModel.onTermsAgreed()

        // then
        currentState.errorMsg isEqualTo ""
        currentState.joinKrConsentProvisionSelected isEqualTo false
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized and tag = KOREAN_CONSENT_COLLECTION_PERSONALIZED_SWITCH_TEXT when onTermsAgreed is called then verify joinKrConsentProvisionSelected is false`() {
        //given
        setupTermsAndAgreedMocks()
        setupViewModel()

        //when
        viewModel.onViewTermsClicked("www.marriott.com", "korean personalized", false)
        viewModel.onTermsAgreed()

        // then
        currentState.errorMsg isEqualTo ""
        currentState.joinKrConsentProvisionSelected isEqualTo false
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized and tag = KOREAN_CONSENT_CROSS_BORDER_PERSONAL_SWITCH_TEXT when onTermsAgreed is called then verify joinKrConsentProvisionSelected is false`() {
        //given
        setupTermsAndAgreedMocks()
        setupViewModel()

        //when
        viewModel.onViewTermsClicked(
                "www.marriott.com",
            "korean cross border personal switch",
            false
        )
        viewModel.onTermsAgreed()

        // then
        currentState.errorMsg isEqualTo ""
        currentState.joinKrConsentProvisionSelected isEqualTo false
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized and tag = KOREAN_CONSENT_PROVISION_PERSONALIZED_SWITCH_TEXT when onTermsAgreed is called then verify joinKrConsentProvisionSelected is false`() {
        //given
        setupTermsAndAgreedMocks()
        setupViewModel()

        //when
        viewModel.onViewTermsClicked("www.marriott.com", "korean provision personalized", false)
        viewModel.onTermsAgreed()

        // then
        currentState.errorMsg isEqualTo ""
        currentState.joinKrConsentProvisionSelected isEqualTo false
        currentState.joinKrPrefsAllSelected isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized with joinKrPrefsAllSelected = false  when performSaveConsent is called then verify event and state`() {
        //given
        every {
            mrtContentResolver.getString(R.string.REQUIRED_CONSENTS_INVALID_ERROR_TEXT)
        } returns "To continue, please accept all required consents below."
        setupViewModel()

        //when
        viewModel.performSaveConsent()

        // then
        verifyEvent(KrPreferenceConsentEvent.ScrollToTopEvent)
        currentState.errorMsg isEqualTo "To continue, please accept all required consents below."
    }

    @Test
    fun `given updateUserCommunicationPreferences returns error when performSaveConsent is called then DisplayErrorEvent with error message is triggered`() {
        //given
        coEvery {
            userRepository.updateUserCommunicationPreferences(any())
        } returns flowOf(LoadingState.Error(error = ApiError("Error message")))
        setupViewModel()

        //when
        viewModel.onAllKRConsentSelected()
        viewModel.performSaveConsent()

        // then
        verifyEvent(
                KrPreferenceConsentEvent.ShowErrorEvent(
                        ApiError("Error message").toString()
                )
        )
    }

    @Test
    fun `given updateUserCommunicationPreferences returns success when performSaveConsent is called then verify NavigateToCommunicationPreferencesEvent is triggered`() {
        //given
        coEvery {
            userRepository.updateUserCommunicationPreferences(any())
        } returns flowOf(LoadingState.Success(Unit))

        coEvery {
            userRepository.updateCustomerFeatures(
                    any()
            )
        } returns flowOf(LoadingState.Success(defaultData<FeaturesByGroupModel>()))
        setupViewModel()

        //when
        viewModel.setArgs("CommunicationPreference", 1)
        viewModel.onAllKRConsentSelected()
        viewModel.performSaveConsent()

        // then
        verifyEvent(KrPreferenceConsentEvent.NavigateToCommunicationPreferencesEvent)
    }

    @Test
    fun `given updateUserCommunicationPreferences return success when performSaveConsent is called then verify NavigateToCommunicationPreferencesEvent is triggered`() {
        //given
        coEvery {
            userRepository.updateUserCommunicationPreferences(any())
        } returns flowOf(LoadingState.Success(Unit))

        coEvery {
            userRepository.updateCustomerFeatures(
                    any()
            )
        } returns flowOf(LoadingState.Success(defaultData<FeaturesByGroupModel>()))
        setupViewModel()

        //when
        viewModel.setArgs("GPCPreference", 1)
        viewModel.onAllKRConsentSelected()
        viewModel.performSaveConsent()

        // then
        verifyEvent(KrPreferenceConsentEvent.NavigateToGPCPreferencesEvent(1))
    }

    @Test
    fun `given viewModel initialized with isJoinKrConsentCollectionPersonalizedSelected is true  when performSaveConsent clicked then verify ScrollToTopEvent`() {
        //given
        coEvery {
            userRepository.updateUserCommunicationPreferences(any())
        } returns flowOf(LoadingState.Success(Unit))

        coEvery {
            userRepository.updateCustomerFeatures(
                    any()
            )
        } returns flowOf(LoadingState.Success(defaultData<FeaturesByGroupModel>()))
        every {
            mrtContentResolver.getString(R.string.REQUIRED_CONSENTS_INVALID_ERROR_TEXT)
        } returns "To continue, please accept all required consents below."
        setupViewModel()

        //when
        viewModel.onKrCollectionPersonalizedSelected()
        viewModel.performSaveConsent()

        // then
        verifyEvent(KrPreferenceConsentEvent.ScrollToTopEvent)
        currentState.errorMsg isEqualTo "To continue, please accept all required consents below."
    }

    @Test
    fun `given viewModel initialized with countryCode={KR} and updateCustomerFeatures is error when performSaveConsent clicked then verify ShowErrorEvent is triggered`() {
        //given
        coEvery {
            userRepository.updateUserCommunicationPreferences(any())
        } returns flowOf(LoadingState.Success(Unit))
        coEvery {
            userRepository.updateCustomerFeatures(any())
        } returns flowOf(LoadingState.Error(error = ApiError("Error message")))
        setupUserInfoModelMocks(countryCode = "KR")
        setupViewModel()

        //when
        viewModel.onAllKRConsentSelected()
        viewModel.performSaveConsent()

        // then
        verifyEvent(KrPreferenceConsentEvent.ShowErrorEvent(ApiError("Error message").toString()))

    }

    private fun setupUserDataMocks() {
        every { userRepository.communicationPreferences.observeCommunicationPreferences() } returns flowOf(
                LoadingState.Success(setupCommunicationPreferencesMocks())
        )
    }

    private fun setupUserInfoModelMocks(countryCode: String = "US") {
        val userModel = defaultData<UserInfoModel>().copy(
                customerId = "123456789",
                addresses = listOf(
                        UserAddressModel(
                                addressCode = "addressCode",
                                state = "state",
                                countryCode = countryCode,
                                country = "country",
                                addressType = "phase 2",
                                isMailingAddress = true,
                                isPrimaryAddress = true,
                                addressLine1 = "addressLine1",
                                city = "city"
                        )
                ),
                isNotificationSubscribed = false,
                isSubscribedForOffer = false
        )
        val customerModelStateUserInfoModel = mockk<MRTCustomerModelState<UserInfoModel>>()
        every { userRepository.userInfo } returns customerModelStateUserInfoModel
        every { customerModelStateUserInfoModel.observe(any(), any()) } returns flowOf(
                LoadingState.Success(userModel)
        )
    }

    private fun setupCommunicationPreferencesMocks(): UserCommunicationPreferencesModel {
        return defaultData<UserCommunicationPreferencesModel>().copy(
                communicationTypes = listOf(
                        UserCommunicationTypes(
                                "U",
                                "User communication",
                                "description"
                        )
                )
        )
    }

    private fun setupTermsAndAgreedMocks() {
        every {
            mrtContentResolver.getString(
                    R.string.KOREAN_CONSENT_COLLECTION_SWITCH_TEXT
            )
        } returns "korean collection"

        every {
            mrtContentResolver.getString(
                    R.string.KOREAN_CONSENT_PROVISION_SWITCH_TEXT
            )
        } returns "korean provision"

        every {
            mrtContentResolver.getString(
                    R.string.KOREAN_CONSENT_CROSS_BORDER_MARKETING_SWITCH_TEXT
            )
        } returns "korean cross border"

        every {
            mrtContentResolver.getString(
                    R.string.KOREAN_CONSENT_ELECTRONIC_SWITCH_TEXT
            )
        } returns "korean electronic"

        every {
            mrtContentResolver.getString(
                    R.string.KOREAN_CONSENT_COLLECTION_PERSONALIZED_SWITCH_TEXT
            )
        } returns "korean personalized"

        every {
            mrtContentResolver.getString(
                    R.string.KOREAN_CONSENT_PROVISION_PERSONALIZED_SWITCH_TEXT
            )
        } returns "korean provision personalized"

        every {
            mrtContentResolver.getString(
                    R.string.KOREAN_CONSENT_CROSS_BORDER_PERSONAL_SWITCH_TEXT
            )
        } returns "korean cross border personal switch"

    }

    private fun setupKrConsentProviderMocks() {
        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_PERSONAL_DATA_USE_MARKETING_URL,
                                        "https://www.marriott.com"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_PROVISION_DATA_USE_MARKETING_URL,
                                        "https://www.marriott.org.com"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_CROSS_BORDER_PROVISION_DATA_USE_MARKETING_URL,
                                        "https://www.marriott.org"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_MARKETING_CHANNEL_URL,
                                        "https://www.marriott"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_CROSS_BORDER_PERSONAL_DATA_PERSONALIZED_SERVICE_URL,
                                        "https://www.link"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PERSONALIZED_SERVICE_URL,
                                        "https://www.link"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_PERSONAL_DATA_PERSONALIZED_SERVICE_URL,
                                        "https://www.link"
                                ),

                                ),
                )
        )
    }
}
