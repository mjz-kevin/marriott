package com.marriott.mrt.v10.features.booking.sub_features.offer_details_terms.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OfferDetailsTermsViewModel @Inject constructor() : MarriottBaseViewModel<OfferDetailsTermsState, OfferDetailsTermsEvents>() {

    override fun buildInitialState() = OfferDetailsTermsState()

    fun initTerms(terms: String) = updateState { copy(terms = terms) }

    fun onBackClicked() = sendEvent(OfferDetailsTermsEvents.NavigateUp)

}
