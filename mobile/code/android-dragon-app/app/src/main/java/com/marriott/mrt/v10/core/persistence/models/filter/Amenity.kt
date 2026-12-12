package com.marriott.mrt.v10.core.persistence.models.filter

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity.DESTINATION_FEE
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity.RESORT_FEE
import com.marriott.mrt.v10.core.persistence.models.filter.AmenityType.PROPERTY_TYPE

/**
 * Enum class to define the different possible amenities.
 * The order which the amenities are defined corresponds directly to the order displayed to the user.
 *
 * LEGAL REQUIREMENT:
 * Both [RESORT_FEE] and [DESTINATION_FEE] fees are
 * part of the Mandatory Fees Requirement:
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
 */
enum class Amenity(
        @StringRes val textResId: Int? = null,
        @DrawableRes val iconResId: Int = Int.MIN_VALUE,
        val code: String,
        val bitPosition: Int,
        val trackingCode: String? = null,
        val amenityType: AmenityType? = null,
        val amenitySource: AmenitySource,
        val filterPosition: PositionByFilterType? = null,
) {
    BOOKABLE(
            code = "bookable",
            bitPosition = 13,
            amenityType = AmenityType.INFO,
            amenitySource = AmenitySource.OTHER
    ),
    RESORT_FEE(
            code = "resort_fee",
            bitPosition = 43,
            amenityType = AmenityType.INFO,
            amenitySource = AmenitySource.OTHER
    ),
    DESTINATION_FEE(
            code = "destination_fee",
            bitPosition = 44,
            amenityType = AmenityType.INFO,
            amenitySource = AmenitySource.OTHER
    ),
    MAX_PROPERTY(
            code = "max_property",
            bitPosition = 45,
            amenityType = AmenityType.INFO,
            amenitySource = AmenitySource.OTHER
    ),
    UNIQUE_LOGO(
            code = "unique-logo",
            bitPosition = 14,
            amenityType = AmenityType.INFO,
            amenitySource = AmenitySource.OTHER
    ),
    EXTENDED_STAY(
            textResId = R.string.EXTENDED_STAY_PROPERTY_TYPE_FILTER_LABEL,
            code = "extended-stay",
            bitPosition = 34,
            amenityType = AmenityType.PROPERTY_TYPE,
            amenitySource = AmenitySource.SEARCH_FACETS
    ),
    NEW_HOTEL(
            textResId = R.string.NEW_HOTEL_PROPERTY_TYPE_FILTER_LABEL,
            code = "new",
            bitPosition = 35,
            amenityType = AmenityType.PROPERTY_TYPE,
            amenitySource = AmenitySource.OTHER
    ),
    RESORT(
            textResId = R.string.RESORT_PROPERTY_TYPE_FILTER_LABEL,
            code = "resort",
            bitPosition = 32,
            amenityType = AmenityType.PROPERTY_TYPE,
            amenitySource = AmenitySource.SEARCH_FACETS
    ),
    PETS(
            textResId = R.string.PET_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_pet_friendly_10,
            code = "pet-friendly",
            bitPosition = 8,
            trackingCode = "PW",
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 6,
                    filterType = FilterType.AMENITIES
            )
    ),
    POOL(
            textResId = R.string.POOL_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_pool_10,
            code = "pool",
            bitPosition = 12,
            trackingCode = "PL",
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 0,
                    filterType = FilterType.AMENITIES
            )
    ),
    KITCHEN(
            textResId = R.string.KITCHEN_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_kitchen_10,
            code = "kitchen",
            bitPosition = 7,
            trackingCode = "KI",
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 1,
                    filterType = FilterType.AMENITIES
            )
    ),
    FREE_BREAKFAST(
            textResId = R.string.BREAKFAST_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_breakfast_10,
            code = "breakfast",
            bitPosition = 6,
            trackingCode = "FB",
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 2,
                    filterType = FilterType.AMENITIES
            )
    ),
    AIRPORT_SHUTTLE(
            textResId = R.string.AIRPORT_SHUTTLE_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_shuttle_10,
            code = "airport-shuttle",
            bitPosition = 5,
            trackingCode = "AS",
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 8,
                    filterType = FilterType.TRANSPORTATION
            )
    ),
    FAMILY_FRIENDLY(
            textResId = R.string.FAMILY_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_family_travel_10,
            code = "family",
            bitPosition = 22,
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 6,
                    filterType = FilterType.ACTIVITIES
            )
    ),
    MOBILE_KEY(
            textResId = R.string.MOBILE_KEY_FILTER_LABEL,
            iconResId = R.drawable.ic_keyless_entry_10,
            code = "mobile-key",
            bitPosition = 39,
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.OTHER
    ),
    EV_CHARGING_STATION(
            textResId = R.string.EV_CHARGING_STATIONS_FILTER_LABEL,
            iconResId = R.drawable.ic_ev_charging_station_10,
            code = "ev-charging",
            bitPosition = 42,
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 7,
                    filterType = FilterType.TRANSPORTATION
            )
    ),

    // activities
    FITNESS_CENTER(
            textResId = R.string.FITNESS_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_fitness_10,
            code = "fitness-center",
            bitPosition = 10,
            trackingCode = "FC",
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 4,
                    filterType = FilterType.AMENITIES
            )
    ),
    WHIRLPOOL_IN_ROOM(
            textResId = R.string.WHIRLPOOL_IN_ROOM_FILTER_LABEL,
            iconResId = R.drawable.ic_whirlpool_in_room_10,
            code = "whirlpool-in-room",
            bitPosition = 46,
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
    ),
    WHIRLPOOL_ON_SITE(
            textResId = R.string.WHIRLPOOL_ON_SITE_FILTER_LABEL,
            iconResId = R.drawable.ic_whirlpool_on_site_10,
            code = "whirlpool-on-site",
            bitPosition = 47,
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
    ),
    SPA(
            textResId = R.string.SPA_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_spa_10,
            code = "spa",
            bitPosition = 11,
            trackingCode = "SP",
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 0,
                    filterType = FilterType.ACTIVITIES
            )
    ),
    GOLF(
            textResId = R.string.GOLF_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_golf_10,
            code = "golf",
            bitPosition = 24,
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 1,
                    filterType = FilterType.ACTIVITIES
            )
    ),
    TENNIS(
            textResId = R.string.TENNIS_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_tennis_10,
            code = "tennis",
            bitPosition = 30,
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 2,
                    filterType = FilterType.ACTIVITIES
            )
    ),
    BEACH(
            textResId = R.string.BEACH_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_beach_10,
            code = "beach",
            bitPosition = 16,
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 3,
                    filterType = FilterType.ACTIVITIES
            )
    ),
    CASINO(
            textResId = R.string.CASINO_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_casino_10,
            code = "casino",
            bitPosition = 18,
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 4,
                    filterType = FilterType.ACTIVITIES
            )
    ),
    SKI(
            textResId = R.string.SKI_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_skiing_10,
            code = "ski",
            bitPosition = 29,
            amenityType = AmenityType.ACTIVITIES,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 5,
                    filterType = FilterType.ACTIVITIES
            )
    ),

    // food and beverage
    HAS_RESTAURANT(
            textResId = R.string.RESTAURANT_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_dining_10,
            code = "restaurant-on-site",
            bitPosition = 9,
            trackingCode = "RS",
            amenityType = AmenityType.FOOD_AND_BEVERAGE,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 3,
                    filterType = FilterType.AMENITIES
            )
    ),
    ROOM_SERVICE(
            textResId = R.string.ROOM_SERVICE_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_requests_10,
            code = "room-service",
            bitPosition = 31,
            amenityType = AmenityType.FOOD_AND_BEVERAGE,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 5,
                    filterType = FilterType.AMENITIES
            )
    ),

    // business and events
    WEDDING_PLANNER(
            textResId = R.string.WEDDING_PLANNER_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_wedding_planner_10,
            code = "marriott-certified-wedding-planner",
            bitPosition = 20,
            amenityType = AmenityType.BUSINESS_AND_EVENTS,
            amenitySource = AmenitySource.SEARCH_FACETS
    ),
    PARKING(
            textResId = R.string.PARKING_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_parking_10,
            code = "parking",
            bitPosition = 28,
            amenityType = AmenityType.BUSINESS_AND_EVENTS,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 9,
                    filterType = FilterType.TRANSPORTATION
            )
    ),
    INTERNET(
            textResId = R.string.INTERNET_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_wifi_10,
            code = "internet",
            bitPosition = 25,
            amenityType = AmenityType.BUSINESS_AND_EVENTS,
            amenitySource = AmenitySource.SEARCH_FACETS
    ),
    BUSINESS_CENTER(
            textResId = R.string.BUSINESS_CENTER_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_business_center_10,
            code = "business-center",
            bitPosition = 17,
            amenityType = AmenityType.BUSINESS_AND_EVENTS,
            amenitySource = AmenitySource.SEARCH_FACETS
    ),
    EVENT_SPACE(
            textResId = R.string.EVENT_SPACE_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_events_10,
            code = "meeting-space",
            bitPosition = 26,
            amenityType = AmenityType.BUSINESS_AND_EVENTS,
            amenitySource = AmenitySource.SEARCH_FACETS
    ),
    MEETING_PLANNER(
            textResId = R.string.MEETING_PLANNER_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_meeting_planner_10,
            code = "certified-meeting-planner",
            bitPosition = 19,
            amenityType = AmenityType.BUSINESS_AND_EVENTS,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 14,
                    filterType = FilterType.BUSINESS_AND_EVENTS
            )
    ),

    // OTHERS
    WEDDING_PLANNER_OTHERS(
            textResId = R.string.WEDDING_PLANNER_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_wedding_planner_10,
            code = "marriott-certified-wedding-planner",
            bitPosition = 20,
            amenityType = AmenityType.OTHERS,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 10,
                    filterType = FilterType.BUSINESS_AND_EVENTS
            )
    ),
    PARKING_OTHERS(
            textResId = R.string.PARKING_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_parking_10,
            code = "parking",
            bitPosition = 28,
            amenityType = AmenityType.OTHERS,
            amenitySource = AmenitySource.SEARCH_FACETS
    ),
    INTERNET_OTHERS(
            textResId = R.string.INTERNET_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_wifi_10,
            code = "internet",
            bitPosition = 25,
            amenityType = AmenityType.OTHERS,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 11,
                    filterType = FilterType.BUSINESS_AND_EVENTS
            )
    ),
    BUSINESS_CENTER_OTHERS(
            textResId = R.string.BUSINESS_CENTER_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_business_center_10,
            code = "business-center",
            bitPosition = 17,
            amenityType = AmenityType.OTHERS,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 12,
                    filterType = FilterType.BUSINESS_AND_EVENTS
            )
    ),
    EVENT_SPACE_OTHERS(
            textResId = R.string.EVENT_SPACE_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_events_10,
            code = "meeting-space",
            bitPosition = 26,
            amenityType = AmenityType.OTHERS,
            amenitySource = AmenitySource.SEARCH_FACETS,
            filterPosition = PositionByFilterType(
                    bitPosition = 13,
                    filterType = FilterType.BUSINESS_AND_EVENTS
            )
    ),
    MEETING_PLANNER_OTHERS(
            textResId = R.string.MEETING_PLANNER_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_meeting_planner_10,
            code = "certified-meeting-planner",
            bitPosition = 19,
            amenityType = AmenityType.OTHERS,
            amenitySource = AmenitySource.SEARCH_FACETS
    ),
    ALL_INCLUSIVE( // bit is manually added from an all-inclusive properties list from the config repo
            textResId = R.string.ALL_INCLUSIVE_AMENITY_FILTER_LABEL,
            iconResId = R.drawable.ic_all_inclusive_10,
            code = "all-inclusive",
            bitPosition = 48,
            amenityType = AmenityType.AMENITIES,
            amenitySource = AmenitySource.SEARCH_FACETS
    );

    companion object {
        val primaryAndSecondaryAmenityTypes: List<AmenityType> = listOf(
                AmenityType.AMENITIES,
                AmenityType.ACTIVITIES,
                AmenityType.FOOD_AND_BEVERAGE,
                AmenityType.BUSINESS_AND_EVENTS
        )

        /**
         * List of Amenities in the order of priority as received by product/business
         * We will fetch two amenities that are supported by a property based on below
         * priority order
         */
        val wishlistAmenityPriorityOrderList: List<Amenity> = listOf(
                EXTENDED_STAY,
                NEW_HOTEL,
                RESORT,
                FREE_BREAKFAST,
                HAS_RESTAURANT,
                BEACH,
                GOLF,
                TENNIS,
                CASINO,
                SKI,
                SPA,
                EV_CHARGING_STATION,
                POOL,
                KITCHEN,
                PETS,
                AIRPORT_SHUTTLE,
                FAMILY_FRIENDLY,
                FITNESS_CENTER,
                MOBILE_KEY,
                ROOM_SERVICE,
                BUSINESS_CENTER,
                MEETING_PLANNER,
                WEDDING_PLANNER,
                PARKING,
                INTERNET
        )

        fun getPrimaryAmenities() =
                values().filter { it.amenityType == AmenityType.AMENITIES }

        /**
         * Returns list of other checkable amenities with a non-null [AmenityType].
         *
         * list is sorted by the [ordinal]
         */
        fun getSecondaryAmenities() =
                values().filter {
                    it.amenityType == AmenityType.ACTIVITIES ||
                            it.amenityType == AmenityType.FOOD_AND_BEVERAGE ||
                            it.amenityType == AmenityType.BUSINESS_AND_EVENTS
                }

        /**
         * Returns list of other checkable amenities with OTHERS a non-null [FilterType].
         *
         * list is sorted by the [filterPosition]
         */
        fun getPrimaryAmenitiesWithPositionByFilterType() =
                entries.filter { it.filterPosition?.filterType == FilterType.AMENITIES }
                        .sortedBy { it.filterPosition?.bitPosition }

        /**
         * Returns list of other checkable amenities with a non-null [FilterType].
         *
         * list is sorted by the [filterPosition]
         */
        fun getSecondaryAmenitiesWithPositionByFilterType() =
                entries.filter {
                    it.filterPosition?.filterType == FilterType.ACTIVITIES ||
                            it.filterPosition?.filterType == FilterType.TRANSPORTATION ||
                            it.filterPosition?.filterType == FilterType.BUSINESS_AND_EVENTS
                }.sortedBy { it.filterPosition?.bitPosition }

        /**
         * Returns list of property type amenities with a non-null [AmenityType]
         *
         * list is sorted by the [ordinal]
         */
        fun getPropertyTypeAmenities() =
                values().filter {
                    it.amenityType == AmenityType.PROPERTY_TYPE
                }

        /**
         * Get the [Amenity] from a given [code].
         */
        fun getValue(code: String) = values().firstOrNull {
            it.code.equals(code, true)
        }
    }

    /**
     * Checks if the [AmenityType] is a primary or secondary amenity type
     */
    fun isPrimaryOrSecondaryAmenity(): Boolean =
            Amenity.primaryAndSecondaryAmenityTypes.contains(amenityType)

    /**
     * Checks if the [AmenityType] is property type amenity type
     */
    fun isPropertyTypeAmenity(): Boolean =
            amenityType == AmenityType.PROPERTY_TYPE

    /**
     * Determines whether or not the amenity is supported at the property using bit shifting.
     * For a property's [flag] to indicate it does have a specific amenity,
     * the bit as the Nth position shifted LEFT MUST be 1.
     *
     * A properties' amenities and property types are encoded in the bits of a
     * single 64-bit Long [flag] for storage efficiency.
     *
     * For example, if enum [PETS] has a [bitPosition] of 8 that means (1UL << 8).
     *      In other words, the bit at the 8th position (shifted LEFT) is 1.
     *          ...00000000000000000000000100000000     1UL << 8
     *
     *      ex. ...00000010000010000000000100100010     DOES have the [PETS] amenity
     *      ex. ...00000000000000000000000000000010     does NOT have the [PETS] amenity
     *
     * @param flag - the amenities flag for the property that indicates via bits
     *               which amenities / property types are supported
     */
    fun isAmenitySupported(flag: Long): Boolean = ((flag shr bitPosition) and 1L) == 1L

    /**
     * Helper function to handle the default return value if the [amenitiesFlag] is null.
     */
    fun isAmenitySupported(amenitiesFlag: Long?, defaultValue: Boolean = false): Boolean =
            amenitiesFlag?.let { isAmenitySupported(flag = it) }.getOrDefault(defaultValue)
}

/**
 * The amenity type. Used to differentiate and display the amenities in their own sections.
 *
 * [PROPERTY_TYPE] is used to define the different possible property types the user can filter by.
 */
enum class AmenityType(val headingResId: Int? = null) {
    AMENITIES(R.string.SEARCH_FILTER_AMENITIES_HEADER_TITLE),
    ACTIVITIES(R.string.SEARCH_FILTER_ACTIVITIES_HEADER_TITLE),
    FOOD_AND_BEVERAGE(R.string.SEARCH_FILTER_FOOD_AND_BEVERAGE_HEADER_TITLE),
    BUSINESS_AND_EVENTS(R.string.SEARCH_FILTER_BUSINESS_AND_EVENTS_HEADER_TITLE),
    OTHERS(R.string.OTHER),
    INFO,
    PROPERTY_TYPE(R.string.SEARCH_FILTER_PROPERTY_TYPE_HEADER_TITLE),
}

/**
 * The remote source that provides this amenity value for a property. This is primarily used by
 * PropertyAmenityFlagUtil to know how to populate a property's amenity flags from the API.
 */
enum class AmenitySource {
    SEARCH_FACETS,
    OTHER
}
