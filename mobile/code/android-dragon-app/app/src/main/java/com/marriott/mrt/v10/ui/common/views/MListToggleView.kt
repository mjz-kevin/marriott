package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.annotation.ColorRes
import androidx.annotation.StyleRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.mrt.R
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.databinding.PlatformLayoutMListToggleView10Binding

/**
 * This is a CustomViewGroup which contains two header text and a toggle button
 *
 * <com.marriott.mrt.v10.ui.common.views.MListToggleView
 * style="@style/MListToggle.Type1"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * android:layout_margin="@dimen/space_small"
 * app:headerOneText="Room"
 * app:headerTwoText="Rainbow 1111" />
 *
 *
 * https://marriott.invisionapp.com/d/main#/console/18791497/433435310/preview
 */
class MListToggleView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
        ConstraintLayout(context, attrs) {

    private val binding: PlatformLayoutMListToggleView10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_list_toggle_view_10,
            this,
            true
    )

    private var onToggleClickListener: OnToggleClickListener? = null

    private var isNumberTextObscured: Boolean = true
    private var headerTwoText: String = ""
    private var contentDescriptionHidden: String = ""
    private var contentDescriptionToggleToHide: String = ""
    private var contentDescriptionToggleToShow: String = ""

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        setupAttributes(attrs)
        setMToggleButtonOnClickListener()
    }

    /**
     * Reading attribute values from layout xml
     */
    private fun setupAttributes(attrs: AttributeSet?) {
        if (attrs != null) {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MListToggleView,
                    0,
                    0
            )
            try {
                // Extract custom attributes into member variables
                setHeaderOneText(typedArray.getString(R.styleable.MListToggleView_headerOneText))
                setHeaderTwoText(typedArray.getString(R.styleable.MListToggleView_headerTwoText))
                setIsTextHidden(typedArray.getBoolean(R.styleable.MListToggleView_isTextHidden, false))
                setImageIconTintColor(
                        typedArray.getResourceId(
                                R.styleable.MListToggleView_imageIconTintColor,
                                Int.MIN_VALUE
                        )
                )
                setHeaderTextStyle(
                        typedArray.getResourceId(
                                R.styleable.MListToggleView_headerTextStyle,
                                Int.MIN_VALUE
                        )
                )
                contentDescriptionHidden =
                        typedArray.getString(R.styleable.MListToggleView_contentDescriptionHidden)
                                ?: context.getString(
                                        R.string.TRIPS_STAY_ROOM_NUMBER_HIDDEN_ACCESSIBILITY_TEXT
                                )
                contentDescriptionToggleToHide =
                        typedArray.getString(R.styleable.MListToggleView_contentDescriptionToggleToHide)
                                ?: context.getString(
                                        R.string.TRIPS_STAY_ROOM_NUMBER_HIDE_BUTTON_ACCESSIBILITY_TEXT
                                )
                contentDescriptionToggleToShow =
                        typedArray.getString(R.styleable.MListToggleView_contentDescriptionToggleToShow)
                                ?: context.getString(
                                        R.string.TRIPS_STAY_ROOM_NUMBER_SHOW_BUTTON_ACCESSIBILITY_TEXT
                                )

                updateContentDescription()
            } finally {
                // TypedArray objects are shared and must be recycled.
                typedArray.recycle()
            }
        }
    }

    private fun setHeaderTextStyle(@StyleRes resourceId: Int) {
        binding.mListToggleViewHeaderOneTextView.setTextStyleIfValid(resourceId)
        binding.mListToggleViewHeaderTwoTextView.setTextStyleIfValid(resourceId)
    }

    /*
    Callbacks to handle clicks of the view
     */
    interface OnToggleClickListener {
        fun onToggleClick(isHidden: Boolean)
    }

    fun setOnToggleChangedListener(toggleClickListener: OnToggleClickListener) {
        onToggleClickListener = toggleClickListener
    }

    fun setHeaderOneText(text: String?) {
        if (!text.isNullOrEmpty()) {
            binding.mListToggleViewHeaderOneTextView.text = text
        }
    }

    fun setHeaderTwoText(text: String?) {
        if (!text.isNullOrEmpty()) {
            headerTwoText = text
            isNumberTextObscured = true
            binding.mListToggleViewHeaderTwoTextView.text = formatHeaderTwoText()
            binding.mListToggleViewIconImageView.isSelected = isNumberTextObscured
        }
    }

    fun setIsTextHidden(isHidden: Boolean) {
        isNumberTextObscured = isHidden
        setToggleStatus()
    }

    private fun setToggleStatus() {
        binding.mListToggleViewHeaderTwoTextView.text = formatHeaderTwoText()
        binding.mListToggleViewIconImageView.isSelected = isNumberTextObscured
    }

    private fun setMToggleButtonOnClickListener() {
        binding.mListToggleViewIconImageView.setOnClickListener {
            setIsTextHidden(!isNumberTextObscured)

            onToggleClickListener?.onToggleClick(isNumberTextObscured)

            // trigger TalkBack to read the new state
            if (isNumberTextObscured) {
                announceForAccessibility(contentDescriptionHidden)
            } else {
                announceForAccessibility(headerTwoText)
            }
            updateContentDescription()
        }
    }

    private fun formatHeaderTwoText(): String {
        return if (isNumberTextObscured) {
            StringConstants.BULLET_WITHOUT_SPACE.repeat(
                    headerTwoText.length
            )
        } else {
            headerTwoText
        }
    }

    private fun updateContentDescription() {
        contentDescription = "${binding.mListToggleViewHeaderOneTextView.text} : ${binding.mListToggleViewHeaderTwoTextView.text}"
        if (isNumberTextObscured) {
            binding.mListToggleViewIconImageView.contentDescription = contentDescriptionToggleToShow
        } else {
            binding.mListToggleViewIconImageView.contentDescription = contentDescriptionToggleToHide
        }
    }

    private fun setImageIconTintColor(@ColorRes colorRes: Int) {
        binding.mListToggleViewIconImageView.setTintColorIfValid(colorRes)
    }
}
