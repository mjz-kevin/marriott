package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.core.vm.launchIO
import com.marriott.mrt.v10.features.booking.sub_features.search_results.utils.observeWishlistLiveData
import com.marriott.mrt.v10.features.booking.sub_features.search_results.utils.setMapMarkers
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileItem
import com.marriott.mrt.v10.ui.common.map_view.MapMarker
import com.marriott.mrt.v10.ui.common.map_view.MapView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SearchResultsMapView(
    isLoading: Boolean,
    onMarkerClick: (Int) -> Unit,
    updateHotelCarouselVisibility: (Boolean) -> Unit,
    updateSearchAreaButtonVisibility: (Boolean) -> Unit,
    onMapReady: (MapController) -> Unit,
    collapsedBottomSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val markers = remember { mutableListOf<MapMarker>() }
    var previouslySelectedMarkerId: Int? by rememberSaveable { mutableStateOf(null) }
    val scope = rememberCoroutineScope()
    val currentIsLoading by rememberUpdatedState(isLoading)
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
            modifier = modifier.fillMaxSize(),
            factory = {
                MapView(it).apply {
                    scope.launchIO {
                        delay(SCREEN_TRANSITION_DURATION)
                        withContext(Dispatchers.Main) {
                            mapReadyCallback {
                                markerClickCallback { selectedMarkerId ->
                                    previouslySelectedMarkerId = selectedMarkerId
                                    selectMarker(
                                            markers = markers.toTypedArray(),
                                            markerId = selectedMarkerId,
                                            animate = true
                                    )
                                    onMarkerClick(selectedMarkerId)
                                    collapsedBottomSheet()
                                }

                                mapClickCallback { _, _ ->
                                    previouslySelectedMarkerId = null
                                    updateHotelCarouselVisibility(false)
                                    resetSelectedMarker()
                                    collapsedBottomSheet()
                                }

                                mapCameraMoveCallback { moveReason ->
                                    scope.launch {
                                        if (moveReason == REASON_GESTURE) {
                                            previouslySelectedMarkerId = null
                                            resetSelectedMarker()
                                            if (markers.isNotEmpty()) {
                                                delay(CAMERA_MOVE_CALL_BACK_DELAY)
                                                addMarkers(
                                                        markers = markers.toTypedArray(),
                                                        clearPreviousMarkers = false
                                                )
                                            }
                                            updateHotelCarouselVisibility(false)
                                            collapsedBottomSheet()
                                        } else if (moveReason == REASON_DEVELOPER_ANIMATION) {
                                            if (markers.isNotEmpty()) {
                                                delay(CAMERA_MOVE_CALL_BACK_DELAY)
                                                addMarkers(
                                                        markers = markers.toTypedArray(),
                                                        clearPreviousMarkers = false
                                                )
                                            }
                                        }
                                    }
                                }

                                mapCameraIdleCallback {
                                    if (currentIsLoading || getDisplayedMarkerItems().isEmpty()) {
                                        return@mapCameraIdleCallback //do nothing until fully loaded
                                    }
                                    updateSearchAreaButtonVisibility(
                                            !areMarkersVisible()
                                    )
                                }

                                onMapReady(object : MapController {
                                    override fun selectMarker(
                                        markerId: Int,
                                        moveCamera: Boolean,
                                    ) {
                                        this@apply.selectMarker(
                                                markers = markers.toTypedArray(),
                                                markerId = markerId,
                                                animate = true,
                                                moveCamera = moveCamera,
                                        )
                                    }

                                    override fun mapCenter(): Pair<Double, Double>? {
                                        return this@apply.mapCenter()
                                    }

                                    override fun moveCameraCenter(lat: Double, long: Double) {
                                        this@apply.moveCameraCenter(
                                                lat = lat,
                                                long = long,
                                                zoom = defaultZoomLevel(),
                                                animate = true
                                        )
                                    }

                                    override fun setMapMarkers(
                                            resultsListItems: List<GenericItem>,
                                            isFullPrice: Boolean?,
                                            isCategorySearch: Boolean,
                                            hasLocation: Boolean,
                                            searchLocationLat: Double,
                                            searchLocationLong: Double,
                                            moveCamera: Boolean,
                                    ) {
                                        this@apply.setMapMarkers(
                                                context = context,
                                                resultsListItems = resultsListItems,
                                                isFullPrice = isFullPrice,
                                                isCategorySearch = isCategorySearch,
                                                hasLocation = hasLocation,
                                                searchLocationLat = searchLocationLat,
                                                searchLocationLong = searchLocationLong,
                                                previouslySelectedMarkerId = previouslySelectedMarkerId,
                                                updatePreviouslySelectedMarkerId = { selectedMarkerId ->
                                                    previouslySelectedMarkerId =
                                                            selectedMarkerId
                                                },
                                                markers = markers,
                                                moveCamera = moveCamera,
                                        )
                                        this@apply.observeWishlistLiveData(resultsListItems, markers, lifecycleOwner)
                                        resultsListItems.forEach { genericItem ->
                                            (genericItem as? SearchResultsHotelTileItem)?.onHotelTileCreated(lifecycleOwner)
                                        }
                                    }

                                    override fun getPreviouslySelectedMarkerId(): Int? {
                                        return previouslySelectedMarkerId
                                    }

                                    override fun updatePreviouslySelectedMarkerId(
                                            selectedMarkerId: Int?
                                    ) {
                                        previouslySelectedMarkerId = selectedMarkerId
                                    }

                                    override fun getMarkers(): List<MapMarker> {
                                        return markers
                                    }

                                    override fun clearMarkers(): MutableList<MapMarker> {
                                        markers.clear()
                                        return markers
                                    }
                                })
                            }
                        }
                    }
                }
            },
            update = {
                it.requestFocus()
            }
    )
}

interface MapController {
    fun selectMarker(markerId: Int, moveCamera: Boolean = true)
    fun clearMarkers(): MutableList<MapMarker>
    fun mapCenter(): Pair<Double, Double>?
    fun moveCameraCenter(lat: Double, long: Double)
    fun setMapMarkers(
            resultsListItems: List<GenericItem>,
            isFullPrice: Boolean?,
            isCategorySearch: Boolean,
            hasLocation: Boolean,
            searchLocationLat: Double,
            searchLocationLong: Double,
            moveCamera: Boolean = true,
    )

    fun getPreviouslySelectedMarkerId(): Int?
    fun updatePreviouslySelectedMarkerId(selectedMarkerId: Int?)
    fun getMarkers(): List<MapMarker>
}

private const val SCREEN_TRANSITION_DURATION = 500L
private const val CAMERA_MOVE_CALL_BACK_DELAY = 500L
private const val REASON_GESTURE = 1
private const val REASON_DEVELOPER_ANIMATION = 3