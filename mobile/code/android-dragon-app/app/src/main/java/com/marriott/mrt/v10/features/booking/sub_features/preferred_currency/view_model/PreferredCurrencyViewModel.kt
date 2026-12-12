package com.marriott.mrt.v10.features.booking.sub_features.preferred_currency.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PreferredCurrencyViewModel @Inject constructor() : MarriottBaseViewModel<PreferredCurrencyViewState, PreferredCurrencyEvents>() {

    override fun buildInitialState(): PreferredCurrencyViewState = PreferredCurrencyViewState()

    fun onCloseButtonClicked() = sendEvent(PreferredCurrencyEvents.NavigateBack)

}
