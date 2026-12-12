package com.marriott.mrt.v10.ui.common.views

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A CardView with an image and a title, that can be either a tall or square card type
 *
 * Invision Design: https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/cllpm6ryv7qv7016u1r0g95jf/play
 */
data class MImageTextStackCard(
        val cardType: ImageTextStackCardType,
        val imageUrl: String,
        val title: String,
        private val actions: MImageTextStackCardActions,
        @DrawableRes val defaultImageRes: Int? = null
) : GenericItem() {
    override fun getItemActionCallback(): GenericItemActionCallback = actions
    override fun getLayoutId() = when (cardType) {
        ImageTextStackCardType.TALL -> R.layout.platform_m_tall_image_text_stack_card_layout_10
        ImageTextStackCardType.SQUARE -> R.layout.platform_m_square_image_text_stack_card_layout_10
    }
}

interface MImageTextStackCardActions : GenericItemActionCallback {
    fun onImageTextStackCardClicked()
}

enum class ImageTextStackCardType {
    TALL, SQUARE
}
