package com.marriott.components.view_extensions

import android.telephony.PhoneNumberFormattingTextWatcher
import android.telephony.PhoneNumberUtils
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Patterns
import android.view.View
import android.widget.EditText
import androidx.annotation.StringRes
import androidx.databinding.BindingAdapter
import com.google.android.material.textfield.TextInputEditText
import com.marriott.mrt.core.logging.TLogger
import java.util.Locale
import kotlin.math.max

const val INTERNATIONAL_ZIP_CODE: Int = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS
const val REGEX_NAME_VALIDATION = "[a-zA-Z .'-]+"

const val CHINESE_REGEX_NAME_VALIDATION =
        "^[a-zA-Z \\u2E80-\\u2FD5\\u3400-\\u4DBF\\u4E00-\\u9FCC]+(?:[\\'\\,\\.\\-][a-zA-Z])*[a-zA-Z]*\$"

/**
 * Function/DataBinding adapter that consumes editor actions and then fires the action as a result.
 */
@BindingAdapter("onEditorAction")
fun TextInputEditText.addActionListener(action: () -> Unit) {
    setOnEditorActionListener { _, _, _ ->
        action()
        false
    }
}

/**
 * Extension/Binding function for setting a text watcher.
 *
 * @param callback - The function to be called after the text is changed, if the text changed.
 * [callback] must be a higher order function.
 */
@BindingAdapter("textWatcher")
fun TextInputEditText.addTextWatcher(callback: (String) -> Unit) {
    this.addTextChangedListener(object : TextWatcher {
        var old: String? = null

        override fun afterTextChanged(s: Editable?) {
            val new = s.toString()
            if (old != new) {
                callback.invoke(new)
            }
            old = null
        }

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            old = s.toString()
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            //unused
        }
    })
}

/**
 * Extension/Binding function for setting a phone formatting text watcher.
 *
 * @param callback - The function to be called after the text is changed, if the text changed.
 * [callback] must be a higher order function.
 */
@BindingAdapter("phoneWatcher")
fun TextInputEditText.addPhoneWatcher(callback: (String) -> Unit) {
    setText(PhoneNumberUtils.formatNumber(text.toString(), Locale.getDefault().country))
    addTextChangedListener(object : PhoneNumberFormattingTextWatcher() {
        var old: String? = null

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            old = s.toString()
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            //unused
        }

        override fun afterTextChanged(s: Editable?) {
            super.afterTextChanged(s)
            val new = s.toString()
            if (old != new) {
                callback.invoke(new)
            }
            old = null
        }
    })
}

/**
 * Extension/Binding function for setting formatted text.
 *
 * If the text differs, updates the [TextInputEditText] with the [formattedText]
 * and restores the user's cursor placement.
 *
 * if case allows user to restore the cursor while deleting from the end
 * else if handles deleting the spaces that are added as part of formatting
 * else part controls the normal functionality
 *
 * @param formattedText to set on the [TextInputEditText]
 */
@BindingAdapter("android:text")
fun TextInputEditText.setFormattedText(formattedText: String?) {
    if (formattedText == null || text.toString() == formattedText) {
        return
    }

    val oldStringLength = this.text.toString().length
    val savedSelection = this.selectionStart
    val restoreCursorToEnd = this.selectionStart == oldStringLength &&
            this.selectionEnd == oldStringLength
    val restoreCursor = formattedText.length > oldStringLength
    val textChange = max(0, formattedText.length - oldStringLength)
    val newSelectionStart = this.selectionStart + textChange
    val newSelectionEnd = this.selectionEnd + textChange
    this.setText(formattedText)
    try {
        if (restoreCursorToEnd) {
            this.setSelection(formattedText.length)
        } else if (restoreCursor) {
            this.setSelection(savedSelection)
        } else {
            this.setSelection(newSelectionStart, newSelectionEnd)
        }
    } catch (e: IndexOutOfBoundsException) {
        TLogger.e("_TextInputEditText", e.message)
    }
}

/**
 * Extension/Binding function for comparing the EditText input with compareWithString
 *
 * The EditText input and  compareWithString are comared for equals and the result is
 * sent in the callback.
 *
 * @param compareWithString - String which is compared with EditText Input
 * @param callback - callback method with the result
 */
@BindingAdapter("compareWith", "compareCallback")
fun TextInputEditText.compare(compareWithString: String, callback: (String, Boolean?) -> Unit) {
    this.addTextChangedListener(object : TextWatcher {

        override fun afterTextChanged(s: Editable?) {
            val new = s.toString()
            callback.invoke(new, new.equals(compareWithString, false))
        }

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            //unused
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            //unused
        }
    })
}

@BindingAdapter("onFocusChange")
fun TextInputEditText.onFocusChange(listener: View.OnFocusChangeListener?) {
    this.onFocusChangeListener = listener
}

@BindingAdapter("errorMsgResId", "memberNameWatcher")
fun TextInputEditText.validateMemberName(
        @StringRes errorMsgResId: Int?,
        callback: (String, Boolean, Int?) -> Unit
) {
    this.addTextChangedListener(object : TextWatcher {

        override fun afterTextChanged(s: Editable?) {
            val new = s.toString()

            if (new.isNotEmpty() &&
                    (Patterns.EMAIL_ADDRESS.matcher(new).matches() || TextUtils.isDigitsOnly(new))
            ) {
                callback.invoke(new, true, null)
            } else {
                callback.invoke(new, false, errorMsgResId)
            }
        }

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            //unused
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            //unused
        }
    })
}

@BindingAdapter(
        value = ["emptyInputError", "invalidInputError", "allowChineseInput", "userNameWatcher"],
        requireAll = false
)
fun TextInputEditText.validateUserName(
        @StringRes emptyInputError: Int?,
        @StringRes invalidInputError: Int,
        allowChineseInput: Boolean = false,
        callback: (String, Boolean, Int?) -> Unit
) {
    this.addTextChangedListener(object : TextWatcher {

        override fun afterTextChanged(s: Editable?) {
            val text = s.toString()

            when {
                text.isBlank() -> callback.invoke(text, false, emptyInputError)
                !text.matches(buildRegex()) -> callback.invoke(text, false, invalidInputError)
                else -> callback.invoke(text, true, null)
            }
        }

        private fun buildRegex(): Regex =
                (if (allowChineseInput) CHINESE_REGEX_NAME_VALIDATION else REGEX_NAME_VALIDATION)
                        .toRegex(RegexOption.IGNORE_CASE)

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            //unused
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            //unused
        }
    })
}

/**
 * Extension/Binding function for setting a phone formatting text watcher.
 *
 * @param callback - The function to be called after the text is changed, if the text changed.
 * [callback] must be a higher order function.
 */
@BindingAdapter("dateWatcher")
fun TextInputEditText.addDateWatcher(callback: (String) -> Unit) {
    addTextChangedListener(object : TextWatcher {
        private var updatedText: String? = null
        private var editing: Boolean = false
        private val MAX_LENGTH = 8
        private val MIN_LENGTH = 2
        private val ZERO = 0
        private val ONE = 1
        private val TWO = 2
        private val THREE = 3
        private val FOUR = 4
        private val NINE = 9
        private val TWELVE = 12
        private val TWENTY = 20
        private val month31 = 31
        private val month30 = 30
        private val month29 = 29
        val arr31 = intArrayOf(1, 3, 5, 7, 8, 10, 12) // months with 31 days
        val arr30 = intArrayOf(4, 6, 9, 11) // months with 30 days
        val arrFeb = intArrayOf(2)

        override fun beforeTextChanged(
                charSequence: CharSequence,
                start: Int,
                before: Int,
                count: Int
        ) {
            //unused
        }

        override fun onTextChanged(text: CharSequence, start: Int, before: Int, count: Int) {
            if (text.toString() == updatedText || editing) {
                return // no changes, ignore
            }

            //remove anything that is not a digit
            var digits = text.toString().replace("\\D".toRegex(), "")
            val length = digits.length

            if (length <= MIN_LENGTH) {
                digits = validateMonth(digits)
                updatedText = digits
                return
            }

            if (length > MAX_LENGTH) {
                digits = digits.substring(ZERO, MAX_LENGTH)
            }

            updatedText = if (length <= FOUR) {
                digits = validateDay(digits.substring(ZERO, TWO), digits.substring(TWO))
                val month = digits.substring(ZERO, TWO)
                val day = digits.substring(TWO)

                String.format(Locale.getDefault(), "%s/%s", month, day)
            } else {
                digits = digits.substring(ZERO, TWO) + digits.substring(TWO, FOUR) + validateYear(
                        digits.substring(FOUR)
                )
                val month = digits.substring(ZERO, TWO)
                val day = digits.substring(TWO, FOUR)
                val year = digits.substring(FOUR)

                String.format(Locale.getDefault(), "%s/%s/%s", month, day, year)
            }
        }

        override fun afterTextChanged(editable: Editable) {
            if (editing) return

            editing = true

            editable.clear()
            editable.insert(ZERO, updatedText)

            editing = false

            //invoke callback
            updatedText?.let(callback)
        }

        /**
         * Utility to validate that the text entered in the month and day positions is valid together
         * For example, 02/30 is not allowed as Feb 30th is not a real date.
         * Removes any typed text that is not appropriate.
         */
        private fun validateDay(month: String, localDay: String): String {
            var day = localDay
            if (day.length == ONE &&
                    (
                            (day.toInt() > THREE && month.toInt() !in arrFeb) ||
                                    (day.toInt() > TWO && month.toInt() in arrFeb)
                            )
            ) {
                day = "0$localDay" // First number not valid, preceed with 0.
            }

            return when (month.toInt()) {
                in arr31 -> validateMonthDayCombo(month, arr31, day, month31)
                in arr30 -> validateMonthDayCombo(month, arr30, day, month30)
                in arrFeb -> validateMonthDayCombo(month, arrFeb, day, month29)
                else -> "$month$day"
            }

        }

        /**
         * Utility to validate that the text entered in the month and day positions is valid together
         * Removes any typed text that is not appropriate.
         */
        private fun validateMonthDayCombo(
                month: String,
                arr: IntArray,
                day: String,
                maxDay: Int
        ): String {
            if (month.toInt() in arr) {
                if (day.toInt() > maxDay || (day.length == TWO && day.toInt() == ZERO)) {
                    //not valid combo. Only keep the month around.
                    return "$month${day.substring(ZERO, ONE)}"
                }
            }
            return "$month$day"
        }

        /**
         * Utility to validate that the text entered into the year position is in this century.
         * Removes any typed text that is not appropriate.
         */
        private fun validateYear(year: String): String {
            return if (year.length == ONE && year.toInt() != TWO) {
                "" //first character must be a 2 (we will need to change this in 980 years)
            } else if (year.length == TWO && year.toInt() != TWENTY) {
                //first two characters must be 20 (we will need to change this in 80 years.)
                year.substring(ZERO, ONE)
            } else {
                year
            }
        }

        /**
         * Utility to validate that the text entered in the month position is valid month
         * Removes any typed text that is not appropriate.
         */
        private fun validateMonth(month: String): String {
            return if (month.length == ONE && month.toInt() in TWO..NINE) {
                "0$month"
            } else if (month.length == TWO && month.toInt() > TWELVE) {
                month.substring(ZERO, ONE)
            } else {
                month
            }
        }
    })
}

/**
 * Sets the input type of an edit text the one provided. The key difference versus the one that is out of the box
 * is that this one will first check to ensure the newInputType you are providing is not null
 * and is different than the existing one before it makes a change.
 */
@BindingAdapter("mrtInputType")
fun EditText.zipCodeInputType(newInputType: Int?) {
    if (newInputType != null && newInputType != inputType) {
        inputType = newInputType
    }
}
