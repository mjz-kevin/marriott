package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.ColorRes
import androidx.annotation.StyleRes
import androidx.databinding.DataBindingUtil
import com.google.android.material.card.MaterialCardView
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.components.view_extensions.setViewRole
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LayoutMSearchInputButtonBinding

/**
 * This is a custom [MaterialCardView] that displayed search text as a clickable button. This can
 * location text and options text depending on the search criteria. This view also support
 * a back button in addition to the primary button itself.
 *
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/clpa8a8gg03km016j8xeo6yft/play
 */
class MSearchInputButton @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : MaterialCardView(context, attrs, defStyleAttr) {

    private val binding: LayoutMSearchInputButtonBinding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.layout_m_search_input_button,
            this,
            true
    )
    private var defaultContentDescription: String? = null
    private var onBackClickListener: OnClickListener? = null

    init {
        setViewRole(R.string.BUTTON_ADA)
        setupAttributes(attrs)
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        if (attrs != null) {
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MSearchInputButton,
                    0,
                    0
            )

            try {
                defaultContentDescription = contentDescription?.toString()
                setLocationText(typedArray.getString(R.styleable.MSearchInputButton_locationText))
                setLocationTextStyle(
                        typedArray.getResourceId(R.styleable.MSearchInputButton_locationTextStyle, Int.MIN_VALUE)
                )
                setOptionsText(typedArray.getString(R.styleable.MSearchInputButton_optionsText))
                setOptionsTextStyle(
                        typedArray.getResourceId(R.styleable.MSearchInputButton_optionsTextStyle, Int.MIN_VALUE)
                )
                setIconTint(typedArray.getResourceId(R.styleable.MSearchInputButton_buttonIconTint, Int.MIN_VALUE))
                setIsLoading(typedArray.getBoolean(R.styleable.MSearchInputButton_isLoading, false))
                binding.backImageView.setOnClickListener { backImageView ->
                    onBackClickListener?.onClick(
                            backImageView
                    )
                }
            } finally {
                typedArray.recycle()
            }
        }
    }

    /**
     * Set the location text that should be shown as the primary button text.
     * If there's no manually set content description, this location text will by default be part of
     * the button's content description for ADA.
     */
    fun setLocationText(locationText: String?) {
        binding.locationTextView.text = locationText
        updateContentDescription()
    }

    /**
     * Set the text style to apply to the location text.
     */
    fun setLocationTextStyle(@StyleRes styleResId: Int) {
        binding.locationTextView.setTextStyleIfValid(styleResId)
    }

    /**
     * Set the options text that should be shown as the secondary button text.
     * If there's no manually set content description, this options text will by default be part of
     * the button's content description for ADA.
     */
    fun setOptionsText(optionsText: String?) {
        binding.optionsTextView.text = optionsText
        updateContentDescription()
    }

    /**
     * Set the text style to apply to the options text.
     */
    fun setOptionsTextStyle(@StyleRes styleResId: Int) {
        binding.optionsTextView.setTextStyleIfValid(styleResId)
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
     * Set the tint to apply to the button's icons.
     */
    fun setIconTint(@ColorRes colorResId: Int) {
        binding.backImageView.setTintColorIfValid(colorResId)
        binding.editImageView.setTintColorIfValid(colorResId)
    }

    /**
     * Set the listener to handle the button's back button presses.
     */
    fun setOnBackClickListener(onBackClickListener: OnClickListener?) {
        this.onBackClickListener = onBackClickListener
    }

    /**
     * If no content description has been manually set, this will generate a content description for
     * this button using the location text and options text values.
     */
    private fun updateContentDescription() {
        if (defaultContentDescription.isNullOrEmpty()) {
            contentDescription = "${binding.locationTextView.text} ${binding.optionsTextView.text}"
        }
    }
}
