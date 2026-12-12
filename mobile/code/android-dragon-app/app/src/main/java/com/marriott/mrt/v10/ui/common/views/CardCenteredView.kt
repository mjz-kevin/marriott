package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.StyleRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.marriott.mrt.R
import com.marriott.mrt.databinding.CardCenteredLayout10Binding

/**
 *  The UI component `O-Card-Centered` is a card-styled which is used for common ui for ex. Sonder Experience
 *
 * Design spec can be found [here](https://www.figma.com/design/wQUNIgA7DzRZjMqJDV3hkW/Sonder-Trips-Experience?node-id=148-58694&t=Qjxs5fTjIWxDUIib-0).
 *
 * Below is how [CardCenteredView] can be used in an XML layout file.
 * ```
 * com.marriott.components.card_centered.CardCenteredView
 *     style="@style/CardCentered.Informative"
 *     android:layout_width="match_parent"
 *     android:layout_height="wrap_content"
 *     android:layout_marginHorizontal="@dimen/space_xlarge"
 *     android:layout_marginVertical="@dimen/space_large"
 *     app:button_with_arrow="true"
 *     app:body="body text"
 *     app:button_text="Button text"
 *     app:header=" header text"
 *     app:messageButtonClick="@{() -> activity.onShowMessageClick(`Button Clicked`)}"
 *     />
 * ```
 * The following are required for [CardCenteredView] to work properly:
 * 1. Set `@style/CardCentered.Informative` to apply our standard card styles and defaults for this view.
 * 2. Set app:button_with_arrow true or false to get arrow button or primary.small button.
 *
 * Note: This component is incomplete for now we implemented Standard card type,
 *       but the other 3 types is still TODO
 */
class CardCenteredView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : MaterialCardView(context, attrs, defStyleAttr) {

    private var centerButton: MaterialButton? = null

    private val binding: CardCenteredLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.card_centered_layout_10,
            this,
            true
    )

    init {
        setupAttributes(attrs)
    }

    /**
     * Set the header text for the message. If header text is null or empty, view will be hidden.
     *
     * @param headerText - header text to display to the user.
     */
    fun setHeaderText(headerText: String?) {
        if (headerText.isNullOrEmpty()) {
            binding.cardCenteredHeaderTextView.visibility = View.GONE
        } else {
            binding.cardCenteredHeaderTextView.visibility = View.VISIBLE
        }
        binding.cardCenteredHeaderTextView.text = headerText
    }

    /**
     * Builds and styles the body.
     */
    private fun setupBody(styleArray: TypedArray) {
        setBodyStyle(
                styleArray.getResourceId(
                        R.styleable.CardCenteredView_cardCenteredSubtitleBodyStyle,
                        -1
                )
        )
        styleArray.getString(R.styleable.CardCenteredView_cardCenteredBody)?.let {
            setBodyTextView(it)
        }
    }

    /**
     * Set the body text for the card.
     *
     * @param bodyText body text to display to the user.
     */
    fun setBodyTextView(bodyText: String) {
        binding.cardCenteredBodyTextView.text = bodyText
    }

    /**
     * Set the button text for the card. If button text is null or empty, view will be hidden.
     *
     * @param buttonText - button text to display to the user.
     */
    fun setButtonText(buttonText: String?) {
        if (buttonText.isNullOrEmpty()) {
            centerButton?.visibility = View.GONE
        } else {
            centerButton?.visibility = View.VISIBLE
        }
        centerButton?.text = buttonText
    }

    /**
     * Functional Interface Listener
     */
    fun setMessageButtonClickListener(clickCallback: () -> Unit) {
        centerButton?.setOnClickListener {
            clickCallback()
        }
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.CardCenteredView,
                    0,
                    0
            )

            setupHeader(typedArray)
            setupBody(typedArray)
            setupButton(typedArray)
        }
    }

    /**
     * Builds and styles the button.
     */
    private fun setupButton(typedArray: TypedArray) {
        val isButtonPrimary =
                typedArray.getBoolean(R.styleable.CardCenteredView_isButtonPrimary, false)
        val buttonStyle = if (isButtonPrimary) {
            // Button style without arrow @style/Button.Primary.Small
            R.attr.cardCenteredButtonStylePrimarySmall
        } else {
            // Button style with forward arrow @style/Button.Text.Arrow
            R.attr.cardCenteredButtonStyleWithArrow
        }
        centerButton = MaterialButton(context, null, buttonStyle).apply {
            id = View.generateViewId()
            layoutParams = ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.WRAP_CONTENT,
                    ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
            compoundDrawablePadding =
                    context.resources.getDimensionPixelOffset(R.dimen.space_small)
        }

        centerButton?.let { button ->
            binding.cardCenteredConstraintLayout.addView(button, 0)

            val set = ConstraintSet().apply {
                clone(binding.cardCenteredConstraintLayout)
                connect(
                        button.id,
                        ConstraintSet.START,
                        ConstraintSet.PARENT_ID,
                        ConstraintSet.START
                )
                connect(
                        button.id,
                        ConstraintSet.END,
                        ConstraintSet.PARENT_ID,
                        ConstraintSet.END
                )
                connect(
                        button.id,
                        ConstraintSet.TOP,
                        binding.cardCenteredBodyTextView.id,
                        ConstraintSet.BOTTOM,
                        if (isButtonPrimary) {
                            context.resources.getDimensionPixelOffset(
                                    R.dimen.space_medium
                            )
                        } else {
                            context.resources.getDimensionPixelOffset(
                                    R.dimen.space_large
                            )
                        }
                )
            }

            //update constraints
            set.applyTo(binding.cardCenteredConstraintLayout)
        }
        setButtonText(
                typedArray.getString(R.styleable.CardCenteredView_cardCenteredButtonText)
        )
    }

    /**
     * Builds and styles the header.
     */
    private fun setupHeader(styleArray: TypedArray) {
        setHeaderStyle(
                styleArray.getResourceId(R.styleable.CardCenteredView_cardCenteredHeaderStyle, -1)
        )
        setHeaderText(styleArray.getString(R.styleable.CardCenteredView_cardCenteredHeader))
    }

    /**
     * Set the header text style, if the resource id is -1 it will not be set.
     *
     * @param resourceId - style for the header text.
     */
    private fun setHeaderStyle(@StyleRes resourceId: Int) {
        if (resourceId == -1) {
            return
        }
        TextViewCompat.setTextAppearance(binding.cardCenteredHeaderTextView, resourceId)
    }

    /**
     * Set the body text style, if the resource id is -1 it will not be set.
     *
     * @param resourceId - style for the body text.
     */
    private fun setBodyStyle(@StyleRes resourceId: Int) {
        if (resourceId == -1) {
            return
        }
        TextViewCompat.setTextAppearance(binding.cardCenteredBodyTextView, resourceId)
    }

}

/**
 * Pass in a View.OnClickListener
 *
 * @param listener - View.OnClickListener
 */
@BindingAdapter("buttonClick")
fun CardCenteredView.setButtonClickListener(listener: View.OnClickListener) {
    setMessageButtonClickListener {
        listener.onClick(this)
    }
}
