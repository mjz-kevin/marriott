package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.preferences

import android.view.View
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesState
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesViewModel.Companion.REDIRECT_TO_COMMUNICATION_PREFERENCE
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesViewModel.Companion.REDIRECT_TO_GPC_PREFERENCE
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.PreferencesHubAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.getOptedOutPersonalizationModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class AccountHubPreferencesViewModelTest :
    MarriottBaseViewModelTest<AccountHubPreferencesState, AccountHubPreferencesEvent, AccountHubPreferencesViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> =
            mockk(relaxed = true)
    private val analytics: PreferencesHubAnalytics = mockk(relaxed = true)
    private val userInfoModel: UserInfoModel = mockk(relaxed = true)

    override fun viewModelProvider() =
            AccountHubPreferencesViewModel(
                    userRepository,
                    authManager,
                    analytics
            )

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized when checking the initial state then the state is correct`() {
        // given
        setupInitialMocks()
        setupViewModel()

        // when
        val preferenceItemList = viewModel.buildInitialState().preferenceItems

        preferenceItemList.size isEqualTo 0
    }

    @Test
    fun `given preferences item is clicked when sending the event then verify the event is captured`() {
        // given
        setupInitialMocks()
        setupViewModel()

        // when
        val itemClicked = GPCPreferencesItem(
                imageId = R.drawable.ic_ambassador_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_AMBASSADOR
        )
        viewModel.onPreferencesItemClicked(itemClicked)

        // then
        verifyEvent(
                AccountHubPreferencesEvent.PreferencesTileClicked(
                        itemClicked
                )
        )
    }

    @Test
    fun `given back button is clicked when sending the event then verify the event is captured`() {
        // given
        setupInitialMocks()
        setupViewModel()

        // when
        viewModel.onBackButtonClicked()

        // then
        verifyEvent(AccountHubPreferencesEvent.OnBackClicked)
    }

    @Test
    fun `given the Korean user with marketing consents not shown click on communication Pref then KR consent event should be received`() {
        //given
        setupInitialMocks()
        signedInUser()
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        getCountrySpecificUser("KR")
                )
        )

        setupViewModel()

        val itemClicked = GPCPreferencesItem(
                imageId = R.drawable.ic_chat_with_us_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_COMMUNICATIONS
        )
        viewModel.onPreferencesItemClicked(itemClicked)
        // then
        verifyEvent(
                AccountHubPreferencesEvent.NavigateToKrPreferences(
                        REDIRECT_TO_COMMUNICATION_PREFERENCE,
                        View.NO_ID
                )
        )

    }

    @Test
    fun `given the Korean user with marketing consents not shown click on INTERESTS AND PASSIONS Pref then KR consent event should be received`() {
        //given
        setupInitialMocks()
        signedInUser()
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        getCountrySpecificUser("KR").copy(
                                featuresByGroup = FeaturesByGroupModel(
                                        ancillaryFeatures = null,
                                        privacyConsentFeatures = null,
                                        preferencesFeatures = listOf(
                                                FeatureModel(
                                                        FeatureDetailModel(
                                                                "code",
                                                                ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                                                                "description"
                                                        ),
                                                            CONSENT_YES
                                                )
                                        )
                                )
                        )
                )
        )
        setupViewModel()

        val itemClicked = GPCPreferencesItem(
                imageId = R.drawable.ic_heart_10,
                labelResId = R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES,
        )
        viewModel.onPreferencesItemClicked(itemClicked)
        // then
        verifyEvent(
                AccountHubPreferencesEvent.NavigateToKrPreferences(
                        REDIRECT_TO_GPC_PREFERENCE,
                        R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
                )
        )

    }

    @Test
    fun `given the Korean user with marketing consents not shown click on FOOD AND BEVERAGE Pref then KR consent event should be received`() {
        //given
        setupInitialMocks()
        signedInUser()
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        getCountrySpecificUser("KR").copy(
                                featuresByGroup = FeaturesByGroupModel(
                                        ancillaryFeatures = null,
                                        privacyConsentFeatures = null,
                                        preferencesFeatures = listOf(
                                                FeatureModel(
                                                        FeatureDetailModel(
                                                                "code",
                                                                ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                                                                "description"
                                                        ),
                                                            CONSENT_YES
                                                )
                                        )
                                )
                        )
                )
        )

        every { userInfoModel.getOptedOutPersonalizationModel() } returns FeatureModel(
                FeatureDetailModel(
                        "code",
                        ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                        "description"
                ),
                    CONSENT_YES
        )

        setupViewModel()

        val itemClicked = GPCPreferencesItem(
                imageId = R.drawable.ic_dining_10,
                labelResId = R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
        )
        viewModel.onPreferencesItemClicked(itemClicked)
        // then
        verifyEvent(
                AccountHubPreferencesEvent.NavigateToKrPreferences(
                        REDIRECT_TO_GPC_PREFERENCE,
                        R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
                )
        )

    }

    @Test
    fun `given the US user with marketing consents not shown click on communication Pref then Communication Pref event should be received`() {
        //given
        setupInitialMocks()
        signedInUser()
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        getCountrySpecificUser("US")
                )
        )

        setupViewModel()

        val itemClicked = GPCPreferencesItem(
                imageId = R.drawable.ic_chat_with_us_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_COMMUNICATIONS,
        )
        viewModel.onPreferencesItemClicked(itemClicked)
        // then
        verifyEvent(
                AccountHubPreferencesEvent.PreferencesTileClicked(
                        itemClicked
                )
        )

    }

    @Test
    fun `given the US user with marketing consents not shown click on Interests and Passion Pref then Interests and Passion event should be received`() {
        //given
        setupInitialMocks()
        signedInUser()
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        getCountrySpecificUser("US")
                )
        )

        every { userInfoModel.getOptedOutPersonalizationModel() } returns FeatureModel(
                FeatureDetailModel(
                        "code",
                        ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                        "description"
                ),
                    CONSENT_YES
        )

        setupViewModel()

        val itemClicked = GPCPreferencesItem(
                imageId = R.drawable.ic_heart_10,
                labelResId = R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
        )
        viewModel.onPreferencesItemClicked(itemClicked)
        // then
        verifyEvent(
                AccountHubPreferencesEvent.PreferencesTileClicked(
                        itemClicked
                )
        )

    }

    @Test
    fun `given the US user with marketing consents not shown click on Food and Beverage Pref then Food and Beverage event should be received`() {
        //given
        setupInitialMocks()
        signedInUser()
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        getCountrySpecificUser("US")
                )
        )

        every { userInfoModel.getOptedOutPersonalizationModel() } returns FeatureModel(
                FeatureDetailModel(
                        "code",
                        ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                        "description"
                ),
                    CONSENT_YES
        )

        setupViewModel()

        val itemClicked = GPCPreferencesItem(
                imageId = R.drawable.ic_dining_10,
                labelResId = R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
        )
        viewModel.onPreferencesItemClicked(itemClicked)
        // then
        verifyEvent(
                AccountHubPreferencesEvent.PreferencesTileClicked(
                        itemClicked
                )
        )

    }

    @Test
    fun `given the user is not an ambassador when loading the preference items then all items except ambassador preference item are loaded`() {
        // given
        signedInUser()
        setupInitialMocks(
                userRewardsModel = DataDefaults.defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
                )
        )

        // when
        setupViewModel()

        val preferenceTileList = currentState.preferenceItems

        // then
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_heart_10,
                labelResId = R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_dining_10,
                labelResId = R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES

        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_room_ready_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_ROOM_STAY
        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_buy_gift_points_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_EARN_REWARDS
        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_chat_with_us_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_COMMUNICATIONS
        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_overview_10,
                labelResId = R.string.FOLIO_DELIVERY_MENU_ITEM
        )

        preferenceTileList.containsInstanceOf(
                R.drawable.ic_ambassador_10,
                R.string.PROFILE_HEADER_ITEM_AMBASSADOR
        ).isFalse()
    }

    @Test
    fun `given the user is an ambassador when loading the preference items then ambassador item is included`() {
        // given
        signedInUser()
        setupInitialMocks(
                userRewardsModel = DataDefaults.defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER
                )
        )

        // when
        setupViewModel()

        val preferenceTileList = currentState.preferenceItems

        // then
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_heart_10,
                labelResId = R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_dining_10,
                labelResId = R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_room_ready_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_ROOM_STAY
        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_buy_gift_points_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_EARN_REWARDS
        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_chat_with_us_10,
                labelResId = R.string.PROFILE_HEADER_ITEM_COMMUNICATIONS

        ).isTrue()
        preferenceTileList.containsInstanceOf(
                imageId = R.drawable.ic_overview_10,
                labelResId = R.string.FOLIO_DELIVERY_MENU_ITEM
        ).isTrue()

        preferenceTileList.containsInstanceOf(
                R.drawable.ic_ambassador_10,
                R.string.PROFILE_HEADER_ITEM_AMBASSADOR
        ).isTrue()
    }

    private fun setupInitialMocks(
            userRewardsModel: UserRewardsModel = DataDefaults.defaultData<UserRewardsModel>()
    ) {
        coEvery {
            userRepository.rewards
        } returns userRewardsModelState

        coEvery {
            userRewardsModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        userRewardsModel
                )
        )
    }

    private fun signedInUser() {
        every { authManager.customerIdOrEmpty } returns "customerId"
    }

    private fun getCountrySpecificUser(countryCode: String) = FakeModels.userInfoModel().copy(
            addresses = listOf(
                    FakeModels.userAddressModel(
                            isPrimaryAddress = true,
                            countryCode = countryCode
                    )
            ),
            communicationOptions = listOf(
                    FakeModels.communicationOptionsModel(subscribed = true)
            )
    )

    /**
     * Used to tell if the list of support items contains an instance of a particular item type
     */
    private fun List<GPCPreferencesItem>.containsInstanceOf(
            @DrawableRes imageId: Int,
            @StringRes labelResId: Int
    ): Boolean {
        var doesContain = false
        for (item in this) {
            if (item.imageId == imageId && item.labelResId == labelResId) {
                doesContain = true
            }
        }
        return doesContain
    }
}
