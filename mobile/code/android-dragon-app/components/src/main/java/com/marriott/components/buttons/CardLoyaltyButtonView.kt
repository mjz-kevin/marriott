package com.marriott.components.buttons

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import androidx.databinding.DataBindingUtil
import com.google.android.material.card.MaterialCardView
import com.marriott.components.R
import com.marriott.components.databinding.CardLoyaltyButtonLayout10Binding
import com.marriott.components.view_extensions.setTintColorIfValid

/**
 *  The UI component `O-Card-Loyalty-Button` is a card-styled button that given a reward level will adjust it's text and style to match that reward level.
 *
 * Design spec can be found [here](https://www.figma.com/design/p3Us55qMaAOyw6aLHsflmh/Check-In-Redesign?node-id=2065-24602&t=wHud8QUd1EcreNck-0).
 *
 * Below is how [CardLoyaltyButtonView] can be used in an XML layout file.
 * ```
 * com.marriott.components.buttons.CardLoyaltyButtonView
 *     style="@style/CardLoyaltyButton"
 *     android:layout_width="match_parent"
 *     android:layout_height="wrap_content"
 *     android:onClick="@{() -> viewModel.onButtonClick()}"
 *     app:rewardLevelForCardLoyaltyButtonView="@{viewModel.rewardLevel}"
 *     />
 * ```
 * The following are required for [CardLoyaltyButtonView] to work properly:
 * 1. Set `@style/CardLoyaltyButton` to apply our standard card styles and defaults for this view.
 * 2. Set rewards level code using the binding adapter `app:rewardLevelForCardLoyaltyButtonView`.
 */
class CardLoyaltyButtonView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0,
) : MaterialCardView(context, attrs, defStyleAttr) {
    private val binding: CardLoyaltyButtonLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.card_loyalty_button_layout_10,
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
                attrs,
                R.styleable.CardLoyaltyButtonView,
                0,
                0,
        )

        setLeadingIcon(typedArray.getResourceId(R.styleable.CardLoyaltyButtonView_loyalty_button_icon, -1))
        setText(typedArray.getString(R.styleable.CardLoyaltyButtonView_loyalty_button_text))
        setTextStyle(typedArray.getResourceId(R.styleable.CardLoyaltyButtonView_loyalty_button_text_style, -1))
        setContentColor(typedArray.getResourceId(R.styleable.CardLoyaltyButtonView_loyalty_button_content_color, -1))
    }

    private fun setLeadingIcon(resId: Int) {
        if (resId == -1) return

        binding.cardLoyaltyButtonRewardsIcon.setImageResource(resId)
    }

    fun setText(text: String?) {
        if (text.isNullOrEmpty()) {
            binding.cardLoyaltyButtonText.visibility = View.INVISIBLE
        } else {
            binding.cardLoyaltyButtonText.visibility = View.VISIBLE
        }
        binding.cardLoyaltyButtonText.text = text
    }

    private fun setTextStyle(resId: Int) {
        if (resId == -1) return

        TextViewCompat.setTextAppearance(binding.cardLoyaltyButtonText, resId)
    }

    private fun setContentColor(resId: Int) {
        if (resId == -1) return

        val contentColor = ContextCompat.getColor(context, resId)
        binding.cardLoyaltyButtonRewardsIcon.setTintColorIfValid(resId)
        binding.cardLoyaltyButtonText.setTextColor(contentColor)
        binding.cardLoyaltyButtonArrowIcon.setTintColorIfValid(resId)
    }
}
