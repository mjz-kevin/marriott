package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A SquareQuickActionCard with an imageview and title
 *
 * Invision Design: https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/ckqn0nnbl7ovs01vnstfr2zub/play
 * Note: This SquareQuickActionCard only support "Standard QAC" type according to above invision link
 *
 * @param titleRes - title of the card
 * @param featureImageRes - icon for CTA
 * @param brandCode - brand code used to color icon
 * @param actions - callback for the CTA if needed
 */
data class SquareQuickActionCard(
        @StringRes val titleRes: Int,
        @DrawableRes val featureImageRes: Int,
        val brandCode: String? = null,
        private val actions: SquareQuickActionCardActions
) : GenericItem() {
    override fun getItemActionCallback() = actions
    override fun getLayoutId() = R.layout.platform_square_quick_action_card_layout_10
}

interface SquareQuickActionCardActions : GenericItemActionCallback {
    fun onSquareQuickActionCardClicked(titleRes: Int)
}
