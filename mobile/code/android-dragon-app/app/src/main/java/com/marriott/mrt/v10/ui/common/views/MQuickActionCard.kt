package com.marriott.mrt.v10.ui.common.views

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
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.databinding.PlatformMQuickActionCardLayout10Binding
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
class MQuickActionCard @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var isPrimary = false
    private var brandCode: String? = null

    private val binding: PlatformMQuickActionCardLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_m_quick_action_card_layout_10,
            this,
            true
    )

    private var clickListener: QuickActionCardClickListener? = null

    init {
        setupAttributes(attrs)
        setListeners()
    }

    /**
     * Set the click listener for the entire QAC via [QuickActionCardClickListener] interface
     *
     * @param onQuickActionCardClicked - the listener interface
     */
    fun setQuickActionCardClickListener(onQuickActionCardClicked: QuickActionCardClickListener) {
        clickListener = onQuickActionCardClicked
    }

    /**
     * Set the click listener for the entire QAC via callback
     */
    fun onClickQuickActionCard(onClick: () -> Unit) {
        binding.quickActionCardView.setOnClickListener {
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
        binding.quickActionCardView.contentDescription = title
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

    private fun setListeners() = binding.quickActionCardView.setOnClickListener {
        clickListener?.onClickQuickActionCard()
    }

    /**
     * Modifies the quick action card view and quick action icon to have
     * branded coloring
     *
     * Primary buttons will have different style than non-primary
     */
    private fun updatedBrandedComponents() = brandCode?.let {
        if (isPrimary) {
            binding.quickActionCardView.apply {
                setBrandCode(brandCode)
                strokeWidth = 0
            }
            binding.quickActionIcon.setBrandCodeForActionColor(brandCode)
        } else {
            binding.quickActionCardView.apply {
                setCardBackgroundColor(ContextCompat.getColor(context, R.color.card_background))
                strokeWidth = resources.getDimension(R.dimen.border_width_thin).toInt()
            }
            binding.quickActionIcon.setColorFilter(
                    ContextCompat.getColor(
                            context,
                            MainApplication.instance.brandInfo.getBrandIconColor(brandCode)
                    )
            )
        }
    }
}

interface QuickActionCardClickListener {
    fun onClickQuickActionCard()
}

/**
 * Set the click listener for the entire QAC via binding adapter.
 *
 * @param onClick - the callback, when using via XML a property lambda must be used. Using a
 * function syntax will result in compilation error.
 */
@BindingAdapter("onClickQuickActionCard")
fun MQuickActionCard.setClickListener(onClick: () -> Unit) = onClickQuickActionCard(onClick)
