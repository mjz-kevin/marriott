package com.marriott.mrt.v10.features.home.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R

enum class HomeHookItem(
        @StringRes val headlineResId: Int,
        @StringRes val ctaTextResId: Int,
        val ctaDestinationUrl: String
        ) {

    TO_DESTINATION(
            headlineResId = R.string.HOME_HOOK_TO_DESTINATION_HEADLINE,
            ctaTextResId = R.string.HOME_HOOK_TO_DESTINATION_CTA,
            ctaDestinationUrl = "marriott://mobile?fid=discover&tab=ins&section=destination"
    ),

    TO_POSTER(
            headlineResId = R.string.HOME_HOOK_TO_POSTER_HEADLINE,
            ctaTextResId = R.string.HOME_HOOK_TO_POSTER_CTA,
            ctaDestinationUrl = "marriott://mobile?fid=dailypos"
    ),

    TO_BRANDS(
            headlineResId = R.string.HOME_HOOK_TO_BRANDS_HEADLINE,
            ctaTextResId = R.string.HOME_HOOK_TO_BRANDS_CTA,
            ctaDestinationUrl = "marriott://mobile?fid=discover&tab=br"
    )

}
