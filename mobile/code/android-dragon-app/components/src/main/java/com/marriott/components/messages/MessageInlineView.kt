package com.marriott.components.messages

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.updateLayoutParams
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.marriott.components.R
import com.marriott.components.databinding.MessageInlineLayout10Binding
import com.marriott.components.view_extensions.setInlineIconAtTextEnd
import com.marriott.components.view_extensions.setMarginTop
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.components.view_extensions.setVisibility
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull

class MessageInlineView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : MaterialCardView(context, attrs, defStyleAttr) {

    companion object {
        const val BUTTON_PADDING = 4
        const val BUTTON_TOP_PADDING = 8
    }

    private val binding: MessageInlineLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.message_inline_layout_10,
            this,
            true
    )

    var messageButton: MaterialButton? = null
        private set

    init {
        setupAttributes(attrs)
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MessageInlineView,
                    0,
                    0
            )

            setupHeader(typedArray)
            setupBody(typedArray)
            setupButton(typedArray)
            setMessageCloseButtonColor(typedArray)
        }
    }

    /**
     * Builds and styles the header.
     */
    private fun setupHeader(styleArray: TypedArray) {
        setMessageIcon(
                styleArray.getResourceId(R.styleable.MessageInlineView_message_icon, -1)
        )

        setMessageIconColor(
                styleArray.getResourceId(R.styleable.MessageInlineView_message_icon_color, -1)
        )
        setHeaderStyle(
                styleArray.getResourceId(R.styleable.MessageInlineView_message_header_style, -1)
        )

        setHeaderColor(
                styleArray.getResourceId(R.styleable.MessageInlineView_message_header_color, -1)
        )

        setHeaderText(styleArray.getString(R.styleable.MessageInlineView_message_header))
    }

    /**
     * Builds and styles the message body.
     */
    private fun setupBody(styleArray: TypedArray) {
        setBodyStyle(
                styleArray.getResourceId(R.styleable.MessageInlineView_message_body_style, -1)
        )

        styleArray.getString(R.styleable.MessageInlineView_message_body)?.let {
            setBodyTextView(
                    it,
                    styleArray.getResourceId(R.styleable.MessageInlineView_message_body_icon, -1),
                    styleArray.getResourceId(
                            R.styleable.MessageInlineView_message_body_icon_color,
                        -1
                    )
            )
        }

        setBodyColor(
                styleArray.getResourceId(R.styleable.MessageInlineView_message_body_color, -1)
        )
    }

    /**
     * Builds the button for the message. Will only happen if the xml provides a style.
     *
     * Setup and add the button to the UI. This is styled via the App Theme by providing an item
     * in your theme for message_button_style. This should be whatever App Theme is in your
     * AndroidManifest.
     *
     * NOTE: The [messageButton] is added programmatically to facilitate dynamic styling via the attributes. You cannot change button style
     * once created via the xml thus styles assigned to attributes were not shown on the view.
     */
    private fun setupButton(styleArray: TypedArray) {
        messageButton = MaterialButton(
                context,
                null,
                R.attr.message_button_style
        )

        messageButton?.let { _messageButton ->
            _messageButton.id = View.generateViewId()
            //add view to layout
            binding.messageConstraintLayout.addView(messageButton, 0)
            // override style padding to match design spec
            // https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/ckqn0nn57a90j01xe2fcff1n3/play
            val padding = (BUTTON_PADDING * context.resources.displayMetrics.density).toInt()
            val topPadding = (BUTTON_TOP_PADDING * context.resources.displayMetrics.density).toInt()
            _messageButton.setPadding(0, topPadding, padding, 0)

            //set up constraints
            val set = ConstraintSet().apply {
                clone(binding.messageConstraintLayout)
                connect(
                        _messageButton.id,
                        ConstraintSet.TOP,
                        binding.messageInlineBodyTextView.id,
                        ConstraintSet.BOTTOM,
                        context.resources.getDimensionPixelOffset(
                                R.dimen.message_inline_button_margin
                        )
                )

                connect(
                        _messageButton.id,
                        ConstraintSet.START,
                        binding.messageInlineBodyTextView.id,
                        ConstraintSet.START,
                        0
                )
            }

            //update constraints
            set.applyTo(binding.messageConstraintLayout)
        }

        setButtonText(
                styleArray.getString(R.styleable.MessageInlineView_message_button_text),
                styleArray.getResourceId(R.styleable.MessageInlineView_message_button_icon, -1),
                styleArray.getResourceId(
                        R.styleable.MessageInlineView_message_button_icon_color,
                        -1
                )
        )
    }

    /**
     * Sets the close button tint
     */
    private fun setMessageCloseButtonColor(styleArray: TypedArray) {
        val closeButtonColorRes = styleArray.getResourceId(
                R.styleable.MessageInlineView_message_close_button_color,
                -1
        )

        closeButtonColorRes.zeroOrNegativeToNull()?.let {
            binding.messageInlineCloseImageView.setTintColorIfValid(it)
        }
    }

    /**
     * Set the message icon, if the resource id is -1 it will not be set.
     *
     * @param imageRes - icon for the message.
     */
    fun setMessageIcon(@DrawableRes imageRes: Int) {
        if (imageRes == -1) {
            return
        }
        binding.messageInlineImageView.setImageResource(imageRes)
    }

    /**
     * Sets the message icon color if it's a valid color resource
     * @param colorRes - the color resource to set. If -1 it will be ignored.
     */
    fun setMessageIconColor(@ColorRes colorRes: Int?) {
        colorRes?.zeroOrNegativeToNull()?.let {
            binding.messageInlineImageView.setTintColorIfValid(it)
        }
    }

    /**
     * Set the header text style, if the resource id is -1 it will not be set.
     *
     * @param resourceId - style for the header text.
     */
    fun setHeaderStyle(@StyleRes resourceId: Int) {
        if (resourceId == -1) {
            return
        }
        TextViewCompat.setTextAppearance(binding.messageInlineHeaderTextView, resourceId)
    }

    /**
     * Set the header text color.
     *
     * @param colorRes - color resource for the text color.
     */
    fun setHeaderColor(@ColorRes colorRes: Int?) {
        colorRes?.zeroOrNegativeToNull()?.let {
            binding.messageInlineHeaderTextView.setTextColor(
                    ContextCompat.getColor(
                            context,
                            it
                    )
            )
        }
    }

    /**
     * Set the header text resource for the message. If header text id is -1, view will be hidden.
     *
     * @param headerText - header text to display to the user.
     */
    fun setHeaderText(@StringRes headerText: Int) {
        if (headerText == -1) {
            setHeaderText(null)
        } else {
            setHeaderText(context.getString(headerText))
        }
    }

    /**
     * Set the header text for the message. If header text is null or empty, view will be hidden.
     *
     * @param headerText - header text to display to the user.
     */
    fun setHeaderText(headerText: String?) {
        if (headerText.isNullOrEmpty()) {
            binding.messageInlineHeaderTextView.visibility = View.GONE
        } else {
            binding.messageInlineHeaderTextView.visibility = View.VISIBLE
        }
        binding.messageInlineHeaderTextView.text = headerText
    }

    /**
     * Set the body text style, if the resource id is -1 it will not be set.
     *
     * @param resourceId - style for the body text.
     */
    fun setBodyStyle(@StyleRes resourceId: Int) {
        if (resourceId == -1) {
            return
        }
        TextViewCompat.setTextAppearance(binding.messageInlineBodyTextView, resourceId)
    }

    /**
     * Set the body text color.
     *
     * @param colorRes - color resource for the text color.
     */
    fun setBodyColor(@ColorRes colorRes: Int?) {
        colorRes?.zeroOrNegativeToNull()?.let {
            binding.messageInlineBodyTextView.setTextColor(
                    ContextCompat.getColor(
                            context,
                            it
                    )
            )
        }
    }

    /**
     * Set the body text resource id for the message.
     *
     * @param bodyText - body text to display to the user.
     */
    fun setBodyText(@StringRes bodyText: Int) {
        if (bodyText == -1) {
            return
        }

        setBodyTextView(context.getString(bodyText))
    }

    /**
     * Set the visibility of body text.
     *
     * @param isVisible - Boolean value to display the body.
     */
    fun setBodyVisibility(isVisible: Boolean) {
        binding.messageInlineBodyTextView.setVisibility(isVisible)
    }

    /**
     * Set the button text for the message. If button text is null or empty, view will be hidden.
     *
     * @param buttonText - button text to display to the user.
     */
    fun setButtonText(
            buttonText: String?,
            iconResId: Int? = null,
            tintColorResId: Int? = null
    ) {
        if (buttonText.isNullOrEmpty()) {
            // add bottom constraint of body text if button is not visible
            binding.messageInlineBodyTextView.updateLayoutParams<ConstraintLayout.LayoutParams> {
                this.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
            }
            messageButton?.visibility = View.GONE
        } else {
            // remove bottom constraint of body text before making button visible
            binding.messageInlineBodyTextView.updateLayoutParams<ConstraintLayout.LayoutParams> {
                this.bottomToBottom = ConstraintLayout.LayoutParams.UNSET
            }
            messageButton?.visibility = View.VISIBLE
        }

        // set icon and icon tint at end of text if available
        messageButton?.setInlineIconAtTextEnd(
                buttonText,
                iconResId?.zeroOrNegativeToNull(),
                tintColorResId?.zeroOrNegativeToNull()
        )
    }

    /**
     * Sets the color of the message button text.
     */
    fun setButtonColor(@ColorRes colorRes: Int?) {
        colorRes?.zeroOrNegativeToNull()?.let {
            messageButton?.setTextColor(
                    ContextCompat.getColor(
                            context,
                            it
                    )
            )
        }
    }

    /**
     * Sets the Stroke Color for the card view.
     *
     * @param colorRes - the color resource to set. If -1 or null it will be ignored.
     */
    fun setStrokeColor(@ColorRes colorRes: Int?) {
        colorRes?.zeroOrNegativeToNull()?.let {
            this.strokeColor = ContextCompat.getColor(context, it)
        }
    }

    /**
     * Sets the Stroke Color for the card view.
     *
     * @param colorRes - the color resource to set. If -1 or null it will be ignored.
     * @param borderAlpha - the alpha value to set
     */
    fun setStrokeColor(@ColorRes colorRes: Int?, borderAlpha: Int) {
        colorRes?.zeroOrNegativeToNull()?.let {
            this.strokeColor = ColorUtils.setAlphaComponent(
                    ContextCompat.getColor(context, it),
                    borderAlpha
            )
        }
    }

    /**
     * Functional Interface Listener
     */
    fun setMessageButtonClickListener(clickCallback: () -> Unit) {
        messageButton?.setOnClickListener {
            clickCallback()
        }
    }

    /**
     * Sets the margin top for the message body text view.
     *
     * @param dimen - the dimen resource to set.
     */
    fun setMessageBodyMarginTop(@DimenRes dimen: Int) {
        binding.messageInlineBodyTextView.setMarginTop(dimen)
    }

    /**
     * Set the body text for the message. Optionally, specify an icon to display with the message.
     * The icon will appear in-line at the end of the message.
     *
     * @param bodyText body text to display to the user.
     * @param iconResId optional resource id of the drawable to display
     * @param iconColorResId optional color tint to apply to the icon
     */
    fun setBodyTextView(
            bodyText: String,
            iconResId: Int? = null,
            iconColorResId: Int? = null
    ) {
        binding.messageInlineBodyTextView.setInlineIconAtTextEnd(
                bodyText,
                iconResId?.zeroOrNegativeToNull(),
                iconColorResId?.zeroOrNegativeToNull()
        )
    }

    /**
     * Sets the close button's visibility
     * @param isVisible: true if the close button should be visible
     */
    fun setCloseButtonVisibility(isVisible: Boolean) {
        binding.messageInlineCloseImageView.setVisibility(isVisible)
    }

    /**
     * Sets close button on click listener
     */
    fun setCloseButtonClickListener(clickCallback: () -> Unit) {
        binding.messageInlineCloseImageView.setOnClickListener {
            clickCallback()
        }
    }

    /**
     * Sets the icon image view to wrap content
     * Was necessary for loyalty badges which are larger than the other icons
     */
    fun updateIconWrapContent() {
        binding.messageInlineImageView.updateLayoutParams {
            this.height = ViewGroup.LayoutParams.WRAP_CONTENT
            this.width = ViewGroup.LayoutParams.WRAP_CONTENT
        }
    }
}

@BindingAdapter(
        value = ["messageButtonText", "messageButtonIconResId", "messageButtonIconColorResId"],
        requireAll = false
)
fun MessageInlineView.setMessageButtonText(
        buttonText: String?,
        iconResId: Int?,
        tintColorResId: Int?
) {
    setButtonText(buttonText, iconResId, tintColorResId)
}

/**
 * Pass in a View.OnClickListener
 *
 * @param listener - View.OnClickListener
 */
@BindingAdapter("messageButtonClick")
fun MessageInlineView.setButtonClickListener(listener: View.OnClickListener) {
    setMessageButtonClickListener {
        listener.onClick(this)
    }
}

/**
 * Set body message checks shows view if string is non null or Empty. Will eventually
 * change to check for null only and remove [setBodyMessage] after 10.0 release.
 *
 * @param messageWithVisibility body text
 * @param messageIconResId icon to show at end of message
 * @param messageIconColorResId color of icon
 */
@BindingAdapter(
        value = ["messageWithVisibility", "messageIconResId", "messageIconColorResId"],
        requireAll = false
)
fun MessageInlineView.setBodyMessageWithVisibility(
        messageWithVisibility: String?,
        messageIconResId: Int?,
        messageIconColorResId: Int?
) {
    if (messageWithVisibility.isNullOrEmpty()) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        setBodyTextView(messageWithVisibility, messageIconResId, messageIconColorResId)
    }
}

/**
 * This binding adapter sets the body message for non-null strings.
 * Empty strings will show up in a message which, although it is likely unwanted,
 * will better surface any missing translations that should display in the message view.
 *
 * @param message body text
 * @param messageIconResId icon to show at end of message
 * @param messageIconColorResId color of icon
 */
@BindingAdapter(
        value = ["message", "messageIconResId", "messageIconColorResId"],
        requireAll = false
)
fun MessageInlineView.setBodyMessage(
        message: String?,
        messageIconResId: Int?,
        messageIconColorResId: Int?
) {
    message?.let {
        visibility = View.VISIBLE
        setBodyTextView(it, messageIconResId, messageIconColorResId)
    } ?: run {
        visibility = View.GONE
    }
}

@BindingAdapter("headerMessageWithVisibility")
fun MessageInlineView.setHeaderMessageWithVisibility(body: String?) {
    if (body.isNullOrEmpty()) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        setHeaderText(body)
    }
}

@BindingAdapter("messageColorResId")
fun MessageInlineView.setMessageColorRes(messageColorResId: Int?) {
    setHeaderColor(messageColorResId)
    setBodyColor(messageColorResId)
    setButtonColor(messageColorResId)
}

@BindingAdapter(
        value = ["strokeColorResId", "borderAlpha"],
        requireAll = false
)
fun MessageInlineView.setStrokeColorRes(strokeColorResId: Int?, borderAlpha: Int?) {
    borderAlpha?.let {
        setStrokeColor(strokeColorResId, borderAlpha)
    } ?: setStrokeColor(strokeColorResId)
}

@BindingAdapter("messageBodyMarginTop")
fun MessageInlineView.setBodyMarginTop(dimen: Float?) {
    dimen?.let {
        setMessageBodyMarginTop(it.toInt())
    }
}

/**
 * Used to set the on click listener for the close button
 */
@BindingAdapter("closeButtonClick")
fun MessageInlineView.setCloseClickListener(listener: View.OnClickListener) {
    setCloseButtonClickListener {
        listener.onClick(this)
    }
}

/**
 * Used to set the visibility of the close button to visible or gone
 */
@BindingAdapter("isMessageCloseButtonVisible")
fun MessageInlineView.setupCloseButtonVisibility(isVisible: Boolean) {
    setCloseButtonVisibility(isVisible)
}
