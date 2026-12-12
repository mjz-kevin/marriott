package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.annotation.StringRes

/**
 * Represents a single security action item displayed in the gift card details UI.
 *
 * @property type The action type (LOCK_CARD, REPORT_LOST, REMOVE_CARD)
 * @property title Display title
 * @property startIconResId Leading icon
 * @property endIconResId Trailing icon (arrow or none)
 * @property isSwitchVisible Whether to show a toggle switch instead of an arrow
 * @property isSwitchChecked Current checked state of the toggle switch
 * @property shouldDividerVisible Whether to show a divider in this item
 */
data class GiftCardSecurityActionItem(
    val type: GiftCardSecurityControlActionType,
    val title: String,
    @DrawableRes val startIconResId: Int = Resources.ID_NULL,
    @DrawableRes val endIconResId: Int = Resources.ID_NULL,
    val isSwitchVisible: Boolean = false,
    val isSwitchChecked: Boolean = false,
    val shouldDividerVisible: Boolean = true
)

/**
 * Represents a status info banner displayed on the gift card details page.
 *
 * @property iconResId Status icon
 * @property messageResId Status message string resource
 */
data class GiftCardStatusInfoItem(
    @DrawableRes val iconResId: Int = Resources.ID_NULL,
    @StringRes val messageResId: Int = Resources.ID_NULL
)

/**
 * Defines relevant gift card action that user can perform
 */
@Keep
enum class GiftCardSecurityControlActionType {
    LOCK_CARD,
    REPORT_LOST,
    REMOVE_CARD
}
