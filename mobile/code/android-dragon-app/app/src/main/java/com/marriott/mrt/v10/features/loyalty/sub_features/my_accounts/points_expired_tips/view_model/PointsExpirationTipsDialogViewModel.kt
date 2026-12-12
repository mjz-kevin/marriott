package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view_model

import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.BaseMessageDialogViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.PointsExpirationTipsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view.PointsExpirationTipsDialogFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PointsExpirationTipsDialogViewModel @Inject constructor(
        private val pointsExpirationTipsAnalytics: PointsExpirationTipsAnalytics
) : BaseMessageDialogViewModel<PointsExpirationTipsDialogFragmentArgs, PointExpirationTipsDialogState>() {

    override fun buildInitialState() = PointExpirationTipsDialogState()

    override fun initDialog(navArgs: PointsExpirationTipsDialogFragmentArgs) {
        updateState {
            copy(
                    titleRes = navArgs.titleRes,
                    body = navArgs.body,
                    pointsExpireTip = navArgs.pointsExpireTip,
                    qualifyingActivityTip = navArgs.qualifyingActivityTip,
                    termsAndConditionsButtonRes = navArgs.termsAndConditionsButtonRes,
                    missingStayButtonRes = navArgs.missingStayButtonRes
            )
        }
    }

    /**
     * Track the number of times tool tips appear
     */
    fun trackPointsExpirationTipsState() {
        pointsExpirationTipsAnalytics.trackPointsExpirationTipsState()
    }
}
