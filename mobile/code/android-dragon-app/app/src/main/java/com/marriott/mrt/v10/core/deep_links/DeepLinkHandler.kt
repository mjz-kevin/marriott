package com.marriott.mrt.v10.core.deep_links

import android.net.Uri

interface DeepLinkHandler {
    fun resolve(uri: Uri, fid: String): AppRoute
}
