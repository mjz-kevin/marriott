package com.marriott.mrt.v10.ui.common.map_view

import android.content.Context
import android.util.AttributeSet
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.baidu.mapapi.CoordType
import com.baidu.mapapi.SDKInitializer
import com.baidu.mapapi.map.BaiduMap
import com.baidu.mapapi.map.BitmapDescriptor
import com.baidu.mapapi.map.BitmapDescriptorFactory
import com.baidu.mapapi.map.LogoPosition
import com.baidu.mapapi.map.MapPoi
import com.baidu.mapapi.map.MapStatus
import com.baidu.mapapi.map.MapStatusUpdateFactory
import com.baidu.mapapi.map.Marker
import com.baidu.mapapi.map.MarkerOptions
import com.baidu.mapapi.model.LatLng
import com.baidu.mapapi.model.LatLngBounds
import com.marriott.components.view_extensions.setImportantForAccessibility
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isDarkModeEnabled
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.LayoutMapTileViewBinding
import com.marriott.mrt.v10.core.map.BaiduMapIntentBuilder
import com.marriott.mrt.v10.features.booking.sub_features.search_results.utils.getMapPinType
import com.marriott.mrt.v10.features.booking.sub_features.search_results.utils.getMapStatusUpdateForVisualCenter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

class MapView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : MapViewBase(context, attrs, defStyleAttr, R.layout.layout_map_tile_view) {

    private var baiduMap: BaiduMap? = null
    private val displayedBaiduMarkers: MutableList<Marker> = mutableListOf()
    private val viewBinding: LayoutMapTileViewBinding by lazy {
        (binding as LayoutMapTileViewBinding)
    }

    init {
        viewBinding.layoutMapTileMapView.onCreate(context, null)
    }

    companion object {
        private const val ANIMATE_MOVE_DURATION = 1500
        private val TAG by lazy { MapView::class.simpleName }

        fun getMaskedCoordinates(latitude: Double, longitude: Double, countryCode: String? = null): LatLng =
                BaiduMapIntentBuilder.convertCoordinates(latitude, longitude, countryCode.orEmpty())
    }

    override fun buildMap() {
        if (baiduMap == null) {
            return
        }

        baiduMap = viewBinding.layoutMapTileMapView.map
        viewBinding.layoutMapTileMapView.showZoomControls(false)
        baiduMap?.mapType = BaiduMap.MAP_TYPE_NORMAL
        viewBinding.layoutMapTileMapView.logoPosition = LogoPosition.logoPostionRightTop

        _mapCallback?.invoke()
        viewBinding.layoutMapTileMapView.enableDarkModel(TAG, context)

        baiduMap?.setOnMapClickListener(object : BaiduMap.OnMapClickListener {
            override fun onMapClick(point: LatLng?) {
                point?.let {
                    _mapClickCallback?.invoke(point.latitude, point.longitude)
                }
            }

            override fun onMapPoiClick(p0: MapPoi?) {
                // Not needed
            }

        })

        baiduMap?.setOnMarkerClickListener { baiduMarker ->
            displayedMarkers.indexOfFirst {
                it.latitude == baiduMarker.position.latitude &&
                        it.longitude == baiduMarker.position.longitude
            }.let {
                if (it != -1) {
                    updateSelectedMarker(it)
                    prioritizeZIndex(it)
                    _markerClickCallback?.invoke(displayedMarkers[it].id)
                }
            }
            true
        }

        baiduMap?.setOnMapStatusChangeListener(object : BaiduMap.OnMapStatusChangeListener {
            override fun onMapStatusChangeStart(p0: MapStatus?) {}

            override fun onMapStatusChangeStart(p0: MapStatus?, p1: Int) {
                _mapCameraMoveCallback?.invoke(p1)
            }

            override fun onMapStatusChange(p0: MapStatus?) {}

            override fun onMapStatusChangeFinish(p0: MapStatus?) {
                _mapCameraIdleCallback?.invoke()
                updateMarkerWhenZoomChanged(p0?.zoom)
            }
        })
    }

    private fun updateMarkerWhenZoomChanged(zoom: Float?) {
        zoom ?: return

        zoomForMapPin = zoom
        val mapPinType = getMapPinType(zoom)

        for (markerItem in displayedMarkers) {
            val marker = displayedBaiduMarkers.find { marker ->
                marker.position.longitude == markerItem.longitude &&
                        marker.position.latitude == markerItem.latitude
            }
            if (marker != null && markerItem.isMarkerVisible()) {
                if (markerItem.mapPinType != mapPinType) {
                    markerItem.mapPinType = mapPinType
                    marker.icon = generateIcon(markerItem)
                }
            }
        }
    }

    override fun setZoomLevel(zoom: Float) {
        this.zoom = zoom
        baiduMap?.animateMapStatus(MapStatusUpdateFactory.zoomTo(zoom))
    }

    override fun setAllowDragging(allowDragging: Boolean) {
        baiduMap?.uiSettings?.setAllGesturesEnabled(allowDragging)
    }

    override fun addMarkers(vararg markers: MapMarker, clearPreviousMarkers: Boolean) {
        if (clearPreviousMarkers) {
            clearMap()
        }

        for (markerItem in markers) {
            val isDisplayMarkerCreated = displayedBaiduMarkers.find { marker ->
                marker.position.longitude == markerItem.longitude &&
                        marker.position.latitude == markerItem.latitude
            } != null
            if (markerItem.isMarkerVisible() && !isDisplayMarkerCreated) {
                addMarker(markerItem)
            }
        }
    }

    override fun mapReadyCallback(callback: () -> Unit) {
        super.mapReadyCallback(callback)
        if (baiduMap != null) {
            callback.invoke()
        }
    }

    override fun clearMap() {
        currentlySelectedMarkerPosition = -1
        displayedBaiduMarkers.forEach {
            it.remove()
        }
        displayedMarkers.clear()
        displayedBaiduMarkers.clear()
    }

    override fun focusAllMarkers(markers: Array<MapMarker>, padding: Int) {
        baiduMap?.animateMapStatus(
                MapStatusUpdateFactory.newLatLngBounds(
                        LatLngBounds.Builder().apply {
                            markers.forEach { include(LatLng(it.latitude, it.longitude)) }
                        }.build(),
                        padding,
                        padding
                )
        )
    }

    override fun moveCameraCenter(lat: Double, long: Double, zoom: Float?, animate: Boolean) {
        val zoom = if (zoom != null || baiduMap?.mapStatus?.zoom.getOrDefault() < this.zoom) {
            (zoom ?: this.zoom).also {
                this.zoom = it
            }
        } else {
            null
        }
        val mapUpdate = getMapStatusUpdateForVisualCenter(lat, long, zoom)

        baiduMap?.run {
            if (animate) {
                animateMapStatus(mapUpdate, ANIMATE_MOVE_DURATION)
            } else {
                setMapStatus(mapUpdate)
            }
        }
    }

    override fun selectMarker(
        markers: Array<MapMarker>?,
        markerId: Int,
        zoom: Float?,
        animate: Boolean,
        moveCamera: Boolean,
    ) {
        addNewMarkerToDisplayList(markerId, markers)

        val indexOfItem = displayedMarkers.indexOfFirst { it.id == markerId }
        if (indexOfItem != -1) {
            displayedBaiduMarkers.getOrNull(indexOfItem)?.let {
                if (moveCamera) {
                    moveCameraCenter(it.position.latitude, it.position.longitude, zoom = zoom, animate = animate)
                }
                prioritizeZIndex(indexOfItem)
                updateSelectedMarker(indexOfItem)
            }
        }
    }

    fun updateMarkerWhenWishlistChanged(markerItem: MapMarker) {
        val marker = displayedBaiduMarkers.find { marker ->
            marker.position.longitude == markerItem.longitude &&
                    marker.position.latitude == markerItem.latitude
        }

        if (marker != null) {
            marker.icon = generateIcon(markerItem)
        }
    }

    override fun focusMarker(markers: Array<MapMarker>?, markerId: Int, zoom: Float?, animate: Boolean) {
        addNewMarkerToDisplayList(markerId, markers)

        val indexOfItem = displayedMarkers.indexOfFirst { it.id == markerId }
        if (indexOfItem != -1) {
            displayedBaiduMarkers.getOrNull(indexOfItem)?.let {
                moveCameraCenter(it.position.latitude, it.position.longitude, zoom = zoom, animate = animate)
                prioritizeZIndex(indexOfItem)
            }
        }
    }

    override fun resetSelectedMarker() {
        displayedBaiduMarkers.getOrNull(currentlySelectedMarkerPosition)?.let {
            updateSelectedMarker(-1)
        }
    }

    override fun areMarkersVisible(): Boolean =
            displayedBaiduMarkers.firstOrNull {
                baiduMap?.mapStatus?.bound?.contains(it.position).getOrFalse()
            } != null

    override fun MapMarker.isMarkerVisible() =
            baiduMap?.mapStatus?.bound
                    ?.contains(LatLng(latitude, longitude)).getOrFalse()

    override fun mapCenter(): Pair<Double, Double>? = baiduMap?.mapStatus?.target?.let {
        Pair(it.latitude, it.longitude)
    }

    private fun generateIcon(mapMarker: MapMarker): BitmapDescriptor {
        return BitmapDescriptorFactory.fromBitmap(mapMarker.bitmapGenerator.generate(context, mapMarker, zoomForMapPin))
    }

    override fun updateSelectedMarker(position: Int) {
        if (position != currentlySelectedMarkerPosition) {
            //update previously selected item
            displayedBaiduMarkers.getOrNull(currentlySelectedMarkerPosition)?.let { baiduMarker ->
                val mapMarker = displayedMarkers[currentlySelectedMarkerPosition]
                mapMarker.isSelected = false
                baiduMarker.icon = generateIcon(mapMarker)
            }

            displayedBaiduMarkers.getOrNull(position)?.let { baiduMarker ->
                val mapMarker = displayedMarkers[position]
                mapMarker.isSelected = true
                mapMarker.isSeen = true
                baiduMarker.icon = generateIcon(mapMarker)
            }

            currentlySelectedMarkerPosition = position
        }

    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        currentlySelectedMarkerPosition = -1
        baiduMap = viewBinding.layoutMapTileMapView.map
        baiduMap?.setOnMapLoadedCallback { buildMap() }
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        viewBinding.layoutMapTileMapView.onResume()
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        viewBinding.layoutMapTileMapView.onPause()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        baiduMap?.clear()
        viewBinding.layoutMapTileMapView.onDestroy()
    }

    /**
     * Arranges markers to display the selected on the top.
     * Unavailable markers will have a zIndex of -1 and we are keeping the same.
     * Others are prioritized in the order of index.
     */
    private fun prioritizeZIndex(selectedItemPosition: Int) {
        displayedBaiduMarkers.forEachIndexed { index, marker ->
            marker.zIndex = when {
                index == selectedItemPosition -> displayedBaiduMarkers.size
                marker.zIndex >= 0 -> index
                else -> -1
            }
        }
    }

    private fun addMarker(markerItem: MapMarker) {
        val markerAdded = baiduMap?.addOverlay(
                MarkerOptions().apply {
                    tag = markerItem.id

                    icon(generateIcon(markerItem))

                    markerItem.title?.let {
                        title(it)
                    }
                    // specifies marker position in overlapping scenarios
                    markerItem.zIndex?.let {
                        zIndex(it.toInt())
                    }
                    position(LatLng(markerItem.latitude, markerItem.longitude))
                    draggable(false)
                    setImportantForAccessibility(false)
                }
        )
        markerAdded?.let {
            displayedMarkers.add(markerItem)
            displayedBaiduMarkers.add(markerAdded as Marker)
        }
    }

    /**
     *  adds new marker to [displayedMarkers] if not already contained in the list
     */
    private fun addNewMarkerToDisplayList(markerId: Int, markers: Array<MapMarker>?) {
        displayedMarkers.indexOfFirst { it.id == markerId }.let { index ->
            if (index == -1) {
                markers?.firstOrNull { marker -> marker.id == markerId }?.let { mapMarker ->
                    addMarker(mapMarker)
                }
            }
        }
    }
}

/**
 * Initialize Baidu Map SDK
 */
fun Context.initializeMap() {
    // new permission requirement as of v7.5
    // https://lbsyun.baidu.com/index.php?title=androidsdk/guide/create-project/attention
    SDKInitializer.setAgreePrivacy(this, true)
    SDKInitializer.initialize(applicationContext)
    SDKInitializer.setCoordType(CoordType.BD09LL)
}

private const val DARK_STYLE_FILE_NAME = "custom_map_config_dark.sty"

/**
 * Method used to change map styling to dark mode when the device settings
 * are in dark mode.
 *
 * NOTE: Dark map style file (per baidu map editor) is for v7.5.3 or earlier.
 * https://lbsyun.baidu.com/index.php?title=androidsdk/guide/create-map/custommap
 */
fun com.baidu.mapapi.map.MapView.enableDarkModel(tag: String?, context: Context) {
    if (context.isDarkModeEnabled()) {
        findViewTreeLifecycleOwner()?.lifecycleScope?.launch(Dispatchers.IO) {
            val parentPath = context.cacheDir.absolutePath
            val path = "$parentPath/$DARK_STYLE_FILE_NAME"
            val customStyleFile = File(path)

            if (!customStyleFile.exists()) {
                addDarkModeStyleToCacheDir(tag, context = context, customStyleFile)
            }

            withContext(Dispatchers.Main) {
                this@enableDarkModel.setMapCustomStylePath(path)
                this@enableDarkModel.setMapCustomStyleEnable(true)
            }
        }
    }
}

private fun addDarkModeStyleToCacheDir(tag: String?, context: Context, customStyleFile: File) {
    var outputStream: FileOutputStream? = null
    var inputStream: InputStream? = null
    try {
        inputStream = context.resources.openRawResource(R.raw.custom_map_config_dark)
        val buffer = ByteArray(inputStream.available())
        inputStream.read(buffer)
        customStyleFile.createNewFile()
        outputStream = FileOutputStream(customStyleFile)
        outputStream.write(buffer)
    } catch (e: IOException) {
        TLogger.e(tag, "Copy custom style file failed", e)
    } finally {
        try {
            inputStream?.close()
            outputStream?.close()
        } catch (e: IOException) {
            TLogger.e(tag, "Closing stream failed", e)
        }
    }
}
