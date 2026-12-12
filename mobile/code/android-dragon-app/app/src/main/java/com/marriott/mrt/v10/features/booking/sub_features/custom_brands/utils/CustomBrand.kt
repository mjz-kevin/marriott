package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel

/**
 * A class responsible for holding definitions for custom brands, eg. Sonder.
 * When support for new custom brands are added to the app, they should be
 * added to this enum.
 *
 * @param brandCode - The brand code associated with this custom brand
 * @param brandInfo - an instance of [CustomBrandInfo] containing info to display about this brand
 */
enum class CustomBrand(
        val brandCode: String,
        val brandName: String,
        val brandInfo: CustomBrandInfo,
) {
    SONDER(
            brandCode = BrandConstants.BRAND_SN,
            brandName = BrandConstants.BRAND_SN_NAME,
            brandInfo = CustomBrandInfo(
                    infoSheetHeaderTextRes = R.string.SONDER_HEADER,
                    infoSheetSubheaderTextRes = R.string.SONDER_SUB_HEADER,
                    roomlistHeaderDescriptionRes = R.string.CUSTOM_BRAND_HEADER_DESCRIPTION,
                    roomlistHeaderButtonRes = R.string.CUSTOM_BRAND_HEADER_BUTTON,
                    features = listOf(
                            CustomBrandFeature(
                                    iconRes = R.drawable.ic_member_card_10,
                                    textDescriptionRes = R.string.SONDER_BODY_1
                            ),
                            CustomBrandFeature(
                                    iconRes = R.drawable.ic_book_direct_shield_10,
                                    textDescriptionRes = R.string.SONDER_BODY_2
                            ),
                            CustomBrandFeature(
                                    iconRes = R.drawable.ic_room_ready_10,
                                    textDescriptionRes = R.string.SONDER_BODY_3
                            ),
                    )
            )
    );

    companion object {

        /**
         * Returns the [CustomBrand] with a matching brand code.
         */
        fun getBrandFromCode(brandCode: String, config: ConfigModel): CustomBrand? =
                if (config.customBrands.contains(brandCode, ignoreCase = true)) {
                    CustomBrand.entries.firstOrNull {
                        it.brandCode.equals(brandCode, ignoreCase = true)
                    }
                } else {
                    null
                }

        fun getBrandNameFromCode(brandCode: String): String? = CustomBrand.entries.firstOrNull {
            it.brandCode.equals(brandCode, ignoreCase = true)
        }?.brandName
    }
}
