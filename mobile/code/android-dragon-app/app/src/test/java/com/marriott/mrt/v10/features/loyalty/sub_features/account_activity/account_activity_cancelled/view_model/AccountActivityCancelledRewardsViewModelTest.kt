package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import io.mockk.every
import io.mockk.mockk
import org.junit.Test
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class AccountActivityCancelledRewardsViewModelTest : MarriottBaseViewModelTest<AccountActivityCancelledRewardsState, AccountActivityCancelledRewardsEvents, AccountActivityCancelledRewardsViewModel>() {

    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val accountActivityItem: AccountActivityItem = mockk(relaxed = true)
    private val pointFormatter = NumberFormat.getInstance(Locale.getDefault())
    override fun viewModelProvider() = AccountActivityCancelledRewardsViewModel(mrtContentResolver)

    @Test
    fun `given viewmodel is initialized then initial state is built correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.buildInitialState()

        //then
        currentState.propertyId isEqualTo null
        currentState.title isEqualTo ""
        currentState.date isEqualTo ""
        currentState.description isEqualTo null
        currentState.pointsEarnedOrAwardCount isEqualTo null
        currentState.cancelledDate isEqualTo null
        currentState.orderedDate isEqualTo null
    }

    @Test
    fun `given viewmodel is initialized when navigateBack is called then OnNavigateBack is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.navigateBack()

        //then
        verifyEvent(AccountActivityCancelledRewardsEvents.OnNavigateBack)
    }

    @Test
    fun `given account activity type is mrt_rewards when setCancelledStayDetails is called then state is correctly updated`() {
        //given
        every {
            accountActivityItem.typeCode
        } returns AccountActivityDetails.ACTIVITY_TYPE_AWARDS

        setupViewModel()

        //when
        viewModel.setCancelledStayDetails(accountActivityItem)

        //then
        currentState.description isEqualTo accountActivityItem.awardDescription
        currentState.pointsEarnedOrAwardCount isEqualTo accountActivityItem.awardCount.toString()
    }

    @Test
    fun `given account activity type is not mrt_rewards and points count is zero or more when setCancelledStayDetails is called then state is correctly updated`() {
        //given
        every {
            accountActivityItem.typeCode
        } returns AccountActivityDetails.ACTIVITY_TYPE_OTHER

        every {
            accountActivityItem.pointsEarned
        } returns 100

        every { mrtContentResolver.getString(R.string.POINTS_EARNED) } returns "Points earned"

        setupViewModel()

        //when
        viewModel.setCancelledStayDetails(accountActivityItem)

        //then
        currentState.description isEqualTo "Points earned"
        currentState.pointsEarnedOrAwardCount isEqualTo pointFormatter.format(
                abs(accountActivityItem.pointsEarned)
        )
    }

    @Test
    fun `given account activity type is not mrt_rewards and points count is less than zero when setCancelledStayDetails is called then state is correctly updated`() {
        //given
        every {
            accountActivityItem.typeCode
        } returns AccountActivityDetails.ACTIVITY_TYPE_OTHER

        every {
            accountActivityItem.pointsEarned
        } returns -1

        every { mrtContentResolver.getString(R.string.POINTS_DEDUCTED) } returns "Points Deducted"

        setupViewModel()

        //when
        viewModel.setCancelledStayDetails(accountActivityItem)

        //then
        currentState.description isEqualTo "Points Deducted"
        currentState.pointsEarnedOrAwardCount isEqualTo pointFormatter.format(
                abs(accountActivityItem.pointsEarned)
        )
    }
}
