package com.marriott.mrt.v10.core.util

import android.content.Context
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.databinding.BindingAdapter
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputLayout
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.ADAUtils.accessibilityManager
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.abbreviationContentDescription
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object ADAUtils {

    val accessibilityManager = MainApplication.getInstance().getSystemService(
            Context.ACCESSIBILITY_SERVICE
    ) as AccessibilityManager

    /**
     * Focus to the view after few millisec.
     *
     * @param view
     * View to focus.
     * @param delayMillis
     * delay in millisec
     */
    fun tryAccessibilityFocusWithDelay(view: View?, delayMillis: Long) {
        view?.postDelayed({ //Request Accessibility focus
            tryAccessibilityFocus(view)
        }, delayMillis)
    }

    /**
     * Focus to the view.
     *
     * @param view
     * View to focus.
     */
    fun tryAccessibilityFocus(view: View?) {
        view?.let {
            it.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER)
            it.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED)
        }
    }

    /**
     * Build a Section CD based on the provided label and section size.
     *
     * @param label - Resource String for the label of the section
     * @param sectionSize - size of the section. If not greater than 0 it is not used.
     */
    fun View.buildSectionContentDescription(@StringRes label: Int, sectionSize: Int = 0): String {
        return buildSectionContentDescription(resources.getString(label))
    }

    /**
     * Build a Section CD based on the provided label and section size.
     *
     * @param label - String for the label of the section
     * @param sectionSize - size of the section. If not greater than 0 it is not used.
     */
    fun View.buildSectionContentDescription(label: String, sectionSize: Int = 0): String {
        val cdString = mutableListOf(label, resources.getString(R.string.HEADER_ROLE_ADA))
        if (sectionSize > 0) {
            cdString.add(resources.getString(R.string.ITEMS_ADA, sectionSize))
        }
        return cdString.joinToString()
    }
}

/**
 * Extension/Binding function that will convert strings with numeric abbreviations
 * to a human readable friendly content description.
 *
 * @param isNumericAbbreviation - when true will do the abbreviation conversion
 */
@BindingAdapter("isNumericAbbreviation")
fun TextView.setNumericAbbreviationContentDescription(isNumericAbbreviation: Boolean) {
    if (isNumericAbbreviation) {
        this.contentDescription = context.abbreviationContentDescription(this.text.toString())
    }
}

/**
 * This function is using for requesting focus for that field which has msg and announcing that msg
 * This will work once accessibility is turned on
 */
fun TextInputLayout.requestFocusAndAnnounceAccessibilityForMessageRes(
        messageRes: Int
) {
    with(this) {
        clearFocus()
        this.announceAccessibilityForMessageRes(messageRes)
        requestFocus()
    }
}

/**
 * This fun is used for announcing msg of TextInputLayout
 */
fun TextInputLayout.announceAccessibilityForMessageRes(errorMessageRes: Int) {
    this.context.getString(errorMessageRes).let { message ->
        this.announceForAccessibility(message)
    }
}

/**
 * Utility method for handling error scenarios in forum screens like AddPayment, GuestInfo, Join etc.
 * It reads out all the listed errors and focus on the first error view.
 */
fun List<TextInputLayout>.announceAndFocusError() {
    if (accessibilityManager.isEnabled) {
        accessibilityManager.interrupt()

        firstOrNull()?.findViewTreeLifecycleOwner()?.lifecycleScope?.launch {
            delay(1500)
            firstOrNull { it.isErrorEnabled }?.let { view ->
                val errorList = filter { it.isErrorEnabled }.map { it.error }
                view.announceForAccessibility(
                        view.context.getString(R.string.INPUT_ERROR_ADA_TEXT, errorList.joinToString())
                )
                delay(errorList.size * 2000L)
                // avoids repetition for single error
                if (errorList.size > 1) {
                    view.announceForAccessibility(view.error)
                    delay(2000)
                }
                view.requestFocus()
            }
        }
    }
}
