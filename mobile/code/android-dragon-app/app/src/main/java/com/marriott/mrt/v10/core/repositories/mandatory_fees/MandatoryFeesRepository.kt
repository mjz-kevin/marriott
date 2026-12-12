package com.marriott.mrt.v10.core.repositories.mandatory_fees

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.mandatory_fees.MandatoryFeesModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DecimalFormat
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Util class used to determine whether or not to display mandatory fees.
 * These fees are required to be displayed for US destinations.
 */
@Singleton
class MandatoryFeesRepository @Inject constructor(
    private val mandatoryFeesBuilder: MandatoryFeesBuilder,
    private val featureFlagRepository: FeatureFlagRepository,
    private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao,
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
     * Retrieves mandatory fee information from the mandatory fees json file
     */
    suspend fun getMandatoryFeeInfo(): List<MandatoryFeesModel>? =
        withContext(Dispatchers.IO) {
            mandatoryFeesBuilder.mandatoryFeeParser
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
        featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MANDATORY_FEES_US_ONLY) &&
            LocaleUtils.isUSLocale()
        )

    /**
     * Get mandatory fee string to display if available
     *
     * @param propertyInfoModel - property information for this mandatory fee
     * @param bookingModel - user's current booking model
     * @param mandatoryFeeAmount - the RatePrice of the mandatory fee
     * @param isRedemption - optional parameter to change fee format to using a '+' instead of a checkmark
     *
     * LEGAL REQUIREMENT:
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    suspend fun getMandatoryFeeString(
        bookingModel: BookingModel,
        propertyId: String,
        hasDestinationFee: Boolean,
        hasResortFee: Boolean,
        mandatoryFeeAmount: RatePrice,
        isRedemption: Boolean = false,
        includePrice: Boolean = true
    ): String? {
        if (mandatoryFeeAmount.originValue <= 0) return null

        val isResortFilterSet =
            bookingModel.search.filters?.amenities?.find { amenity -> amenity == Amenity.RESORT_FEE } != null
        val formattedRate = decimalFormatter.format(mandatoryFeeAmount.originValue)
        val currency = mandatoryFeeAmount.originCurrency
        val isMandatoryFeesJsonOn =
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MANDATORY_FEES_BITMASKING)

        return if (isMandatoryFeesJsonOn) {
            val preloadModel = dbRunOrNull {
                preLoadPropertyInfoDao.getPreLoadPropertyInfo(propertyId)
            }
            val flag = preloadModel?.mandatoryFeeFlags.getOrDefault(0)

            getMandatoryFeeStringFromJson(flag)
        } else {
            getMandatoryFeeType(
                mandatoryFeeAmount = mandatoryFeeAmount.originValue,
                hasDestinationFee = hasDestinationFee,
                hasResortFee = hasResortFee,
                isResortFilterSet = isResortFilterSet,
            )?.let { feeType ->
                contentResolver.getString(feeType.resId)
            }
        }?.let { feeTypeString ->
            if (isRedemption) {
                contentResolver.getString(
                    R.string.MANDATORY_FEE_PLUS,
                    formattedRate,
                    currency,
                    feeTypeString
                )
            } else if (!includePrice) {
                contentResolver.getString(
                    R.string.MANDATORY_FEE_INCLUDES_DAILY,
                    feeTypeString
                )
            } else {
                contentResolver.getString(
                    R.string.MANDATORY_FEE_INCLUDE,
                    formattedRate,
                    currency,
                    feeTypeString
                )
            }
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
    @Deprecated("APP-53340: Remove when fully switched over to mandatory fee json")
    fun getMandatoryFeeType(
        mandatoryFeeAmount: Double?,
        hasDestinationFee: Boolean,
        hasResortFee: Boolean,
        isResortFilterSet: Boolean
    ): MandatoryFeeType? {
        val bothFeesPresent: Boolean = hasDestinationFee && hasResortFee
        val feePresent = mandatoryFeeAmount.getOrDefault() > 0
        return when {
            !feePresent -> null
            bothFeesPresent && isResortFilterSet -> MandatoryFeeType.RESORT_FEE
            bothFeesPresent && !isResortFilterSet -> MandatoryFeeType.DESTINATION_FEE
            hasDestinationFee -> MandatoryFeeType.DESTINATION_FEE
            hasResortFee -> MandatoryFeeType.RESORT_FEE
            else -> MandatoryFeeType.FEE
        }
    }

    /**
     * Given the property's mandatory fee [flag], determines how many of the fees in the mandatory
     * fees json apply to the property. If there are 0 or more than 1 fees, returns generic "Fees"
     * string. If there is exactly one fee, returns the name of the fee from the json file.
     */
    private suspend fun getMandatoryFeeStringFromJson(flag: Long): String {
        val mandatoryFees = getMandatoryFeeInfo()
        val appliedMandatoryFees = mutableListOf<MandatoryFeesModel>()

        mandatoryFees?.forEachIndexed { index, fee ->
            val validMandatoryFee = isMandatoryFeeApplied(flag, index)
            if (validMandatoryFee) {
                appliedMandatoryFees.add(fee)
            }
        }

        return if (appliedMandatoryFees.size == 1) {
            appliedMandatoryFees.firstOrNull()?.feeName?.english.orEmpty()
        } else {
            contentResolver.getString(R.string.MANDATORY_FEE_GENERIC_FEE)
        }
    }

    /**
     * Determines whether or not the mandatory fee is applicable at the property using bit shifting.
     * For a property's [flag] to indicate it does have a specific mandatory fee,
     * the bit at [bitPosition] shifted RIGHT MUST be 1.
     */
    private fun isMandatoryFeeApplied(flag: Long, bitPosition: Int): Boolean =
        ((flag shr bitPosition) and 1L) == 1L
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
@Deprecated("APP-53340: Remove when fully switched over to mandatory fee json")
enum class MandatoryFeeType(@StringRes val resId: Int) {
    RESORT_FEE(R.string.MANDATORY_FEE_RESORT_FEE),
    DESTINATION_FEE(R.string.MANDATORY_FEE_DESTINATION_FEE),
    FEE(R.string.MANDATORY_FEE_GENERIC_FEE) // fallback
}
