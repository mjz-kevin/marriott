package com.marriott.mrt.v10.features.web.qrv_corporate.view

import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment
import com.marriott.mrt.v10.features.web.qrv_corporate.view_model.QrvCorporateVerificationState
import com.marriott.mrt.v10.features.web.qrv_corporate.view_model.QrvCorporateWebEvents
import com.marriott.mrt.v10.features.web.qrv_corporate.view_model.QrvCorporateWebViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

const val RESULT_KEY_QRV_CORPORATE = "RESULT_KEY_QRV_CORPORATE"

@AndroidEntryPoint
class QRVCorporateWebFragment : BaseWebViewFragment<QrvCorporateWebViewModel>() {

    private val args: QRVCorporateWebFragmentArgs by navArgs()

    override val viewModel: QrvCorporateWebViewModel by viewModels()

    private var hasDeliveredResult = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setData(args.url, "")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.fragmentWebviewWebView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                viewModel.onWebViewLoadingProgress(newProgress)
            }
        }
        viewModel.onWebViewReady()
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeQrvCorporateEvents(scope = viewLifecycleOwner) {
            when (it) {
                is QrvCorporateWebEvents.VerificationStatusUpdated -> handleQrvCorporateStatusUpdate(it.state)
            }
        }
    }

    override fun addOnBackPressedDispatcher() {
        requireActivity().onBackPressedDispatcher.addCallback(
            owner = viewLifecycleOwner,
            onBackPressedCallback = object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    binding.fragmentWebviewWebView.let {
                        if (it.canGoBack()) {
                            it.goBack()
                            return
                        }
                    }
                    close()
                }
            }
        )
    }

    override fun close() {
        findNavController().popBackStack()
    }

    private fun handleQrvCorporateStatusUpdate(state: QrvCorporateVerificationState) {
        hasDeliveredResult = true
        deliverQrvCorporateResult(state == QrvCorporateVerificationState.REGISTRATION_SUCCESS)
        close()
    }

    private fun deliverQrvCorporateResult(success: Boolean) {
        findNavController().setNavigationResult(RESULT_KEY_QRV_CORPORATE, success)
    }

    override fun onDestroy() {
        if (hasDeliveredResult.not()) {
            deliverQrvCorporateResult(success = false)
        }
        super.onDestroy()
    }
}
