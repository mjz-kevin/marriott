package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Skeleton item used when [CheckInHeaderItem] data is loading.
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInHeaderSkeletonItem : GenericItem() {
    override fun getLayoutId() = R.layout.nomad_item_check_in_header_skeleton_old_10
    override fun equals(other: Any?) = true
    override fun hashCode() = javaClass.hashCode()
}
