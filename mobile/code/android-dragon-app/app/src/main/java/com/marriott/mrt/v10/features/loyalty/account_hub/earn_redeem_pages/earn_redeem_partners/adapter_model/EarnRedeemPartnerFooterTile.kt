package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model

import android.view.View
import androidx.annotation.StringRes
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemEarnRedeemPartnerFooterTile10Binding
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPartnerTypes

class EarnRedeemPartnerFooterTile(
        @StringRes val textRes: Int,
        val isUserLinked: Boolean,
        val linkAccountUrlKey: String,
        val programPartner: EarnRedeemPartnerTypes,
        val learnMoreUrlKey: String = "",
        val termsAndConditionsUrlKey: String = "",
        val action: EarnRedeemPartnerFooterTileActions?
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_earn_redeem_partner_footer_tile_10

    override fun getItemActionCallback(): GenericItemActionCallback? = action

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        with(binding as LoyaltyListItemEarnRedeemPartnerFooterTile10Binding) {
            earnRedeemPartnerLearnMoreButton.visibility =
                    if (!isUserLinked && programPartner == EarnRedeemPartnerTypes.STARBUCKS) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

            earnRedeemPartnerTermsConditionButton.visibility =
                    if (programPartner == EarnRedeemPartnerTypes.STARBUCKS) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

            accountLinkedTextView.visibility =
                    if (isUserLinked) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
        }
    }
}

interface EarnRedeemPartnerFooterTileActions : GenericItemActionCallback {
    fun onNavigateToWebClicked(url: String)
}
