package com.marriott.mrt.v10.features.loyalty.account_hub.common

import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isWithinRange
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.isSameLevelAndLifetimeStatus

/**
 * Class to return type of stretch message for RENEW or NEXT_LEVEL.
 */
object StretchMessageUtils {

    private const val NUM_OF_NIGHTS_FOR_RENEWAL_MAX = 5

    /**
     * Return the stretch messaging type.
     *
     * @param eliteNightsToAchieveNextLevel the number of elite nights needed to reach next level
     * @param eliteNightsToRenewCurrentLevel the number of elite nights needed to renew current level
     * @param currentLevel the current level of the member
     * @param eliteLifetimeLevel the elite lifetime level of the member
     * @param isStretchMessageEnabled the feature flag state
     * @return the stretch messaging type
     */
    fun getStretchMessagingType(
            eliteNightsToAchieveNextLevel: Int,
            eliteNightsToRenewCurrentLevel: Int,
            currentLevel: String,
            eliteLifetimeLevel: String,
            isStretchMessageEnabled: Boolean
    ): StretchMessageType {
        val isUserAmbassador = RewardLevelTypes.isAmbassador(currentLevel)
        val isUserTitanium = RewardLevelTypes.isTitanium(currentLevel)
        return when {
            isStretchMessageEnabled.not() || isUserAmbassador -> StretchMessageType.NONE

            isStretchMessageForRenewal(
                    numOfNights = eliteNightsToRenewCurrentLevel,
                    currentLevel = currentLevel,
                    eliteLifetimeLevel = eliteLifetimeLevel
            ) -> StretchMessageType.RENEWAL

            isStretchMessageForNextLevel(
                    numOfNights = eliteNightsToAchieveNextLevel,
                    isUserTitanium = isUserTitanium
            ) -> StretchMessageType.NEXT_LEVEL

            else -> StretchMessageType.NONE
        }
    }

    /**
     * Returns true if next level stretch messaging should be shown.
     *
     * @param numOfNights the number of nights
     * @param isUserTitanium if user level is Titanium
     *
     * @return true if number of nights is within stretch and user is not titanium
     */
    private fun isStretchMessageForNextLevel(numOfNights: Int, isUserTitanium: Boolean): Boolean {
        return isNightsWithinStretch(numOfNights) && isUserTitanium.not()
    }

    /**
     * Returns true if renewal stretch messaging should be shown.
     *
     * @param numOfNights the number of nights
     * @param currentLevel the member current level
     * @param eliteLifetimeLevel the member elite lifetime level
     *
     * @return true if number of nights is within stretch and member current level and lifetime is not the same
     */
    private fun isStretchMessageForRenewal(
            numOfNights: Int,
            currentLevel: String,
            eliteLifetimeLevel: String
    ): Boolean =
            isSameLevelAndLifetimeStatus(
                    currentLevelType = currentLevel,
                    eliteLifetimeCode = eliteLifetimeLevel
            ).not() && isNightsWithinStretch(numOfNights)

    /**
     * Returns true if the number of nights is within stretch.
     *
     * @param numOfNights the number of nights
     *
     * @return true if the number of nights is within stretch
     */
    private fun isNightsWithinStretch(numOfNights: Int): Boolean =
            numOfNights.isWithinRange(1, NUM_OF_NIGHTS_FOR_RENEWAL_MAX).getOrFalse()

    /**
     * The possible stretch messaging types.
     *
     * Renewal stretch messaging is shown for users who can renew their current level.
     * Next level stretch messaging is shown for users who can achieve the next level above.
     * None is for users who shall not be shown any stretch messaging.
     */
    enum class StretchMessageType {
        RENEWAL,
        NEXT_LEVEL,
        NONE
    }
}
