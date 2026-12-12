package com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view.SettingsTermsAndConditionsBulletItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsTermsAndConditionsViewModel @Inject constructor(
        val configRepository: ConfigRepository,
        val mrtContentResolver: MRTContentResolver,
) : MarriottBaseViewModel<SettingsTermsAndConditionsViewState, SettingsTermsAndConditionsEvents>() {

    override fun buildInitialState(): SettingsTermsAndConditionsViewState =
            SettingsTermsAndConditionsViewState(
                    bulletList = mrtContentResolver.getStringArray(R.array.ABOUT_TERMS_TEXT_BULLET_ARRAY).map {
                        SettingsTermsAndConditionsBulletItem(
                                bulletText = it
                        )
                    }
            )

    fun onBackClicked() = sendEvent(SettingsTermsAndConditionsEvents.NavigateBack)

    fun onGotItThanksClicked() = sendEvent(SettingsTermsAndConditionsEvents.NavigateBack)

    fun onClickAllBonvoyTermsAndConditions() = viewModelScope.launch {
        val configModel = configRepository.config().first()
        val url = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_TERMS_CONDITIONS_PAGE_TERMS_URL,
                contentResolver = mrtContentResolver
        )
        sendEvent(SettingsTermsAndConditionsEvents.NavigateToTermsAndConditions(url))
    }

    fun onClickTermsAndConditions() = viewModelScope.launch {
        val configModel = configRepository.config().first()
        val url = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_TERMS_CONDITIONS_PAGE_TERMS_OF_USE_URL,
                contentResolver = mrtContentResolver
        )
        sendEvent(SettingsTermsAndConditionsEvents.NavigateToTermsAndConditions(url))
    }

}
