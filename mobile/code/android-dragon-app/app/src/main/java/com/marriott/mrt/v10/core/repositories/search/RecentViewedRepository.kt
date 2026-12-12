package com.marriott.mrt.v10.core.repositories.search

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.daos.group_reservations.RecentlyViewedGroupEventsDao
import com.marriott.mrt.v10.core.persistence.daos.search.RecentViewedDao
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.group_reservations.RecentlyViewedGroupEventModel
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.search.RecentViewedModel
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputViewOrder
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item.LocationInputRecentlyViewedTileItem
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item.LocationInputRecentlyViewedTileItemActions
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item.LocationInputRecentlyViewedTileList
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItemActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.mapNotNull

/**
 * Repository that provides accessors and modifiers for recently viewed properties.
 */
@Singleton
class RecentViewedRepository @Inject constructor(
    private val authManager: AuthManager,
    private val propertyRepository: PropertyRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val userRepository: UserRepository,
    private val brandInfo: BrandInfo,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver,
    private val recentViewedDao: RecentViewedDao,
    private val recentlyViewedGroupEventsDao: RecentlyViewedGroupEventsDao
) {

    /**
     * Enum to describe different types of recently viewed items that can be built by this repository.
     */
    enum class RecentlyViewedType {
        PROPERTY,
        EVENT
    }

    companion object {
        private val TAG: String by lazy { RecentViewedRepository::class.java.simpleName }
        private const val RECENTLY_VIEWED_THRESHOLD = 5
        private const val RECENTLY_VIEWED_EVENT_THRESHOLD = 3
        private const val RECENTLY_VIEWED_BANNER_OFFER_COUNT = 4
        private const val RECENTY_STAY_BANNDER_OFFER_COUNT = 2
    }

    private val recentStayStartFormatter = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_LONG)
    private val recentStayEndFormatter = dateResolver.getDateFormatter(R.string.DATE_DAY_TWO_DIGITS)

    /**
     * Observe the recent viewed model that contains recently viewed property data.
     * Entries are retrieved considering the latest entry at the top.
     * Returns [RECENTLY_VIEWED_THRESHOLD] number of entries max.
     */
    fun getRecentViewedPropertyIdsFlow(): Flow<List<String>> =
        authManager.customerIdFlow.flatMapLatest { recentViewedDao.recentViewedFlow(it) }

    /**
     * Observe the recently viewed event model that contains recently viewed group event data.
     * Entries are retrieved considering the latest entry at the top.
     * Returns [RECENTLY_VIEWED_EVENT_THRESHOLD] number of entries max.
     */
    fun getRecentlyViewedGroupEventsFlow(): Flow<List<RecentlyViewedGroupEventModel>> =
        authManager.customerIdFlow.flatMapLatest {
            withContext(Dispatchers.IO) {
                recentlyViewedGroupEventsDao.deleteExpiredEvents(it)
            }
            recentlyViewedGroupEventsDao.recentlyViewedGroupEventFlow(it)
        }

    /**
     * Observe the list of all property IDs that have been viewed within the last 30 days.
     * Returns the most recently viewed properties first, with no duplicates.
     */
    fun getPropertyIdsViewedWithin30DaysFlow(): Flow<List<String>> =
        authManager.customerIdFlow.flatMapLatest { recentViewedDao.getPropertiesViewedWithin30Days(it) }

    /**
     * Inserts / updates the last viewed timestamp for the property and maintains the list.
     * Recently viewed properties have only a maximum of [RECENTLY_VIEWED_THRESHOLD] entries.
     */
    suspend fun updatePropertyLatestViewTime(propertyCode: String) = withContext(Dispatchers.IO) {
        val newModel = RecentViewedModel(propertyCode, authManager.customerIdOrEmpty)
        populateDefaultModelData(newModel)
        val recentCount = recentViewedDao.getCount(authManager.customerIdOrEmpty)
        if (recentCount > 0) {
            val isRowUpdated = recentViewedDao.update(newModel) > 0
            // If updating didn't happen that means this entry doesn't exist.
            if (!isRowUpdated) {
                // So, there are more than 5 max then delete the oldest entry.
                if (recentCount >= RECENTLY_VIEWED_THRESHOLD) {
                    recentViewedDao.deleteOldestEntry(authManager.customerIdOrEmpty)
                }
                // Insert the new one.
                recentViewedDao.insert(newModel)
            }
        } else {
            recentViewedDao.insert(newModel)
        }
    }

    /**
     * Inserts / updates the last viewed timestamp for the group event and maintains the list.
     * Recently viewed group events have only a maximum of [RECENTLY_VIEWED_EVENT_THRESHOLD].
     */
    suspend fun updateGroupEventLatestViewTime(
        eventId: String,
        eventType: GroupsReslinkType,
        name: String,
        eventEndDate: Long?,
        imageUrl: String?,
        isActive: Boolean,
        isExpired: Boolean
    ) = withContext(Dispatchers.IO) {
        val newModel = RecentlyViewedGroupEventModel(
            eventId = eventId,
            customerId = authManager.customerIdOrEmpty,
            eventType = eventType.rawValue,
            name = name,
            eventEndDate = eventEndDate,
            imageUrl = imageUrl,
            isActive = isActive,
            isExpired = isExpired
        )
        populateDefaultModelData(newModel)
        val recentCount = recentlyViewedGroupEventsDao.getCount(authManager.customerIdOrEmpty)
        if (recentCount > 0) {
            val isRowUpdated = recentlyViewedGroupEventsDao.update(newModel) > 0
            // If updating didn't happen that means this entry doesn't exist.
            if (!isRowUpdated) {
                // So, there are more than 3 max then delete the oldest entry.
                if (recentCount >= RECENTLY_VIEWED_EVENT_THRESHOLD) {
                    recentlyViewedGroupEventsDao.deleteOldestEntry(authManager.customerIdOrEmpty)
                }
                // Insert the new one.
                recentlyViewedGroupEventsDao.insert(newModel)
            }
        } else {
            recentlyViewedGroupEventsDao.insert(newModel)
        }
    }

    /**
     * Builds horizontally-styled [RecentlyViewedTileItem] items for displaying properties in booking flows (Home, Booking, Promotions).
     *
     * @param tileItemType - The [CarouselBaseTileListItem.TileItemType] represented by these tiles.
     * @param includesEvents - Specifies whether or not to include a max of [RECENTLY_VIEWED_EVENT_THRESHOLD] at the start of the carousel.
     * @param laneTitle - A custom title to show at the top of this carousel.
     * @param maxItems - The maximum number of items to display in this carousel.
     * @param shuffled - Shuffles the items in this carousel if we found more items than specified by [maxItems].
     */
    suspend fun buildRecentlyViewedCarousel(
        tileItemType: CarouselBaseTileListItem.TileItemType = CarouselBaseTileListItem.TileItemType.RECENTLY_VIEWED,
        includesEvents: Boolean = true,
        maxTotalItems: Int = RECENTLY_VIEWED_THRESHOLD,
        laneTitle: String? = null,
        shuffled: Boolean = false,
        actions: RecentlyViewedTileItemActions
    ): Flow<CarouselBaseTileListItem> = flow {
        val showBannerUIFF = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MARRIOTT_PLATFORM_BANNER_UI)

        combinedRecentlyViewedList(maxTotalItems, shuffled).collect { combinedList ->
            val eventList = combinedList.first
            val propertyList = combinedList.second
            val finalItems: MutableList<GenericItem> = mutableListOf()

            if (eventList.isNotEmpty() || propertyList.isNotEmpty()) {
                // build items from recently viewed events if specified
                if (includesEvents) {
                    val eventItemList: List<GenericItem> = eventList.mapIndexed { index, event ->
                        RecentlyViewedTileItem(
                            type = RecentlyViewedType.EVENT,
                            title = event.name,
                            itemIndex = index + 1,
                            totalCards = eventList.size + propertyList.size,
                            tileDescription = event.name,
                            imageUrl = event.imageUrl,
                            itemCode = event.eventId,
                            itemTypeCode = event.eventType,
                            offerCount = if (showBannerUIFF) RECENTLY_VIEWED_BANNER_OFFER_COUNT else 0,
                            actions = actions
                        )
                    }
                    finalItems.addAll(eventItemList)
                }

                // build items from recently viewed properties
                val propertyItemList: List<GenericItem> = propertyList.mapIndexed { index, property ->
                    RecentlyViewedTileItem(
                        type = RecentlyViewedType.PROPERTY,
                        title = property.getLocalizedPropertyName(),
                        itemIndex = eventList.size + index + 1,
                        totalCards = eventList.size + propertyList.size,
                        tileDescription = property.getLocalizedPropertyName(),
                        imageUrl = property.getPrimaryImage()?.imageUrl,
                        itemCode = property.propertyCode,
                        offerCount = if (showBannerUIFF) RECENTLY_VIEWED_BANNER_OFFER_COUNT else 0,
                        actions = actions
                    )
                }
                finalItems.addAll(propertyItemList)

                // build & emit final carousel
                if (finalItems.isNotEmpty()) {
                    val carouselItem = CarouselBaseTileListItem(
                        tileItemType = tileItemType,
                        carouselTileList = finalItems,
                        contentResolver = contentResolver,
                        laneTitle = laneTitle,
                    )
                    emit(carouselItem)
                }
            }
        }
    }

    /**
     * Builds horizontally-styled [RecentlyViewedTileItem] items for displaying recent stays in booking flows (Home, Booking, Promotions).
     */
    fun buildRecentStayCarousel(
        actions: RecentlyViewedTileItemActions
    ): Flow<CarouselBaseTileListItem> = flow {
        val showBannerUI = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MARRIOTT_PLATFORM_BANNER_UI)

        // User's Account Activity - Past Stays, Property ID Flow
        val recentStayAccount = userRepository.accountActivity.observeUser()
            .filterTerminalValues().distinctUntilChanged()
            .mapNotNull {
                it.value()?.filterActivity(
                    AccountActivityDetails.ACTIVITY_TYPE_STAY,
                    dateFilter = AccountActivityDetails.DATE_TYPE_24_MONTHS
                )?.distinctBy { account ->
                    account.propertyId
                }
            }

        recentStayAccount.collect { recentStays ->
            if (recentStays.isNotEmpty()) {
                // add logs to analyze APP-57873
                val idList = recentStays.mapNotNull { it.propertyId }
                CrashReporter.leaveBreadcrumbMessageForPropertyList(
                    this.javaClass.simpleName,
                    "buildRecentStayCarousel>idList",
                    idList
                )
                val recentStayProperties = propertyRepository.getPropertyInformation(
                    idList
                ).observeProperties(recentStays.size).filterTerminalValues().first().value()

                if (recentStayProperties?.isNotEmpty() == true) {
                    val recentStayTile = CarouselBaseTileListItem(
                        tileItemType = CarouselBaseTileListItem.TileItemType.BOOKING_RECENT_STAYS,
                        carouselTileList = recentStayProperties.mapIndexed { index, property ->
                            val activity = recentStays.firstOrNull { property.propertyCode == it.propertyId }
                            val subTitle = activity?.endDate?.let {
                                contentResolver.getString(
                                    R.string.RECENT_STAY_DATE_FORMAT,
                                    recentStayStartFormatter.format(activity.startDate),
                                    recentStayEndFormatter.format(it)
                                )
                            } ?: activity?.startDate?.let { recentStayStartFormatter.format(it) }
                            val title = property.getLocalizedPropertyName()
                            RecentlyViewedTileItem(
                                type = RecentlyViewedType.PROPERTY,
                                title = title,
                                subTitle = subTitle,
                                itemIndex = index + 1,
                                totalCards = recentStayProperties.size,
                                tileDescription = listOf(title, subTitle.orEmpty()).joinToString(),
                                imageUrl = property.getPrimaryImage()?.imageUrl,
                                itemCode = property.propertyCode,
                                offerCount = if (showBannerUI) RECENTY_STAY_BANNDER_OFFER_COUNT else 0,
                                actions = actions
                            )
                        },
                        contentResolver = contentResolver
                    )
                    emit(recentStayTile)
                }
            }
        }
    }

    /**
     * Builds vertically-styled [LocationInputRecentlyViewedTileItem] for displaying recently viewed
     * events and properties in the location input view.
     */
    fun buildLocationInputRecentlyViewedCarousel(
        actions: LocationInputRecentlyViewedTileItemActions
    ): Flow<LocationInputRecentlyViewedTileList> = flow {
        combinedRecentlyViewedList(
            maxTotalItems = RECENTLY_VIEWED_THRESHOLD,
            shuffled = false
        ).collect { combinedList ->
            val eventList = combinedList.first
            val propertyList = combinedList.second
            val finalItems: MutableList<GenericItem> = mutableListOf()

            if (eventList.isNotEmpty() || propertyList.isNotEmpty()) {
                // build items from recently viewed events if specified
                val eventItemList: List<GenericItem> = eventList.mapIndexed { index, event ->
                    LocationInputRecentlyViewedTileItem(
                        type = RecentlyViewedType.EVENT,
                        title = event.name,
                        itemIndex = index + 1,
                        totalCards = eventList.size + propertyList.size,
                        imageUrl = event.imageUrl,
                        tileDescription = event.name,
                        itemCode = event.eventId,
                        actions = actions
                    )
                }
                finalItems.addAll(eventItemList)

                // build items from recently viewed properties
                val propertyItemList: List<GenericItem> = propertyList.mapIndexed { index, property ->
                    val title = property.getLocalizedPropertyName()
                    val brandLogo = brandInfo.getBrandLogo(
                        property.brandCode,
                        property.propertyCode,
                        property.hasUniqueLogo
                    ).getOrDefault()
                    LocationInputRecentlyViewedTileItem(
                        type = RecentlyViewedType.PROPERTY,
                        title = title,
                        itemIndex = eventList.size + index + 1,
                        totalCards = eventList.size + propertyList.size,
                        imageUrl = property.getPrimaryImage()?.imageUrl,
                        tileDescription = title,
                        itemCode = property.propertyCode,
                        imageDecorationImageRes = brandLogo,
                        imageDecorationDescription = property.brandName,
                        actions = actions
                    )
                }
                finalItems.addAll(propertyItemList)

                if (finalItems.isNotEmpty()) {
                    // build & emit final carousel
                    val recentlyViewedCarousel = LocationInputRecentlyViewedTileList(
                        viewOrder = LocationInputViewOrder.RECENTLY_VIEWED_POSITION,
                        recentlyViewedList = finalItems
                    )
                    emit(recentlyViewedCarousel)
                }
            }
        }
    }

    /**
     * This function is responsible for building a combined, appropriately-size list
     * of [RecentlyViewedGroupEventModel] and [PropertyInfoModel] for display within a recently viewed carousel.
     */
    private suspend fun combinedRecentlyViewedList(
        maxTotalItems: Int,
        shuffled: Boolean
    ): Flow<Pair<List<RecentlyViewedGroupEventModel>, List<PropertyInfoModel>>> = flow {
        // collect combined flow of events and properties
        val eventsFlow = getRecentlyViewedGroupEventsFlow()
        val propertiesFlow = getRecentViewedPropertyIdsFlow()
        combine(eventsFlow, propertiesFlow) { eventList, propertyIdList ->
            Pair(eventList, propertyIdList)
        }.collect { (eventList, propertyIdList) ->

            var finalEventList: List<RecentlyViewedGroupEventModel> = emptyList()
            var finalPropertyList: List<PropertyInfoModel> = emptyList()

            // trim event list
            var trimmedEventList = eventList
            if (trimmedEventList.size > RECENTLY_VIEWED_EVENT_THRESHOLD) {
                if (shuffled) {
                    trimmedEventList = trimmedEventList.shuffled()
                }
                trimmedEventList = trimmedEventList.take(RECENTLY_VIEWED_EVENT_THRESHOLD)
            }
            finalEventList = trimmedEventList

            // trim property list
            if (propertyIdList.isNotEmpty()) {
                // add logs to analyze APP-57873
                CrashReporter.leaveBreadcrumbMessageForPropertyList(
                    this.javaClass.simpleName,
                    "combinedRecentlyViewedList>propertyIdList",
                    propertyIdList
                )
                val recentlyViewedProperties = propertyRepository.getPropertyInformation(propertyIdList)
                    .observeProperties(propertyIdList.size).filterTerminalValues().first().value()
                recentlyViewedProperties?.let {
                    var trimmedPropertyList = it
                    if (trimmedPropertyList.size > (maxTotalItems - finalEventList.size)) {
                        if (shuffled) {
                            trimmedPropertyList = trimmedPropertyList.shuffled()
                        }
                        trimmedPropertyList = trimmedPropertyList.take(maxTotalItems - finalEventList.size)
                    }
                    finalPropertyList = trimmedPropertyList
                }
            }

            emit(Pair(finalEventList, finalPropertyList))
        }
    }
}
