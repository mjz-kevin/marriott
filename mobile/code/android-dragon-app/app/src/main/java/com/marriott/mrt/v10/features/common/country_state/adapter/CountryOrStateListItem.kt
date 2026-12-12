package com.marriott.mrt.v10.features.common.country_state.adapter

data class CountryOrStateListItem(
        /**
         * code - US
         * label - USA
         * displayName - USA or USA(+1)
         * regionCode - +1
         */

        val countryCode: String = "",
        val countryName: String? = null,
        val displayName: String? = null,
        val regionCode: String = "",
        val onCountryOrStateListItemSelected: ((CountryOrStateListItem) -> Unit)? = null,
        val selected: Boolean = false
)