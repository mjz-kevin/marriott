package com.marriott.mrt.v10.core.glide

import android.annotation.SuppressLint
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.Drawable
import android.graphics.drawable.DrawableWrapper
import android.util.TypedValue
import androidx.annotation.ColorInt
import androidx.annotation.Px
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.request.transition.Transition
import com.bumptech.glide.request.transition.TransitionFactory

/**
 * [TransitionFactory] that builds the [GlideIndicatorTransition] used to display an indicator that
 * can be used to visually see what data source an image was populated from.
 *
 * Indicator colors:
 * - Blue = Local resource
 * - Green = Memory cache
 * - Yellow = Disk cache
 * - Red = Remote load
 */
internal class GlideIndicatorTransitionFactory : TransitionFactory<Drawable> {
    override fun build(dataSource: DataSource?, isFirstResource: Boolean): Transition<Drawable> {
        return GlideIndicatorTransition(dataSource)
    }
}

/**
 * Glide [Transition] that use's the Transition adapter to draw the [IndicatorDrawable]
 */
private class GlideIndicatorTransition(val dataSource: DataSource?) : Transition<Drawable> {

    private var indicatorSize: Int = 0

    override fun transition(current: Drawable?, adapter: Transition.ViewAdapter?): Boolean {
        adapter?.apply {
            if (indicatorSize == 0) {
                indicatorSize = TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP, 24f, view.resources.displayMetrics
                )
                        .toInt()
            }

            setDrawable(IndicatorDrawable(current, getIndicatorColor(dataSource), indicatorSize))
        }

        return true
    }

    @ColorInt
    private fun getIndicatorColor(dataSource: DataSource?): Int {
        return when (dataSource) {
            DataSource.LOCAL -> Color.BLUE
            DataSource.MEMORY_CACHE -> Color.GREEN
            DataSource.DATA_DISK_CACHE, DataSource.RESOURCE_DISK_CACHE -> Color.YELLOW
            DataSource.REMOTE -> Color.RED
            else -> Color.TRANSPARENT
        }
    }
}

/**
 * [DrawableWrapper] that wraps the existing Drawable and draws the indicator on it's canvas.
 */
@SuppressLint("RestrictedApi")
private class IndicatorDrawable(
        drawable: Drawable?,
        @ColorInt indicatorColor: Int,
        @param:Px private val indicatorSize: Int
) : DrawableWrapper(drawable) {

    private val indicator: Path = createIndicator(indicatorSize.toFloat())
    private val paint = Paint().apply {
        color = indicatorColor
        alpha = 128
    }

    @SuppressLint("CanvasSize")
    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        canvas.translate((canvas.width - indicatorSize).toFloat(), 0.0f)
        canvas.drawPath(indicator, paint)
    }

    private fun createIndicator(size: Float) = Path().apply {
        moveTo(0.0f, 0.0f)
        lineTo(size, 0.0f)
        lineTo(size, size)
        close()
    }
}
