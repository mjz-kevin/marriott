package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common

import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.MHR_MOBILE_KEY_USER_TYPE
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.PRODUCTS
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.PRIMARY_GUEST
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.SHARED_KEY_GUEST
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants
import com.marriott.mrt.v10.features.trips.sub_features.check_in.analytics.CheckInAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import java.util.Calendar
import javax.inject.Inject

sealed interface MobileKeyAnalyticsEvent {
    //Unlock
    object DoorUnlockInitiated : MobileKeyAnalyticsEvent
    object DoorUnlockSuccess : MobileKeyAnalyticsEvent
    object DoorUnlockTimeout : MobileKeyAnalyticsEvent

    //Download
    object KeyDownloadInitiated : MobileKeyAnalyticsEvent
    object KeyDownloadSuccess : MobileKeyAnalyticsEvent

    //MPG Registration
    object RegistrationInitiated : MobileKeyAnalyticsEvent
    object RegistrationSuccess : MobileKeyAnalyticsEvent
    object RegistrationRetryInitiated : MobileKeyAnalyticsEvent
    object RegistrationRetrySuccess : MobileKeyAnalyticsEvent
    object RegistrationSkipped : MobileKeyAnalyticsEvent

    //Errors
    data class DoorUnlockFailure(val error: String) : MobileKeyErrorAnalytics(error)
    data class KeyDownloadFailure(val error: String) : MobileKeyErrorAnalytics(error)
    data class RegistrationFailure(val error: String) : MobileKeyErrorAnalytics(error)
    data class RegistrationRetryFailure(val error: String) : MobileKeyErrorAnalytics(error)
}

sealed interface MobileKeyModalEvent {
    object SecuritySettings : MobileKeyModalEvent
    object BluetoothSettings : MobileKeyModalEvent
    object MobileKeyPermissions : MobileKeyModalEvent
    object MobileKeySecureYourAccount : MobileKeyModalEvent
}

sealed class MobileKeyErrorAnalytics(val errorMsg: String) : MobileKeyAnalyticsEvent

class MobileKeyCardAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics
) {
    /**
     * Mobile Key page views are handled manually due to tracking shared key and primary key users separately
     * Use pageName(isRecipientFlow: Boolean) function instead to get an accurate pageName
     */
    override fun pageName(): String = ""

    /**
     * Returns the appropriate page name based on whether this is the primary guest or SMK recipient flow.
     *
     * @param isRecipientFlow whether this is for the SMK recipient flow.
     */
    private fun pageName(isRecipientFlow: Boolean) = if (isRecipientFlow) {
        "Mobile Key|Shared Keys|"
    } else {
        "Trips Path|Mobile Key|"
    }

    companion object {
        private const val MOBILE_KEY_ACTION = "Mobile Key Interaction"
        private const val MK_PATH = "mobileKey"
        private const val SMK_TOKEN = "sharedmobilekey.inviteID"
        private const val SMK_INTERACTION_ACTION_NAME = "SMK Interaction"
    }

    fun trackMobileKeyAction(
            event: MobileKeyAnalyticsEvent,
            viewName: String?,
            propertyCode: String,
            vendorName: String,
            roomNumber: String,
            sharedKeyToken: String? = null,
            isAutoUnlockEnabled: Boolean = false
    ) {
        val isRecipientFlow = !sharedKeyToken.isNullOrBlank()
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = "${pageName(isRecipientFlow)}$viewName",
                        action = if (isRecipientFlow) SMK_INTERACTION_ACTION_NAME else MOBILE_KEY_ACTION
                ).apply {
                    val timeStamp = Calendar.getInstance().timeInMillis
                    contextData[PRODUCTS] = propertyCode
                    contextData["$MHR$MK_PATH.catchAll"] = "$vendorName;$timeStamp;${event.errorMsg()}"
                    contextData["${MHR}roomNumber"] = roomNumber

                    sharedKeyToken?.orNull()?.let {
                        contextData["$MHR$SMK_TOKEN"] = it
                    }

                    contextData[MHR_MOBILE_KEY_USER_TYPE] = if (isRecipientFlow) {
                        SHARED_KEY_GUEST
                    } else {
                        PRIMARY_GUEST
                    }

                    event.toAnalyticsKey(isRecipientFlow)?.let { key ->
                        contextData[key] = "1"
                    }

                    if (isAutoUnlockEnabled) {
                        contextData["autoUnlock"] = "1"
                    }
                }
        )

        recordEmbraceMomentsForMobileKeyRegistration(event, viewName.orEmpty())

        if (event == MobileKeyAnalyticsEvent.RegistrationInitiated) {
            logBranchEvent(BRANCH_STANDARD_EVENT.VIEW_ITEM)
        }
    }

    fun trackMobileKeyModal(event: MobileKeyModalEvent, viewName: String, isClicked: Boolean = false) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action("${pageName(false)}$viewName", MOBILE_KEY_ACTION).apply {
                    contextData["${MHR}mobile.pageName"] = viewName
                    contextData["${MHR}uri:$viewName:loc=Body:linkDescription"] = event.toAnalyticsKey()

                    //If true, set links click to 1, else the modal is only shown
                    if (isClicked) {
                        contextData["${MHR}linkClicks"] = "1"
                    } else {
                        contextData["${MHR}mboxMsgImpression"] = "1"
                    }
                }
        )
    }

    fun trackUnlockCancelled(isRecipientFlow: Boolean, isAutoUnlock: Boolean, viewName: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = "${pageName(isRecipientFlow)}$viewName",
                        action = if (isRecipientFlow) SMK_INTERACTION_ACTION_NAME else MOBILE_KEY_ACTION
                ).apply {
                    if (isAutoUnlock) {
                        contextData[MHR + "autoUnlock"] = "1"
                    }
                    uri("MK Unlock", "MK Unlock Cancel")
                }
        )
    }

    @Deprecated("Only to be used in the Legacy Mobile Key Unlock flow")
    fun trackUnlockInitiatedState(pageName: String, isOTAReservation: Boolean, agentId: String, creatorId: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName).apply {
                    if (isOTAReservation) {
                        contextData[MHR + "ota_flag"] = "Y"
                        contextData[MHR + "ota_res_details"] = "$agentId|$creatorId"
                    } else {
                        contextData[MHR + "ota_flag"] = "N"
                    }
                }
        )
    }

    private fun MobileKeyAnalyticsEvent.toAnalyticsKey(isRecipientFlow: Boolean?): String? {
        val suffix = when (this) {
            MobileKeyAnalyticsEvent.DoorUnlockInitiated -> null
            is MobileKeyAnalyticsEvent.DoorUnlockFailure -> "doorUnlockFailure"
            MobileKeyAnalyticsEvent.DoorUnlockSuccess -> "doorUnlockSuccess"
            MobileKeyAnalyticsEvent.DoorUnlockTimeout -> "doorunlockfailure.timeout"
            is MobileKeyAnalyticsEvent.KeyDownloadFailure -> {
                if (isRecipientFlow == true) {
                    "mhr.sharedmobilekey.recipientdownloaded"
                } else {
                    "downloadFailure"
                }
            }

            is MobileKeyAnalyticsEvent.KeyDownloadInitiated -> {
                if (isRecipientFlow == true) {
                    "mhr.sharedmobilekey.recipientdownloaded"
                } else {
                    "mobileKeyDownload"
                }
            }

            is MobileKeyAnalyticsEvent.KeyDownloadSuccess -> {
                if (isRecipientFlow == true) {
                    "mhr.sharedmobilekey.recipientdownloaded"
                } else {
                    "downloadSuccess"
                }
            }

            is MobileKeyAnalyticsEvent.RegistrationFailure -> "registrationFailure"
            MobileKeyAnalyticsEvent.RegistrationInitiated -> "registrationInitiated"
            is MobileKeyAnalyticsEvent.RegistrationRetryFailure -> "registrationRetryFailure"
            MobileKeyAnalyticsEvent.RegistrationRetryInitiated -> "registrationRetryInitiated"
            MobileKeyAnalyticsEvent.RegistrationRetrySuccess -> "registrationRetrySuccess"
            MobileKeyAnalyticsEvent.RegistrationSkipped -> "registrationSkip"
            MobileKeyAnalyticsEvent.RegistrationSuccess -> "registrationSuccess"
        }

        return suffix?.let {
            "$MHR$MK_PATH.$it"
        }
    }

    private fun MobileKeyModalEvent.toAnalyticsKey(): String = when (this) {
        MobileKeyModalEvent.MobileKeyPermissions -> "mk_permissions_go_to_settings"
        MobileKeyModalEvent.SecuritySettings -> "mk_security_go_to_settings"
        MobileKeyModalEvent.BluetoothSettings -> "mk_bluetooth_go_to_settings"
        MobileKeyModalEvent.MobileKeySecureYourAccount -> "mk_mfa_secure_your_account" //Placeholder, verify with Analytics Team
    }

    private fun MobileKeyAnalyticsEvent.errorMsg(): String = when (this) {
        is MobileKeyErrorAnalytics -> this.errorMsg
        else -> ""
    }

    /**
     * Record embrace moments for Mobile Key Registration for the given view.
     */
    private fun recordEmbraceMomentsForMobileKeyRegistration(
            mobileKeyAnalyticsEvent: MobileKeyAnalyticsEvent,
            viewName: String
    ) {
        val tag = when (viewName) {
            CheckInAnalytics.PAGE_NAME -> CrashReporterConstants.TRANSACTION_MOBILE_KEY_CHECK_IN_REGISTRATION
            GuestExperienceAnalytics.PAGE_NAME -> CrashReporterConstants.TRANSACTION_MOBILE_KEY_IN_STAY_REGISTRATION
            else -> CrashReporterConstants.TRANSACTION_MOBILE_KEY_UNKNOWN_VIEW_REGISTRATION
            //TODO: Add in Shared Key Analytics
        }

        when (mobileKeyAnalyticsEvent) {
            MobileKeyAnalyticsEvent.RegistrationInitiated, MobileKeyAnalyticsEvent.RegistrationRetryInitiated -> CrashReporter.startTransaction(
                    tag
            )

            MobileKeyAnalyticsEvent.RegistrationSuccess, MobileKeyAnalyticsEvent.RegistrationSkipped, MobileKeyAnalyticsEvent.RegistrationRetrySuccess -> CrashReporter.endTransaction(
                    tag
            )

            is MobileKeyAnalyticsEvent.RegistrationFailure, is MobileKeyAnalyticsEvent.RegistrationRetryFailure -> CrashReporter.failTransaction(
                    tag,
                    CrashReporterConstants.TRANSACTION_MOBILE_KEY_REGISTRATION_FAILED,
                    mapOf("RegistrationError" to mobileKeyAnalyticsEvent.errorMsg())
            )

            else -> {}
        }
    }
}
