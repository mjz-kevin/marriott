package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.utils

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver

object BenefitsUtils {

    fun getBenefitItemContentDescription(
            contentResolver: MRTContentResolver,
            title: String,
            isActive: Boolean
    ): String =
            if (isActive) {
                contentResolver.getString(
                        R.string.BENEFITS_ACHIEVED_ADA_DESCRIPTION,
                        title
                )
            } else {
                contentResolver.getString(
                        R.string.BENEFITS_NOT_ACHIEVED_ADA_DESCRIPTION,
                        title
                )
            }
}
