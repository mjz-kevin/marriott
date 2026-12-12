package com.marriott.mrt.v10.core.persistence.models.filter

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import kotlinx.coroutines.flow.firstOrNull

/**
 * Enum class to define the different Brands the user could filter on.
 * Uses the [BrandInfo] to fetch the brand name / logo resource ID.
 *
 * The order they are defined corresponds directly to the order they are displayed to user on SearchResultsFiltersFragment.
 *
 * @param alternateBrandCodes list of other brand codes that should be considered a match for this brand
 */
enum class FilterBrand(private val alternateBrandCodes: List<String> = emptyList()) {
    AR, AL, BA, AK, BG, XE, CY, DE, DS, EB, EL,
    FI(listOf(BrandConstants.BRAND_FN)),
    FP, XF, GE, JW, MD,
    MC,
    ER,
    MB(listOf(BrandConstants.BRAND_MV, BrandConstants.BRAND_SV, BrandConstants.BRAND_WV)),
    MG,
    OX, PR, BR, RI, SE,
    SI(listOf(BrandConstants.BRAND_SV)),
    SH, SN, RS, XR, LC,
    RZ(listOf(BrandConstants.BRAND_ZC)),
    TP(listOf(BrandConstants.BRAND_TS)),
    TX, WH, WI(listOf(BrandConstants.BRAND_WV)), OC, CM;

    val brandName = MainApplication.getInstance().brandInfo.getBrandName(this.name)

    @StringRes
    val brandTierResId = MainApplication.getInstance().brandInfo.getBrandTierResId(this.name)

    @DrawableRes
    val logoResId = MainApplication.getInstance().brandInfo.getBrandLogoWithoutExclusions(this.name)

    /**
     * Determines if [brandCode] is a match to the [name] of this enum or
     * any of the [alternateBrandCodes] associated with this brand.
     */
    fun isMatch(brandCode: String): Boolean = brandCode.uppercase().let {
        name == it || alternateBrandCodes.contains(it)
    }

    companion object {
        /**
         * Returns list of [FilterBrand] to display based on FFs controlling their release.
         * This is used to rollout new brands with specific go-live dates.
         * This method should be used instead of [values] to ensure the brands returned
         * are only the ones that should be displayed.
         */
        suspend fun getBrandsToDisplay(configRepository: ConfigRepository): List<FilterBrand> {
            val hiddenUIBrandIdentifiers: List<String> =
                    configRepository.config().firstOrNull()?.hiddenUIBrandIdentifiers
                            ?: emptyList()
            return values().filter { brand ->
                // return the brand if it isn't hidden
                !hiddenUIBrandIdentifiers.contains(brand.name, true)
            }
        }

        /**
         * Returns the enum instance of the brand type given the brand code
         *
         * ex. MV -> MB
         * ex. ZC -> RZ
         * ex. TS -> TP
         * ex. FN -> FI
         *
         * Uses conditional display logic for brands.
         */
        suspend fun getValue(code: String, configRepository: ConfigRepository): FilterBrand? =
                getBrandsToDisplay(configRepository).firstOrNull {
                    it.isMatch(code)
                }

    }
}
