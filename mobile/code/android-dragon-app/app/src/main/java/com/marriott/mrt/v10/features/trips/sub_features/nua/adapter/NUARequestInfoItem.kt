package com.marriott.mrt.v10.features.trips.sub_features.nua.adapter

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Generic Item shown on NUA Request Flow for Info UI
 */
data class NUARequestInfoItem(
        @StringRes val nuaInfoTitle: Int = R.string.SNA_REQUEST_OPTIONS_HEADER,
        val nuaAction: NUAInfoAction
) : GenericItem() {

    override fun getItemActionCallback() = nuaAction

    override fun getLayoutId() = R.layout.list_item_nua_info_10

    interface NUAInfoAction : GenericItemActionCallback {
        fun nuaInfo()
    }
}
