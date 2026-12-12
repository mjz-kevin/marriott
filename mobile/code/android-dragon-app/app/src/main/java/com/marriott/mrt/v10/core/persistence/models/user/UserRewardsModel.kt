package com.marriott.mrt.v10.core.persistence.models.user

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.getTodayCalendar
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

/**
 * Data model holds the user's reward information
 */
@Entity
data class UserRewardsModel(
        @PrimaryKey val altCustomerId: String, // Rewards number
        @Deprecated("This field only supports elite levels up to platinum, use currentLevelType instead")
        val currentLevelCode: String, // Current single letter reward code
        @Deprecated("This field only supports elite levels up to platinum, use currentLevelTypeDescription instead")
        val currentLevelDescription: String, // current reward name
        @Deprecated("This field only supports elite levels up to platinum, use nextLevelTypeCode instead")
        val nextLevelCode: String, // Next level code
        @Deprecated("This field only supports elite levels up to platinum, use nextLevelTypeDescription instead")
        val nextLevelDescription: String, // Next level name
        val nextLifeTimeLevel: Int, //nextLife time Level
        val currentLevelType: String, // current level type
        val nextLevelTypeCode: String, // next level type
        val preferredEarnCurrencyCode: String, // E.g. "HP", or "MI"
        val preferredEarnCurrencyDescription: String, // E.g. "points", or "miles"
        val totalRevenue: Int, // total revenue
        val eliteNightsToRenewCurrent: Int, //Nights to renew Current Level
        val programCode: String, // Program type - SPG, Ritz , Marriott Rewards
        val isActive: Boolean, // Flag is to indicate if user is an active member
        val availablePoints: Int = 0, // total available points
        val rewardsSummaryYear: Int, // Rewards Summary Year
        val totalNightsThisYear: Int = 0, // Total Nights
        val stayNightsThisYear: Int, // Nights Stayed
        val paidNightsThisYear: Int, // Paid Nights
        val redemptionNightsThisYear: Int, // Redeemed Nights
        val enrollmentDate: String? = null, //Enrollment Date
        val totalNonStayNights: Int, //Total Non Night Stays
        val promotional: Int, //Promotions available
        val creditCardRewards: Int, //Credit Card rewards available
        val rewardsEvents: Int, // reward events available
        val eliteNightsToAchieveNext: Int, //nights to next Achievement
        val nightsRequired: Int, // nights Required
        val currentLevelTypeDescription: String, //Current level description
        val nextLevelTypeDescription: String, //next level type description
        var eliteLifetimeCode: String, //Elite lifetime code
        val totalLifeTimeNights: Int? = 0, // Total Lifetime Nights
        val rewardsNumber: String = "", // Reward Number
        val totalSNAPoints: Int = 0, // total SNA points
        val totalFNCPoints: Int? = 0, // total FNC points
        val nextLifeTimeLevelNights: Int? = 0,
        val eliteTenure: EliteTenure?,
        val eliteLifeTimeLevelCode: String? = "",
        val eliteLifeTimeLevelDescription: String? = "",
        val eliteLifeTimeLevel: String? = "",
        val nightsForNextLevel: Int = 0,
        val availableSNA: AvailableOrExpired?,
        val expiredSNA: AvailableOrExpired?,
        val expiredDate: String?, // backend api date format: 2025-06-19
        val lastQualifyingActivityDate: String?,
        val certificates: FreeNightsCertificates? = null,
        val partner: Partner?, // airline partner
        val vistanaPointsExpired: Boolean? = false,
        val achieveLevelReasonCode: String
) : BaseModel(currentModelVersion = 1)

data class EliteTenure(
        val tenureDetailsList: List<TenureDetails?>?
)

data class TenureDetails(
        val years: Int = 0,
        val code: String = "",
        val description: String = ""
)

data class AvailableOrExpired(
        val count: Int? = 0,
        val details: List<Details>? = emptyList()
)

data class Details(
        val count: Int? = 0,
        val issueDate: String? = null,
        val expirationDate: String? = null
)

data class FreeNightsCertificates(
        val details: List<FreeNightAwardModel> = emptyList()
)

data class Partner(
        val account: String? = null,
        val code: String? = null,
        val preferred: Boolean? = false
)

/**
 * Returns the member level description
 */
fun UserRewardsModel.getMemberLevelDescription() = when (currentLevelCode) {
    RewardLevelTypes.LevelCode.BASIC -> RewardLevelTypes.LevelDescription.BASIC
    RewardLevelTypes.LevelCode.SILVER -> RewardLevelTypes.LevelDescription.SILVER
    RewardLevelTypes.LevelCode.GOLD -> RewardLevelTypes.LevelDescription.GOLD
    RewardLevelTypes.LevelCode.PLATINUM -> {
        when {
            RewardLevelTypes.isTitanium(
                    currentLevelType
            ) -> RewardLevelTypes.LevelDescription.TITANIUM

            RewardLevelTypes.isAmbassador(
                    currentLevelType
            ) -> RewardLevelTypes.LevelDescription.AMBASSADOR

            else -> RewardLevelTypes.LevelDescription.PLATINUM
        }
    }

    else -> ""
}

/**
 * Returns the number of days since joining.
 * This returns 1 if the current date is the same date as the join date.
 *
 * @param dateResolver parser to parse enrollmentDate
 * @return the number of days since joining. if current date is the same as join date, then returns 1
 */
fun UserRewardsModel.daysSinceJoining(dateResolver: MRTDateResolver): Int {
    return enrollmentDate?.let {
        dateResolver.stringToCalendar(it)?.calculateNumberOfNights(getTodayCalendar())
    }.getOrDefault(0)
}

/**
 * Returns the number of days since joining.
 * This returns 0 if the current date is the same date as the join date.
 *
 * @return the number of days since joining
 */
fun UserRewardsModel.daysSinceJoiningFromZero(): Int {
    val dateTimeFormatters = listOf(
            DateTimeFormatter.ofPattern(MRTDateResolverImpl.API_DATE_FORMAT),
            DateTimeFormatter.ISO_OFFSET_DATE
    )

    val startDate = enrollmentDate.getOrDefault()
    dateTimeFormatters.forEach { dateTimeFormatter ->
        try {
            val startDateTime = LocalDate.parse(
                    startDate,
                    dateTimeFormatter
            )
            val endDateTime = LocalDate.now()

            return ChronoUnit.DAYS.between(startDateTime, endDateTime).toInt()
        } catch (e: DateTimeParseException) {
            // this will not print a pretty value because the datetime pattern is not retained
            // if an error appears in Embrace, we will need to reconstruct the pattern
            val dateTimeFormatterString = dateTimeFormatter.toString()
            val errorMessage = "enrollmentDate#$dateTimeFormatterString"

            CrashReporter.logWarning(
                    title = "DTPE enrollmentDate Error",
                    properties = mapOf(
                            "EventName" to "dateTimeParseException#daysSinceJoiningFromZero",
                            "errorMessage" to errorMessage
                    )
            )
        }
    }
    return 0
}

/**
 * This method will return drawable based on Rewards level
 */
@DrawableRes
fun UserRewardsModel.getAccountMemberGradient() = when (currentLevelType) {
    RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
    RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
    RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER -> R.drawable.bg_account_tab_redesign_gradient_silver_10

    RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
    RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER,
    RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER -> R.drawable.bg_account_tab_redesign_gradient_gold_10

    RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
    RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER,
    RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER -> R.drawable.bg_account_tab_redesign_gradient_platinum_10

    RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER,
    RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER,
    RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.bg_account_tab_redesign_gradient_titanium_10

    RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER,
    RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.drawable.bg_account_tab_redesign_gradient_ambassador_10

    else -> R.drawable.bg_account_tab_redesign_gradient_member_10
}

/**
 * This method will return the correct gradient color for the new profile hub screen
 *
 * @return Int drawable value
 */
@DrawableRes
fun UserRewardsModel.getProfileHubGradient(): Int? =
        when (currentLevelType) {
            RewardLevelTypes.LevelType.BASIC_MRD_MEMBER,
            RewardLevelTypes.LevelType.BASIC_MGD_MEMBER -> R.drawable.bg_rewards_account_level_member_10

            RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER -> R.drawable.ic_silver_my_account_header_background_gradient_10

            RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER -> R.drawable.ic_gold_my_account_header_background_gradient_10

            RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER -> R.drawable.ic_platinum_my_account_header_background_gradient_10

            RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER,
            RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.ic_titanium_my_account_header_background_gradient_10

            RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.drawable.ic_ambassador_my_account_header_background_gradient_10

            else -> null
        }

/**
 * Returns the Elite level Drawable resource based on Reward Level Type
 *
 */
@DrawableRes
fun UserRewardsModel.getLifetimeStatusBadgeDrawable(): Int? =
        when (eliteLifetimeCode) {
            RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER -> R.drawable.ic_gold_lifetime_status_dot_10

            RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER -> R.drawable.ic_platinum_lifetime_status_dot_10

            RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.ic_titanium_lifetime_status_dot_10

            RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER -> R.drawable.ic_silver_lifetime_status_dot_10

            else -> null
        }

@RawRes
fun UserRewardsModel.getPointCentralLottieAnimRes(): Int =
        when (currentLevelType) {
            // Burst animation json file needs to added here for all elite level as soon as UX team ready to give it.
            RewardLevelTypes.LevelType.BASIC_MRD_MEMBER,
            RewardLevelTypes.LevelType.BASIC_MGD_MEMBER -> R.raw.burst_member

            RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER -> R.raw.burst_silver

            RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER -> R.raw.burst_gold

            RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER -> R.raw.burst_platinum

            RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER,
            RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.raw.burst_titanium

            RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.raw.burst_ambassador

            else -> Int.MIN_VALUE
        }

fun UserRewardsModel.getAccountHubDesignationDividerColor(): Int =
        when (currentLevelType) {
            RewardLevelTypes.LevelType.BASIC_MRD_MEMBER,
            RewardLevelTypes.LevelType.BASIC_MGD_MEMBER -> R.color.member_light

            RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER -> R.color.silver_light

            RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER -> R.color.gold_light

            RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
            RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER -> R.color.platinum_light

            RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER,
            RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.color.titanium_light

            RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.color.ambassador_light

            else -> R.color.member_light
        }
