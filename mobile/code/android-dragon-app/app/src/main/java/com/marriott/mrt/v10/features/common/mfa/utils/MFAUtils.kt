package com.marriott.mrt.v10.features.common.mfa.utils

import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MFAUtils @Inject constructor() {

    private val phoneMaskingPattern = "(•••) •••-"

    private val mfaEventChannel = Channel<HRTMFAEvent>(1)

    /**
     * Calling screens can observe status of two factor verification
     */
    val mfaEvent: Flow<HRTMFAEvent>
        get() = mfaEventChannel.receiveAsFlow()

    /**
     * Function used by two factor screen to send event to calling screens
     */
    fun sendMFAEvent(event: HRTMFAEvent) {
        mfaEventChannel.trySend(event)
    }

    /**
     * User phone number will not be shown completely, below function
     * returns the phone number after masking it
     *
     * @param userInfoModel
     * @return masked phone number and last four digit of mobile number
     */
    fun getMaskedPhoneNumber(userInfoModel: UserInfoModel?): List<Pair<String, String?>>? =
            userInfoModel?.phones?.filter { it.phoneNumber.isNotEmpty() }?.map {
                val phoneDetails = it.phoneTypeDescription
                val phoneNumber = it.phoneNumber
                val lastFourDigits = getPhoneNumberSubstring(phoneNumber)
                val maskedPhoneNumber = maskPhoneDetails(lastFourDigits, phoneDetails)

                Pair(maskedPhoneNumber.toString(), lastFourDigits)
            }

    fun maskPhoneDetails(lastFourDigits: String?, phoneDetails: String) =
        StringBuilder().apply {
            append(phoneMaskingPattern)
            append(lastFourDigits)
            append(" ")
            if (phoneDetails.isNotEmpty()) {
                append("(")
                append(phoneDetails)
                append(")")
            }
        }

    fun getPhoneNumberSubstring(
            phoneNumber: String
    ) = phoneNumber.substring(
                phoneNumber.length - IntegerConstants.INDEX_FOUR,
                phoneNumber.length - IntegerConstants.INDEX_ZERO
        )

}

sealed class HRTMFAEvent {
    data object HRTMFASuccess : HRTMFAEvent()
    data object HRTMFAFailure : HRTMFAEvent()
}
