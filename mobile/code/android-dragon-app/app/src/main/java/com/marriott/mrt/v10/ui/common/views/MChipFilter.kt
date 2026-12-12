package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setDrawableWithVisibility
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.databinding.PlatformMChipFilterLayout10Binding

class MChipFilter @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var chipLabel: String? = null
    private var chipCounter: Int? = null
    private var activatedText: String? = null
    private var removeStrokeColor: Boolean = false
    private var chipIconDescription: String? = null

    private val binding: PlatformMChipFilterLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_m_chip_filter_layout_10,
            this,
            true
    )

    init {
        setupAttributes(attrs)
    }

    /**
     * Sets the label for te chip. This is the default label that is shown when
     * the chip is first built and nothing is selected.
     *
     * @param label - label to display to the user
     */
    fun setChipLabel(label: String?) {
        this.chipLabel = label
        if (this.activatedText.isNullOrEmpty()) {
            binding.chipLabelTextView.text = chipLabel
        }
        updateChipContentDescription()
    }

    /**
     * Sets the Chip Counter. When provided, this displays the circle with the counter
     * to the left of the label text.
     *
     * @param count - the count to display.
     * When not null, will display in circle and chip will be in activated state.
     * When null, circle counter will be hidden and chip in inactive state (assuming no activated text set)
     */
    fun setChipCounter(count: Int?) {
        chipCounter = count?.zeroOrNegativeToNull()

        if (chipCounter != null) {
            binding.chipCounterTextView.text = count.toString()
            binding.chipCounterTextView.visibility = View.VISIBLE
        } else {
            binding.chipCounterTextView.visibility = View.GONE
        }

        updateActivatedStatus()
        updateChipContentDescription()
    }

    /**
     * Sets the Chip Activated Text. When provided, this changes the default label to the activated Text.
     *
     * @param activatedText - the text to display in active state.
     * When not null, will display text as label and chip will be in activated state.
     * When null, default label will be shown and chip in inactive state (assuming no counter text set)
     */
    fun setChipActivatedText(activatedText: String?) {
        this.activatedText = activatedText
        binding.chipLabelTextView.text = activatedText ?: chipLabel

        updateActivatedStatus()
        updateChipContentDescription()
    }

    /**
     * Sets the Chip Icon content description text. When provided, this changes the content description for chip icon.
     *
     * @param description - chip icon content description.
     */
    fun setChipIconDescription(description: String?) {
        this.chipIconDescription = description
        updateChipContentDescription()
        if (isFocused || isAccessibilityFocused) {
            // trigger TalkBack to read the new state if the view is focused
            sendAccessibilityEvent(AccessibilityEvent.TYPE_ANNOUNCEMENT)
        }
    }

    /**
     * Sets the Chip Image Icon.
     *
     * @param drawableResId - Drawable to be set to the Image
     */
    fun setChipIconImage(@DrawableRes drawableResId: Int) {
        binding.chipIconImageView.setDrawableWithVisibility(drawableResId)
    }

    fun setChipEndIconImage(@DrawableRes drawableResId: Int?) {
        binding.chipArrowIconImageView.setDrawableWithVisibility(drawableResId)
    }

    /**
     * Update CD of view based on new text that was set.
     */
    private fun updateChipContentDescription() {
        val cdList = mutableListOf<String>()
        chipCounter?.let {
            cdList.add(it.toString())
        }
        activatedText?.let {
            if (chipLabel != activatedText) {
                cdList.add(it)
            }
        }
        chipIconDescription?.let {
            cdList.add(it)
        }
        chipLabel?.let {
            cdList.add(it)
        }
        contentDescription = cdList.joinToString()
    }

    private fun updateActivatedStatus() {
        if (activatedText != null || chipCounter != null) {
            //is activated state
            binding.chipCardView.setCardBackgroundColor(ContextCompat.getColor(context, R.color.divider))
            binding.chipCardView.strokeColor = if (!removeStrokeColor) {
                ContextCompat.getColor(context, R.color.action_background)
            } else {
                Color.TRANSPARENT
            }
        } else {
            //not activated state
            binding.chipCardView.setCardBackgroundColor(Color.TRANSPARENT)
            binding.chipCardView.strokeColor = if (!removeStrokeColor) {
                ContextCompat.getColor(context, R.color.action_secondary)
            } else {
                Color.TRANSPARENT
            }
        }
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MChipFilter,
                    0,
                    0
            )

            typedArray.getBoolean(R.styleable.MChipFilter_chipRemoveStrokeColor, false).let {
                removeStrokeColor = it
            }

            //chip label
            typedArray.getString(R.styleable.MChipFilter_chipLabel)?.let {
                setChipLabel(it)
            }

            //activated text
            typedArray.getString(R.styleable.MChipFilter_chipActivatedText)?.let {
                setChipActivatedText(it)
            }

            //icon content description
            typedArray.getString(R.styleable.MChipFilter_chipIconDescription)?.let {
                setChipIconDescription(it)
            }

            //chip counter
            typedArray.getInt(R.styleable.MChipFilter_chipCounter, -1).let {
                val counter = if (it == -1) {
                    null
                } else {
                    it
                }
                setChipCounter(counter)
            }

            typedArray.getResourceId(R.styleable.MChipFilter_chipIconImage, Int.MIN_VALUE).let {
                if (it != -1) {
                    setChipIconImage(it)
                }
            }

            setChipEndIconImage(
                    typedArray.getResourceId(
                            R.styleable.MChipFilter_chipEndIconImage,
                            Int.MIN_VALUE
                    )
            )
        }
    }
}
