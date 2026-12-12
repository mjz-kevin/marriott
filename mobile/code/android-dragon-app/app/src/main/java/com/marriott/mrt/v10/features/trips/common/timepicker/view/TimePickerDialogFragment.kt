package com.marriott.mrt.v10.features.trips.common.timepicker.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentTimePickerDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingDialogFragment
import com.marriott.mrt.v10.features.trips.common.timepicker.view_model.TimePickerEvents
import com.marriott.mrt.v10.features.trips.common.timepicker.view_model.TimePickerViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar
import java.util.TimeZone

/**
 * Time picker for selecting a trip's arrival time / Wake up call time
 */
@AndroidEntryPoint
class TimePickerDialogFragment :
    MarriottBaseDataBindingDialogFragment<TripsFragmentTimePickerDialog10Binding, TimePickerViewModel>() {

    override val viewModel: TimePickerViewModel by viewModels()

    var callback: TimePickerCallback? = null

    override fun bindingInflater(): Inflater<TripsFragmentTimePickerDialog10Binding> =
            TripsFragmentTimePickerDialog10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = arguments?.get(ARG_PARAM_DIALOG_TITLE) as? String
                ?: getString(R.string.STAY_CHECK_IN_ARRIVAL_TIME_ICON_LABEL)

        val startDate = arguments?.get(ARG_PARAM_START_DATE_TIME) as? Calendar
                ?: run {
                    TLogger.d(TAG, "Error creating time dialog fragment due to missing required argument...")
                    dismiss()
                    return
                }

        val lowerBound = arguments?.get(ARG_PARAM_LOWER_BOUND_TIME) as? Calendar
                ?: run {
                    TLogger.d(TAG, "Error creating time dialog fragment due to missing required argument...")
                    dismiss()
                    return
                }

        val upperBound = arguments?.get(ARG_PARAM_UPPER_BOUND_TIME) as? Calendar
                ?: run {
                    TLogger.d(TAG, "Error creating time dialog fragment due to missing required argument...")
                    dismiss()
                    return
                }

        val defaultDateTime = arguments?.get(ARG_PARAM_DEFAULT_SELECTED_TIME) as? Calendar
                ?: lowerBound

        val timeZone = arguments?.get(ARG_PARAM_TIME_ZONE) as? TimeZone

        val isWakeUpCallTimePicker = arguments?.get(ARG_PARAM_IS_WAKE_UP_CALL_TIMER) as? Boolean
                ?: false
        //To determine whether the only one date picker should be shown or not
        val showSingleDatePicker = arguments?.get(ARG_PARAM_SHOW_SINGLE_DATE_PICKER) as? Boolean
                ?: false

        viewModel.init(
                title = title,
                startDate = startDate,
                lowerBound = lowerBound,
                upperBound = upperBound,
                defaultTime = defaultDateTime,
                timeZone = timeZone,
                isWakeUpCallTimePicker = isWakeUpCallTimePicker,
                showSingleDatePicker = showSingleDatePicker
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.layoutTimeSelection.hourAutoCompleteTextView.setOnItemClickListener { _, _, position, _ ->
            viewModel.onHourPositionChanged(position)
        }

        binding.layoutTimeSelection24H.hourAutoCompleteTextView24.setOnItemClickListener { _, _, position, _ ->
            viewModel.onHourPositionChanged(position)
        }

        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                TimePickerEvents.CancelEvent -> dismiss()
                is TimePickerEvents.TimeSelectedEvent -> {
                    callback?.onTimeSelected(selectedDateTime = event.selectedDateTime)
                    dismiss()
                }
            }
        }
    }

    companion object {
        val TAG = TimePickerDialogFragment::class.java.simpleName
        private const val ARG_PARAM_START_DATE_TIME: String = "ARG_PARAM_START_DATE_TIME"
        private const val ARG_PARAM_LOWER_BOUND_TIME: String = "ARG_PARAM_LOWER_BOUND_TIME"
        private const val ARG_PARAM_UPPER_BOUND_TIME: String = "ARG_PARAM_UPPER_BOUND_TIME"
        private const val ARG_PARAM_DEFAULT_SELECTED_TIME: String = "ARG_PARAM_DEFAULT_SELECTED_TIME"
        private const val ARG_PARAM_TIME_ZONE: String = "ARG_PARAM_TIME_ZONE"
        private const val ARG_PARAM_IS_WAKE_UP_CALL_TIMER: String = "ARG_PARAM_IS_WAKE_UP_CALL_TIMER"
        private const val ARG_PARAM_SHOW_SINGLE_DATE_PICKER: String = "ARG_PARAM_SHOW_SINGLE_DATE_PICKER"
        private const val ARG_PARAM_DIALOG_TITLE: String = "ARG_PARAM_DIALOG_TITLE"

        /**
         * Returns a new instance of [TimePickerDialogFragment].
         *
         * @param title dialog title
         * @param startDate the start date of the trip.
         * @param lowerBoundTime the earliest time that may be selected.
         * @param upperBoundTime the latest time that may be selected.
         * @param defaultTime the default selected time.
         * @param timeZone optional time zone that will be used to format arrival dates.
         * @param isWakeUpCallTimePicker whether the time picker used for WakeUp Call Time.
         * @param showSingleDatePicker  whether to show only single date picker
         * default value is false that means time picker is for setting the Arrival Time.
         */
        fun newInstance(
                title: String? = null,
                startDate: Calendar,
                lowerBoundTime: Calendar,
                upperBoundTime: Calendar,
                defaultTime: Calendar?,
                timeZone: TimeZone? = null,
                isWakeUpCallTimePicker: Boolean = false,
                showSingleDatePicker: Boolean = false
        ): TimePickerDialogFragment {
            val fragment = TimePickerDialogFragment()
            fragment.arguments = bundleOf(
                    ARG_PARAM_DIALOG_TITLE to title,
                    ARG_PARAM_START_DATE_TIME to startDate,
                    ARG_PARAM_LOWER_BOUND_TIME to lowerBoundTime,
                    ARG_PARAM_UPPER_BOUND_TIME to upperBoundTime,
                    ARG_PARAM_DEFAULT_SELECTED_TIME to defaultTime,
                    ARG_PARAM_TIME_ZONE to timeZone,
                    ARG_PARAM_IS_WAKE_UP_CALL_TIMER to isWakeUpCallTimePicker,
                    ARG_PARAM_SHOW_SINGLE_DATE_PICKER to showSingleDatePicker
            )
            return fragment
        }
    }

    /**
     * Callback to listen when a time has been selected.
     */
    interface TimePickerCallback {
        fun onTimeSelected(selectedDateTime: Calendar)
    }
}
