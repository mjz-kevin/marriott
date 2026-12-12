package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.CompoundButton
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setDrawableWithVisibility
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.mrt.R
import com.marriott.mrt.databinding.PlatformLayoutMListSwitchView10Binding

/**
 * This is a CustomViewGroup which contains an image icon, heading, body and a control switch
 *
 * <com.marriott.mrt.v10.ui.common.views.MListSwitchView
 *  android:layout_width="match_parent"
 *  android:layout_height="wrap_content"
 *  app:imageIcon="@drawable/ic_body_lotion"
 *  app:headingText="Make a Green Choice"
 *  app:bodyText="Making a green choice is our commitment to the environment. Stay in a room with bi-weekly laundry instead of daily and a few other items."
 *  app:controlSwitchChecked="true"
 *  app:horizontalDividerVisible="false" />
 *
 *
 * https://marriott.invisionapp.com/d/main#/console/18791497/395095620/preview
 */
class MListSwitchView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
        ConstraintLayout(context, attrs) {

    private val binding: PlatformLayoutMListSwitchView10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_list_switch_view_10,
            this,
            true
    )

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        setupAttributes(attrs)
    }

    /**
     * Reading attribute values from layout xml
     */
    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MListSwitchView,
                    0,
                    0
            )
            try {
                // Extract custom attributes into member variables
                val headingText = typedArray.getString(R.styleable.MListSwitchView_headingText)
                val bodyText = typedArray.getString(R.styleable.MListSwitchView_bodyText)

                setHeadingText(headingText)
                setBodyText(bodyText)
                setImageIcon(
                        typedArray.getResourceId(
                                R.styleable.MListSwitchView_imageIcon,
                                Int.MIN_VALUE
                        )
                )
                setControlSwitchChecked(
                        typedArray.getBoolean(
                                R.styleable.MListSwitchView_controlSwitchChecked,
                                false
                        )
                )
                setContentDescriptionSwitch(
                        typedArray.getString(R.styleable.MListSwitchView_contentDescriptionSwitch)
                                ?: headingText ?: bodyText
                )
                setHorizontalDividerVisible(
                        typedArray.getBoolean(
                                R.styleable.MListSwitchView_horizontalDividerVisible,
                                true
                        )
                )

                // If a content description isn't specified, default to the populated view values
                if (contentDescription == null) {
                    contentDescription = "${headingText ?: ""} ${bodyText ?: ""}"
                }

            } finally {
                // TypedArray objects are shared and must be recycled.
                typedArray.recycle()
            }
        }
    }

    fun setHeadingText(headingText: String?) {
        binding.mListSwitchViewHeadingTextView.setTextWithVisibility(headingText)
        setControlSwitchPositionCenterAlignedWithBodyText()
    }

    fun setBodyText(bodyText: String?) {
        binding.mListSwitchViewBodyTextView.setTextWithVisibility(bodyText)
    }

    fun setImageIcon(@DrawableRes drawableResId: Int) {
        binding.mListSwitchViewIconImageView.setDrawableWithVisibility(drawableResId)
    }

    fun setControlSwitchChecked(checked: Boolean) {
        binding.mListSwitchViewBodySwitchMaterial.isChecked = checked
    }

    fun setContentDescriptionSwitch(contentDescriptionSwitch: String?) {
        binding.mListSwitchViewBodySwitchMaterial.contentDescription = contentDescriptionSwitch
    }

    private fun setHorizontalDividerVisible(isVisible: Boolean) {
        binding.mListSwitchViewDividerView.visibility = if (isVisible) VISIBLE else GONE
    }

    /**
     *If the heading text is not visible, then the control switch should be center aligned with
     * body text.
     */
    private fun setControlSwitchPositionCenterAlignedWithBodyText() {
        val constraintSet = ConstraintSet()
        constraintSet.clone(binding.mListSwitchViewParentConstraintLayout)

        if (!binding.mListSwitchViewHeadingTextView.isVisible) {
            constraintSet.connect(
                    R.id.m_list_switch_view_body_switch_material,
                    ConstraintSet.TOP,
                    R.id.m_list_switch_view_body_text_view,
                    ConstraintSet.TOP
            )
            constraintSet.connect(
                    R.id.m_list_switch_view_body_switch_material,
                    ConstraintSet.BOTTOM,
                    R.id.m_list_switch_view_body_text_view,
                    ConstraintSet.BOTTOM
            )
        } else {
            /**
             *  Need else branch to reverse alignment of switch to heading's center when heading data is passed by data binding.
             */
            constraintSet.connect(
                    R.id.m_list_switch_view_body_switch_material,
                    ConstraintSet.TOP,
                    R.id.m_list_switch_view_heading_text_view,
                    ConstraintSet.TOP
            )
            constraintSet.connect(
                    R.id.m_list_switch_view_body_switch_material,
                    ConstraintSet.BOTTOM,
                    R.id.m_list_switch_view_heading_text_view,
                    ConstraintSet.BOTTOM
            )
        }
        constraintSet.applyTo(binding.mListSwitchViewParentConstraintLayout)
    }

    fun setMListSwitchViewOnCheckedChangeListener(
            onCheckedChangeListener: CompoundButton.OnCheckedChangeListener
    ) {
        binding.mListSwitchViewBodySwitchMaterial.setOnCheckedChangeListener(onCheckedChangeListener)
    }
}
