package com.marriott.mrt.v10.ui.common.map_view

import android.content.Context
import android.graphics.Bitmap
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.annotation.LayoutRes
import androidx.core.view.doOnLayout
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.findViewTreeLifecycleOwner
import kotlin.Boolean

abstract class MapViewBase @JvmOverloads constructor(
        context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    @LayoutRes viewId: Int
) : FrameLayout(context, attrs, defStyleAttr), DefaultLifecycleObserver {

    protected val binding: ViewDataBinding? = DataBindingUtil.inflate(
            LayoutInflater.from(context),
        viewId,
        this,
        true
    )

    protected val displayedMarkers: MutableList<MapMarker> = mutableListOf()
    protected var currentlySelectedMarkerPosition: Int = -1

    protected var zoom: Float = MAP_DEFAULT_ZOOM
    protected var zoomForMapPin: Float = MAP_DEFAULT_ZOOM

    protected var _mapCallback: (() -> Unit)? = null
    protected var _mapCameraIdleCallback: (() -> Unit)? = null
    protected var _mapCameraMoveCallback: ((moveReason: Int) -> Unit)? = null
    protected var _mapClickCallback: ((lat: Double, long: Double) -> Unit)? = null
    protected var _markerClickCallback: ((markerId: Int) -> Unit)? = null

    companion object {
        const val MAP_DEFAULT_ZOOM = 14f
        const val MAP_DEFAULT_BOUNDS_PADDING = 300
        const val ZOOM_VALUE_TO_CHANGE = 14f
    }

    init {
        doOnLayout {
            findViewTreeLifecycleOwner()?.lifecycle?.addObserver(this)
        }
    }

    protected abstract fun buildMap()

    /**
     * Sets the zoom level of the map. This will override any default zooms or user selected zooms.
     */
    abstract fun setZoomLevel(zoom: Float)

    /**
     * Enable/Disable dragging on the map
     */
    abstract fun setAllowDragging(allowDragging: Boolean)

    /**
     * Add the provided markers to the map. Optionally you can clear the existing markers as well.
     * Note: Adds markers only when screen visible region matches marker's LatlngBounds
     */
    abstract fun addMarkers(vararg markers: MapMarker, clearPreviousMarkers: Boolean = false)

    /**
     * Clear all icons, markers,and other layers from the map.
     */
    abstract fun clearMap()

    /**
     * Attempt to focus all markers within the camera view. The center and zoom level
     * will be calculated based on the position of the provided markers. If the markers
     * are too far apart, it is not guaranteed that all markers will be visible.
     *
     * @param markers - The markers to focus on.
     * @param padding - The padding to add to the bounds. This will increase the size
     * of the bounds. Defaults to [MAP_DEFAULT_BOUNDS_PADDING] if not provided.
     */
    abstract fun focusAllMarkers(markers: Array<MapMarker>, padding: Int = MAP_DEFAULT_BOUNDS_PADDING)

    /**
     * Move the map center to the provided coordinates.
     */
    abstract fun moveCameraCenter(lat: Double, long: Double, zoom: Float? = null, animate: Boolean = false)

    /**
     * Moves Map to focus on a provided marker id. The marker will also be "selected".
     *
     * If no marker is found with the provided id, nothing will happen.
     */
    abstract fun selectMarker(
        markers: Array<MapMarker>? = null,
        markerId: Int,
        zoom: Float? = null,
        animate: Boolean = false,
        moveCamera: Boolean = true,
    )

    /**
     * Moves Map to focus on a provided marker id. The marker will also be "selected".
     *
     * If no marker is found with the provided id, nothing will happen.
     */
    abstract fun focusMarker(
        markers: Array<MapMarker>? = null,
        markerId: Int,
        zoom: Float? = null,
        animate: Boolean = false
    )

    /**
     * Deselects currently selected marker.
     *
     * If no previously selected marker, nothing will happen.
     */
    abstract fun resetSelectedMarker()

    /**
     * Check the current Map's visible region to see if any markers are visible.
     */
    abstract fun areMarkersVisible(): Boolean

    /**
     * Check to see if marker is visible on the Map's region.
     */
    abstract fun MapMarker.isMarkerVisible(): Boolean

    /**
     * Return the lat long of the camera's center.
     * @return Pair(Latitude, Longitude)
     */
    abstract fun mapCenter(): Pair<Double, Double>?

    /**
     * Function to be implemented by base classes and called when a marker is clicked.
     */
    protected abstract fun updateSelectedMarker(position: Int)

    /**
     * Function to provide a callback for when the map becomes ready.
     */
    open fun mapReadyCallback(callback: () -> Unit) {
        _mapCallback = callback
    }

    /**
     * Provide callback function to be triggered when the map's camera has become idle.
     */
    fun mapCameraIdleCallback(callback: () -> Unit) {
        _mapCameraIdleCallback = callback
    }

    /**
     * Provide callback function to be triggered when the map's camera has started moving.
     *
     * int REASON_GESTURE = 1;
     * int REASON_API_ANIMATION = 2;
     * int REASON_DEVELOPER_ANIMATION = 3;
     */
    fun mapCameraMoveCallback(callback: (moveReason: Int) -> Unit) {
        _mapCameraMoveCallback = callback
    }

    /**
     * Provide callback function to be triggered with a marker is clicked.
     */
    fun markerClickCallback(callback: (markerId: Int) -> Unit) {
        _markerClickCallback = callback
    }

    /**
     * Provide callback function to be triggered when a point on the map is tapped.
     */
    fun mapClickCallback(callback: (lat: Double, long: Double) -> Unit) {
        _mapClickCallback = callback
    }

    open fun onLowMemory() {
        //implement where needed
    }

    /**
     * Accessor to displayed marker items
     */
    fun getDisplayedMarkerItems(): List<MapMarker> = displayedMarkers

    /**
     * Accessor to the default camera zoom level
     */
    fun defaultZoomLevel(): Float = MAP_DEFAULT_ZOOM
}

/**
 * Data class to be used as a representation of a marker you would like set on the map.
 * Note, if both a icon resource id and iconBitmap are provided the iconBitmap will override the
 * resource id.
 */
data class MapMarker(
        val id: Int,
        val title: String?,
        val contentDescription: String?,
        val latitude: Double,
        val longitude: Double,
        val countryCode: String,
        @DrawableRes val icon: Int? = null,
        @DrawableRes val selectedIcon: Int? = null,
        val zIndex: Float? = null,
        val logoResId: Int = -1,
        val isUnavailable: Boolean = false,
        val bitmapGenerator: MapMarkerBitmapGenerator,
        var badgeType: BadgeType = BadgeType.NONE,
        var isSelected: Boolean = false,
        var isSeen: Boolean = false,
        var mapPinType: MapPinType = MapPinType.UNDEFINED
)

interface MapMarkerBitmapGenerator {
    fun generate(context: Context, markerItem: MapMarker, zoom: Float): Bitmap?
}

enum class MapPinType {
    UNDEFINED, STANDARD, MINIMIZED
}

enum class BadgeType {
    NONE, ADDED_TO_WISHLIST, NEW_OPENING
}