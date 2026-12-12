package com.marriott.mrt.v10.features.loyalty.account_hub.benefits

import android.content.res.Resources.ID_NULL
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.benefits.AccountHubBenefitsRepository
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.FilteredBenefitItem
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.FilteredBenefitItem.Companion.ACTIVE_YES
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem

fun FilteredBenefitItem.toAccountHubBenefitsTileItem(
    contentResolver: MRTContentResolver,
    benefitsRepository: AccountHubBenefitsRepository,
    eliteLevel: String?
): AccountHubBenefitsTileItem =
    AccountHubBenefitsTileItem(
        iconRes = this.iconId,
        title = contentResolver.getString(this.titleKey),
        partnerPlusTitle = this.getPartnerPlusTitle()
            ?.let { contentResolver.getString(it) },
        subTitle = contentResolver.getString(this.fullTextKey),
        tooltip = if (this.shouldShowTooltip()) {
            benefitsRepository.getBenefitsTooltip(this, contentResolver)
        } else null,
        isActive = this.active == ACTIVE_YES,
        details = this.getBenefitDetails(eliteLevel),
        tier = this.tier,
        ctaText = if (this.ctaKey != 0) {
            contentResolver.getString(this.ctaKey).ifEmpty { null }
        } else {
            null
        },
        ctaLink = this.getCtaLink(eliteLevel),
        disclaimerCopy = this.getDisclaimerTextResId().takeIf { it != ID_NULL }?.let {
            contentResolver.getString(it)
        },
        isSecondaryIconVisible = this.isSecondaryIconVisible
    )