package com.marriott.mrt.v10.core.view_extensions

import androidx.databinding.BindingAdapter
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

/**
 * Binding adapter to show or dismiss the SwipeRefreshLayout loader through XML.
 * @param isRefreshing if true, shows the loader. Else, hides the loader
 */
@BindingAdapter("isRefreshing")
fun SwipeRefreshLayout.onRefresh(isRefreshing: Boolean = false) {
    this.isRefreshing = isRefreshing
}
