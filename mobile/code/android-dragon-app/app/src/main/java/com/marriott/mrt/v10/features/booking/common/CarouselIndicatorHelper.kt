package com.marriott.mrt.v10.features.booking.common

import android.view.View
import androidx.annotation.DrawableRes
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.marriott.components.view_extensions.setDrawableImage
import com.marriott.mrt.R
import com.marriott.mrt.databinding.CarouselIndicatorLayout10Binding
import kotlin.math.max
import kotlin.math.min

/**
 * Carousel Indicator Helper to support the displaying the dots and highlighting the correct
 * one to the user based on their swiping and current position on the recyclerview.
 *
 * @param indicatorLayout - the binding for the indicator layout
 * @param recyclerView - the RecyclerView that the indicators should respond to
 * @param carouselCount - the number of items that the carousel has in total.
 * @param startPosition - optionally set the initially selected position
 * @param indicatorRes - optionally override the indicator shown
 * @param onScrollComplete - function that will be called when a scroll event is completed
 */
class CarouselIndicatorHelper(
        private val indicatorLayout: CarouselIndicatorLayout10Binding,
        private val recyclerView: RecyclerView,
        private var carouselCount: Int,
        private val maxIndicatorCount: Int = 5,
        startPosition: Int = 0,
        @DrawableRes private val indicatorRes: Int = R.drawable.carousel_indicator_dot_10,
        private val onScrollChanged: (dx: Int, dy: Int) -> Unit = { _, _ -> },
        private val onScrollComplete: (helper: CarouselIndicatorHelper) -> Unit,
) : RecyclerView.OnScrollListener() {

    companion object {
        const val DEFAULT_INDICATOR_COUNT = 5
    }

    private val indicatorList by lazy {
        listOf(
                indicatorLayout.indicatorOneImageView,
                indicatorLayout.indicatorTwoImageView,
                indicatorLayout.indicatorThreeImageView,
                indicatorLayout.indicatorFourImageView,
                indicatorLayout.indicatorFiveImageView,
                indicatorLayout.indicatorSixImageView
        )
    }

    private val activeIndicatorList: List<View>
        get() = indicatorList.subList(0, min(carouselCount, maxIndicatorCount))

    init {
        setUpIndicators(startPosition)
    }

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        super.onScrolled(recyclerView, dx, dy)
        onScrollChanged(dx, dy)
    }

    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
        super.onScrollStateChanged(recyclerView, newState)
        if (newState == RecyclerView.SCROLL_STATE_IDLE) {
            onScrollComplete(this)
            updateIndicators()
        }
    }

    /**
     * Function to be used to force the count to change after its already been built.
     */
    fun updateIndicatorCount(count: Int) {
        this.carouselCount = count
        setUpIndicators()
    }

    private fun setUpIndicators(startPosition: Int? = null) {
        recyclerView.clearOnScrollListeners()
        if (activeIndicatorList.size > 1) {
            indicatorLayout.root.visibility = View.VISIBLE
            indicatorList.forEach {
                it.setDrawableImage(indicatorRes)
                it.visibility = if (it in activeIndicatorList) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            recyclerView.addOnScrollListener(this)
            updateIndicators(startPosition)
        } else {
            indicatorLayout.root.visibility = View.GONE
        }
    }

    private fun updateIndicators(startPosition: Int? = null) {
        (recyclerView.layoutManager as? LinearLayoutManager)?.let { layoutManager ->
            //can be -1 if content is still loading, default to 0
            val recyclerPosition =
                    startPosition ?: max(layoutManager.findFirstCompletelyVisibleItemPosition(), 0)

            val indicatorPosition = if (carouselCount > maxIndicatorCount) {
                when (recyclerPosition) {
                    0, 1 -> recyclerPosition // first or second position, use actual pos
                    (carouselCount - 1) -> 4 // last position
                    (carouselCount - 2) -> 3 // second to last position
                    else -> 2 // anything but the above
                }
            } else {
                //less than 5 dots, we use the actual position.
                recyclerPosition
            }

            activeIndicatorList.forEachIndexed { index, view ->
                view.isSelected = index == indicatorPosition
            }
        }
    }
}
