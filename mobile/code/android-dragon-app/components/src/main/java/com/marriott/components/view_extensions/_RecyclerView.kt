package com.marriott.components.view_extensions

import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.DimenRes
import androidx.core.view.doOnLayout
import androidx.core.view.doOnNextLayout
import androidx.databinding.BindingAdapter
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerViewAccessibilityDelegate
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.marriott.components.R
import com.marriott.components.carousel_snap_helper.CarouselSnapHelper
import com.marriott.components.generic_adapter.GenericAdapter
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.item_decoration.TileSpacingItemDecoration
import com.marriott.mrt.core.logging.TLogger

/**
 * Extension/Binding function to take in a list of generic items and allow it to be
 * set to the adapter that belongs to the recycler view. If the recyclerview doesn't have an Adapter
 * yet, a new one will be created.
 *
 * This also includes an optional startPosition that can be used to snap the user to a specific
 * item in your list as soon as the list loads. This will happen only once and then never run.
 * For views that do no wish to use this, do not include the startPosition and the code will be ignored.
 *
 * @param genericItemList - the list of GenericItems. Nullable for DataBinding purposes
 * @param startPosition - optional parameter that allows you to set a start position to the recyclerview.
 * @param enableStableId - set as true when your adapter’s data items have unique, persistent item ids.
 * This allows the RV to optimize view recycling and animations by tracking items more reliably.
 * Use with caution as it can lead to incorrect recycling, animation glitches, and lost view state if
 * the IDs aren’t stable or unique. In our context, that means overriding getItemId() for GenericItems
 * that are unique
 */
@BindingAdapter(
        value = ["setTileItems", "startPosition", "restoreStartPosition", "enableStableId", "logTag"],
        requireAll = false
)
fun RecyclerView.setTileItems(
        genericItemList: List<GenericItem>?,
        startPosition: Int?,
        restoreStartPosition: Boolean = false,
        enableStableId: Boolean = false,
        logTag: String? = null
) {
    // check if we need to snap to a start position
    var snapToStartPosition = false
    if (startPosition != null && startPosition >= 0) {
        snapToStartPosition = getTag(R.id.recycler_snap_position) == null || restoreStartPosition
    }

    (adapter as? GenericAdapter)?.let {
        setAdapterObserver(it)
    } ?: run {
        val genericAdapter = GenericAdapter(logTag)
        genericAdapter.setHasStableIds(enableStableId)
        setGenericAdapter(genericAdapter)
    }

    (adapter as? GenericAdapter)?.submitList(genericItemList)

    // Snap to start position if we have one and our list is present
    if (snapToStartPosition && genericItemList?.size ?: 0 > 0) {
        doOnNextLayout {
            scrollToPosition(startPosition ?: 0)
        }

        setTag(R.id.recycler_snap_position, true)
    }
}

/**
 * Extension/Binding function to take in a list of generic items and allow it to be
 * set to the adapter that belongs to the recycler view. If the recyclerview doesn't have an Adapter
 * yet, a new one will be created.
 *
 * This also includes an optional startPosition that can be used to snap the user to a specific
 * item in your list as soon as the list loads. This will happen only once and then never run.
 * For views that do no wish to use this, do not include the startPosition and the code will be ignored.
 *
 * @param genericItemList - the list of GenericItems. Nullable for DataBinding purposes
 * @param startPosition - optional parameter that allows you to set a start position to the recyclerview.
 * LayoutManger can be set as
 * @see FlexboxLayoutManager which can make the list as flexible and dynamic items arrangement in row and column wise
 * as per row and column width
 */
@BindingAdapter(value = ["setFlexTileItems", "logTag"], requireAll = false)
fun RecyclerView.setFlexTileItems(genericItemList: List<GenericItem>?, logTag: String? = null) {
    (adapter as? GenericAdapter)?.let {
        setAdapterObserver(it)
    } ?: run {
        setGenericAdapter(GenericAdapter(logTag))
    }

    (adapter as? GenericAdapter)?.submitList(genericItemList)

    /**
     * @see FlexboxLayoutManager which can make the list as flexible and dynamic
     * items arrangement in row and column wise as per row and column width
     */
    layoutManager ?: run {
        val layoutManager = FlexboxLayoutManager(context)
        layoutManager.flexDirection = FlexDirection.ROW
        layoutManager.flexWrap = FlexWrap.WRAP
        layoutManager.justifyContent = JustifyContent.FLEX_START
        this.layoutManager = layoutManager
    }
}

/**
 * Extension/Binding function to set a [GenericAdapter] on this [RecyclerView]. This works with
 * [GenericAdapter] by automatically registering it to observe the view's lifecycle.
 *
 * This should be used in places where the adapter is set manually from the UI instead of being set
 * by one of the other extension/binding functions so the lifecycle features of [GenericAdapter]
 * will work correctly.
 */
@BindingAdapter("setGenericAdapter")
fun RecyclerView.setGenericAdapter(adapter: GenericAdapter) {
    this.adapter = adapter
    setAdapterObserver(adapter)
}

/**
 * Takes the provided adapter and adds it as an observer to the RecyclerView's lifecycle
 */
fun RecyclerView.setAdapterObserver(adapter: GenericAdapter) {
    findViewTreeLifecycleOwner()?.lifecycle?.addObserver(adapter) ?: kotlin.run {
        doOnLayout {
            // ensure view is laid out first so view tree will be populated
            findViewTreeLifecycleOwner()?.lifecycle?.addObserver(adapter)
        }
    }
}

/**
 * Extension/Binding function that sets the RecyclerView's layout manager to a GridLayoutManager
 * and sets the column count.
 *
 * @param columnCount - number of columns for the gridview
 */
@BindingAdapter("gridManagerWithColumnCount")
fun RecyclerView.setGridManagerWithColumnCount(columnCount: Int) {
    if (columnCount > 0) {
        layoutManager = GridLayoutManager(context, columnCount)
    }
}

/**
 * Extension/Binding function that builds a LayoutManager that has work to build an off screen load
 * cache. This is great for galleries that want to load the next image or two in line.
 *
 * @param offScreenLoadCount - number of items you want to have prepared off screen in both start and end directions
 */
@BindingAdapter("horizontalPrefetch")
fun RecyclerView.setHorizontalPrefetch(offScreenLoadCount: Int) {
    layoutManager ?: run {
        layoutManager = object : LinearLayoutManager(
                context, RecyclerView.HORIZONTAL, false
        ) {

            override fun calculateExtraLayoutSpace(
                    state: RecyclerView.State,
                    extraLayoutSpace: IntArray
            ) {
                layoutManager?.let {
                    //used to calculate off screen size
                    val item = findViewByPosition(findFirstVisibleItemPosition())
                    //pixels to load off screen
                    val size = (item?.width ?: 0) * offScreenLoadCount
                    extraLayoutSpace[0] = size
                    extraLayoutSpace[1] = size
                }
            }
        }
    }
}

/**
 * Extension/Binding function that builds a LayoutManager that has work to build an off screen load
 * cache. This is great for galleries that want to load the next image or two in line.
 *
 * @param offScreenLoadCount - number of items you want to have prepared off screen in both start and end directions
 */
@BindingAdapter("verticalPrefetch")
fun RecyclerView.setVerticalPrefetch(offScreenLoadCount: Int) {
    layoutManager ?: run {
        layoutManager = object : LinearLayoutManager(
                context, RecyclerView.VERTICAL, false
        ) {

            override fun calculateExtraLayoutSpace(
                    state: RecyclerView.State,
                    extraLayoutSpace: IntArray
            ) {
                layoutManager?.let {
                    //used to calculate off screen size
                    val item = findViewByPosition(findFirstVisibleItemPosition())
                    //pixels to load off screen
                    val size = (item?.height ?: 0) * offScreenLoadCount
                    extraLayoutSpace[0] = size
                    extraLayoutSpace[1] = size
                }
            }
        }
    }
}

/**
 * Extension/Binding function to restrict the width of a View inside of a RecyclerView to be
 * a specific width percentage
 *
 * @param widthPercentDimen - Resource Dimension representing the width to restrict the view to
 * @param includePadding - Determines if the padding needs to be included in calculating the size
 * @param itemIntervalSpace - If there's a space decoration added, make it part of the calculations
 */
@BindingAdapter(
        value = ["tileItemWidthPercent", "includePadding", "itemIntervalSpace"],
        requireAll = false
)
fun RecyclerView.setConstraintTileItemWidthPercent(
        @DimenRes widthPercentDimen: Int,
        includePadding: Boolean = false,
        itemIntervalSpace: Float = 0F
) {
    //Setting the width of the tile according to the device width
    layoutManager = object : LinearLayoutManager(
            context, RecyclerView.HORIZONTAL, false
    ) {
        override fun checkLayoutParams(layoutParams: RecyclerView.LayoutParams): Boolean {
            val displayMetrics: DisplayMetrics = context.resources.displayMetrics
            var widthPx = displayMetrics.widthPixels
            if (includePadding) {
                widthPx -= this.paddingLeft + this.paddingRight + (itemIntervalSpace * (this.itemCount - 1)).toInt()
            }
            //Trying to get the percentage value from dimens.xml
            try {
                val percentageValue = TypedValue()
                context.resources.getValue(widthPercentDimen, percentageValue, true)
                val calculatedTileWidth = (widthPx * (percentageValue.float / 100)).toInt()
                if (calculatedTileWidth > 0) {
                    layoutParams.width = calculatedTileWidth
                }
            } catch (e: Exception) {
                // Couldn't get the percent dimen.
            }

            return true
        }
    }
}

/**
 * Extension/Binding function that allows you to quickly set an ItemDecoration of space between
 * Recycler Items. Can be used for vertical or horizontal recycler lists.
 *
 * @param spaceHeight - The Space Size in pixels that you want to use as the space between items.
 */
@BindingAdapter("spaceDecoration")
fun RecyclerView.addSpaceDecoration(spaceHeight: Float) {
    addItemDecoration(TileSpacingItemDecoration(spaceHeight.toInt()))
}

/**
 * Extension/Binding function allows to attach the [PagerSnapHelper] to the recyclerview.
 * Use this snap helper to mimic the behavior of a ViewPager
 */
@BindingAdapter("addPageSnapHelper")
fun RecyclerView.addPageSnapHelper(enable: Boolean) {
    if (enable) {
        this.onFlingListener = null
        PagerSnapHelper().attachToRecyclerView(this)
    }
}

/**
 * Extension/Binding function attaches a custom [PagerSnapHelper], CarouselSnapHelper to the recyclerview.
 * Use this snap helper when tiles do not take up the full scroll width. Resolves an issue
 * where first and last items are partially obscured due to snapping.
 */
@BindingAdapter("addCarouselSnapHelper")
fun RecyclerView.addCarouselSnapHelper(enable: Boolean) {
    if (enable) {
        this.onFlingListener = null
        CarouselSnapHelper().attachToRecyclerView(this)
    }
}

/**
 * Extension/Binding function to register an action to be triggered when user scrolls to end of RV.
 *
 * @param action the action to invoke when RV reaches end.
 * @param threshold optional item threshold to invoke action before last item is visible. For example,
 *      passing threshold of 3 would invoke the action when the 3rd to last item becomes visible.
 */
@BindingAdapter(value = ["scrollToEndCallback", "scrollToEndThreshold"], requireAll = false)
fun RecyclerView.addScrollToEndListener(action: () -> Unit, threshold: Int) {
    val layoutManager = this.layoutManager ?: kotlin.run {
        TLogger.e("RecyclerView", "Error registering scroll listener: LayoutManager cannot be null")
        return
    }

    this.addOnScrollListener(object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            val totalItemCount = layoutManager.itemCount
            val lastVisibleItemPosition = layoutManager.lastVisibleItemPosition
            if (lastVisibleItemPosition + threshold >= totalItemCount - 1) {
                action.invoke()
            }
        }
    })
}

val RecyclerView.LayoutManager.lastVisibleItemPosition: Int
    get() {
        return when (this) {
            is LinearLayoutManager -> this.findLastVisibleItemPosition()
            is GridLayoutManager -> this.findLastVisibleItemPosition()
            is StaggeredGridLayoutManager -> {
                val positions = this.findLastVisibleItemPositions(null)
                positions.maxOrNull() ?: 0
            }

            else -> 0
        }
    }

/**
 * Extension / Binding function to improve this RecyclerView's horizontal scroll when it is within
 * another parent view with horizontal touch gestures (ex. swiping to change tabs for ViewPager2).
 *
 * Otherwise, this nested RV's horizontal scroll swipes may not be as easily detected as the
 * parent view will intercept and process the touch event.
 */
@BindingAdapter("supportNestedHorizontalScrollWithinViewPager")
fun RecyclerView.supportNestedHorizontalScrollWithinViewPager(enable: Boolean) {
    if (enable) {
        this.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                val action = e.action
                return if (this@supportNestedHorizontalScrollWithinViewPager.canScrollHorizontally(
                            RecyclerView.FOCUS_FORWARD
                    )
                ) {
                    when (action) {
                        MotionEvent.ACTION_MOVE ->
                            rv.parent
                                    .requestDisallowInterceptTouchEvent(true)
                    }
                    false
                } else {
                    when (action) {
                        MotionEvent.ACTION_MOVE ->
                            rv.parent
                                    .requestDisallowInterceptTouchEvent(false)
                    }
                    this@supportNestedHorizontalScrollWithinViewPager.removeOnItemTouchListener(
                            this
                    )
                    true
                }
            }

            override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {
                //unused
            }

            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
                //unused
            }
        })
    }
}

/**
 * Extension / Binding function to improve this RecyclerView's vertical scroll when it is within
 * another parent view with horizontal touch gestures (ex. swiping to change tabs for ViewPager2).
 *
 * Otherwise, this nested RV's horizontal scroll swipes may not be as easily detected as the
 * parent view will intercept and process the touch event.
 */
@BindingAdapter("supportNestedVerticalScrollWithinViewPager")
fun RecyclerView.supportNestedVerticalScrollWithinViewPager(enable: Boolean) {
    if (enable) {
        this.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                val action = e.action
                return if (this@supportNestedVerticalScrollWithinViewPager.canScrollVertically(
                            RecyclerView.FOCUS_DOWN
                    )
                ) {
                    when (action) {
                        MotionEvent.ACTION_MOVE ->
                            rv.parent
                                    .requestDisallowInterceptTouchEvent(true)
                    }
                    false
                } else {
                    when (action) {
                        MotionEvent.ACTION_MOVE ->
                            rv.parent
                                    .requestDisallowInterceptTouchEvent(false)
                    }
                    this@supportNestedVerticalScrollWithinViewPager.removeOnItemTouchListener(this)
                    true
                }
            }

            override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {
                //unused
            }

            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
                //unused
            }
        })
    }
}

/**
 * Determine whether voice announce the number of list items in the RecyclerView when user open talkback feature
 * @param talkbackItemCountEnabled
 * if it is true, the function will be control by the detailed settings of the system's talkback
 * if it is false, the function will be forcibly disabled.
 */
@BindingAdapter("talkbackItemCountEnabled")
fun RecyclerView.enableSpeakItemNumber(talkbackItemCountEnabled: Boolean) {
    if (!talkbackItemCountEnabled) {
        setAccessibilityDelegateCompat(object : RecyclerViewAccessibilityDelegate(this) {
            override fun sendAccessibilityEventUnchecked(host: View, event: AccessibilityEvent) {
                //empty by design
            }
        })
    }
}

/**
 * Binding adapter to bind visibility of the RecyclerView to list items
 *
 * This can be used to either show or hide RecyclerView based on whether the list
 * is valid and has any items present.
 * Non null and not empty - shows the RecyclerView otherwise hidden.
 * @param genericItemList - the list of GenericItems. Nullable for DataBinding purposes
 */
@BindingAdapter("visibilityWithList")
fun RecyclerView.visibilityWithList(genericItemList: List<GenericItem>?) {
    this.visibility = if (genericItemList.isNullOrEmpty()) View.GONE else View.VISIBLE
}
