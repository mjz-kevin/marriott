package com.marriott.mrt.v10.features.booking.sub_features.search_results.utils

import android.content.Context
import android.graphics.Point
import androidx.lifecycle.LifecycleOwner
import com.baidu.mapapi.map.MapStatus
import com.baidu.mapapi.map.MapStatusUpdate
import com.baidu.mapapi.map.MapStatusUpdateFactory
import com.baidu.mapapi.model.LatLng
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.abbreviationContentDescription
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileItem
import com.marriott.mrt.v10.ui.common.map_view.BadgeType
import com.marriott.mrt.v10.ui.common.map_view.MapMarker
import com.marriott.mrt.v10.ui.common.map_view.MapPinType
import com.marriott.mrt.v10.ui.common.map_view.MapView
import com.marriott.mrt.v10.ui.common.map_view.MapViewBase.Companion.ZOOM_VALUE_TO_CHANGE

@SuppressWarnings("LongParameterList")
internal fun MapView.setMapMarkers(
        context: Context,
        resultsListItems: List<GenericItem>,
        isFullPrice: Boolean?,
        isCategorySearch: Boolean,
        hasLocation: Boolean,
        searchLocationLat: Double,
        searchLocationLong: Double,
        markers: MutableList<MapMarker>,
        previouslySelectedMarkerId: Int?,
        updatePreviouslySelectedMarkerId: (Int) -> Unit,
        moveCamera: Boolean = true,
) {
    createMapMarkers(
            context = context,
            resultsListItems = resultsListItems,
            isFullPrice = isFullPrice,
            markers = markers
    )

    val displayedMarkerIds = getDisplayedMarkerItems()
            .map { marker -> marker.id }

    if (markers.isNotEmpty() && (
                displayedMarkerIds.isEmpty() ||
                        displayedMarkerIds.size != markers.size ||
                        !displayedMarkerIds.containsAll(markers.map { marker -> marker.id }) ||
                        displayedMarkerIds.firstOrNull() != markers.firstOrNull()?.id ||
                        !isSameContentDescription(getDisplayedMarkerItems(), markers)
                )
    ) {
        placeMapMarkers(
                isCategorySearch = isCategorySearch,
                hasLocation = hasLocation,
                displayedMarkerIds = displayedMarkerIds,
                markers = markers,
                previouslySelectedMarkerId = previouslySelectedMarkerId,
                updatePreviouslySelectedMarkerId = updatePreviouslySelectedMarkerId,
                moveCamera = moveCamera,
        )
    } else if (moveCamera && displayedMarkerIds.isEmpty()) {
        if (isCategorySearch) {
            centerCameraForCategorySearch()
        } else {
            moveCameraCenter(
                    searchLocationLat,
                    searchLocationLong
            )
        }
    }
}

private fun isSameContentDescription(displayedMapMarkers: List<MapMarker>, newMapMarkers: List<MapMarker>): Boolean {
    return displayedMapMarkers.zip(newMapMarkers).all { (mapMarker1, mapMarker2) ->
        mapMarker1.contentDescription == mapMarker2.contentDescription
    }
}

private fun createMapMarkers(
        context: Context,
        resultsListItems: List<GenericItem>,
        isFullPrice: Boolean?,
        markers: MutableList<MapMarker>
) {
    markers.clear()
    val newMarkers = resultsListItems.mapNotNull { genericItem ->
        (genericItem as? SearchResultsHotelTileItem)?.let { hotelItem ->
            val markerTitle = if (isFullPrice == true) {
                hotelItem.markerTitle.first
            } else {
                hotelItem.markerTitle.second
            }
            val isUnavailable = hotelItem.propertyLARModel.let { model ->
                model.isRateUnavailable() || model.isMaxOccupancyExceeded() || model.didLarFail
            }

            val contentDescription = context.abbreviationContentDescription(markerTitle)
            val latlng = MapView.getMaskedCoordinates(hotelItem.latitude, hotelItem.longitude, hotelItem.countryCode)

            MapMarker(
                    id = hotelItem.propertyCode.hashCode(),
                    title = null,
                    contentDescription = contentDescription,
                    latitude = latlng.latitude,
                    longitude = latlng.longitude,
                    countryCode = hotelItem.countryCode,
                    zIndex = if (isUnavailable) -1f else null,
                    badgeType = getBadgeType(null, hotelItem.isNewOpen),
                    logoResId = hotelItem.hotelLogoImageRes ?: -1,
                    isUnavailable = isUnavailable,
                    bitmapGenerator = SearchResultMapMarkerBitmapGenerator()
            )
        }
    }
    markers.addAll(newMarkers)
}

fun getBadgeType(addedToWishlist: Boolean?, isNewOpen: Boolean): BadgeType {
    return when {
        addedToWishlist.getOrFalse() -> BadgeType.ADDED_TO_WISHLIST
        isNewOpen -> BadgeType.NEW_OPENING
        else -> BadgeType.NONE
    }
}

fun getMapPinType(zoom: Float): MapPinType {
    return if (zoom >= ZOOM_VALUE_TO_CHANGE) MapPinType.STANDARD else MapPinType.MINIMIZED
}

private fun MapView.centerCameraForCategorySearch() {
    moveCameraCenter(
            lat = MAP_CATEGORY_SEARCH_CENTER_LAT,
            long = MAP_CATEGORY_SEARCH_CENTER_LONG,
            zoom = MAP_CATEGORY_SEARCH_ZOOM,
            animate = true
    )
}

private fun MapView.placeMapMarkers(
        previouslySelectedMarkerId: Int?,
        isCategorySearch: Boolean,
        hasLocation: Boolean,
        markers: MutableList<MapMarker>,
        displayedMarkerIds: List<Int>,
        updatePreviouslySelectedMarkerId: (Int) -> Unit,
        moveCamera: Boolean = true,
) {
    val zoom = if (displayedMarkerIds.isEmpty()) defaultZoomLevel() else null

    addMarkers(markers = markers.toTypedArray(), clearPreviousMarkers = true)

    if (moveCamera.not()) return

    val isLocationlessCategorySearch = isCategorySearch && !hasLocation
    val isLocationCategorySearch = isCategorySearch && hasLocation

    //Attempt to restore the user where they were or take them to first item in list on map
    var shouldSelect = true
    val selectedMarker = markers.firstOrNull { marker ->
        previouslySelectedMarkerId.getOrDefault() == marker.id
    }?.id ?: run {
        shouldSelect = false // not previously selected, we will just focus not select
        markers.firstOrNull()?.id.getOrDefault()
    }

    updatePreviouslySelectedMarkerId(selectedMarker)

    if (shouldSelect && !isCategorySearch) {
        selectMarker(
                markers = markers.toTypedArray(),
                markerId = selectedMarker,
                zoom = zoom,
                animate = zoom == null
        )
    } else {
        if (isLocationlessCategorySearch) {
            centerCameraForCategorySearch()
        } else if (isLocationCategorySearch) {
            focusAllMarkers(markers.toTypedArray())
        } else {
            focusMarker(
                    markers = markers.toTypedArray(),
                    markerId = selectedMarker,
                    zoom = zoom,
                    animate = zoom == null
            )
        }
    }
}

/**
 * Since the property card list occupied the lower half of map view,
 * the visual center should below the location of the hotel,
 * so that the property marker can in the center of the upper half of map view.
 *
 * This method uses to get the visual center to make sure
 * the input position is located at the upper half of map view.
 *
 * The position is determined by Point.
 */
fun MapView.getMapStatusUpdateForVisualCenter(lat: Double, long: Double, zoom: Float?): MapStatusUpdate {
    val mapStatus = MapStatus.Builder()
            .target(LatLng(lat, long))
            .apply { if (zoom != null) zoom(zoom) }
            .targetScreen(Point(width / 2, height / 3))
            .build()
    return MapStatusUpdateFactory.newMapStatus(mapStatus)
}

fun MapView.observeWishlistLiveData(resultsListItems: List<GenericItem>, markers: MutableList<MapMarker>, lifecycleOwner: LifecycleOwner) {
    resultsListItems.forEach { genericItem ->
        (genericItem as? SearchResultsHotelTileItem)?.let { hotelItem ->
            hotelItem.wishlistLiveData.observe(lifecycleOwner) { addedToWishlist ->
                val newBadgeType = getBadgeType(addedToWishlist, hotelItem.isNewOpen)
                getDisplayedMarkerItems().firstOrNull { it.id == hotelItem.propertyCode.hashCode() }
                        ?.let { mapMarker ->
                            if (newBadgeType != mapMarker.badgeType) {
                                mapMarker.badgeType = newBadgeType
                                updateMarkerWhenWishlistChanged(mapMarker)
                            }
                        } ?: run {
                    markers.firstOrNull { it.id == hotelItem.propertyCode.hashCode() }?.let { mapMarker ->
                        if (newBadgeType != mapMarker.badgeType) {
                            mapMarker.badgeType = newBadgeType
                        }
                    }
                }
            }
        }
    }
}

internal fun MapMarker.getLayoutResId(mapPinType: MapPinType): Int {
    return when {
        isUnavailable -> if (isSelected) {
            R.layout.layout_map_pin_standard_viewing
        } else {
            R.layout.layout_map_pin_special_case
        }

        mapPinType == MapPinType.STANDARD -> if (isSelected) {
            R.layout.layout_map_pin_standard_viewing
        } else {
            R.layout.layout_map_pin_standard
        }

        else -> if (isSelected) {
            R.layout.layout_map_pin_minimized_viewing
        } else {
            R.layout.layout_map_pin_minimized
        }
    }
}

private const val MAP_CATEGORY_SEARCH_ZOOM = 0f
private const val MAP_CATEGORY_SEARCH_CENTER_LAT = 20.7243
private const val MAP_CATEGORY_SEARCH_CENTER_LONG = -39.6871
