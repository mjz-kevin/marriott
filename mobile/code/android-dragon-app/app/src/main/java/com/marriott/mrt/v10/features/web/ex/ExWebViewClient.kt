package com.marriott.mrt.v10.features.web.ex

import android.graphics.Bitmap
import android.net.http.SslError
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.marriott.mrt.core.config.AppConfig

interface ExWebViewCallbacks {
    fun onPageFinished(url: String?)
    fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?)
    fun onReceivedHttpError(
        view: WebView?,
        request: WebResourceRequest?,
        errorResponse: WebResourceResponse?,
    )

    fun onReceivedSslError(view: WebView?, error: SslError?)
}

class ExWebViewClient(
    private val callbacks: ExWebViewCallbacks? = null,
) : WebViewClient() {
    private var mainFrameUrl: String? = null

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        mainFrameUrl = url
        super.onPageStarted(view, url, favicon)
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        callbacks?.onPageFinished(url)
    }

    override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
        super.onReceivedError(view, request, error)
        callbacks?.onReceivedError(view, request, error)
    }

    override fun onReceivedHttpError(
        view: WebView?,
        request: WebResourceRequest?,
        errorResponse: WebResourceResponse?,
    ) {
        super.onReceivedHttpError(view, request, errorResponse)
        callbacks?.onReceivedHttpError(view, request, errorResponse)
    }

    override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
        if (AppConfig.TRUST_ALL_SSL_CERTS) {
            handler?.proceed()
        } else {
            handler?.cancel()
            if (isMainFrameSslError(error)) {
                callbacks?.onReceivedSslError(view, error)
            }
        }
    }

    /**
     * [onReceivedSslError] has no [WebResourceRequest.isForMainFrame]. Track the latest main-frame
     * URL from [onPageStarted] (main-frame only per WebView API) so redirects work correctly.
     */
    private fun isMainFrameSslError(error: SslError?): Boolean {
        val failedUrl = error?.url
        return when {
            failedUrl == null -> false
            mainFrameUrl == null -> true
            else -> failedUrl == mainFrameUrl
        }
    }
}
