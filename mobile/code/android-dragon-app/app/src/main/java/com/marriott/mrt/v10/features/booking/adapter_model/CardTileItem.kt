package com.marriott.mrt.v10.features.booking.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A CardView with an imageview and a optional title
 *
 * @param imageURL - the image url to load
 * @param title - the title of the card
 * @param id - the id returned when the card is clicked
 * @param action - the actions interface for the card tile
 */
data class CardTileItem(
        val imageURL: String,
        val title: String,
        val id: String,
        private val action: CardTileActions?
) : GenericItem() {
    override fun getItemActionCallback() = action
    override fun getLayoutId() = R.layout.platform_list_item_card_tile_10
}

interface CardTileActions : GenericItemActionCallback {
    fun onCardTileClicked(id: String)
}
