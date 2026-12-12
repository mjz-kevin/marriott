package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.base

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This is a tile item class for Partner Relationships
 * @property relationshipImage - Icon according to relationShip for ex: Residence Owner Image, Franchise Owner Image, Club Member Image
 * @property relationshipText - Partner relation text like Residence Owner, Hotel Owner, Residences club member
 * @property iconTint - Color of the icon, this needs to change for basic and other member levels, color will be white for basic and black for other levels
 */
data class MyAccountPartnerRelationShipTileItem(
        val relationshipImage: Int,
        val relationshipText: String,
        val iconTint: Int
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_residence_owner_franchise_owner_designations_10
}
