package com.marriott.mrt.v10.core.deep_links

import android.net.Uri
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.getQueryParameterIgnoreCase
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isNewDeepLinkFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepLinkDispatcher @Inject constructor(
    private val webDeepLinkHandler: WebDeepLinkHandler,
    private val nativeDeepLinkHandler: NativeDeepLinkHandler,
) {

    fun dispatch(uri: Uri?): AppRoute {
        if (uri == null || !uri.isNewDeepLinkFlow()) {
            return AppRoute.Unhandled
        }
        return when (val fid = uri.getQueryParameterIgnoreCase(Param.FUNCTION_ID)?.lowercase()) {
            null -> AppRoute.Unhandled
            Screen.WEB.lowercase() -> webDeepLinkHandler.resolve(uri, fid)
            else -> nativeDeepLinkHandler.resolve(uri, fid)
        }
    }
}
