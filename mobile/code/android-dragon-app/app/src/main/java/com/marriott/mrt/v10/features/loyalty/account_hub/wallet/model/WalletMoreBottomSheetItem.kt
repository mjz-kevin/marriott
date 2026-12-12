package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.network.services.config.response.ContentResponse

enum class WalletMoreBottomSheetItem(
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val textRes: Int,
    val key: String,
) {
    Redeem(
        iconRes = R.drawable.ic_gift_10,
        textRes = R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS,
        key = ContentResponse.KEY_LINK_POINT_CENTRAL_REDEEM_POINTS_URL,
    ),
    Earn(
        iconRes = R.drawable.ic_earn_points_tile_icon,
        textRes = R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS,
        key = ContentResponse.KEY_LINK_POINT_CENTRAL_EARN_POINTS_URL,
    ),
    Buy(
        iconRes = R.drawable.ic_earn_redeem_buy_points_10,
        textRes = R.string.ABOUT_REWARDS_REDEEM_POINTS_BUY_POINTS_TITLE_MI,
        key = ContentResponse.KEY_LINK_POINTS_PROGRAM_BUY_POINTS_WALLET,
    ),
    Gift(
        iconRes = R.drawable.ic_gift_points_10,
        textRes = R.string.EARN_REDEEM_GIFT_POINTS_TITLE,
        key = ContentResponse.KEY_LINK_POINTS_PROGRAM_GIFT_POINTS_WALLET,
    ),
    Transfer(
        iconRes = R.drawable.ic_earn_redeem_share_points_10,
        textRes = R.string.ACCOUNT_POINTS_CENTRAL_TRANSFER_POINTS,
        key = ContentResponse.KEY_LINK_REDEEM_POINTS_TRANSFER_POINTS_URL,
    ),
    Multiply(
        iconRes = R.drawable.ic_earn_points_tile_icon,
        textRes = R.string.EARN_REDEEM_MULTIPLY_POINTS_TITLE,
        key = ContentResponse.KEY_LINK_POINTS_PROGRAM_MULTIPLY_POINTS,
    ),
    Donate(
        iconRes = R.drawable.ic_earn_redeem_donate_points_10,
        textRes = R.string.EARN_REDEEM_DONATE_POINTS_TITLE,
        key = ContentResponse.KEY_LINK_REDEEM_POINTS_SHARE_DONATE_URL,
    ),
}
