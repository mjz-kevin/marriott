package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model

import android.telephony.PhoneNumberUtils
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class NeedHelpDialogViewModel @Inject constructor(
        configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver,
        val featureFlagRepository: FeatureFlagRepository
) : MarriottBaseViewModel<NeedHelpDialogState, NeedHelpDialogEvent>() {

    private var visitHelpCenterUrl: String = ""
    private var phoneNumber: String? = ""

    init {
        val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country

        viewModelScope.launch {
            val configModel = configRepository.config().first()
            phoneNumber = if (LocaleUtils.isCNLocale()) {
                configModel.getGenericMobileNativeAppPhoneNumbers(
                        key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                        contentResolver = contentResolver
                )
            } else {
                configModel.getGenericMobileNativeAppPhoneNumbers(
                        key = currentLocale,
                        contentResolver = contentResolver
                )
            }

            //Temporary fix until Andrew does a global fix
            if (phoneNumber.isNullOrEmpty()) {
                phoneNumber = configModel.getGenericMobileNativeAppPhoneNumbers(
                        key = ConfigModelKeys.CURRENT_LOCALE + Locale.US,
                        contentResolver = contentResolver
                )
            }

            val phoneNumberDescription = String.format(
                    contentResolver.getString(R.string.NEED_HELP_PAGE_FORGOT_EMAIL_ADDRESS_SUBTITLE),
                    PhoneNumberUtils.formatNumber(phoneNumber, Locale.getDefault().country)
            )

            val isCnMobileAuthEnable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
            val isCnMobileAuthResetPasswordEnable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE
            )

            updateState {
                copy(
                        phoneNumber = phoneNumberDescription,
                        helpCenterTitle = if (LocaleUtils.isEnglishLocale()) R.string.VISIT_HELP_CENTER_TEXT else R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
                        helpCenterEndImageIcon = if (LocaleUtils.isEnglishLocale()) R.drawable.ic_arrow_right_10 else R.drawable.ic_call_10,
                        resetPasswordHintText = getResetPasswordHintText(
                            isCnMobileAuthEnable,
                            isCnMobileAuthResetPasswordEnable
                        )
                )
            }

            visitHelpCenterUrl = configModel.getGenericMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                    contentResolver = contentResolver
            )

        }
    }

    override fun buildInitialState(): NeedHelpDialogState {
        return NeedHelpDialogState()
    }

    fun onBackClicked() = sendEvent(NeedHelpDialogEvent.NavigateBackEvent)
    fun onForgotPasswordClicked() = sendEvent(NeedHelpDialogEvent.NavigateForgotPasswordEvent)
    fun onForgotMemberNumberClicked() = sendEvent(NeedHelpDialogEvent.NavigateForgotMemberNumberEvent)
    fun onForgotEmailClicked() = sendEvent(NeedHelpDialogEvent.NavigateToDialerEvent(phoneNumber.getOrDefault()))
    fun onVisitHelpCenterClicked() {
        if (LocaleUtils.isEnglishLocale()) {
            sendEvent(NeedHelpDialogEvent.NavigateVisitHelpCenterEvent(visitHelpCenterUrl))
        } else {
            sendEvent(NeedHelpDialogEvent.NavigateToDialerEvent(phoneNumber.getOrDefault()))
        }
    }

    /***
     * @return the hint text of reset password. Distinguish cn user and no-cn user.
     * @param isCnMobileAuthEnable
     */
    private fun getResetPasswordHintText(
            isCnMobileAuthEnable: Boolean,
            isCnMobileAuthResetPasswordEnable: Boolean
    ): Int {
        return if (isCnMobileAuthEnable && isCnMobileAuthResetPasswordEnable && LocaleUtils.isMainlandChinaLocale()) {
            R.string.NEED_HELP_PAGE_FORGOT_PASSWORD_PHONE_OR_EMAIL_SUBTITLE
        } else {
            R.string.NEED_HELP_PAGE_FORGOT_PASSWORD_SUBTITLE
        }
    }
}
