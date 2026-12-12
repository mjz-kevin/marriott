package com.marriott.mrt.v10.core.persistence.models.flexible_lineup

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox

/**
 * Model class for Flexible Lineup response from Target.
 * @param lineup List of Flexible Lineup items.
 * @param customerId Customer Id
 * @param analyticsCategory displayed with page load analytics, used to track lineup encounters
 */
@Entity
data class FlexibleLineupModel(
        @PrimaryKey val customerId: String,
        val lineup: List<LineupData> = emptyList(),
        val analyticsCategory: String = "",
) : BaseModel(currentModelVersion = 2) {

    /**
     * Lineup data
     *
     * @property layoutHint which layout to display
     * @property laneTitle the optional title to display for the specific lineup
     * @constructor Create empty Lineup data
     */
    data class LineupData(
            val layoutHint: String,
            val laneTitle: String?
    )
}

/**
 * Enum class for Flexible Lineup items. This enum class is used to map the Flexible Lineup items
 * to the Target Mboxes, if they exist.
 * @param value The value of the Flexible Lineup item as returned by Target. The possible values
 * are predefined by Target.
 * @param targetMbox The Target Mbox to which the Flexible Lineup item maps. If the item does not
 * have an associated Mbox, like recentlyViewed, this parameter is null.
 */
enum class FlexibleLineupItem(val value: String, val targetMbox: TargetMbox.Home? = null) {
    PROMO_CENTRAL("promoCentral"),
    DESTINATIONS("destinations", TargetMbox.Home.TARGET_KEY_HOME_DESTINATION),
    FOOD_AND_BEVERAGE("foodAndBeverage", TargetMbox.Home.TARGET_KEY_HOME_FNB),
    PROMOTIONS_EXPLORE("promotionsExplore", TargetMbox.Home.TARGET_KEY_HOME_PROMOTION_EXPLORE),
    PRIMARY_OFFERS("primaryOffers"),
    RECENTLY_VIEWED("recentlyViewed")
}
