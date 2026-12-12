package com.marriott.mrt.v10.features.home.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeUIState
import com.marriott.mrt.v10.features.home.view_model.adapter_model.HomeHeroTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem

data class HomeUIState(
        val sections: Map<Int, HomeUISection> = emptyMap(),
        val loading: Boolean = true
)

sealed class HomeUISection {
    // Wrapper is necessary because BaseDEMTileItem is the base class
    data class HomeHeroWrapper(
            val item: HomeHeroTileItem
    ): HomeUISection()

    data class SearchHub(
            val isCollapsed: Boolean = true,
            val loyaltyInfo: LoyaltyInfo? = null,
            val searchInfo: SearchInfo
    ): HomeUISection() {
        data class LoyaltyInfo(
                val currentLevelType: String?,
                val memberLevelText: String?,
                val memberName: String,
                val points: String,
                val fnaNumber: Int?,
                val totalNightsThisYear: Int,
                val maximumLevelNights: Int,
                val nextMemberLevelText: String?
        )
        data class SearchInfo(
                val location: String? = null,
                val startDate: String? = null,
                val endDate: String? = null,
                val startDayOfWeek: String? = null,
                val endDayOfWeek: String? = null,
                val flexibleDate: Boolean = false,
                val travelerDetails: String? = null,
                val isBookingWithPoints: Boolean = false,
                val hasSpecialRates: Boolean? = null,
        )
        companion object {
            fun map(
                    contentResolver: MRTContentResolver,
                    dateResolver: MRTDateResolver,
                    tripsContentProvider: TripsContentProvider,
                    searchModel: SearchModel,
            ): SearchInfo {
                val startDate = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY).formatMs(searchModel.startDate)
                val endDate = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY).formatMs(searchModel.endDate)
                val startDayOfWeek = dateResolver.getDateFormatter(R.string.DAY_OF_WEEK).formatMs(searchModel.startDate)
                val endDayOfWeek = dateResolver.getDateFormatter(R.string.DAY_OF_WEEK).formatMs(searchModel.endDate)

                val travelerDetails = tripsContentProvider.getRoomsGuestsAndPetsShortLabel(
                        searchModel.travelerDetails.numberOfRooms,
                        searchModel.travelerDetails.numberOfGuests,
                        searchModel.isSearchingWithPets
                )
                val location = searchModel.area.formatLocationText(contentResolver)
                        ?: contentResolver.getString(R.string.CURRENT_LOCATION)
                return SearchInfo(
                        location = location,
                        startDate = startDate,
                        startDayOfWeek = startDayOfWeek,
                        endDate = endDate,
                        endDayOfWeek = endDayOfWeek,
                        flexibleDate = searchModel.flexibleDate,
                        travelerDetails = travelerDetails,
                        isBookingWithPoints = searchModel.isSearchingWithPoints(),
                        hasSpecialRates = searchModel.getSpecialRates(false).isNotEmpty()
                )
            }
        }
    }

    data class Trip(
            val brandCode: String?,
            val type: HomeTripType,
            val title: String,
            val subtitle: String?
    ): HomeUISection()

    // Base class GenericItem can't be removed until all views that use it have been converted to jetpack compose
    data class Carousel(
        val item: CarouselBaseTileListItem
    ): HomeUISection()

    data class Legacy(
            val item: GenericItem
    ): HomeUISection()

    data class PrimaryOffersCarousel(
        val item: CarouselBaseTileListItem
    ): HomeUISection()

    data class Hook(
            val hookItems: List<HomeHookItem>
    ): HomeUISection()

    data class NoticeBanner(
        val noticeState: HomeNoticeUIState
    ) : HomeUISection()
}