package com.marriott.components.view_parent

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import com.marriott.components.R

/**
 * View built to be sized based on the height percent of the screen.
 */
class MRTHeightDimensionView @JvmOverloads constructor(
        context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private var heightRatio: Float = 1f
    private var ratioScreenHeight = true

    init {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MRTHeightDimensionView,
                0,
                0
            )
            heightRatio = typedArray.getFloat(R.styleable.MRTHeightDimensionView_height_ratio, 1f)
            ratioScreenHeight = typedArray.getBoolean(R.styleable.MRTHeightDimensionView_ratio_screen_height, true)

        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val height = if (ratioScreenHeight) {
            resources.displayMetrics.heightPixels
        } else {
            (parent as? View)?.let { parent ->
                parent.height
            } ?: resources.displayMetrics.heightPixels
        }

        super.onMeasure(
            widthMeasureSpec,
            MeasureSpec.makeMeasureSpec((height * heightRatio).toInt(), MeasureSpec.EXACTLY)
        )
    }
}
