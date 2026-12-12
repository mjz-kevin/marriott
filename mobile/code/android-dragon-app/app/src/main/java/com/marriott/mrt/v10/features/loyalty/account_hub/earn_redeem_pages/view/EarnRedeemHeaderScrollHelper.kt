package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view

import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.marriott.mrt.R

/**
 * Earn Redeem Header Scroll Helper to support Recycler view Scroll listener and Tab Selected Listener.
 * This helps to handle highlighting the title tab when bottom recyclerview items are scrolled
 * and vice versa(scroll to the recyclerview item position when title tab is clicked) APP-41235
 *
 * @param recyclerView Recycler view to which title tab should be set
 * @param tabLayout TabLayout which when clicked should scroll the recyclerview to the given index
 * @param onScrollChanged function that will be called when recyclerview is scrolled
 * @param onTabClicked function that will be called when tab is selected
 */
class EarnRedeemHeaderScrollHelper(
        recyclerView: RecyclerView,
        tabLayout: TabLayout,
        private val onScrollChanged: (
                firstVisibleItemPosition: Int,
                lastVisibleItemPosition: Int
        ) -> Unit = { _, _ -> },
        private val onTabClicked: (
            isSelected: Boolean,
            tabPosition: Int,
            view: View,
            isRvScrolled: Boolean
        ) -> Unit = { _, _, _, _ -> }
) : RecyclerView.OnScrollListener(), TabLayout.OnTabSelectedListener {

    private var isRVScrolled = false
    private val linearLayoutManager = recyclerView.layoutManager as? LinearLayoutManager

    init {
        recyclerView.clearOnScrollListeners()
        recyclerView.addOnScrollListener(this)
        tabLayout.addOnTabSelectedListener(this)
    }

    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
        super.onScrollStateChanged(recyclerView, newState)

        if (newState == RecyclerView.SCROLL_STATE_IDLE) {
            linearLayoutManager?.let { layoutManager ->
                val firstCompletelyVisibleItemPosition =
                        layoutManager.findFirstCompletelyVisibleItemPosition()
                val lastVisibleItemPosition =
                        layoutManager.findLastCompletelyVisibleItemPosition()
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                scrollStateChanged(
                        firstCompletelyVisibleItemPosition,
                        firstVisibleItemPosition,
                        lastVisibleItemPosition
                )
            }
        }
    }

    private fun scrollStateChanged(
            firstCompletelyVisibleItemPosition: Int,
            firstVisibleItemPosition: Int,
            lastVisibleItemPosition: Int
    ) {
        // Checking whether item at firstCompletelyVisibleItemPosition is available, if available
        // use it(sometimes this adapter function returns -1 indicating that there aren't any visible
        // item). Else check item at firstVisibleItemPosition is available and set the title tab accordingly.
        // return if both these functions return -1.
        val visibleItemPosition = firstCompletelyVisibleItemPosition.takeIf {
            it != RecyclerView.NO_POSITION
        } ?: firstVisibleItemPosition.takeIf { it != RecyclerView.NO_POSITION } ?: return

        isRVScrolled = true
        onScrollChanged(visibleItemPosition, lastVisibleItemPosition)

    }

    override fun onTabSelected(tab: TabLayout.Tab?) {
        val view = tab?.customView?.findViewById<MaterialButton>(
                R.id.earn_redeem_header_button
        )
        if (view != null) {
            onTabClicked(true, tab.position, view, isRVScrolled)
        }
        isRVScrolled = false
    }

    override fun onTabUnselected(tab: TabLayout.Tab?) {
        if (tab != null) {
            val view = tab.customView?.findViewById<MaterialButton>(
                    R.id.earn_redeem_header_button
            )
            if (view != null) {
                onTabClicked(false, tab.position, view, isRVScrolled)
            }
        }
    }

    override fun onTabReselected(tab: TabLayout.Tab?) {
        // Not used
    }
}
