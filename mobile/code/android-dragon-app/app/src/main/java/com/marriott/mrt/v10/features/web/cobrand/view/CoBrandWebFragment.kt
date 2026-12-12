package com.marriott.mrt.v10.features.web.cobrand.view

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.web.base.WebCapabilities
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment
import com.marriott.mrt.v10.features.web.cobrand.js_overloads.JSWebBridge
import com.marriott.mrt.v10.features.web.cobrand.js_overloads.JSWebBridge.APP_JS_BRIDGE
import com.marriott.mrt.v10.features.web.cobrand.js_overloads.JSWebBridgeMapping
import com.marriott.mrt.v10.features.web.cobrand.pdf.PDFUtils
import com.marriott.mrt.v10.features.web.cobrand.view_model.CoBrandWebViewEvent
import com.marriott.mrt.v10.features.web.cobrand.view_model.CoBrandWebViewModel
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@AndroidEntryPoint
class CoBrandWebFragment : BaseWebViewFragment<CoBrandWebViewModel>() {

    companion object {
        const val CO_BRAND_CARD_ADD_ATTEMPT = "CO_BRAND_CARD_ADD_ATTEMPT"
        const val CO_BRAND_CARD_APPLICATION_ERROR = "CO_BRAND_CARD_APPLICATION_ERROR"
    }

    override val viewModel: CoBrandWebViewModel by viewModels()

    private val args: CoBrandWebFragmentArgs by navArgs()
    private var hasError: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.webUrl, args.cartId)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.fragmentWebviewWebView.webChromeClient = getWebChromeClient()
        //Inject JSBridge methods
        JSWebBridge.buildJSBridge(this)
        binding.fragmentWebviewWebView.addJavascriptInterface(this, APP_JS_BRIDGE)
        viewModel.observeCoBrandEvents(lifecycleScope) {
            when (it) {
                CoBrandWebViewEvent.LoadJavaScript -> loadJS()

                is CoBrandWebViewEvent.CloseWithError -> {
                    closeWithError()
                }
            }
        }
        findNavController()
                .getNavigationResult<String>(CoBrandWebFragment.CO_BRAND_CARD_APPLICATION_ERROR)
                ?.observe(viewLifecycleOwner) {
                    displayErrorMessage(it)
                    findNavController().removeNavigationResult<String>(
                            CoBrandWebFragment.CO_BRAND_CARD_APPLICATION_ERROR
                    )
                }
    }

    private fun getWebChromeClient() = object : WebChromeClient() {
        override fun onPermissionRequest(request: PermissionRequest?) {
            if (request == null) return
            WebCapabilities.requestPermission(this@CoBrandWebFragment, request)
        }
    }

    override fun addOnBackPressedDispatcher() {
        activity?.onBackPressedDispatcher?.addCallback(
                viewLifecycleOwner,
                object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        binding.fragmentWebviewWebView.let {
                            if (it.canGoBack() && !viewModel.isAtDestinationRoot(
                                        it.copyBackForwardList().currentIndex,
                                        it.copyBackForwardList().currentItem?.url.orEmpty()
                                )
                            ) {
                                it.goBack()
                                return
                            }
                        }
                        close()
                    }
                }
        )
    }

    private fun closeWithError() {
        hasError = true
        close()
    }

    override fun close() {
        lifecycleScope.launch {
            if (hasError) {
                findNavController().setNavigationResult(
                        CO_BRAND_CARD_APPLICATION_ERROR,
                        getString(R.string.COBRAND_CREDIT_CARD_APPLICATION_ERROR)
                )
            } else {
                findNavController().setNavigationResult(CO_BRAND_CARD_ADD_ATTEMPT, null)
            }

            findNavController().popBackStack()
            observeBackNavigationOnError()
        }
    }

    private fun loadJS() {
        binding.fragmentWebviewWebView.loadUrl(
                "javascript:" + JSWebBridge.generateApiFromRegisteredMethods()
        )
    }

    @JavascriptInterface
    @JSWebBridgeMapping("getPDFDocument")
    fun getPDFDocument(params: String) {
        val paramsMap = PDFUtils.convertJavaScriptParamsToMap(params)
        if (paramsMap == null) {
            handlePdfDisplayError()
            return
        }

        val contentType = paramsMap["contentType"]
        val url = paramsMap["url"]
        val data = paramsMap["data"]

        if (!data.isNullOrEmpty()) {
            try {
                val decodedData = URLDecoder.decode(data, StandardCharsets.UTF_8.name())
                PDFUtils.viewPdfFile(
                        PDFUtils.writeBytesAsFile(
                                requireActivity(),
                                Base64.decode(decodedData, Base64.DEFAULT)
                        ),
                        requireActivity()
                )
            } catch (e: Exception) {
                handlePdfDisplayError()
            }
        } else if (!url.isNullOrEmpty()) {
            try {
                when {
                    contentType.equals("pdf", true) -> {
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.setDataAndType(
                                Uri.parse(URLDecoder.decode(url, StandardCharsets.UTF_8.name())),
                                "application/pdf"
                        )
                        startActivity(intent)
                    }

                    contentType.equals("html", true) -> {
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data = Uri.parse(
                                URLDecoder.decode(url, StandardCharsets.UTF_8.name())
                        )
                        startActivity(intent)
                    }

                    else -> {
                        handlePdfDisplayError()
                    }
                }

            } catch (e: Exception) {
                handlePdfDisplayError()
            }
        } else {
            handlePdfDisplayError()
        }
    }

    @JavascriptInterface
    @JSWebBridgeMapping("onFinish")
    fun onFinish(params: String) {
        close()
    }

    private fun handlePdfDisplayError() {
        // send JSBridge send indicating that PDF display was failed.
        lifecycleScope.launch(Dispatchers.Main) { //run on UI thread
            try {
                val finalScriptToEvaluate = String.format(
                        PDFUtils.SCRIPT_CALL_SHOULD_NATIVE_HANDLE_BUTTON_PRESSED,
                        PDFUtils.PDF_DISPLAY_ERROR_JS_BRIDGE_STATUS
                )
                binding.fragmentWebviewWebView.evaluateJavascript(finalScriptToEvaluate, null)
            } catch (e: Exception) {
            }
        }
    }

    private fun observeBackNavigationOnError() =
            parentFragment?.let { parent ->
                parent.lifecycleScope.launch {
                    parent.findNavController().getNavigationResult<String>(
                            CO_BRAND_CARD_APPLICATION_ERROR
                    )?.observe(parent.viewLifecycleOwner) {
                        displayErrorMessage(it, view = parent.requireView())
                        parent.findNavController().removeNavigationResult<String>(
                                CO_BRAND_CARD_APPLICATION_ERROR
                        )
                    }
                }

            }

}
