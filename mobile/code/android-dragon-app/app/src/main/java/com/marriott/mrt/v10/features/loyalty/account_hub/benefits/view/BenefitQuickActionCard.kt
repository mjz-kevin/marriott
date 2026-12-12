package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StyleRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setDrawableWithVisibility
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyMQuickActionCardBenefitsLayout10Binding
import com.marriott.mrt.v10.ui.common.brands.setBrandCode
import com.marriott.mrt.v10.ui.common.brands.setBrandCodeForActionColor

/**
 * Circular Quick Action Card
 * Quick action cards are single, contained units that are easy to scan and clearly
 * communicate the action when tapped. They can be grouped in a collection.
 *
 * Organism - o-card-quickActionCircular
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/clohdrew31uxt016n9otd85jo/play
 */
class BenefitQuickActionCard @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var isPrimary = false
    private var brandCode: String? = null

    private val binding: LoyaltyMQuickActionCardBenefitsLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.loyalty_m_quick_action_card_benefits_layout_10,
            this,
            true
    )

    private var clickListener: QuickActionCardClickListenerBenefits? = null

    init {
        setupAttributes(attrs)
        setListeners()
    }

    /**
     * Set the click listener for the entire QAC via [QuickActionCardClickListenerBenefits] interface
     *
     * @param onQuickActionCardClicked - the listener interface
     */
    fun setQuickActionCardClickListener(
            onQuickActionCardClicked: QuickActionCardClickListenerBenefits
    ) {
        clickListener = onQuickActionCardClicked
    }

    /**
     * Set the click listener for the entire QAC via callback
     */
    fun onClickQuickActionCard(onClick: () -> Unit) {
        binding.quickActionRootLayout.setOnClickListener {
            onClick()
        }
    }

    /**
     * Set the Action Icon for the card.
     *
     * @param drawableResId - the resource id of the icon
     */
    fun setActionIcon(@DrawableRes drawableResId: Int) {
        binding.quickActionIcon.setDrawableWithVisibility(drawableResId)
    }

    /**
     * Set the style of the card based on if it is primary
     *
     * @param isActionPrimary - if the card should be treated as a primary QAC
     */
    fun setActionPrimary(isActionPrimary: Boolean) {
        isPrimary = isActionPrimary
        updatedBrandedComponents()
    }

    /**
     * Set the title of the card
     *
     * @param title - the title
     */
    fun setActionTitle(title: String?) {
        binding.quickActionCardTextView.text = title
        binding.quickActionCardView.contentDescription = "$title ${
            context.getString(
                    R.string.BUTTON_ADA
            )
        }"
    }

    /**
     * The brand code styling for the QAC.
     *
     * @param brandCode - the brand code
     */
    fun setActionBrandCode(brandCode: String?) {
        this.brandCode = brandCode
        updatedBrandedComponents()
    }

    fun setActionIconTintColor(@ColorRes colorRes: Int) {
        if (colorRes != 0 && colorRes != Int.MIN_VALUE) {
            binding.quickActionIcon.setTintColorIfValid(colorRes)
        }
    }

    fun setActionCardBackgroundColor(@ColorRes colorRes: Int) {
        if (colorRes != 0 && colorRes != Int.MIN_VALUE) {
            binding.quickActionCardView.setCardBackgroundColor(
                    ContextCompat.getColor(context, colorRes)
            )
        }
    }

    fun setActionTextStyle(@StyleRes styleRes: Int) {
        if (styleRes != 0 && styleRes != Int.MIN_VALUE) {
            binding.quickActionCardTextView.setTextStyleIfValid(styleRes)
        }
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        val attributes = attrs ?: return
        val typedArray = context.theme.obtainStyledAttributes(
                attributes,
                R.styleable.MQuickActionCard,
                0,
                0
        )

        typedArray.getString(R.styleable.MQuickActionCard_actionTitle)?.let {
            setActionTitle(it)
        }

        typedArray.getString(R.styleable.MQuickActionCard_actionBrandCode)?.let {
            brandCode = it
            isPrimary = typedArray.getBoolean(R.styleable.MQuickActionCard_actionPrimary, false)
            updatedBrandedComponents()
        }

        setActionIcon(
                typedArray.getResourceId(R.styleable.MQuickActionCard_actionIcon, Int.MIN_VALUE)
        )

        setActionIconTintColor(
                typedArray.getResourceId(
                        R.styleable.MQuickActionCard_actionIconTintColor,
                        Int.MIN_VALUE
                )
        )

        setActionCardBackgroundColor(
                typedArray.getResourceId(
                        R.styleable.MQuickActionCard_actionCardBackgroundColor,
                        Int.MIN_VALUE
                )
        )

        setActionTextStyle(
                typedArray.getResourceId(
                        R.styleable.MQuickActionCard_actionTextStyle,
                        Int.MIN_VALUE
                )
        )
    }

    fun removeCardShadow() {
        binding.quickActionCardView.cardElevation = 0f
        binding.quickActionCardView.outlineAmbientShadowColor = 0
        binding.quickActionCardView.outlineSpotShadowColor = 0
    }

    private fun setListeners() = binding.quickActionRootLayout.setOnClickListener {
        clickListener?.onClickQuickActionCard()
    }

    private fun updatedBrandedComponents() = brandCode?.let {
        if (isPrimary) {
            binding.quickActionCardView.apply {
                setBrandCode(brandCode)
                strokeWidth = 0
            }
            binding.quickActionIcon.setBrandCodeForActionColor(brandCode)
        } else {
            binding.quickActionIcon.setBrandCode(brandCode)
        }
    }
}

interface QuickActionCardClickListenerBenefits {
    fun onClickQuickActionCard()
}

/**
 * Set the click listener for the entire QAC via binding adapter.
 *
 * @param onClick - the callback, when using via XML a property lambda must be used. Using a
 * function syntax will result in compilation error.
 */
@BindingAdapter("onClickQuickActionCard")
fun BenefitQuickActionCard.setClickListener(onClick: () -> Unit) =
        onClickQuickActionCard(onClick)
