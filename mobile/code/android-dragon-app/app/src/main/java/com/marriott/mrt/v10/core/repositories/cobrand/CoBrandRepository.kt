package com.marriott.mrt.v10.core.repositories.cobrand

import android.content.SharedPreferences
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalListValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.toCoBrandMarketingTileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

/**
 * Leverage the CoBrand Repository if you want to get a singular CoBrand placement outside of
 * a larger content list placement. If you are needing a full list of content, cobrand data
 * will load as it should through the DEMContentRepository. When the DEMContentRepository detects
 * a request for cobrand data, it sends off the appropriate requests to the CoBrandBuilder.
 */
class CoBrandRepository @Inject constructor(
        private val contentRepository: DEMContentRepository,
        private val authManager: AuthManager,
        private val userRepository: UserRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val dateResolver: MRTDateResolver,
        private val coBrandBuilder: CoBrandBuilder,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences
) {

    companion object {
        const val AMEX_STRING_MATCH_1 = "americanexpress"
        const val AMEX_STRING_MATCH_2 = "amex"
        const val AMEX_ACQUISITION_IDENTIFIER_1 = "USBU-ACQ"
        const val AMEX_ACQUISITION_IDENTIFIER_2 = "USMT-ACQ"
        const val AMEX_ACQUISITION_IDENTIFIER_3 = "USPC-ACQ"

        const val CHASE_CELL_IDENTIFIER = "CELL"
        const val CHASE_ERROR_PAGE = "error.mi"
        const val CHASE_COMBO_APP = "combo=Y"
        const val CHASE_ACQUISITION_IDENTIFIER_1 = "0513-ACQ"
        const val CHASE_ACQUISITION_IDENTIFIER_2 = "0532-ACQ"
        const val CHASE_PHOENIX_IDENTIFIER = "&endpoint=phoenix"
    }

    /**
     * Wrapper function around the loadCoBrandContent function that will return a
     * prepared Marketing Tile Item instead of the raw DEM Content.
     *
     * @param target - The target DEM content
     * Target should be of type in list below:
     *
     * TargetMbox.SelectPaymentInfo
     * TargetMbox.Booking
     * TargetMbox.ReservationConfirmation
     * TargetMbox.Trips
     * TargetMbox.MyAccount
     * TargetMbox.Home

     */
    suspend fun loadCoBrandMarketingTile(
            target: Any,
            analytics: BaseAnalytics?,
            event: (item: BaseDEMTileItem) -> Unit = {
            }
    ): LoadingState<CoBrandMarketingTileItem?> {
        val demContent = loadCoBrandContent(target).value()
        return demContent?.demContentList?.firstOrNull()?.let {
            val tile = it.toCoBrandMarketingTileItem(
                    destinationUrl = it.destinationUrl,
                    analytics = analytics,
                    event = event
            )
            LoadingState.Success(tile)
        } ?: kotlin.run {
            LoadingState.Error(
                    value = null,
                    error = ApiError(message = "Failed to load CoBrand Content ")
            ) //non-user visible error
        }
    }

    /**
     * Load CoBrand Content including making the prequal work (if needed) and other items
     * needed to ensure CoBrand works appropriately.
     *
     * @param target
     * @param tripId - required to access currencyCode when member looks at trip details
     * @param filterEmptyResult true will apply filterTerminalListValues to filter empty list result out
     */
    suspend fun loadCoBrandContent(
            target: Any,
            tripId: String? = null,
            filterEmptyResult: Boolean = false
        ): LoadingState<DEMModel?> =
            withContext(Dispatchers.IO) {
                if (authManager.customerId?.isNotEmpty() != true) {
                    return@withContext LoadingState.Success(null)//no cobrand in anonymous
                }

                val demParameter = DEMParameter.Builder()
                demParameter.setTypedMBox(target)

                val userInfoJob = async {
                    userRepository.userInfo.observeUser().filterTerminalValues().first()
                }

                val userRewardsJob = async {
                    userRepository.rewards.observeUser().filterTerminalValues().first()
                }

                val userPromotionsJob = async {
                    userRepository.promotions.observeUser().filterTerminalValues().first()
                }

                val userAccountActivityJob = async {
                    userRepository.accountActivity.observeUser().filterTerminalValues().first()
                }

                val userInfo = userInfoJob.await().value()
                val userRewards = userRewardsJob.await().value()
                val userPromotions = userPromotionsJob.await().value()
                val userAccountActivity = userAccountActivityJob.await().value()

                if (missingUserData(userInfo, userRewards, userPromotions, userAccountActivity)) {
                    return@withContext LoadingState.Error(
                            error = ApiError("Failed to Load user Info")
                    )
                }

                val daysSinceJoining = userRewards?.daysSinceJoining(dateResolver).getOrDefault()
                val promotionId = loyaltySharedPrefs.getString(
                        SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                        null
                )

                demParameter.addTargetParams(
                        daysSinceJoining = daysSinceJoining,
                        userRewards = userRewards,
                        promotionId = promotionId
                )

                demParameter.addPromotionsParams(userPromotionsModel = userPromotions)
                demParameter.addAddressProperty(userInfo = userInfo)
                demParameter.addLastPointAccountActivity(activity = userAccountActivity)

                // Only tell the Target lineup call that we support DCA if both the DCA flag is on
                // and Edge is being used as the source of data. DCAv2 must use Edge for Target.
                if (isDCAV2Enabled()) {
                    demParameter.addTargetProperty(
                            DEMParameter.Companion.Cobrand.KEY_REQUEST_DCA,
                            true.toString()
                    )
                }

                tripId?.let {
                    demParameter.addTargetProperty(DEMParameter.Companion.Cobrand.KEY_TRIP_ID, it)
                }

                val demItem = contentRepository.fetchDynamicContent(demParameter.build())
                    .let { if (filterEmptyResult) it.filterTerminalListValues() else it }
                    .first().value()?.firstOrNull()

                return@withContext if (demItem != null) {
                    LoadingState.Success(value = demItem)
                } else {
                    LoadingState.Error(error = ApiError("Failed to Load user Info"))
                }
            }

    suspend fun fetchAmexPrefillUrl(url: String): LoadingState<String> =
            coBrandBuilder.amexPrefill(url).mapToLoadingState()

    suspend fun fetchChasePrefillUrl(
            url: String,
            spid: String,
            cookieId: String,
            mcd: String
    ): LoadingState<String> =
            coBrandBuilder.chasePrefill(
                    spid = spid,
                    url = url,
                    cookieId = cookieId,
                    mcd = mcd
            ).mapToLoadingState()

    /**
     * Sets the MBox based on the Target type
     */
    private fun DEMParameter.Builder.setTypedMBox(target: Any) {
        when (target) {
            is TargetMbox.SelectPaymentInfo -> {
                setMbox(target)
            }

            is TargetMbox.Booking -> {
                setMbox(target)
            }

            is TargetMbox.ReservationConfirmation -> {
                setMbox(target)
            }

            is TargetMbox.Trips -> {
                setMbox(target)
            }

            is TargetMbox.MyAccount -> {
                setMbox(target)
            }

            is TargetMbox.Home -> {
                setMbox(target)
            }

            is TargetMbox.Benefits -> {
                setMbox(target)
            }

        }
    }

    /**
     * Check if DCAv2 is enabled. It's only enabled if both the DCA and TargetToEdge feature flags
     * are turned on.
     */
     suspend fun isDCAV2Enabled(): Boolean =
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DCA_PHASE_ONE) &&
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TARGET_TO_EDGE)

    private fun missingUserData(
            userInfoModel: UserInfoModel?,
            userRewardsModel: UserRewardsModel?,
            userPromotionsModel: UserPromotionsModel?,
            userAccountActivityModel: UserAccountActivityModel?
    ): Boolean =
            userInfoModel == null ||
                    userRewardsModel == null ||
                    userPromotionsModel == null ||
                    userAccountActivityModel == null
}
