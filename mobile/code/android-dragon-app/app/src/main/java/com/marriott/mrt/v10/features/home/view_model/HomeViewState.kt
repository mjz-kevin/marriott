package com.marriott.mrt.v10.features.home.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.persistence.models.booking.RateTypeModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupItem
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.toLocalDate
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getMaximumLNights
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

/**
 * A data class to hold results of various data loaded by all the api hits in this screen.
 */
data class HomeViewState(
        val name: String? = null,
        val country: String? = null,
        val fnaNumber: Int? = null,
        val city: String? = null,
        val points: Int = 0,
        val level: String? = null,
        val levelCode: String? = null,
        val levelType: String? = null,
        val totalNightsThisYear: Int = 0,
        val maximumLevelNights: Int = 0,
        val nextLevel: String? = null,
        val isSearchHubCollapsed: Boolean = true,
        val newPromotions: List<PromotionsModel> = emptyList(),
        val activeTrip: HomeActiveTrip? = null,
        val heroDEMItem: DEMContent? = null,
        val daysSinceJoining: Int? = null,
        val promotionId: String? = null,
        val isMaximumSpecialRatesSelected: Boolean = false,
        val userRewards: UserRewardsModel? = null,
        val userPromotions: UserPromotionsModel? = null,
        val searchModel: SearchModel = SearchModel()
) {
    data class HomeActiveTrip(
            val tripType: HomeTripType,
            val activeInStayTrip: Trip? = null,
            val tripDetails: TripDetailsModel? = null,
            val tripProperty: PropertyInfoModel? = null
    )

    fun copyFrom(
            user: UserInfoModel?,
            rewards: UserRewardsModel?,
            searchModel: SearchModel,
            promotions: UserPromotionsModel?,
            daysSinceJoining: Int?,
            promotionId: String?,
            freeNightEnable: Boolean,
            maxSelectableRates: Int

    ) = copy(
            name = user?.getUserFirstName().orEmpty(),
            country = user?.addresses?.firstOrNull()?.countryCode.orEmpty(),
            city = user?.addresses?.firstOrNull()?.city.orEmpty(),
            level = rewards?.currentLevelTypeDescription.orEmpty(),
            levelType = rewards?.currentLevelType,
            points = rewards?.availablePoints.getOrDefault(),
            fnaNumber = if (freeNightEnable) rewards?.certificates?.details?.size else null,
            totalNightsThisYear = rewards?.totalNightsThisYear.getOrDefault(),
            maximumLevelNights = getMaximumLNights(rewards?.currentLevelType),
            nextLevel = rewards?.nextLevelTypeCode,
            daysSinceJoining = daysSinceJoining,
            promotionId = promotionId,
            isMaximumSpecialRatesSelected = searchModel.areMaxRateCodesSelected(maxSelectableRates),
            userRewards = rewards,
            userPromotions = promotions,
            searchModel = searchModel
    )

    fun getMemberLevelText(contentResolver: MRTContentResolver) =
            if (RewardLevelTypes.isLifetime(levelType)) {
                contentResolver.getString(RewardLevelTypes.nameForCurrentRewardsLevel(levelType))
            } else {
                level
            }

    fun getNextLevelText(contentResolver: MRTContentResolver): String? {
        val nextRewardsLevel = nextLevel?.let {
            RewardLevelTypes.getRewardsLevel(nextLevel)
        }

        val nextLevelTextResId = when (nextRewardsLevel) {
            RewardsLevels.SILVER -> R.string.HOME_HEADER_NEXT_SILVER_LEVEL_LABEL
            RewardsLevels.GOLD -> R.string.HOME_HEADER_NEXT_GOLD_LEVEL_LABEL
            RewardsLevels.PLATINUM -> R.string.HOME_HEADER_NEXT_PLATINUM_LEVEL_LABEL
            RewardsLevels.TITANIUM -> R.string.HOME_HEADER_NEXT_TITANIUM_LEVEL_LABEL
            RewardsLevels.AMBASSADOR -> R.string.HOME_HEADER_NEXT_AMBASSADOR_LEVEL_LABEL
            else -> null
        }
        return nextLevelTextResId?.let { contentResolver.getString(nextLevelTextResId) }
    }

    /**
     * Get formatted points string. Used in the Loyalty Stats in the Welcome Bar
     *  If points > 1: returns the proper formatted and pluralized number in the local language
     *  Else: returns the local languages zero or one with proper plurals
     *
     * @return the amount of points the user has
     */
    fun getFormattedPointsString(): String {
        return if (points > 1) {
            val pointFormatter = NumberFormat.getInstance(Locale.getDefault())
            pointFormatter.format(points)
        } else {
            points.toString()
        }
    }

    /**
     * Get the target names and params for the Flexible Lineup target call.
     */
    fun getFlexibleLineupTargetNamesWithParams() = listOf(
            DEMParameter.Builder()
                    .setMbox(TargetMbox.Home.TARGET_KEY_HOME_FLEXIBLE_LINEUP)
                    .addTargetParams(
                            daysSinceJoining = daysSinceJoining,
                            userRewards = userRewards,
                            promotionId = promotionId
                    )
                    .addPromotionsParams(userPromotionsModel = userPromotions)
                    .addParams()
                    .build(),
    )

    /**
     * Dynamically build the target names and params for the DEM call based on the flexible lineup.
     * This will always include the hero mbox by default.
     */
    fun getFlexibleLineupDEMTargetNamesWithParams(
            flexibleLineup: List<FlexibleLineupModel.LineupData>
    ): List<DEMParameter> {
        // Always include the hero mbox
        val targetNames = mutableListOf(
                DEMParameter.Builder()
                        .setMbox(TargetMbox.Home.TARGET_KEY_HOME_HERO)
                        .addTargetParams(
                                daysSinceJoining = daysSinceJoining,
                                userRewards = userRewards,
                                promotionId = promotionId
                        )
                        .addPromotionsParams(userPromotionsModel = userPromotions)
                        .addParams()
                        .build(),
        )
        // Dynamically add the mboxes in the flexible lineup
        flexibleLineup.forEach {
            val mbox =
                    FlexibleLineupItem.entries.find { item -> item.value == it.layoutHint }?.targetMbox
            mbox?.let {
                targetNames.add(
                        DEMParameter.Builder()
                                .setMbox(mbox)
                                .addTargetParams(
                                        daysSinceJoining = daysSinceJoining,
                                        userRewards = userRewards,
                                        promotionId = promotionId
                                )
                                .addPromotionsParams(userPromotionsModel = userPromotions)
                                .addParams()
                                .build()
                )
            }
        }
        return targetNames
    }

    /**
     * function to get DEM Target Params based on the current data in the DataWrapper everything
     * BUT cobrand and Primary Offers are returned here.
     */
    fun getDEMTargetNamesWithParams() =
            listOf(
                    DEMParameter.Builder()
                            .setMbox(TargetMbox.Home.TARGET_KEY_HOME_HERO)
                            .addTargetParams(daysSinceJoining, userRewards, promotionId)
                            .addPromotionsParams(userPromotionsModel = userPromotions)
                            .addParams()
                            .build(),
            )

    /**
     * function to get DEM Primary Offers Params based on the current data in the DataWrapper.
     */
    fun getPrimaryOffersTargetNamesWithParams() =
            listOf(
                    DEMParameter.Builder()
                            .setMbox(TargetMbox.Home.TARGET_KEY_HOME_RECOMMEND_FOR_YOU)
                            .addTargetParams(daysSinceJoining, userRewards, promotionId)
                            .addPromotionsParams(userPromotionsModel = userPromotions)
                            .addParams().build()
            )

    /**
     * Get the target names for category search
     */
    fun getCategorySearchChipTargetNames() = listOf(
            DEMParameter.Builder()
                    .setMbox(TargetMbox.Home.TARGET_KEY_HOME_CATEGORY_SEARCH)
                    .addTargetParams(
                            daysSinceJoining = daysSinceJoining,
                            userRewards = userRewards,
                            promotionId = promotionId
                    )
                    .addPromotionsParams(userPromotionsModel = userPromotions)
                    .addParams()
                    .build()
    )

    private fun DEMParameter.Builder.addParams(): DEMParameter.Builder = apply {
        addTargetProperty(
                DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_CITY,
                city.orEmpty()
        )
        addTargetProperty(
                DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_COUNTRY,
                country.orEmpty()
        )
    }
}

fun SearchModel.prefillForSearchHub(
        contentResolver: MRTContentResolver,
        chinaCityList: List<PreLoadPropertyModel>,
        locationPermissionGranted: Boolean,
        defaultRates: List<RateTypeModel>
): SearchModel {
    var startDate = startDate
    var endDate = endDate
    var area = area
    var rateNameCodes = rateNameCodes

    if (hasDatesSelected().not() || startDate?.toLocalDate()?.isBefore(LocalDate.now()) == true) {
        startDate = DateUtils.getTodayCalendar().timeInMillis
        endDate = DateUtils.getTomorrowCalendar().timeInMillis
    }
    if (area.isLocationOrPropertySelected.not()) {
        val location = if (locationPermissionGranted) {
            LocationModel.buildNearby(LocationSuccess(0.0, 0.0), contentResolver)
        } else {
            LocationModel.getDefaultCityLocation(chinaCityList, contentResolver) ?: LocationModel.buildNearby(
                    LocationSuccess(0.0, 0.0), contentResolver
            )
        }
        area = area.copy(location = location)
    }
    if (rateNameCodes.isEmpty()) {
        rateNameCodes = defaultRates.map { Pair(it.displayName, it.code) }
    }
    return copy(
        startDate = startDate,
        endDate = endDate,
        area = area,
        rateNameCodes = rateNameCodes
    )
}