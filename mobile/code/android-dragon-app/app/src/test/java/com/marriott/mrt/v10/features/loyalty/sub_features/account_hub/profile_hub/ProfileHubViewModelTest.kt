package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.profile_hub

import android.content.SharedPreferences
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.composables.LoyaltyTier
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.KoreanConsentPrefs
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_STATUS_ACTIVE
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_STATUS_PENDING
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationShipModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.CustomerAuthStatusModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.UserRelationshipRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.common.mfa.utils.HRTMFAEvent
import com.marriott.mrt.v10.features.common.mfa.utils.MFAUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.common.AccountHubUtils.userNameFormat
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.ProfileHubAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.ProfileHubEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.ProfileHubState
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.ProfileHubViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubDebugMenuItem
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMemberRelationshipTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenu
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenuTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Date
import java.util.Locale
import javax.inject.Named

class ProfileHubViewModelTest :
    MarriottBaseViewModelTest<ProfileHubState, ProfileHubEvent, ProfileHubViewModel>() {
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val userRelationshipRepository: UserRelationshipRepository = mockk(relaxed = true)
    private val debugRepository: DebugRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val pushNotificationRepository: PushNotificationRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val mfaUtils: MFAUtils = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(
        relaxed = true
    )
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val programPartnerModelState: MRTCustomerModelState<MyProgramPartners> = mockk(
        relaxed = true
    )
    private val analytics: ProfileHubAnalytics = mockk(relaxed = true)

    @Named(KoreanConsentPrefs.NAME)
    private val koreanSharedPrefs: SharedPreferences = mockk(relaxed = true)

    @Named(SharedPreferenceConstants.NotificationPrefs.NAME)
    private val notificationSharedPrefs: SharedPreferences = mockk(relaxed = true)

    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
    private val loyaltySharedPrefs: SharedPreferences = mockk(relaxed = true)
    override fun viewModelProvider(): ProfileHubViewModel = ProfileHubViewModel(
        userRepository = userRepository,
        debugRepository = debugRepository,
        authManager = authManager,
        contentResolver = contentResolver,
        dateResolver = dateResolver,
        pushNotificationRepository = pushNotificationRepository,
        configRepository = configRepository,
        featureFlagRepository = featureFlagRepository,
        mfaUtils = mfaUtils,
        analytics = analytics,
        koreanSharedPrefs = koreanSharedPrefs,
        notificationSharedPrefs = notificationSharedPrefs,
        loyaltySharedPrefs = loyaltySharedPrefs,
        userRelationshipRepository = userRelationshipRepository
    )

    override fun setup() {
        super.setup()
        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
        //given
        setupUserDataMocks()
        setupOtherDataMocks()
    }

    override fun tearDown() {
        unmockkStatic(MainApplication::class)
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given cn user and FF is on when request verifyCnPhoneNumber then check event`() = runTest {
        // given
        val defaultLocale = Locale.getDefault()
        Locale.setDefault(Locale.SIMPLIFIED_CHINESE)

        every { contentResolver.getString(R.string.SETTINGS_VERIFY_MOBILE_PHONE) } returns "verify"
        every {
            contentResolver.getString(
                R.string.SETTINGS_VERIFY_MOBILE_PHONE_REASON
            )
        } returns "reason"
        coEvery {
            featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_PHONE_VERIFY_FEATURE
            )
        } returns true
        coEvery { userRepository.isMobileAuthEnabled(any()) } returns LoadingState.Success(
            CustomerAuthStatusModel(
                isPhoneAuthEnabled = false,
                isAccountActivated = true
            )
        )

        // when
        setupViewModel()

        // then
        val message = "verify\nreason"
        verifyEvent(
            ProfileHubEvent.NavigateToVerifyPhonePage("18566667777", message),
            1
        )

        Locale.setDefault(defaultLocale)
    }

    @Test
    fun `given cn user and FF is off when request verifyCnPhoneNumber then check event`() =
        runTest {
            // given
            val defaultLocale = Locale.getDefault()
            Locale.setDefault(Locale.SIMPLIFIED_CHINESE)

            every {
                contentResolver.getString(
                    R.string.SETTINGS_VERIFY_MOBILE_PHONE
                )
            } returns "verify"
            every {
                contentResolver.getString(
                    R.string.SETTINGS_VERIFY_MOBILE_PHONE_REASON
                )
            } returns "reason"
            coEvery {
                featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
                )
            } returns false
            coEvery {
                featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_PHONE_VERIFY_FEATURE
                )
            } returns false
            coEvery { userRepository.isMobileAuthEnabled(any()) } returns LoadingState.Success(
                CustomerAuthStatusModel(
                    isPhoneAuthEnabled = false,
                    isAccountActivated = true
                )
            )

            // when
            setupViewModel()

            // then
            val message = "verify\nreason"
            verifyEvent(
                ProfileHubEvent.NavigateToVerifyPhonePage("18566667777", message),
                0
            )

            Locale.setDefault(defaultLocale)
        }

    @Test
    fun `given viewModel is initialized when building initial state then initial state build correctly`() =
        runTest {
            //given
            setupViewModel()

            //when
            val profileHubState = viewModel.buildInitialState()

            //then
            profileHubState.loyaltyTier isEqualTo LoyaltyTier.MEMBER
            profileHubState.iconTintColor isEqualTo null
            profileHubState.lifetimeStatusBadgeDrawable isEqualTo Int.MIN_VALUE
            profileHubState.memberName isEqualTo null
            profileHubState.memberSinceText isEqualTo null
            profileHubState.memberNumber isEqualTo null
            profileHubState.memberRelationships isEqualTo emptyList<ProfileHubMemberRelationshipTileItem>()
            profileHubState.profileHubMenuItems isEqualTo emptyList<GenericItem>()
            profileHubState.isDarkMode isEqualTo false
            profileHubState.isLoadingData isEqualTo true
            profileHubState.isRefreshing isEqualTo false
        }

    @Test
    fun `given debug menu is enabled and the locale is not mainland when creating profile menu list check items are correct`() =
        runTest {
            // given
            val defaultLocale = Locale.getDefault()
            Locale.setDefault(Locale.US)

            every {
                debugRepository.isDebugMenuEnabled
            } returns MutableStateFlow(true).asStateFlow()

            setupViewModel()

            // when
            val items = currentState.profileHubMenuItems as MutableList<GenericItem>

            // then
            items.isNotEmpty() isEqualTo true
            viewModel.updateMenuItems(true)
            currentState.profileHubMenuItems.size isEqualTo 1 //It's a skeleton item
            viewModel.updateMenuItems(false)
            val menuItems = currentState.profileHubMenuItems as MutableList<GenericItem>
            menuItems.size isEqualTo 8 //Profile hub menu list

            // Debug Button
            val debugButton = menuItems.removeAt(0) as ProfileHubDebugMenuItem
            debugButton.buttonText isEqualTo R.string.debug_app_name

            // Profile Hub Menu Items
            val profileHubMenuItems = menuItems.filterIsInstance<ProfileHubMenuTileItem>()
            profileHubMenuItems.size isEqualTo 7
            profileHubMenuItemsTest(profileHubMenuItems, false)

            Locale.setDefault(defaultLocale)
        }

    @Test
    fun `given debug menu is enabled and the locale is mainland when creating profile menu list check items are correct`() =
        runTest {
            // given
            val defaultLocale = Locale.getDefault()
            Locale.setDefault(Locale.SIMPLIFIED_CHINESE)

            every {
                debugRepository.isDebugMenuEnabled
            } returns MutableStateFlow(true).asStateFlow()

            setupViewModel()

            // when
            val items = currentState.profileHubMenuItems as MutableList<GenericItem>

            // then
            items.isNotEmpty() isEqualTo true
            viewModel.updateMenuItems(true)
            currentState.profileHubMenuItems.size isEqualTo 1 //It's a skeleton item
            viewModel.updateMenuItems(false)
            val menuItems = currentState.profileHubMenuItems as MutableList<GenericItem>
            menuItems.size isEqualTo 10 //Profile hub menu list

            // Debug Button
            val debugButton = menuItems.removeAt(0) as ProfileHubDebugMenuItem
            debugButton.buttonText isEqualTo R.string.debug_app_name

            // Profile Hub Menu Items
            val profileHubMenuItems = menuItems.filterIsInstance<ProfileHubMenuTileItem>()
            profileHubMenuItems.size isEqualTo 9
            profileHubMenuItemsTest(profileHubMenuItems, true)

            Locale.setDefault(defaultLocale)
        }

    @Test
    fun `given member relationship list when list added to update state then check relationship items are available`() =
        runTest {
            //given
            setupViewModel()

            //when
            val memberRelationshipTileItems =
                currentState.memberRelationships as List<ProfileHubMemberRelationshipTileItem>

            //then
            memberRelationshipTileItems.isNotEmpty().isEqualTo(true)

            // Lifetime Elite Status tile item
            memberRelationshipTileItems[0].relationshipImage.isEqualTo(
                R.drawable.ic_lifetime_small_10
            )
            memberRelationshipTileItems[0].relationshipText.isEqualTo("Lifetime Silver Elite")
            memberRelationshipTileItems[0].totalNights.isEqualTo("90 Nights")
            memberRelationshipTileItems[0].totalNightsVisibility.isEqualTo(true)
            memberRelationshipTileItems[0].actions.isNotNull()

            // Franchise Owner tile item
            memberRelationshipTileItems[1].relationshipImage.isEqualTo(
                R.drawable.ic_my_accounts_hotel_owner_10
            )
            memberRelationshipTileItems[1].relationshipText.isEqualTo("Hotel Owner")
            memberRelationshipTileItems[1].totalNights.isEqualTo("")
            memberRelationshipTileItems[1].totalNightsVisibility.isEqualTo(false)
            memberRelationshipTileItems[1].actions.isNull()

            // Marriott Bonvoy® Cardmember tile item
            memberRelationshipTileItems[2].relationshipImage.isEqualTo(
                R.drawable.ic_key_station_small_10
            )
            memberRelationshipTileItems[2].relationshipText.isEqualTo(
                "Marriott Bonvoy® Cardmember"
            )
            memberRelationshipTileItems[2].totalNights.isEqualTo("")
            memberRelationshipTileItems[2].totalNightsVisibility.isEqualTo(false)
            memberRelationshipTileItems[2].actions.isNull()

            // Residences Owner tile item
            val status = buildUserInfoModel().userRelationships?.get(2)?.status ?: "ACTIVE"
            true isEqualTo (status == RESIDENCE_STATUS_ACTIVE || status == RESIDENCE_STATUS_PENDING)
            memberRelationshipTileItems[3].relationshipImage.isEqualTo(
                R.drawable.ic_my_accounts_residence_owner_10
            )
            memberRelationshipTileItems[3].relationshipText.isEqualTo("Residence Owner")
            memberRelationshipTileItems[3].totalNights.isEqualTo("")
            memberRelationshipTileItems[3].totalNightsVisibility.isEqualTo(false)
            memberRelationshipTileItems[3].actions.isNull()

            // Residences Club Member tile item
            memberRelationshipTileItems[4].relationshipImage.isEqualTo(
                R.drawable.ic_my_accounts_residences_club_member_10
            )
            memberRelationshipTileItems[4].relationshipText.isEqualTo("Residences Club Member")
            memberRelationshipTileItems[4].totalNights.isEqualTo("")
            memberRelationshipTileItems[4].totalNightsVisibility.isEqualTo(false)
            memberRelationshipTileItems[4].actions.isNull()
        }

    @Test
    fun `given profile hub menu list and locale is not mainland when list added to update state then check menu items are available`() =
        runTest {
            //given
            val defaultLocale = Locale.getDefault()
            Locale.setDefault(Locale.US)// to ensure the locale is not China
            setupViewModel()

            //when
            val items = currentState.profileHubMenuItems

            //then
            items.isNotEmpty().isEqualTo(true)
            viewModel.updateMenuItems(true)
            currentState.profileHubMenuItems.size isEqualTo 1 //It's a skeleton item
            viewModel.updateMenuItems(false)
            val profileHubMenuItems =
                currentState.profileHubMenuItems.filterIsInstance<ProfileHubMenuTileItem>()
            profileHubMenuItems.size isEqualTo 7
            profileHubMenuItemsTest(profileHubMenuItems, false)

            Locale.setDefault(defaultLocale)
        }

    @Test
    fun `given profile hub menu list and locale is mainland when list added to update state then check menu items are available`() =
        runTest {
            //given
            val defaultLocale = Locale.getDefault()
            Locale.setDefault(Locale.SIMPLIFIED_CHINESE)
            setupViewModel()

            //when
            val items = currentState.profileHubMenuItems

            //then
            items.isNotEmpty().isEqualTo(true)
            viewModel.updateMenuItems(true)
            currentState.profileHubMenuItems.size isEqualTo 1 //It's a skeleton item
            viewModel.updateMenuItems(false)
            val profileHubMenuItems =
                currentState.profileHubMenuItems.filterIsInstance<ProfileHubMenuTileItem>()
            profileHubMenuItems.size isEqualTo 9
            profileHubMenuItemsTest(profileHubMenuItems, true)

            Locale.setDefault(defaultLocale)
        }

    @Test
    fun `given user is (Silver Lifetime Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.SILVER_LIFETIME_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.SILVER
            iconTintColor isEqualTo R.color.icon_silver
            badgeDrawable isEqualTo R.drawable.ic_silver_lifetime_status_dot_10
        }

    @Test
    fun `given user is (Silver Achiever Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.SILVER_ACHIEVER_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.SILVER
            iconTintColor isEqualTo R.color.icon_silver
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Silver Referral Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.SILVER_REFERRAL_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.SILVER
            iconTintColor isEqualTo R.color.icon_silver
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Gold Lifetime Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.GOLD_LIFETIME_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.GOLD
            iconTintColor isEqualTo R.color.icon_gold
            badgeDrawable isEqualTo R.drawable.ic_gold_lifetime_status_dot_10
        }

    @Test
    fun `given user is (Gold Achiever Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.GOLD_ACHIEVER_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.GOLD
            iconTintColor isEqualTo R.color.icon_gold
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Gold Referral Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.GOLD_REFERRAL_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.GOLD
            iconTintColor isEqualTo R.color.icon_gold
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Platinum Lifetime Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.PLATINUM
            iconTintColor isEqualTo R.color.icon_platinum
            badgeDrawable isEqualTo R.drawable.ic_platinum_lifetime_status_dot_10
        }

    @Test
    fun `given user is (Platinum Achiever Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.PLATINUM_ACHIEVER_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.PLATINUM
            iconTintColor isEqualTo R.color.icon_platinum
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Platinum Referral Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.PLATINUM_REFERRAL_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.PLATINUM
            iconTintColor isEqualTo R.color.icon_platinum
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Titanium Lifetime Elite Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.TITANIUM_LIFETIME_ELITE_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.TITANIUM
            iconTintColor isEqualTo R.color.icon_ambassador
            badgeDrawable isEqualTo R.drawable.ic_titanium_lifetime_status_dot_10
        }

    @Test
    fun `given user is (Titanium Achiever Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.TITANIUM_ACHIEVER_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.TITANIUM
            iconTintColor isEqualTo R.color.icon_titanium
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Titanium Referral Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.TITANIUM_REFERRAL_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.TITANIUM
            iconTintColor isEqualTo R.color.icon_titanium
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Ambassador Achiever Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.AMBASSADOR
            iconTintColor isEqualTo R.color.icon_ambassador
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Ambassador Referral Member) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.AMBASSADOR_REFERRAL_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.AMBASSADOR
            iconTintColor isEqualTo R.color.icon_ambassador
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Basic Member - MGD) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.BASIC_MGD_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.MEMBER
            iconTintColor isEqualTo R.color.icon_basic
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Basic Member - MRD) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks(LevelType.BASIC_MRD_MEMBER)
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.MEMBER
            iconTintColor isEqualTo R.color.icon_basic
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given user is (Unknown) when data updated to state then check loyaltyTier, iconTintColor & badgeDrawable`() =
        runTest {
            //given
            setupUserRewardsMocks("Unknown")
            setupViewModel()

            //when
            val loyaltyTier = currentState.loyaltyTier
            val iconTintColor = currentState.iconTintColor
            val badgeDrawable = currentState.lifetimeStatusBadgeDrawable

            //then
            loyaltyTier isEqualTo LoyaltyTier.MEMBER
            iconTintColor isEqualTo R.color.icon_basic
            badgeDrawable isEqualTo null
        }

    @Test
    fun `given first & last name then check user name correctly formatted in vm state`() = runTest {
        every { userNameFormat(mockk()) } returns "Amit Roy"

        setupViewModel()
        currentState.memberName isEqualTo "Amit Roy"
    }

    @Test
    fun `given CN first & last name then check user name correctly formatted in vm state`() =
        runTest {
            // given
            setupLocaleMockData(Locale.CHINA)

            every {
                userInfoModelState.observeUser()
            } returns flowOf(
                LoadingState.Success(
                    buildUserInfoModel(
                        givenName = "明", lastName = "李"
                    )
                )
            )
            // when
            setupViewModel()
            // then
            currentState.memberName isEqualTo "李 明"
        }

    @Test
    fun `given CN localized first & last name then check user name correctly formatted in vm state`() =
        runTest {
            // given
            setupLocaleMockData(Locale.CHINA)

            every {
                userInfoModelState.observeUser()
            } returns flowOf(
                LoadingState.Success(
                    buildUserInfoModel(
                        givenName = "Amit", lastName = "Roy",
                        localizedGivenName = "明", localizedLastName = "李"
                    )
                )
            )
            // when
            setupViewModel()
            // then
            currentState.memberName isEqualTo "李 明"
        }

    @Test
    fun `given profile menu enum as PERSONAL_INFO and HRT FF is false when click on Personal Info menu then verify the event clicking`() =
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
            } returns false

            setupViewModel()
            viewModel.onMenuClicked(ProfileHubMenu.PERSONAL_INFO)
            verifyEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.PERSONAL_INFO))
        }

    @Test
    fun `given profile menu enum as PERSONAL_INFO and HRT FF is true when click on Personal Info menu then verify the event clicking`() =
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
            } returns true

            setupViewModel()
            viewModel.onMenuClicked(ProfileHubMenu.PERSONAL_INFO)
            verifyEvent(ProfileHubEvent.NavigateToPersonalInformation)
        }

    @Test
    fun `given profile menu enum as WALLET when click on Wallet menu then verify the event clicking`() =
        runTest {
            setupViewModel()
            viewModel.onMenuClicked(ProfileHubMenu.WALLET)
            verifyEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.WALLET))
        }

    @Test
    fun `given profile menu enum as PREFERENCES when click on Preferences menu then verify the event clicking`() =
        runTest {
            setupViewModel()
            viewModel.onMenuClicked(ProfileHubMenu.PREFERENCES)
            verifyEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.PREFERENCES))
        }

    @Test
    fun `given profile menu enum as SECURITY when click on Security menu then verify the event clicking`() =
        runTest {
            setupViewModel()
            viewModel.onMenuClicked(ProfileHubMenu.SECURITY)
            verifyEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.SECURITY))
        }

    @Test
    fun `given profile menu enum as MEMBER_SUPPORT when click on Member Support menu then verify the event clicking`() =
        runTest {
            setupViewModel()
            viewModel.onMenuClicked(ProfileHubMenu.MEMBER_SUPPORT)
            verifyEvent(ProfileHubEvent.NavigateToMemberSupport("memberSupportUrl"))
        }

    @Test
    fun `given profile menu enum as PRIVACY_AND_ACCOUNT_MANAGEMENT when click on Privacy & Account Mgmt menu then verify the event clicking`() =
        runTest {
            setupViewModel()
            viewModel.onMenuClicked(ProfileHubMenu.PRIVACY_AND_ACCOUNT_MANAGEMENT)
            verifyEvent(
                ProfileHubEvent.ProfileMenuNavigation(
                    ProfileHubMenu.PRIVACY_AND_ACCOUNT_MANAGEMENT
                )
            )
        }

    @Test
    fun `given profile menu enum as SIGN_OUT when click on Sign out menu then verify the event clicking`() =
        runTest {
            setupViewModel()
            viewModel.onMenuClicked(ProfileHubMenu.SIGN_OUT)
            verifyEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.SIGN_OUT))
        }

    @Test
    fun `given viewModel initialized when click on total nights then verify the event for Lifetime Status screen navigation`() =
        runTest {
            setupViewModel()
            viewModel.onTotalNightsClicked()
            verifyEvent(ProfileHubEvent.NavigateToLifetimeStatusScreen)
        }

    @Test
    fun `given viewModel initialized when click on close button then verify the event for back navigation`() =
        runTest {
            setupViewModel()
            viewModel.navigateBack()
            verifyEvent(ProfileHubEvent.NavigateBack)
        }

    @Test
    fun `given viewModel initialized when click on sign out from dialog then verify to store the stay push subscription status`() =
        runTest {
            mockkObject(SharedPreferenceConstants.NotificationPrefs.Keys)
            every {
                SharedPreferenceConstants.NotificationPrefs.Keys.getStoredStayPushSubscriptionStatus(
                    buildUserInfoModel().customerId
                )
            } returns "customerId:is_stay_push_subscribed"
            setupViewModel()
            viewModel.storeStayPushSubscriptionStatus()
            verify {
                notificationSharedPrefs.edit()
                    .putBoolean("customerId:is_stay_push_subscribed", true)
            }
            unmockkObject(SharedPreferenceConstants.NotificationPrefs.Keys)
        }

    @Test
    fun `given viewModel initialized when click on sign out from dialog then verify clear data shared preferences`() =
        runTest {
            every {
                pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs
            } returns false
            setupViewModel()
            viewModel.clearAllData()
            verify {
                koreanSharedPrefs.edit().putBoolean(
                    KoreanConsentPrefs.Keys.IS_ALL_TERMS_ACCEPTED,
                    false
                )
            }
            verify {
                loyaltySharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.LoyaltyPrefs.Keys.ANIMATE_REWARDS_MEMBER_CARD,
                    false
                )
            }
            verify {
                authManager.postSignInStatus(AuthStatus.UserSignedOutManually)
            }
        }

    @Test
    fun `given HRT FF false when HRT event callback scope triggered then verify the HRT event collection`() =
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
            } returns false

            setupViewModel()
            every { mfaUtils.mfaEvent } returns flowOf(HRTMFAEvent.HRTMFASuccess)
            viewModel.observeMFAEvent()
            verifyEvent(ProfileHubEvent.NavigateToPersonalInformation)
        }

    @Test
    fun `given HRT FF true when HRT event callback scope triggered then verify event not called`() =
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
            } returns true

            setupViewModel()
            every { mfaUtils.mfaEvent } returns flowOf(HRTMFAEvent.HRTMFASuccess)
            viewModel.observeMFAEvent()
            verifyEvent(ProfileHubEvent.NavigateToPersonalInformation, 0)
        }

    @Test
    fun `given debug menu item is already visible when click sequence is complete then another debug button is not added`() =
        runTest {
            // given
            setupViewModel()

            every { debugRepository.setDebugMenuEnabled(any()) } returns true

            // when
            viewModel.onClickSequenceCompleted()

            // then
            val debugMenuInstances =
                currentState.profileHubMenuItems.filterIsInstance<ProfileHubDebugMenuItem>()

            debugMenuInstances.size isEqualTo 1
        }

    @Test
    fun `given debug menu item is not visible when click sequence is complete then another debug button is not added`() =
        runTest {
            // given
            every {
                debugRepository.isDebugMenuEnabled
            } returns MutableStateFlow(false).asStateFlow()

            every { debugRepository.setDebugMenuEnabled(any()) } returns true

            setupViewModel()

            // Verify debug menu is not visible before click sequence is completed
            val debugMenuVisible =
                currentState.profileHubMenuItems.any { it is ProfileHubDebugMenuItem }

            debugMenuVisible.isFalse()

            // when
            viewModel.onClickSequenceCompleted()

            // then
            val debugMenuInstances =
                currentState.profileHubMenuItems.filterIsInstance<ProfileHubDebugMenuItem>()

            debugMenuInstances.size isEqualTo 1
        }

    @Test
    fun `showing skeleton loader on screen load with transition animation`() = runTest {
        setupViewModel()
        viewModel.updateMenuItems(true)
        val skeletonItem = currentState.profileHubMenuItems.filterIsInstance<SkeletonLoaderItem>()
        skeletonItem.size isEqualTo 1
    }

    @Test
    fun `given viewModel initialized when pull to refresh then verify function correctly invoked`() =
        runTest {
            setupViewModel()
            viewModel.refreshProfileHubDetails()
            verify { userRewardsModelState.forceUpdate() }
            verify { userInfoModelState.forceUpdate() }
            verify { programPartnerModelState.forceUpdate() }
        }

    @Test
    fun `Given getting the icp inquiry url when click icp text then send event to navigate to icp inquiry page`() =
        runTest {
            setupViewModel()

            viewModel.sentNavigateToICPInquiryWebPageEvent()

            verifyEvent(ProfileHubEvent.NavigateToWebPage("icpInquiryUrl"))
        }

    @Test
    fun `Given viewmodel is initialized when click icp tooltip then send a event to navigate to message dialog`() =
        runTest {
            setupViewModel()

            viewModel.navigateToMessageDialogPage()

            verifyEvent(
                ProfileHubEvent.NavigateToMessageDialogFragment(
                    titleRes = R.string.CN_ICP_DISCLAIMER_TITLE_TEXT,
                    bodyRes = R.string.CN_ICP_DISCLAIMER_BODY_TEXT,
                    buttonRes = R.string.MOBILE_KEY_HELP_FAQ_TITLE,
                    button2Res = R.string.PROFILE_HUB_DIALOG_TEXT_VIEW_ICP,
                    isTitleCenterAligned = true
                )
            )
        }

    @Test
    fun `Given show message dialog when click asking for help button then send a event to navigate to Chinese help page`() =
        runTest {
            setupViewModel()

            viewModel.handleMessage(R.string.MOBILE_KEY_HELP_FAQ_TITLE)

            verifyEvent(ProfileHubEvent.NavigateToWebPage("memberSupportUrl"))
        }

    private fun setupUserDataMocks() {
        //User info mocks
        coEvery { userRepository.userInfo } returns userInfoModelState
        every {
            userInfoModelState.observeUser()
        } returns flowOf(LoadingState.Success(buildUserInfoModel()))

        //User rewards mocks
        coEvery { userRepository.rewards } returns userRewardsModelState
        every {
            userRewardsModelState.observeUser()
        } returns flowOf(LoadingState.Success(buildUserRewardsModel()))

        //Program partner mocks
        coEvery { userRepository.programPartners } returns programPartnerModelState
        every {
            programPartnerModelState.observeUser()
        } returns flowOf(LoadingState.Success(FakeModels.programPartnerModel()))
        every { programPartnerModelState.currentValue.value()?.hasCoBrandPartners() } returns true

        //Config model mocks
        coEvery {
            configRepository.config()
        } returns flowOf(
            DataDefaults.defaultData<ConfigModel>().copy(
                mobileNativeAppLinks = mapOf(
                    Pair(
                        ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                        "memberSupportUrl"
                    ),
                    Pair(
                        ConfigModelKeys.KEY_LINK_ICP_INQUIRY_WEB_PAGE_URL,
                        "icpInquiryUrl"
                    ),
                )
            )
        )
    }

    private fun setupUserRewardsMocks(currentLevelType: String = LevelType.SILVER_LIFETIME_MEMBER) {
        every {
            userRewardsModelState.observeUser()
        } returns flowOf(LoadingState.Success(buildUserRewardsModel(currentLevelType)))
    }

    private fun setupOtherDataMocks() {
        //Other mocks
        every { dateResolver.dateToString(Date(), R.string.DATE_YEAR) } returns ""
        every {
            contentResolver.getQuantityString(
                R.plurals.PROFILE_HUB_TOTAL_NIGHTS,
                buildUserRewardsModel().totalLifeTimeNights ?: 0,
                buildUserRewardsModel().totalLifeTimeNights ?: 0
            )
        } returns "90 Nights"
        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerIdFlow } returns flowOf("customerId")
        every { debugRepository.isDebugMenuEnabled } returns MutableStateFlow(false).asStateFlow()
        every {
            contentResolver.getString(
                R.string.PROFILE_HUB_LIFETIME_PROGRESS
            )
        } returns "Lifetime Progress"
        every {
            contentResolver.getString(
                R.string.HOTEL_OWNER_TITLE
            )
        } returns "Hotel Owner"
        every {
            contentResolver.getString(
                R.string.RESIDENCES_CLUB_MEMBER_TITLE
            )
        } returns "Residences Club Member"
        every {
            contentResolver.getString(
                R.string.RESIDENCE_OWNER_TITLE
            )
        } returns "Residence Owner"
        every {
            contentResolver.getString(
                R.string.MEMBER_CARD_DESIGNATION
            )
        } returns "Marriott Bonvoy® Cardmember"
    }

    private fun buildUserInfoModel(
        givenName: String = "AMIT",
        lastName: String = "ROY",
        localizedGivenName: String? = null,
        localizedLastName: String? = null
    ) = FakeModels.userInfoModel(
        customerId = "customerId",
        givenName = givenName,
        lastName = lastName,
        localizedGivenName = localizedGivenName,
        localizedLastName = localizedLastName,
        phones = listOf(
            UserPhoneModel(
                phoneCode = "CN",
                countryCode = "CN",
                phoneNumber = "18566667777",
            )
        ),
        addresses = listOf(
            UserAddressModel(
                addressCode = "shanghai",
                state = "shanghai",
                countryCode = "CN",
                isMailingAddress = true,
                isPrimaryAddress = true,
                addressType = "home",
                addressLine1 = "nanjingdonglu",
                city = "shanghai"
            )
        ),
        userRelationships = listOf(
            UserRelationShipModel(
                relationshipId = null,
                associationCode = "FO",
                associationType = null,
                type = null,
                status = null
            ),
            UserRelationShipModel(
                relationshipId = null,
                associationCode = "RS",
                associationType = null,
                type = null,
                status = null
            ),
            UserRelationShipModel(
                relationshipId = null,
                associationCode = "RESIDENCE_OWNER",
                associationType = null,
                type = null,
                status = "ACTIVE"
            ),

            )
    )

    private fun buildUserRewardsModel(
        currentLevelType: String = LevelType.SILVER_LIFETIME_MEMBER
    ) = FakeModels.userRewardsModel(
        altCustomerId = "customerId",
        eliteLifetimeCode = currentLevelType,
        currentLevelType = currentLevelType,
        rewardsNumber = "12345678",
        eliteLifeTimeLevel = "Lifetime Silver Elite",
        totalLifeTimeNights = 90,
        enrollmentDate = "10/01/2023"
    )

    private fun profileHubMenuItemsTest(
        profileHubMenuItems: List<ProfileHubMenuTileItem>, isMainlandLocale: Boolean
    ) {
        // My Profile
        profileHubMenuItems[0].categoryTitle.isEqualTo(R.string.PROFILE_HUB_MY_PROFILE)
        profileHubMenuItems[0].menuTitle.isEqualTo(R.string.PERSONAL_INFORMATION_LABEL)
        profileHubMenuItems[0].menuStartIcon.isEqualTo(R.drawable.ic_person_10)
        profileHubMenuItems[0].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[0].profileHubMenu.isEqualTo(ProfileHubMenu.PERSONAL_INFO)
        profileHubMenuItems[0].isDividerVisible.isEqualTo(true)

        // Wallet
        profileHubMenuItems[1].categoryTitle.isEqualTo(null)
        profileHubMenuItems[1].menuTitle.isEqualTo(R.string.WALLET)
        profileHubMenuItems[1].menuStartIcon.isEqualTo(R.drawable.ic_wallet)
        profileHubMenuItems[1].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[1].profileHubMenu.isEqualTo(ProfileHubMenu.WALLET)
        profileHubMenuItems[1].isDividerVisible.isEqualTo(true)

        // Preferences
        profileHubMenuItems[2].categoryTitle.isEqualTo(null)
        profileHubMenuItems[2].menuTitle.isEqualTo(R.string.PROFILE_HUB_PREFERENCES)
        profileHubMenuItems[2].menuStartIcon.isEqualTo(R.drawable.ic_heart_10)
        profileHubMenuItems[2].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[2].profileHubMenu.isEqualTo(ProfileHubMenu.PREFERENCES)
        profileHubMenuItems[2].isDividerVisible.isEqualTo(false)

        // Settings / Security
        profileHubMenuItems[3].categoryTitle.isEqualTo(R.string.PROFILE_HUB_SETTINGS)
        profileHubMenuItems[3].menuTitle.isEqualTo(R.string.SECURITY_LABEL)
        profileHubMenuItems[3].menuStartIcon.isEqualTo(Int.MIN_VALUE)
        profileHubMenuItems[3].topMargin.isEqualTo(R.dimen.space_xlarge)
        profileHubMenuItems[3].profileHubMenu.isEqualTo(ProfileHubMenu.SECURITY)
        profileHubMenuItems[3].isDividerVisible.isEqualTo(true)

        // Member Support
        profileHubMenuItems[4].categoryTitle.isEqualTo(null)
        profileHubMenuItems[4].menuTitle.isEqualTo(R.string.REWARDS_MEMBER_SUPPORT)
        profileHubMenuItems[4].menuStartIcon.isEqualTo(Int.MIN_VALUE)
        profileHubMenuItems[4].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[4].profileHubMenu.isEqualTo(ProfileHubMenu.MEMBER_SUPPORT)
        profileHubMenuItems[4].isDividerVisible.isEqualTo(true)

        if (isMainlandLocale) {
            profileHubMenuItemsForCNTest(profileHubMenuItems)
        } else {
            profileHubMenuItemsForNonCNTest(profileHubMenuItems)
        }
    }

    private fun profileHubMenuItemsForNonCNTest(profileHubMenuItems: List<ProfileHubMenuTileItem>) {
        // Privacy and account management
        profileHubMenuItems[5].categoryTitle.isEqualTo(null)
        profileHubMenuItems[5].menuTitle.isEqualTo(R.string.PROFILE_HUB_PRIVACY_AND_ACCOUNT_MGMT)
        profileHubMenuItems[5].menuStartIcon.isEqualTo(Int.MIN_VALUE)
        profileHubMenuItems[5].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[5].profileHubMenu.isEqualTo(
            ProfileHubMenu.PRIVACY_AND_ACCOUNT_MANAGEMENT
        )
        profileHubMenuItems[5].isDividerVisible.isEqualTo(true)

        // Sign out
        profileHubMenuItems[6].categoryTitle.isEqualTo(null)
        profileHubMenuItems[6].menuTitle.isEqualTo(R.string.MENU_OPTION_SIGN_OUT)
        profileHubMenuItems[6].menuStartIcon.isEqualTo(Int.MIN_VALUE)
        profileHubMenuItems[6].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[6].profileHubMenu.isEqualTo(ProfileHubMenu.SIGN_OUT)
        profileHubMenuItems[6].isDividerVisible.isEqualTo(false)
    }

    private fun profileHubMenuItemsForCNTest(profileHubMenuItems: List<ProfileHubMenuTileItem>) {
        // collection personal information
        profileHubMenuItems[5].categoryTitle.isEqualTo(null)
        profileHubMenuItems[5].menuTitle.isEqualTo(
            R.string.SETTINGS_PAGE_COLLECTION_PERSONAL_INFORMATION_TITLE
        )
        profileHubMenuItems[5].menuStartIcon.isEqualTo(Int.MIN_VALUE)
        profileHubMenuItems[5].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[5].profileHubMenu.isEqualTo(
            ProfileHubMenu.COLLECTION_PERSONAL_INFORMATION
        )
        profileHubMenuItems[5].isDividerVisible.isEqualTo(true)

        // personal information shared with 3rd parties
        profileHubMenuItems[6].categoryTitle.isEqualTo(null)
        profileHubMenuItems[6].menuTitle.isEqualTo(
            R.string.SETTINGS_PAGE_INFORMATION_SHARED_WITH_THIRD_PARTIES_TITLE
        )
        profileHubMenuItems[6].menuStartIcon.isEqualTo(Int.MIN_VALUE)
        profileHubMenuItems[6].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[6].profileHubMenu.isEqualTo(
            ProfileHubMenu.INFORMATION_SHARED_WITH_THIRD_PARTIES
        )
        profileHubMenuItems[6].isDividerVisible.isEqualTo(true)

        // Privacy and account management
        profileHubMenuItems[7].categoryTitle.isEqualTo(null)
        profileHubMenuItems[7].menuTitle.isEqualTo(R.string.PROFILE_HUB_PRIVACY_AND_ACCOUNT_MGMT)
        profileHubMenuItems[7].menuStartIcon.isEqualTo(Int.MIN_VALUE)
        profileHubMenuItems[7].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[7].profileHubMenu.isEqualTo(
            ProfileHubMenu.PRIVACY_AND_ACCOUNT_MANAGEMENT
        )
        profileHubMenuItems[7].isDividerVisible.isEqualTo(true)

        // Sign out
        profileHubMenuItems[8].categoryTitle.isEqualTo(null)
        profileHubMenuItems[8].menuTitle.isEqualTo(R.string.MENU_OPTION_SIGN_OUT)
        profileHubMenuItems[8].menuStartIcon.isEqualTo(Int.MIN_VALUE)
        profileHubMenuItems[8].topMargin.isEqualTo(R.dimen.space_none)
        profileHubMenuItems[8].profileHubMenu.isEqualTo(ProfileHubMenu.SIGN_OUT)
        profileHubMenuItems[8].isDividerVisible.isEqualTo(false)
    }

    private fun setupLocaleMockData(locale: Locale) {
        mockkObject(MainApplication)
        val mockedApp = mockk<MainApplication>(relaxed = true)
        val mockedResources = mockk<Resources>(relaxed = true)
        val mockedConfig = mockk<Configuration>(relaxed = true)
        val mockedLocaleList = mockk<LocaleList>(relaxed = true)

        every { MainApplication.instance } returns mockedApp
        every { mockedApp.resources } returns mockedResources
        every { mockedResources.configuration } returns mockedConfig
        every { mockedConfig.locales } returns mockedLocaleList
        every {
            mockedLocaleList.get(any())
        } returns locale
    }
}
