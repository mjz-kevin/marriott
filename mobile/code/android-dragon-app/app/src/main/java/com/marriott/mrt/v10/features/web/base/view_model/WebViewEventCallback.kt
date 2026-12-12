package com.marriott.mrt.v10.features.web.base.view_model

import android.net.Uri
import android.webkit.HttpAuthHandler

internal interface WebViewEventCallback {

    fun onWebViewStartLoading(url: String)

    fun onWebViewFinishLoading(url: String)

    fun onWebViewHistoryChanged(url: String, title: String? = null)

    fun shouldOverrideUrlLoading(url: Uri): Boolean

    fun onWebViewLoadingProgress(progress: Int) {
        // no-op
    }

    fun onReceivedHttpAuthRequest(
            handler: HttpAuthHandler,
            host: String,
            realm: String
    )

    fun onWebViewLoadFailed(url: String) {
        // no-op
    }

    fun onWebViewPageCommitVisible(url: String) {
        // no-op
    }
}
