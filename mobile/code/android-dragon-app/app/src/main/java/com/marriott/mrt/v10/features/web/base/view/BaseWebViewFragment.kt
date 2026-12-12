package com.marriott.mrt.v10.features.web.base.view

import android.content.res.Resources
import android.os.Bundle
import android.view.View
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.lifecycleScope
import com.marriott.components.view_extensions.applySettings
import com.marriott.components.view_extensions.applyStatusInsetPadding
import com.marriott.components.view_extensions.forceLoadWebContent
import com.marriott.components.view_extensions.setRawResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentWebview10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewClient
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewEvents
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewEvents.Close
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewModel
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner

abstract class BaseWebViewFragment<T : BaseWebViewModel> :
    MarriottBaseViewDataBindingFragment<FragmentWebview10Binding, T>() {

    private var isErrorContentSet = false

    open val webViewClient: WebViewClient by lazy {
        BaseWebViewClient(viewModel)
    }

    open fun addOnBackPressedDispatcher() = Unit

    companion object {
        const val KEY_ARG_WEBVIEW_TITLE = "title"
        const val KEY_ARG_WEBVIEW_URL = "url"
    }

    override fun bindingInflater(): Inflater<FragmentWebview10Binding> {
        return FragmentWebview10Binding::inflate
    }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        addOnBackPressedDispatcher()
        //Apply inset padding based upon the type of parent fragment
        binding.parentLayout.applyStatusInsetPadding(toApplyStatusInsetPadding())
        binding.fragmentWebviewWebView.webViewClient = webViewClient
        binding.fragmentWebviewWebView.applySettings()
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is Close -> close()
                is BaseWebViewEvents.ApplyLoadingAnimation -> handleSeamlessAuthLoaderVisibility(
                        it.isVisible,
                        it.programPartner
                )
                is BaseWebViewEvents.RetryWebLoad ->
                    binding.fragmentWebviewWebView.forceLoadWebContent(
                        url = it.url,
                        headerMap = it.headers,
                    )
            }
        }
        viewModel.viewState.observe(viewLifecycleOwner) { state ->
            binding.fragmentWebviewWebView.visibility =
                if (state.showGeneralError) View.GONE else View.VISIBLE
            binding.errorComposeView.visibility =
                if (state.showGeneralError) View.VISIBLE else View.GONE

            if (state.showGeneralError) {
                ensureErrorContent()
            }
        }
    }

    private fun ensureErrorContent() {
        if (isErrorContentSet) return

        isErrorContentSet = true

        binding.errorComposeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                BonvoyTheme {
                    WebViewLoadErrorContent(
                        modifier = Modifier.fillMaxSize(),
                        onRetryClick = viewModel::retryWebLoad,
                    )
                }
            }
        }
    }

    override fun onDestroyView() {
        isErrorContentSet = false
        super.onDestroyView()
    }

    open fun close() {
        navigateBack()
    }

    private fun handleSeamlessAuthLoaderVisibility(
            isVisible: Boolean,
        programPartner: SeamlessAuthPartner?
    ) {
        with(binding) {
            val animationRes = when (programPartner) {
                SeamlessAuthPartner.HVMB -> R.raw.hvmb_loading
                else -> Resources.ID_NULL
            }
            loadingAnimationView.setRawResource(animationRes)
            loadingContainer.visibility = if (isVisible && animationRes != Resources.ID_NULL) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    /**
     * If a StandardWebViewFragment is used inside a BottomSheet dialog,the value for
     * applyStatusInsetPadding should be false. So that, there won't be any extra white space on top.
     */
    private fun toApplyStatusInsetPadding() =
            (parentFragment is (MarriottBaseDataBindingBottomSheetDialogFragment<*, *>)).not()
                    && (parentFragment is (MarriottBaseComposeBottomSheetDialogFragment<*>)).not()
}
