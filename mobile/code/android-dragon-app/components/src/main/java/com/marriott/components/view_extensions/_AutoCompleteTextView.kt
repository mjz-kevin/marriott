package com.marriott.components.view_extensions

import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import androidx.databinding.InverseMethod
import androidx.databinding.adapters.ListenerUtil
import com.marriott.components.R
import com.marriott.mrt.core.logging.TLogger

/**
 * Support Two-way Data Binding for selectedPosition.
 * Will catch the IndexOutOfBoundsException if the adapter items have NOT yet been initialized.
 * @param ignoreSelectionAction used to avoid setText on click of dropdown item, when we need set
 * custom text instead of text shown in dropdown
 */
@BindingAdapter(value = ["selectedPosition", "ignoreSelectionAction"], requireAll = false)
fun AutoCompleteTextView.setSelectedPosition(selectedPosition: Int?, ignoreSelectionAction: Boolean = false) {
    if (ignoreSelectionAction.not()) {
        if (selectedPosition != getSelectedPosition()) {
            if (selectedPosition == null || selectedPosition == -1) {
                setText(null, false)
            } else {
                try {
                    setText(adapter.getItem(selectedPosition) as? String, false)
                } catch (e: IndexOutOfBoundsException) {
                    TLogger.e("_AutoCompleteTextView", e.message)
                }
            }
        }
    }
}

/**
 * Support Two-way Data Binding for selectedPosition.
 * Similar to AutoCompleteTextView.setSelectedPosition, but it will set a leading 0 if the result is a single char
 * It's used to enforce visualization of hours as 2 digits, currently in the time picker
 * Will catch the IndexOutOfBoundsException if the adapter items have NOT yet been initialized.
 */
@BindingAdapter(value = ["selectedPositionTwoDigits", "ignoreSelectionAction"], requireAll = false)
fun AutoCompleteTextView.selectedPositionTwoDigits(selectedPosition: Int?, ignoreSelectionAction: Boolean = false) {
    if (ignoreSelectionAction.not()) {
        if (selectedPosition == null || selectedPosition == -1) {
            setText(null, false)
        } else {
            try {
                val value = (adapter.getItem(selectedPosition) as? String)?.run {
                    if (length == 1) "0$this" else this
                }
                setText(value, false)
            } catch (e: IndexOutOfBoundsException) {
                TLogger.e("_AutoCompleteTextView", e.message)
            }
        }
    }
}

@SuppressWarnings("kotlin:S6530")//suppressing as there is no way around this unchecked cast
@InverseBindingAdapter(attribute = "selectedPosition")
fun AutoCompleteTextView.getSelectedPosition(): Int =
        (adapter as? ArrayAdapter<String>)?.getPosition(text.toString()) ?: -1

@BindingAdapter("selectedPositionAttrChanged")
fun AutoCompleteTextView.listenToSelectedPosition(listener: InverseBindingListener) {
    listenToChanges(this, listener)
}

/**
 * Support Two-way Data Binding for selectedItem
 */
@BindingAdapter("selectedItem")
fun AutoCompleteTextView.setSelectedItem(selectedItem: String?) {
    if (selectedItem != getSelectedItem()) {
        setText(selectedItem, false)
    }
}

@InverseBindingAdapter(attribute = "selectedItem")
fun AutoCompleteTextView.getSelectedItem() = text.toString()

@BindingAdapter("selectedItemAttrChanged")
fun AutoCompleteTextView.listenToSelectedItem(listener: InverseBindingListener) {
    listenToChanges(this, listener)
}

/**
 * Common listener to detect AutoCompleteTextView text changes for two-way data binding
 */
private fun listenToChanges(
        autoCompleteTextView: AutoCompleteTextView,
        listener: InverseBindingListener
) {
    val newTextWatcher = object : TextWatcher {
        override fun afterTextChanged(s: Editable?) {
            //unused
        }

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            //unused
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            listener.onChange()
        }
    }

    // precaution to prevent duplicate TextWatchers
    val oldTextWatcher =
            ListenerUtil.trackListener(autoCompleteTextView, newTextWatcher, R.id.textWatcher)
    oldTextWatcher?.run { autoCompleteTextView.removeTextChangedListener(oldTextWatcher) }
    newTextWatcher.run { autoCompleteTextView.addTextChangedListener(newTextWatcher) }
}

/**
 * Optional converter that can be used to convert the drop down position to the String value when binding data
 */
object DropdownConverter {
    @JvmStatic
    fun positionToString(view: AutoCompleteTextView, value: Int): String? =
            try {
                (view.adapter.getItem(value) as? String)
            } catch (e: Exception) {
                TLogger.e("_AutoCompleteTextView", e.message)
                null
            }

    @SuppressWarnings("kotlin:S6530")//suppressing as there is no way around this unchecked cast
    @InverseMethod("positionToString")
    @JvmStatic
    fun stringToPosition(view: AutoCompleteTextView, value: String): Int {
        return (view.adapter as? ArrayAdapter<String>)?.getPosition(value) ?: -1
    }
}
