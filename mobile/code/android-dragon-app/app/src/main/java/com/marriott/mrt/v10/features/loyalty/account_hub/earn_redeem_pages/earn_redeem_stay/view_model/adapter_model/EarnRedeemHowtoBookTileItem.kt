package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * A generic tile item with text
 * @property textRes : is a item text
 * @property shouldShowBullet: is checking whether bullet should show or not
 */
data class EarnRedeemHowtoBookTileItem(
        @StringRes val textRes: Int,
        val shouldShowBullet: Boolean = true
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_earn_redeem_how_to_book_tile_10
}
