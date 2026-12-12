package com.marriott.components.generic_adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView

/**
 * Generic ViewHolder used to hold the inflated view of the [GenericAdapter]
 *
 * @property itemView - the view inflated for the RecyclerView
 */
class GenericItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    // hold reference to the item behind this ViewHolder so the adapter can update its lifecycle
    var item: GenericItem? = null
}
