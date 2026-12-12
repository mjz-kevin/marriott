package com.marriott.components.card

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintSet
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.marriott.components.R
import com.marriott.components.databinding.CardMobileKeySetupLayout10Binding
import com.marriott.components.view_extensions.setDrawableEndIconRes
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.components.view_extensions.setVisibility

/**
 * The UI component `O-Card-MobileKeySetup` is a card that is used as part of the Mobile Key Setup page.
 *
 * Design spec can be found [here](https://www.figma.com/design/p3Us55qMaAOyw6aLHsflmh/Check-In-Redesign?node-id=2065-24705&t=K9Vffygf00MJt8wy-0)
 *
 * Below is an example of how [CardMobileKeySetupView] can be used in an XML layout file.
 * ```xml
 *  <com.marriott.components.card.CardMobileKeySetup
 *       android:layout_width="match_parent"
 *       android:layout_height="wrap_content"
 *       style="@style/CardMobileKeySetup"
 *       app:card_mobile_key_title="Lorem Ipsum"
 *       app:card_mobile_key_subtitle="Lorem ipsum dolor sit amet consectetur. Convallis vestibulum vitae."
 *       app:card_mobile_key_button_title="Button"
 *       app:isCardMobileKeyComplete="@{activity.controlToggleSwitchState}"
 *       app:onCardButtonClicked="@{() -> activity.toggleCardMobileKeySetupCompleted()}"
 *       />
 * ```
 * The following fields are required for [CardMobileKeySetupView] to work properly:
 * 1. Set the style:
 *      * `@style/CardMobileKeySetup`
 * 2. Set the title, subtitle, and button text.
 *      * `app:card_mobile_key_title` a string resource
 *      * `app:card_mobile_key_subtitle` a string resource
 *      * `app:card_mobile_key_button_title` a string resource
 * 3. Bind the state of the Card
 *      * `app:isCardMobileKeyComplete` a boolean value
 *          * `true` for complete
 *          * `false` for incomplete
 * 4. Attach a click listener for the button
 *      * `app:onCardButtonClicked` a click listener that is called when the button is tapped
 */
class CardMobileKeySetupView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0,
) : MaterialCardView(context, attrs, defStyleAttr) {
    companion object {
        const val COMPOUND_BUTTON_PADDING = 4
        const val BUTTON_PADDING = 8
        const val WRAPPER_PADDING = 16
    }

    private val binding: CardMobileKeySetupLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.card_mobile_key_setup_layout_10,
            this,
            true
    )

    private var cardButton: MaterialButton? = null

    @ColorRes private var cardButtonColor: Int = -1

    @ColorRes private var cardIconCompleteColor: Int = -1

    @ColorRes private var cardIconIncompleteColor: Int = -1

    @ColorRes private var cardCompleteBackgroundColor: Int = -1

    @ColorRes private var cardIncompleteBackgroundColor: Int = -1

    @DrawableRes private var cardIconCompleteIcon: Int = -1

    @DrawableRes private var cardIconIncompleteIcon: Int = -1

    private var cardMobileKeyElevation: Float = -1f

    private var cardMobileKeyStrokeWidth: Int = 0

    init {
        setupAttributes(attrs)
    }

    private fun setupAttributes(attrs: AttributeSet?) = attrs?.let {
        val typedArray = context.theme.obtainStyledAttributes(
                attrs,
                R.styleable.CardMobileKeySetup,
                0,
                0
        )
        cardButtonColor = typedArray.getResourceId(R.styleable.CardMobileKeySetup_card_mobile_key_text_color, -1)

        cardIconCompleteIcon = typedArray.getResourceId(R.styleable.CardMobileKeySetup_card_mobile_key_icon_complete, -1)
        cardIconCompleteColor = typedArray.getResourceId(R.styleable.CardMobileKeySetup_card_mobile_key_icon_complete_color, -1)
        cardIconIncompleteIcon = typedArray.getResourceId(R.styleable.CardMobileKeySetup_card_mobile_key_icon_incomplete, -1)
        cardIconIncompleteColor = typedArray.getResourceId(R.styleable.CardMobileKeySetup_card_mobile_key_icon_incomplete_color, -1)
        cardCompleteBackgroundColor = typedArray.getResourceId(R.styleable.CardMobileKeySetup_card_mobile_key_background_complete_color, -1)
        cardIncompleteBackgroundColor = typedArray.getResourceId(R.styleable.CardMobileKeySetup_card_mobile_key_background_incomplete_color, -1)

        setTitle(typedArray.getString(R.styleable.CardMobileKeySetup_card_mobile_key_title) ?: "")
        setSubTitle(typedArray.getString(R.styleable.CardMobileKeySetup_card_mobile_key_subtitle) ?: "")
        setTextStyles(
                titleStyleRes = typedArray.getResourceId(
                    R.styleable.CardMobileKeySetup_card_mobile_key_title_style,
                    -1
                ),
                subtitleStyleRes = typedArray.getResourceId(
                    R.styleable.CardMobileKeySetup_card_mobile_key_subtitle_style,
                    -1
                )
        )
        setupButton(
                styleResId = typedArray.getResourceId(R.styleable.CardMobileKeySetup_card_mobile_key_button_style, -1),
                buttonText = typedArray.getString(R.styleable.CardMobileKeySetup_card_mobile_key_button_title) ?: ""
        )
        setCardIcon(
                resId = cardIconIncompleteIcon,
                colorResId = cardIconIncompleteColor
        )
        cardMobileKeyElevation = elevation
        cardMobileKeyStrokeWidth = strokeWidth
        toggleCompleteState(false)
    }

    /**
     * A function that toggles the current state of the [CardMobileKeySetupView] between incomplete and complete.
     *
     *  * `isComplete = true` hides the subtitle and button and also changes the icon to be a green checkmark.
     *
     *  * `isComplete = false` shows the subtitle and button and also changes the icon to be a red alert.
     *
     * @param isComplete the state you want to set the component to
     */
    fun toggleCompleteState(isComplete: Boolean) {
        cardButton?.setVisibility(!isComplete)
        binding.cardMobileKeySetupSubtitle.setVisibility(!isComplete)

        setCardIcon(
                resId = if (isComplete) cardIconCompleteIcon else cardIconIncompleteIcon,
                colorResId = if (isComplete) cardIconCompleteColor else cardIconIncompleteColor
        )

        elevation = if (isComplete) 0f else cardMobileKeyElevation
        strokeWidth = if (isComplete) 0 else cardMobileKeyStrokeWidth
        setCardBackgroundColor(
                resources.getColor(
                        if (isComplete) cardCompleteBackgroundColor else cardIncompleteBackgroundColor,
                        context.theme
                )
        )
        binding.cardMobileKeyWrapperConstraintLayout.apply {
            setPadding(
                    paddingStart,
                    paddingTop,
                    paddingEnd,
                    if (isComplete) WRAPPER_PADDING.toDp() else BUTTON_PADDING.toDp()
            )
        }
    }

    fun setCardButtonClickListener(listener: OnClickListener) {
        cardButton?.setOnClickListener(listener)
    }

    private fun setTitle(
            text: String,
    ) {
        if (text.isEmpty()) return
        binding.cardMobileKeySetupTitle.text = text
    }

    private fun setTextStyles(
            titleStyleRes: Int,
            subtitleStyleRes: Int,
    ) {
        if (titleStyleRes != -1) {
            binding.cardMobileKeySetupTitle.setTextAppearance(titleStyleRes)
        }

        if (subtitleStyleRes != -1) {
            binding.cardMobileKeySetupSubtitle.setTextAppearance(subtitleStyleRes)
        }
    }

    private fun setSubTitle(
            text: String
    ) {
        if (text.isEmpty()) return
        binding.cardMobileKeySetupSubtitle.text = text
    }

    private fun setCardIcon(
            resId: Int,
            colorResId: Int,
    ) {
        if (resId == -1) return
        binding.cardMobileKeySetupIcon.setImageResource(resId)
        binding.cardMobileKeySetupIcon.setTintColorIfValid(colorResId)
    }

    private fun setupButton(
            styleResId: Int,
            buttonText: String,
    ) {
        if (styleResId == -1) return

        //@style/Button.Text
        cardButton = MaterialButton(
                context,
                null,
                R.attr.message_button_style
        ).apply {
            id = View.generateViewId()
            binding.cardMobileKeyContentConstraintLayout.addView(this)
            val topPadding = BUTTON_PADDING.toDp()
            setPadding(topPadding, topPadding, topPadding, topPadding)
            translationX = -topPadding.toFloat()

            val set = ConstraintSet().apply {
                clone(binding.cardMobileKeyContentConstraintLayout)
                connect(
                        binding.cardMobileKeySetupSubtitle.id,
                        ConstraintSet.BOTTOM,
                        id,
                        ConstraintSet.TOP,
                        0
                )
                connect(
                        id,
                        ConstraintSet.TOP,
                        binding.cardMobileKeySetupSubtitle.id,
                        ConstraintSet.BOTTOM,
                        0
                )
                connect(
                        id,
                        ConstraintSet.START,
                        binding.cardMobileKeySetupSubtitle.id,
                        ConstraintSet.START,
                        0
                )
                connect(
                        id,
                        ConstraintSet.BOTTOM,
                        binding.cardMobileKeyContentConstraintLayout.id,
                        ConstraintSet.BOTTOM,
                        0
                )
            }

            set.applyTo(binding.cardMobileKeyContentConstraintLayout)
        }

        setButtonText(text = buttonText)
        setButtonIcon()
    }

    private fun setButtonText(
            text: String,
    ) {
        if (text.isEmpty()) return
        cardButton?.text = text
    }

    private fun setButtonIcon() {
        if (cardButtonColor == -1) return

        cardButton?.let {
            it.compoundDrawablePadding = COMPOUND_BUTTON_PADDING.toDp()
            it.setDrawableEndIconRes(R.drawable.ic_arrow_forward_10)
        }
    }

    private fun Int.toDp() = this * context.resources.displayMetrics.density.toInt()
}

@BindingAdapter("onCardButtonClicked")
fun CardMobileKeySetupView.onCardButtonClicked(listener: OnClickListener) {
    setCardButtonClickListener(listener)
}

@BindingAdapter("isCardMobileKeyComplete")
fun CardMobileKeySetupView.isCardMobileKeyComplete(isComplete: Boolean) {
    toggleCompleteState(isComplete)
}
