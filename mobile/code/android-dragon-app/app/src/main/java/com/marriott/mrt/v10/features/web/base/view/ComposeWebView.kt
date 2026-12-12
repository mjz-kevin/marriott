package com.marriott.mrt.v10.features.web.base.view

import android.Manifest
import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.HttpAuthHandler
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient.FileChooserParams.parseResult
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.marriott.components.view_extensions.applySettings
import com.marriott.components.view_extensions.forceLoadWebContent
import com.marriott.components.view_extensions.resyncJsBridgeInterface
import com.marriott.components.view_extensions.safeEvaluateJavascript
import com.marriott.mrt.core.extensions.readAssetsFile
import com.marriott.mrt.v10.features.web.base.jsbridge.JS_INTERFACE_NAME
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandler
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeWebViewIntent
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewClient
import com.marriott.mrt.v10.features.web.base.view_model.WebViewEventCallback

private const val WEB_VIEW_JS_FILE_NAME = "WebViewJsBridge.js"

@Suppress("SetJavaScriptEnabled")
@Composable
fun ComposeWebView(
    url: String,
    modifier: Modifier = Modifier,
    headers: Map<String, String> = emptyMap(),
    reloadKey: Int = 0,
    navigationCommand: WebViewNavigationCommand? = null,
    navigationCommandId: Int = 0,
    shouldOverrideUrlLoading: (Uri) -> Boolean = { false },
    processIntent: (JsBridgeWebViewIntent) -> Unit,
) {
    val context = LocalContext.current
    val webView = remember { WebView(context) }
    val jsBridgeHandler = remember(webView) {
        JsBridgeHandler { script -> webView.safeEvaluateJavascript(script) }
    }
    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var permissionCallback by remember { mutableStateOf<PermissionRequest?>(null) }
    var resource by remember { mutableStateOf("") }

    val permissionLauncher = rememberPermissionLauncher(permissionCallback, resource)
    val fileUploadLauncher = rememberFileUploadLauncher(filePathCallback)

    DisposableEffect(jsBridgeHandler, webView) {
        onDispose {
            jsBridgeHandler.destroy()
            runCatching { webView.destroy() }
        }
    }

    LaunchedEffect(jsBridgeHandler) {
        webView.setupClients(
            context = context,
            jsBridgeHandler = jsBridgeHandler,
            processIntent = processIntent,
            shouldOverrideUrlLoading = shouldOverrideUrlLoading,
            onPermissionNeeded = { permissionRequest, permission ->
                permissionCallback = permissionRequest
                resource = permission
                when (permission) {
                    PermissionRequest.RESOURCE_VIDEO_CAPTURE -> Manifest.permission.CAMERA
                    else -> null
                }?.let { permissionLauncher.launch(it) }
            },
            onFileUpload = { valueCallback, intent ->
                filePathCallback = valueCallback
                fileUploadLauncher.launch(intent)
            },
        )
    }
    LaunchedEffect(url, reloadKey, headers) {
        if (url.isNotBlank()) {
            webView.forceLoadWebContent(url, headers)
        }
    }
    LaunchedEffect(navigationCommand, navigationCommandId) {
        when (navigationCommand) {
            WebViewNavigationCommand.GoBack -> {
                if (webView.canGoBack()) {
                    webView.goBack()
                }
            }
            WebViewNavigationCommand.GoForward -> {
                if (webView.canGoForward()) {
                    webView.goForward()
                }
            }
            WebViewNavigationCommand.Refresh -> webView.reload()
            null -> return@LaunchedEffect
        }
        processIntent(JsBridgeWebViewIntent.NavigationCommandConsumed)
    }
    AndroidView(
        factory = {
            jsBridgeHandler.attach()
            @SuppressWarnings("JavascriptInterface")
            webView.addJavascriptInterface(jsBridgeHandler, JS_INTERFACE_NAME)
            webView.resyncJsBridgeInterface(context.readAssetsFile(WEB_VIEW_JS_FILE_NAME))
            webView
        },
        modifier = modifier.fillMaxSize(),
        onRelease = { releasedWebView ->
            jsBridgeHandler.detach()
            runCatching {
                releasedWebView.removeJavascriptInterface(JS_INTERFACE_NAME)
            }
        },
    )
}

@Composable
private fun rememberPermissionLauncher(
    permissionCallback: PermissionRequest?,
    resource: String,
): ActivityResultLauncher<String> {
    return rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionCallback?.grant(arrayOf(resource))
        } else {
            permissionCallback?.deny()
        }
    }
}

@Composable
private fun rememberFileUploadLauncher(
    filePathCallback: ValueCallback<Array<Uri>>?,
): ActivityResultLauncher<Intent> {
    return rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val results = result.data?.let { parseResult(result.resultCode, it) }
            filePathCallback?.onReceiveValue(results)
        } else {
            filePathCallback?.onReceiveValue(null)
        }
    }
}

private fun WebView.notifyNavigationStateChanged(processIntent: (JsBridgeWebViewIntent) -> Unit) {
    processIntent(
        JsBridgeWebViewIntent.OnWebViewNavigationStateChanged(
            canGoBack = canGoBack(),
            canGoForward = canGoForward(),
        ),
    )
}

@Suppress("SetJavaScriptEnabled")
private fun WebView.setupClients(
    context: Context,
    jsBridgeHandler: JsBridgeHandler,
    processIntent: (JsBridgeWebViewIntent) -> Unit,
    shouldOverrideUrlLoading: (Uri) -> Boolean,
    onPermissionNeeded: (PermissionRequest, String) -> Unit,
    onFileUpload: (ValueCallback<Array<Uri>>, Intent) -> Unit,
) {
    applySettings()
    webViewClient = BaseWebViewClient(object : WebViewEventCallback {
        override fun onWebViewStartLoading(url: String) {
            processIntent(JsBridgeWebViewIntent.OnWebViewStartLoading(url))
            context.readAssetsFile(WEB_VIEW_JS_FILE_NAME)?.let {
                safeEvaluateJavascript(it)
            }
        }

        override fun onWebViewFinishLoading(url: String) {
            processIntent(JsBridgeWebViewIntent.OnWebViewFinishLoading)
            notifyNavigationStateChanged(processIntent)
        }

        override fun onWebViewHistoryChanged(url: String, title: String?) {
            title?.takeIf { it.isNotBlank() }?.let {
                processIntent(JsBridgeWebViewIntent.OnWebViewTitleReceived(it))
            }
            notifyNavigationStateChanged(processIntent)
        }

        override fun shouldOverrideUrlLoading(url: Uri): Boolean = shouldOverrideUrlLoading(url)

        override fun onReceivedHttpAuthRequest(
            handler: HttpAuthHandler,
            host: String,
            realm: String
        ) = Unit

        override fun onWebViewLoadFailed(url: String) {
            processIntent(JsBridgeWebViewIntent.OnWebViewLoadFailed(url))
        }

        override fun onWebViewPageCommitVisible(url: String) {
            processIntent(JsBridgeWebViewIntent.OnWebViewPageCommitVisible(url))
        }
    })
    webChromeClient = BaseWebChromeClient(
        permissionCallback = { permissionRequest ->
            permissionRequest.resources.forEach { permission ->
                if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                    permissionRequest.grant(permissionRequest.resources)
                } else {
                    onPermissionNeeded(permissionRequest, permission)
                }
            }
        },
        fileUploadCallback = { valueCallback, fileChooserParams ->
            if (valueCallback == null || fileChooserParams == null) {
                return@BaseWebChromeClient false
            }
            onFileUpload(valueCallback, fileChooserParams.createIntent())
            return@BaseWebChromeClient true
        },
        progressCallback = { progress ->
            processIntent(JsBridgeWebViewIntent.OnWebViewLoadingProgress(progress))
        },
        titleCallback = { title ->
            processIntent(JsBridgeWebViewIntent.OnWebViewTitleReceived(title))
        },
    )
    jsBridgeHandler.notifyHandlerAttached {
        processIntent(JsBridgeWebViewIntent.OnJsBridgeHandlerCreated(it))
    }
    processIntent(JsBridgeWebViewIntent.OnWebViewReady)
}
