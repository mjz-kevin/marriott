package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EarnRedeemPartnerModel @Inject constructor() {

    /**
     * This function will return data for earn content for starbucks partner
     */
    fun getStarbucksPartnerData(): List<EarnRedeemPartnerData> =
            listOf(
                    EarnRedeemPartnerData(
                            icon = R.drawable.ic_earn_points_tile_icon,
                            title = R.string.EARN_REDEEM_STARBUCKS_EARN_MARRIOTT_POINT_HEADER,
                            subtitle = R.string.EARN_REDEEM_STARBUCKS_EARN_MARRIOTT_POINT_SUBTITLE
                    ),
                    EarnRedeemPartnerData(
                            icon = R.drawable.ic_gift_points_10,
                            title = R.string.EARN_REDEEM_STARBUCKS_EARN_STARS_HEADER,
                            subtitle = R.string.EARN_REDEEM_STARBUCKS_EARN_STARS_SUBTITLE
                    ),
                    EarnRedeemPartnerData(
                            icon = R.drawable.ic_cobrand_transfer_points_10,
                            title = R.string.EARN_REDEEM_STARBUCKS_TRANSFER_MARRIOTT_POINTS_HEADERS,
                            subtitle = R.string.EARN_REDEEM_STARBUCKS_TRANSFER_MARRIOTT_POINTS_SUBTITLE
                    )
            )

    fun getUberPartnerData(): List<EarnRedeemPartnerData> =
            listOf(
                    EarnRedeemPartnerData(
                        icon = R.drawable.ic_valet_10,
                        title = R.string.EARN_REDEEM_UBER_DESCRIPTION_HEADER,
                        subtitle = R.string.EARN_REDEEM_UBER_DESCRIPTION_BODY
                    ),
                    EarnRedeemPartnerData(
                        icon = R.drawable.ic_shopping_bag_10,
                        title = R.string.EARN_REDEEM_UBER_EATS_DESCRIPTION_HEADER,
                        subtitle = R.string.EARN_REDEEM_UBER_EATS_DESCRIPTION_BODY
                    )
            )

}

data class EarnRedeemPartnerData(
        @DrawableRes val icon: Int,
        @StringRes val title: Int? = null,
        @StringRes val subtitle: Int? = null
)

enum class EarnRedeemPartnerTypes {
    STARBUCKS,
    UBER
}
