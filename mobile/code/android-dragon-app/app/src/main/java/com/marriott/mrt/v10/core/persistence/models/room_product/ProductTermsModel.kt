package com.marriott.mrt.v10.core.persistence.models.room_product

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.DATE_REGEX
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl.Companion.API_DATE_FORMAT
import java.text.SimpleDateFormat

/**
 * Holds onto Terms & Conditions data for a specific Room Product.
 * Used on Rate List & Rate Details screens (for cancellation policy),
 * as well as Review Reservation for T&C and consents sections.
 *
 *
 * From products.terms-and-conditions or HotelRoomTermsAndConditions:
 * @param mustAccept - TODO: APP-30026 - investigate HOW this should be used to match iOS logic, if not then remove it
 * @param verificationRequired - whether or not proof of verification (for a special rate) would be required upon check-in
 * @param productRules - terms & conditions on Rate Details, may indicate required consents
 * @param productReward - has additional info around cancellation policy
 * @param freeCancellationUntil - datestring that corresponds to the date the user must cancel by
 *                          in order to NOT receive a cancellation fee. NULL for eAPI
 *                          (and instead pulled from the Product Rules) ex. "2024-12-05T23:59:00Z"
 */
@Entity
data class ProductTermsModel(
        @PrimaryKey val productId: String,
        val mustAccept: Boolean,
        val verificationRequired: Boolean,
        val productRules: List<ProductTermRules>,
        val productReward: ProductReward?,
        val freeCancellationUntil: String?
) : BaseModel(currentModelVersion = 1) {

    companion object {
        /**
         * These product T&C constants are for non-DTT implementations.
         */
        const val TERMS_AND_CONDITIONS_CODE_CF = "CF" // cancellation fee
        const val TERMS_AND_CONDITIONS_CODE_CP = "CP" // dateString freeCancellationUntil
        const val TERMS_AND_CONDITIONS_CODE_DE = "DE" // Germany
        const val TERMS_AND_CONDITIONS_CODE_RF = "RF" // Rate Facts
        const val TERMS_AND_CONDITIONS_CODE_VZ = "VZ" // Venezuela

        /**
         * These product T&C constants are for DTT implementations only.
         */
        const val TERMS_AND_CONDITIONS_CODE_CPC = "CPC" // New Cancellation Policy - DTT Only
    }

    /**
     * Returns the datestring that corresponds to the date the user must cancel by
     * in order to NOT receive a cancellation fee.
     * ex. "2024-12-05T23:59:00Z"
     */
    fun getNoFeeCancellationByDate(): String? = freeCancellationUntil
            ?: productRules.find { it.ruleId == TERMS_AND_CONDITIONS_CODE_CP }?.dateTime

    /**
     * Function to build the cancellation Policy String by taking in the Product Terms and the DateFormatter to use.
     */
    fun buildCancellationPolicy(dateFormatter: SimpleDateFormat): String? {
        val cancellationPolicyMap = emptyMap<String, String>().toMutableMap()
        productRules.forEach {
            if (it.ruleId == TERMS_AND_CONDITIONS_CODE_CP ||
                it.ruleId == TERMS_AND_CONDITIONS_CODE_CF ||
                it.ruleId == TERMS_AND_CONDITIONS_CODE_CPC
            ) {
                cancellationPolicyMap[it.ruleId] = it.ruleDescriptions.joinToString(separator = " ")
            }
        }

        var cancellationPolicyDescription = ""
        productReward?.let {
            if (it.isApplied) {
                cancellationPolicyDescription += it.description.joinToString(
                        separator = " ", postfix = " "
                )
            }
        }

        val previousPattern: String = dateFormatter.toPattern()

        /**
         * For ACRS properties, if CPC Cancellation Policy rule exists,
         * use CPC  description instead of CP and CF
         */
        val cpcPolicy = cancellationPolicyMap[TERMS_AND_CONDITIONS_CODE_CPC]

        if (cpcPolicy != null) {
            cancellationPolicyDescription = cpcPolicy
        } else {
            cancellationPolicyMap[TERMS_AND_CONDITIONS_CODE_CP]?.let {
                DateUtils.searchAndFormatDateTime(
                        content = it,
                        simpleDateFormat = dateFormatter,
                        regex = DATE_REGEX,
                        sourceFormat = API_DATE_FORMAT,
                        targetFormat = previousPattern
                )
            }
            ?.takeIf { it.isNotEmpty() }
            ?.let { cancellationPolicyDescription += "$it " }

            cancellationPolicyMap[TERMS_AND_CONDITIONS_CODE_CF]?.let {
                cancellationPolicyDescription += it
            }
        }

        return cancellationPolicyDescription.orNull()
    }
}

/**
 * @param mustAccept - when TRUE (and other criteria met), may show a required consent on ReviewRes
 *                      for eAPI this sometimes comes back in the rules (ex. Venezuela hotels)
 *                      for DTT this always comes back in the parent T&C object
 * @param ruleDescriptions - joined for multiple line descriptions
 */
data class ProductTermRules(
        val ruleId: String,
        val ruleTitle: String,
        val ruleDescriptions: List<String>,
        val nonRefundable: Boolean,
        val mustAccept: Boolean,
        val dateTime: String? = null
)

/**
 * When [isApplied] is TRUE, then the [description] is appended to the cancellation policy
 * displayed on Rate Details, Review Reservation, and Reservation Details.
 */
data class ProductReward(
        val isApplied: Boolean,
        val description: List<String>
)
