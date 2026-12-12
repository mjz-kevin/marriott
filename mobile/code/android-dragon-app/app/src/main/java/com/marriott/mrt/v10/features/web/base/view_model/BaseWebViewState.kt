package com.marriott.mrt.v10.features.web.base.view_model

data class BaseWebViewState(
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val title: String = "",
    val loadingProgress: Int = 0,
    val showLoadingProgress: Boolean = false,
    val showGeneralError: Boolean = false,
    val reloadKey: Int = 0,
)
