package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountActivityMissingStayBillViewModel @Inject constructor(
    private val configRepository: ConfigRepository,
    private val contentResolver: MRTContentResolver
) : MarriottBaseComposeViewModel<Unit, AccountActivityMissingStayBillEvents, AccountActivityMissingStayBillIntent>() {

    private var missingStayRequestUrl: String? = null
    private var contactUsUrl: String? = null

    override fun buildInitialState() = Unit

    init {
        viewModelScope.launch {
            configRepository.config().first().let { configModel ->
                missingStayRequestUrl = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_MISSING_PAST_STAY_URL,
                    contentResolver = contentResolver
                )
                contactUsUrl = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_LINK_CONTACT_US_URL,
                    contentResolver = contentResolver
                )
            }
        }
    }

    override fun processIntent(intent: AccountActivityMissingStayBillIntent) {
        when (intent) {
            AccountActivityMissingStayBillIntent.OnCloseClicked -> onCloseClicked()
            AccountActivityMissingStayBillIntent.OnMissingStayRequestFormClicked -> onClickMissingStayRequestForm()
            AccountActivityMissingStayBillIntent.OnContactUsClicked -> onClickContactUs()
        }
    }

    private fun onCloseClicked() {
        sendEvent(AccountActivityMissingStayBillEvents.NavigateBack)
    }

    private fun onClickMissingStayRequestForm() {
        missingStayRequestUrl?.let {
            sendEvent(AccountActivityMissingStayBillEvents.NavigateToWebView(it))
        }
    }

    private fun onClickContactUs() {
        contactUsUrl?.let {
            sendEvent(AccountActivityMissingStayBillEvents.NavigateToWebView(it))
        }
    }
}
