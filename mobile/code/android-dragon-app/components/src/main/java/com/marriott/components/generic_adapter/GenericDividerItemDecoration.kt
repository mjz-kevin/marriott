package com.marriott.components.generic_adapter

import android.content.Context
import android.graphics.Canvas
import android.graphics.Rect
import android.view.View
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.DividerItemDecoration.HORIZONTAL
import androidx.recyclerview.widget.DividerItemDecoration.VERTICAL
import androidx.recyclerview.widget.RecyclerView

/**
 * [DividerItemDecoration] that can be applied to a [RecyclerView] to draw divider lines between items.
 *
 * @param skipAfterLastItem when true, does NOT display a divider line after the last item in the [RecyclerView].
 * @param orientation of the [RecyclerView] - if [VERTICAL] will draw horizontal lines, and vice versa.
 */
class GenericDividerItemDecoration(
        private val context: Context,
        @DrawableRes private val dividerResId: Int,
        private val skipAfterLastItem: Boolean = true,
        private val orientation: Int = VERTICAL,
        @DimenRes private val margin: Int = 0,
) : RecyclerView.ItemDecoration() {

    /**
     * Removes the divider offset for the last item, if [skipAfterLastItem] is true.
     */
    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        super.getItemOffsets(outRect, view, parent, state)

        val isLastItem = parent.getChildAdapterPosition(view) == state.itemCount - 1
        if (skipAfterLastItem && isLastItem) {
            outRect.setEmpty()
        }
    }

    /**
     * Hides the divider after the last item, if [skipAfterLastItem] is true.
     */
    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val range = if (skipAfterLastItem) 0..parent.childCount - 2 else 0..parent.childCount - 1
        ContextCompat.getDrawable(context, dividerResId)?.let {
            for (i in range) {
                val child: View = parent.getChildAt(i)
                val params = child.layoutParams as RecyclerView.LayoutParams

                val margin = if (margin != 0) context.resources.getDimension(margin).toInt() else 0

                var dividerTop = child.bottom + params.bottomMargin
                var dividerBottom = dividerTop + it.intrinsicHeight
                var dividerLeft: Int = child.right + params.rightMargin
                var dividerRight: Int = dividerLeft + it.intrinsicWidth

                if (orientation == VERTICAL) {
                    dividerLeft = parent.paddingStart + margin
                    dividerRight = parent.width - parent.paddingEnd - margin
                } else if (orientation == HORIZONTAL) {
                    dividerTop = parent.paddingTop + margin
                    dividerBottom = parent.height - parent.paddingBottom - margin
                }
                it.setBounds(dividerLeft, dividerTop, dividerRight, dividerBottom)
                it.draw(c)
            }
        }
    }
}
