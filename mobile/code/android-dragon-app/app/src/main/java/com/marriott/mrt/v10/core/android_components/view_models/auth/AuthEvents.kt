package com.marriott.mrt.v10.core.android_components.view_models.auth

import com.marriott.mrt.v10.core.persistence.models.hrt.HrtRequiredModel

sealed class AuthEvents {
    data object SignInDialogRequiredEvent : AuthEvents()
    data object SignedOutEvent : AuthEvents()
    data class ElevatedTokenRequiredEvent(val hrtRequiredModel: HrtRequiredModel?) : AuthEvents()
    data class LoadingIndicatorEvent(val isVisible: Boolean) : AuthEvents()
}
