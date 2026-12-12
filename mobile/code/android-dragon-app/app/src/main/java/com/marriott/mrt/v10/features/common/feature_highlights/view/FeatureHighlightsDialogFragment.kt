package com.marriott.mrt.v10.features.common.feature_highlights.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.FeatureHighlightsEvents
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.FeatureHighlightsViewModel
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.loyalty.account_hub.view.AccountHubFragment.Companion.REQUEST_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT
import com.marriott.mrt.v10.features.loyalty.account_hub.view.AccountHubFragment.Companion.RESULT_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT
import dagger.hilt.android.AndroidEntryPoint

/**
 * Displays a dialog to the user with a horizontally scrolling list of features we want to highlight.
 */
@AndroidEntryPoint
class FeatureHighlightsDialogFragment : MarriottBaseComposeBottomSheetDialogFragment<FeatureHighlightsViewModel>() {

    override val viewModel: FeatureHighlightsViewModel by viewModels()

    val args: FeatureHighlightsDialogFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        FeatureHighlightsDialogView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.buildFeatureHighlightItemsList(args.appDestination)
        viewModel.observeEvents(lifecycleScope) { featureHighlightsEvent ->
            when (featureHighlightsEvent) {
                is FeatureHighlightsEvents.NavigateBackToApp -> navigateUp()
                is FeatureHighlightsEvents.NavigateToNextItem -> navigateToNextItem(featureHighlightsEvent.position)
            }
        }
    }

    private fun navigateToNextItem(position: Int) {
        val itemSize = viewModel.viewState.value?.featureHighlightsItems?.size.getOrDefault(0)
        if (position == itemSize - 1) {
            dismiss()
        }
    }

    override fun onDestroyView() {
        if (activity is MainActivity) {
            (activity as MainActivity).onFeatureHighlightsDialogClosed()
        }
        setFragmentResult(
            RESULT_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT,
            bundleOf(
                REQUEST_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT to true
            )
        )
        super.onDestroyView()
    }
}
