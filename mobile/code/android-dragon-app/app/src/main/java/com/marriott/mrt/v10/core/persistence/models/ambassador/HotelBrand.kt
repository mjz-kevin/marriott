package com.marriott.mrt.v10.core.persistence.models.ambassador

import androidx.annotation.DrawableRes
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import kotlinx.coroutines.flow.firstOrNull

/** Enum class [HotelBrand] to define the different Brands the user could find the BrandInfo.
 * Uses the [BrandInfo] to fetch the brand name / logo resource ID.
 *
 * The order they are defined corresponds directly to the order they are displayed to user.
 *
 */
enum class HotelBrand {
    AR, AL, BA, AK, CM, XE, CY, DE, DS, EB, EL, FI, FP,
    XF, GE, HV, JW, MD, MC, ER, MV, MG, OX, OC, SE, PR,
    BR, RI, SI, SN, SH, XR, RS, LC, RZ, TS, TX, WH, WI;

    companion object {

        /**
         * Returns list of [HotelBrand] to display based on FFs controlling their release.
         * This is used to rollout new brands with specific go-live dates.
         * This method should be used instead of [values] to ensure the brands returned
         * are only the ones that should be displayed.
         */
        suspend fun getBrandsToDisplay(configRepository: ConfigRepository): List<HotelBrand> {
            val hiddenUIBrandIdentifiers: List<String> = configRepository.config().firstOrNull()?.hiddenUIBrandIdentifiers
                    ?: emptyList()
            return HotelBrand.values().filter { brand ->
                // return the brand if it isn't hidden
                !hiddenUIBrandIdentifiers.contains(brand.name, true)
            }
        }
    }

    val brandName = MainApplication.getInstance().brandInfo.getBrandName(this.name)

    @DrawableRes
    val logoResId = MainApplication.getInstance().brandInfo.getBrandLogoWithoutExclusions(this.name)

    /**
     * Determines if [brandCode] is a match to the [name] of this enum
     *
     */
    fun isMatch(brandCode: String): Boolean = brandCode.uppercase() == name
}
