package com.marriott.mrt.v10.core.branch

import java.util.Date

/**
 * Class to hold the Branch deeplink data. This class is needed for generating the Branch deeplink
 */
data class BranchDeepLinkData(
        val title: String? = null, // Set the title of the content in [BranchUniversalObject]
        val contentDescription: String? = null, // Set the description of the content in [BranchUniversalObject]
        val contentImageUrl: String? = null, // set the image url of the content in [BranchUniversalObject]
        val contentExpiration: Date? = null, // Content expiration date in [BranchUniversalObject]
        val linkPropertyFeature: String? = null, // Link Property feature name in [LinkProperties]
        val linkPropertyParams: Map<String, String>? = null // Link Property parameters in [LinkProperties]
)
