package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Showing the empty state for shared key, informing the number of
 * guests a user can invite to access their room.
 *
 * @param brandCode - the brand color of the key icon
 * @param sharedKeysAllowed - the total number of shared keys allowed
 * @param actions - action to take when Share Your Key / Education button is pressed.
 */
data class MobileKeySharedKeysEmptyViewItem(
        val brandCode: String,
        val sharedKeysAllowed: Int,
        val showShareKeyButton: Boolean,
        val actions: MobileKeySharedKeysEmptyViewItemActions
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.nomad_list_item_mobile_key_no_shared_keys_tile_10
    override fun getItemActionCallback(): MobileKeySharedKeysEmptyViewItemActions = actions
}

interface MobileKeySharedKeysEmptyViewItemActions : GenericItemActionCallback {
    fun onEducationTextClicked()
    fun onShareYourKeyButtonClicked()
}
