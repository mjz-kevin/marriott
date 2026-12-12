package com.marriott.mrt.v10.ui.common.map_tile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.annotation.DrawableRes
import androidx.annotation.LayoutRes
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.findViewTreeLifecycleOwner
import com.google.android.material.card.MaterialCardView
import com.marriott.components.R

abstract class MapTileViewBase @JvmOverloads constructor(
        context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    @LayoutRes viewId: Int,
) : MaterialCardView(context, attrs, defStyleAttr), DefaultLifecycleObserver {

    protected val binding: ViewDataBinding? = DataBindingUtil.inflate(
            LayoutInflater.from(context),
        viewId,
        this,
        true
    )
    protected var onMapClick: (() -> Unit)? = null

    protected var latitude: Double? = null
    protected var longitude: Double? = null
    protected var countryCode: String? = null
    protected var zoom: Float = 14f
    protected var dragging: Boolean = false
    protected var markerIcon: Int? = null
    protected var mapStatus: MapTileStatus = MapTileStatus.MapLoading
        set(value) {
            _mapCallback?.invoke(value)
        }
    protected var _mapCallback: ((MapTileStatus) -> Unit)? = null

    init {
        doOnLayout {
            findViewTreeLifecycleOwner()?.lifecycle?.addObserver(this)
        }

        setupAttributes(attrs)
    }

    open fun buildMap() {
        mapStatus = MapTileStatus.MapLoading
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            val typedArray = context.theme.obtainStyledAttributes(
                attrs,
                R.styleable.MapTileView,
                0,
                0
            )

            typedArray.getResourceId(
                R.styleable.MapTileView_marker,
                -1
            ).let {
                if (it != -1) {
                    setMarker(it)
                }
            }

            setAllowDragging(typedArray.getBoolean(R.styleable.MapTileView_draggable, false))
            setZoomLevel(typedArray.getFloat(R.styleable.MapTileView_zoom, zoom))

            val latitude = typedArray.getFloat(R.styleable.MapTileView_latitude, 0f)
            val longitude = typedArray.getFloat(R.styleable.MapTileView_longitude, 0f)
            val countryCode = typedArray.getString(R.styleable.MapTileView_countryCode)

            if (latitude != 0f && longitude != 0f) {
                setLatLong(latitude.toDouble(), longitude.toDouble(), countryCode)
            }
        }
    }

    private fun buildMapInternal() {
        if (mapStatus == MapTileStatus.MapReady && latitude != null && longitude != null) {
            buildMap()
        }
    }

    fun setLatLong(lat: Double, long: Double, countryCode: String? = null) {
        this.latitude = lat
        this.longitude = long
        this.countryCode = countryCode

        buildMapInternal()
    }

    fun setZoomLevel(zoom: Float) {
        this.zoom = zoom
        buildMapInternal()
    }

    fun setAllowDragging(allowDragging: Boolean) {
        this.dragging = allowDragging
        buildMapInternal()
    }

    fun setMarker(@DrawableRes marker: Int) {
        this.markerIcon = marker
        buildMapInternal()
    }

    fun setMapCallback(callback: (MapTileStatus) -> Unit) {
        _mapCallback = callback
    }

    open fun onLowMemory() {
        //implement where needed
    }

    /**
     * Vector Drawables can't be used out of the box for image assets on markers.
     * This allows them to work
     */
    protected fun bitmapFromVector(
        vectorResId: Int
    ): Bitmap? = ContextCompat.getDrawable(context, vectorResId)?.let { vectorDrawable ->
        vectorDrawable.setBounds(
            0,
            0,
            vectorDrawable.intrinsicWidth,
            vectorDrawable.intrinsicHeight
        )
        val bitmap = Bitmap.createBitmap(
                vectorDrawable.intrinsicWidth,
                vectorDrawable.intrinsicHeight,
                Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        vectorDrawable.draw(canvas)

        return bitmap
    }

    /**
     * Functional Click Listener for receiving clicks that happen on the view as a whole.
     *
     * DataBinding:
     * app:onMapClickListener="@{() -> yourinterface.yourFunction()}"
     */
    fun setOnMapClickListener(onMapClick: () -> Unit) {
        this.onMapClick = onMapClick
    }
}

@BindingAdapter(value = ["latitude", "longitude", "countryCode"], requireAll = false)
fun MapTileViewBase.setLatitudeLongitude(lat: Double, long: Double, countryCode: String?) {
    this.setLatLong(lat, long, countryCode)
}

sealed class MapTileStatus {
    object MapReady : MapTileStatus()
    object MapLoading : MapTileStatus()
    object MapError : MapTileStatus()
}
