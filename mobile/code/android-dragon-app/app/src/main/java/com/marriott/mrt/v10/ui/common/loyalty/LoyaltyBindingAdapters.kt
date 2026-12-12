package com.marriott.mrt.v10.ui.common.loyalty

import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.databinding.BindingAdapter
import com.marriott.components.buttons.CardLoyaltyButtonView
import com.marriott.components.list.ListItemNotificationView
import com.marriott.components.messages.MessageInlineView
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByLevelDescription

private const val TEN_PERCENT_OPACITY_ALPHA_VALUE = 26

/**
 * Handles setting the background gradient for the card based off of the loyalty level
 * (BASIC, SILVER, GOLD, PLATINUM, TITANIUM, AMBASSADOR)
 * @see RewardLevelTypes.LevelDescription
 * @param level loyalty level
 */
@BindingAdapter(value = ["rewardLevelForCardLoyaltyButtonView"])
fun CardLoyaltyButtonView.setRewardLevel(
        level: String?,
) {
    val backgroundGradient = when (level) {
        RewardLevelTypes.LevelDescription.BASIC -> R.drawable.bg_card_loyalty_rewards_level_member_10
        RewardLevelTypes.LevelDescription.SILVER -> R.drawable.bg_card_loyalty_rewards_level_silver_10
        RewardLevelTypes.LevelDescription.GOLD -> R.drawable.bg_card_loyalty_rewards_level_gold_10
        RewardLevelTypes.LevelDescription.PLATINUM -> R.drawable.bg_card_loyalty_rewards_level_platinum_10
        RewardLevelTypes.LevelDescription.TITANIUM -> R.drawable.bg_card_loyalty_rewards_level_titanium_10
        RewardLevelTypes.LevelDescription.AMBASSADOR -> R.drawable.bg_card_loyalty_rewards_level_ambassador_10
        else -> R.drawable.bg_card_loyalty_rewards_level_member_10
    }

    val text = context.getString(
            when (level) {
                RewardLevelTypes.LevelDescription.BASIC -> R.string.CARD_LOYALTY_BUTTON_LOYALTY_BASIC_LABEL
                RewardLevelTypes.LevelDescription.SILVER -> R.string.CARD_LOYALTY_BUTTON_LOYALTY_SILVER_LABEL
                RewardLevelTypes.LevelDescription.GOLD -> R.string.CARD_LOYALTY_BUTTON_LOYALTY_GOLD_LABEL
                RewardLevelTypes.LevelDescription.PLATINUM -> R.string.CARD_LOYALTY_BUTTON_LOYALTY_PLATINUM_LABEL
                RewardLevelTypes.LevelDescription.TITANIUM -> R.string.CARD_LOYALTY_BUTTON_LOYALTY_TITANIUM_LABEL
                RewardLevelTypes.LevelDescription.AMBASSADOR -> R.string.CARD_LOYALTY_BUTTON_LOYALTY_AMBASSADOR_LABEL
                else -> R.string.CARD_LOYALTY_BUTTON_LOYALTY_BASIC_LABEL
            }
    )

    setBackgroundResource(backgroundGradient)
    setText(text)
}

/**
 *  Handles setting the icon, background, and card background color based off of the loyalty level
 *  If the MessageInlineView is type Badge, we need to change the image view's constraints to
 *  wrap content so the badge shows correctly
 *
 *  The card background and border should be at 10% opacity
 *
 *  @param level: loyalty level
 *  @param isBadgeType: true if we want to customize MessageInlineView to be type Badge
 */
@BindingAdapter(value = ["rewardLevelForMessageInlineView", "isBadgeType"], requireAll = false)
fun MessageInlineView.setRewardLevel(
        level: String?,
        isBadgeType: Boolean
) {
    if (level.isNullOrBlank()) {
        return
    }
    val rewardsLevelColorRes =
            RewardLevelTypes.LevelDescription.findRewardLevelColorByLevelDescription(
                    level
            )
    if (isBadgeType) {
        val iconResource = RewardLevelTypes.getRewardLevelBadge(level)
        setMessageIcon(iconResource)
        updateIconWrapContent()
    } else {
        setMessageIconColor(rewardsLevelColorRes)
    }

    val rewardsLevelColorHexValue = ContextCompat.getColor(
            context,
            rewardsLevelColorRes
    )

    val colorWithOpacity = ColorUtils.setAlphaComponent(
            rewardsLevelColorHexValue,
            TEN_PERCENT_OPACITY_ALPHA_VALUE
    )

    setCardBackgroundColor(colorWithOpacity)
    strokeColor = colorWithOpacity
}

/**
 *  Handles setting the [ListItemNotificationView] badge depending on the reward level
 *
 *  @param level: loyalty level
 */
@BindingAdapter(value = ["rewardLevel"], requireAll = false)
fun ListItemNotificationView.setRewardLevel(
        level: String?
) {
    setBadge(RewardLevelTypes.getRewardLevelBadge(level))
}
