package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRefreshUtils @Inject constructor() {

    private val profileRefreshEventChannel = Channel<ProfileRefreshEvent>(1)

    /**
     * Calling screens can observe status of profile refresh
     */
    val profileRefreshEvent: Flow<ProfileRefreshEvent>
        get() = profileRefreshEventChannel.receiveAsFlow()

    /**
     * Function used by profile refresh flow to send event to calling screens
     */
    fun sendProfileRefreshEvent(event: ProfileRefreshEvent) {
        profileRefreshEventChannel.trySend(event)
    }
}

sealed class ProfileRefreshEvent {
    data object ProfileRefreshSuccess : ProfileRefreshEvent()
    data object MFASuccess : ProfileRefreshEvent()
    data object ShowProfileRefreshNudge : ProfileRefreshEvent()
    data object CloseNudge : ProfileRefreshEvent()
}
