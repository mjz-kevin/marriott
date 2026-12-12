package com.marriott.mrt.v10.ui.common.calendar_view.adapter_items

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Base Calendar month item. Can be used just for creating empty space to offset days in
 * the right spot or extended for the title of the month to span correctly.
 */
open class CalendarMonthItem(val span: Int, val sectionMatcher: String? = null) : GenericItem() {
    override fun getLayoutId() = R.layout.calendar_month_item_10
    fun getSpanSize(): Int = span
    override fun sectionMatcher(): Int {
        return sectionMatcher?.hashCode() ?: super.sectionMatcher()
    }
}
