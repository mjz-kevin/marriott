package com.marriott.mrt.v10.features.booking.sub_features.offer_details_terms.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.offer_details_terms.view_model.OfferDetailsTermsEvents
import com.marriott.mrt.v10.features.booking.sub_features.offer_details_terms.view_model.OfferDetailsTermsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OfferDetailsTermsFragment : MarriottBaseComposeBottomSheetDialogFragment<OfferDetailsTermsViewModel>() {

    private val args: OfferDetailsTermsFragmentArgs by navArgs()
    override val viewModel: OfferDetailsTermsViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initTerms(args.terms)
    }

    @Composable
    override fun Content() {
        OfferDetailsTermsView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                OfferDetailsTermsEvents.NavigateUp -> navigateUp()
            }
        }
    }
}
