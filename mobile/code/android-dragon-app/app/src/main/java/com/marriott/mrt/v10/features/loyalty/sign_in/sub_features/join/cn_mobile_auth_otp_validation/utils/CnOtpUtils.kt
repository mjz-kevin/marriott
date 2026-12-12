package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CnOtpUtils @Inject constructor() {

    private val cnOtpEventChannel = Channel<CnOtpEvent>(1)

    /**
     * Calling screens can observe status of two factor verification
     */
    val cnOtpEvent: Flow<CnOtpEvent>
        get() = cnOtpEventChannel.receiveAsFlow()

    /**
     * Function used by two factor screen to send event to calling screens
     */
    fun sendCnOtpEvent(event: CnOtpEvent) {
        cnOtpEventChannel.trySend(event)
    }
}

sealed class CnOtpEvent {
    data class NotifyToEnrollCustomer(val otpCode: String, val transactionId: String) : CnOtpEvent()
    data class RequestFailure(val errorMsg: String?) : CnOtpEvent()
}
