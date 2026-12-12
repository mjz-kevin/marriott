package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardLevelDescription

/**
 * This object is responsible for the nights detail stretch message, icons and labels
 *
 * The order of these when statements matter for all of these functions
 */
object NightsDetailStretchMessageUtils {

    /**
     * Get the stretch message that is used in the nights detail
     */
    @Suppress("LongParameterList")
    fun getNightsDetailStretchMessage(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            currentLevelCode: String,
            nextLevelTypeDescription: String,
            customerRevenueToAmbassador: Int,
            eliteLifetimeCode: String,
            contentResolver: MRTContentResolver
    ): String =
            if (
                RewardLevelTypes.isAmbassador(currentLevelCode) || (
                        RewardLevelTypes.isTitanium(
                                currentLevelCode
                        ) && nightsToRenewCurrentLevel == 0
                        )
            ) {
                getAmbassadorNightsDetailStretchMessage(
                        nightsToRenewCurrentLevel = nightsToRenewCurrentLevel,
                        nightsToAchieveNextLevel = nightsToAchieveNextLevel,
                        currentLevelTypeDescription = currentLevelTypeDescription,
                        nextLevelTypeDescription = nextLevelTypeDescription,
                        customerRevenueToAmbassador = customerRevenueToAmbassador,
                        eliteLifetimeCode = eliteLifetimeCode,
                        contentResolver = contentResolver
                )
            } else {
                getNightsDetailStretchMessage(
                        nightsToRenewCurrentLevel = nightsToRenewCurrentLevel,
                        nightsToAchieveNextLevel = nightsToAchieveNextLevel,
                        currentLevelTypeDescription = currentLevelTypeDescription,
                        nextLevelTypeDescription = nextLevelTypeDescription,
                        eliteLifetimeCode = eliteLifetimeCode,
                        contentResolver = contentResolver
                )
            }

    /**
     * Get the status label for stretch message
     */
    @Suppress("LongParameterList")
    fun getRenewalStatusLabel(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            eliteLifetimeCode: String,
            customerRevenueToAmbassador: Int,
            currentLevelCode: String,
            contentResolver: MRTContentResolver
    ) = if (RewardLevelTypes.isAmbassador(currentLevelCode) ||
        (RewardLevelTypes.isTitanium(currentLevelCode) && nightsToRenewCurrentLevel == 0)
    ) {
        getAmbassadorRenewalStatusLabel(
                nightsToRenewCurrentLevel = nightsToRenewCurrentLevel,
                nightsToAchieveNextLevel = nightsToAchieveNextLevel,
                currentLevelTypeDescription = currentLevelTypeDescription,
                nextLevelTypeDescription = nextLevelTypeDescription,
                eliteLifetimeCode = eliteLifetimeCode,
                customerRevenueToAmbassador = customerRevenueToAmbassador,
                contentResolver = contentResolver
        )
    } else {
        getRenewalStatusLabel(
                nightsToRenewCurrentLevel = nightsToRenewCurrentLevel,
                nightsToAchieveNextLevel = nightsToAchieveNextLevel,
                currentLevelTypeDescription = currentLevelTypeDescription,
                nextLevelTypeDescription = nextLevelTypeDescription,
                eliteLifetimeCode = eliteLifetimeCode,
                contentResolver = contentResolver
        )
    }

    /**
     * Get the status icon used in the stretch message
     */
    @Suppress("LongParameterList")
    fun getRenewalStatusIcon(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            eliteLifetimeCode: String,
            customerRevenueToAmbassador: Int,
            currentLevelCode: String
    ) = if (RewardLevelTypes.isAmbassador(currentLevelCode) ||
        (RewardLevelTypes.isTitanium(currentLevelCode) && nightsToRenewCurrentLevel == 0)
    ) {
        getAmbassadorRenewalStatusIcon(
                nightsToRenewCurrentLevel = nightsToRenewCurrentLevel,
                nightsToAchieveNextLevel = nightsToAchieveNextLevel,
                currentLevelTypeDescription = currentLevelTypeDescription,
                nextLevelTypeDescription = nextLevelTypeDescription,
                eliteLifetimeCode = eliteLifetimeCode,
                customerRevenueToAmbassador = customerRevenueToAmbassador,
        )
    } else {
        getRenewalStatusIcon(
                nightsToRenewCurrentLevel = nightsToRenewCurrentLevel,
                nightsToAchieveNextLevel = nightsToAchieveNextLevel,
                currentLevelTypeDescription = currentLevelTypeDescription,
                nextLevelTypeDescription = nextLevelTypeDescription,
                eliteLifetimeCode = eliteLifetimeCode
        )
    }

    /**
     * Get the level code used for navigation to the benefits page
     */
    @Suppress("LongParameterList")
    fun getBenefitsPageNavigationCode(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            customerRevenueToAmbassador: Int,
            currentLevelCode: String,
            nextLevelTypeCode: String,
            eliteLifetimeCode: String,
    ): String = if (RewardLevelTypes.isAmbassador(currentLevelCode) ||
        (RewardLevelTypes.isTitanium(currentLevelCode) && nightsToRenewCurrentLevel == 0)
    ) {
        getAmbassadorBenefitsPageNavigationCode(
                nightsToRenewCurrentLevel = nightsToRenewCurrentLevel,
                nightsToAchieveNextLevel = nightsToAchieveNextLevel,
                currentLevelTypeDescription = currentLevelTypeDescription,
                nextLevelTypeDescription = nextLevelTypeDescription,
                eliteLifetimeCode = eliteLifetimeCode,
                currentLevelCode = currentLevelCode,
                nextLevelTypeCode = nextLevelTypeCode,
                customerRevenueToAmbassador = customerRevenueToAmbassador,
        )
    } else {
        getBenefitsPageNavigationCode(
                nightsToRenewCurrentLevel = nightsToRenewCurrentLevel,
                nightsToAchieveNextLevel = nightsToAchieveNextLevel,
                currentLevelTypeDescription = currentLevelTypeDescription,
                nextLevelTypeDescription = nextLevelTypeDescription,
                eliteLifetimeCode = eliteLifetimeCode,
                currentLevelCode = currentLevelCode,
                nextLevelTypeCode = nextLevelTypeCode
        )
    }

    /**
     * Get the correct level code for when navigating to the benefits page
     */
    @Suppress("LongParameterList")
    private fun getAmbassadorBenefitsPageNavigationCode(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            customerRevenueToAmbassador: Int,
            currentLevelCode: String,
            nextLevelTypeCode: String,
            eliteLifetimeCode: String,
    ): String = when {
        isAchievingAmbassador(
                nextLevelTypeDescription,
                nightsToAchieveNextLevel,
                customerRevenueToAmbassador
        ) -> {
            nextLevelTypeCode
        }

        isAmbassadorRenewingCurrentLevel(
                currentLevelTypeDescription,
                nightsToRenewCurrentLevel,
                customerRevenueToAmbassador,
                eliteLifetimeCode
        ) -> {
            currentLevelCode
        }

        else -> {
            currentLevelCode
        }
    }

    private fun getBenefitsPageNavigationCode(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            currentLevelCode: String,
            nextLevelTypeCode: String,
            eliteLifetimeCode: String,
    ): String = when {
        isRenewingCurrentLevel(
                currentLevelTypeDescription,
                nightsToRenewCurrentLevel,
                eliteLifetimeCode
        ) -> {
            currentLevelCode
        }

        isAchievingNextLevel(
                nextLevelTypeDescription,
                nightsToAchieveNextLevel
        ) -> {
            nextLevelTypeCode
        }

        else -> {
            currentLevelCode
        }
    }

    private fun getAmbassadorRenewalStatusLabel(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            eliteLifetimeCode: String,
            customerRevenueToAmbassador: Int,
            contentResolver: MRTContentResolver
    ) =
            when {
                isAchievingAmbassador(
                        nextLevelTypeDescription,
                        nightsToAchieveNextLevel,
                        customerRevenueToAmbassador
                ) -> {
                    contentResolver.getString(
                            R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
                    )
                }

                isAmbassadorRenewingCurrentLevel(
                        currentLevelTypeDescription,
                        nightsToRenewCurrentLevel,
                        customerRevenueToAmbassador,
                        eliteLifetimeCode
                ) -> {
                    contentResolver.getString(
                            R.string.NIGHTS_DETAIL_CONTINUE_AS_LABEL,
                            currentLevelTypeDescription
                    )
                }

                else -> {
                    contentResolver.getString(
                            R.string.NIGHTS_DETAIL_CONGRATULATIONS_LABEL,
                            currentLevelTypeDescription
                    )
                }
            }

    private fun getRenewalStatusLabel(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            eliteLifetimeCode: String,
            contentResolver: MRTContentResolver
    ) =
            when {
                isRenewingCurrentLevel(
                        currentLevelTypeDescription,
                        nightsToRenewCurrentLevel,
                        eliteLifetimeCode
                ) -> {
                    contentResolver.getString(
                            R.string.NIGHTS_DETAIL_CONTINUE_AS_LABEL,
                            currentLevelTypeDescription
                    )
                }

                isAchievingNextLevel(
                        nextLevelTypeDescription,
                        nightsToAchieveNextLevel
                ) -> {
                    contentResolver.getString(
                            R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
                    )
                }

                else -> {
                    contentResolver.getString(
                            R.string.NIGHTS_DETAIL_CONGRATULATIONS_LABEL,
                            currentLevelTypeDescription
                    )
                }
            }

    private fun getAmbassadorRenewalStatusIcon(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            eliteLifetimeCode: String,
            customerRevenueToAmbassador: Int
    ) = when {
        isAchievingAmbassador(
                nextLevelTypeDescription,
                nightsToAchieveNextLevel,
                customerRevenueToAmbassador
        ) -> {
            R.drawable.ic_next_level_generic_10
        }

        isAmbassadorRenewingCurrentLevel(
                currentLevelTypeDescription,
                nightsToRenewCurrentLevel,
                customerRevenueToAmbassador,
                eliteLifetimeCode
        ) -> {
            R.drawable.ic_next_level_renew_10
        }

        else -> {
            R.drawable.ic_my_account_promotion_achieved_10
        }
    }

    private fun getRenewalStatusIcon(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            eliteLifetimeCode: String,
    ) = when {
        isRenewingCurrentLevel(
                currentLevelTypeDescription,
                nightsToRenewCurrentLevel,
                eliteLifetimeCode
        ) -> {
            R.drawable.ic_next_level_renew_10
        }

        isAchievingNextLevel(
                nextLevelTypeDescription,
                nightsToAchieveNextLevel
        ) -> {
            R.drawable.ic_next_level_generic_10
        }

        else -> {
            R.drawable.ic_my_account_promotion_achieved_10
        }
    }

    /**
     * This function handles the stretch message for either when a user
     * is an ambassador or a titanium user that should see the amb achiever message
     */
    private fun getAmbassadorNightsDetailStretchMessage(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            customerRevenueToAmbassador: Int,
            eliteLifetimeCode: String,
            contentResolver: MRTContentResolver
    ): String =
            when {
                isAchievingAmbassador(
                        nextLevelTypeDescription,
                        nightsToAchieveNextLevel,
                        customerRevenueToAmbassador
                ) -> {
                    contentResolver.getString(
                            R.string.AMBASSADOR_NIGHTS_AND_DOLLARS_TO,
                            nightsToAchieveNextLevel,
                            customerRevenueToAmbassador
                    )
                }

                isAmbassadorRenewingCurrentLevel(
                        currentLevelTypeDescription,
                        nightsToRenewCurrentLevel,
                        customerRevenueToAmbassador,
                        eliteLifetimeCode
                ) -> {
                    contentResolver.getString(
                            R.string.REWARDS_PAGE_RENEW_AMBASSADOR,
                            nightsToRenewCurrentLevel,
                            customerRevenueToAmbassador
                    )
                }

                else -> {
                    contentResolver.getString(
                            R.string.NIGHTS_DETAIL_CONGRATULATIONS_DESCRIPTION,
                            currentLevelTypeDescription
                    )
                }
            }

    /**
     * This function is responsible for nights detail stretch message
     * when either user is not ambassador or titanium that should to amb achiever message
     */
    private fun getNightsDetailStretchMessage(
            nightsToRenewCurrentLevel: Int,
            nightsToAchieveNextLevel: Int,
            currentLevelTypeDescription: String,
            nextLevelTypeDescription: String,
            eliteLifetimeCode: String,
            contentResolver: MRTContentResolver
    ): String =
            when {
                isRenewingCurrentLevel(
                        currentLevelTypeDescription,
                        nightsToRenewCurrentLevel,
                        eliteLifetimeCode
                ) -> {
                    contentResolver.getString(
                            R.string.REWARDS_NIGHTS_TO_RENEW_CURRENT_LEVEL,
                            nightsToRenewCurrentLevel,
                            currentLevelTypeDescription
                    )
                }

                isAchievingNextLevel(
                        nextLevelTypeDescription,
                        nightsToAchieveNextLevel
                ) -> {
                    if (nightsToAchieveNextLevel == 1) {
                        contentResolver.getString(
                                R.string.REWARDS_NIGHTS_TO_NEXT_LEVEL_ONE,
                                nextLevelTypeDescription
                        )
                    } else {
                        contentResolver.getString(
                                R.string.REWARDS_NIGHTS_TO_NEXT_LEVEL,
                                nightsToAchieveNextLevel,
                                nextLevelTypeDescription
                        )
                    }
                }

                else -> {
                    ""
                }
            }

    private fun isRenewingCurrentLevel(
            currentLevelTypeDescription: String,
            nightsToRenewCurrentLevel: Int,
            eliteLifetimeCode: String
    ): Boolean = currentLevelTypeDescription.isNotEmpty() &&
            nightsToRenewCurrentLevel > 0 &&
            (
                    !RewardLevelTypes.isLifeTimeAchieved(eliteLifetimeCode) ||
                            currentLevelTypeDescription != eliteLifetimeCode.getRewardLevelDescription()
                    )

    private fun isAmbassadorRenewingCurrentLevel(
            currentLevelTypeDescription: String,
            nightsToRenewCurrentLevel: Int,
            customerRevenueToAmbassador: Int,
            eliteLifetimeCode: String
    ): Boolean = currentLevelTypeDescription.isNotEmpty() &&
            (nightsToRenewCurrentLevel > 0 || customerRevenueToAmbassador > 0) &&
            (
                    !RewardLevelTypes.isLifeTimeAchieved(eliteLifetimeCode) ||
                            currentLevelTypeDescription != eliteLifetimeCode.getRewardLevelDescription()
                    )

    private fun isAchievingNextLevel(
            nextLevelDescription: String,
            nightsToAchieveNextLevel: Int
    ): Boolean = nextLevelDescription.isNotEmpty() &&
            nightsToAchieveNextLevel > 0

    private fun isAchievingAmbassador(
            nextLevelTypeDescription: String,
            nightsToAchieveNextLevel: Int,
            customerRevenueToAmbassador: Int
    ): Boolean = nextLevelTypeDescription.isNotEmpty() && (
            nightsToAchieveNextLevel > 0 || customerRevenueToAmbassador > 0
            )
}
