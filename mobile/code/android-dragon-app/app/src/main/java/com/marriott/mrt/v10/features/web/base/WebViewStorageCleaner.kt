package com.marriott.mrt.v10.features.web.base

import android.webkit.CookieManager
import android.webkit.WebStorage
import javax.inject.Inject
import javax.inject.Singleton

interface WebViewStorageCleaner {
    fun clearAll()
}

@Singleton
class DefaultWebViewStorageCleaner @Inject constructor() : WebViewStorageCleaner {
    override fun clearAll() {
        CookieManager.getInstance().apply {
            removeAllCookies(null)
            flush()
        }
        WebStorage.getInstance().deleteAllData()
    }
}
