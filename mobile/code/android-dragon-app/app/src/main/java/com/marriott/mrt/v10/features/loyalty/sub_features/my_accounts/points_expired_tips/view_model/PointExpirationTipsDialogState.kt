package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogState

/**
 * It is a state about the UI on PointsExpirationTipsDialogFragment page
 */
data class PointExpirationTipsDialogState(
        @StringRes val titleRes: Int? = null,
        val body: String? = null,
        val pointsExpireTip: String? = null,
        val qualifyingActivityTip: String? = null,
        val termsAndConditionsButtonRes: Int? = null,
        val missingStayButtonRes: Int? = null
) : GenericMessageDialogState
