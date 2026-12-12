package com.marriott.mrt.v10.features.trips.sub_features.nua.adapter

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus

/**
 * Generic Item shown on Stay Details or Res Conf to show the status of their request
 */
data class NUAStatusItem(
        @StringRes val headerText: Int,
        @StringRes val bodyText: Int,
        @StringRes val buttonText: Int,
        val nuaTripStatus: NUATripStatus,
        val nuaAction: NUAStatusAction
) : GenericItem() {

    override fun getItemActionCallback() = nuaAction

    override fun getLayoutId() = R.layout.trips_item_nua_status_10

    interface NUAStatusAction : GenericItemActionCallback {
        fun nuaButtonSelected(nuaTripStatus: NUATripStatus)
    }
}
