package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Skeleton item used for loading state of an individual Check-in Confirmation.
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInConfirmationSkeletonItem : GenericItem() {
    override fun getLayoutId() = R.layout.nomad_item_check_in_confirmation_skeleton_old_10
}
