package com.marriott.mrt.v10.features.trips.sub_features.nua.adapter

import com.marriott.mrt.R

/**
 * Generic Item to be used as the header for the Request Flow setup.
 */
class NUACurrentRoomItem(
        nuaRequestAction: NUARequestActions
) : NUARequestBaseItem(nuaRequestAction) {

    override fun getLayoutId() = R.layout.trips_item_nua_request_current_10

}
