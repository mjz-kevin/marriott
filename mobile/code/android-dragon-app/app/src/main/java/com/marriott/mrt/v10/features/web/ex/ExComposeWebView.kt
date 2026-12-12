package com.marriott.mrt.v10.features.web.ex

import android.Manifest
import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.http.SslError
import android.os.Parcelable
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient.FileChooserParams.parseResult
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marriott.components.view_extensions.applySettings
import com.marriott.components.view_extensions.clearJsBridgeResyncSchedule
import com.marriott.components.view_extensions.resyncJsBridgeInterface
import com.marriott.components.view_extensions.safeEvaluateJavascript
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.core.extensions.readAssetsFile
import com.marriott.mrt.v10.features.web.base.jsbridge.JS_INTERFACE_NAME
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandler
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandlerCache
import com.marriott.mrt.v10.features.web.base.manager.WebViewManager
import com.marriott.mrt.v10.features.web.base.view.BaseWebChromeClient
import com.marriott.mrt.v10.features.web.base.view.WebViewLoadErrorContent
import kotlinx.parcelize.Parcelize

private const val WEB_VIEW_JS_FILE_NAME = "WebViewJsBridge.js"

/**
 * A Jetpack Compose-based enhanced WebView component.
 *
 * This composable encapsulates common functionalities of the Android WebView, aiming to simplify
 * the process of embedding and managing web content within a Compose UI.
 * It provides the following core features:
 *
 * 1.  **Web Page Loading**: Accepts a URL and handles loading and displaying the corresponding web page.
 * 2.  **Lifecycle Awareness**: Utilizes Compose's `AndroidView` to correctly manage the WebView's creation, updates, and destruction, optimizing resource usage.
 * 3.  **State Management & Feedback**:
 *     *   Includes an internal loading state (`LOADING`), with a customizable loader height via the `loaderHeight` parameter.
 *     *   Includes an internal error state (`ERROR`). Displays an error screen if the page fails to load and provides a retry mechanism.
 *     *   Shows the web content upon successful loading (`SUCCESS`).
 * 4.  **JavaScript Bridge (JsBridge)**: Provides a JavaScript interface (`JsBridgeHandler`) enabling interaction between JavaScript code running within the web page and the host Android application, and vice-versa.
 * 5.  **File Upload Support**: Integrates handling for file selection triggered by `<input type="file">` elements within the webpage, using the system's file picker.
 * 6.  **Permission Request Handling**: Supports handling permission requests initiated by the web page (e.g., camera access) through the standard system permission flow.
 * 7.  **Resource Caching**: Uses a `WebViewManager` with object pooling to obtain and recycle WebView instances, improving performance and memory efficiency.
 * 8.  **Customization**: Allows external `Modifier` to be passed for layout and appearance customization.
 *
 * @param url [String] The URL of the web page to load.
 * @param modifier [Modifier] A modifier applied to the entire WebView component. Defaults to [Modifier].
 * @param loaderHeight [Int] The minimum height for the loading view in pixels. The actual displayed height will not be less than 300dp.
 * @param onJsBridgeHandlerCreated Lambda expression called once the [JsBridgeHandler] is created, allowing external registration of handlers for JavaScript calls.
 */
@Composable
fun ExComposeWebView(
    url: String,
    modifier: Modifier = Modifier,
    loaderHeight: Int = 0,
    onJsBridgeHandlerCreated: (jsBridgeHandler: JsBridgeHandler) -> Unit = {},
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val height = with(density) { maxOf(loaderHeight.toDp(), 300.dp) }
    val bridgeScript = remember { context.readAssetsFile(WEB_VIEW_JS_FILE_NAME) }

    val pageState = rememberSaveable(url) { mutableStateOf(PageState.LOADING) }
    var finalUrl by rememberSaveable { mutableStateOf("") }
    val hasError = rememberSaveable { mutableStateOf(false) }

    key(url) {
        val webView = remember { WebViewManager.obtain(context, url) }

        val filePathCallback = remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
        val permissionCallback = remember { mutableStateOf<PermissionRequest?>(null) }
        val resource = remember { mutableStateOf("") }

        val permissionLauncher = rememberPermissionLauncher(permissionCallback, resource)
        val fileUploadLauncher = rememberFileUploadLauncher(filePathCallback)

        val webViewCallbacks = rememberWebViewCallbacks(
            pageState = pageState,
            hasError = hasError,
            webView = webView,
            context = context,
        )
        val baseWebChromeClient = rememberWebChromeClient(
            context = context,
            permissionCallback = permissionCallback,
            resource = resource,
            permissionLauncher = permissionLauncher,
            filePathCallback = filePathCallback,
            fileUploadLauncher = fileUploadLauncher,
        )

        WebViewLifecycleEffect(
            webView = webView,
            url = url,
            bridgeScript = bridgeScript,
            onJsBridgeHandlerCreated = onJsBridgeHandlerCreated,
        )
        ExComposeWebViewContent(
            modifier = modifier,
            params = ExComposeWebViewContentParams(
                url = url,
                finalUrl = finalUrl,
                onFinalUrlChanged = { finalUrl = it },
                height = height,
                webView = webView,
                pageState = pageState,
                hasError = hasError,
                bridgeScript = bridgeScript,
                webViewCallbacks = webViewCallbacks,
                baseWebChromeClient = baseWebChromeClient,
                onJsBridgeHandlerCreated = onJsBridgeHandlerCreated,
            ),
        )
    }
}

@Composable
private fun WebViewLifecycleEffect(
    webView: WebView,
    url: String,
    bridgeScript: String?,
    onJsBridgeHandlerCreated: (JsBridgeHandler) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, webView, url) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    webView.onResume()
                    rebindJsBridge(
                        webView = webView,
                        url = url,
                        onJsBridgeHandlerCreated = onJsBridgeHandlerCreated,
                        bridgeScript = bridgeScript,
                    )
                }
                Lifecycle.Event.ON_PAUSE -> webView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            webView.onPause()
        }
    }
}

private data class ExComposeWebViewContentParams(
    val url: String,
    val finalUrl: String,
    val onFinalUrlChanged: (String) -> Unit,
    val height: Dp,
    val webView: WebView,
    val pageState: MutableState<PageState>,
    val hasError: MutableState<Boolean>,
    val bridgeScript: String?,
    val webViewCallbacks: ExWebViewCallbacks,
    val baseWebChromeClient: BaseWebChromeClient,
    val onJsBridgeHandlerCreated: (JsBridgeHandler) -> Unit,
)

@Composable
private fun ExComposeWebViewContent(
    modifier: Modifier,
    params: ExComposeWebViewContentParams,
) {
    Box {
        AndroidView(
            modifier = modifier
                .fillMaxWidth()
                .then(
                    when (params.pageState.value) {
                        PageState.SUCCESS -> Modifier.wrapContentHeight()
                        PageState.LOADING, PageState.ERROR -> Modifier.height(0.dp)
                    }
                ),
            factory = {
                setupWebView(
                    webView = params.webView,
                    url = params.url,
                    webViewCallbacks = params.webViewCallbacks,
                    baseWebChromeClient = params.baseWebChromeClient,
                    onJsBridgeHandlerCreated = params.onJsBridgeHandlerCreated,
                    bridgeScript = params.bridgeScript,
                )
                params.webView.syncPageStateIfAlreadyLoaded(
                    url = params.url,
                    finalUrl = params.finalUrl,
                    pageState = params.pageState,
                    hasError = params.hasError,
                    bridgeScript = params.bridgeScript,
                )
                params.webView
            },
            update = { view ->
                if (view.url != params.url && view.url != params.finalUrl) {
                    view.verifyAndLoadUrl(
                        url = params.url,
                        pageState = params.pageState,
                        hasError = params.hasError,
                    )
                } else {
                    view.syncPageStateIfAlreadyLoaded(
                        url = params.url,
                        finalUrl = params.finalUrl,
                        pageState = params.pageState,
                        hasError = params.hasError,
                        bridgeScript = params.bridgeScript,
                    )
                }
            },
            onRelease = { releasedWebView ->
                JsBridgeHandlerCache.peek(params.url)?.detach()
                releasedWebView.clearJsBridgeResyncSchedule()
                runCatching { releasedWebView.removeJavascriptInterface(JS_INTERFACE_NAME) }
                params.onFinalUrlChanged(releasedWebView.url.orEmpty())
                WebViewManager.recycle(releasedWebView, params.url)
            }
        )
        when (params.pageState.value) {
            PageState.LOADING -> LoadIngView(params.height)
            PageState.ERROR ->
                WebViewLoadErrorContent(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(params.height),
                    onRetryClick = {
                        params.hasError.value = false
                        params.pageState.value = PageState.LOADING
                        params.webView.verifyAndLoadUrl(
                            url = params.url,
                            pageState = params.pageState,
                            hasError = params.hasError,
                        )
                    },
                )

            else -> Unit
        }
    }
}

private fun WebView.verifyAndLoadUrl(
    url: String,
    pageState: MutableState<PageState>,
    hasError: MutableState<Boolean>,
) {
    val isTrusted = url.isTrusted()
    if (BuildConfig.DEBUG) {
        require(isTrusted) { "webview loading an untrusted url: $url" }
    }

    if (isTrusted) {
        loadUrl(url)
    } else {
        hasError.value = true
        pageState.value = PageState.ERROR
    }
}

private fun WebView.syncPageStateIfAlreadyLoaded(
    url: String,
    finalUrl: String,
    pageState: MutableState<PageState>,
    hasError: MutableState<Boolean>,
    bridgeScript: String?,
) {
    val loadedUrl = this.url.orEmpty()
    if (
        !hasError.value &&
        pageState.value == PageState.LOADING &&
        loadedUrl.isNotBlank() &&
        (this.url == url || this.url == finalUrl)
    ) {
        pageState.value = PageState.SUCCESS
        resyncJsBridgeInterface(bridgeScript)
    }
}

private fun String.isTrusted(): Boolean {
    return try {
        val uri = toUri()
        uri.scheme in setOf("https")
    } catch (_: Exception) {
        false
    }
}

@Composable
private fun rememberPermissionLauncher(
    permissionCallback: MutableState<PermissionRequest?>,
    resource: MutableState<String>,
): ActivityResultLauncher<String> {
    return rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionCallback.value?.grant(arrayOf(resource.value))
        } else {
            permissionCallback.value?.deny()
        }
        permissionCallback.value = null
    }
}

@Composable
private fun rememberFileUploadLauncher(
    filePathCallback: MutableState<ValueCallback<Array<Uri>>?>,
): ActivityResultLauncher<Intent> {
    return rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val results = if (result.resultCode == RESULT_OK) {
            result.data?.let { parseResult(result.resultCode, it) }
        } else {
            null
        }
        filePathCallback.value?.onReceiveValue(results)
        filePathCallback.value = null
    }
}

private fun showPageError(
    hasError: MutableState<Boolean>,
    pageState: MutableState<PageState>,
) {
    hasError.value = true
    pageState.value = PageState.ERROR
}

@Composable
private fun rememberWebViewCallbacks(
    pageState: MutableState<PageState>,
    hasError: MutableState<Boolean>,
    webView: WebView,
    context: Context,
): ExWebViewCallbacks {
    return remember {
        object : ExWebViewCallbacks {
            override fun onPageFinished(url: String?) {
                if (!hasError.value) {
                    pageState.value = PageState.SUCCESS
                }
                context.readAssetsFile(WEB_VIEW_JS_FILE_NAME)?.let {
                    webView.safeEvaluateJavascript(it)
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
            ) {
                if (request?.isForMainFrame == true) {
                    showPageError(hasError, pageState)
                }
            }

            override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: WebResourceResponse?
            ) {
                if (request?.isForMainFrame == true) {
                    showPageError(hasError, pageState)
                }
            }

            override fun onReceivedSslError(view: WebView?, error: SslError?) {
                showPageError(hasError, pageState)
            }
        }
    }
}

@Composable
private fun rememberWebChromeClient(
    context: Context,
    permissionCallback: MutableState<PermissionRequest?>,
    resource: MutableState<String>,
    permissionLauncher: ActivityResultLauncher<String>,
    filePathCallback: MutableState<ValueCallback<Array<Uri>>?>,
    fileUploadLauncher: ActivityResultLauncher<Intent>,
): BaseWebChromeClient {
    return remember {
        BaseWebChromeClient(
            permissionCallback = { permissionRequest ->
                permissionRequest.resources.forEach { permission ->
                    if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                        permissionRequest.grant(permissionRequest.resources)
                    } else {
                        permissionCallback.value = permissionRequest
                        resource.value = permission
                        when (permission) {
                            PermissionRequest.RESOURCE_VIDEO_CAPTURE -> Manifest.permission.CAMERA
                            else -> null
                        }?.let {
                            permissionLauncher.launch(it)
                        }
                    }
                }
            },
            fileUploadCallback = { valueCallback, fileChooserParams ->
                if (valueCallback == null || fileChooserParams == null) {
                    filePathCallback.value = null
                    return@BaseWebChromeClient false
                }

                filePathCallback.value = valueCallback
                fileUploadLauncher.launch(fileChooserParams.createIntent())
                return@BaseWebChromeClient true
            }
        )
    }
}

@Suppress("SetJavaScriptEnabled")
private fun setupWebView(
    webView: WebView,
    url: String,
    webViewCallbacks: ExWebViewCallbacks,
    baseWebChromeClient: BaseWebChromeClient,
    onJsBridgeHandlerCreated: (JsBridgeHandler) -> Unit,
    bridgeScript: String?,
) {
    webView.apply {
        applySettings()
        webViewClient = ExWebViewClient(webViewCallbacks)
        webChromeClient = baseWebChromeClient
    }
    rebindJsBridge(
        webView = webView,
        url = url,
        onJsBridgeHandlerCreated = onJsBridgeHandlerCreated,
        bridgeScript = bridgeScript,
    )
}

private fun rebindJsBridge(
    webView: WebView,
    url: String,
    onJsBridgeHandlerCreated: (JsBridgeHandler) -> Unit,
    bridgeScript: String?,
) {
    val jsBridgeHandler = JsBridgeHandlerCache.obtain(url)
    jsBridgeHandler.notifyHandlerAttached(onJsBridgeHandlerCreated)
    jsBridgeHandler.bindMsgToJs { script -> webView.safeEvaluateJavascript(script) }
    runCatching { webView.removeJavascriptInterface(JS_INTERFACE_NAME) }
    webView.addJavascriptInterface(jsBridgeHandler, JS_INTERFACE_NAME)
    webView.resyncJsBridgeInterface(bridgeScript)
}

@Composable
private fun LoadIngView(height: Dp) {
    SkeletonLoader(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
    )
}

@Parcelize
private enum class PageState : Parcelable {
    LOADING, SUCCESS, ERROR
}
