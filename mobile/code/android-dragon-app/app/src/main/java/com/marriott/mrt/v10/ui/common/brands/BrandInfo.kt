package com.marriott.mrt.v10.ui.common.brands

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Brand info is an abstraction of [BrandInfoImpl] to allow for easy unit testing of the viewModels.
 */
interface BrandInfo {

    /**
     * Initialize Brand Info for the app.
     */
    fun initialize()

    /**
     * @return the full list of brand codes supported by this brand info mapper. This is used
     * to demo each of the brand colors in our ThemeDemoActivity.
     */
    fun getBrandCodeList(): List<String>

    /**
     * This fetches the localized brand data from the Brands repository (either local DB cache or fresh API call if not present).
     * Falls back to the mapped data in case of any failure.
     *
     * @return the brand name for the given brand code.
     */
    fun getBrandName(brandCode: String?): String?

    /**
     * This should ONLY be used when we know we don't care about property-specific logos or brand
     * forfeiting properties. In most cases [getBrandLogo] should be used and not this.
     *
     * @return the brand logo resource ID for the given brand code. This does not consider
     * property-specific logos or brand forfeiting properties.
     */
    @DrawableRes
    fun getBrandLogoWithoutExclusions(brandOrPropertyCode: String?): Int?

    /**
     * @param brandCode The brand code to get a logo for
     * @param propertyCode The specific property code we're getting this brand logo for. This is
     * used to check if the property has a unique logo or if it has forfeited its brand.
     * @param propertyHasUniqueLogo When the hasUniqueLogo value is available, this method can be
     * used to avoid a DAO lookup. This indicates if the property we're requesting a brand logo for
     * has a unique logo.
     *
     * @return the brand logo resource ID for the given brand code. This will return null if the
     * property has a unique logo, if the property has forfeited its brand, or if there is no logo
     * mapped to the given brand code.
     */
    @DrawableRes
    fun getBrandLogo(brandCode: String?, propertyCode: String?, propertyHasUniqueLogo: Boolean): Int?

    /**
     * @param brandCode The brand code to get a logo for
     * @param propertyCode The specific property code we're getting this brand logo for. This is
     * used to check if the property has a unique logo or if it has forfeited its brand.
     *
     * @return the brand logo resource ID for the given brand code. This will return null if the
     * property has a unique logo, if the property has forfeited its brand, or if there is no logo
     * mapped to the given brand code.
     */
    suspend fun getBrandLogo(brandCode: String?, propertyCode: String?): Int?

    /**
     * @return the color resource ID for the brand primary button color. If the brand isn't found,
     * this will return the default action background color ID used by primary buttons.
     */
    @ColorRes
    fun getBrandPrimaryButtonColor(brandCode: String?): Int

    /**
     * @return the color resource ID for the brand action color. This is the color that should be
     * used by the text on brand primary buttons. If the brand isn't found, this will return the
     * default primary button text color ID.
     */
    @ColorRes
    fun getBrandActionColor(brandCode: String?): Int

    /**
     * @return the color resource ID for the brand icon color. This can be applied as a tint over
     * icons. If the brand isn't found, this will return the default icon color ID.
     */
    @ColorRes
    fun getBrandIconColor(brandCode: String?): Int

    /**
     * @return the color resource ID for the brand text link color. If the brand isn't found, this
     * will return the decorative icon color ID.
     */
    @ColorRes
    fun getBrandTextLinkColor(brandCode: String?): Int

    /**
     * @return the color resource ID for the brand background color. If the brand isn't found, this
     * will return the content background color ID.
     */
    @ColorRes
    fun getBrandBackgroundColor(brandCode: String?): Int

    /**
     * @return the resource id for the brand's tier
     */
    @StringRes
    fun getBrandTierResId(brandCode: String?): Int?

    /**
     * @return true if this is a luxury brand
     */
    fun isLuxuryBrand(brandCode: String?): Boolean

    /**
     * @return true if the brand should show Ritz-Carlton web content
     */
    fun shouldShowRitzContent(brandCode: String?): Boolean

    /**
     * Sets up a pattern to version a brand code based on feature flags
     * This will allow us to append something to the end of the brand code so that
     * if the brand colors, images, etc are feature flagged to new values
     * that they can be easily returned without extra work.
     *
     * @param brandCode for property
     * @return brandCode for property + suffix that matches feature flag
     */
    fun versionedBrandCode(brandCode: String?): String?
}
