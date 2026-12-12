package com.marriott.mrt.v10.features.web.base.view_model

import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner

sealed class BaseWebViewEvents {
    data object Close : BaseWebViewEvents()
    data class ApplyLoadingAnimation(
        val isVisible: Boolean,
        val programPartner: SeamlessAuthPartner?
    ) : BaseWebViewEvents()
    data class RetryWebLoad(
        val url: String,
        val headers: Map<String, String>,
    ) : BaseWebViewEvents()
}
