package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model

import android.os.Parcelable
import androidx.annotation.DrawableRes
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.BenefitDetail
import kotlinx.parcelize.Parcelize

@Parcelize
data class AccountHubBenefitsTileItem(
        @DrawableRes val iconRes: Int = Int.MIN_VALUE,
        val title: String,
        val partnerPlusTitle: String? = null,
        val subTitle: String,
        val tooltip: String?,
        val ctaText: String?,
        val ctaLink: String,
        val isActive: Boolean,
        val tier: String,
        val details: List<BenefitDetail>,
        val disclaimerCopy: String? = null,
        val isSecondaryIconVisible: Boolean = false
): Parcelable
