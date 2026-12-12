package com.marriott.mrt.v10.core.persistence.models.carts

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCartItemRedemptionDetails
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.util.DateUtils.toDate
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import java.util.Date

/**
 * Model for the Free Night Award
 */
@Parcelize
data class FreeNightAwardModel(
        @Deprecated("Remove when DTT Carts migration is complete")
        val matchType: CertificateMatchType?, // NOT currently used in non-Top Up FNA flow, could be used later?
        @Deprecated("Remove when DTT Carts migration is complete")
        val certificateKey: Int,
        val certificateNumber: Int,
        @Deprecated("Remove when DTT Carts migration is complete")
        val benefitKey: Int,
        private val _issueDate: Long,
        private val _expirationDate: Long,
        @Deprecated("Remove when DTT Carts migration is complete")
        val isCancellable: Boolean,
        val awardTypeCode: String,
        val awardTypeDescription: String,
        @Deprecated("Remove when DTT Carts migration is complete")
        val typeCode: String?,
        @Deprecated("Remove when DTT Carts migration is complete")
        val typeDescription: String?,
        val points: Int,
        val topOffPoints: Int? = null, // amount of additional points needed to apply award (if needed)
        val numberOfNights: Int,
) : Parcelable {

    @IgnoredOnParcel
    val issueDate = _issueDate.toDate()

    @IgnoredOnParcel
    val expirationDate = _expirationDate.toDate()

    fun toCertificate() = FreeNightAwardCertificate(awardTypeCode, certificateNumber)
}

/**
 * Utility helper function to convert from [CommerceCartItemRedemptionDetails.AwardDetail] to
 * [FreeNightAwardModel]. Used when parsing the responses from DTT GQL carts calls.
 */
fun AndroidCommerceCartItemRedemptionDetails.AwardDetail.toFreeNightAward(
        dateResolver: MRTDateResolver
): FreeNightAwardModel = FreeNightAwardModel(
        matchType = null,
        certificateKey = -1,
        certificateNumber = awardNumber?.toIntOrNull().getOrDefault(),
        benefitKey = -1,
        _issueDate = Date().time, // This is not getting used for carts and not returned by UXL
        _expirationDate = dateResolver.genericDateParse(expirationDate.toString())?.time
                ?: Date().time,
        isCancellable = false,
        awardTypeCode = awardTypeCode.getOrDefault(),
        awardTypeDescription = description.getOrDefault(),
        typeCode = null,
        typeDescription = null,
        points = awardPointsValue as? Int ?: 0,
        topOffPoints = topOff?.points as? Int,
        numberOfNights = numberOfNightsCovered.getOrDefault()
)

/**
 * Model for the Free Night Award certificate to be used in a request to redeem it
 */
data class FreeNightAwardCertificate(
        @SerializedName("awardCode")
        val awardCode: String,
        @SerializedName("certificateNumber")
        val certificateNumber: Int
)

enum class CertificateMatchType {
    OVERAGE, PARTIAL, EXACT;

    companion object {

        /**
         * Returns the enum instance of the certificate match type given the matchType.code
         * ex. overage-match -> OVERAGE
         * ex. partial-match -> PARTIAL
         * ex. exact-match -> EXACT
         */
        fun getValue(code: String): CertificateMatchType? = values().firstOrNull {
            code.lowercase().contains(it.name.lowercase())
        }
    }
}
