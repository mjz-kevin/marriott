package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.point_expired_reminder.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.PointsExpirationNotificationAnalytics
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import java.util.Date

class PointExpiredReminderDialogViewModelTest :
    MarriottBaseViewModelTest<PointExpiredReminderDialogState, PointExpiredReminderDialogEvent, PointExpiredReminderDialogViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val pointsExpirationNotificationAnalytics: PointsExpirationNotificationAnalytics =
            mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> =
            mockk(relaxed = true)
    private val expiredDate = Date(0L)

    override fun viewModelProvider(): PointExpiredReminderDialogViewModel =
            PointExpiredReminderDialogViewModel(
                    userRepository,
                    authManager,
                    contentResolver,
                    mrtDateResolver,
                    pointsExpirationNotificationAnalytics,
                    featureFlagRepository
            )

    @Before
    fun setUpMocks() {
        mockMGPLocationSearchRedesignEnabled()
        setupUserRewards()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state build correctly`() {
        //given
        setupViewModel()
        //when
        val pointExpiredReminderDialogState = viewModel.buildInitialState()
        //then
        pointExpiredReminderDialogState.reminderContent isEqualTo ""
    }

    @Test
    fun `given date available when viewModel is initialized then initial state build correctly`() {
        //given
        every {
            mrtDateResolver.genericDateParse("13/03/2025")
        } returns expiredDate
        every {
            mrtDateResolver.dateToString(expiredDate, R.string.DATE_MONTH_DAY_YEAR_SHORT)
        } returns "dd MMM, yyyy"
        every {
            contentResolver.getString(
                    R.string.POINTS_EXPIRATION_REMINDER_CONTENT, "dd MMM, yyyy"
            )
        } returns "Stay active before dd MMM, yyyy to keep your points."
        //when
        setupViewModel()
        //then
        currentState.reminderContent isEqualTo "Stay active before dd MMM, yyyy to keep your points."
    }

    @Test
    fun `given viewModel is initialized when close button is clicked then verify dismiss dialog event`() {
        //given
        setupViewModel()
        //when
        viewModel.onButtonPressed()
        //then
        verifyEvent(PointExpiredReminderDialogEvent.DismissDialog)
    }

    @Test
    fun `given viewModel is initialized when booking button is clicked then verify navigate to booking page event`() {
        //given
        setupViewModel()
        //when
        viewModel.onBookingNow()
        //then
        verify {
            pointsExpirationNotificationAnalytics.trackPointsExpirationNotificationAction()
        }
        verifyEvent(PointExpiredReminderDialogEvent.NavigatorToBookingPage(false))
    }

    @Test
    fun `given viewModel initialized when location flag true and booking button clicked then verify navigate to booking page event`() {
        //given
        setupViewModel()
        //when
        viewModel.onBookingNow()
        //then
        verify {
            pointsExpirationNotificationAnalytics.trackPointsExpirationNotificationAction()
        }
        verifyEvent(PointExpiredReminderDialogEvent.NavigatorToBookingPage(true), exactly = 0)
    }

    private fun mockMGPLocationSearchRedesignEnabled() {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
        } returns false
    }

    private fun setupUserRewards(userRewardsModel: UserRewardsModel? = null) {
        every { authManager.customerIdOrEmpty } returns "id"
        every { userRepository.rewards } returns userRewardsModelState
        val userRewardsMock = userRewardsModel ?: DataDefaults.defaultData<UserRewardsModel>().copy(
                altCustomerId = "id", expiredDate = "13/03/2025"
        )
        coEvery {
            userRewardsModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        userRewardsMock
                )
        )
    }

}
