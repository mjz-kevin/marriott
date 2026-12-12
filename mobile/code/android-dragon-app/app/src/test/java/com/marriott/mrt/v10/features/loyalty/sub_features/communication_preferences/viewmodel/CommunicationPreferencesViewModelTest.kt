package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

import android.content.SharedPreferences
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesLanguageModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.getOptedOutPersonalizationModel
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModel.Companion.STAY_NOTIFICATION
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Ignore
import org.junit.Test

class CommunicationPreferencesViewModelTest :
    MarriottBaseViewModelTest<CommunicationPreferencesViewState, CommunicationPreferencesViewModelEvent, CommunicationPreferencesViewModel>() {

    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val pushNotificationRepository: PushNotificationRepository = mockk(relaxed = true)
    private val analytics: CommunicationPreferencesAnalytics = mockk(relaxed = true)
    private val userInfoModel: UserInfoModel = mockk(relaxed = true)
    private val notificationPreferences: SharedPreferences = mockk(relaxed = true)

    override fun viewModelProvider() = CommunicationPreferencesViewModel(
            mrtContentResolver = mrtContentResolver,
            userRepository = userRepository,
            authManager = authManager,
            pushNotificationRepository = pushNotificationRepository,
            analytics = analytics,
            notificationPreferences = notificationPreferences
    )

    override fun setup() {
        super.setup()
        mockkObject(CommunicationPreferencesViewModel.Companion)
        setupInitialMocks()
    }

    override fun tearDown() {
        unmockkObject(CommunicationPreferencesViewModel.Companion)
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized then initial state is built correctly`() {
        //given
        setupViewModel()

        //when
        val viewState = viewModel.buildInitialState()

        //then
        viewState isEqualTo CommunicationPreferencesViewState(
                availableLanguages = emptyList(),
                preferredLanguage = null,
        )
    }

    @Test
    fun `given viewmodel is initialized when onBackButtonClicked then NavigateBack event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackButtonClicked()

        //then
        verifyEvent(CommunicationPreferencesViewModelEvent.NavigateBack)
    }

    @Test
    fun `given viewmodel is initialized when disableTripNotifications is called then trackPreventNotificationOptOut and trackStayPushNotificationToggle events are triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.disableTripNotifications()

        //then
        verify {
            analytics.trackPreventNotificationOptOut(true)
            analytics.trackStayPushNotificationToggle()
        }
    }

    @Test
    fun `given viewmodel is initialized when resetTripsNotificationToggle is called then trackStayPushNotificationToggle events are triggered`() {
        //given
        setupViewModel()
        justRun {
            analytics.trackPreventNotificationOptOut(false)
        }

        //when
        viewModel.resetTripsNotificationToggle()

        val cpPushSwitchItem = currentState.communicationPreferencesSectionList
                .first().list.first()

        //then
        cpPushSwitchItem.type is CommunicationPreferencesSwitchItem.Type.PushNotification
        (cpPushSwitchItem.type as CommunicationPreferencesSwitchItem.Type.PushNotification).pushSource isEqualTo STAY_NOTIFICATION
        cpPushSwitchItem.selected isEqualTo true
    }

    @Test
    fun `given notificationPermissionGranted is true and pendingNotificationRequest is not STAY_NOTIFICATION when notificationPermissionReceived is called then correct events are triggered`() {
        //given
        val notificationPermissionGranted = true

        //when
        setupViewModel()
        viewModel.notificationPermissionReceived(notificationPermissionGranted)

        //then
        verify { analytics.trackMarketingPushNotificationToggle() }
    }

    @Test
    fun `given notificationPermissionGranted is true and pendingNotificationRequest is STAY_NOTIFICATION when notificationPermissionReceived is called then correct events are triggered`() {
        //given
        val notificationPermissionGranted = true
        justRun {
            analytics.trackStayPushNotificationToggle()
        }
        coEvery {
            pushNotificationRepository.initialize(
                    customerId = "id", stayPushValue = true, marketingOptIn = true
            )
        } returns true

        //when
        setupViewModel()
        viewModel.onCommunicationPreferencesSwitchChange(
                true,
                viewModelProvider().viewState.value!!.communicationPreferencesSectionList.first().list.first()
        )
        viewModel.notificationPermissionReceived(notificationPermissionGranted)

        //then
        verifyEvents(
                CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(true),
                CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false)
        )
    }

    @Test
    fun `given notificationPermissionGranted is false and pendingNotificationRequest is STAY_NOTIFICATION when notificationPermissionReceived is called then correct events are triggered`() {
        //given
        val notificationPermissionGranted = false
        setupViewModel()

        //when
        viewModel.notificationPermissionReceived(notificationPermissionGranted)

        //then
        val cpPushSwitchItem = currentState.communicationPreferencesSectionList
                .first().list.first()

        //then
        cpPushSwitchItem.type is CommunicationPreferencesSwitchItem.Type.PushNotification
        (cpPushSwitchItem.type as CommunicationPreferencesSwitchItem.Type.PushNotification).pushSource isEqualTo STAY_NOTIFICATION
        cpPushSwitchItem.selected.isFalse()
    }

    @Ignore("Rebuild this test after refactoring CommunicationPreferencesViewModel - APP-46208")
    @Test
    fun `given personalization stay experience isOptedOut and updateCustomerFeatures is success when onOptedOutPersonalizationSwitchChange is called then DisplayFullScreenProgressLoader event is triggered`() {
        //given
        coEvery {
            userRepository.updateCustomerFeatures(
                    buildFeaturesByGroupListMock()
            )
        } returns flowOf(LoadingState.Success(DataDefaults.defaultData<FeaturesByGroupModel>()))

        setupViewModel()

        //when
        viewModel.onCommunicationPreferencesSwitchChange(true, buildCommunicationSwitchItem())

        //then
        verifyEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false))
    }

    @Ignore("Rebuild this test after refactoring CommunicationPreferencesViewModel - APP-46208")
    @Test
    fun `given personalization stay experience isOptedOut and updateCustomerFeatures is Error when onOptedOutPersonalizationSwitchChange is called then DisplayError event is triggered`() {
        //given
        coEvery {
            userRepository.updateCustomerFeatures(
                    buildFeaturesByGroupListMock()
            )
        } returns flowOf(LoadingState.Error())

        setupViewModel()

        //when
        viewModel.onCommunicationPreferencesSwitchChange(
                true,
                buildCommunicationSwitchItem(
                        CommunicationPreferencesSwitchItem.OptOutType.STAY_EXPERIENCE
                )
        )

        //then
        verifyEvents(
                CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false),
                CommunicationPreferencesViewModelEvent.DisplayError("")
        )
    }

    @Test
    fun `given personalization media consent isOptedOut and updateCustomerFeatures is success when onOptedOutPersonalizationSwitchChange is called then DisplayFullScreenProgressLoader event is triggered`() {
        //given
        coEvery {
            userRepository.updateCustomerFeatures(
                    buildFeaturesByGroupListMock(ConsumerFeatureTypes.ALLOW_TARGETED_ADVERTISING)
            )
        } returns flowOf(LoadingState.Success(DataDefaults.defaultData<FeaturesByGroupModel>()))

        setupViewModel()

        //when
        viewModel.onOptedOutPersonalizationSwitchChange(
                true,
                CommunicationPreferencesSwitchItem.OptOutType.ADS_ON
        )

        //then
        verifyEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false))
    }

    @Test
    fun `given personalization media consent isOptedOut and updateCustomerFeatures is error when onOptedOutPersonalizationSwitchChange is called then DisplayError event is triggered`() {
        //given
        coEvery {
            userRepository.updateCustomerFeatures(
                    buildFeaturesByGroupListMock(ConsumerFeatureTypes.ALLOW_TARGETED_ADVERTISING)
            )
        } returns flowOf(LoadingState.Error())

        setupViewModel()

        //when
        viewModel.onOptedOutPersonalizationSwitchChange(
                true,
                CommunicationPreferencesSwitchItem.OptOutType.ADS_ON
        )

        //then
        verifyEvents(
                CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false),
                CommunicationPreferencesViewModelEvent.DisplayError("")
        )
    }

    @Test
    fun `given viewmodel is initialized and updatePreferredLanguage returns error when onUserSelectedNewPreferredLanguage then error message is displayed`() {
        //given
        every {
            mrtContentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns "Error Message"
        coEvery {
            userRepository.updatePreferredLanguage(
                    "fr"
            ).filterTerminalValues()
        } returns flowOf(LoadingState.Error(null))

        setupViewModel()
        val preferencesLanguageModel =
                DataDefaults.defaultData<UserCommunicationPreferencesLanguageModel>().copy(
                        code = "fr",
                        name = "French"
                )
        //when
        viewModel.onUserSelectedNewPreferredLanguage(preferencesLanguageModel)

        //then
        verifyEvents(
                CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(true),
                CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false),
                CommunicationPreferencesViewModelEvent.DisplayError("Error Message")
        )
    }

    @Test
    fun `given viewmodel is initialized and updatePreferredLanguage returns success when onUserSelectedNewPreferredLanguage then state is updated properly`() {
        //given
        coEvery {
            userRepository.updatePreferredLanguage(
                    "fr"
            )
        } returns flowOf(LoadingState.Success(Unit))

        setupViewModel()
        val preferencesLanguageModel =
                DataDefaults.defaultData<UserCommunicationPreferencesLanguageModel>().copy(
                        code = "fr",
                        name = "French"
                )
        //when
        viewModel.onUserSelectedNewPreferredLanguage(preferencesLanguageModel)

        //then
        currentState.preferredLanguage isEqualTo preferencesLanguageModel
    }

    @Test
    fun `given updateCustomerFeatures and updateUserCommunicationPreferences returns success when onCommunicationsSwitchChange is called then correct events are triggered`() {
        //given
        coEvery {
            userRepository.updateCustomerFeatures(buildFeaturesByGroupListMock())
        } returns flowOf(LoadingState.Success(DataDefaults.defaultData<FeaturesByGroupModel>()))

        coEvery {
            userRepository.updateUserCommunicationPreferences(
                    buildCommunicationOptions()
            )
        } returns flowOf(LoadingState.Success(Unit))

        setupViewModel()

        //when
        viewModel.onCommunicationsSwitchChange(
                true,
                DataDefaults.defaultData<CommunicationOptionsModel>()
        )

        //then
        verifyEvent(
                CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(true)
        )
    }

    @Test
    fun `given isChecked true when onCommunicationsPushSwitchChange is called then RequestNotificationPermission event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onCommunicationsPushSwitchChange(true, STAY_NOTIFICATION)

        //then
        verifyEvent(CommunicationPreferencesViewModelEvent.RequestNotificationPermission)
    }

    private fun setupInitialMocks() {
        coEvery { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        DataDefaults.defaultData<UserInfoModel>().copy(
                                communicationOptions = buildCommunicationOptions()
                        )
                )
        )
        every { authManager.customerId } returns "id"
        coEvery {
            pushNotificationRepository.initialize(
                    customerId = "id", stayPushValue = true, marketingOptIn = true
            )
        } returns true
        every { userRepository.communicationPreferences } returns mockCustomerModelStateSuccess(
                DataDefaults.defaultData()
        )

        coEvery {
            userRepository.toggleStayPush(
                    stayPushInd = true,
                    deviceId = "deviceId",
                    guestServiceId = "guestServiceId"
            )
        } returns flowOf(LoadingState.Success(Unit))

        coJustRun { userRepository.toggleOffersPush(any(), any()) }

        coEvery {
            userRepository.updateCustomerFeatures(buildFeaturesByGroupListMock())
        } returns flowOf(LoadingState.Success(DataDefaults.defaultData<FeaturesByGroupModel>()))

        every { userInfoModel.getOptedOutPersonalizationModel() } returns FeatureModel(
                FeatureDetailModel(
                        "code",
                        ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                        "description"
                ),
                CONSENT_YES
        )
    }

    private fun buildCommunicationSwitchItem(type: CommunicationPreferencesSwitchItem.OptOutType = CommunicationPreferencesSwitchItem.OptOutType.STAY_EXPERIENCE): CommunicationPreferencesSwitchItem {
        every {
            mrtContentResolver.getString(
                    R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPTED_OUT_PERSONALISATION_TITLE
            )
        } returns "Personalized Stay Experience"

        every {
            mrtContentResolver.getString(
                    R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPTED_OUT_PERSONALISATION_SUBTITLE
            )
        } returns "description"

        return CommunicationPreferencesSwitchItem(
                type = CommunicationPreferencesSwitchItem.Type.OptOut(type),
                title = "Personalized Stay Experience",
                description = "description",
                section = "section",
                selected = false
        )
    }

    private fun buildFeaturesByGroupListMock(featureType: ConsumerFeatureTypes = ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION) =
            DataDefaults.defaultDataList<CustomerFeatureInput>(1) { _, obj ->
                obj.copy(
                        code = featureType.rawValue,
                        value = CONSENT_YES
                )
            }

    private fun buildCommunicationOptions(): List<CommunicationOptionsModel> {
        return listOf(
                DataDefaults.defaultData<CommunicationOptionsModel>().copy(
                        methodCode = "EML",
                        methodDescription = "Email",
                        typeCode = "PRGRM",
                        label = "",
                        subscribed = true,
                ),
                DataDefaults.defaultData<CommunicationOptionsModel>().copy(
                        methodCode = "SMS",
                        typeCode = "MRKT",
                        label = "",
                        subscribed = true,
                ),
                DataDefaults.defaultData<CommunicationOptionsModel>().copy(
                        methodCode = "POST",
                        typeCode = "GNRL",
                        label = "",
                        subscribed = true,
                )
        )
    }
}
