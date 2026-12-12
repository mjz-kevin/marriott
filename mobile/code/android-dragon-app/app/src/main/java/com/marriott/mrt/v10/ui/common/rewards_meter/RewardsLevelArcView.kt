package com.marriott.mrt.v10.ui.common.rewards_meter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.marriott.mrt.R
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * This class is used to show the Member Level Arc in My Account screen with different levels
 */
@SuppressLint("ResourceType")
class RewardsLevelArcView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    internal val animNightsStartDelay = 500L
    internal val animNightsDuration = 1500L
    private val arcVisibleIndicator = 1f

    // The Start Angle is actually 180 degrees clockwise (down) from 0 degrees (3 o'clock)
    private val startAngle = 180f

    // The Sweep Angle is how many degrees clockwise from the start angle.
    private val sweepAngle = 180f

    // View dimensions
    private var widthOffset = 0f
    private var heightOffset = 0f
    private var viewWidth = 0
    private var viewHeight = 0

    private var minValue = 0
    private var maxValue = 0
    private var nightsValue = 0
    private var finalNightsValue = 0
    private var isNoPointsMember: Boolean = false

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
    private val arcRect: RectF = RectF()
    private var levelAchieved = 0
    private val startAnglesArray = ArrayList<Float>()
    private var arcRadius = 0
    internal val levels: IntArray = context.resources.getIntArray(R.array.reward_arc_levels)
    private val arcPercentValue = TypedValue()
    private val heightPercentValue = TypedValue()
    private val textBounds = Rect()
    private var isFillingArcNeeded = false

    companion object {
        private const val ANGLE_270 = 270f
        private const val ANGLE_MAX = 360f
        private const val SEPARATOR_WIDTH_ANGLE = 5f
        private const val ARC_MAX_VALUE_TITANIUM_AMBASSADOR = 100
        private const val ARC_MAX_VALUE_PLATINUM = 75
        private const val ARC_MAX_VALUE_GOLD = 50
        private const val ARC_MAX_VALUE_SILVER = 25
        private const val ARC_MAX_VALUE_MEMBER = 10
    }

    init {
        setupAttributes(attrs)
        context.resources.getValue(R.dimen.rewards_meter_arc_height_percent, arcPercentValue, true)
        context.resources.getValue(
                R.dimen.rewards_meter_view_height_percent,
                heightPercentValue,
                true
        )
        // Get any scaled dimensions
        val strokeWidth = context.resources.getDimensionPixelSize(
                R.dimen.rewards_meter_stroke_width
        ).toFloat()

        widthOffset = strokeWidth / 2
        heightOffset = strokeWidth / 2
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
                    R.styleable.RewardsLevelArcView
            )
            try {
                minValue = typedArray.getInt(
                        R.styleable.RewardsLevelArcView_rewards_meter_min_value, 0
                )
                maxValue = typedArray.getInt(
                        R.styleable.RewardsLevelArcView_rewards_meter_max_value, 0
                )
                nightsValue = typedArray.getInt(
                        R.styleable.RewardsLevelArcView_rewards_meter_value, 0
                )
                meterColor = typedArray.getColor(
                        R.styleable.RewardsLevelArcView_rewards_meter_color,
                        ContextCompat.getColor(context, R.color.overlay_solid)
                )
                meterFillColor = typedArray.getColor(
                        R.styleable.RewardsLevelArcView_rewards_meter_fill_color,
                        ContextCompat.getColor(context, R.color.base_20)
                )
                meterNoPointsColor = typedArray.getColor(
                        R.styleable.RewardsLevelArcView_rewards_meter_no_points_color,
                        ContextCompat.getColor(context, R.color.divider)
                )
                textColor = typedArray.getColor(
                        R.styleable.RewardsLevelArcView_rewards_meter_text_color,
                        ContextCompat.getColor(context, R.color.ambassador_dark)
                )
            } finally {
                // TypedArray objects are shared and must be recycled.
                typedArray.recycle()
            }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        // Grab the width and height of the view for the size of the canvas.
        viewWidth = MeasureSpec.getSize(widthMeasureSpec)

        //width is match_parent, so set the height to 80% of width, to provide a wider look to the arc
        viewHeight = viewWidth * arcPercentValue.data / 100

        //Reduce the height of the entire view to 55% to avoid bottom padding/extra space created by the oval rect.
        setMeasuredDimension(viewWidth, viewWidth * heightPercentValue.data / 100)
        arcRadius = min(viewWidth / 2, viewHeight / 2)

        // Set up the oval for the meter to be the dimensions of the view, minus the offsets for
        // the width of the stroke.
        val displayText = "1000+"
        textPaint.getTextBounds(displayText, 0, displayText.length, textBounds)
        arcRect[widthOffset + textBounds.width(), heightOffset + (textBounds.height() * 2), viewWidth - widthOffset - textBounds.width()] =
                viewHeight - heightOffset - textBounds.height()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        startAnglesArray.removeAll(startAnglesArray)
        startAnglesArray.add(startAngle)

        drawCompleteEmptyArc(canvas)
        drawMyAccountArcAnimation(canvas)
    }

    private fun drawMyAccountArcAnimation(canvas: Canvas) {
        var progressAngle = startAngle
        val separatorWidthAngle = SEPARATOR_WIDTH_ANGLE
        var index = 0
        var thumbRadian = 0.0
        var progressWidthAngle = 0f
        var levelWidthAngle: Float
        while (index < levelAchieved && index != levels.size) {
            levelWidthAngle = getProgressLevelAngle(index)
            //draw arc for different levels 0, 10, 25, 50 .....
            canvas.drawArc(arcRect, progressAngle, levelWidthAngle, false, arcFillPaint)
            if (finalNightsValue == levels[index]) {
                thumbRadian = (progressAngle + levelWidthAngle) * (Math.PI / 180)
            }
            progressAngle += levelWidthAngle + separatorWidthAngle
            progressWidthAngle += levelWidthAngle + separatorWidthAngle
            index++
        }
        val remainingAngle = sweepAngle - progressWidthAngle

        startAnglesArray.add(0f)
        var finalSweepAngle = progressAngle

        //draw filling arc if nights value greater than levels achieved
        if (isFillingArcNeeded) {
            finalSweepAngle = remainingAngle - (sweepAngle - getSetAngle())
            canvas.drawArc(arcRect, progressAngle, finalSweepAngle, false, arcFillPaint)
        }
        //draw thumb if finalNightsValue is above zero, nights value less then max value and less than 10
        if (hasMemberPoints() && (finalNightsValue < levels[0] || (nightsValue < maxValue && index > 0))) {
            if (thumbRadian == 0.0) {
                thumbRadian = (progressAngle + finalSweepAngle) * (Math.PI / 180)
            }
            val thumbRadius = context.resources.getDimensionPixelSize(
                    R.dimen.rewards_meter_thumb_radius
            )
            val radius = arcRadius - (arcFillPaint.strokeWidth * 2)

            drawArcThumb(progressAngle, radius, thumbRadius, thumbRadian, canvas)
        }
    }

    private fun drawArcThumb(
            progressAngle: Float,
            radius: Float,
            thumbRadius: Int,
            thumbRadian: Double,
            canvas: Canvas
    ) {
        /**
         * Adjust the coordinates to draw thumb exactly on Arc.
         * If branch to handle arc sweep angle above 275 and
         * else from 0 to 275 angle
         */

        val textBoundPair = when {
            progressAngle >= 275 -> {
                getTextBoundHeightWidthFor275AndAbove()
            }

            else -> {
                getTextBoundHeightWidthForAngleBelow275()
            }
        }
        val textBoundHeight = textBoundPair.first
        val textBoundWidth = textBoundPair.second
        val thumbXPos = (
                viewWidth / 2 + (
                        (radius + thumbRadius / 2) * cos(
                                thumbRadian
                        ) + textBoundWidth
                        )
                ).toFloat()
        val thumbYPos = (
                viewHeight / 2 + (
                        (radius - thumbRadius / 2) * sin(
                                thumbRadian
                        )
                        ) + textBoundHeight
                ).toFloat()
        arcFillPaint.style = Paint.Style.FILL
        canvas.drawCircle(thumbXPos, thumbYPos, thumbRadius.toFloat(), arcFillPaint)
        arcFillPaint.style = Paint.Style.STROKE
    }

    private fun getTextBoundHeightWidthForAngleBelow275(): Pair<Int, Int> {
        var textBoundHeight = textBounds.height() / 2
        var textBoundWidth = 0
        when (maxValue) {
            ARC_MAX_VALUE_TITANIUM_AMBASSADOR -> textBoundWidth = textBounds.width() / 2
            ARC_MAX_VALUE_PLATINUM -> {
                textBoundWidth = textBounds.width() / 2
                textBoundHeight = (textBounds.height() / 2.5).toInt()
            }

            ARC_MAX_VALUE_GOLD -> textBoundWidth = (textBounds.width() / 2.5).toInt()
            ARC_MAX_VALUE_SILVER -> textBoundWidth = when (nightsValue) {
                in 4..8 -> (textBounds.width() / 2.5).toInt()
                in 9..14 -> {
                    textBoundHeight = (textBounds.height() / 1.5).toInt()
                    0
                }

                in 15..18 -> (textBounds.width() / -2.5).toInt()
                in 19..21 -> (textBounds.width() / -2.2).toInt()
                in 22..25 -> textBounds.width() / -2
                else -> textBounds.width() / 2
            }

            ARC_MAX_VALUE_MEMBER -> textBoundWidth = when (nightsValue) {
                in 1..3 -> {
                    textBounds.width() / 2
                }

                in 3..5 -> {
                    textBounds.width() / 3
                }

                in 5..8 -> {
                    (textBounds.width() / -3.5).toInt()
                }

                else -> {
                    (textBounds.width() / -2.5).toInt()
                }
            }
        }
        return Pair(textBoundHeight, textBoundWidth)
    }

    private fun getTextBoundHeightWidthFor275AndAbove(): Pair<Int, Int> {
        var textBoundHeight = textBounds.height() / 2
        var textBoundWidth = 0
        when (maxValue) {
            ARC_MAX_VALUE_TITANIUM_AMBASSADOR -> {
                when (nightsValue) {
                    in 41..59 -> {
                        textBoundHeight = (textBounds.height() / 1.5).toInt()
                    }

                    in 80..95 -> {
                        textBoundWidth = textBounds.width() / -2
                    }

                    else -> {
                        textBoundWidth = textBounds.width() / -3
                    }
                }
            }

            ARC_MAX_VALUE_PLATINUM -> {
                textBoundWidth = (textBounds.width() / -2.5).toInt()
            }

            ARC_MAX_VALUE_GOLD -> if (nightsValue in 25..35) {
                textBoundHeight = textBounds.height()
            } else if (nightsValue in 35..45) {
                textBoundWidth = textBounds.width() / -2
            }

        }
        return Pair(textBoundHeight, textBoundWidth)
    }

    /**
     * Method to get the angle as a percentage of the value versus the max value. If the angle is
     * more than the sweep angle, return the sweep angle. If the value is zero or below the min, set
     * the angle to 0.
     *
     * @return the angle by percentage
     */
    private fun getSetAngle(): Float {
        return when {
            (nightsValue > 0f && nightsValue > minValue) -> {
                min(sweepAngle * nightsValue.toFloat() / maxValue.toFloat(), sweepAngle)
            }

            else -> {
                //value returned for 0 nights stay is set to '1f' to make the pointer visible
                // for 0 nights stay MDGX-2446
                arcVisibleIndicator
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
                arcVisibleIndicator
            }
        }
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

    /**
     * Method to set the colors for the two Paint objects
     */
    private fun setPaintColors() {
        arcFillPaint.color = meterFillColor
        textPaint.color = textColor
    }

    /**
     * calculates number of levels to be drawn based on nights value.
     */
    private fun calculateLevelsAchieved() {
        //Reset the LevelAchieved back to Zero
        levelAchieved = 0
        when {
            nightsValue == 0 || nightsValue < levels[0] -> {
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
    private fun drawLevels(canvas: Canvas) {
        var levelTextRadius = 0f
        var index = 0
        var displayText: String?
        var x: Float
        var y: Float
        arcRadius = min(viewWidth / 2, viewHeight / 2)
        for (level in startAnglesArray) {
            when (level) {
                startAngle -> {
                    //Start position
                    displayText = minValue.toString()
                }

                ANGLE_270 -> {
                    levelTextRadius = 35f
                    displayText = levels[index].toString()
                    index++
                }

                ANGLE_MAX -> {
                    levelTextRadius = -2f
                    //End position
                    displayText = getDisplayTextForMaxLevel()
                }

                else -> {
                    levelTextRadius = 10f
                    //Smaller levels
                    displayText = levels[index].toString()
                    index++
                }
            }
            val bounds = Rect()
            textPaint.getTextBounds(displayText, 0, displayText.length, bounds)
            x = (
                    viewWidth / 2 + cos(
                            level * Math.PI / startAngle
                    ) * (arcRadius + levelTextRadius) - bounds.width() / 2
                    ).toFloat()
            if (x < 0) {
                x = 0f
            }
            y = (
                    viewHeight / 2 + sin(
                            level * Math.PI / startAngle
                    ) * (arcRadius + levelTextRadius) + bounds.height()
                    ).toFloat()
            // If Y < bounds.height then level text is cut off the arc rect, so adding values to Y to move it down
            // so as to display it completely
            if (y <= bounds.height()) {
                y += bounds.height() + 5f
            }
            if (!isNoPointsMember) {
                canvas.drawText(displayText, x, y, textPaint)
            }
        }
    }

    private fun getDisplayTextForMaxLevel() = when {
        nightsValue >= levels[levels.size - 1] -> {
            //100+
            levels[levels.size - 1].toString() + "+"
        }

        else -> {
            maxValue.toString()
        }
    }

    /**
     * Method to get the angle as a percentage of the value versus the max value.
     *
     * @return the angle by percentage
     */
    private fun getProgressLevelAngle(index: Int): Float {
        val levelWidthAngle: Float
        when (maxValue) {
            ARC_MAX_VALUE_MEMBER -> {
                levelWidthAngle = sweepAngle
            }
            // Silver Elite arc length
            ARC_MAX_VALUE_SILVER -> {
                levelWidthAngle = when (index) {
                    0 -> 70f // 0 - 10 nights
                    else -> 105f
                }
            }
            // Gold Elite arc length
            ARC_MAX_VALUE_GOLD -> {
                levelWidthAngle = when (index) {
                    0 -> 36f // 0 - 10 nights
                    1 -> 49f // 10 - 25 nights
                    else -> 85f
                }
            }
            // Platinum Elite arc length
            ARC_MAX_VALUE_PLATINUM -> {
                levelWidthAngle = when (index) {
                    0 -> 22f // 0 - 10 nights
                    1 -> 33f // 10 - 25 nights
                    2 -> 55f // 25 -50 nights
                    else -> 55f
                }
            }
            // Titanium Elite, Ambassador Elite arc length
            else -> {
                levelWidthAngle = when (index) {
                    0 -> 20f // 0 - 10 nights
                    1 -> 20f // 10 - 25 nights
                    2 -> 40f // 25 -50 nights
                    3 -> 40f // 50 -75 nights
                    else -> 40f
                }
            }
        }
        return levelWidthAngle
    }

    private fun drawCompleteEmptyArc(canvas: Canvas) {
        var progressAngle = startAngle
        val separatorWidthAngle = SEPARATOR_WIDTH_ANGLE
        var levelWidthAngle: Float
        var index = 0

        if (isNoPointsMember) {
            arcPaint.color = ContextCompat.getColor(context, R.color.divider)
        } else {
            arcPaint.color = meterColor
        }

        val levelAchieved = levels.indexOf(maxValue)
        while (index <= levelAchieved && index != levels.size) {
            levelWidthAngle = getProgressLevelAngle(index)
            canvas.drawArc(arcRect, progressAngle, levelWidthAngle, false, arcPaint)
            startAnglesArray.add(progressAngle + levelWidthAngle)
            progressAngle += levelWidthAngle + separatorWidthAngle
            index++
        }

        // draw text for different levels 0, 10, 25....
        drawLevels(canvas)
    }
}
