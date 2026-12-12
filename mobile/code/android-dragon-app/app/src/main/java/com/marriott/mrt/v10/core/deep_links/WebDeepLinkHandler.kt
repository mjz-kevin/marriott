package com.marriott.mrt.v10.core.deep_links

import android.net.Uri
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.getQueryParameterIgnoreCase
import javax.inject.Inject

class WebDeepLinkHandler @Inject constructor() : DeepLinkHandler {

    override fun resolve(uri: Uri, fid: String): AppRoute {
        // fid reserved for future fid-specific web handling
        val url = uri.getQueryParameterIgnoreCase(Param.URL).orEmpty()
        if (url.isBlank() || !DeepLinkUtils.isHttpLink(url)) {
            return AppRoute.Unhandled
        }
        return AppRoute.OpenWeb(
            url = url,
            title = uri.getQueryParameterIgnoreCase(Param.TITLE).orEmpty(),
        )
    }
}
