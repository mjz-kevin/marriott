package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.GuestExperienceScreen
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.GridTileItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.DiningCardTileActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningCardItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningListActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningListItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningNearbyCardItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningNearbyCardTileActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceHotelInfoLinksAction
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceHotelInfoLinksItemTypes
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceHotelInfoLinksListItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceWhileYourHereListItem
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMediaType
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SquareQuickActionCard
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SquareQuickActionCardActions
import com.marriott.mrt.v10.ui.common.views.ImageTextStackCardType
import com.marriott.mrt.v10.ui.common.views.MImageTextStackCard
import com.marriott.mrt.v10.ui.common.views.MImageTextStackCardActions
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Sub View model of GE - Dining, While you're here (Mid Component)
 */
class DiningAndActivitiesNestedViewModel(
        val dependencyProvider: GuestExperienceDependencyProvider,
        val actions: GuestExperienceDiningAndActivitiesActions
) : MarriottNestedViewModel<DiningAndActivitiesState>(actions),
    GuestExperienceDiningListActions,
    GuestExperienceHotelInfoLinksAction,
    GuestExperienceDiningNearbyCardTileActions,
    GuestExperienceDependencyProvider by dependencyProvider {

    companion object {
        private const val EXPLORE_CARD_MAX = 4
    }

    private var rcHotelInfoUrlMap = hashMapOf<String, String?>()

    private var sharedData = SharedDiningActivitiesData()
    private var propertyMedia: PropertyMediaModel? = null
    private var propertyAttractions: PropertyAttractionsModel? = null
    private var propertyDining: PropertyDiningModel? = null

    init {
        scope.launch {
            CrashReporter.startTrace(
                    GuestExperienceScreen.DiningActivitiesTrace.CHILD_TRACE_LOAD_SHARED_DATA,
                    GuestExperienceScreen.TRACE_PARENT
            )
            observeSharedData()
        }
    }

    override fun buildInitialState() = DiningAndActivitiesState()

    override fun onViewAllClicked() {
        guestExperienceAnalytics.trackGuestExperienceAction(
                GuestExperienceAnalytics.GuestExperienceActions.DINING_VIEW_ALL
        )
        actions.sendEvent(
                GuestExperienceEvents.GuestExperienceNavEvents.NavigateToHotelDining(
                        propertyCode = sharedData.trip?.propertyCode.orEmpty(),
                        guestExperienceAnalytics.pageName()
                )
        )
    }

    override fun onNearbyDiningOptionsClicked(nearByCount: String) {
        guestExperienceAnalytics.trackNearByCardClick(nearByCount)
        actions.sendEvent(
                GuestExperienceEvents.GuestExperienceNavEvents.NavigateToHotelDining(
                        propertyCode = sharedData.trip?.propertyCode.orEmpty(),
                        guestExperienceAnalytics.pageName()
                )
        )
    }

    override fun onHotelInfoListLinkClicked(itemType: GuestExperienceHotelInfoLinksItemTypes) {
        var linkTitle: String? = null
        when (itemType) {
            GuestExperienceHotelInfoLinksItemTypes.HOTEL_DETAILS -> sharedData.trip?.propertyCode?.let {
                linkTitle = GuestExperienceAnalytics.WHILE_HERE_LINK_HOTEL_DETAILS
                actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToHotelDetails(it)
                )
            }

            GuestExperienceHotelInfoLinksItemTypes.PARKING_AND_TRANSIT -> {
                linkTitle = GuestExperienceAnalytics.WHILE_HERE_LINK_PARKING_AND_TRANSIT
                actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToTransit(tripId)
                )
            }

            GuestExperienceHotelInfoLinksItemTypes.PLAN_YOUR_STAY -> {
                linkTitle = GuestExperienceAnalytics.WHILE_HERE_LINK_PLAN_YOUR_STAY
                actions.handleWhatToExpectLinkClick()
            }
        }
        linkTitle?.let {
            guestExperienceAnalytics.trackWhileHereListLinkClick(it)
        }
    }

    private suspend fun observeSharedData() {
        sharedDataFlow.map { dataProvider ->
            SharedDiningActivitiesData(
                    trip = dataProvider.trip,
                    propertyInfo = dataProvider.propertyInfoModel,
                    planYourStayUrl = dataProvider.planYourStayUrl
            )
        }.distinctUntilChanged().collect { diningActivitiesData ->
            val propertyDataChanged =
                    diningActivitiesData.propertyInfo != null && sharedData.propertyInfo != diningActivitiesData.propertyInfo
            sharedData = diningActivitiesData

            if (propertyDataChanged) {
                loadPropertyData()
            } else {
                buildItems()
            }

            if (sharedData.isLoadComplete()) {
                CrashReporter.stopTrace(
                        GuestExperienceScreen.DiningActivitiesTrace.CHILD_TRACE_LOAD_SHARED_DATA,
                        GuestExperienceScreen.TRACE_PARENT
                )
            }
        }
    }

    private fun loadPropertyData() = scope.launch {
        CrashReporter.startTrace(
                GuestExperienceScreen.DiningActivitiesTrace.CHILD_TRACE_LOAD_PROPERTY_DATA,
                GuestExperienceScreen.TRACE_PARENT
        )

        val propertyInfo = sharedData.propertyInfo ?: return@launch

        val mediaInfoDeferred = async {
            propertyRepository.getMedia(propertyCode = propertyInfo.propertyCode)
                    .observeProperty().filterTerminalValues().first()
        }

        val attractionsInfoDeferred = async {
            propertyRepository.getAttractions(propertyCode = propertyInfo.propertyCode)
                    .observeProperty().filterTerminalValues().first()
        }

        val propertyDiningDeferred = async {
            propertyRepository.getDining(propertyCode = propertyInfo.propertyCode)
                    .observeProperty().filterTerminalValues().first()
        }

        if (isRitz(propertyInfo.brandCode)) {
            loadRCHotelInfoUrl(propertyInfo.propertyCode)
        }

        propertyMedia = mediaInfoDeferred.await().value(false)
        propertyAttractions = attractionsInfoDeferred.await().value(false)
        propertyDining = propertyDiningDeferred.await().value(false)

        CrashReporter.stopTrace(
                GuestExperienceScreen.DiningActivitiesTrace.CHILD_TRACE_LOAD_PROPERTY_DATA,
                GuestExperienceScreen.TRACE_PARENT
        )

        buildItems()
    }

    private fun buildItems() {
        if (!isReadyToBuild()) {
            return
        }

        CrashReporter.startTrace(
                GuestExperienceScreen.DiningActivitiesTrace.CHILD_TRACE_BUILD_ITEMS,
                GuestExperienceScreen.TRACE_PARENT
        )

        updateState {
            copy(
                    diningListItem = buildDineAndDrinkItems(),
                    whileYourHereItem = buildWhileYourHereItem(),
                    hotelInfoLinksItem = GuestExperienceHotelInfoLinksListItem(
                            planYourStayVisibility = !sharedData.planYourStayUrl.isNullOrEmpty(),
                            action = this@DiningAndActivitiesNestedViewModel,
                            brandCode = sharedData.propertyInfo?.brandCode.orEmpty()
                    )
            )
        }

        if (currentState.isLoadComplete) {
            CrashReporter.stopTrace(
                    GuestExperienceScreen.DiningActivitiesTrace.CHILD_TRACE_BUILD_ITEMS,
                    GuestExperienceScreen.TRACE_PARENT
            )
        }
    }

    private fun isReadyToBuild(): Boolean = listOf(
            sharedData.trip,
            sharedData.propertyInfo,
            propertyMedia,
            propertyAttractions,
            propertyDining
    ).all { it != null }

    /**
     * Builds Dining Header and Carousel Items - Dining Card and NearBy Card.
     */
    private fun buildDineAndDrinkItems(): GenericItem? {
        val onPropertyRestaurants = propertyDining?.diningList?.filter { it.onProperty }.orEmpty()

        //Dining Stage 1 - Load dining carousel when we have 2 or more items
        return when {
            currentState.diningListItem !is SkeletonLoaderItem -> currentState.diningListItem
            onPropertyRestaurants.size > 1 -> {
                val carouselItems = mutableListOf<GenericItem>()
                //onProperty Dining
                carouselItems += onPropertyRestaurants.map { propertyDining ->
                    GuestExperienceDiningCardItem(
                            imageUrl = propertyDining.images.firstOrNull()?.imageUrl,
                            title = propertyDining.name.orEmpty(),
                            defaultImageRes = propertyDining.defaultImage,
                            actions = object : DiningCardTileActions {
                                override fun onDiningCardClicked() {
                                    guestExperienceAnalytics.trackDiningCardClick(
                                            propertyDining.name.orEmpty(),
                                            propertyDining.images.firstOrNull()?.imageUrl != null
                                    )
                                    onDiningCardClicked(propertyDining.diningId.orEmpty())
                                }
                            }
                    )
                }

                val nearbyCount = propertyDining?.diningList?.count { !it.onProperty } ?: 0
                if (nearbyCount > 0) {
                    carouselItems += GuestExperienceDiningNearbyCardItem(
                            nearByDining = nearbyCount.toString(),
                            brandCode = sharedData.propertyInfo?.brandCode.orEmpty(),
                            action = this
                    )
                }

                GuestExperienceDiningListItem(
                        diningItems = carouselItems,
                        actions = this
                )
            }

            else -> null
        }
    }

    private fun buildWhileYourHereItem(): GenericItem? {
        val propertyInfo = sharedData.propertyInfo ?: return currentState.whileYourHereItem
        val hasAttractions = propertyAttractions?.attractionsList?.isNotEmpty() == true

        return when {
            currentState.whileYourHereItem is GuestExperienceWhileYourHereListItem -> currentState.whileYourHereItem
            !shouldDisplayWhileYouAreHere(propertyInfo, hasAttractions) -> null
            else -> {
                val gridItems = mutableListOf<GenericItem>()
                getPropertyDiningCard(
                        propertyInfo.brandCode
                )?.let { dining ->
                    gridItems += dining
                }

                // Add cards
                getCards(
                        propertyInfoModel = propertyInfo,
                        propertyMediaModel = propertyMedia,
                        hasAttractions = hasAttractions
                )?.let { cards ->
                    gridItems += cards
                }

                if (gridItems.isNotEmpty()) {
                    GuestExperienceWhileYourHereListItem(
                            gridItem = GridTileItem(
                                    gridItems.take(EXPLORE_CARD_MAX),
                                    isDividerVisible = false,
                                    columnCount = 2
                            )
                    )
                } else {
                    null
                }
            }
        }
    }

    private fun getCards(
            propertyInfoModel: PropertyInfoModel,
            propertyMediaModel: PropertyMediaModel?,
            hasAttractions: Boolean
    ): List<GenericItem>? {
        val gridItems = mutableListOf<GenericItem>()

        // If property has a spa add the card
        getPropertyInfoCard(
                hasPropertyType = propertyInfoModel.hasSpa,
                mediaModel = propertyMediaModel,
                propertyMediaType = PropertyMediaType.SPA,
                titleRes = R.string.SPA_AMENITY_FILTER_LABEL,
                image = R.drawable.ic_spa_10,
                brandCode = propertyInfoModel.brandCode
        )?.let { spa ->
            gridItems += spa
        }

        // If property has golf and is a Ritz property add the card
        if (isRitz(brandCode = propertyInfoModel.brandCode) &&
            rcHotelInfoUrlMap[RCPropertyInfoModel.RC_KEY_GOLF] != null
        ) {
            getPropertyInfoCard(
                    hasPropertyType = propertyInfoModel.hasGolf,
                    mediaModel = propertyMediaModel,
                    propertyMediaType = PropertyMediaType.GOLF,
                    titleRes = R.string.GOLF_AMENITY_FILTER_LABEL,
                    image = R.drawable.ic_golf_10,
                    brandCode = propertyInfoModel.brandCode
            )?.let { golf ->
                gridItems += golf
            }
        }

        // If property has fitness add the card
        getPropertyInfoCard(
                hasPropertyType = propertyInfoModel.hasFitness,
                mediaModel = propertyMediaModel,
                propertyMediaType = PropertyMediaType.RECREATION_FITNESS,
                titleRes = R.string.STAY_FITNESS_RECREATION,
                image = R.drawable.ic_fitness_10,
                brandCode = propertyInfoModel.brandCode
        )?.let { fitness ->
            gridItems += fitness
        }

        getPropertyInfoCard(
                hasPropertyType = hasAttractions,
                mediaModel = propertyMediaModel,
                propertyMediaType = PropertyMediaType.NEARBY_ATTRACTIONS,
                titleRes = R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS,
                image = R.drawable.ic_iconic_landmark_10,
                brandCode = propertyInfoModel.brandCode
        )?.let { attractions ->
            gridItems += attractions
        }

        return gridItems.takeIf { it.isNotEmpty() }
    }

    /**
     * @param propertyInfoModel
     * @param hasAttractions
     * @return true if the property has at least one Amenity
     * or only one Dining card (1 onPropertyRestaurant or only nearbyRestaurants)
     */
    private fun shouldDisplayWhileYouAreHere(
            propertyInfoModel: PropertyInfoModel,
            hasAttractions: Boolean
    ): Boolean {
        val hasAmenities =
                propertyInfoModel.hasSpa || propertyInfoModel.hasGolf || propertyInfoModel.hasFitness
        val hasRitzAttractions = hasAttractions && isRitz(brandCode = propertyInfoModel.brandCode)
        return hasAmenities || hasRitzAttractions ||
                shouldDisplayOneDiningCard(propertyDining)
    }

    /**
     * @param propertyDiningModel
     * @return true if there is only one onPropertyRestaurant or only nearbyRestaurants
     * Dining carousel section will be displayed when we have more than one onPropertyRestaurants.
     */
    private fun shouldDisplayOneDiningCard(propertyDiningModel: PropertyDiningModel?): Boolean {
        val onPropertyRestaurantsCount = propertyDiningModel?.diningList?.count { it.onProperty }
                ?: 0
        val nearbyCount = propertyDiningModel?.diningList?.count { !it.onProperty } ?: 0
        return onPropertyRestaurantsCount == 1 || (onPropertyRestaurantsCount < 2 && nearbyCount > 0)
    }

    private fun getPropertyInfoCard(
            hasPropertyType: Boolean,
            mediaModel: PropertyMediaModel?,
            propertyMediaType: PropertyMediaType,
            titleRes: Int,
            image: Int,
            brandCode: String?
    ): GenericItem? {
        return if (hasPropertyType) {
            if (mediaModel != null && mediaModel.mediaMap.containsKey(propertyMediaType)) {
                getMImageTextStackCard(
                        titleRes = titleRes,
                        imageUrl = getImageUrl(
                                propertyMediaType = propertyMediaType,
                                mediaModel = mediaModel
                        )
                )
            } else {
                getSquareQuickActionCard(
                        titleRes = titleRes,
                        image = image,
                        brandCode = brandCode
                )
            }
        } else {
            return null
        }
    }

    private fun getPropertyDiningCard(
            brandCode: String?
    ): GenericItem? {
        return if (shouldDisplayOneDiningCard(propertyDining)) {
            val onPropertyRestaurants =
                    propertyDining?.diningList?.filter { it.onProperty }.orEmpty()
            if (onPropertyRestaurants.size == 1) {
                val firstOnPropertyRestaurant = onPropertyRestaurants.first()
                getMImageTextStackCard(
                        titleRes = R.string.STAY_DINING_PLACES_TO_DINE,
                        imageUrl = firstOnPropertyRestaurant.images.firstOrNull()?.imageUrl.orEmpty(),
                        defaultImageRes = firstOnPropertyRestaurant.defaultImage
                )

            } else {
                getSquareQuickActionCard(
                        titleRes = R.string.STAY_DINING_PLACES_TO_DINE,
                        image = R.drawable.ic_dining_10,
                        brandCode = brandCode
                )
            }
        } else {
            return null
        }
    }

    private fun onDiningCardClicked(diningId: String) {
        actions.sendEvent(
                GuestExperienceEvents.GuestExperienceNavEvents.NavigateToDiningDetails(
                        propertyCode = sharedData.trip?.propertyCode.orEmpty(),
                        diningId = diningId,
                        originPageName = GuestExperienceAnalytics.PAGE_NAME
                )
        )
    }

    private fun onWhileYourHereCardClicked(titleRes: Int, hasImage: Boolean = false) {
        var tileType: String? = null
        val ritzWebUrl = getRitzWebUrl(titleRes)
        when (titleRes) {
            R.string.SPA_AMENITY_FILTER_LABEL -> {
                tileType = GuestExperienceAnalytics.WHILE_HERE_SPA
                ritzWebUrl?.let {
                    actions.sendEvent(
                            GuestExperienceEvents.GuestExperienceNavEvents.NavigateToWeb(it, null)
                    )
                } ?: actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToSpa(tripId)
                )
            }

            R.string.GOLF_AMENITY_FILTER_LABEL -> {
                tileType = GuestExperienceAnalytics.WHILE_HERE_GOLF
                ritzWebUrl?.let {
                    actions.sendEvent(
                            GuestExperienceEvents.GuestExperienceNavEvents.NavigateToWeb(
                                    ritzWebUrl,
                                    null
                            )
                    )
                }
            }

            R.string.STAY_FITNESS_RECREATION -> {
                tileType = GuestExperienceAnalytics.WHILE_HERE_FITNESS
                actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToFitness(
                                tripId = sharedData.trip?.confirmationNumber.getOrDefault()
                        )
                )
            }

            R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS -> {
                tileType = GuestExperienceAnalytics.WHILE_HERE_ATTRACTIONS
                actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToAttractions(
                                tripId = sharedData.trip?.confirmationNumber.getOrDefault()
                        )
                )
            }

            R.string.STAY_DINING_PLACES_TO_DINE -> {
                tileType = GuestExperienceAnalytics.WHILE_HERE_DINING
                actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToHotelDining(
                                propertyCode = sharedData.trip?.propertyCode.orEmpty(),
                                guestExperienceAnalytics.pageName()
                        )
                )
            }
        }
        tileType?.let {
            guestExperienceAnalytics.trackWhileHereCardClick(it, hasImage)
        }
    }

    /**
     *  Get SquareQuickActionCard to display
     *  @param titleRes - title of the card
     *  @param image - image
     *  @param brandCode - brand code used to color icon
     */
    private fun getSquareQuickActionCard(
            @StringRes titleRes: Int,
            @DrawableRes image: Int,
            brandCode: String?
    ) =
            SquareQuickActionCard(
                    titleRes = titleRes,
                    featureImageRes = image,
                    brandCode = brandCode,
                    actions = object : SquareQuickActionCardActions {
                        override fun onSquareQuickActionCardClicked(titleRes: Int) {
                            onWhileYourHereCardClicked(titleRes)
                        }
                    }
            )

    /**
     *  Get MImageTextStackCard to display
     *  @param titleRes - title of the card
     *  @param imageUrl - Image Url to display
     */
    private fun getMImageTextStackCard(
            @StringRes titleRes: Int,
            imageUrl: String,
            defaultImageRes: Int? = null
    ) =
            MImageTextStackCard(
                    cardType = ImageTextStackCardType.SQUARE,
                    imageUrl = imageUrl,
                    defaultImageRes = defaultImageRes,
                    title = contentResolver.getString(titleRes),
                    actions = object : MImageTextStackCardActions {
                        override fun onImageTextStackCardClicked() {
                            onWhileYourHereCardClicked(
                                    titleRes = titleRes,
                                    hasImage = imageUrl.isNotEmpty()
                            )
                        }
                    }
            )

    /**
     *  Get ImageUrl to display
     *  @param propertyMediaType - PropertyMediaType
     *  @param mediaModel - PropertyMediaModel
     */
    private fun getImageUrl(
            propertyMediaType: PropertyMediaType,
            mediaModel: PropertyMediaModel
    ) = mediaModel.mediaMap[propertyMediaType]?.imageModel?.firstOrNull()?.imageUrl.getOrDefault()

    private fun isRitz(brandCode: String?) = brandInfo.shouldShowRitzContent(brandCode = brandCode)

    /**
     * Load Ritz Carlton url info
     */
    private suspend fun loadRCHotelInfoUrl(marshaCode: String?) {
        val hotelInfoRCBaseUrl = contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL)
        val rCLocale = contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE)

        propertyRepository.getRCPropertyInfo().let { rcHotelInfoModel ->
            val hotelInfoMap = rcHotelInfoModel.rcPropertyInfoData[
                    marshaCode?.uppercase(
                            Locale.getDefault()
                    )
            ]
            if (hotelInfoMap != null) {
                hotelInfoMap[RCPropertyInfoModel.RC_KEY_PROPPATH]?.let { proppath ->
                    rcHotelInfoUrlMap[RCPropertyInfoModel.RC_KEY_SPA] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RCPropertyInfoModel.RC_KEY_SPA, proppath
                    )
                    rcHotelInfoUrlMap[RCPropertyInfoModel.RC_KEY_GOLF] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RCPropertyInfoModel.RC_KEY_GOLF, proppath
                    )
                }
            }
        }
    }

    private fun getRitzWebUrl(titleRes: Int): String? {
        return when (titleRes) {
            R.string.SPA_AMENITY_FILTER_LABEL -> rcHotelInfoUrlMap[RCPropertyInfoModel.RC_KEY_SPA]
            R.string.GOLF_AMENITY_FILTER_LABEL -> rcHotelInfoUrlMap[RCPropertyInfoModel.RC_KEY_GOLF]
            else -> null
        }
    }

}

data class SharedDiningActivitiesData(
        val trip: Trip? = null,
        val propertyInfo: PropertyInfoModel? = null,
        val planYourStayUrl: String? = null
) {
    fun isLoadComplete(): Boolean =
            trip != null && propertyInfo != null
}

interface GuestExperienceDiningAndActivitiesActions : NestedVMProvider<GuestExperienceEvents> {
    fun handleWhatToExpectLinkClick()
}
