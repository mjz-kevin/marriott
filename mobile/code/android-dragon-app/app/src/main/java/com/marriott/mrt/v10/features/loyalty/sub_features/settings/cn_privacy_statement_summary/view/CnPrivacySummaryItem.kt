package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view

import android.text.method.LinkMovementMethod
import androidx.core.view.isVisible
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.databinding.ListItemCnPrivacySummaryTileBinding

data class CnPrivacySummaryItem(
        val text: CharSequence = ""
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_cn_privacy_summary_tile

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)
        (binding as? ListItemCnPrivacySummaryTileBinding)?.let {
            it.cnPrivacySummaryTextView.movementMethod = LinkMovementMethod.getInstance()
            it.cnPrivacySummaryTextView.text = text
            it.cnPrivacySummaryImageView.isVisible = holder.bindingAdapterPosition > 0
        }
    }

}
