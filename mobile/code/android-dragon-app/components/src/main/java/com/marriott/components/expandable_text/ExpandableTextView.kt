package com.marriott.components.expandable_text

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.marriott.components.R
import com.marriott.components.databinding.ExpandableTextViewLayout10Binding
import com.marriott.components.view_extensions.setViewRole
import com.marriott.components.view_extensions.underline

class ExpandableTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var isCollapsed: Boolean = true
    private var collapsedLineCount: Int = 3
    private var collapseText: String? = null
    private var expandText: String? = null

    private val binding: ExpandableTextViewLayout10Binding = DataBindingUtil.inflate(
        LayoutInflater.from(context),
        R.layout.expandable_text_view_layout_10,
        this,
        true
    )

    init {
        setupAttributes(attrs)
        binding.expandableTextActionRootView.setOnClickListener {
            toggleCollapsedState(!isCollapsed)
        }
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                attrs,
                R.styleable.ExpandableTextView,
                0,
                0
            )

            setBodyStyle(
                typedArray.getResourceId(
                    R.styleable.ExpandableTextView_body_style,
                    -1
                )
            )

            setActionStyle(
                typedArray.getResourceId(
                    R.styleable.ExpandableTextView_action_style,
                    -1
                )
            )

            setActionUnderline(
                    typedArray.getBoolean(
                            R.styleable.ExpandableTextView_action_underline,
                            false
                    )
            )

            setActionDrawable(
                typedArray.getResourceId(
                    R.styleable.ExpandableTextView_action_drawable,
                    -1
                )
            )

            setCollapsedLineCount(
                typedArray.getInteger(
                    R.styleable.ExpandableTextView_collapsed_line_count,
                    collapsedLineCount
                )
            )

            setActionColor(
                typedArray.getResourceId(
                    R.styleable.ExpandableTextView_action_color,
                    -1
                )
            )

            setBodyText(typedArray.getString(R.styleable.ExpandableTextView_body_text) ?: "")

            setExpandText(typedArray.getString(R.styleable.ExpandableTextView_expand_text) ?: "")

            setCollapsedText(
                typedArray.getString(R.styleable.ExpandableTextView_collapse_text) ?: ""
            )
        }
    }

    /**
     * Expand the view.
     */
    fun expand() {
        toggleCollapsedState(false)
    }

    /**
     * Collapse the view
     */
    fun collapse() {
        toggleCollapsedState(true)
    }

    private fun toggleCollapsedState(shouldCollapse: Boolean) {
        if (shouldCollapse == isCollapsed) {
            return
        }

        if (shouldCollapse) {
            binding.expandableTextBodyTextView.maxLines = collapsedLineCount
            binding.expandableTextActionTextView.text = expandText
            binding.expandableTextActionImageView.rotation = 0f
        } else {
            binding.expandableTextBodyTextView.maxLines = Int.MAX_VALUE
            binding.expandableTextActionTextView.text = collapseText
            binding.expandableTextActionImageView.rotation = 180f
        }

        isCollapsed = shouldCollapse
    }

    /**
     * How many lines of text to display when collapsed
     *
     * @param lineCount - lines of text to display when collapsed. Defaults to 3.
     */
    fun setCollapsedLineCount(lineCount: Int) {
        collapsedLineCount = lineCount

        if (isCollapsed) {
            binding.expandableTextBodyTextView.maxLines = collapsedLineCount
        }
    }

    /**
     * The action button to display when the item is collapsed. The prompt to expand.
     *
     * @param actionText - label to display to prompt user to expand
     */
    fun setExpandText(actionText: String) {
        expandText = actionText

        if (isCollapsed) {
            binding.expandableTextActionTextView.text = actionText
        }
    }

    /**
     * The action button to display when the item is expanded. The prompt to collapse.
     *
     * @param actionText - label to display to prompt user to collapse
     */
    fun setCollapsedText(actionText: String) {
        collapseText = actionText

        if (!isCollapsed) {
            binding.expandableTextActionTextView.text = actionText
        }
    }

    /**
     * Set the body text
     *
     * @param bodyText - String of the body text
     */
    fun setBodyText(bodyText: String) {
        binding.expandableTextBodyTextView.text = bodyText
    }

    /**
     * Set the body text
     *
     * @param bodyText - string resource for body text
     */
    fun setBodyText(@StringRes bodyText: Int) {
        binding.expandableTextBodyTextView.text = context.getString(bodyText)
    }

    /**
     * Set the style of the body text
     * @param resourceId - id of the style
     */
    fun setBodyStyle(@StyleRes resourceId: Int) {
        if (resourceId != -1) {
            TextViewCompat.setTextAppearance(binding.expandableTextBodyTextView, resourceId)
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                binding.expandableTextBodyTextView,
                TextViewCompat.AUTO_SIZE_TEXT_TYPE_NONE
            )
        }
    }

    /**
     * Set the style of the expand/collapse action button
     * @param resourceId - id of the style
     */
    fun setActionStyle(@StyleRes resourceId: Int) {
        if (resourceId != -1) {
            TextViewCompat.setTextAppearance(binding.expandableTextActionTextView, resourceId)
        }
    }

    /**
     * Set an underline style for the expand/collapse action button
     * @param underlined - whether the text should be underlined
     */
    fun setActionUnderline(underlined: Boolean) {
        binding.expandableTextActionTextView.underline(underlined)
    }

    /**
     * Set the color of the action text (if not supplied in the style).
     * This also applies it to the imageview.
     *
     * @param colorRes - color resource to tint the image and text with.
     */
    fun setActionColor(@ColorRes colorRes: Int) {
        if (colorRes != -1) {
            binding.expandableTextActionTextView.setTextColor(
                ContextCompat.getColor(
                    context,
                    colorRes
                )
            )
            binding.expandableTextActionImageView.setColorFilter(
                ContextCompat.getColor(
                    context,
                    colorRes
                )
            )
        }
    }

    /**
     * Set the drawable that displays the the end of the action text
     * @param imageRes - image resource to display.
     */
    fun setActionDrawable(@DrawableRes imageRes: Int) {
        if (imageRes != -1) {
            binding.expandableTextActionImageView.setImageResource(imageRes)
        }
    }

    /**
     * Set the view role for the action text
     * @param viewRole - view role for ada.
     */
    fun setActionViewRole(viewRole: String?) {
        binding.expandableTextActionTextView.setViewRole(viewRole)
    }
}

@BindingAdapter("body_text")
fun ExpandableTextView.bindBodyText(body: String?) {
    body?.let {
        setBodyText(it)
    }
}

@BindingAdapter("body_text")
fun ExpandableTextView.bindBodyText(@StringRes body: Int?) {
    body?.let {
        setBodyText(it)
    }
}

@BindingAdapter("action_view_role")
fun ExpandableTextView.actionViewRole(role: String?) {
    setActionViewRole(role)
}
