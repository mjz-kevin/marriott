package com.marriott.components.image_zoom

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.GestureDetector.OnDoubleTapListener
import android.view.GestureDetector.SimpleOnGestureListener
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ScaleGestureDetector.SimpleOnScaleGestureListener
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.OverScroller
import androidx.appcompat.widget.AppCompatImageView
import com.marriott.components.R
import com.marriott.mrt.core.logging.TLogger
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Custom class for image zooming
 * Handles pinch to zoom in/out, image scrolling, double tap zoom, and max/min zoom animations.
 * Used GestureListener, ScaleListener, Fling, Drag, DoubleTapListener and TouchListener classes to give a smooth
 * animated zooming.
 * Inspiration taken from : https://github.com/MikeOrtiz/TouchImageView
 */
@SuppressLint("ClickableViewAccessibility")
@Suppress("NOTHING_TO_OVERRIDE", "ACCIDENTAL_OVERRIDE") // FSD-76425
class ZoomableImageView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyle: Int = 0) :
        AppCompatImageView(context, attrs, defStyle) {

    companion object {
        // Determine how much the image can be zoomed below or above the zoom boundaries,
        // before animating back to the min/max zoom boundary.
        private const val SUPER_MIN_MULTIPLIER = .75f
        private const val SUPER_MAX_MULTIPLIER = 1.25f
        private const val AUTOMATIC_MIN_ZOOM = -1.0f
        private const val DEFAULT_ZOOM_TIME = 300
    }

    // Styleable
    private var interceptParent = false

    var interceptParentTouch: Boolean
        get() = interceptParent
        set(value) {
            interceptParent = value
        }

    private var currentZoom = 1f
    private var imageActionState: ImageActionState? = null
    private var userSpecifiedMinScale = 0f
    private var minScale = 1f
    private var maxScale = 3f
    private var superMinScale = 0f
    private var superMaxScale = 0f
    private var touchMatrix: Matrix = Matrix()
    private var prevMatrix: Matrix = Matrix()
    private var floatMatrix: FloatArray = FloatArray(9)

    // By default maxScale will be used as value for double tap zoom multiplier
    private var doubleTapScale = 0f
    private var fling: Fling? = null
    private var touchScaleType: ScaleType? = null
    private var imageRenderedAtLeastOnce = false
    private var onDrawReady = false
    private var delayedZoomVariables: ZoomVariables? = null

    // Size of view and previous view size
    private var viewWidth = 0
    private var viewHeight = 0
    private var prevViewWidth = 0
    private var prevViewHeight = 0

    // Size of image when it is stretched to fit view.
    private var matchViewWidth = 0f
    private var matchViewHeight = 0f
    private var prevMatchViewWidth = 0f
    private var prevMatchViewHeight = 0f
    private var scaleDetector: ScaleGestureDetector
    private var gestureDetector: GestureDetector? = null // nullable to prevent potential NPE during touch events
    private var doubleTapListener: OnDoubleTapListener? = null
    private var userTouchListener: OnTouchListener? = null

    init {
        setupAttributes(attrs)
        scaleDetector = ScaleGestureDetector(context, ScaleListener())
        gestureDetector = GestureDetector(context, GestureListener())
        if (touchScaleType == null) {
            touchScaleType = ScaleType.FIT_CENTER
        }
        superMinScale = SUPER_MIN_MULTIPLIER * minScale
        superMaxScale = SUPER_MAX_MULTIPLIER * maxScale
        imageMatrix = touchMatrix
        scaleType = ScaleType.MATRIX
        setState(ImageActionState.NONE)
        isClickable = true
        super.setOnTouchListener(PrivateOnTouchListener())
    }

    private val isZoomed: Boolean
        get() = currentZoom != 1f

    // Gives min zoom multiplier.
    private var minZoom: Float
        get() = minScale
        set(min) {
            userSpecifiedMinScale = min
            if (min == AUTOMATIC_MIN_ZOOM) {
                if (touchScaleType == ScaleType.CENTER || touchScaleType == ScaleType.CENTER_CROP) {
                    val drawable = drawable
                    val drawableWidth = drawable!!.intrinsicWidth
                    val drawableHeight = drawable.intrinsicWidth
                    if (drawableWidth > 0 && drawableHeight > 0) {
                        val widthRatio = viewWidth.toFloat() / drawableWidth
                        val heightRatio = viewHeight.toFloat() / drawableHeight
                        minScale = if (touchScaleType == ScaleType.CENTER) {
                            min(widthRatio, heightRatio)
                        } else { // CENTER_CROP
                            min(widthRatio, heightRatio) / max(widthRatio, heightRatio)
                        }
                    }
                } else {
                    minScale = 1.0f
                }
            } else {
                minScale = userSpecifiedMinScale
            }
            superMinScale = SUPER_MIN_MULTIPLIER * minScale
        }

    /**
     * Return the point at the center of the scroll position of the zoomed image.
     */
    private val scrollPosition: PointF
        get() {
            val drawable = drawable ?: return PointF(.5f, .5f)
            val point = mapTouchPointToBitmap(viewWidth / 2.toFloat(), viewHeight / 2.toFloat(), true)
            point.x /= drawable.intrinsicWidth.toFloat()
            point.y /= drawable.intrinsicHeight.toFloat()
            return point
        }

    private val imageWidth: Float
        get() = matchViewWidth * currentZoom

    private val imageHeight: Float
        get() = matchViewHeight * currentZoom

    override fun setOnTouchListener(onTouchListener: OnTouchListener?) {
        userTouchListener = onTouchListener
    }

    override fun setImageResource(resId: Int) {
        imageRenderedAtLeastOnce = false
        super.setImageResource(resId)
        savePreviousImageValues()
        fitImageToView()
    }

    override fun setImageDrawable(drawable: Drawable?) {
        imageRenderedAtLeastOnce = false
        super.setImageDrawable(drawable)
        savePreviousImageValues()
        fitImageToView()
    }

    override fun setScaleType(type: ScaleType) {
        if (type == ScaleType.MATRIX) {
            super.setScaleType(ScaleType.MATRIX)
        } else {
            touchScaleType = type
            if (onDrawReady) {
                // Update imageView with new scaleType if already rendered.
                setZoom(this)
            }
        }
    }

    override fun getScaleType() = touchScaleType!!

    override fun onDraw(canvas: Canvas) {
        onDrawReady = true
        imageRenderedAtLeastOnce = true
        delayedZoomVariables?.let {
            setZoom(it.scale, it.focusX, it.focusY, it.scaleType)
            delayedZoomVariables = null
        }
        super.onDraw(canvas)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val drawable = drawable
        if (drawable == null || drawable.intrinsicWidth == 0 || drawable.intrinsicHeight == 0) {
            setMeasuredDimension(0, 0)
            return
        }

        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val totalViewWidth = setViewSize(widthMode, widthSize, drawable.intrinsicWidth)
        val totalViewHeight = setViewSize(heightMode, heightSize, drawable.intrinsicHeight)

        // Image view width, height must consider padding
        val width = totalViewWidth - paddingLeft - paddingRight
        val height = totalViewHeight - paddingTop - paddingBottom

        // Set view dimensions
        setMeasuredDimension(width, height)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        viewWidth = w
        viewHeight = h
        fitImageToView()
    }

    override fun canScrollHorizontally(direction: Int): Boolean {
        touchMatrix.getValues(floatMatrix)
        val x = floatMatrix[Matrix.MTRANS_X]
        return if (imageWidth < viewWidth) {
            false
        } else if (x >= -1 && direction < 0) {
            false
        } else {
            abs(x) + viewWidth + 1 < imageWidth || direction <= 0
        }
    }

    override fun canScrollVertically(direction: Int): Boolean {
        touchMatrix.getValues(floatMatrix)
        val y = floatMatrix[Matrix.MTRANS_Y]
        return if (imageHeight < viewHeight) {
            false
        } else if (y >= -1 && direction < 0) {
            false
        } else {
            abs(y) + viewHeight + 1 < imageHeight || direction <= 0
        }
    }

    /**
     * Class detects clicks and passes them on to the view's listener.
     */
    private inner class GestureListener : SimpleOnGestureListener() {

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            // Pass on to the OnDoubleTapListener if it is present, otherwise let the View handle the click.
            return doubleTapListener?.onSingleTapConfirmed(e) ?: performClick()
        }

        override fun onLongPress(e: MotionEvent) {
            performLongClick()
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent?, velocityX: Float, velocityY: Float): Boolean {
            // If a previous fling is still active, it should be cancelled
            fling?.cancelFling()
            fling = Fling(velocityX.toInt(), velocityY.toInt()).also { compatPostOnAnimation(it) }

            // FSD-76425 Embrace Crash: Its an Android Bug https://issuetracker.google.com/issues/243267018
            // As per google docs SimpleOnGestureListener#onFling e1 can nullable, but its not provided
            // Forcing null to pass through & handle here to avoid NPE if any.
            if (e1 == null || e2 == null) {
                return false
            }

            return super.onFling(e1, e2, velocityX, velocityY)
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            var consumed = false
            if (imageActionState == ImageActionState.NONE) {
                val maxZoomScale = if (doubleTapScale == 0f) maxScale else doubleTapScale
                val targetZoom = if (currentZoom == minScale) maxZoomScale else minScale
                val doubleTap = DoubleTapZoom(targetZoom, e.x, e.y, false)
                compatPostOnAnimation(doubleTap)
                consumed = true
            }
            return consumed
        }

        override fun onDoubleTapEvent(e: MotionEvent): Boolean {
            return doubleTapListener?.onDoubleTapEvent(e) ?: false
        }
    }

    /**
     * This class is responsible for handling all touch events, including dragging.
     * It sends touch events to the Scale Detector and Gesture Detector.
     */
    @SuppressWarnings("kotlin:S1125")
    private inner class PrivateOnTouchListener : OnTouchListener {

        // Remember last point position for dragging
        private val last = PointF()
        override fun onTouch(v: View, event: MotionEvent?): Boolean {
            if (drawable == null || event == null) {
                setState(ImageActionState.NONE)
                return false
            }
            scaleDetector.onTouchEvent(event)

            // Handling parent touch events while image zooming/drag (Ex: RecycleView)
            val disAllowParentTouch: Boolean = if (interceptParent) {
                event.pointerCount >= 2 || canScrollHorizontally(1) || canScrollHorizontally(-1) &&
                        (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE)
            } else {
                false
            }
            parent.requestDisallowInterceptTouchEvent(disAllowParentTouch)

            gestureDetector?.onTouchEvent(event)
            val curr = PointF(event.x, event.y)
            if (imageActionState == ImageActionState.NONE || imageActionState == ImageActionState.DRAG || imageActionState == ImageActionState.FLING) {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        last.set(curr)
                        fling?.cancelFling()
                        setState(ImageActionState.DRAG)
                    }

                    MotionEvent.ACTION_MOVE -> if (imageActionState == ImageActionState.DRAG) {
                        val deltaX = curr.x - last.x
                        val deltaY = curr.y - last.y
                        val fixTransX = getFixDragTrans(deltaX, viewWidth.toFloat(), imageWidth)
                        val fixTransY = getFixDragTrans(deltaY, viewHeight.toFloat(), imageHeight)
                        touchMatrix.postTranslate(fixTransX, fixTransY)
                        fixTrans()
                        last[curr.x] = curr.y
                    }

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> setState(ImageActionState.NONE)
                }
            }

            imageMatrix = touchMatrix
            userTouchListener?.onTouch(v, event)
            v.performClick()
            return if (interceptParent) disAllowParentTouch else true
        }
    }

    /**
     * ScaleListener detects user two finger scaling and scales image.
     */
    private inner class ScaleListener : SimpleOnScaleGestureListener() {
        override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
            setState(ImageActionState.ZOOM)
            return true
        }

        override fun onScale(detector: ScaleGestureDetector): Boolean {
            scaleImage(detector.scaleFactor.toDouble(), detector.focusX, detector.focusY, true)
            return true
        }

        override fun onScaleEnd(detector: ScaleGestureDetector) {
            super.onScaleEnd(detector)
            setState(ImageActionState.NONE)
            var animateToZoomBoundary = false
            var targetZoom: Float = currentZoom
            if (currentZoom > maxScale) {
                targetZoom = maxScale
                animateToZoomBoundary = true
            } else if (currentZoom < minScale) {
                targetZoom = minScale
                animateToZoomBoundary = true
            }
            if (animateToZoomBoundary) {
                val doubleTap = DoubleTapZoom(targetZoom, (viewWidth / 2).toFloat(), (viewHeight / 2).toFloat(), true)
                compatPostOnAnimation(doubleTap)
            }
        }
    }

    /**
     * Applies the fling graphic to the image. The values for the translation
     * are interpolated by the Scroller.
     */
    private inner class Fling(velocityX: Int, velocityY: Int) : Runnable {
        var scroller: CompatScroller
        var currX: Int
        var currY: Int

        init {
            setState(ImageActionState.FLING)
            scroller = CompatScroller(context)
            touchMatrix.getValues(floatMatrix)
            val startX = floatMatrix[Matrix.MTRANS_X].toInt()
            val startY = floatMatrix[Matrix.MTRANS_Y].toInt()
            val minX: Int
            val maxX: Int
            val minY: Int
            val maxY: Int
            if (imageWidth > viewWidth) {
                minX = viewWidth - imageWidth.toInt()
                maxX = 0
            } else {
                maxX = startX
                minX = maxX
            }
            if (imageHeight > viewHeight) {
                minY = viewHeight - imageHeight.toInt()
                maxY = 0
            } else {
                maxY = startY
                minY = maxY
            }
            scroller.fling(startX, startY, velocityX, velocityY, minX, maxX, minY, maxY)
            currX = startX
            currY = startY
        }

        override fun run() {
            // Listener runnable updated with each frame of fling animation.
            if (scroller.isFinished) {
                return
            }
            if (scroller.computeScrollOffset()) {
                val newX = scroller.currX
                val newY = scroller.currY
                val transX = newX - currX
                val transY = newY - currY
                currX = newX
                currY = newY
                touchMatrix.postTranslate(transX.toFloat(), transY.toFloat())
                fixTrans()
                imageMatrix = touchMatrix
                compatPostOnAnimation(this)
            }
        }

        fun cancelFling() {
            setState(ImageActionState.NONE)
            scroller.forceFinished(true)
        }
    }

    private inner class CompatScroller(context: Context?) {
        val overScroller: OverScroller = OverScroller(context)
        val isFinished: Boolean
            get() = overScroller.isFinished
        val currX: Int
            get() = overScroller.currX
        val currY: Int
            get() = overScroller.currY

        @SuppressWarnings("kotlin:S107")
        fun fling(
            startX: Int,
            startY: Int,
            velocityX: Int,
            velocityY: Int,
            minX: Int,
            maxX: Int,
            minY: Int,
            maxY: Int
        ) {
            overScroller.fling(startX, startY, velocityX, velocityY, minX, maxX, minY, maxY)
        }

        fun forceFinished(finished: Boolean) {
            overScroller.forceFinished(finished)
        }

        fun computeScrollOffset(): Boolean {
            overScroller.computeScrollOffset()
            return overScroller.computeScrollOffset()
        }
    }

    /**
     * Applies animated zoom in/out graphic to the image.
     */
    private inner class DoubleTapZoom(
        targetZoom: Float,
        focusX: Float,
        focusY: Float,
                                      stretchImageToSuper: Boolean
    ) : Runnable {

        private val startTime: Long = System.currentTimeMillis()
        private val startZoom: Float = currentZoom
        private val targetZoom: Float
        private val bitmapX: Float
        private val bitmapY: Float
        private val stretchImageToSuper: Boolean
        private val interpolator = AccelerateDecelerateInterpolator()
        private val startTouch: PointF
        private val endTouch: PointF

        init {
            setState(ImageActionState.ANIMATE_ZOOM)
            this.stretchImageToSuper = stretchImageToSuper
            this.targetZoom = targetZoom
            val bitmapPoint = mapTouchPointToBitmap(focusX, focusY, false)
            bitmapX = bitmapPoint.x
            bitmapY = bitmapPoint.y
            // Used for translating image during scaling
            startTouch = mapBitmapToTouchPoint(bitmapX, bitmapY)
            endTouch = PointF((viewWidth / 2).toFloat(), (viewHeight / 2).toFloat())
        }

        override fun run() {
            if (drawable == null) {
                setState(ImageActionState.NONE)
                return
            }
            val t = interpolate()
            val deltaScale = calculateDeltaScale(t)
            scaleImage(deltaScale, bitmapX, bitmapY, stretchImageToSuper)
            translateImageToCenterTouchPosition(t)
            fixScaleTrans()
            imageMatrix = touchMatrix

            // double tap runnable updates listener with every frame.
            if (t < 1f) {
                // We haven't finished zooming
                compatPostOnAnimation(this)
            } else {
                // Finished zooming
                setState(ImageActionState.NONE)
            }
        }

        /**
         * Uses interpolation to move an image so that a specific point within the image is centered at the end of a zoom.
         * Determines the starting and ending points of the image's movement.
         */
        private fun translateImageToCenterTouchPosition(t: Float) {
            val targetX = startTouch.x + t * (endTouch.x - startTouch.x)
            val targetY = startTouch.y + t * (endTouch.y - startTouch.y)
            val curr = mapBitmapToTouchPoint(bitmapX, bitmapY)
            touchMatrix.postTranslate(targetX - curr.x, targetY - curr.y)
        }

        /**
         * Gives the rate of change of zoom.
         */
        private fun interpolate(): Float {
            val currTime = System.currentTimeMillis()
            var elapsed = (currTime - startTime) / DEFAULT_ZOOM_TIME.toFloat()
            elapsed = min(1f, elapsed)
            return interpolator.getInterpolation(elapsed)
        }

        /**
         * Interpolate the current targeted zoom and get the delta from the current zoom.
         */
        private fun calculateDeltaScale(t: Float): Double {
            val zoom = startZoom + t * (targetZoom - startZoom).toDouble()
            return zoom / currentZoom
        }
    }

    /**
     * Save the current matrix and view dimensions in prevMatrix and prevView variables.
     */
    private fun savePreviousImageValues() {
        if (viewHeight != 0 && viewWidth != 0) {
            touchMatrix.getValues(floatMatrix)
            prevMatrix.setValues(floatMatrix)
            prevMatchViewHeight = matchViewHeight
            prevMatchViewWidth = matchViewWidth
            prevViewHeight = viewHeight
            prevViewWidth = viewWidth
        }
    }

    /**
     * Reading attribute values from layout xml
     */
    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            val typedArray = context.theme.obtainStyledAttributes(attrs, R.styleable.ZoomableImageView, 0, 0)
            try {
                interceptParent = typedArray.getBoolean(R.styleable.ZoomableImageView_interceptParentTouch, false)
            } catch (exception: Exception) {
                TLogger.d(tag.toString(), exception.localizedMessage)
            } finally {
                typedArray.recycle()
            }
        }
    }

    // Reset zoom and translation to initial state.
    private fun resetZoom() {
        currentZoom = 1f
        fitImageToView()
    }

    /**
     * Sets the zoom level of an image to a specified scale and
     * centers the image around a specific point(focusX, focusY)
     */
    private fun setZoom(scale: Float, focusX: Float, focusY: Float, scaleType: ScaleType?) {
        // delay calling setZoom until the view has been measured.
        if (!onDrawReady) {
            delayedZoomVariables = ZoomVariables(scale, focusX, focusY, scaleType)
            return
        }
        if (userSpecifiedMinScale == AUTOMATIC_MIN_ZOOM) {
            minZoom = AUTOMATIC_MIN_ZOOM
            if (currentZoom < minScale) {
                currentZoom = minScale
            }
        }
        if (scaleType != touchScaleType) {
            setScaleType(scaleType!!)
        }
        resetZoom()
        scaleImage(scale.toDouble(), viewWidth / 2.toFloat(), viewHeight / 2.toFloat(), true)
        touchMatrix.getValues(floatMatrix)
        floatMatrix[Matrix.MTRANS_X] = -(focusX * imageWidth - viewWidth * 0.5f)
        floatMatrix[Matrix.MTRANS_Y] = -(focusY * imageHeight - viewHeight * 0.5f)
        touchMatrix.setValues(floatMatrix)
        fixTrans()
        savePreviousImageValues()
        imageMatrix = touchMatrix
    }

    /**
     * For setting zoom from the imageView.
     */
    private fun setZoom(imageSource: ZoomableImageView) {
        val center = imageSource.scrollPosition
        setZoom(imageSource.currentZoom, center.x, center.y, imageSource.scaleType)
    }

    /**
     * Performs boundary check and fixes image matrix if out of bounds.
     */
    private fun fixTrans() {
        touchMatrix.getValues(floatMatrix)
        val transX = floatMatrix[Matrix.MTRANS_X]
        val transY = floatMatrix[Matrix.MTRANS_Y]
        val fixTransX = getFixTrans(transX, viewWidth.toFloat(), imageWidth)
        val fixTransY = getFixTrans(transY, viewHeight.toFloat(), imageHeight)
        touchMatrix.postTranslate(fixTransX, fixTransY)
    }

    /**
     * Fixes image alignment within the view when zooming quickly or when the content size is less than the view size.
     */
    private fun fixScaleTrans() {
        fixTrans()
        touchMatrix.getValues(floatMatrix)
        if (imageWidth < viewWidth) {
            val xOffset = (viewWidth - imageWidth) / 2
            floatMatrix[Matrix.MTRANS_X] = xOffset
        }
        if (imageHeight < viewHeight) {
            floatMatrix[Matrix.MTRANS_Y] = (viewHeight - imageHeight) / 2
        }
        touchMatrix.setValues(floatMatrix)
    }

    /**
     * Makes sure the image is centered correctly within the view.
     */
    private fun getFixTrans(trans: Float, viewSize: Float, contentSize: Float): Float {
        val minTrans: Float
        val maxTrans: Float
        val offset = 0f
        if (contentSize <= viewSize) {
            minTrans = offset
            maxTrans = offset + viewSize - contentSize
        } else {
            minTrans = offset + viewSize - contentSize
            maxTrans = offset
        }
        if (trans < minTrans) return -trans + minTrans
        return if (trans > maxTrans) -trans + maxTrans else 0f
    }

    private fun getFixDragTrans(
            delta: Float,
        viewSize: Float,
        contentSize: Float
    ) = if (contentSize <= viewSize) {
        0f
    } else {
        delta
    }

    /**
     * Function is called when an ImageView is loaded, resized, or when a new image is loaded.
     * It maintains the zoom state and position as per by orientationChangeFixedPixel or viewSizeChangeFixedPixel.
     * If the normalizedScale is 1, image fits the View, otherwise it maintains the zoom level and position of the image.
     */
    private fun fitImageToView() {
        if (drawable == null || drawable.intrinsicWidth == 0 || drawable.intrinsicHeight == 0) {
            return
        }

        if (userSpecifiedMinScale == AUTOMATIC_MIN_ZOOM) {
            minZoom = AUTOMATIC_MIN_ZOOM
            if (currentZoom < minScale) {
                currentZoom = minScale
            }
        }

        // Scale image for view
        var scaleX = viewWidth.toFloat() / drawable.intrinsicWidth
        var scaleY = viewHeight.toFloat() / drawable.intrinsicWidth
        when (touchScaleType) {
            ScaleType.CENTER -> {
                scaleY = 1f
                scaleX = scaleY
            }

            ScaleType.CENTER_CROP -> {
                scaleY = max(scaleX, scaleY)
                scaleX = scaleY
            }

            ScaleType.CENTER_INSIDE -> {
                scaleY = minOf(1f, scaleX, scaleY)
                scaleX = scaleY
            }

            ScaleType.FIT_CENTER, ScaleType.FIT_START, ScaleType.FIT_END -> {
                scaleY = min(scaleX, scaleY)
                scaleX = scaleY
            }

            ScaleType.FIT_XY -> Unit
            else -> Unit
        }

        // Put the image's center in the right place.
        val redundantXSpace = viewWidth - scaleX * drawable.intrinsicWidth
        val redundantYSpace = viewHeight - scaleY * drawable.intrinsicHeight
        matchViewWidth = viewWidth - redundantXSpace
        matchViewHeight = viewHeight - redundantYSpace
        if (!isZoomed && !imageRenderedAtLeastOnce) {
            // Stretch and center image to fit view
            touchMatrix.setScale(scaleX, scaleY)

            when (touchScaleType) {
                ScaleType.FIT_START -> touchMatrix.postTranslate(0f, 0f)
                ScaleType.FIT_END -> touchMatrix.postTranslate(redundantXSpace, redundantYSpace)
                else -> touchMatrix.postTranslate(redundantXSpace / 2, redundantYSpace / 2)
            }
            currentZoom = 1f
        } else {
            if (prevMatchViewWidth == 0f || prevMatchViewHeight == 0f) {
                savePreviousImageValues()
            }

            // Use the previous matrix as our starting point for the new matrix.
            prevMatrix.getValues(floatMatrix)

            // Rescale Matrix if appropriate
            floatMatrix[Matrix.MSCALE_X] = matchViewWidth / drawable.intrinsicWidth * currentZoom
            floatMatrix[Matrix.MSCALE_Y] = matchViewHeight / drawable.intrinsicHeight * currentZoom

            // TransX and TransY from previous matrix
            val transX = floatMatrix[Matrix.MTRANS_X]
            val transY = floatMatrix[Matrix.MTRANS_Y]

            // X position
            val prevActualWidth = prevMatchViewWidth * currentZoom
            val actualWidth = imageWidth
            floatMatrix[Matrix.MTRANS_X] = newTranslationAfterChange(
                transX, prevActualWidth, actualWidth,
                    prevViewWidth, viewWidth, drawable.intrinsicWidth
            )

            // Y position
            val prevActualHeight = prevMatchViewHeight * currentZoom
            val actualHeight = imageHeight
            floatMatrix[Matrix.MTRANS_Y] = newTranslationAfterChange(
                transY, prevActualHeight, actualHeight,
                    prevViewHeight, viewHeight, drawable.intrinsicHeight
            )

            // Set the matrix to the adjusted scale and translation values.
            touchMatrix.setValues(floatMatrix)
        }
        fixTrans()
        imageMatrix = touchMatrix
    }

    /**
     * Set view dimensions based on layout params.
     */
    private fun setViewSize(mode: Int, size: Int, drawableWidth: Int): Int {
        return when (mode) {
            MeasureSpec.EXACTLY -> size
            MeasureSpec.AT_MOST -> min(drawableWidth, size)
            MeasureSpec.UNSPECIFIED -> drawableWidth
            else -> size
        }
    }

    /**
     * Translates the image matrix after changes made in fitImageToView to
     * keep the fixed pixel in the same place in the View.
     */
    private fun newTranslationAfterChange(
            trans: Float,
        prevImageSize: Float,
        imageSize: Float,
            prevViewSize: Int,
        viewSize: Int,
        drawableSize: Int
    ): Float = when {
        imageSize < viewSize -> {
            // The width/height of image is less than the view's width/height. Center it.
            (viewSize - drawableSize * floatMatrix[Matrix.MSCALE_X]) * 0.5f
        }

        trans > 0 -> {
            // The image is larger than the view, but was not before the view changed. Center it.
            -((imageSize - viewSize) * 0.5f)
        }

        else -> {
            val fixedPixelPositionInImage = (-trans + 0.5f * prevViewSize) / prevImageSize
            -(fixedPixelPositionInImage * imageSize - viewSize * 0.5f)
        }
    }

    private fun setState(imageActionState: ImageActionState) {
        this.imageActionState = imageActionState
    }

    private fun scaleImage(
        deltaScale: Double,
        focusX: Float,
                           focusY: Float,
        stretchImageToSuper: Boolean
    ) {
        var deltaScaleLocal = deltaScale
        val lowerScale: Float
        val upperScale: Float
        if (stretchImageToSuper) {
            lowerScale = superMinScale
            upperScale = superMaxScale
        } else {
            lowerScale = minScale
            upperScale = maxScale
        }
        val origScale = currentZoom
        currentZoom *= deltaScaleLocal.toFloat()
        if (currentZoom > upperScale) {
            currentZoom = upperScale
            deltaScaleLocal = upperScale / origScale.toDouble()
        } else if (currentZoom < lowerScale) {
            currentZoom = lowerScale
            deltaScaleLocal = lowerScale / origScale.toDouble()
        }
        touchMatrix.postScale(deltaScaleLocal.toFloat(), deltaScaleLocal.toFloat(), focusX, focusY)
        fixScaleTrans()
    }

    /**
     * This function will transform the coordinates in the touch event to the coordinate
     * system of the drawable that the imageview contain
     *
     * @param x x-coordinate of touch event
     * @param y y-coordinate of touch event
     * @param clipToBitmap: True, to clip return value to the bounds of the bitmap size
     * @return Coordinates of the point touched, in the coordinate system of the original drawable.
     */
    private fun mapTouchPointToBitmap(x: Float, y: Float, clipToBitmap: Boolean): PointF {
        touchMatrix.getValues(floatMatrix)
        val origW = drawable.intrinsicWidth.toFloat()
        val origH = drawable.intrinsicHeight.toFloat()
        val transX = floatMatrix[Matrix.MTRANS_X]
        val transY = floatMatrix[Matrix.MTRANS_Y]
        var finalX = (x - transX) * origW / imageWidth
        var finalY = (y - transY) * origH / imageHeight
        if (clipToBitmap) {
            finalX = min(max(finalX, 0f), origW)
            finalY = min(max(finalY, 0f), origH)
        }
        return PointF(finalX, finalY)
    }

    /**
     * Inverse of mapTouchPointToBitmap. This function will transform the coordinates in the
     * drawable's coordinate system to the view's coordinate system.
     *
     * @param bx x-coordinate in original bitmap coordinate system
     * @param by y-coordinate in original bitmap coordinate system
     * @return Coordinates of the point in the view's coordinate system.
     */
    private fun mapBitmapToTouchPoint(bx: Float, by: Float): PointF {
        touchMatrix.getValues(floatMatrix)
        val origW = drawable.intrinsicWidth.toFloat()
        val origH = drawable.intrinsicHeight.toFloat()
        val px = bx / origW
        val py = by / origH
        val finalX = floatMatrix[Matrix.MTRANS_X] + imageWidth * px
        val finalY = floatMatrix[Matrix.MTRANS_Y] + imageHeight * py
        return PointF(finalX, finalY)
    }

    private fun compatPostOnAnimation(runnable: Runnable) {
        postOnAnimation(runnable)
    }

    internal data class ZoomVariables(
            var scale: Float,
            var focusX: Float,
            var focusY: Float,
            var scaleType: ScaleType?
    )

    enum class ImageActionState {
        NONE, DRAG, ZOOM, FLING, ANIMATE_ZOOM
    }
}
