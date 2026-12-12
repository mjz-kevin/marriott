package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.utils

/**
 * Enum class representing different Earning Summary Shop brands and their associated details.
 *
 */
enum class EarnSummaryShopBrandKeys(
        val brandName: String,
        val header: String,
        val description: String,
        val brandCode: String
) {
    EDITION(
            "EDITION",
            "Bring EDITION Home",
            "Shop fragrance, bath, and more.",
            "EB"
    ),
    ST_REGIS(
            "St. Regis",
            "Live Exquisite Every Day",
            "Shop St. Regis bedding, bath, and more.",
            "XR"
    ),
    THE_LUXURY_COLLECTION(
            "The Luxury Collection",
            "Shop The Luxury Collection",
            "Explore bedding, bath, and more.",
            "LC"
    ),
    FAIRFIELD(
            "Fairfield",
            "Bring Fairfield Home",
            "Explore bedding, bath, and more.",
            "FI"
    ),
    FAIRFIELD_FN(
            "Fairfield",
            "Bring Fairfield Home",
            "Explore bedding, bath, and more.",
            "FN"
    ),
    RENAISSANCE(
            "Renaissance",
            "Shop Renaissance",
            "Explore bedding, bath, and more.",
            "BR"
    ),
    WESTIN(
            "Westin",
            "Bring Westin Home",
            "Shop beds, bedding, White Tea, and more.",
            "WI"
    ),
    LE_MERIDIEN(
            "Le Meridien",
            "Shop Le Méridien",
            "Explore bedding, bath, and more.",
            "MD"
    ),
    COURTYARD(
            "Courtyard",
            "Shop Courtyard",
            "Explore bedding, bath, and more.",
            "CY"
    ),
    FOUR_POINTS(
            "Four Points",
            "Shop Four Points",
            "Explore bedding, bath, and more.",
            "FP"
    ),
    GAYLORD_HOTELS(
            "Gaylord Hotels",
            "Shop Gaylord Hotels",
            "Explore bedding, bath, and more.",
            "GE"
    ),
    JW_MARRIOTT(
            "JW Marriott",
            "Shop JW Marriott",
            "Explore bedding, fragrance, and more.",
            "JW"
    ),
    SHERATON(
            "Sheraton",
            "Bring Sheraton Home",
            "Explore bedding, bath, and more.",
            "SI"
    ),
    RITZ_CARLTON(
            "Ritz Carlton",
            "Shop The Ritz-Carlton",
            "Explore bedding, bath, and more.",
            "RZ"
    ),
    W_HOTELS(
            "W Hotels",
            "Escape The Ordinary",
            "Bring home W Hotels bedding, bath and more.",
            "WH"
    ),
    OTHERS(
            "Others",
            "Shop Your Favorite Hotels",
            "Explore bedding, bath, fragrance and more.",
            ""
    );

    companion object {
        /**
         * Retrieves the header associated with a given brandCode.
         *
         * @param brandCode The brand code to search for.
         * @return The header of the matching hotel brand. If no match is found,
         *         returns the header of the [OTHERS] brand as a fallback.
         */
        fun getHeaderByBrandCode(brandCode: String): String {
            return entries.find { it.brandCode == brandCode }?.header ?: OTHERS.header
        }

        /**
         * Retrieves the description associated with a given brandCode.
         *
         * @param brandCode The brand code to search for.
         * @return The header of the matching hotel brand. If no match is found,
         *         returns the description of the [OTHERS] brand as a fallback.
         */
        fun getDescriptionByBrandCode(brandCode: String): String {
            return entries.find { it.brandCode == brandCode }?.description ?: OTHERS.description
        }
    }
}
