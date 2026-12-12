package com.marriott.components.buttons

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.google.android.material.card.MaterialCardView
import com.marriott.components.R
import com.marriott.components.databinding.CardButtonLayout10Binding
import com.marriott.components.view_extensions.setTintColorIfValid

/**
 * The UI component `M-Card-Button` is a card-styled button that can be set up to show more or less or operate as a standard button.
 *
 * Design spec can be found [here](https://www.figma.com/design/p3Us55qMaAOyw6aLHsflmh/Check-In-Redesign?m=auto&node-id=2065-24630&t=BbpOxvk5USN826kS-1)
 *
 * Below are a few examples of how [CardButtonView] can be used in an XML layout file.
 * ```xml
 *
 * <!-- For a more/less toggle button you can set the component up as follows -->
 * <com.marriott.components.buttons.CardButtonView
 *      style="@style/CardButtonView.Shadowed"
 *      android:layout_width="match_parent"
 *      android:layout_height="wrap_content"
 *      android:onClick="@{() -> viewModel.onButtonClicked()}"
 *      app:card_show_more_label="Show More Details"
 *      app:card_show_less_label="Show Less Details"
 *      app:showMoreForCardButtonView="@{viewModel.showMore}"
 *      />
 *
 * <!-- For standard button behavior you can set the component up as follows -->
 * <com.marriott.components.buttons.CardButtonView
 *      style="@style/CardButtonView.Shadowed"
 *      android:layout_width="match_parent"
 *      android:layout_height="wrap_content"
 *      android:onClick="@{() -> viewModel.onButtonClicked()}"
 *      app:card_show_more_label="Show More Details"
 *      />
 * ```
 * The following fields are required for [CardButtonView] to work properly:
 * 1. Set a style:
 *     * `@style/CardButtonView.Shadowed`
 *     * `@style/CardButtonView.Outlined`
 * 2. Set `app:card_show_more_label` as this is the default label that will be used.
 * 3. If you are using the component as a toggle button you must additionally set the following
 *     * `app:card_show_less_label` as a string resource
 *     * `app:showMoreForCardButtonView` as a boolean to indicate if pressing the button will show more or less
 */
class CardButtonView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0,
) : MaterialCardView(context, attrs, defStyleAttr) {
    val binding: CardButtonLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.card_button_layout_10,
            this,
            true,
    )

    private var moreLabel: String = ""
    private var lessLabel: String = ""
    private var moreIcon: Int = -1
    private var lessIcon: Int = -1

    init {
        setupAttributes(attrs)
    }

    private fun setupAttributes(
            attrs: AttributeSet?
    ) = attrs?.let {
        val typedArray = context.theme.obtainStyledAttributes(
                attrs,
                R.styleable.CardButtonView,
                0,
                0,
        )

        moreLabel = typedArray.getString(R.styleable.CardButtonView_card_show_more_label) ?: ""
        lessLabel = typedArray.getString(R.styleable.CardButtonView_card_show_less_label) ?: ""
        moreIcon = typedArray.getResourceId(R.styleable.CardButtonView_card_show_more_icon, -1)
        lessIcon = typedArray.getResourceId(R.styleable.CardButtonView_card_show_less_icon, -1)

        setButtonLabel(moreLabel)
        setButtonIcon(moreIcon)
        setButtonIconColor(
                colorResId = typedArray.getResourceId(R.styleable.CardButtonView_card_icon_color, -1)
        )
    }

    fun setButtonLabel(text: String) {
        if (text.isEmpty()) return
        binding.cardViewPrimaryButtonText.text = text
    }

    fun setButtonIcon(icon: Int) {
        if (icon == -1) return
        binding.cardViewPrimaryTrailingIcon.setImageResource(icon)
    }

    fun setShowMoreOrLess(showMore: Boolean) {
        if (!showMore) {
            setButtonLabel(moreLabel)
            setButtonIcon(moreIcon)
        } else {
            setButtonLabel(lessLabel)
            setButtonIcon(lessIcon)
        }
    }

    private fun setButtonIconColor(
            colorResId: Int
    ) {
        if (colorResId == -1) return

        binding.cardViewPrimaryTrailingIcon.setTintColorIfValid(
                colorRes = colorResId
        )
    }
}

@BindingAdapter(value = ["showMoreForCardButtonView"])
fun CardButtonView.showMoreForCardButtonView(
        showMore: Boolean,
) {
    setShowMoreOrLess(showMore)
}
