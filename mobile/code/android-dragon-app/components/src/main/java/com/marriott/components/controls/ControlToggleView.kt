package com.marriott.components.controls

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.marriott.components.R
import com.marriott.components.databinding.ControlToggle10Binding

/**
 * The UI component `M-Control-Toggle` is a toggle switch that can be used control a binary state.
 *
 * Design spec can be found [here](https://www.figma.com/design/p3Us55qMaAOyw6aLHsflmh/Check-In-Redesign?node-id=2065-24758&t=udgKiYqtMw8aqfqA-0)
 *
 * Below is an example of how [ControlToggleView] can be used in an XML layout file.
 * ```xml
 * <com.marriott.components.controls.ControlToggleView
 *      android:layout_width="match_parent"
 *      android:layout_height="wrap_content"
 *      style="@style/ControlToggleView"
 *      app:control_toggle_left_label="Disabled"
 *      app:control_toggle_right_label="Enabled"
 *      app:isControlToggleChecked="@{activity.controlToggleSwitchState}"
 *      app:controlToggleClicked="@{(clicked) -> activity.toggleControlToggleSwitchState(clicked)}"
 *      />
 * ```
 * The following fields are required for [ControlToggleView] to work properly:
 * 1. Set the style
 *      * `@style/ControlToggleView`
 * 2. Set the labels
 *      * `control_toggle_left_label` - String
 *      * `control_toggle_right_label` - String
 * 3. Bind the current state of the toggle
 *      * `isControlToggleChecked` - Boolean
 *           * `true` - right label highlighted
 *           * `false` - left label highlighted
 * 4. Listen to user interaction
 *      * `controlToggleClicked` - [ControlToggleView.OnLabelClickListener]
 *           * callback will return `true` for right and `false` for left
 */
class ControlToggleView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0,
) : ConstraintLayout(context, attrs, defStyleAttr) {
    val binding: ControlToggle10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.control_toggle_10,
            this,
            true,
    )

    init {
        setupAttributes(attrs)
    }

    private fun setupAttributes(
            attrs: AttributeSet?
    ) = attrs?.let {
        val typedArray = context.theme.obtainStyledAttributes(
                it,
                R.styleable.ControlToggleView,
                0,
                0,
        )
        setButtonBg(typedArray.getResourceId(R.styleable.ControlToggleView_control_toggle_button_bg, -1))
        setButtonLabelStyle(typedArray.getResourceId(R.styleable.ControlToggleView_control_toggle_label_style, -1))
        setButtonLabelColor(typedArray.getResourceId(R.styleable.ControlToggleView_control_toggle_label_text_color, -1))
        setButtonLabels(
                leftLabel = typedArray.getString(R.styleable.ControlToggleView_control_toggle_left_label),
                rightLabel = typedArray.getString(R.styleable.ControlToggleView_control_toggle_right_label),
        )
        setGroupBg(typedArray.getResourceId(R.styleable.ControlToggleView_control_toggle_group_bg, -1))
    }

    fun setToggleViewEnabled(enabled: Boolean) {
        binding.controlToggleRadioGroup.isEnabled = enabled
        binding.controlToggleLeftButton.isEnabled = enabled
        binding.controlToggleRightButton.isEnabled = enabled
    }

    private fun setButtonLabels(
            leftLabel: String?,
            rightLabel: String?,
    ) {
        leftLabel?.let {
            binding.controlToggleLeftButton.text = leftLabel
        }

        rightLabel?.let {
            binding.controlToggleRightButton.text = rightLabel
        }
    }

    private fun setGroupBg(resId: Int) {
        if (resId == -1) return

        binding.controlToggleRadioGroup.setBackgroundResource(resId)
    }

    private fun setButtonBg(resId: Int) {
        if (resId == -1) return
        binding.controlToggleLeftButton.setBackgroundResource(resId)
        binding.controlToggleRightButton.setBackgroundResource(resId)
    }

    private fun setButtonLabelColor(resId: Int) {
        if (resId == -1) return
        val stateList = context.getColorStateList(resId)
        binding.controlToggleLeftButton.setTextColor(stateList)
        binding.controlToggleRightButton.setTextColor(stateList)
    }

    private fun setButtonLabelStyle(resId: Int) {
        if (resId == -1) return
        TextViewCompat.setTextAppearance(binding.controlToggleLeftButton, resId)
        TextViewCompat.setTextAppearance(binding.controlToggleRightButton, resId)
    }

    fun setChecked(checked: Boolean) {
        binding.controlToggleLeftButton.isChecked = !checked
        binding.controlToggleRightButton.isChecked = checked
    }

    fun setLabelsClickListener(callback: (Boolean) -> Unit) {
        binding.controlToggleLeftButton.setOnClickListener {
            callback(false)
        }
        binding.controlToggleRightButton.setOnClickListener {
            callback(true)
        }
    }

    interface OnLabelClickListener {
        fun onClick(checked: Boolean)
    }
}

@BindingAdapter("isControlToggleChecked")
fun ControlToggleView.setCheckedForControlToggleView(isChecked: Boolean) {
    setChecked(isChecked)
}

@BindingAdapter("controlToggleClicked")
fun ControlToggleView.setControlToggleClickListener(callback: ControlToggleView.OnLabelClickListener) {
    setLabelsClickListener(callback = {
        callback.onClick(it)
    })
}

@BindingAdapter(value = ["toggleEnabled"])
fun ControlToggleView.setToggleEnabled(enabled: Boolean) {
    setToggleViewEnabled(enabled)
}
