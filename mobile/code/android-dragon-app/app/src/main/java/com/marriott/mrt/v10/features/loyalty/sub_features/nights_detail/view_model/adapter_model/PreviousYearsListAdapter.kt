package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.adapter_model

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.databinding.DataBindingUtil
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyNightsDetailsPreviousYearsList10Binding

class PreviousYearsListAdapter(context: Context, val items: List<NightsDetailsPreviousYearsItem>) : ArrayAdapter<NightsDetailsPreviousYearsItem>(
        context,
        0,
        items
) {
    private lateinit var holder: YearViewHolder
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        if (convertView == null) {
            val itemBinding: LoyaltyNightsDetailsPreviousYearsList10Binding = DataBindingUtil
                    .inflate(
                            LayoutInflater.from(context),
                            R.layout.loyalty_nights_details_previous_years_list_10,
                            parent,
                            false
                    )
            itemBinding.item = items[position]
            holder = YearViewHolder(itemBinding)
            holder.view = itemBinding.root
            holder.view.tag = holder
        } else {
            holder = convertView.tag as YearViewHolder
        }
        return holder.view
    }

    private class YearViewHolder(binding: LoyaltyNightsDetailsPreviousYearsList10Binding) {
        var view: View

        init {
            view = binding.root
        }
    }
}
