package com.marriott.mrt.v10.ui.common.views

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 *  Consists of three lines of text(header, subtitle, body text) with a skeleton loader for the [secondaryText].
 *
 *  https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12891&p=f&m=dev
 */
data class MListLinkLargeItem(
        val overline: String,
        val header: String,
        val secondaryText: String? = null,
        @DrawableRes val srcImage: Int,
        private val actions: MListLinkItemAction
) : GenericItem() {

    override fun getLayoutId() = R.layout.platform_layout_m_list_link_large

    override fun getItemActionCallback() = actions

}

interface MListLinkItemAction : GenericItemActionCallback {
    fun onMListLinkItemClicked()
}
