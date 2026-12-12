package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Tile with centered textview displaying the number of shared keys issued
 * and the total shared keys allowed.
 *
 * @param keysIssued - the number of keys issued
 * @param totalKeys - the number of shared keys allowed
 */
data class SharedKeysIssuedItem(
        val keysIssued: Int,
        val totalKeys: Int
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.nomad_list_item_shared_keys_issued_tile_10
}
