package com.marriott.mrt.v10.ui.common.map_tile

import android.content.Context
import android.util.AttributeSet
import androidx.lifecycle.LifecycleOwner
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LayoutMapTileViewBinding
import com.marriott.mrt.v10.core.map.BaiduMapIntentBuilder
import com.marriott.mrt.v10.ui.common.map_view.enableDarkModel

class MapTileView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : MapTileViewBase(
        context,
        attrs,
        defStyleAttr,
        R.layout.layout_map_tile_view
),
        com.baidu.mapapi.map.BaiduMap.OnMapClickListener {

    private var baiduMap: com.baidu.mapapi.map.BaiduMap? = null

    private val viewBinding: LayoutMapTileViewBinding by lazy {
        binding as LayoutMapTileViewBinding
    }

    private val TAG by lazy { MapTileView::class.simpleName }

    override fun onFinishInflate() {
        super.onFinishInflate()
        viewBinding.layoutMapTileMapView.onCreate(context, null)
    }

    override fun buildMap() {
        baiduMap?.uiSettings?.isZoomGesturesEnabled = false
        baiduMap?.uiSettings?.setAllGesturesEnabled(dragging)
        baiduMap?.isMyLocationEnabled = false

        viewBinding.layoutMapTileMapView.enableDarkModel(TAG, context)
        val maskedLatLng = getMaskedCoordinates()

        baiduMap?.setMapStatus(com.baidu.mapapi.map.MapStatusUpdateFactory.newLatLng(maskedLatLng))
        markerIcon?.let {
            val markerOptions = com.baidu.mapapi.map.MarkerOptions()
                    .position(maskedLatLng)
                    .zIndex(7)
                    .icon(com.baidu.mapapi.map.BitmapDescriptorFactory.fromBitmap(bitmapFromVector(it)))
                    .draggable(false)
            baiduMap?.addOverlay(markerOptions)
        }

        baiduMap?.setOnMapClickListener(this)
    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        baiduMap = viewBinding.layoutMapTileMapView.map
        viewBinding.layoutMapTileMapView.showZoomControls(false)
        baiduMap?.mapType = com.baidu.mapapi.map.BaiduMap.MAP_TYPE_NORMAL
        baiduMap?.setOnMapLoadedCallback { buildMap() }
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        viewBinding.layoutMapTileMapView.alpha = 1f
        viewBinding.layoutMapTileMapView.onResume()
    }

    override fun onPause(owner: LifecycleOwner) {
        viewBinding.layoutMapTileMapView.alpha = 0f
        super.onPause(owner)
        viewBinding.layoutMapTileMapView.onPause()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        baiduMap?.clear()
        viewBinding.layoutMapTileMapView.onDestroy()
    }

    private fun getMaskedCoordinates(): com.baidu.mapapi.model.LatLng? {
        return if (latitude != null && longitude != null) {
            BaiduMapIntentBuilder.convertCoordinates(latitude!!, longitude!!, countryCode.orEmpty())
        } else {
            null
        }
    }

    override fun onMapClick(latLng: com.baidu.mapapi.model.LatLng?) {
        onMapClick?.invoke()
    }

    override fun onMapPoiClick(p0: com.baidu.mapapi.map.MapPoi?) {
        onMapClick?.invoke()
    }
}
