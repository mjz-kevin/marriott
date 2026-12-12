package com.marriott.mrt.v10.features.common.splash_screen

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.user.isPastPromotion
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.user.observeUserPromotion
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.first

/**
 * Delegate class to get MBox param data required to place Account Arc MBox pills dynamically.
 */
class LoyaltyArcMboxSignalPublisher(
        override val authManager: AuthManager,
        override val wishlistRepository: WishlistRepository,
        override val userRepository: UserRepository,
        override val recentViewedRepository: RecentViewedRepository,
        override val dateResolver: MRTDateResolver
) : LoyaltyArcMboxAction {

    companion object {
        private const val YES = "Y"
        private const val NO = "N"
        private const val PROMOTIONS_STATE_UNKNOWN = "UNK"
    }

    private val userRepo = userRepository.userInfo.observeUser().filterTerminalValues()

    override suspend fun isWishlistCreated(): String? {
        val wishlistFlow =
                wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues().first()
        return if (wishlistFlow.isSuccess) {
            wishlistFlow.value()?.let {
                if ((it.wishlistList?.size ?: 0) > 0) {
                    YES
                } else {
                    NO
                }
            }
        } else {
            null
        }
    }

    override suspend fun isMarketingConsentGiven() =
            userRepo.first()
                    .let {
                        if (it.isSuccess) {
                            if (it.value()?.isSubscribedForOffer == true) {
                                YES
                            } else {
                                NO
                            }
                        } else {
                            null
                        }
                    }

    override suspend fun getRecentlyViewedProperty() =
            recentViewedRepository.getRecentViewedPropertyIdsFlow().first().takeIf {
                it.isNotEmpty()
            }?.get(0)

    override suspend fun isGPCPreferenceSelected() =
            if (userRepo.first().isSuccess) {
                if ((
                            userRepo.first().value()?.featuresByGroup?.preferencesFeatures?.size
                                    ?: 0
                            ) > 0
                ) {
                    YES
                } else {
                    NO
                }
            } else {
                null
            }

    override suspend fun getLastPointActivity(): String {
        return userRepository.accountActivity.observe().filterSuccessfulValues().first()
                .getFormattedAccountActivitySignal()
    }

    override suspend fun getActivePromotions(): String? {
        val loadingState = userRepository.promotions.observeUserPromotion().filterTerminalValues()
                .first()

        return if (loadingState.isSuccess) {
            loadingState.value()?.let {
                it.promotions.filter { promotion ->
                    promotion.promotionState.isPastPromotion().not()
                }
            }?.joinToString(separator = ":") {
                val promotionsState = it.promotionState.ifEmpty {
                    PROMOTIONS_STATE_UNKNOWN
                }
                "${it.promotionId} - $promotionsState"
            }
        } else {
            null
        }
    }
}

interface LoyaltyArcMboxAction {

    val authManager: AuthManager
    val wishlistRepository: WishlistRepository
    val userRepository: UserRepository
    val recentViewedRepository: RecentViewedRepository
    val dateResolver: MRTDateResolver

    /**
     * This method returns "Y" if customer has wishlist created else "N"
     */
    suspend fun isWishlistCreated(): String?

    /**
     * This method returns "Y" if customer choose marketing consent else "N"
     */
    suspend fun isMarketingConsentGiven(): String?

    /**
     * This method returns recently viewed property code
     */
    suspend fun getRecentlyViewedProperty(): String?

    /**
     * This method returns "Y" if customer has GPC preference data else "N"
     */
    suspend fun isGPCPreferenceSelected(): String?

    /**
     * This method returns customer's last point activity
     */
    suspend fun getLastPointActivity(): String?

    /**
     * This method returns active promotions in the format of "PromotionId - State"
     */
    suspend fun getActivePromotions(): String?
}
