package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This class is used to display a disclaimer message on the check-in page.
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInDisclaimerItem : GenericItem() {
    override fun getLayoutId(): Int = R.layout.nomad_item_check_in_disclaimer_old_10
}
