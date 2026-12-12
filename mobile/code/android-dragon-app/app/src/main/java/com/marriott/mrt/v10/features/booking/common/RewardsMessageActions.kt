package com.marriott.mrt.v10.features.booking.common

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first

/**
 * Rewards message utils is a help class to handle
 * the business logic behind Free night awards
 *
 */
class RewardsMessageUtils(
        val authManager: AuthManager,
        val userRepository: UserRepository,
        val bookingRepository: BookingRepository,
        val featureFlagRepository: FeatureFlagRepository,
        val configRepository: ConfigRepository
) : RewardsMessageActions {

    private val booking = bookingRepository.booking()
    private val rewardsInfoModel =
            userRepository.rewards.observeUser().filterTerminalValues().distinctUntilChanged()

    /**
     * Get review res messages returns a [MessageScenario]
     * enum to allow the consumer to determine what messaging
     * to use based on the enum.
     *
     * The user has the option to purchase points online
     * to continue the booking (not enough points or FNAs) as well as use FNAs if applicable.
     *
     * @param grandTotalPoints - point total cost for booking
     * @param eligibleFNAs - list of user's FNAs eligible for booking
     * @param totalPointsCostWithCerts - cost of reservation with all eligible certs applied will be zero if no certs are present
     * @return [MessageScenario]
     */
    override suspend fun getReviewResMessages(
            grandTotalPoints: Int,
            eligibleFNAs: Int,
            totalPointsCostWithCerts: Int
    ): MessageScenario {
        val booking = booking.first()
        val pointsBalance: Int = rewardsInfoModel.first().value()?.availablePoints.getOrDefault()
        val numberOfTotalFNAs =
                rewardsInfoModel.first().value()?.certificates?.details?.size.getOrDefault()
        val isFNAFlagEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.FREE_NIGHT_AWARDS)
        val isMultiRoom = booking.search.isMultiRoom()
        val isCashAndPointsReservation = booking.isBookingWithCashAndPoints()
        val isRedemptionPointsUpgradeReservation = booking.isBookingRedemptionWithPointsUpgrade()

        val hasEnoughPoints = pointsBalance >= grandTotalPoints
        // do not allow FNAs for multi room bookings, cash and points, points with points upgrade reservations and if flag is disabled
        val canUseFNAs = isFNAFlagEnabled && !isMultiRoom && !isCashAndPointsReservation &&
                !isRedemptionPointsUpgradeReservation
        val hasFNAs = numberOfTotalFNAs > 0 && canUseFNAs
        val hasEligibleFNAs = eligibleFNAs > 0 && canUseFNAs
        val hasEnoughEligibleFNAs = pointsBalance >= totalPointsCostWithCerts

        return when {
            !hasFNAs && hasEnoughPoints -> MessageScenario.POINTS_NO_FNAS // 1
            !hasFNAs && !hasEnoughPoints -> MessageScenario.NO_POINTS_NO_FNAS_PURCHASE_POINTS // 4
            hasFNAs && hasEnoughPoints && hasEligibleFNAs -> MessageScenario.POINTS_ELIGIBLE_FNAS // 3
            hasFNAs && hasEnoughPoints && !hasEligibleFNAs -> MessageScenario.POINTS_NO_ELIGIBLE_FNAS // 2
            hasFNAs && !hasEnoughPoints && hasEnoughEligibleFNAs -> MessageScenario.NO_POINTS_ELIGIBLE_FNAS_PURCHASE_POINTS // 5
            hasFNAs && !hasEnoughPoints && !hasEnoughEligibleFNAs -> MessageScenario.NO_POINTS_NO_ELIGIBLE_FNAS_PURCHASE_POINTS // 6
            else -> MessageScenario.NOT_BOOKING_WITH_POINTS // just in case
        }
    }

    /**
     * Get messages returns a Pair with the user's points balance and FNA balance, if relevant.
     *
     * @param isPointsSearch default as true, means user can always get points&FNA pair if log in.
     *
     * @return Pair<Int, Int?>? -- will be null if user is NOT searching with points, if the user
     * is not signed in, or the user rewards model is null.
     *      1) points balance (can be zero)
     *      2) FNA balance, if any, otherwise null
     */
    override suspend fun getPointsFNAMessages(isPointsSearch: Boolean): Pair<Int, Int?>? {
        return authManager.customerId?.let {
            return rewardsInfoModel.first().value()
                    ?.let { rewards -> // only show points/FNA messaging when there is a value
                        val pointsBalance = rewards.availablePoints
                        val numberOfTotalFNAs = rewards.certificates?.details?.size
                        val isFNAFlagEnabled = featureFlagRepository.isFlagEnabled(
                                FeatureFlagEntry.FREE_NIGHT_AWARDS
                        )

                        // do NOT display FNA balance if flag is disabled
                        val hasFNAs = numberOfTotalFNAs.isGreaterThan(0) == true && isFNAFlagEnabled
                        when {
                            hasFNAs && isPointsSearch -> Pair(pointsBalance, numberOfTotalFNAs)
                            !hasFNAs && isPointsSearch -> Pair(pointsBalance, null)
                            else -> null
                        }
                    }
        }
    }
}

interface RewardsMessageActions {
    suspend fun getReviewResMessages(
            grandTotalPoints: Int,
            eligibleFNAs: Int,
            totalPointsCostWithCerts: Int
    ): MessageScenario

    suspend fun getPointsFNAMessages(isPointsSearch: Boolean = true): Pair<Int, Int?>?
}

/**
 * Enum class to define the supported the different Free Night Award use cases.
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329548392/FNA+Message+Scenarios
 *
 * POINTS = has enough points
 * NO_POINTS = not enough points
 *
 * ELIGIBLE_FNAS = user has enough eligible free night awards for each night of the stay
 * NO_ELIGIBLE_FNAS = user does NOT have enough eligible free night awards to cover each night of the stay
 * NO_FNAS = user has no available free night awards
 *
 * PURCHASE_POINTS = allow user to purchase points if user doesn't have enough points and/or doesn't use
 * eligible FNAs
 *
 * @property isPoints boolean if points booking
 * @property purchasePoints boolean used to show user the option to buy points
 * @property hasEnoughPoints boolean if the user has enough points to cover the entire reservation
 * @property hasEnoughEligibleFNAs boolean if the user has enough FNAs to cover total number of nights for reservation
 * @property canBook boolean if the user is even able to book in this scenario - hard stop
 * @property pointsMessageResId res Id for the points message to display for the message scenario if available
 * @property fnaMessageResId res Id for the fna message to display for the message scenario if available
 */
enum class MessageScenario(
        val isPoints: Boolean = true,
        val purchasePoints: Boolean = false,
        val hasEnoughPoints: Boolean = false,
        val hasEnoughEligibleFNAs: Boolean = false,
        val canBook: Boolean = true,
        @StringRes val pointsMessageResId: Int? = null,
        @StringRes val fnaMessageResId: Int? = null,
) {
    NOT_BOOKING_WITH_POINTS(isPoints = false),
    POINTS_NO_FNAS(hasEnoughPoints = true, pointsMessageResId = R.string.POINTS_BALANCE_TITLE), // 1
    POINTS_NO_ELIGIBLE_FNAS(
            hasEnoughPoints = true,
            pointsMessageResId = R.string.POINTS_BALANCE_TITLE,
            fnaMessageResId = R.string.RESERVATION_REVIEW_FREE_NIGHT_NOT_ELIGIBLE_TEXT
    ), // 2
    POINTS_ELIGIBLE_FNAS(
            hasEnoughPoints = true,
            hasEnoughEligibleFNAs = true,
            pointsMessageResId = R.string.POINTS_BALANCE_TITLE,
            fnaMessageResId = R.plurals.FREE_NIGHT_AWARD_ELIGIBLE_TEXT
    ), // 3
    NO_POINTS_NO_FNAS_PURCHASE_POINTS(
            purchasePoints = true,
            pointsMessageResId = R.string.POINTS_PURCHASED_POINTS_MESSAGE
    ), // 4
    NO_POINTS_ELIGIBLE_FNAS_PURCHASE_POINTS(
            purchasePoints = true,
            hasEnoughEligibleFNAs = true,
            pointsMessageResId = R.string.POINTS_MUST_USE_FNA_OR_PURCHASED_POINTS_MESSAGE,
            fnaMessageResId = R.plurals.FREE_NIGHT_AWARD_ELIGIBLE_TEXT
    ), // 5
    NO_POINTS_NO_ELIGIBLE_FNAS_PURCHASE_POINTS(
            purchasePoints = true,
            pointsMessageResId = R.string.POINTS_PURCHASED_POINTS_MESSAGE,
            fnaMessageResId = R.string.RESERVATION_REVIEW_FREE_NIGHT_NOT_ELIGIBLE_TEXT
    ); // 6

    /**
     * method used to the get the FNA message for a scenario if a [fnaMessageResId]
     * is present
     *
     * @param awardCount - amount of eligible FNAs available
     * @param contentResolver - resolver to get string from string resource
     */
    fun getFNAMessage(awardCount: Int, contentResolver: MRTContentResolver): String? =
            fnaMessageResId?.let {
                when (it) {
                    R.plurals.FREE_NIGHT_AWARD_ELIGIBLE_TEXT -> {
                        contentResolver.getQuantityString(
                                R.plurals.FREE_NIGHT_AWARD_ELIGIBLE_TEXT,
                                awardCount,
                                awardCount
                        )
                    }

                    else -> contentResolver.getString(it)
                }
            }
}
