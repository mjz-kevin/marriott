package com.marriott.components.item_decoration

import android.graphics.Rect
import android.view.View
import android.widget.LinearLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.marriott.mrt.core.extensions.getOrDefault

/**
 *  Created by vjoy121 on 05/05/2021
 *
 * Item decoration class for adding spacing between the recycler view tiles.Supports VERTICAL and
 * HORIZONTAL LinearLayoutManager.
 *
 * @property spaceSize - the Size in pixels that you want the space to be
 */
class TileSpacingItemDecoration(private val spaceSize: Int) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
            outRect: Rect,
            view: View,
            parent: RecyclerView,
            state: RecyclerView.State
    ) {
        with(outRect) {
            //Only apply the spacing between the items, not after the last one
            if (parent.layoutManager is LinearLayoutManager && parent.getChildAdapterPosition(view)
                < (parent.adapter?.itemCount.getOrDefault() - 1)
            ) {
                if ((parent.layoutManager as LinearLayoutManager).orientation == LinearLayout.VERTICAL) {
                    bottom = spaceSize
                } else {
                    right = spaceSize
                }
            }
        }
    }
}
