package com.marriott.components.carousel_snap_helper

import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView

/**
 * A custom [PagerSnapHelper]
 * Use this snap helper when tiles do not take up the full scroll width. Resolves an issue
 * where first and last items are partially obscured due to snapping.
 */
class CarouselSnapHelper : PagerSnapHelper() {

    override fun findSnapView(layoutManager: RecyclerView.LayoutManager): View? =
            (layoutManager as? LinearLayoutManager)?.let {
                if (!isFirstOrLastItemVisible(it)) {
                    super.findSnapView(layoutManager)
                } else {
                    null
                }
            }

    private fun isFirstOrLastItemVisible(layoutManager: LinearLayoutManager) =
            layoutManager.findFirstVisibleItemPosition() == 0 ||
                    layoutManager.findLastVisibleItemPosition() == layoutManager.itemCount - 1
}
