package com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model

import androidx.annotation.StringRes

sealed class EligibleAwardsEvents {
    data object NavigateBack : EligibleAwardsEvents()
    data object NavigateToAllAwards : EligibleAwardsEvents()
    data class DisplayMessage(val message: String) : EligibleAwardsEvents()
    data class DisplayErrorMessage(
            @StringRes val errorMsgId: Int,
            val navigateBack: Boolean = false
    ) : EligibleAwardsEvents()
}
