package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the promotion for users
 */

@Entity
data class UserPromotionsModel(
        @PrimaryKey val customerId: String,
        val promotions: List<PromotionsModel> = emptyList(),
) : BaseModel(currentModelVersion = 1) {

    companion object {
        // NM   Unregistered (non-member)
        // U    Unregistered
        val PROMOTION_CODES_NEW = arrayOf("U", "NM")

        // IP   Registration In Progress
        // RE   Registered Some Earnings
        // RMA  Registered Max Achievement
        // RNP  Registered No Progress
        // RSP  Registered Some Progress
        val PROMOTION_CODES_REGISTERED = arrayOf("IP", "RE", "RMA", "RNP", "RSP")

        // PEMA Promotion Ended Max Achieve
        // PENE Promotion Ended No Earnings
        // PEPE Promotion Ended Some Earnings
        val PROMOTION_CODES_PAST = arrayOf("PEMA", "PENE", "PEPE")
        val ACHIEVED_PROMOTION_CODES = arrayOf("PEMA", "RMA")
        const val NEW_PROMOTION = "new_promotion"
        const val REGISTERED_PROMOTIONS = "registered_promotion"
        const val REGISTERED_PROMOTIONS_NOT_IN_PROGRESS = "registered_promotion_not_in_Progress"
        const val PAST_PROMOTION = "past_promotion"
        const val HURDLE_TYPE_CODE = "nights"
    }
}

data class PromotionsModel(
        val promotionId: String, // Unique id representing each promotion
        val customerId: String, // Rewards number
        val promotionName: String? = null, // Promotion name
        val promotionState: String, // For promotions states(N - New,R - Registered,P - Past)
        val hurdleBalance: Int = 0, // number of hurdles remaining when promotion is applied
        val hurdleAchieved: Int = 0, // number of hurdles achieved in promotion
        val isProgressTracked: Boolean? = null,
        val isEarningLimited: Boolean? = null,
        val isAutoRegistered: Boolean? = null,
        val titleText: String? = null, // Title of the promotion
        val pointsEarnedDescription: String? = null, // Description of Points earned by promotion
        val pointsEarned: Int = 0, // Points earned by promotion
        val pointsEarnedType: String? = null,
        val goalText: String? = null, // Description about the goals of the promotion
        val hurdleCode: String? = null,
        val termsAndConditions: String? = null,
        val description: String? = null, // Description about the promotion
        val maxHurdle: Short = 0, // maximum number of hurdles
        val imageUrl: String? = null, // Image URL
        val imageAlternateText: String? = null,
        val endDate: String? = null,
        val promotionType: String? = null,
        val offerHurdleTypeDescription: String? = null,
        val shortDescription: String? = null,
        val maxDescription: String? = null,
        val offersMaximumHurdle: Int = 0,
        val bonusEliteNightsEarned: Int = 0
)

/*
  Check if the promotion is new
*/
fun String.isNewPromotion() = UserPromotionsModel.PROMOTION_CODES_NEW.contains(this)

/*
  Check if the promotion is registered
*/
fun String.isRegisteredPromotion() = UserPromotionsModel.PROMOTION_CODES_REGISTERED.contains(this)

/*
  Check if the promotion is achieved
*/
fun String.isRegisteredPromotionAchieved() = UserPromotionsModel.ACHIEVED_PROMOTION_CODES.contains(
        this
)

/*
  Check if the promotion is past
*/
fun String.isPastPromotion() = UserPromotionsModel.PROMOTION_CODES_PAST.contains(this)

/*
  Check if the promotion is registered in progress
 */
fun String.isRegisteredInProgressPromotion() = UserPromotionsModel.REGISTERED_PROMOTIONS == this

/*
  Check if the promotion is registered not in progress
 */
fun String.isRegisteredNotInProgressPromotion() =
        UserPromotionsModel.REGISTERED_PROMOTIONS_NOT_IN_PROGRESS == this

/*
  Check if the promotion is past
 */
fun String.isPastPromotions() = UserPromotionsModel.PAST_PROMOTION == this

/*
  Check if the promotion is new
 */
fun String.isNewPromotions() = UserPromotionsModel.NEW_PROMOTION == this

fun List<PromotionsModel>.getNewPromotions() =
        this.filter { it.promotionType?.isNewPromotions() == true }

fun List<PromotionsModel>.getRegisteredPromotions() =
        this.filter { it.promotionState.isRegisteredPromotion() }
