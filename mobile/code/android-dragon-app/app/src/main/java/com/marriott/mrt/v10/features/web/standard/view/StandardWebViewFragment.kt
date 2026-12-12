package com.marriott.mrt.v10.features.web.standard.view

import android.Manifest
import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebChromeClient.FileChooserParams
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewClient
import com.marriott.mrt.v10.features.web.standard.view_model.StandardWebViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Fragment should be used most likely everywhere except Hotel Dining and Instant Credit
 */
@AndroidEntryPoint
open class StandardWebViewFragment : BaseWebViewFragment<StandardWebViewModel>() {

    private val args: StandardWebViewFragmentArgs by navArgs()

    override val viewModel: StandardWebViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override val webViewClient: WebViewClient by lazy {
        object : BaseWebViewClient(viewModel) {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean {
                val url = request.url.toString()
                if (DeepLinkUtils.isThirdPartyAppDeepLink(url)) {
                    webController.openThirdPartyApp(this@StandardWebViewFragment, url)
                    return true
                }
                return super.shouldOverrideUrlLoading(view, request)
            }
        }
    }

    // Observes for Permission Requests in the webview and handles appropriately
    // There are some scenarios where a site may require camera or location permission
    // This allows the app to show any permission dialog as required, you will need to add the specific permission to the mapping fun `mapWebkitPermissionToCameraPermission`
    private val permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            _permissionRequest?.grant(arrayOf(resource))
        } else {
            _permissionRequest?.deny()
        }
    }

    // This is launched in the WebChromeClient onShowFileChooser override
    // Launcher handles taking the user to select a file to upload and sends the callback value to the web view
    // This allows us to handle file upload in our StandardWebView
    private val fileUploadLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    val results = result.data?.let { FileChooserParams.parseResult(result.resultCode, it) }
                    fileUploadCallback?.onReceiveValue(results)
                } else {
                    fileUploadCallback?.onReceiveValue(null)
                }
                fileUploadCallback = null
            }

    private var _permissionRequest: PermissionRequest? = null
    private var resource: String? = null
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setData(args.url, args.title)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.fragmentWebviewWebView.webChromeClient = getWebChromeClient()
        viewModel.onWebViewReady()
        super.onViewCreated(view, savedInstanceState)
    }

    override fun addOnBackPressedDispatcher() {
        activity?.onBackPressedDispatcher?.addCallback(
                viewLifecycleOwner,
                object : OnBackPressedCallback(true) {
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

    // overriding close avoids an app crash issue
    override fun close() {
        findNavController().popBackStack()
    }

    private fun getWebChromeClient() =
            object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest?) {
                    request?.let { permissionRequest ->
                        activity?.runOnUiThread {
                            permissionRequest.resources.forEach { permission ->
                                if (hasPermission(requireContext(), permission)
                                ) {
                                    permissionRequest.grant(permissionRequest.resources)
                                } else {
                                    _permissionRequest = permissionRequest
                                    resource = permission
                                    mapWebkitPermissionToCameraPermission(permission)?.let { mappedPermission ->
                                        permissionLauncher.launch(mappedPermission)
                                    }
                                }
                            }
                        }
                    }
                }

                override fun onShowFileChooser(
                        webView: WebView?,
                        filePathCallback: ValueCallback<Array<Uri>>?,
                        fileChooserParams: FileChooserParams?
                ): Boolean {
                    // If filePathCallback is null the file upload cannot succeed so we return instantly
                    fileUploadCallback = filePathCallback ?: return false
                    val intent = fileChooserParams?.createIntent()
                    fileUploadLauncher.launch(intent)
                    return true
                }

                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    viewModel.onWebViewLoadingProgress(newProgress)
                }
            }

    private fun hasPermission(context: Context, resource: String) = ContextCompat.checkSelfPermission(
            context, resource
    ) == PackageManager.PERMISSION_GRANTED

    /**
     * Webkit permissions do not cooperate with the permission request dialog
     *
     * Because of this, we need to map the webkit permission request to manifest permission
     *
     * If we need to enable future permissions from webkit (i.e. audio capture)
     * we would simply need to add the mapper to this function
     */
    private fun mapWebkitPermissionToCameraPermission(resource: String): String? =
            when (resource) {
                PermissionRequest.RESOURCE_VIDEO_CAPTURE -> Manifest.permission.CAMERA
                else -> null
            }
}
