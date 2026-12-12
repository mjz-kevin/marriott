package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.DateConverter
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.DateUtils.toDate
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import java.text.SimpleDateFormat
import java.time.format.DateTimeParseException
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Data model for user's account activity information.
 */
@Entity
data class UserAccountActivityModel(
        @PrimaryKey val customerId: String, // Rewards number
        val nightsThisYear: Int = 0,
        val monthlyBalances: List<MonthlyBalance> = emptyList(),
        val details: List<AccountActivityDetails> = emptyList()
) : BaseModel(currentModelVersion = 1) {

    /**
     * Returns the user's past trip details.
     */
    val pastTripDetails: List<AccountActivityDetails>
        get() = details.filter { d ->
            d.matchesTypeFilter(typeFilter = AccountActivityDetails.ACTIVITY_TYPE_STAY) &&
                    d.matchesDateFilter(dateFilter = AccountActivityDetails.DATE_TYPE_24_MONTHS)
        }

    override fun equals(other: Any?): Boolean {
        return other is UserAccountActivityModel &&
                other.hashCode() == this.hashCode() &&
                other.modelUpdateTime == this.modelUpdateTime
    }

    override fun hashCode(): Int {
        var result = customerId.hashCode()
        result = 31 * result + nightsThisYear
        result = 31 * result + monthlyBalances.hashCode()
        result = 31 * result + details.hashCode()
        return result
    }

    fun filterActivity(vararg typeFilters: AccountActivityType, dateFilter: AccountDateType?) =
            details.filter { details ->
                val isTypeMatch = run checkTypes@{
                    if (typeFilters.isEmpty()) {
                        true
                    } else {
                        typeFilters.forEach {
                            if (details.matchesTypeFilter(it)) {
                                return@checkTypes true
                            }
                        }
                        false
                    }
                }

                val isDateMatch = dateFilter?.let {
                    details.matchesDateFilter(dateFilter = it)
                } ?: true

                isTypeMatch && isDateMatch
            }

    /**
     * Formatted user account activity details
     * @return account activity details in "yyyy-MM-dd, pointsEarned, name" format
     */
    fun getFormattedAccountActivitySignal(): String {
        val latestActivityDetail = details.filter {
            it.pointsEarned > 0
        }.maxByOrNull {
            it.postDate.time
        }

        val formattedActivitySignal =
                try {
                    latestActivityDetail?.let {
                        "${
                            SimpleDateFormat(MRTDateResolverImpl.API_DATE_FORMAT, Locale.US).format(
                                    it.postDate
                            )
                        }, ${it.pointsEarned}, ${it.description}"
                    }.getOrDefault()
                } catch (ex: DateTimeParseException) {
                    TLogger.e("UserAccountActivityModel", ex.localizedMessage)
                    ""
                }
        return formattedActivitySignal
    }
}

data class MonthlyBalance(
        @TypeConverters(DateConverter::class)
        val startDate: Date?,
        @TypeConverters(DateConverter::class)
        val endDate: Date?,
        val pointsEarned: Int,
        val startingPointsBalance: Int,
        val endingPointsBalance: Int,
)

data class AccountActivityDetails(
        private val _startDate: Long,
        private val _endDate: Long?,
        private val _postDate: Long,
        val description: String = "",
        val pointsEarned: Int = 0,
        val propertyId: String? = null,
        val type: Type,
        val activity: LoyaltyActivity? = null,
        val awardActivity: LoyaltyAwardActivity? = null
) {
    val startDate = _startDate.toDate()
    val postDate = _postDate.toDate()
    val endDate = _endDate?.toDate()

    companion object {
        // Activity Types
        const val ACTIVITY_TYPE_ALL: AccountActivityType = "All Types"
        const val ACTIVITY_TYPE_REWARD: AccountActivityType = "RWD EVENT"
        const val ACTIVITY_TYPE_STAY: AccountActivityType = "Stay"
        const val ACTIVITY_TYPE_BONUS: AccountActivityType = "Bonus"
        const val ACTIVITY_TYPE_TRANSFER: AccountActivityType = "Transfer"
        const val ACTIVITY_TYPE_BADGE: AccountActivityType = "Badge"
        const val ACTIVITY_TYPE_OTHER: AccountActivityType = "Other"
        const val ACTIVITY_TYPE_ADDITIONS: AccountActivityType = "All Additions"
        const val ACTIVITY_TYPE_DEDUCTIONS: AccountActivityType = "All Deductions"
        const val ACTIVITY_TYPE_QUALIFYING: AccountActivityType = "All Qualifying"
        const val ACTIVITY_TYPE_AWARDS: AccountActivityType = "mrt_rewards"

        // Date Types
        const val DATE_TYPE_24_MONTHS: AccountDateType = "24 Months"
        const val DATE_TYPE_12_MONTHS: AccountDateType = "12 Months"
        const val DATE_TYPE_6_MONTHS: AccountDateType = "6 Months"
        const val DATE_TYPE_3_MONTHS: AccountDateType = "3 Months"
        const val DATE_TYPE_CURRENT_MONTH: AccountDateType = "Current Month"
        const val DATE_TYPE_CURRENT_YEAR: AccountDateType = "Current Year"

        const val PAST_12_MONTHS: Int = -12
        const val PAST_6_MONTHS: Int = -6
        const val PAST_3_MONTHS: Int = -3
    }

    data class LoyaltyActivity(
            val isQualifyingActivity: Boolean,
            val baseEarning: Int = 0,
            val eliteEarning: Int = 0,
            val extraEarning: Int = 0,
            val actions: List<Action>
    )

    data class LoyaltyAwardActivity(
            val count: Int = 0,
            val awardType: Type?,
            val awardActions: List<Type>
    )

    data class Action(
            val type: Type,
            val _actionDate: Long,
            val totalEarning: Int = 0
    ) {
        val actionDate = _actionDate.toDate()
    }

    data class Type(
            var code: String = "",
            val description: String = "",
    )

    fun matchesDateFilter(
            dateFilter: AccountDateType
    ): Boolean {
        val calendar = Calendar.getInstance()

        return when (dateFilter) {
            DATE_TYPE_12_MONTHS -> {
                calendar.add(Calendar.MONTH, PAST_12_MONTHS)
                startDate.after(calendar.time)
            }

            DATE_TYPE_6_MONTHS -> {
                calendar.add(Calendar.MONTH, PAST_6_MONTHS)
                startDate.after(calendar.time)
            }

            DATE_TYPE_3_MONTHS -> {
                calendar.add(Calendar.MONTH, PAST_3_MONTHS)
                startDate.after(calendar.time)
            }

            DATE_TYPE_CURRENT_MONTH -> {
                val currentYear = calendar.get(Calendar.YEAR)
                val currentMonth = calendar.get(Calendar.MONTH)
                calendar.time = startDate
                val activityYear = calendar.get(Calendar.YEAR)
                val activityMonth = calendar.get(Calendar.MONTH)
                (currentYear == activityYear && currentMonth == activityMonth)
            }

            DATE_TYPE_CURRENT_YEAR -> {
                val currentYear = calendar.get(Calendar.YEAR)
                calendar.time = startDate
                val activityYear = calendar.get(Calendar.YEAR)
                currentYear == activityYear
            }

            else -> true
        }
    }

    fun matchesTypeFilter(
            typeFilter: AccountActivityType
    ): Boolean {
        return when (typeFilter) {
            ACTIVITY_TYPE_REWARD,
            ACTIVITY_TYPE_STAY,
            ACTIVITY_TYPE_BONUS,
            ACTIVITY_TYPE_AWARDS,
            ACTIVITY_TYPE_TRANSFER,
            ACTIVITY_TYPE_BADGE,
            ACTIVITY_TYPE_OTHER -> {
                type.code.equals(typeFilter, true)
            }

            ACTIVITY_TYPE_ADDITIONS -> {
                pointsEarned > 0
            }

            ACTIVITY_TYPE_DEDUCTIONS -> {
                pointsEarned < 0
            }

            ACTIVITY_TYPE_QUALIFYING -> {
                activity?.isQualifyingActivity.getOrDefault()
            }

            else -> true
        }
    }
}

typealias AccountDateType = String
typealias AccountActivityType = String
