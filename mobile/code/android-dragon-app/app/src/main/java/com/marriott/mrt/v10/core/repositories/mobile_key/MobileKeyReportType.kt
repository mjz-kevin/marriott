package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType

sealed class MobileKeyReportType(
        val mobileKeyVendor: MobileKeyVendor,
        val confirmationNumber: String,
        val startDate: String,
        val endDate: String,
        val propertyCode: String,
        val sharedKeyToken: String? = null,
        val error: MobileKeyError? = null,
        val transactionDateTime: String
) {

    class Used(
            mobileKeyVendor: MobileKeyVendor,
            error: MobileKeyError? = null,
            confirmationNumber: String,
            startDate: String,
            endDate: String,
            propertyCode: String,
            sharedKeyToken: String? = null,
            transactionDateTime: String,
            val lockInfo: LockInfo? = null,
    ) : MobileKeyReportType(
            mobileKeyVendor = mobileKeyVendor,
            error = error,
            confirmationNumber = confirmationNumber,
            startDate = startDate,
            endDate = endDate,
            propertyCode = propertyCode,
            sharedKeyToken = sharedKeyToken,
            transactionDateTime = transactionDateTime
    )

    class Download(
            mobileKeyVendor: MobileKeyVendor,
            error: MobileKeyError? = null,
            confirmationNumber: String,
            startDate: String,
            endDate: String,
            propertyCode: String,
            sharedKeyToken: String? = null,
            transactionDateTime: String
    ) : MobileKeyReportType(
            mobileKeyVendor = mobileKeyVendor,
            error = error,
            confirmationNumber = confirmationNumber,
            startDate = startDate,
            endDate = endDate,
            propertyCode = propertyCode,
            sharedKeyToken = sharedKeyToken,
            transactionDateTime = transactionDateTime
    )

    class Registration(
            mobileKeyVendor: MobileKeyVendor,
            error: MobileKeyError? = null,
            confirmationNumber: String,
            startDate: String,
            endDate: String,
            propertyCode: String,
            sharedKeyToken: String? = null,
            transactionDateTime: String,
            val registrationType: MobileKeyRegistrationType
    ) : MobileKeyReportType(
            mobileKeyVendor = mobileKeyVendor,
            error = error,
            confirmationNumber = confirmationNumber,
            startDate = startDate,
            endDate = endDate,
            propertyCode = propertyCode,
            sharedKeyToken = sharedKeyToken,
            transactionDateTime = transactionDateTime
    )
}

val MobileKeyReportType.transactionType: String
    get() = when (this) {
        is MobileKeyReportType.Used -> {
            "MKUsed"
        }

        is MobileKeyReportType.Download -> {
            "MKDownload"
        }

        is MobileKeyReportType.Registration -> {
            "MKRegistration"
        }
    }
