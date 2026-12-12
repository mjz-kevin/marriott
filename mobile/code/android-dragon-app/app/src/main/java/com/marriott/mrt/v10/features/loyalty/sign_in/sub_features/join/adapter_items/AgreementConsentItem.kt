package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items

import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.StyleRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class AgreementConsentItem(
        val agreeConsentType: AgreementConsentType = AgreementConsentType.NONE,
        val showDivider: Boolean = true,
        val content: String,
        val checked: Boolean = false,
        val termsUrl: String = "",
        private val agreeConsentAction: AgreementConsentAction,
        @ColorRes val bgColor: Int = android.R.color.transparent,
        @ColorRes val textColor: Int = R.color.default_text,
        @ColorRes val checkBoxColor: Int = R.color.checkbox,
        @StyleRes val textStyle: Int = R.style.Text_Body_XSmall_Alternate,
        @DimenRes val textSize: Int = R.dimen.text_size_body_x_small,
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_join_bonvoy_compliance_agreement_item_10

    override fun getItemActionCallback() = agreeConsentAction

}

interface AgreementConsentAction : GenericItemActionCallback {
    fun onConsentCheckClicked(agreeConsentType: AgreementConsentType)
    fun onConsentTermClicked(agreeConsentType: AgreementConsentType, url: String, isChecked: Boolean)
}
