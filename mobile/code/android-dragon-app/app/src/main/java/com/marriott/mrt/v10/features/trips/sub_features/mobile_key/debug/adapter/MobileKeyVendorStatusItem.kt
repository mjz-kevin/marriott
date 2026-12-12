package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Mobile Key Vendor Status on device.
 * @param vendorName - the name of the MK vendor
 * @param registrationStatus - if device has been registered
 * @param keyIssuedDate - the date the latest key was issued
 * @param keyExpirationDate - the date the latest key will expire
 */
data class MobileKeyVendorStatusItem(
        val vendorName: String,
        val registrationStatus: String,
        val keyIssuedDate: String,
        val keyExpirationDate: String
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.nomad_item_mobile_key_vendor_status_10
}
