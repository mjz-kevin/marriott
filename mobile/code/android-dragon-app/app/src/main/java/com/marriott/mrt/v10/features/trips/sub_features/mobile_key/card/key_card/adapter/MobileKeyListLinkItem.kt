package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter

import androidx.annotation.Px
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view_model.MobileKeyOptionType

class MobileKeyListLinkItem(
        firstItem: Boolean = false,
        @StringRes val labelResId: Int,
        val type: MobileKeyOptionType,
        private val action: MobileKeyListLinkItemActions,
        private val sectionMatcher: Int? = null
) : GenericItem() {

    @Px
    val marginTop = if (firstItem) {
        12.px()
    } else {
        0
    }

    override fun getLayoutId(): Int = R.layout.nomad_item_mobile_key_list_link_10
    override fun sectionMatcher(): Int = sectionMatcher ?: super.sectionMatcher()
    override fun getHeaderLayoutId(): Int? = sectionMatcher?.let {
        R.layout.platform_item_divider_header_10
    }

    override fun getItemActionCallback() = action
}

interface MobileKeyListLinkItemActions : GenericItemActionCallback {
    fun onMobileKeyListLinkClicked(type: MobileKeyOptionType)
}
