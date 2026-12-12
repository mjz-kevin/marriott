package com.marriott.components.list

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StyleRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.marriott.components.R
import com.marriott.components.databinding.ListItemNotificationLayout10Binding
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.components.view_extensions.setVisible
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull

/**
 * This UI component `M-List-Item-Notification` has features such as:
 * - Branded Icon
 * - Title
 * - Clickable Tooltip
 * - Rewards Badge Icon
 *
 * Design spec can be found [here](https://www.figma.com/design/p3Us55qMaAOyw6aLHsflmh/Check-In-Redesign?m=auto&node-id=2065-24655&t=2vjnwP9xG3LgZzlc-1)
 *
 * ```xml
 *
 * <!-- This will be the base foundation -->
 * <com.marriott.components.buttons.ListItemNotificationView
 *      style="@style/ListItemNotification"
 *      android:layout_width="match_parent"
 *      android:layout_height="wrap_content"
 *      app:brandCodeForListItemNotificationView="@{activity.brandCode}"
 *      app:icon="@drawable/ic_heart_10"
 *      app:onTooltipClick="@{() -> activity.onShowMessageClick(`Tooltip Clicked`)}"
 *      app:rewardLevel="@{activity.rewardLevel}"
 *      app:title_text="List Link Notification: Benefit"
 *      app:tooltip_text="Find out how it works" />
 *  ```
 *
 * Flowing fields are required for [ListItemNotificationView] to work properly:
 * 1. Set `@style/ListItemNotificationView` to apply our standard styles and defaults for this view.
 * 2. Set app:title_text to the main text you would like to display in this component
 * 3. Set app:icon for a custom icon or leave it blank to default to the information icon
 * 4. Set app:brandCodeForListItemNotificationView to the brand code so the icon will have branded coloring
 * 5. Set app:tooltip_text to set the tooltip text or leave it blank to hide the tooltip section
 * 6. Set app:onTooltipClick if you want to handle the on click for the tooltip
 * 7. Set app:rewardLevel if you want to show the user's loyalty badge level or leave it blank to hide the badge
 */
class ListItemNotificationView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding: ListItemNotificationLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.list_item_notification_layout_10,
            this,
            true
    )

    init {
        setupAttributes(attrs)
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        val typedArray = context.theme.obtainStyledAttributes(
                attrs,
                R.styleable.ListItemNotificationView,
                0,
                0
        )
        setupIcon(typedArray)
        setupTitle(typedArray)
        setupTooltip(typedArray)
    }

    /**
     * Sets up the Icon Section
     */
    private fun setupIcon(styleArray: TypedArray) {
        setIcon(
                styleArray.getResourceId(R.styleable.ListItemNotificationView_notification_icon, 0)
        )

        setIconCardViewStrokeColor(
                styleArray.getResourceId(
                        R.styleable.ListItemNotificationView_notification_icon_card_view_stroke_color,
                    0
                )
        )
        setIconCardViewBackgroundColor(
                styleArray.getResourceId(
                        R.styleable.ListItemNotificationView_notification_icon_card_view_background_color,
                    0
                )
        )

    }

    /**
     * Sets the stroke color for the card view
     */
    private fun setIconCardViewStrokeColor(@ColorRes colorRes: Int) {
        if (colorRes == 0) {
            return
        }
        binding.listItemNotificationIconCardView.strokeColor =
                ContextCompat.getColor(context, colorRes)
    }

    /**
     * Sets the background color for the card view
     */
    private fun setIconCardViewBackgroundColor(@ColorRes colorRes: Int) {
        if (colorRes == 0) {
            return
        }
        binding.listItemNotificationIconCardView.setBackgroundColor(
                ContextCompat.getColor(context, colorRes)
        )
    }

    /**
     * Sets the custom icon we want to display in this UI Component
     */
    fun setIcon(@DrawableRes imageRes: Int) {
        if (imageRes == 0) {
            return
        }
        binding.listItemNotificationIconImageView.setImageResource(imageRes)
    }

    /**
     * Sets the icon color if it's a valid color resource
     */
    fun setIconColor(@ColorRes colorRes: Int) {
        colorRes.zeroOrNegativeToNull()?.let {
            binding.listItemNotificationIconImageView.setTintColorIfValid(it)
        }
    }

    /**
     * Sets the badge image and makes it visible
     */
    fun setBadge(@DrawableRes imageRes: Int) {
        binding.listItemNotificationBadgeImageView.setVisible()
        binding.listItemNotificationBadgeImageView.setImageResource(imageRes)
    }

    /**
     * Sets up the title section
     */
    private fun setupTitle(styleArray: TypedArray) {
        setTitleTextStyle(
                styleArray.getResourceId(
                        R.styleable.ListItemNotificationView_notification_title_text_style,
                        0
                )
        )
        setTitleText(styleArray.getString(R.styleable.ListItemNotificationView_notification_title_text))
    }

    /**
     * Set the title text.
     *
     * @param titleText - main text to display to the user
     */
    private fun setTitleText(titleText: String?) {
        if (titleText.isNullOrEmpty()) {
            return
        } else {
            binding.listItemNotificationTitleTextView.text = titleText
        }

    }

    /**
     * Set the tooltip text for the message and makes the tooltip visible
     *
     * @param tooltipText - tooltip text to display to the user
     */
    private fun setTooltipText(tooltipText: String) {
        binding.listItemNotificationTooltipContainer.visibility = View.VISIBLE
        binding.listItemNotificationTooltipTextView.text = tooltipText
    }

    /**
     * Sets the text style for the title
     */
    private fun setTitleTextStyle(@StyleRes resourceId: Int) {
        if (resourceId == 0) {
            return
        }
        TextViewCompat.setTextAppearance(binding.listItemNotificationTitleTextView, resourceId)
    }

    /**
     * Sets up the tooltip section
     */
    private fun setupTooltip(styleArray: TypedArray) {
        val tooltipText = styleArray.getString(R.styleable.ListItemNotificationView_notification_tooltip_text)
        if (tooltipText.isNullOrEmpty()) {
            binding.listItemNotificationTooltipContainer.visibility = View.GONE
        } else {
            setTooltipText(tooltipText)
            setTooltipTextStyle(
                    styleArray.getResourceId(
                            R.styleable.ListItemNotificationView_notification_tooltip_text_style,
                            0
                    )
            )

            setTooltipIconColor(
                    styleArray.getResourceId(
                            R.styleable.ListItemNotificationView_notification_tooltip_icon_color,
                            0
                    )
            )
            setTooltipTextColor(
                    styleArray.getResourceId(
                            R.styleable.ListItemNotificationView_notification_tooltip_text_color,
                            0
                    )
            )
        }
    }

    /**
     * Sets the text style for the tooltip
     */
    private fun setTooltipTextStyle(@StyleRes resourceId: Int) {
        if (resourceId == 0) {
            return
        }
        TextViewCompat.setTextAppearance(binding.listItemNotificationTooltipTextView, resourceId)
    }

    /**
     * Sets the tooltip text color
     */
    private fun setTooltipTextColor(@ColorRes colorRes: Int) {
        if (colorRes == 0) {
            return
        }

        binding.listItemNotificationTooltipTextView.setTextColor(
                ContextCompat.getColor(context, colorRes)
        )
    }

    /**
     * Sets close button on click listener
     */
    fun setTooltipClickListener(clickCallback: () -> Unit) {
        binding.listItemNotificationTooltipContainer.setOnClickListener {
            clickCallback()
        }
    }

    /**
     * Sets the tooltip icon color
     */
    private fun setTooltipIconColor(@ColorRes resourceId: Int) {
        binding.listItemNotificationTooltipIconImageView.setTintColorIfValid(resourceId)
    }
}

/**
 * Used to set the on click listener for the tooltip section
 */
@BindingAdapter("onTooltipClick")
fun ListItemNotificationView.setTooltipClickListener(listener: View.OnClickListener) {
    setTooltipClickListener {
        listener.onClick(this)
    }
}
