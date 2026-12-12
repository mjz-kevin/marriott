package com.marriott.mrt.v10.ui.common.snackbar

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.ImageView
import android.widget.Space
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.cardview.widget.CardView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnDetach
import androidx.core.view.updateMargins
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.core.util.Common.UIMode
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.core.util.HapticUtils

/**
 * The maximum number of actions MRTSnackbar can display
 */
private const val ACTIONS_MAX = 2

/**
 * This Snackbar implementation uses a custom layout and allows up to two actions. It's designed to
 * be used the same as the native [Snackbar] - simply call the appropriate .make() method and
 * adjust any other elements before calling .show().
 *
 *     MRTSnackbar.makeMessage(view, "Hello, world!").show()
 *
 *     MRTSnackbar.makeAlertGeneric(view, R.string.message_string_resource)
 *         .setIcon(R.drawable.ic_some_icon)
 *         .addAction("Action 1")
 *         .addAction(R.string.some_string_resource)
 *         .show()
 *
 * If the Snackbar should be anchored to any particular view on the screen, such as a footer that
 * contains the primary button, simply set the tag on that view to 'tag_snackbar_anchor' and all
 * Snackbars shown on that screen will automatically respect the anchor. Here's an example use of
 * the tag:
 *
 *     <View
 *         android:id="@+id/footer_top_divider_view"
 *         style="@style/Divider.Horizontal"
 *         android:layout_width="match_parent"
 *         android:layout_height="@dimen/border_width_thin"
 *         android:layout_marginBottom="@dimen/space_large"
 *         android:tag="@string/tag_snackbar_anchor"
 *         app:layout_constraintBottom_toTopOf="@+id/primary_button" />
 */
class MRTSnackbar
private constructor(parent: ViewGroup, contentLayout: CardView) :
    BaseTransientBottomBar<MRTSnackbar>(
            parent,
            contentLayout,
            object : com.google.android.material.snackbar.ContentViewCallback {
                override fun animateContentIn(delay: Int, duration: Int) {
                    // no-op
                }

                override fun animateContentOut(delay: Int, duration: Int) {
                    // no-op
                }
            }
    ) {

    private var accessibilityManager: AccessibilityManager? = null
    private var actions = mutableListOf<Pair<String, View.OnClickListener>>()

    private var callerRootView: View? = null
    private var backgroundCardView: CardView
    private var iconImageView: ImageView
    private var messageTextSpace: Space
    private var messageTextView: TextView
    private var singleButton: Button
    private var firstButton: Button
    private var secondButton: Button

    init {
        // remove the background set by the SnackbarBaseLayout that wraps this view so our custom
        // layout completely determines the UI
        getView().setBackgroundColor(
                ContextCompat.getColor(view.context, android.R.color.transparent)
        )

        animationMode = ANIMATION_MODE_SLIDE
        accessibilityManager = parent.context
                .getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager?

        backgroundCardView = contentLayout.findViewById(R.id.snackbar_card_view)
        iconImageView = contentLayout.findViewById(R.id.icon_image_view)
        messageTextSpace = contentLayout.findViewById(R.id.message_text_space)
        messageTextView = contentLayout.findViewById(R.id.message_text_view)
        singleButton = contentLayout.findViewById(R.id.single_button)
        firstButton = contentLayout.findViewById(R.id.first_button)
        secondButton = contentLayout.findViewById(R.id.second_button)
    }

    /**
     * Set the main background color
     */
    fun setBackgroundColor(@ColorRes backgroundColorRes: Int): MRTSnackbar {
        backgroundCardView.setCardBackgroundColor(
                ContextCompat.getColor(context, backgroundColorRes)
        )
        return this
    }

    /**
     * Set the margin bottom of bar
     */
    fun setMarginBottom(@DimenRes id: Int): MRTSnackbar {
        (backgroundCardView.layoutParams as? ViewGroup.MarginLayoutParams)?.updateMargins(
                bottom = context.resources.getDimensionPixelOffset(id)
        )
        return this
    }

    /**
     * Set the message text
     */
    fun setMessage(text: String): MRTSnackbar {
        messageTextView.text = text
        return this
    }

    /**
     * Set the message text
     */
    fun setMessage(@StringRes textResId: Int): MRTSnackbar {
        messageTextView.setText(textResId)
        return this
    }

    /**
     * Set the color of the message text
     */
    fun setMessageColor(@ColorRes colorRes: Int): MRTSnackbar {
        messageTextView.setTextColor(
                ContextCompat.getColor(context, colorRes)
        )
        return this
    }

    /**
     * Request that the snackbar is removed when the root view is detached.
     */
    fun setDismissOnDetach(): MRTSnackbar {
        callerRootView?.doOnDetach {
            if (this.isShown) {
                dismiss()
            }
        }
        return this
    }

    /**
     * Add an action button to the MRTSnackbar. If there is only one action it will appear to the
     * right of the message. If two actions are provided they will appear below the message. Any
     * additional actions will be ignored.
     * setDismissOnDetach is added to fix app crash where user clicks cta after navigating back
     */
    fun addAction(
            @StringRes textResId: Int,
            hapticType: HapticType? = null,
            listener: View.OnClickListener? = null
    ): MRTSnackbar =
            addAction(context.getString(textResId), hapticType, listener)
                    .setDismissOnDetach()

    /**
     * Add an action button to the MRTSnackbar. If there is only one action it will appear to the
     * right of the message. If two actions are provided they will appear below the message. Any
     * additional actions will be ignored.
     */
    fun addAction(
            text: String,
            hapticType: HapticType? = null,
            listener: View.OnClickListener? = null
    ): MRTSnackbar {
        if (actions.size == ACTIONS_MAX) {
            return this
        }
        val action = View.OnClickListener { view ->
            listener?.onClick(view)
            hapticType?.let { HapticUtils.performHapticFeedback(context, it) }
            dismiss() //dismiss on all button clicks.
        }

        actions.add(Pair(text, action))
        when (actions.size) {
            1 -> {
                // show single button
                singleButton.visibility = View.VISIBLE
                singleButton.text = actions[0].first
                singleButton.setOnClickListener(actions[0].second)
            }

            2 -> {
                // hide single button and show bottom buttons
                singleButton.visibility = View.GONE
                firstButton.visibility = View.VISIBLE
                firstButton.text = actions[0].first
                firstButton.setOnClickListener(actions[0].second)

                secondButton.visibility = View.VISIBLE
                secondButton.text = actions[1].first
                secondButton.setOnClickListener(actions[1].second)
            }
        }
        return this
    }

    /**
     * Set the color for the action button text
     */
    fun setActionColor(@ColorRes actionColor: Int): MRTSnackbar {
        singleButton.setTextColor(ContextCompat.getColor(context, actionColor))
        firstButton.setTextColor(ContextCompat.getColor(context, actionColor))
        secondButton.setTextColor(ContextCompat.getColor(context, actionColor))
        return this
    }

    /**
     * Set the icon that will appear at the start of the message
     */
    fun setIcon(@DrawableRes iconRes: Int?): MRTSnackbar {
        if (iconRes == null) {
            iconImageView.visibility = View.GONE
        } else {
            iconImageView.visibility = View.VISIBLE
            iconImageView.setImageResource(iconRes)
        }
        updateMessageTextSpace()
        return this
    }

    /**
     * Set the tint color for the icon set by [setIcon]
     */
    fun setIconColor(@ColorRes iconRes: Int): MRTSnackbar {
        iconImageView.imageTintList = ColorStateList(
                arrayOf(intArrayOf()),
                intArrayOf(ContextCompat.getColor(context, iconRes))
        )
        return this
    }

    /**
     * If actions are available and accessibility is enabled, the MRTSnackbar will be shown
     * indefinitely. This creates the same accessibility experience as the native [Snackbar].
     */
    override fun getDuration(): Int {
        // Set uniform duration for 5 seconds for all NON-INDEFINITE Snackbars
        val userSetDuration = super.getDuration()

        return if (userSetDuration == LENGTH_INDEFINITE ||
            (
                    actions.isNotEmpty() &&
                            accessibilityManager?.isTouchExplorationEnabled == true
                    )
        ) {
            // display indefinitely if actions are available and accessibility is enabled
            LENGTH_INDEFINITE
        } else {
            userSetDuration
        }
    }

    /**
     * Show the MRTSnackbar.
     */
    override fun show() {
        super.show()
        // sets the focus back to SnackBar when we show SnackBar and screen navigates back to
        // previous screen for accessibility
        if (accessibilityManager?.isEnabled == true) {
            accessibilityManager?.interrupt()
            view.postDelayed({
                                 view.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED)
                             }, 500)
        }
    }

    /**
     * Update the space that appears at the start of the main message text based on the visibility
     * of the icon and remote image views. If there is no icon or remote image, hiding the space
     * view will add the necessary spacing between the message text and the start of the MRTSnackbar
     * via the layout_goneMarginStart attribute on [messageTextView].
     */
    private fun updateMessageTextSpace() {
        if (iconImageView.visibility == View.GONE) {
            messageTextSpace.visibility = View.GONE
        } else {
            messageTextSpace.visibility = View.VISIBLE
        }
    }

    /**
     * Show the MRTSnackbar with a haptic vibration.
     *
     * @param hapticType Optionally specify the haptic vibration type.
     */
    fun showHaptic(hapticType: HapticType = HapticType.HAPTIC_TYPE_DEFAULT) {
        HapticUtils.performHapticFeedback(context, hapticType)
        show()
    }

    companion object {

        const val MRTSNACKBAR_DURATION = 5000

        /**
         * Make a common Alert Snack bar that will display the provided message with a Dismiss action
         * and icon. This is commonly used to show error messages.
         */
        fun makeAlertWithUserDismiss(
                view: View,
                @StringRes messageResId: Int,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                respectAnchor: Boolean = true,
                overrideInsets: Boolean = true
        ): MRTSnackbar =
                makeAlertWithUserDismiss(
                        view = view,
                        message = view.context.getString(messageResId),
                        duration = duration,
                        dismissOnDetach = dismissOnDetach,
                        coordinatorLayoutId = coordinatorLayoutId,
                        respectAnchor = respectAnchor,
                        overrideInsets = overrideInsets
                )

        /**
         * Make a common Alert Snack bar that will display the provided message with a Dismiss action
         * and icon. This is commonly used to show error messages.
         */
        fun makeAlertWithUserDismiss(
                view: View,
                message: String,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                respectAnchor: Boolean = true,
                overrideInsets: Boolean = true,
                dismissButtonTextResId: Int = R.string.GENERAL_DISMISS_BUTTON
        ): MRTSnackbar = makeAlertGeneric(
                view = view,
                message = message,
                duration = if (duration == Snackbar.LENGTH_INDEFINITE) duration else MRTSNACKBAR_DURATION,
                dismissOnDetach = dismissOnDetach,
                coordinatorLayoutId = coordinatorLayoutId,
                respectAnchor = respectAnchor,
                overrideInsets = overrideInsets
        )
                .setIcon(R.drawable.ic_alert_large_10)
                .addAction(dismissButtonTextResId)

        /**
         * Make a common Alert Snack bar that will display the provided message without a Dismiss action
         */
        fun makeAlertAutoDismiss(
                view: View,
                @StringRes messageResId: Int,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                respectAnchor: Boolean = true
        ): MRTSnackbar = makeAlertAutoDismiss(
                view = view,
                message = view.context.getString(messageResId),
                duration = duration,
                dismissOnDetach = dismissOnDetach,
                coordinatorLayoutId = coordinatorLayoutId,
                respectAnchor = respectAnchor
        )

        /**
         * Make a common Alert Snack bar that will display the provided message without a Dismiss action
         */
        fun makeAlertAutoDismiss(
                view: View,
                message: String,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                respectAnchor: Boolean = true
        ): MRTSnackbar = makeAlertGeneric(
                view = view,
                message = message,
                duration = duration,
                dismissOnDetach = dismissOnDetach,
                coordinatorLayoutId = coordinatorLayoutId,
                respectAnchor = respectAnchor
        )

        /**
         * Make an Alert Snackbar that will display the provided message with no default actions or
         * icon. This is commonly used to show error messages.
         */
        private fun makeAlertGeneric(
                view: View,
                message: String,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                respectAnchor: Boolean = true,
                overrideInsets: Boolean = true
        ): MRTSnackbar =
                make(
                        view = view,
                        message = message,
                        duration = duration,
                        coordinatorLayoutId = coordinatorLayoutId,
                        respectAnchor = respectAnchor,
                        overrideInsets = overrideInsets
                )
                        .setBackgroundColor(R.color.message_background_error)
                        .setMessageColor(R.color.base_20)
                        .setActionColor(R.color.base_20)
                        .setIconColor(R.color.base_20)
                        .setActionColor(R.color.base_20).apply {
                            if (dismissOnDetach) {
                                setDismissOnDetach()
                            }
                        }

        /**
         * Make a common Message Snackbar that will display the provided message with a Dismiss action.
         */
        fun makeMessageWithUserDismiss(
                view: View,
                @StringRes messageResId: Int,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                uiMode: UIMode = UIMode.AUTO,
                respectAnchor: Boolean = true
        ): MRTSnackbar =
                makeMessageWithUserDismiss(
                        view = view,
                        message = view.context.getString(messageResId),
                        duration = duration,
                        dismissOnDetach = dismissOnDetach,
                        coordinatorLayoutId = coordinatorLayoutId,
                        uiMode = uiMode,
                        respectAnchor = respectAnchor
                )

        /**
         * Make a common Message Snackbar that will display the provided message with a Dismiss action.
         */
        fun makeMessageWithUserDismiss(
                view: View,
                message: String,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                uiMode: UIMode = UIMode.AUTO,
                respectAnchor: Boolean = true
        ): MRTSnackbar =
                makeMessageGeneric(
                        view = view,
                        message = message,
                        duration = duration,
                        dismissOnDetach = dismissOnDetach,
                        coordinatorLayoutId = coordinatorLayoutId,
                        uiMode = uiMode,
                        respectAnchor = respectAnchor
                )
                        .addAction(R.string.GENERAL_DISMISS_BUTTON)

        fun makeMessageAutoDismiss(
                view: View,
                @StringRes messageResId: Int,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                uiMode: UIMode = UIMode.AUTO,
                respectAnchor: Boolean = true
        ): MRTSnackbar =
                makeMessageAutoDismiss(
                        view = view,
                        message = view.context.getString(messageResId),
                        duration = duration,
                        dismissOnDetach = dismissOnDetach,
                        coordinatorLayoutId = coordinatorLayoutId,
                        uiMode = uiMode,
                        respectAnchor = respectAnchor
                )

        /**
         * Make a common Message Snackbar that will display the provided message with a Dismiss action.
         */
        fun makeMessageAutoDismiss(
                view: View,
                message: String,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                uiMode: UIMode = UIMode.AUTO,
                respectAnchor: Boolean = true
        ): MRTSnackbar =
                makeMessageGeneric(
                        view = view,
                        message = message,
                        duration = duration,
                        dismissOnDetach = dismissOnDetach,
                        coordinatorLayoutId = coordinatorLayoutId,
                        uiMode = uiMode,
                        respectAnchor = respectAnchor
                )

        /**
         * Make a Message Snackbar that will display the provided message with no default actions
         * or icon.
         */
        private fun makeMessageGeneric(
                view: View,
                message: String,
                @Duration duration: Int = Snackbar.LENGTH_LONG,
                dismissOnDetach: Boolean = false,
                @IdRes coordinatorLayoutId: Int? = R.id.main_coordinator_layout,
                uiMode: UIMode = UIMode.AUTO,
                respectAnchor: Boolean = true
        ): MRTSnackbar =
                make(
                        view = view,
                        message = message,
                        duration = duration,
                        coordinatorLayoutId = coordinatorLayoutId,
                        respectAnchor = respectAnchor
                )
                        .apply {
                            when (uiMode) {
                                UIMode.AUTO -> {
                                    setBackgroundColor(R.color.message_background)
                                    setMessageColor(R.color.action_button_group)
                                    setIconColor(R.color.action_button_group)
                                    setActionColor(R.color.toast_button_text)
                                }

                                UIMode.LIGHT -> {
                                    setBackgroundColor(R.color.message_background_light)
                                    setMessageColor(R.color.action_button_group_light)
                                    setIconColor(R.color.action_button_group_light)
                                    setActionColor(R.color.toast_button_text_light)
                                }

                                UIMode.DARK -> {
                                    setBackgroundColor(R.color.message_background_dark)
                                    setMessageColor(R.color.action_button_group_dark)
                                    setIconColor(R.color.action_button_group_dark)
                                    setActionColor(R.color.toast_button_text_dark)
                                }
                            }

                            if (dismissOnDetach) {
                                setDismissOnDetach()
                            }
                        }

        /**
         * Internal make method that inflates our custom layout and returns the [MRTSnackbar]
         *
         * @param view MRTSnackbar will check and traverse up from this view to find a CoordinatorLayout, or use the OS content view if one isn't found
         * @param message the message to display
         * @param duration how long to show the snackbar (LENGTH_SHORT, LENGTH_LONG, LENGTH_INDEFINITE)
         * @param coordinatorLayoutId optionally specify the ID of a CoordinatorLayout to use as the parent for the snackbar. If no ID is specified, the first CoordinatorLayout found in the hierarchy will be used
         * @param respectAnchor optionally prevent this snackbar from respecting the view with the anchor tag
         */
        private fun make(
                view: View,
                message: String,
                @Duration duration: Int,
                @IdRes coordinatorLayoutId: Int?,
                respectAnchor: Boolean,
                overrideInsets: Boolean = true
        ): MRTSnackbar {
            // find a suitable parent for our custom view
            val parent = findSuitableParent(view, coordinatorLayoutId)
                    ?: throw IllegalArgumentException(
                            "No suitable parent found from the given view. Please provide a valid view."
                    )
            val snackbarView = LayoutInflater.from(view.context)
                    .inflate(R.layout.platform_layout_mrt_snackbar, parent, false) as CardView
            val snackbar = MRTSnackbar(parent, snackbarView)
            snackbar.setMessage(message)
            // override the snackbar's duration to match with the unified duration time of 5 seconds
            // We are doing in this way to preserve the legacy so if UX later want the duration to be
            // driven by individual screens (as legacy do), we only need to remove this code.
            snackbar.duration = if (duration != LENGTH_INDEFINITE) {
                MRTSNACKBAR_DURATION
            } else {
                duration
            }
            // override the snackbar's insets listener to avoid duplicate padding when the
            // snackbar is moved up above the navigation tabs
            if (overrideInsets) {
                applySnackbarWindowInsets(snackbar, parent)
            }
            snackbar.callerRootView = view

            if (respectAnchor) {
                // if a view is found to have the anchor tag, set it as the anchor so the snackbar
                // appears above this view with its default spacing
                view.findViewWithTag<View>(view.context.getString(R.string.tag_snackbar_anchor))
                        ?.let { anchorView ->
                            snackbar.anchorView = anchorView
                        }
            }

            return snackbar
        }

        /**
         * Copied from native [Snackbar] implementation to find the best possible parent to hold our
         * [MRTSnackbar]. Snackbars rely on [CoordinatorLayout] to support swipe gestures, so this
         * works its way up the view hierarchy to try and find one. If no [CoordinatorLayout] is
         * found, it will use any ViewGroup as a fallback with no gesture support.
         */
        private fun findSuitableParent(
                paramView: View?,
                @IdRes coordinatorLayoutId: Int?
        ): ViewGroup? {
            var view: View? = paramView
            var fallback: ViewGroup? = null

            do {
                if (view is CoordinatorLayout &&
                    (coordinatorLayoutId == null || view.id == coordinatorLayoutId)
                ) {
                    // We've found a CoordinatorLayout, use it
                    return view
                } else if (view is ViewGroup) {
                    fallback = if (view.getId() == android.R.id.content) {
                        // If we've hit the decor content view, then we didn't find a
                        // CoordinatorLayout in the hierarchy, so use it.
                        return view
                    } else {
                        // It's not the content view but we'll use it as our fallback
                        view
                    }
                }

                if (view != null) {
                    // Else, we will loop and crawl up the view hierarchy and try to find a parent
                    val parent = view.parent
                    view = if (parent is View) parent else null
                }
            } while (view != null)

            // If we reach here then we didn't find a CoL or a suitable content view so we'll fallback
            return fallback
        }

        private fun applySnackbarWindowInsets(snackbar: MRTSnackbar, parent: ViewGroup) {
            ViewCompat.setOnApplyWindowInsetsListener(snackbar.view) { view, insets ->
                if (shouldApplyNavigationBarMargin(parent)) {
                    val layoutParams = view.layoutParams as? ViewGroup.MarginLayoutParams
                    if (layoutParams != null) {
                        layoutParams.bottomMargin = insets
                            .getInsets(WindowInsetsCompat.Type.navigationBars())
                            .bottom
                        view.layoutParams = layoutParams
                    }
                }
                insets
            }
        }

        private fun shouldApplyNavigationBarMargin(parent: ViewGroup): Boolean {
            return parent.id != R.id.main_coordinator_layout
        }
    }
}
