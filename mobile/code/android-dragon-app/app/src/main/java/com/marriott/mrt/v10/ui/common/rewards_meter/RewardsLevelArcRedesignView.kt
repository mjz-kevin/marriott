package com.marriott.mrt.v10.ui.common.rewards_meter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.annotation.ColorRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * This class is used to show the Member Level Arc in AccountHub screen with different levels
 */
class RewardsLevelArcRedesignView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    // The Start Angle is actually 180 degrees clockwise (down) from 0 degrees (3 o'clock)
    private val startAngle = 180f

    // The Sweep Angle is how many degrees clockwise from the start angle.
    private val sweepAngle = 180f

    // View dimensions
    private var widthOffset = 0f
    private var heightOffset = 0f
    private var viewWidth = 0f
    private var viewHeight = 0f

    private var minValue = 0
    private var maxValue = 0
    private var nightsValue = 0
    private var finalNightsValue = 0
    private var isNoPointsMember: Boolean = false
    private var growAnimationRadius = 0f

    // Paint color values
    @ColorRes
    private var meterColor = 0

    @ColorRes
    private var textColor = 0

    @ColorRes
    private var meterFillColor = 0

    @ColorRes
    private var meterNoPointsColor = 0

    private var animationColorsArray: MutableList<Int>? = ArrayList()

    // Canvas Drawing Fields
    private val arcPaint: Paint = Paint()
    private val arcFillPaint: Paint = Paint()
    private val textPaint: TextPaint = TextPaint()
    private val checkMarkPaint: Paint = Paint()
    private val arcRect: RectF = RectF()
    private var levelAchieved = 0
    private val startAnglesArray = ArrayList<Float>()
    private var arcRadius = 0f
    internal val levels: IntArray =
            context.resources.getIntArray(R.array.reward_redesign_arc_levels)
    private val heightPercentValue = TypedValue()
    private val textBounds = Rect()
    private var isFillingArcNeeded = false
    private var checkMarkDrawable: Int = R.drawable.ic_arc_check_member_10
    private var checkMarkDrawableBitmap: Bitmap? = null
    private var checkMarkRectFList = ArrayList<RectF>()
    private var isAnimationInProgress = false

    companion object {
        internal const val ANIMATION_NIGHTS_START_DELAY = 1300L
        internal const val ANIMATION_NIGHTS_DURATION = 1700L
        private const val DISPLAY_TEXT_Y_OFFSET = 7f
        private const val DISPLAY_TEXT_X_OFFSET_3CHAR = 20f
        private const val DISPLAY_TEXT_X_OFFSET_2CHAR = 13f
        private const val DISPLAY_TEXT_X_OFFSET_1CHAR = 9f
        private const val ANGLE_START = 180f
        private const val ANGLE_MAX = 360f
        private const val ARC_ZERO_LEVEL_FONT_SIZE = 28f
        private const val ARC_DEFAULT_LEVEL_FONT_SIZE = 26f
        private const val ARC_MAX_LEVEL_FONT_SIZE = 23f
        private const val LEVEL_LENGTH_0_TO_9 = 1
        private const val LEVEL_LENGTH_10_TO_99 = 2
        private const val REDESIGN_ARC_VISIBLE_INDICATOR = 0f
        private const val PERCENTAGE_MAX = 100
    }

    init {
        setupAttributes(attrs)
        context.resources.getValue(
                R.dimen.rewards_meter_view_height_percent,
                heightPercentValue,
                true
        )
        // Get any scaled dimensions
        val strokeWidth = context.resources.getDimensionPixelSize(
                R.dimen.rewards_meter_stroke_width
        ).toFloat()

        widthOffset = context.resources.getDimensionPixelSize(R.dimen.rewards_meter_checkmark_width)
                .toFloat()
        heightOffset =
                context.resources.getDimensionPixelSize(R.dimen.rewards_meter_checkmark_height)
                        .toFloat()
        val levelTextWidth = context.resources.getDimensionPixelSize(
                R.dimen.text_size_arch_num_small
        ).toFloat()

        arcPaint.strokeWidth = strokeWidth
        arcPaint.style = Paint.Style.STROKE
        arcPaint.strokeCap = Paint.Cap.ROUND

        arcFillPaint.strokeWidth = strokeWidth
        arcFillPaint.style = Paint.Style.STROKE
        arcFillPaint.strokeCap = Paint.Cap.ROUND
        arcFillPaint.textSize = levelTextWidth

        textPaint.typeface = ResourcesCompat.getFont(context, R.font.swiss721bt_medium)
        textPaint.style = Paint.Style.FILL
        textPaint.textSize = levelTextWidth

        checkMarkPaint.isAntiAlias = true
        checkMarkPaint.isFilterBitmap = true
        checkMarkPaint.isDither = true
        checkMarkPaint.style = Paint.Style.FILL
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        // Grab the width and height of the view for the size of the canvas.
        viewWidth = MeasureSpec.getSize(widthMeasureSpec).toFloat()

        viewHeight = viewWidth

        //Reduce the height of the entire view to 55% to avoid bottom padding/extra space created by the oval rect.
        setMeasuredDimension(
                viewWidth.toInt(),
                (viewWidth * heightPercentValue.data / PERCENTAGE_MAX).toInt()
        )
        arcRadius = min(viewWidth / 2, viewHeight / 2)

        // Set up the oval for the meter to be the dimensions of the view, minus the offsets for
        // the width of the stroke.
        val displayText = "1000+"
        textPaint.getTextBounds(displayText, 0, displayText.length, textBounds)
        arcRect[widthOffset, heightOffset, viewWidth - widthOffset] =
                viewHeight - heightOffset
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        startAnglesArray.clear()

        drawCompleteEmptyArc(canvas)
        if (isAnimationInProgress && finalNightsValue == nightsValue) {
            // If the screen is getting redrawn while animation is in progress, return without filling the arc
            return
        }

        drawAccountHubArcAnimation(canvas)
    }

    fun setMinValue(minVal: Int) {
        minValue = minVal
    }

    fun setMaxValue(maxVal: Int) {
        maxValue = maxVal
    }

    fun setFinalNights(finalVal: Int) {
        finalNightsValue = finalVal
    }

    fun setIsNoPointsMember(noPointsMember: Boolean) {
        isNoPointsMember = noPointsMember
    }

    fun setNightsValue(nightsVal: Int) {
        nightsValue = nightsVal
        setPaintColors()
        calculateLevelsAchieved()
        checkIfFillingArcNeeded()
        invalidate()
    }

    fun resetAnimationRadius() {
        checkMarkDrawableBitmap?.let {
            this.growAnimationRadius = it.width / 2f
        }
    }

    fun growAnimationRadius() {
        if (growAnimationRadius > 0) {
            growAnimationRadius -= 1f
        }
    }

    /**
     * This function will set the fillColor and textColor of the ARC. This function should be called
     * when animation of last level is not required.
     */
    fun setColors(
            fillColor: Int?,
            rewardTextColor: Int?
    ) {
        fillColor?.let { this.meterFillColor = it }
        rewardTextColor?.let {
            this.textColor = it
        }
        animationColorsArray?.clear()
        setPaintColors()
        invalidate()
    }

    fun setCheckMarkDrawable(checkMarkDrawable: Int) {
        this.checkMarkDrawable = checkMarkDrawable
        val drawable = AppCompatResources.getDrawable(context, checkMarkDrawable)
        val checkMarkWidth = context.resources.getDimensionPixelSize(R.dimen.rewards_meter_checkmark_width)
        val checkMarkHeight = context.resources.getDimensionPixelSize(R.dimen.rewards_meter_checkmark_height)
        checkMarkDrawableBitmap = drawable?.toBitmap(checkMarkWidth, checkMarkHeight, Bitmap.Config.ARGB_8888)
        resetAnimationRadius()
    }

    /**
     * This function will set the animation status
     */
    fun setAnimationStatus(isAnimationInProgress: Boolean) {
        this.isAnimationInProgress = isAnimationInProgress
    }

    private fun drawAccountHubArcAnimation(canvas: Canvas) {
        var nightsCount = 0
        while (nightsCount <= nightsValue) {
            val finalSweepAngle = getSetAngle(nightsCount)
            canvas.drawArc(arcRect, startAngle, finalSweepAngle, false, arcFillPaint)
            nightsCount++
        }
        if (nightsValue > 0) {
            drawCheckMark(canvas)
        }
    }

    private fun drawCheckMark(canvas: Canvas) {
        checkMarkDrawableBitmap?.let {
            for (index in checkMarkRectFList.indices) {
                if (index < levelAchieved - 1 || !isAnimationInProgress) {
                    canvas.drawBitmap(it, null, checkMarkRectFList[index], checkMarkPaint)
                } else {
                    val initialRectF = RectF(
                            checkMarkRectFList[index].left + growAnimationRadius,
                            checkMarkRectFList[index].top + growAnimationRadius,
                            checkMarkRectFList[index].right - growAnimationRadius,
                            checkMarkRectFList[index].bottom - growAnimationRadius
                    )
                    canvas.drawBitmap(it, null, initialRectF, checkMarkPaint)
                }
            }
        }
    }

    private fun getSetAngle(nightsValue: Int): Float {
        return when {
            (nightsValue > 0f && nightsValue > minValue && nightsValue < maxValue) -> {
                min(sweepAngle * nightsValue.toFloat() / maxValue.toFloat(), sweepAngle)
            }

            (nightsValue >= maxValue) -> sweepAngle

            else -> {
                //value returned for 0 nights stay is set to '1f' to make the pointer visible
                // for 0 nights stay MDGX-2446
                REDESIGN_ARC_VISIBLE_INDICATOR
            }
        }
    }

    /**
     * Method to set up all the initial parameters for the view
     *
     * @param attributeSet
     * the attribute set passed in from the XML
     */
    private fun setupAttributes(attributeSet: AttributeSet?) {
        // Get the attributes from the XML and set up the appropriate colors
        attributeSet?.let {
            val typedArray = context.obtainStyledAttributes(
                    attributeSet,
                    R.styleable.RewardsLevelArcRedesignView
            )
            try {
                minValue = typedArray.getInt(
                        R.styleable.RewardsLevelArcRedesignView_redesign_rewards_meter_min_value, 0
                )
                maxValue = typedArray.getInt(
                        R.styleable.RewardsLevelArcRedesignView_redesign_rewards_meter_max_value, 0
                )
                nightsValue = typedArray.getInt(
                        R.styleable.RewardsLevelArcRedesignView_redesign_rewards_meter_value, 0
                )
                meterColor = R.color.overlay_solid
                meterFillColor = R.color.base_20
                meterNoPointsColor = R.color.divider
                textColor = R.color.ambassador_dark

            } finally {
                // TypedArray objects are shared and must be recycled.
                typedArray.recycle()
            }
        }
    }

    /**
     * Method to set the colors for the two Paint objects
     */
    private fun setPaintColors() {
        arcFillPaint.color = ContextCompat.getColor(context, meterFillColor)
        textPaint.color = ContextCompat.getColor(context, textColor)
    }

    /**
     * calculates number of levels to be drawn based on nights value.
     */
    private fun calculateLevelsAchieved() {
        //Reset the LevelAchieved back to Zero
        levelAchieved = 0
        when {
            nightsValue < levels[0] -> {
                levelAchieved = 0
            }

            nightsValue == maxValue -> {
                levelAchieved = levels.indexOf(nightsValue)
            }
            //for values greater than 100, as max value limited to 100.
            nightsValue >= levels[levels.size - 1] -> {
                levelAchieved = levels.size - 1
            }

            else -> {
                var index = 0
                while (index in levels.indices && nightsValue >= levels[index]) {
                    levelAchieved++
                    index++
                }
            }

        }
    }

    /**
     * Returns true if member has some points or achieved some level other than zero, otherwise
     * false. This is used to draw "No points" version of the arc if `false`.
     */
    private fun hasMemberPoints() = levelAchieved > 0 || finalNightsValue > 0

    /**
     * Method to check if filling arc is needed after drawing the arc for levels.
     */
    private fun checkIfFillingArcNeeded() {
        //Draw arc after all levels and if value is not within levels as separate arcs are drawn for levels.
        //Also draw arc for nights < 10
        isFillingArcNeeded = hasMemberPoints() && (
                (
                        (
                                levelAchieved > 0 && finalNightsValue > levels[levelAchieved - 1] && !levels.contains(
                                        finalNightsValue
                                )
                                ) || (finalNightsValue == maxValue)
                        ) || (finalNightsValue <= levels[0])
                )
    }

    /**
     * Draws level text 0,10,25,50
     */
    private fun drawRedesignLevels(canvas: Canvas) {
        var displayText: String
        arcRadius = min(viewWidth / 2, viewHeight / 2)
        checkMarkRectFList.clear()
        var index = 0
        textPaint.textSize = ARC_DEFAULT_LEVEL_FONT_SIZE
        textPaint.color = ContextCompat.getColor(context, textColor)
        for (angle in startAnglesArray) {
            val arcLevelData = getArcLevelData(angle, index)
            val isLevelAchieved: Boolean = arcLevelData.isLevelAchieved
            displayText = arcLevelData.displayText
            val bounds = Rect()
            textPaint.getTextBounds(displayText, 0, displayText.length, bounds)
            val pair = getXYCoOrdinates(angle)
            val x = pair.first
            val y = pair.second

            if (finalNightsValue > 0 && checkMarkDrawableBitmap != null) {
                val checkMarkRectF = getCheckMarkRectF(x, y)
                val radius = (checkMarkRectF.right - checkMarkRectF.left) / 2f
                drawLevelBackground(canvas, x, y, radius)
                drawDisplayText(displayText, canvas, x, y)
                if (isLevelAchieved) {
                    checkMarkRectFList.add(checkMarkRectF)
                }
            }
            if (angle in ANGLE_START..ANGLE_MAX) {
                index++
            }
        }
        textPaint.textSize = ARC_DEFAULT_LEVEL_FONT_SIZE
    }

    private fun getArcLevelData(level: Float, index: Int): ArcLevelData {
        val displayText: String?
        val isLevelAchieved: Boolean

        when (level) {
            ANGLE_START -> {
                //Start position
                displayText = minValue.toString()
                isLevelAchieved = nightsValue > minValue
            }

            ANGLE_MAX -> {
                //End position
                displayText = maxValue.toString()
                isLevelAchieved = nightsValue >= maxValue
            }

            else -> {
                //Smaller levels
                displayText = levels[index].toString()
                isLevelAchieved = nightsValue >= levels[index]
            }
        }
        return ArcLevelData(displayText, isLevelAchieved)
    }

    private fun getXYCoOrdinates(angle: Float): Pair<Float, Float> {
        val angleInRadians = Math.toRadians(angle.toDouble())
        val x: Float =
                (
                        arcRect.centerX() + (arcRadius - checkMarkDrawableBitmap?.width.getOrDefault()) * cos(
                                angleInRadians
                        )
                        ).toFloat()

        val y: Float =
                (
                        arcRect.centerY() + (arcRadius - checkMarkDrawableBitmap?.height.getOrDefault()) * sin(
                                angleInRadians
                        )
                        ).toFloat()
        return Pair(x, y)
    }

    private fun drawLevelBackground(
            canvas: Canvas,
            x: Float,
            y: Float,
            radius: Float
    ) {
        canvas.drawCircle(
                x,
                y,
                radius,
                checkMarkPaint
        )
    }

    private fun drawDisplayText(
            displayText: String,
            canvas: Canvas,
            x: Float,
            y: Float
    ) {
        val drawTextXPosition = when (displayText.length) {
            LEVEL_LENGTH_0_TO_9 -> {
                textPaint.textSize = ARC_ZERO_LEVEL_FONT_SIZE
                x - DISPLAY_TEXT_X_OFFSET_1CHAR
            }

            LEVEL_LENGTH_10_TO_99 -> {
                textPaint.textSize = ARC_DEFAULT_LEVEL_FONT_SIZE
                x - DISPLAY_TEXT_X_OFFSET_2CHAR
            }

            else -> {
                textPaint.textSize = ARC_MAX_LEVEL_FONT_SIZE
                x - DISPLAY_TEXT_X_OFFSET_3CHAR
            }
        }
        val drawTextYPosition = y + DISPLAY_TEXT_Y_OFFSET
        canvas.drawText(
                displayText,
                drawTextXPosition,
                drawTextYPosition,
                textPaint
        )
    }

    private fun getCheckMarkRectF(x: Float, y: Float): RectF {
        return RectF(
                (x - checkMarkDrawableBitmap?.width.getOrDefault()),
                (y - checkMarkDrawableBitmap?.height.getOrDefault()),
                (x + checkMarkDrawableBitmap?.width.getOrDefault()),
                (y + checkMarkDrawableBitmap?.height.getOrDefault())
        )
    }

    /**
     * Method to get the angle as a percentage of the value versus the max value.
     *
     * @return the angle by percentage
     */
    private fun getProgressLevelAngle(index: Int): Float = getSetAngle(levels[index])

    private fun drawCompleteEmptyArc(canvas: Canvas) {
        var progressAngle = startAngle
        var levelWidthAngle: Float
        var index = 0

        arcPaint.color = ContextCompat.getColor(context, R.color.progress_bar_gradient)
        checkMarkPaint.color = ContextCompat.getColor(context, R.color.progress_bar_gradient)

        if (finalNightsValue == 0) {
            levelWidthAngle = progressAngle
            canvas.drawArc(arcRect, progressAngle, levelWidthAngle, false, arcPaint)
        } else {
            val levelAchieved = levels.indexOf(maxValue)
            while (index <= levelAchieved && index != levels.size) {
                levelWidthAngle = getProgressLevelAngle(index)
                canvas.drawArc(arcRect, startAngle, levelWidthAngle, false, arcPaint)
                progressAngle = startAngle + levelWidthAngle
                startAnglesArray.add(progressAngle)
                index++
            }
        }

        // draw text for different levels 0, 10, 25....
        drawRedesignLevels(canvas)
    }
}
