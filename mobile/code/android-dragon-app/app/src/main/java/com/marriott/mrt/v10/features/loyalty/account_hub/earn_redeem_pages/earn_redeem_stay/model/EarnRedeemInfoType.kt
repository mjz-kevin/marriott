package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model.adapter_model.EarnRedeemHowtoBookTileItem

private const val KEY_CASH_POINTS = "cashAndPoints"
private const val KEY_POINT_SAVERS = "pointSavers"
private const val KEY_STAY_MORE_PAY_LESS = "stayMorePayLess"

/**
 * Enum representing different types of Earn Redeem Stay Points Offer.
 *
 * @property offerTag The offerTag from EarnRedeemStaysHeroItem.
 * @property title The string resource ID for Stay points bottom sheet title.
 * @property subtitle The string resource ID for Stay points bottom sheet subtitle.
 * @property iconRes The drawable resource ID for Stay points bottom sheet image.
 * @property howToBookItems The list for Stay points bottom sheet how to book details.
 */
enum class EarnRedeemInfoType(
        val offerTag: String,
        @StringRes val title: Int,
        @StringRes val subtitle: Int,
        @DrawableRes val iconRes: Int,
        val howToBookItems: List<GenericItem>
) {
    CASH_POINTS(
            offerTag = KEY_CASH_POINTS,
            title = R.string.EARN_STAY_CASH_POINTS_TITLE,
            subtitle = R.string.EARN_STAY_CASH_POINTS_SUBTITLE,
            iconRes = R.drawable.ic_cash_and_points_10,
            howToBookItems = listOf(
                    EarnRedeemHowtoBookTileItem(
                            textRes = R.string.EARN_STAY_CASH_POINTS_HOW_TO_BOOK_OPTION_ONE
                    ),
                    EarnRedeemHowtoBookTileItem(
                            textRes = R.string.EARN_STAY_CASH_POINTS_HOW_TO_BOOK_OPTION_TWO
                    ),
                    EarnRedeemHowtoBookTileItem(
                            textRes = R.string.EARN_STAY_CASH_POINTS_HOW_TO_BOOK_OPTION_THREE
                    )
            )
    ),
    POINT_SAVERS(
            offerTag = KEY_POINT_SAVERS,
            title = R.string.EARN_STAY_POINT_SAVERS_TITLE,
            subtitle = R.string.EARN_STAY_POINT_SAVERS_SUBTITLE,
            iconRes = R.drawable.ic_point_savers_10,
            howToBookItems = listOf(
                    EarnRedeemHowtoBookTileItem(
                            textRes = R.string.EARN_STAY_CASH_POINTS_HOW_TO_BOOK_OPTION_ONE,
                    ),
                    EarnRedeemHowtoBookTileItem(
                            textRes = R.string.EARN_STAY_CASH_POINTS_HOW_TO_BOOK_OPTION_TWO,
                    ),
                    EarnRedeemHowtoBookTileItem(
                            textRes = R.string.EARN_STAY_CASH_POINTS_HOW_TO_BOOK_OPTION_THREE,
                    )
            )
    ),
    STAY_MORE_PAY_LESS(
            offerTag = KEY_STAY_MORE_PAY_LESS,
            title = R.string.EARN_STAY_STAY_MORE_PAY_LESS_TITLE,
            subtitle = R.string.EARN_STAY_STAY_MORE_PAY_LESS_SUBTITLE,
            iconRes = R.drawable.ic_stay_more_pay_less_10,
            howToBookItems = listOf(
                    EarnRedeemHowtoBookTileItem(
                            textRes = R.string.EARN_STAY_STAY_MORE_PAY_LESS_HOW_TO_BOOK_OPTION,
                            shouldShowBullet = false
                    )
            )
    );

    companion object {
        /**
         * Finds the [EarnRedeemInfoType] based on the given String resource ID of the offerTag.
         * @param offerTag The offerTag from EarnRedeemStaysHeroItem.
         * @return The matching [EarnRedeemInfoType] if found, otherwise `null`.
         */
        fun typeByOfferTag(offerTag: String): EarnRedeemInfoType? {
            return entries.find { it.offerTag == offerTag }
        }
    }
}
