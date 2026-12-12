package com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import java.text.DecimalFormat
import javax.inject.Inject

/**
 * Util class used to determine whether or not to display mandatory fees.
 * These fees are required to be displayed for US destinations.
 */
class MandatoryFeesUtils @Inject constructor(
        private val featureFlagRepository: FeatureFlagRepository,
        private val contentResolver: MRTContentResolver
) {

    companion object {
        const val RESORT_FEE_DESCRIPTION_TYPE = "resortFeeDescription"
        const val DESTINATION_FEE_DESCRIPTION_TYPE = "destinationFeeDescription"
        const val SURCHARGE_ORDINANCE_FEE_DESCRIPTION_TYPE = "surchargeOrdinanceCostDescription"
    }

    /**
     * Used to format the Mandatory Fee cost.
     */
    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    /**
     * Returns whether or not the display mandatory fees feature is enabled.
     * Mandatory Fees for all English FF enabled OR Mandatory Fees for US-English ONLY enabled
     *
     * LEGAL REQUIREMENT:
     * Mandatory Fees must be displayed on SearchResults + RLM for cash rates when
     * (1) English locale
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees FF is ON
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    suspend fun isMandatoryFeesEnabled(): Boolean = LocaleUtils.isEnglishLocale() && (
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MANDATORY_FEES) ||
                    (
                            featureFlagRepository.isFlagEnabled(
                                    FeatureFlagEntry.MANDATORY_FEES_US_ONLY
                            ) && LocaleUtils.isUSLocale()
                            )
            )

    /**
     * Get mandatory fee string to display if available
     *
     * LEGAL REQUIREMENT:
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    fun getMandatoryFeeString(
            propertyInfoModel: PropertyInfoModel,
            bookingModel: BookingModel,
            mandatoryFeeAmount: RatePrice,
    ): String? {
        val isResortFilterSet =
                bookingModel.search.filters?.amenities?.find { amenity -> amenity == Amenity.RESORT_FEE } != null
        val formattedRate = decimalFormatter.format(mandatoryFeeAmount.originValue)
        val currency = mandatoryFeeAmount.originCurrency

        return getMandatoryFeeType(
                mandatoryFeeAmount = mandatoryFeeAmount.originValue,
                hasDestinationFee = propertyInfoModel.hasDestinationFee(),
                hasResortFee = propertyInfoModel.hasResortFee(),
                isResortFilterSet = isResortFilterSet,
        )?.let { feeType ->
            val feeTypeString = contentResolver.getString(feeType.resId)
            contentResolver.getString(
                    R.string.MANDATORY_FEE_INCLUDE,
                    formattedRate,
                    currency,
                    feeTypeString
            )
        }
    }

    /**
     * Get mandatory fee type
     *
     * @param mandatoryFeeAmount - amount of the mandatory fee at the hotel
     * @param isResortFilterSet - if the user has set the resort filter on the filters screen
     * @return nullable [MandatoryFeeType]
     *
     *  LEGAL REQUIREMENT:
     * * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    fun getMandatoryFeeType(
            mandatoryFeeAmount: Double?,
            hasDestinationFee: Boolean,
            hasResortFee: Boolean,
            isResortFilterSet: Boolean
    ): MandatoryFeeType? {
        val bothFeesPresent: Boolean = hasDestinationFee && hasResortFee
        val feePresent = mandatoryFeeAmount.getOrDefault() > 0
        return when {
            feePresent && bothFeesPresent && isResortFilterSet -> MandatoryFeeType.RESORT_FEE
            feePresent && bothFeesPresent && !isResortFilterSet -> MandatoryFeeType.DESTINATION_FEE
            feePresent && hasDestinationFee && !hasResortFee -> MandatoryFeeType.DESTINATION_FEE
            feePresent && hasResortFee && !hasDestinationFee -> MandatoryFeeType.RESORT_FEE
            feePresent && !hasResortFee && !hasDestinationFee -> MandatoryFeeType.FEE
            else -> null
        }
    }
}

/**
 * Enum used to determine which type of string copy to
 * display on each lar item if a mandatory fee is
 * present
 *
 * @param resId - string to display to user
 *
 * LEGAL REQUIREMENT:
 * * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
 */
enum class MandatoryFeeType(@StringRes val resId: Int) {
    RESORT_FEE(R.string.MANDATORY_FEE_RESORT_FEE),
    DESTINATION_FEE(R.string.MANDATORY_FEE_DESTINATION_FEE),
    FEE(R.string.MANDATORY_FEE_GENERIC_FEE) // fallback
}
