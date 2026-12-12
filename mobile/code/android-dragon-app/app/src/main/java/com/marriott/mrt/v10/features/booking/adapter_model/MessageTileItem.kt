package com.marriott.mrt.v10.features.booking.adapter_model

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.Px
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.databinding.ListItemMessage10Binding
import com.marriott.mrt.v10.core.util.DeviceUtils.px

/**
 * Displays a message regarding points / rewards to the user on the ReviewRes screen.
 * Allows customization of the text, icon, and outline stroke colors.
 * Supports adding an inline icon to the end of the message body text.
 *
 * @param horizontalMargin add desired start and end margins in px
 * @param topMargin add desired top margin in px
 * @param bottomMargin add desired bottom margin in px
 * @param inlineIconResId icon embedded at end of body text
 * @param buttonIcon icon embedded at end of button text
 * @param isRewards which type of tile points or rewards
 */
data class MessageTileItem(
        val messageText: String?,
        @DrawableRes val inlineIconResId: Int? = null,
        @ColorRes val textColorResId: Int = R.color.icon_default,
        @DrawableRes val iconResId: Int,
        @ColorRes val iconColorResId: Int = R.color.icon_default,
        @ColorRes val strokeColorResId: Int = R.color.border_default,
        val buttonText: String? = null,
        @DrawableRes val buttonIcon: Int? = null,
        @ColorRes val buttonIconTint: Int? = null,
        @Px val horizontalMargin: Int = HORIZONTAL_MARGIN.px(),
        @Px val topMargin: Int = TOP_MARGIN.px(),
        @Px val bottomMargin: Int = BOTTOM_MARGIN.px(),
        val isClickable: Boolean = false,
        val isRewards: Boolean = false,
        private val actions: MessageTileActions
) : GenericItem() {

    companion object {
        private const val HORIZONTAL_MARGIN = 32
        private const val BOTTOM_MARGIN = 0
        private const val TOP_MARGIN = 8
    }

    override fun getLayoutId() = R.layout.list_item_message_10
    override fun getItemId() = messageText.hashCode()
    override fun getItemActionCallback() = actions

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? ListItemMessage10Binding)?.listItemRewardsMessage?.setMessageIcon(iconResId)
    }
}

interface MessageTileActions : GenericItemActionCallback {
    fun onMessageTileClicked(isRewards: Boolean)
}
