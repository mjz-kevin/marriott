package com.marriott.mrt.v10.features.web.base.view_model

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.webkit.HttpAuthHandler
import android.webkit.SslErrorHandler
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.marriott.mrt.core.config.AppConfig
import java.net.HttpURLConnection

/**
 * This class intercepts the web view page calls and passes through the events to caller using [callback]
 */
internal open class BaseWebViewClient(val callback: WebViewEventCallback) : WebViewClient() {

    /**
     * Method is called when page begins loading into the [WebView]
     */
    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        url?.let {
            callback.onWebViewStartLoading(it)
        }
    }

    override fun onPageCommitVisible(view: WebView?, url: String?) {
        super.onPageCommitVisible(view, url)
        url?.let { callback.onWebViewPageCommitVisible(it) }
    }

    /**
     * Method is called when page loading is finished
     */
    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        url?.let {
            callback.onWebViewFinishLoading(it)
        }
    }

    /**
     * Method is called when any HTTP authentication is required for any web page.
     */
    override fun onReceivedHttpAuthRequest(
            view: WebView,
            handler: HttpAuthHandler,
            host: String,
            realm: String
    ) {
        callback.onReceivedHttpAuthRequest(handler, host, realm)
    }

    override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
        super.doUpdateVisitedHistory(view, url, isReload)
        val historyTitle = view?.copyBackForwardList()?.currentItem?.title
        callback.onWebViewHistoryChanged(url.orEmpty(), historyTitle)
    }

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean {
        val url: String = request.url.toString()
        return view?.let {
            when {
                url.endsWith(".pdf", true) -> {
                    // intercept pdf links so we can attempt to display them
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setDataAndType(Uri.parse(url), "application/pdf")
                    if (intent.resolveActivity(it.context.packageManager) != null) {
                        it.context.startActivity(intent)
                    }
                    true
                }

                url.startsWith("tel", true) -> {
                    val intent = Intent(Intent.ACTION_DIAL)
                    intent.data = Uri.parse(url)
                    if (intent.resolveActivity(it.context.packageManager) != null) {
                        it.context.startActivity(intent)
                    }
                    true
                }

                url.startsWith("sms", true) -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    if (intent.resolveActivity(it.context.packageManager) != null) {
                        it.context.startActivity(intent)
                    }
                    true
                }

                else -> callback.shouldOverrideUrlLoading(request.url)
            }
        } ?: false
    }

    /**
     * Method is called when SSL authentication is failed for any web page. In lower environment,
     * we trust all certificates
     */
    override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
        if (AppConfig.TRUST_ALL_SSL_CERTS) {
            handler?.proceed()
        } else {
            super.onReceivedSslError(view, handler, error)
        }
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: android.webkit.WebResourceError?,
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
            request.url?.toString()?.let { callback.onWebViewLoadFailed(it) }
        }
    }

    override fun onReceivedHttpError(
        view: WebView?,
        request: WebResourceRequest?,
        errorResponse: WebResourceResponse?,
    ) {
        super.onReceivedHttpError(view, request, errorResponse)
        if (request?.isForMainFrame == true &&
            (errorResponse?.statusCode ?: 0) >= HttpURLConnection.HTTP_BAD_REQUEST
        ) {
            request.url?.toString()?.let(callback::onWebViewLoadFailed)
        }
    }
}
