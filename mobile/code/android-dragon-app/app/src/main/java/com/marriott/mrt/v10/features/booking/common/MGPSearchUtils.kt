package com.marriott.mrt.v10.features.booking.common

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_B
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_C
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.BookingCalendarDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view.OfferDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view.ReservationConfirmationFragment
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view.SearchResultsFragment
import com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view.HomeSignedOutFragment
import com.marriott.mrt.v10.features.home.view.HomeFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view.EarnRedeemFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.view.RewardsHubFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.view.AccountHubFragment
import com.marriott.mrt.v10.features.loyalty.celebration.view.WelcomeCelebrationFragment
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view.OnboardingPhaseOneWelcomeScreenFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.point_expired_reminder.view.PointExpiredReminderDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.PromotionLandingFragment
import com.marriott.mrt.v10.features.search.sub_features.location_input.view.LocationInputDialogFragment
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view.SpecialRatesDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.home.view.TripsFragment
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view.WishListDetailsFragment
import kotlinx.coroutines.flow.first

/**
 * Class used to encapsulate all the navigation between the new (MGP)
 * and old search behind the FFs.
 *
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329592171/MGP+Search+Exposed+Search
 */
object MGPSearchUtils {

    val TAG: String by lazy {
        MGPSearchUtils::class.java.simpleName ?: "MGPSearchUtils"
    }

    /**
     * On the older search option the number is 3 because you can remove or add the
     * Standard rates (Lowest Available Rate)
     *
     * On the new Your Search screens and modals you cannot uncheck the Standard rates so the max is 2
     */
    const val MAX_SELECTABLE_RATES_DEFAULT = 5

    /**
     * Map containing the fragment navigation action IDs with the "Search Options"
     * or "Your Search" screen destination.
     * The key is the TAG of the origin fragment.
     */
    private val searchOptionsNavigationIds: Map<String, Pair<Int, Int>> by lazy {
        mapOf(
                LocationInputDialogFragment.TAG to Pair(
                        R.id.action_locationInputDialogFragment_to_searchResultsFragment,
                        R.id.action_locationInputDialogFragment_to_searchResultsFragment
                ),
                BookingCalendarDialogFragment.TAG to Pair(
                        R.id.action_searchCalendarDialogFragment_to_searchResultsFragment,
                        R.id.action_searchCalendarDialogFragment_to_searchResultsFragment
                ),
                ReservationConfirmationFragment.TAG to Pair(
                        R.id.action_reservationConfirmationFragment_to_roomListFragment,
                        R.id.action_reservationConfirmationFragment_to_roomListFragment
                ),
                RoomsAndGuestsDialogFragment.TAG to Pair(
                        R.id.action_roomsAndGuestsDialogFragment_to_searchResultsFragment,
                        R.id.action_roomsAndGuestsDialogFragment_to_searchResultsFragment
                )
        )
    }

    /**
     * Used to map the old fragment navigation action IDs to the new fragments for the
     * Search Location redesign.
     */
    private val fragmentActionNavigationToSearchLocationIds: Map<String, Pair<Int, Int>> by lazy {
        mapOf(
                SearchResultsFragment.TAG to Pair(
                        R.id.action_searchResultsFragment_to_locationInputDialogFragment,
                        R.id.action_searchResultsFragment_to_locationInputDialogFragment
                ),
                OfferDetailsFragment.TAG to Pair(
                        R.id.action_offerDetailsFragment_to_locationInputDialogFragment,
                        R.id.action_offerDetailsFragment_to_locationInputDialogFragment
                ),
                SpecialRatesDialogFragment.TAG to Pair(
                        R.id.action_specialRatesDialogFragment_to_locationInputDialogFragment,
                        R.id.action_specialRatesDialogFragment_to_locationInputDialogFragment
                ),
                BookingCalendarDialogFragment.TAG to Pair(
                        R.id.action_searchCalendarDialogFragment_to_locationInputDialogFragment,
                        R.id.action_searchCalendarDialogFragment_to_locationInputDialogFragment
                )
        )
    }

    /**
     * Used to map the old fragment navigation IDs to the new fragments for the
     * Search Location redesign.
     */
    private val fragmentNavigationToSearchLocationIds: Map<String, Pair<Int, Int>> by lazy {
        mapOf(
                HomeSignedOutFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                ),
                HomeFragment.TAG to Pair(R.id.locationInputDialogFragment, R.id.locationInputDialogFragment),
                WelcomeCelebrationFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                ),
                OnboardingPhaseOneWelcomeScreenFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                ),
                RewardsHubFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                ),
                PointExpiredReminderDialogFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                ),
                PromotionLandingFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                ),
                TripsFragment.TAG to Pair(R.id.locationInputDialogFragment, R.id.locationInputDialogFragment),
                WishListDetailsFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                ),
                AccountHubFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                ),
                EarnRedeemFragment.TAG to Pair(
                        R.id.locationInputDialogFragment, R.id.locationInputDialogFragment
                )
        )
    }

    /**
     * Retrieve the correct nav id from the new your search screen according to the MGP Your Search FF.
     * If the feature flag is off, the user will see the old search screens vs the new ones for MGP Search.
     *
     * @param originFragmentID - origin fragment TAG
     * @param yourSearchFF - feature flag boolean
     * @return
     *
     * TODO: APP-17821 - update the calling fragments to use navArgs instead of bundle arguments
     */
    fun getSearchInputNavId(originFragmentID: String, yourSearchFF: Boolean): Int? =
            searchOptionsNavigationIds[originFragmentID]?.let {
                when {
                    yourSearchFF -> it.second
                    else -> it.first
                }
            } ?: run {
                CrashReporter.logWarning(
                        title = "Invalid fragment navigation ID",
                        message = "Failed to get fragment navigation ID for MGPSearchUtils.getSearchInputNavId()",
                        properties = mapOf(
                                "originFragmentID" to originFragmentID,
                                "mgpSearchFF" to yourSearchFF
                        )
                )
                null
            }

    /**
     * Returns the correct fragment navigation action ID to navigate to Search Location
     * based on the value of the Search Location redesign FF.
     *
     * @param origin                the fragment that wants to navigate to Search Location
     * @param isRedesignEnabled     whether or not the Search Location redesign FF is enabled
     * @param navigate              callback function to invoke the navigation with the actionId
     *                              if origin is present in the fragmentActionNavigationToSearchLocationIds map
     */
    fun getActionNavigationToSearchLocationId(
            origin: String,
            isRedesignEnabled: Boolean,
            navigate: (Int) -> Unit
    ) {
        fragmentActionNavigationToSearchLocationIds[origin]?.let {
            navigate.invoke(if (isRedesignEnabled) it.second else it.first)
        } ?: run {
            CrashReporter.logWarning(
                    title = "Invalid fragment navigation ID",
                    message = "Failed to get fragment action navigation ID for MGPSearchUtils.getSearchLocationActionNavigationId()",
                    properties = mapOf(
                            "originFragment" to origin,
                            "isRedesignEnabled" to isRedesignEnabled
                    )
            )
            null
        }
    }

    /**
     * Returns the correct fragment navigation ID to navigate to Search Location
     * based on the value of the Search Location redesign FF.
     *
     * @param origin                the fragment that wants to navigate to Search Location
     * @param isRedesignEnabled     whether or not the Search Location redesign FF is enabled
     * @param navigate              callback function to invoke the navigation with the framentId
     *                              if origin is present in the fragmentNavigationToSearchLocationIds map
     */
    fun getFragmentNavigationToSearchLocationId(
            origin: String,
            isRedesignEnabled: Boolean,
            navigate: (Int) -> Unit
    ) {
        fragmentNavigationToSearchLocationIds[origin]?.let {
            navigate.invoke(if (isRedesignEnabled) it.second else it.first)
        } ?: run {
            CrashReporter.logWarning(
                    title = "Invalid fragment navigation ID",
                    message = "Failed to get fragment navigation ID for MGPSearchUtils.getSearchLocationFragmentNavigationId()",
                    properties = mapOf(
                            "originFragment" to origin,
                            "isRedesignEnabled" to isRedesignEnabled
                    )
            )
            null
        }
    }

    /**
     * Determines if recommended sort should be displayed in the sort options drop down. Users are
     * only eligible for recommended sort if they are in recipeB or recipeC and we are making a
     * request via DTT UXL.
     */
    suspend fun isRecommendedSortEligible(featureFlagRepository: FeatureFlagRepository) =
        getRecommendedSortGroup(featureFlagRepository) != RecommendedSortGroup.CONTROL &&
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_BY_GEO_LAR_FEATURE)

    /** Determines which group value should be sent into the by search order optimization input parameters
     * based on the recipe configuration **/
    suspend fun getRecommendedSortGroup(
            featureFlagRepository: FeatureFlagRepository
    ): RecommendedSortGroup {
        return featureFlagRepository.isABFlagEnabled(
                FeatureFlagEntry.RECOMMENDED_SORT_ORDER_FEATURE,
                mapOf(
                        FLAG_RECIPE_A to { RecommendedSortGroup.CONTROL },
                        FLAG_RECIPE_B to { RecommendedSortGroup.REVENUE_MAX },
                        FLAG_RECIPE_C to { RecommendedSortGroup.CONVERSION_MAX }
                )
        ) ?: RecommendedSortGroup.CONTROL // fallback to control if null
    }

    /**
     * Returns the maximum number of selectable rate codes from the config repository.
     */
    suspend fun maximumSelectableRateCodes(configRepository: ConfigRepository) =
            configRepository.config().first().maxSelectableRatesForSearch

    /**
     * Enum class to map recipe values to correct value to be sent in the Search Order Optimization Input
     * in the DTTLARBuilder byGeolocation call.Properties in search results will be returned in different orders based on the group
     * that the user is placed in.
     *
     * recipeA -> CONTROL group, users will not see the recommended sort order option in the sort order dropdown
     * and results will be sorted as normal(i.e, distance, city, points).
     *
     * recipeB -> REVENUE_MAX, intended to increase revenue
     *
     * recipeC -> CONVERSION_MAX, intended to increase conversion
     */
    enum class RecommendedSortGroup {
        CONTROL,
        REVENUE_MAX,
        CONVERSION_MAX
    }
}
