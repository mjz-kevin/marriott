package com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.core.view.doOnPreDraw
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model.ViewTermsWebViewEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model.ViewTermsWebViewViewModel
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment.Companion.KEY_ARG_WEBVIEW_TITLE
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment.Companion.KEY_ARG_WEBVIEW_URL
import com.marriott.mrt.v10.features.web.standard.view.ViewTermsWebViewFragment
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ViewTermsWebViewDialogFragment :
    MarriottBaseComposeBottomSheetDialogFragment<ViewTermsWebViewViewModel>() {

    override val viewModel: ViewTermsWebViewViewModel by viewModels()

    companion object {
        const val KEY_AGREE_RESULT = "agreeResult"
    }

    private val frameLayoutId = View.generateViewId()

    private val viewTermsWebViewFragment by lazy {
        ViewTermsWebViewFragment().apply {
            arguments = Bundle().apply {
                putString(KEY_ARG_WEBVIEW_TITLE, args.title)
                putString(KEY_ARG_WEBVIEW_URL, args.url)
            }
        }
    }

    @Composable
    override fun Content() {
        ViewTermsWebViewDialogView(viewModel = viewModel, frameLayoutId)
    }

    private val args: ViewTermsWebViewDialogFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.handleButton(args.showButton)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is ViewTermsWebViewEvent.AgreeClickEvent -> onAgreeClicked()
            }
        }

        val frameLayout = view.findViewById<FrameLayout>(frameLayoutId)
        if (frameLayout != null) {
            addWebViewFragment()
        } else {
            view.doOnPreDraw {
                val frameLayoutUpdated = view.findViewById<FrameLayout>(frameLayoutId)
                if (frameLayoutUpdated != null) {
                    addWebViewFragment()
                }
            }
        }
    }

    private fun addWebViewFragment() {
        childFragmentManager.beginTransaction()
                .add(frameLayoutId, viewTermsWebViewFragment).commit()
    }

    private fun onAgreeClicked() {
        findNavController().setNavigationResult(KEY_AGREE_RESULT, true)
        dismiss()
    }

}
