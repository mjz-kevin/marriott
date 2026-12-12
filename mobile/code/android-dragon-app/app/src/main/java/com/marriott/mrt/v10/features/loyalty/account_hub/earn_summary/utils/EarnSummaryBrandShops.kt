package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.utils

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants

/**
 * Enum class representing different Earning Summary Shop brands and their associated details.
 *
 * @param brandName Earning Summary Shop brand name.
 * @param header Earning Summary Shop brand header.
 * @param description Earning Summary Shop brand description.
 * @param brandCode Earning Summary Shop brand code which is primary key here.
 */
enum class EarnSummaryBrandShops(
        val brandName: String,
        @StringRes val header: Int,
        @StringRes val description: Int,
        val brandCode: String
) {
    EDITION(
            brandName = BrandConstants.BRAND_EB_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_EDITION_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_EDITION_DESCRIPTION,
            brandCode = BrandConstants.BRAND_EB
    ),
    ST_REGIS(
            brandName = BrandConstants.BRAND_XR_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_ST_REGIS_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_ST_REGIS_DESCRIPTION,
            brandCode = BrandConstants.BRAND_XR
    ),
    THE_LUXURY_COLLECTION(
            brandName = BrandConstants.BRAND_LC_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_THE_LUXURY_COLLECTION_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_THE_LUXURY_COLLECTION_DESCRIPTION,
            brandCode = BrandConstants.BRAND_LC
    ),
    FAIRFIELD(
            brandName = BrandConstants.BRAND_FI_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_FAIRFIELD_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_FAIRFIELD_DESCRIPTION,
            brandCode = BrandConstants.BRAND_FI
    ),
    FAIRFIELD_FN(
            brandName = BrandConstants.BRAND_FN_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_FAIRFIELD_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_FAIRFIELD_DESCRIPTION,
            brandCode = BrandConstants.BRAND_FN
    ),
    RENAISSANCE(
            brandName = BrandConstants.BRAND_BR_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_RENAISSANCE_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_RENAISSANCE_DESCRIPTION,
            brandCode = BrandConstants.BRAND_BR
    ),
    WESTIN(
            brandName = BrandConstants.BRAND_WI_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_WESTIN_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_WESTIN_DESCRIPTION,
            brandCode = BrandConstants.BRAND_WI
    ),
    LE_MERIDIEN(
            brandName = BrandConstants.BRAND_MD_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_LE_MERIDIEN_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_LE_MERIDIEN_DESCRIPTION,
            brandCode = BrandConstants.BRAND_MD
    ),
    COURTYARD(
            brandName = BrandConstants.BRAND_CY_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_COURTYARD_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_COURTYARD_DESCRIPTION,
            brandCode = BrandConstants.BRAND_CY
    ),
    FOUR_POINTS(
            brandName = BrandConstants.BRAND_FP_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_FOUR_POINTS_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_FOUR_POINTS_DESCRIPTION,
            brandCode = BrandConstants.BRAND_FP
    ),
    GAYLORD_HOTELS(
            brandName = BrandConstants.BRAND_GE_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_GAYLORD_HOTELS_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_GAYLORD_HOTELS_DESCRIPTION,
            brandCode = BrandConstants.BRAND_GE
    ),
    JW_MARRIOTT(
            brandName = BrandConstants.BRAND_JW_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_JW_MARRIOTT_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_JW_MARRIOTT_DESCRIPTION,
            brandCode = BrandConstants.BRAND_JW
    ),
    SHERATON(
            brandName = BrandConstants.BRAND_SI_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_SHERATON_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_SHERATON_DESCRIPTION,
            brandCode = BrandConstants.BRAND_SI
    ),
    RITZ_CARLTON(
            brandName = BrandConstants.BRAND_RZ_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_RITZ_CARLTON_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_RITZ_CARLTON_DESCRIPTION,
            brandCode = BrandConstants.BRAND_RZ
    ),
    W_HOTELS(
            brandName = BrandConstants.BRAND_WH_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_W_HOTELS_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_W_HOTELS_DESCRIPTION,
            brandCode = BrandConstants.BRAND_WH
    ),
    MARRIOTT(
            brandName = BrandConstants.BRAND_MC_NAME,
            header = R.string.EARN_SUMMARY_SHOP_BRAND_MARRIOTT_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_MARRIOTT_DESCRIPTION,
            brandCode = BrandConstants.BRAND_MC
    ),
    OTHER(
            brandName = "Other",
            header = R.string.EARN_SUMMARY_SHOP_BRAND_OTHER_HEADER,
            description = R.string.EARN_SUMMARY_SHOP_BRAND_OTHER_DESCRIPTION,
            brandCode = "OTHER"
    );

    companion object {
        /**
         * Retrieves the header associated with a given brandCode.
         *
         * @param brandCode The brand code to search for.
         * @return The header of the matching hotel brand. If no match is found,
         *         returns the header of the [OTHER] brand as a fallback.
         */
        fun getHeaderByBrandCode(brandCode: String): Int {
            return entries.find { it.brandCode == brandCode }?.header ?: OTHER.header
        }

        /**
         * Retrieves the description associated with a given brandCode.
         *
         * @param brandCode The brand code to search for.
         * @return The header of the matching hotel brand. If no match is found,
         *         returns the description of the [OTHER] brand as a fallback.
         */
        fun getDescriptionByBrandCode(brandCode: String): Int {
            return entries.find { it.brandCode == brandCode }?.description ?: OTHER.description
        }
    }
}
