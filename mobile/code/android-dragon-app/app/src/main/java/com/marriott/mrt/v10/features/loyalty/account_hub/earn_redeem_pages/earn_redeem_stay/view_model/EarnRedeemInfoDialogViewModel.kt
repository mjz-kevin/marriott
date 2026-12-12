package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.model.EarnRedeemInfoType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EarnRedeemInfoDialogViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val configRepository: ConfigRepository
) :
    MarriottBaseViewModel<EarnRedeemInfoDialogState, EarnRedeemInfoDialogEvents>() {

    override fun buildInitialState() = EarnRedeemInfoDialogState(EarnRedeemInfoType.CASH_POINTS)

    /**
     * Updates the selected points type
     */
    fun setStayEarnRedeemPointsType(offerTag: String) {
        EarnRedeemInfoType.typeByOfferTag(offerTag)?.let {
            updateState {
                copy(
                        earnRedeemInfoType = it
                )
            }
        }
    }

    fun onCloseClicked() {
        sendEvent(EarnRedeemInfoDialogEvents.OnCloseClicked)
    }

    /**
     * This function redirects to webView for terms & condition link
     */
    fun onTermsConditionsClicked() {
        viewModelScope.launch {
            val configModel = configRepository.config().first()
            val url = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_LOYALTY_EARN_REDEEM_TERMS_CONDITIONS_URL,
                    contentResolver = contentResolver
            )
            sendEvent(
                    EarnRedeemInfoDialogEvents.NavigateToWeb(
                            url
                    )
            )
        }

    }
}
