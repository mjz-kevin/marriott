package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StyleRes
import androidx.databinding.DataBindingUtil
import com.google.android.material.card.MaterialCardView
import com.marriott.components.view_extensions.setCardBackgroundColorRes
import com.marriott.components.view_extensions.setDrawableWithVisibility
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.components.view_extensions.setViewRole
import com.marriott.mrt.R
import com.marriott.mrt.databinding.PlatformLayoutMTextInputButtonBinding

/**
 * This is a custom [MaterialCardView] that displays selected text as a clickable button. If no
 * selection text has been provided, this button can display a hint in its place. Additionally,
 * this button can show a label to provide additional information.
 *
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/clpa4buq70ak601929yee7xgp/play
 */
class MTextInputButton @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : MaterialCardView(context, attrs, defStyleAttr) {

    private val binding: PlatformLayoutMTextInputButtonBinding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_text_input_button,
            this,
            true
    )

    private var defaultContentDescription: String? = null
    private var showLabel: Boolean = true

    init {
        setViewRole(R.string.BUTTON_ADA)
        setupAttributes(attrs)
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        if (attrs != null) {
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MTextInputButton,
                    0,
                    0
            )

            try {
                if (isInEditMode) {
                    // showing editor preview
                    setSelectionText(typedArray.getString(R.styleable.MTextInputButton_android_text))
                } else {
                    defaultContentDescription = contentDescription?.toString()
                    setIcon(typedArray.getResourceId(R.styleable.MTextInputButton_buttonIcon, Int.MIN_VALUE))
                    setIconTint(typedArray.getResourceId(R.styleable.MTextInputButton_buttonIconTint, Int.MIN_VALUE))
                    setHintText(typedArray.getString(R.styleable.MTextInputButton_hintText))
                    setHintTextStyle(
                            typedArray.getResourceId(R.styleable.MTextInputButton_hintTextStyle, Int.MIN_VALUE)
                    )
                    setSelectionText(typedArray.getString(R.styleable.MTextInputButton_selectionText))
                    setSelectionTextStyle(
                            typedArray.getResourceId(R.styleable.MTextInputButton_selectionTextStyle, Int.MIN_VALUE)
                    )
                    setLabelText(typedArray.getString(R.styleable.MTextInputButton_labelText))
                    setLabelTextStyle(
                            typedArray.getResourceId(R.styleable.MTextInputButton_labelTextStyle, Int.MIN_VALUE)
                    )
                    setLabelColor(typedArray.getResourceId(R.styleable.MTextInputButton_labelColor, Int.MIN_VALUE))
                    showLabel = typedArray.getBoolean(R.styleable.MTextInputButton_showLabel, true)
                    showLabel(showLabel)
                    setIsLoading(typedArray.getBoolean(R.styleable.MTextInputButton_isLoading, false))
                }
            } finally {
                typedArray.recycle()
            }
        }
    }

    /**
     * Set the icon that should be shown at the start of the button.
     */
    fun setIcon(@DrawableRes iconRes: Int) {
        binding.iconImageView.setDrawableWithVisibility(iconRes)
    }

    /**
     * Set the tint color for the button's icon.
     */
    fun setIconTint(@ColorRes colorResId: Int) {
        binding.iconImageView.setTintColorIfValid(colorResId)
    }

    /**
     * Set the hint text that should be shown if no selection text has been provided.
     * If there's no selection text and no manually set content description, this hint text will by
     * default be part of the button's content description for ADA.
     */
    fun setHintText(hintText: String?) {
        binding.hintTextView.text = hintText
        updateTextVisibility()
        updateContentDescription()
    }

    /**
     * Set the text style to apply to the hint text.
     */
    fun setHintTextStyle(@StyleRes styleResId: Int) {
        binding.hintTextView.setTextStyleIfValid(styleResId)
    }

    /**
     * Set the selection text that should be shown in the body of the button.
     * If there's no manually set content description, this selection text will by default be part
     * of the button's content description for ADA.
     */
    fun setSelectionText(selectionText: String?) {
        binding.selectionTextView.text = selectionText
        updateTextVisibility()
        updateContentDescription()
    }

    /**
     * Set the text style to apply to the selection text.
     */
    fun setSelectionTextStyle(@StyleRes styleResId: Int) {
        binding.selectionTextView.setTextStyleIfValid(styleResId)
    }

    /**
     * Set the text to show in the button's label box.
     * If the label box is shown and there's no manually set content description, this label text
     * will by default be part of the button's content description for ADA.
     */
    fun setLabelText(labelText: String?) {
        binding.labelTextView.text = labelText
        updateLabelVisibility()
        updateContentDescription()
    }

    /**
     * Set the text style to apply to the label text.
     */
    fun setLabelTextStyle(@StyleRes styleResId: Int) {
        binding.labelTextView.setTextStyleIfValid(styleResId)
    }

    /**
     * Set the color to apply to the label card.
     */
    fun setLabelColor(@ColorRes colorResId: Int) {
        binding.labelView.setCardBackgroundColorRes(colorResId)
    }

    /**
     * Show or hide the button's label. The label will only appear if it has text to show as well.
     * If the label box is shown and there's no manually set content description, the label text
     * will by default be part of the button's content description for ADA.
     */
    fun showLabel(showLabel: Boolean) {
        this.showLabel = showLabel
        updateLabelVisibility()
        updateContentDescription()
    }

    /**
     * Show or hide the loading layout.
     */
    fun setIsLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.loadingLayout.visibility = View.VISIBLE
            binding.contentLayout.visibility = View.GONE
            isClickable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        } else {
            binding.loadingLayout.visibility = View.GONE
            binding.contentLayout.visibility = View.VISIBLE
            isClickable = true
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        }
    }

    /**
     * Updates the label box's visibility based on if label text is set and the [showLabel] flag.
     */
    private fun updateLabelVisibility() {
        if (showLabel && !binding.labelTextView.text.isNullOrEmpty()) {
            binding.labelView.visibility = View.VISIBLE
        } else {
            binding.labelView.visibility = View.GONE
        }
    }

    /**
     * Updates the selection and hint text visibility. If no selection text is provided, the hint
     * text will be shown.
     */
    private fun updateTextVisibility() {
        if (binding.selectionTextView.text.isNullOrEmpty()) {
            binding.hintTextView.visibility = View.VISIBLE
            binding.selectionTextView.visibility = View.GONE
        } else {
            binding.hintTextView.visibility = View.GONE
            binding.selectionTextView.visibility = View.VISIBLE
        }
    }

    /**
     * If no content description has been manually set, this will generate a content description for
     * this button using the selection text, hint text, and/or label text values.
     */
    private fun updateContentDescription() {
        // if a content description isn't specified, default to the populated view values
        if (defaultContentDescription.isNullOrEmpty()) {
            contentDescription =
                    "${
                        if (binding.hintTextView.visibility == View.VISIBLE) {
                            binding.hintTextView.text ?: ""
                        } else {
                            binding.selectionTextView.text ?: ""
                        }
                    } " + "${
                        if (binding.labelView.visibility == View.VISIBLE) {
                            binding.labelTextView.text ?: ""
                        } else {
                            ""
                        }
                    }"
        }
    }
}
