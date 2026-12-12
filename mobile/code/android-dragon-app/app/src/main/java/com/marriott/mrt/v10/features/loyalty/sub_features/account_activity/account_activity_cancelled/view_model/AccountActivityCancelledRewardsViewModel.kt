package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
class AccountActivityCancelledRewardsViewModel @Inject constructor(
        private val mrtContentResolver: MRTContentResolver
) : MarriottBaseViewModel<AccountActivityCancelledRewardsState, AccountActivityCancelledRewardsEvents>() {

    private val pointFormatter = NumberFormat.getInstance(Locale.getDefault())

    override fun buildInitialState() = AccountActivityCancelledRewardsState()

    fun setCancelledStayDetails(
            accountActivityItem: AccountActivityItem
    ) {
        val description = getAwardDescription(accountActivityItem)
        val pointsEarnedOrAwardCount = getPointsEarnedOrAwardCount(accountActivityItem)

        updateState {
            copy(
                    propertyId = accountActivityItem.propertyId,
                    title = accountActivityItem.title,
                    date = accountActivityItem.postDate,
                    description = description,
                    pointsEarnedOrAwardCount = pointsEarnedOrAwardCount,
                    orderedDate = accountActivityItem.orderedDate,
                    cancelledDate = accountActivityItem.canceledDate
            )
        }
    }

    fun navigateBack() {
        sendEvent(AccountActivityCancelledRewardsEvents.OnNavigateBack)
    }

    private fun getAwardDescription(accountActivityItem: AccountActivityItem) =
            if (accountActivityItem.typeCode == AccountActivityDetails.ACTIVITY_TYPE_AWARDS) {
                accountActivityItem.awardDescription
            } else {
                mrtContentResolver.getString(
                        if (accountActivityItem.pointsEarned >= 0) {
                            R.string.POINTS_EARNED
                        } else {
                            R.string.POINTS_DEDUCTED
                        }
                )
            }

    private fun getPointsEarnedOrAwardCount(accountActivityItem: AccountActivityItem) =
            if (accountActivityItem.typeCode == AccountActivityDetails.ACTIVITY_TYPE_AWARDS) {
                accountActivityItem.awardCount.toString()
            } else {
                pointFormatter.format(abs(accountActivityItem.pointsEarned))
            }

}
