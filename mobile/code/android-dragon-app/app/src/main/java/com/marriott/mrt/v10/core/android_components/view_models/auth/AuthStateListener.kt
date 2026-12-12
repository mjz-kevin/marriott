package com.marriott.mrt.v10.core.android_components.view_models.auth

interface AuthStateListener {
    fun onAuthStateUpdated(isSignedIn: Boolean) = Unit
}
