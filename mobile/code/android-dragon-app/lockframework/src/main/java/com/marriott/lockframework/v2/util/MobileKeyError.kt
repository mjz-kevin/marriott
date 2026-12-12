package com.marriott.lockframework.v2.util

import com.marriott.lockframework.v2.model.LockInfo

/**
 * Holds an error coming from Mobile Key
 *
 * @param mobileKeyException - normalized exception shared by all vendors
 * @param lockInfo - the information on the lock being interacted
 * @param vendorCode - the vendor specific error code
 * @param vendorMessage - the vendor specific error message
 * @param frameworkMessage - the framework error message
 */
data class MobileKeyError(
        val mobileKeyException: MobileKeyException,
        val lockInfo: LockInfo? = null,
        val vendorCode: Int? = null,
        val vendorMessage: String? = null,
        val frameworkMessage: String? = null
) {
    fun errorMessage(): String = "${mobileKeyException.message} Vendor: $vendorMessage Framework: $frameworkMessage"
    fun errorCode(): String = "Code: ${mobileKeyException.code} Vendor Code: $vendorCode"
}
