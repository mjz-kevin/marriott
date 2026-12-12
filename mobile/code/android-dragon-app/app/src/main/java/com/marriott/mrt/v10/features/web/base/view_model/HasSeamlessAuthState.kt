package com.marriott.mrt.v10.features.web.base.view_model

interface HasSeamlessAuthState {
    val url: String?
    val headers: Map<String, String>
    val title: String?
    val loadingProgress: Int
    val showLoadingProgress: Boolean
    val showGeneralError: Boolean
    val showPartnerLoadingAnimation: Boolean
    val partnerLoadingAnimationRes: Int?
}
