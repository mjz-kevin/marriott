package com.marriott.mrt.v10.ui.common.views

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 *  Consists of a property image, two lines of text, and a button.
 */
data class MListSecondaryLinkImageTileItem(
        val title: String,
        val bodyText: String,
        val buttonText: String,
        val imageUrl: String?,
        private val actions: MListSecondaryLinkImageTileItemActions
) : GenericItem() {

    override fun getLayoutId() = R.layout.platform_m_list_secondary_link_image_tile_item

    override fun getItemActionCallback() = actions

}

interface MListSecondaryLinkImageTileItemActions : GenericItemActionCallback {
    fun onMListSecondaryLinkImageTileItemClicked()
    fun onClearButtonClicked()
}
