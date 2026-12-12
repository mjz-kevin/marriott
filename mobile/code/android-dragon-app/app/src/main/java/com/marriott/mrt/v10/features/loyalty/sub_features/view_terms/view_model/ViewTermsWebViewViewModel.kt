package com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ViewTermsWebViewViewModel @Inject constructor() : MarriottBaseViewModel<ViewTermsWebViewState, ViewTermsWebViewEvent>() {

    override fun buildInitialState(): ViewTermsWebViewState = ViewTermsWebViewState()

    fun onAgreeClicked() = sendEvent(ViewTermsWebViewEvent.AgreeClickEvent)

    /**
     * to handle, hide and show of button
     */
    fun handleButton(showButton: Boolean) {
        updateState {
            copy(showButton = showButton)
        }
    }
}
