package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class RequestToCancelAndDeleteAccountViewModel @Inject constructor(
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver,
        private val analytics: RequestToCancelAndDeleteAccountAnalytics
) : MarriottBaseViewModel<RequestToCancelAndDeleteViewState, RequestToCancelAndDeleteEvents>(analytics) {

    private var visitHelpCenterUrl: String? = null
    private var cancelAccountUrl: String? = null
    private var deleteAccountUrl: String? = null
    private var phoneNumber: String = ""

    override fun buildInitialState(): RequestToCancelAndDeleteViewState {
        return RequestToCancelAndDeleteViewState()
    }

    init {
        viewModelScope.launch {
            configRepository.config().collect(::onModelChanged)
        }
    }

    private fun onModelChanged(model: ConfigModel) {
        cancelAccountUrl = model.mobileNativeAppLinks[ConfigModelKeys.KEY_CANCEL_ACCOUNT_URL]
        deleteAccountUrl = model.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_DELETE_ACCOUNT_URL,
                contentResolver = contentResolver
        )
        visitHelpCenterUrl = model.mobileNativeAppLinks[ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL]
        phoneNumber = if (LocaleUtils.isCNLocale()) {
            model.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                    contentResolver = contentResolver
            )
        } else {
            val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country
            model.getGenericMobileNativeAppPhoneNumbers(
                    key = currentLocale,
                    contentResolver = contentResolver
            )
        }
        updateState {
            copy(
                    helpCenterTitle = if (LocaleUtils.isEnglishLocale()) R.string.VISIT_HELP_CENTER_TEXT else R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
                    helpCenterEndImageIcon = if (LocaleUtils.isEnglishLocale()) R.drawable.ic_arrow_right_10 else R.drawable.ic_call_10
            )
        }
    }

    /** navigate to help center link */
    fun onVisitHelpCenterClicked() {
        if (LocaleUtils.isEnglishLocale()) {
            visitHelpCenterUrl?.let {
                sendEvent(RequestToCancelAndDeleteEvents.NavigateToVisitHelpCenter(it))
            }
        } else {
            sendEvent(RequestToCancelAndDeleteEvents.NavigateToDialer(phoneNumber))
        }
    }

    /** navigate to cancel link */
    fun onCancelAccountClicked() {
        cancelAccountUrl?.let {
            sendEvent(RequestToCancelAndDeleteEvents.NavigateToCancelAccount(it))
        }
    }

    /** navigate to delete link */
    fun onDeleteAccountClicked() {
        deleteAccountUrl?.let {
            analytics.trackDeleteAccountClick()
            sendEvent(RequestToCancelAndDeleteEvents.NavigateToDeleteAccount(it))
        }
    }

    /** Click listeners for the back click action */
    fun onBackClicked() {
        sendEvent(RequestToCancelAndDeleteEvents.NavigateBackEvent)
    }
}
