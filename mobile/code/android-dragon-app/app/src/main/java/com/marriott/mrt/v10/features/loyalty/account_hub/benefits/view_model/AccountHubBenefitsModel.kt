package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import androidx.annotation.DrawableRes
import com.google.gson.annotations.SerializedName

data class AccountHubBenefitsModel(
        @SerializedName("AccountHubBenefitsList")
        val accountHubBenefits: List<AccountHubBenefitItem>
)

data class AccountHubBenefitItem(
        @SerializedName("active")
        val active: String,
        @SerializedName("tier")
        val tier: String,
        @SerializedName("modalType")
        val modalType: String,
        @SerializedName("hasCustomContent")
        val hasCustomContent: String,
        @SerializedName("icon")
        val icon: String,
        @SerializedName("title")
        val title: String,
        @SerializedName("titleKey")
        val titleKey: String,
        @SerializedName("fullText")
        val fullText: String,
        @SerializedName("fullTextKey")
        val fullTextKey: String,
        @SerializedName("ctaCopy")
        val ctaCopy: String,
        @SerializedName("ctaKey")
        val ctaKey: String,
        @SerializedName("ctaLink")
        val ctaLink: String,
        @SerializedName("isPartner")
        val isPartner: String,
        @SerializedName("order")
        val order: Int,
        @DrawableRes val iconId: Int,
)
