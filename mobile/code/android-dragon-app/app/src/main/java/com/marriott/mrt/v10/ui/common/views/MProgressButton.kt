package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.ColorInt
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.cardview.widget.CardView
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LayoutProgressButton10Binding

/**
 * This is a custom [CardView] that creates the appearance of a button with some additional
 * loading functionality.
 *
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/ckta9ym0406hx012yd0zvc33s/play
 */
class MProgressButton(context: Context, attrs: AttributeSet? = null) : CardView(context, attrs) {

    private val binding: LayoutProgressButton10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.layout_progress_button_10,
            this,
            true
    )

    init {
        // set to FOCUSABLE so focus isn't lost when clickable is set to false while loading
        focusable = View.FOCUSABLE
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        setupAttributes(attrs)
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        if (attrs != null) {
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MProgressButton,
                    0,
                    0
            )
            try {
                setButtonText(typedArray.getString(R.styleable.MProgressButton_buttonText))
                setButtonStartText(typedArray.getString(R.styleable.MProgressButton_buttonStartText))
                setButtonEndText(typedArray.getString(R.styleable.MProgressButton_buttonEndText))
                setLoadingText(typedArray.getString(R.styleable.MProgressButton_loadingText))
                setContentDescriptionLoading(
                        typedArray.getString(R.styleable.MProgressButton_contentDescriptionLoading)
                )
                setTextStyle(
                        typedArray.getResourceId(
                                R.styleable.MProgressButton_textStyle,
                                Int.MIN_VALUE
                        )
                )
                setTextColor(
                        typedArray.getColor(
                                R.styleable.MProgressButton_textColor,
                                context.getColor(R.color.action_button_group)
                        )
                )
                setButtonMaxWidth(
                        typedArray.getDimension(
                                R.styleable.MProgressButton_buttonMaxWidth,
                                Float.MAX_VALUE
                        )
                )
                setIsLoading(typedArray.getBoolean(R.styleable.MProgressButton_isLoading, false))
            } finally {
                typedArray.recycle()
            }
        }
    }

    /**
     * Set the text to appear centered in the button when not loading.
     */
    fun setButtonText(buttonText: String?) {
        binding.buttonTextView.text = buttonText
    }

    /**
     * Set the text resource to appear centered in the button when not loading.
     */
    fun setButtonText(@StringRes buttonTextRes: Int) {
        binding.buttonTextView.setText(buttonTextRes)
    }

    /**
     * Set the text to appear aligned with the start of the button when not loading.
     */
    fun setButtonStartText(buttonStartText: String?) {
        binding.buttonStartTextView.text = buttonStartText
    }

    /**
     * Set the text resource to appear aligned with the start of the button when not loading.
     */
    fun setButtonStartText(@StringRes buttonStartTextRes: Int) {
        binding.buttonStartTextView.setText(buttonStartTextRes)
    }

    /**
     * Set the text to appear aligned with the end of the button when not loading.
     */
    fun setButtonEndText(buttonEndText: String?) {
        binding.buttonEndTextView.text = buttonEndText
    }

    /**
     * Set the text resource to appear aligned with the end of the button when not loading.
     */
    fun setButtonEndText(@StringRes buttonEndTextRes: Int) {
        binding.buttonEndTextView.setText(buttonEndTextRes)
    }

    /**
     * Set the text to appear when loading.
     */
    fun setLoadingText(loadingText: String?) {
        binding.loadingTextView.text = loadingText
        binding.loadingStartTextView.text = loadingText
    }

    /**
     * Set the text resource to appear when loading.
     */
    fun setLoadingText(@StringRes loadingTextRes: Int) {
        binding.loadingTextView.setText(loadingTextRes)
        binding.loadingStartTextView.setText(loadingTextRes)
    }

    /**
     * Set the max width for the button.
     */
    fun setButtonMaxWidth(maxWidth: Float) {
        binding.buttonTextView.maxWidth = maxWidth.toInt()
    }

    /**
     * Set the content description for the loading state.
     */
    fun setContentDescriptionLoading(contentDescriptionLoading: String?) {
        binding.loadingTextView.contentDescription = contentDescriptionLoading
        binding.loadingStartTextView.contentDescription = contentDescriptionLoading
    }

    /**
     * Set the content description resource for the loading state.
     */
    fun setContentDescriptionLoading(@StringRes contentDescriptionLoadingResource: Int?) {
        contentDescriptionLoadingResource?.let {
            binding.loadingTextView.contentDescription = resources.getString(contentDescriptionLoadingResource)
            binding.loadingStartTextView.contentDescription = resources.getString(contentDescriptionLoadingResource)
        }
    }

    /**
     * Set the color for all text in the button.
     */
    fun setTextColor(@ColorInt textColor: Int) {
        binding.buttonTextView.setTextColor(textColor)
        binding.buttonStartTextView.setTextColor(textColor)
        binding.buttonEndTextView.setTextColor(textColor)
        binding.loadingTextView.setTextColor(textColor)
        binding.loadingStartTextView.setTextColor(textColor)
    }

    /**
     * Set the text style for all the text in the button.
     */
    fun setTextStyle(@StyleRes resourceId: Int) {
        binding.buttonTextView.setTextStyleIfValid(resourceId)
        binding.buttonStartTextView.setTextStyleIfValid(resourceId)
        binding.buttonEndTextView.setTextStyleIfValid(resourceId)
        binding.loadingTextView.setTextStyleIfValid(resourceId)
        binding.loadingStartTextView.setTextStyleIfValid(resourceId)
    }

    /**
     * Set the loading state. When false, the button will show its start, end, and/or center text.
     * When true & buttonEndText is empty, the button will show its loading text.
     * When true & buttonEndText is not empty, the button will show its loading start text & end load spinner.
     * If loading state is changed while focused,
     * the view will automatically trigger accessibility TalkBack to read the new state.
     */
    fun setIsLoading(isLoading: Boolean) {
        when {
            isLoading && binding.buttonEndTextView.text.isEmpty() -> {
                isClickable = false
                binding.buttonGroup.visibility = View.GONE
                binding.loadingGroup.visibility = View.VISIBLE
            }

            isLoading && binding.buttonEndTextView.text.isNotEmpty() -> {
                isClickable = false
                binding.buttonGroup.visibility = View.GONE
                binding.loadingEndGroup.visibility = View.VISIBLE
            }

            else -> {
                isClickable = true
                binding.buttonGroup.visibility = View.VISIBLE
                binding.loadingGroup.visibility = View.GONE
                binding.loadingEndGroup.visibility = View.GONE
            }
        }

        if (isFocused || isAccessibilityFocused) {
            // trigger TalkBack to read the new state if the view is focused
            sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED)
        }
    }
}
