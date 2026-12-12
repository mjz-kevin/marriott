package com.marriott.mrt.v10.ui.common.calendar_view.adapter_items

import androidx.annotation.StyleRes
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Generic Adapter Item for showing titles in the calendar.
 *
 * @property monthId - integer representation of the month
 * @property label - the label you want to show for the month
 * @property titleSpan - the span you want for this title.
 */
data class CalendarMonthTitleItem(
        val monthId: Int,
        val label: String,
        val isRedesign: Boolean = false,
        private val titleSpan: Int,
        private val action: CalendarMonthTileActions
) : CalendarMonthItem(titleSpan) {
    private val _contentDescription = MutableLiveData<String>().apply { postValue(label) }
    val contentDescription: LiveData<String> = _contentDescription

    @StyleRes
    val textStyle: Int = if (isRedesign) R.style.Text_SubTitle_Small else R.style.Text_Overline_Inverse

    override fun getItemId() = label.hashCode()
    override fun getLayoutId() = R.layout.calendar_month_title_item_10
    override fun getItemActionCallback(): GenericItemActionCallback = action

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)

        lifecycle.addObserver(
                LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            action.onCalendarMonthTileVisible(label)
                        }

                        else -> {
                        }
                    }
                }
        )
    }

    fun updateContentDescription(text: String) {
        _contentDescription.postValue(text)
    }
}

interface CalendarMonthTileActions : GenericItemActionCallback {
    fun onCalendarMonthTileVisible(month: String)
}
