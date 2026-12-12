package com.marriott.mrt.v10.features.web.base.view

import android.net.Uri
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView

class BaseWebChromeClient(
    private val permissionCallback: ((PermissionRequest) -> Unit)? = null,
    private val fileUploadCallback: ((ValueCallback<Array<Uri>>?, FileChooserParams?) -> Boolean)? = null,
    private val progressCallback: ((Int) -> Unit)? = null,
    private val titleCallback: ((String) -> Unit)? = null,
) : WebChromeClient() {

    override fun onPermissionRequest(request: PermissionRequest?) {
        request?.let { permissionCallback?.invoke(it) }
    }

    override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: FileChooserParams?
    ): Boolean {
        return fileUploadCallback?.invoke(filePathCallback, fileChooserParams) ?: true
    }

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        super.onProgressChanged(view, newProgress)
        progressCallback?.invoke(newProgress)
    }

    override fun onReceivedTitle(view: WebView?, title: String?) {
        super.onReceivedTitle(view, title)
        title?.let { titleCallback?.invoke(it) }
    }
}
