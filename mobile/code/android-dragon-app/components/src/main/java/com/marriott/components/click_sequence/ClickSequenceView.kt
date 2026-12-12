package com.marriott.components.click_sequence

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.databinding.DataBindingUtil
import com.marriott.components.R
import com.marriott.components.click_sequence.ClickSequenceView.ClickSequenceListener
import com.marriott.components.databinding.LayoutClickSequenceViewBinding
import com.marriott.components.view_extensions.setImportantForAccessibility
import java.util.Arrays
import java.util.concurrent.ArrayBlockingQueue

/**
 * This view provides a hidden click sequence checker. When the view is clicked in the correct
 * sequence, the provided [ClickSequenceListener] will be triggered.
 */
class ClickSequenceView @JvmOverloads constructor(
        context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    fun interface ClickSequenceListener {
        /**
         * Will be called when the associated [ClickSequenceView] is clicked with the correct
         * sequence.
         */
        fun onClickSequenceCompleted()
    }

    enum class ClickType { CLICK_LEFT, CLICK_RIGHT, LONG_CLICK_LEFT, LONG_CLICK_RIGHT }

    private val binding: LayoutClickSequenceViewBinding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
        R.layout.layout_click_sequence_view,
        this,
        true
    )

    private val clickSequence = arrayOf(
            ClickType.CLICK_LEFT,
        ClickType.CLICK_RIGHT,
            ClickType.CLICK_LEFT,
        ClickType.CLICK_LEFT,
            ClickType.CLICK_RIGHT,
        ClickType.CLICK_RIGHT,
            ClickType.LONG_CLICK_LEFT,
        ClickType.LONG_CLICK_RIGHT
    )

    private val userClicks: ArrayBlockingQueue<ClickType> =
            ArrayBlockingQueue(clickSequence.size, true)

    private var clickSequenceListener: ClickSequenceListener? = null

    init {
        // don't allow this view to appear for accessibility
        setImportantForAccessibility(false)

        binding.clickLeftView.setOnClickListener { trackClick(ClickType.CLICK_LEFT) }
        binding.clickRightView.setOnClickListener { trackClick(ClickType.CLICK_RIGHT) }
        binding.clickLeftView.setOnLongClickListener {
            trackClick(ClickType.LONG_CLICK_LEFT)
            true
        }
        binding.clickRightView.setOnLongClickListener {
            trackClick(ClickType.LONG_CLICK_RIGHT)
            true
        }
    }

    fun setClickSequenceListener(clickSequenceListener: ClickSequenceListener) {
        this.clickSequenceListener = clickSequenceListener
    }

    private fun trackClick(clickType: ClickType) {
        // remove the oldest click if the queue is full
        if (userClicks.remainingCapacity() == 0) {
            userClicks.poll()
        }
        // add newest click and check if sequence has been completed
        userClicks.add(clickType)
        checkClickSequence()
    }

    private fun checkClickSequence() {
        if (Arrays.equals(clickSequence, userClicks.toArray(arrayOf<ClickType>()))) {
            clickSequenceListener?.onClickSequenceCompleted()
        }
    }
}
