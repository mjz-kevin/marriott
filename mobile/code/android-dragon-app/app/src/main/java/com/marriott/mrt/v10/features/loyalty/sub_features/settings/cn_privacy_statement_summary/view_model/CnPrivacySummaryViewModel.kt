package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CnPrivacySummaryViewModel @Inject constructor(
        val configRepository: ConfigRepository,
        val mrtContentResolver: MRTContentResolver,
) : MarriottBaseViewModel<CnPrivacySummaryViewState, CnPrivacySummaryEvents>() {

    private val cnPrivacySummaryConsentLoadHelper by lazy {
        CnPrivacySummaryConsentLoadHelper(
                mrtContentResolver,
                onWebLinkClick = {
                    sendEvent(CnPrivacySummaryEvents.NavigateToCnPrivacySummaryWeb(it))
                },
                onEmailLinkClick = {
                    sendEvent(CnPrivacySummaryEvents.NavigateToCnPrivacySummaryEmail(it))
                }
        )
    }

    init {
        viewModelScope.launch {
            cnPrivacySummaryConsentLoadHelper.build().let {
                updateState {
                    copy(
                            bulletList = it
                    )
                }
            }
        }
    }

    override fun buildInitialState(): CnPrivacySummaryViewState =
            CnPrivacySummaryViewState()

    fun onBackClicked() = sendEvent(CnPrivacySummaryEvents.NavigateBack)

    fun onGotItThanksClicked() = sendEvent(CnPrivacySummaryEvents.NavigateBack)

}
