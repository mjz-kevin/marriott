package com.marriott.components.view_extensions

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.app.Dialog
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.MotionEvent
import android.view.PixelCopy
import android.view.TouchDelegate
import android.view.View
import android.view.ViewGroup
import android.view.ViewPropertyAnimator
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.Dimension
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.doOnAttach
import androidx.core.view.doOnLayout
import androidx.core.view.doOnPreDraw
import androidx.core.view.marginTop
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.databinding.BindingAdapter
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.separateEachCharacter
import com.marriott.mrt.core.logging.TLogger

/**
 * Binding adapter that just exposes the selected state of a view. This helps for some ADA requirements
 */
@BindingAdapter("selected")
fun View.setIsSelected(isSelected: Boolean) {
    this.isSelected = isSelected
}

/**
 * Extension/Binding function for setting a long click listener function
 *
 * @param func - function to be called on long click
 */
@BindingAdapter("android:onLongClick")
fun View.setOnLongClickListener(func: () -> Unit) {
    this.setOnLongClickListener {
        func()
        true
    }
}

/**
 * Extension/Binding function for turning a boolean into visibility
 *
 * @param isVisible = nullable boolean, if false or null the visibility is GONE
 */
@BindingAdapter("android:visibility")
fun View.setVisibility(isVisible: Boolean?) {
    visibility = if (isVisible == true) {
        View.VISIBLE
    } else {
        View.GONE
    }
}

/**
 * Extension/Binding function for setting any View's visibility based on a String value.
 *
 * @param text sets visibility to [View.GONE] if text is null or empty, [View.VISIBLE] otherwise
 */
@BindingAdapter("android:visibility")
fun View.setVisibility(text: String?) {
    visibility = if (text.isNullOrEmpty()) {
        View.GONE
    } else {
        View.VISIBLE
    }
}

/**
 * Extension function for setting the drawable background for a view
 *
 * @param drawableRes = drawable resource
 */
@BindingAdapter("drawableBackground")
fun View.setDrawableBackground(@DrawableRes drawableRes: Int) {
    if (drawableRes == 0) {
        return
    }
    try {
        this.background = ContextCompat.getDrawable(context, drawableRes)
    } catch (exception: Exception) {
        //do nothing
    }
}

/**
 * Extension function for setting the color background for a view
 *
 * @param colorRes = color resource
 */
@BindingAdapter("colorBackground")
fun View.setColorBackground(@ColorRes colorRes: Int?) {
    if (colorRes == 0) {
        return
    }
    try {
        colorRes?.let { setBackgroundColor(ContextCompat.getColor(context, it)) }
    } catch (exception: Exception) {
        //do nothing
    }
}

/**
 * Extension function for setting the color background tint for a view
 *
 * @param colorRes = color resource
 */
@BindingAdapter("colorBackgroundTint")
fun View.setColorBackgroundTint(@ColorRes colorRes: Int?) {
    if (colorRes == 0) {
        return
    }
    try {
        colorRes?.let { backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, it)) }
    } catch (exception: Exception) {
        //do nothing
    }
}

/**
 * Takes in the layout id you provide and uses its height to apply padding to the view this
 * attribute or function is called on. This also takes into account the inset height as well.
 */
@BindingAdapter("applyToolbarInsetPadding")
fun View.applyToolbarInsetPadding(@IdRes toolbarId: Int) {
    var parentView: ViewGroup? = parent as? ViewGroup
    while (parentView != null) {
        val toolbar = parentView.findViewById<View>(toolbarId)
        if (toolbar != null) {
            toolbar.doOnPreDraw {
                //get toolbar height and add it to padding
                val toolbarHeight = toolbar.height
                val statusHeight = ViewCompat.getRootWindowInsets(this)
                        ?.getInsets(WindowInsetsCompat.Type.systemBars())?.top ?: 0
                updatePadding(top = paddingTop + statusHeight + toolbarHeight)
            }

            break
        }

        parentView = parentView.parent as? ViewGroup
    }
}

/**
 * Takes in the layout id you provide and uses its height to apply margin to the view this
 * attribute or function is called on. This also takes into account the inset height as well.
 */
@BindingAdapter("applyToolbarInsetMargin")
fun View.applyToolbarInsetMargin(@IdRes toolbarId: Int) {
    var parentView: ViewGroup? = parent as? ViewGroup
    while (parentView != null) {
        val toolbar = parentView.findViewById<View>(toolbarId)
        if (toolbar != null) {
            toolbar.doOnPreDraw {
                //get toolbar height and add it to padding
                val toolbarHeight = toolbar.height
                val statusHeight = ViewCompat.getRootWindowInsets(this)
                        ?.getInsets(WindowInsetsCompat.Type.systemBars())?.top ?: 0
                setMarginTop(marginTop + statusHeight + toolbarHeight)
            }

            break
        }

        parentView = parentView.parent as? ViewGroup
    }
}

/**
 * Applies padding that matches the height of the top inset to the top of this  view. The boolean is required for
 * databound attributes, but should always be true and this function will do nothing if false is passed.
 */
@BindingAdapter("applyStatusInsetPadding")
fun View.applyStatusInsetPadding(applyInset: Boolean) {
    if (!applyInset) {
        return
    }

    doOnAttach {
        val statusHeight = ViewCompat.getRootWindowInsets(this)
                ?.getInsets(WindowInsetsCompat.Type.systemBars())?.top ?: 0
        updatePadding(top = paddingTop + statusHeight)
    }
}

/**
 * Extension/Binding function for setting padding vertical based on a resource id.
 *
 * @param paddingVerticalResId updates paddingVertical of the view
 */
@BindingAdapter("paddingVerticalResId")
fun View.setPaddingVertical(@DimenRes paddingVerticalResId: Int) {
    if (paddingVerticalResId != 0 && paddingVerticalResId != Int.MIN_VALUE) {
        try {
            val paddingVertical = resources.getDimension(paddingVerticalResId).toInt()
            updatePadding(top = paddingVertical, bottom = paddingVertical)
        } catch (e: Resources.NotFoundException) {
            // do nothing
        }
    }
}

/**
 * Extension/Binding function for setting padding left based on a resource id.
 *
 * @param resId updates paddingLeft of the view
 */
@BindingAdapter("paddingLeftResId")
fun View.setPaddingLeftResId(@DimenRes resId: Int) {
    if (resId != 0) {
        val paddingLeft = resources.getDimension(resId).toInt()
        updatePadding(left = paddingLeft)
    }
}

/**
 * Extension/Binding function for setting padding right based on a resource id.
 *
 * @param resId updates paddingRight of the view
 */
@BindingAdapter("paddingRightResId")
fun View.setPaddingRightResId(@DimenRes resId: Int) {
    if (resId != 0) {
        val paddingRight = resources.getDimension(resId).toInt()
        updatePadding(right = paddingRight)
    }
}

/**
 * Extension/Binding function for setting padding bottom based on a resource id.
 *
 * @param resId updates paddingBottom of the view
 */
@BindingAdapter("paddingBottomResId")
fun View.setPaddingBottomResId(@DimenRes resId: Int) {
    if (resId != 0) {
        val paddingBottom = resources.getDimension(resId).toInt()
        updatePadding(bottom = paddingBottom)
    }
}

/**
 * Extension/Binding function for setting padding top based on a resource id.
 *
 * @param resId updates paddingTop of the view
 */
@BindingAdapter("paddingTopResId")
fun View.setPaddingTopResId(@DimenRes resId: Int) {
    if (resId != 0) {
        val paddingTop = resources.getDimension(resId).toInt()
        updatePadding(top = paddingTop)
    }
}

/**
 * Applies margin that matches the height of the top inset to the top of this view. The boolean is required for
 * databound attributes, but should always be true and this function will do nothing if false is passed.
 */
@BindingAdapter("applyStatusInsetMargin")
fun View.applyStatusInsetMargin(applyInset: Boolean) {
    if (!applyInset) {
        return
    }

    doOnAttach {
        val statusHeight = ViewCompat.getRootWindowInsets(this)
                ?.getInsets(WindowInsetsCompat.Type.systemBars())?.top ?: 0
        setMarginTop(marginTop + statusHeight)
    }
}

/**
 * Applies [margin] as a horizontal margin on this view.
 */
@BindingAdapter("horizontalMargin")
fun View.horizontalMargin(margin: Int) = updateLayoutParams<ViewGroup.MarginLayoutParams> {
    rightMargin = margin
    leftMargin = margin
}

/**
 * Applies [margin] as a bottom margin on this view.
 */
@BindingAdapter("bottomMargin")
fun View.bottomMargin(margin: Int) = setMarginBottom(margin)

/**
 * Applies [margin] as a top margin on this view.
 */
@BindingAdapter("topMargin")
fun View.topMargin(margin: Int) = setMarginTop(margin)

/**
 * If the view's parent is a View, use the height to changes the height of the view to
 * the specified percentage. Otherwise, use the display's height to calculate the height percent.
 * NOTE: This adapter should largely only be used if the view is inside a RecyclerView.
 */
@BindingAdapter("recyclerHeightPercent")
fun View.applyParentOrWindowHeightPercentage(percentage: Float) {
    doOnPreDraw {
        val height = (it.parent as? View)?.height ?: resources.displayMetrics.heightPixels
        setHeight((height.toFloat() * percentage).toInt())
    }
}

/**
 * Define the role of your view. This will be read immediately after the description or label
 * of the view and before any action. For example, providing the String "Button" to a TextView that
 * has a click listener would read like this: "{textview label}, Button, Double tap to activate"
 *
 * This should only be used when you are using a View that may not have a role defined or are using it differently than intended.
 * For example, you should not use this for MaterialButton views or CheckBoxes as the system provides those roles automatically.
 *
 * @param roleLabel the String Resource you want read as your role.
 */
@BindingAdapter("accessibilityRole")
fun View.setViewRole(roleLabel: Int?) {
    roleLabel?.let {
        try {
            setViewRole(resources.getString(roleLabel))
        } catch (e: Resources.NotFoundException) {
            // do nothing
        }
    }
}

/**
 * Define the role of your view. This will be read immediately after the description or label
 * of the view and before any action. For example, providing the String "Button" to a TextView that
 * has a click listener would read like this: "{textview label}, Button, Double tap to activate"
 *
 * This should only be used when you are using a View that may not have a role defined or are using it differently than intended.
 * For example, you should not use this for MaterialButton views or CheckBoxes as the system provides those roles automatically.
 *
 * @param roleLabel the String you want read as your role.
 */
@BindingAdapter("accessibilityRole")
fun View.setViewRole(roleLabel: String?) {
    setViewRole(roleLabel, false)
}

/**
 * Define the role of your view. This will be read immediately after the description or label
 * of the view and before any action. For example, providing the String "Button" to a TextView that
 * has a click listener would read like this: "{textview label}, Button, Double tap to activate"
 *
 * This should only be used when you are using a View that may not have a role defined or are using it differently than intended.
 * For example, you should not use this for MaterialButton views or CheckBoxes as the system provides those roles automatically.
 *
 * @param roleLabel the String you want read as your role.
 * @param hideAccessibilityRole when [true] sets this accessibility role to nothing.
 *          Can be used to conditionally set an accessibility role for views.
 *          ex. Views that may / may not be clickable
 */
@BindingAdapter("accessibilityRole", "hideAccessibilityRole", requireAll = true)
fun View.setViewRole(accessibilityRole: String?, hideAccessibilityRole: Boolean?) {
    ViewCompat.setAccessibilityDelegate(
            this,
            object : AccessibilityDelegateCompat() {

                override fun onInitializeAccessibilityNodeInfo(
                        v: View,
                        info: AccessibilityNodeInfoCompat
                ) {
                    super.onInitializeAccessibilityNodeInfo(v, info)
                    info.roleDescription = if (hideAccessibilityRole.getOrFalse()) {
                        null
                    } else {
                        accessibilityRole
                    }
                }
            }
    )
}

/**
 * Binding adapter to bind a content description so that it can be programatically changed.
 * This method handles consecutive digits to ensure the numbers are readout individually rather than
 * as thousands, millions etc
 *
 * @param description - String Resource you want to be read as your View's description.
 */
@BindingAdapter("digitContentDescription")
fun View.bindDigitContentDescription(description: String?) {
    bindDigitContentDescription(description, null)
}

/**
 * Binding adapter to bind a content description so that it can be programatically changed.
 * This method handles consecutive digits to ensure the numbers are readout individually rather than
 * as thousands, millions etc
 *
 * @param description - String Resource you want to be read as your View's description.
 * @param accessibilityRole - String Resource you want read as your role.
 */
@BindingAdapter("digitContentDescription", "accessibilityRole", requireAll = true)
fun View.bindDigitContentDescription(description: String?, accessibilityRole: String?) {
    if (description.isNullOrEmpty()) {
        //if we some how landed here only for accessibility tag and not digitalContent, jump directly to that.
        setViewRole(accessibilityRole, false)
        return
    }

    ViewCompat.setAccessibilityDelegate(
            this,
            object : AccessibilityDelegateCompat() {
                override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfoCompat) {
                    super.onInitializeAccessibilityNodeInfo(host, info)
                    description.let {
                        buildString {
                            var lastCharDigit = false
                            it.forEach { descChar ->
                                val isDigit = descChar.isDigit()
                                if (lastCharDigit && isDigit) {
                                    append(" ")
                                }
                                append(descChar)
                                lastCharDigit = isDigit
                            }
                        }.apply {
                            info.contentDescription = this
                            info.text = this
                            if (!accessibilityRole.isNullOrEmpty()) {
                                host.setViewRole(accessibilityRole)
                            }
                        }
                    }
                }
            }
    )
}

/**
 * Binding adapter to dynamically set the importance of this view for accessibility.
 */
@BindingAdapter("android:importantForAccessibility")
fun View.setImportantForAccessibility(isImportant: Boolean) {
    this.importantForAccessibility = if (isImportant) {
        View.IMPORTANT_FOR_ACCESSIBILITY_YES
    } else {
        View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }
}

/**
 * Binding adapter to bind a selectable item background to the foreground of the view
 * if [shouldAnimate] is true
 *
 * @param shouldAnimate - boolean to determine if the view should animate on click
 */
@BindingAdapter("clickAnimation")
fun View.bindSelectableForeground(shouldAnimate: Boolean?) {
    if (shouldAnimate == true) {
        val typeValue = TypedValue()
        context.theme.resolveAttribute(android.R.attr.selectableItemBackground, typeValue, true)
        foreground = ContextCompat.getDrawable(context, typeValue.resourceId)
    }
}

/**
 * Binding adapter to bind a content description so that it can be programmatically changed.
 *
 * @param description - String Resource you want to be read as your View's description.
 */
@BindingAdapter("android:contentDescription")
fun View.bindContentDescription(@StringRes description: Int?) {
    description?.let {
        try {
            contentDescription = resources.getString(description)
        } catch (e: Resources.NotFoundException) {
            // do nothing
        }
    }
}

/**
 * Binding adapter to bind a content description so that it can be programmatically changed.
 *
 * @param description - what you want to be read as your View's description.
 */
@BindingAdapter("android:contentDescription")
fun View.bindContentDescription(description: String?) {
    description?.let {
        contentDescription = description
    }
}

/**
 * Binding adapter to set content description for numeric string so it will read digit by digit.
 *
 * @param numericString = String Resource containing the numbers
 */
@BindingAdapter("numericContentDescription")
fun View.setNumericContentDescription(numericString: String?) {
    if (numericString != null) {
        contentDescription = numericString.separateEachCharacter()
    }
}

/**
 * Binding adapter to bind visibility of the view to the IME show/hiding
 *
 * @param visibility - view visibility when IME is showing (GONE, VISIBLE, INVISIBLE)
 */
@BindingAdapter("visibilityWithIME")
fun View.visibilityWithIME(visibility: Int) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        view.visibility = getVisibilityForIME(visibility, insets.isVisible(WindowInsetsCompat.Type.ime()))
        insets
    }
}

/**
 * Binding adapter to bind visibility of the view to the IME show/hiding
 *
 * This can be used instead of [visibilityWithIME] when the OnApplyWindowInsetsListener can't be
 * used. An example of this would be inside of bottom sheets because the bottom sheet consumes the
 * inset changes.
 *
 * @param visibility - view visibility when IME is showing (GONE, VISIBLE, INVISIBLE)
 */
@BindingAdapter("visibilityWithGlobalIME")
fun View.visibilityWithGlobalIME(visibility: Int) {
    var wasImeVisible = ViewCompat.getRootWindowInsets(this)
            ?.isVisible(WindowInsetsCompat.Type.ime()) == true
    this.visibility = getVisibilityForIME(visibility, wasImeVisible)

    viewTreeObserver.addOnGlobalLayoutListener {
        val isImeVisible = ViewCompat.getRootWindowInsets(this)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true

        // check if this was an IME layout change
        if (isImeVisible != wasImeVisible) {
            this.visibility = getVisibilityForIME(visibility, isImeVisible)
            wasImeVisible = isImeVisible
        }
    }
}

/**
 * Get the visibility that should be set based on the default visibility and current IME state
 */
 fun isVisibleWithIme(visibleWhenImeShown: Boolean, isImeVisible: Boolean): Boolean =
        if (isImeVisible) {
            visibleWhenImeShown
        } else {
            !visibleWhenImeShown
        }

private fun getVisibilityForIME(visibility: Int, isImeVisible: Boolean): Int =
        if (isImeVisible) {
            visibility
        } else {
            when (visibility) {
                View.VISIBLE -> View.GONE
                else -> View.VISIBLE
            }
        }

/**
 * Allows the View to be dragged around on the screen by the user within
 * the bounds of its parent view.
 */
@BindingAdapter("allowDraggable")
fun View.setDraggable(draggable: Boolean) {
    if (!draggable) {
        setOnTouchListener(null)
        return
    }

    var lastAction: Int? = null
    var initialX = 0.0f
    var initialY = 0.0f
    var initialTouchX = 0f
    var initialTouchY = 0f

    setOnTouchListener { v, event ->
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                initialX = v.x
                initialY = v.y
                initialTouchX = event.rawX
                initialTouchY = event.rawY

                lastAction = event.action
                true
            }

            MotionEvent.ACTION_UP -> {
                //check if we are clicking, so user can action with on click.
                if (lastAction == MotionEvent.ACTION_DOWN) {
                    performClick()
                }
                lastAction = event.action
                true
            }

            MotionEvent.ACTION_MOVE -> {
                //Calculate the X and Y coordinates of the view
                var calculatedX = initialX + (event.rawX - initialTouchX)
                var calculatedY = initialY + (event.rawY - initialTouchY)
                (v.parent as? View)?.let {
                    //ensure the view can't be dragged too far to the beginning or top
                    calculatedX = calculatedX.coerceAtLeast(it.x)
                    calculatedY = calculatedY.coerceAtLeast(it.y)

                    //ensure the view can't be dragged outside of parents bounds
                    if ((it.right - v.width) < calculatedX) {
                        calculatedX = (it.right - v.width).toFloat()
                    }

                    if ((it.bottom - v.height) < calculatedY) {
                        calculatedY = (it.bottom - v.height).toFloat()
                    }
                }

                v.x = calculatedX
                v.y = calculatedY

                lastAction = event.action
                true
            }

            else -> {
                lastAction = event.action
                false
            }
        }
    }
}

/**
 * Extension function for applying bottom padding to the view when the IME is visible.
 * Restores the default bottom padding if provided.
 *
 * @param defaultPadding - the default bottom padding of the view if IME is not visible in density pixels (dp)
 */
fun View.applyIMEListener(@Dimension(unit = Dimension.DP) defaultPadding: Float = 0f) {
    var wasImeVisible = false
    //Convert default padding from DP to PX.
    val defaultPaddingPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            defaultPadding,
            resources.displayMetrics
    )

    ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
        val imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())

        //Only update padding if the IME visibility has changed.
        if (wasImeVisible != imeVisible) {
            val adjustedPadding = if (imeVisible) {
                //Adjust IME to exclude the navigation bar.
                insets.getInsets(WindowInsetsCompat.Type.ime()).bottom - insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            } else {
                defaultPaddingPx.toInt()
            }
            this.updatePadding(bottom = adjustedPadding)
            wasImeVisible = imeVisible
        }
        insets
    }
}

/**
 * Extension function that listens to when a keyboard is opened/closed.

 * @param imeVisibilityCallback - optional callback to notify if the IME is shown or not.
 */
fun View.applyIMECallback(
        imeVisibilityCallback: ((visible: Boolean) -> Unit)
) {
    doOnLayout {
        var wasImeVisible = ViewCompat.getRootWindowInsets(this)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        viewTreeObserver.addOnGlobalLayoutListener {
            val insets = ViewCompat.getRootWindowInsets(this)
            val isImeVisible = insets?.isVisible(WindowInsetsCompat.Type.ime()) == true

            // check if this was an IME layout change
            if (isImeVisible != wasImeVisible) {
                wasImeVisible = isImeVisible
                imeVisibilityCallback.invoke(isImeVisible)
            }
        }
    }
}

/**
 * Overloads [applyIMEListener] to allow using DimenRes instead of dp.
 *
 * @param defaultBottomPadding - the dimension resource associated to the desired dp value
 */
fun View.applyIMEListener(@DimenRes defaultBottomPadding: Int) {
    val dimen = try {
        resources.getDimension(defaultBottomPadding)
    } catch (e: Resources.NotFoundException) {
        0f
    }
    applyIMEListener(dimen)
}

/**
 * Extension function for easy applying height
 */
fun View.setHeight(value: Int) = updateLayoutParams<ViewGroup.LayoutParams> {
    height = value
}

/**
 * Extension function for easy applying margins to top
 */
fun View.setMarginTop(value: Int) = updateLayoutParams<ViewGroup.MarginLayoutParams> {
    topMargin = value
}

/**
 * Extension function for easy applying margins to Right
 */
fun View.setMarginRight(value: Int) = updateLayoutParams<ViewGroup.MarginLayoutParams> {
    rightMargin = value
}

/**
 * Extension function for easy applying margins to Left
 */
fun View.setMarginLeft(value: Int) = updateLayoutParams<ViewGroup.MarginLayoutParams> {
    leftMargin = value
}

/**
 * Extension function for easy applying margins to Bottom
 */
fun View.setMarginBottom(value: Int) = updateLayoutParams<ViewGroup.MarginLayoutParams> {
    bottomMargin = value
}

/**
 * Extension function for fading in/out views
 *
 * @param alpha the target end alpha at the end of the animation
 * @param duration the duration (ms) of the fade
 * @param delayDuration the delay (ms) before starting animation
 * @param onComplete the lambda to execute on completion.
 */
fun View.fadeView(
        alpha: Float,
        duration: Int,
        delayDuration: Int = 0,
        onComplete: (View.() -> Unit)? = null
): ViewPropertyAnimator =
        animate()
                .alpha(alpha)
                .setStartDelay(delayDuration.toLong())
                .setDuration(duration.toLong())
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        super.onAnimationEnd(animation)
                        onComplete?.invoke(this@fadeView)
                    }
                })

/**
 * Allows to set content description for progress bar,
 * @param titleResId
 * @param formatResId
 * @param progress
 * @param maximum
 */
@BindingAdapter("adaTitle", "adaFormat", "adaProgressValue", "adaMaximumValue")
fun View.setContentDescription(titleResId: Int?, formatResId: Int, progress: Int, maximum: Int) {
    if (titleResId == null || titleResId == 0) {
        this.contentDescription = String.format(context.getString(formatResId), progress, maximum)
    } else {
        this.contentDescription = context.getString(titleResId).plus(String.format(context.getString(formatResId), progress, maximum))
    }
}

/**
 * Increase the click area of this view. This is handy when we need to increase the touch target of
 * a view for accessibility reasons, however, do be careful using this next to other views that
 * are also clickable. If both are clickable and are too close to one another, they could interfere
 * with one another.
 *
 * Usage in XML:
 * app:touchPadding="@{@dimen/space_medium}"
 */
@BindingAdapter("touchPadding")
fun View.increaseHitArea(touchPadding: Float) {
    // increase the hit area
    val increasedArea = touchPadding.toInt()
    this.absoluteTouchPadding(
            left = increasedArea,
            top = increasedArea,
            right = increasedArea,
            bottom = increasedArea
    )
}

/**
 * Increase the click area below the view.
 * See [increaseHitArea]
 *
 * Usage in XML:
 * app:touchPaddingBottom="@{@dimen/space_medium}"
 */
@BindingAdapter("touchPaddingBottom")
fun View.increaseBottomHitArea(touchPadding: Float) {
    this.absoluteTouchPadding(bottom = touchPadding.toInt())
}

private fun View.absoluteTouchPadding(
        left: Int = 0,
        top: Int = 0,
        right: Int = 0,
        bottom: Int = 0
) {
    val parent = parent as View
    parent.post {
        val rect = Rect()
        this.getHitRect(rect)
        rect.apply {
            this.left -= left
            this.top -= top
            this.right += right
            this.bottom += bottom
        }
        parent.touchDelegate = TouchDelegate(rect, this)
    }
}

/**
 * Takes a view and applies touch padding to it only if the height or width is less than
 * the required 44dp.
 */
@BindingAdapter("applyMinTouchTarget")
fun View.applyMinTouchTarget(apply: Boolean) {
    if (!apply) {
        return
    }

    // increase the hit area
    val parent = parent as View
    parent.post {
        //dp, to px value
        val minTouchSize = 44 * context.resources.displayMetrics.density
        val rect = Rect()
        getHitRect(rect)
        val remainingHeight = minTouchSize - (rect.bottom - rect.top)
        val remainingWidth = minTouchSize - (rect.right - rect.left)

        if (remainingHeight > 0) {
            //height is less than 44
            rect.top -= (remainingHeight / 2).toInt()
            rect.bottom += (remainingHeight / 2).toInt()
        }

        if (remainingWidth > 0) {
            //width is less than 44
            rect.left -= (remainingWidth / 2).toInt()
            rect.right += (remainingWidth / 2).toInt()
        }
        parent.touchDelegate = TouchDelegate(rect, this)
    }
}

/**
 * Binding adapter and extension function for setting a Section Content Description.
 * This is particularly helpful to assign to a view so that you can read out the section information
 * before the section is entered into.
 */
@BindingAdapter("sectionContentDescription")
fun View.setSectionContentDescription(sectionDescription: String?) {
    ViewCompat.setAccessibilityDelegate(
            this,
            object : AccessibilityDelegateCompat() {
                override fun onInitializeAccessibilityNodeInfo(
                        v: View,
                        info: AccessibilityNodeInfoCompat
                ) {
                    super.onInitializeAccessibilityNodeInfo(v, info)
                    info.text = sectionDescription
                }
            }
    )
}

/**
 * This method converts the view from a dialog into a Bitmap
 */
fun View.getScreenShotFromView(dialog: Dialog?, callback: (Bitmap) -> Unit) {
    val bitmap = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.ARGB_8888)
    val locationOfViewInWindow = IntArray(2)
    this.getLocationInWindow(locationOfViewInWindow)
    try {
        dialog?.window?.let {
            PixelCopy.request(
                    it,
                    Rect(
                            locationOfViewInWindow[0],
                            locationOfViewInWindow[1],
                            locationOfViewInWindow[0] + this.width,
                            locationOfViewInWindow[1] + this.height
                    ),
                    bitmap,
                    {
                        callback(bitmap)
                    },
                    Handler(Looper.getMainLooper())
            )
        }
    } catch (e: IllegalArgumentException) {
        // Do nothing
    }
}

/**
 * Binding adapter - allows to set the marginStart
 */
@BindingAdapter("layoutMarginStart")
fun View.setLayoutMarginStart(dimen: Float) {
    updateLayoutParams<ViewGroup.MarginLayoutParams> {
        marginStart = dimen.toInt()
    }
}

/**
 * Binding adapter - allows to set the marginEnd
 */
@BindingAdapter("layoutMarginEnd")
fun View.setLayoutMarginEnd(dimen: Float) {
    updateLayoutParams<ViewGroup.MarginLayoutParams> {
        marginEnd = dimen.toInt()
    }
}

/**
 * Binding adapter - allows to set the marginBottom
 */
@BindingAdapter("layoutMarginBottom")
fun View.setLayoutBottomMargin(marginBottom: Float) {
    updateLayoutParams<ViewGroup.MarginLayoutParams> {
        bottomMargin = marginBottom.toInt()
    }
}

/**
 * Binding adapter - allows to set the marginTop from a resource id
 */
@BindingAdapter("android:layout_marginTop")
fun View.setMarginResourceTop(@DimenRes resId: Int) {
    if (resId != 0) {
        setMarginTop(resources.getDimension(resId).toInt())
    }
}

/**
 * Binding adapter - allows to set the marginLeft from a resource id
 */
@BindingAdapter("android:layout_marginLeft")
fun View.setMarginResourceLeft(@DimenRes resId: Int) {
    if (resId != 0) {
        setMarginLeft(resources.getDimension(resId).toInt())
    }
}

/**
 * Binding adapter - allows to set the marginRight from a resource id
 */
@BindingAdapter("android:layout_marginRight")
fun View.setMarginResourceRight(@DimenRes resId: Int) {
    if (resId != 0) {
        setMarginRight(resources.getDimension(resId).toInt())
    }
}

/**
 * Binding adapter - allows to set the marginBottom from a resource id
 */
@BindingAdapter("android:layout_marginBottom")
fun View.setMarginResourceBottom(@DimenRes resId: Int) {
    if (resId != 0) {
        setMarginBottom(resources.getDimension(resId).toInt())
    }
}

/**
 * Binding adapter - allows to set the height (adds padding already set)
 */
@BindingAdapter("layout_height")
fun View.setLayoutHeight(dimen: Float?) {
    dimen?.let {
        updateLayoutParams<ViewGroup.MarginLayoutParams> {
            height = dimen.toInt() + paddingBottom + paddingTop
        }
    }
}

/**
 * Binding adapter - allows to set the width (adds padding already set)
 */
@BindingAdapter("layout_width")
fun View.setLayoutWidth(dimen: Float?) {
    dimen?.let {
        updateLayoutParams<ViewGroup.MarginLayoutParams> {
            width = dimen.toInt() + paddingStart + paddingEnd
        }
    }
}

/**
 * Binding adapter for configuring a dialog's drag functionality. This view will be shown if it's
 * in a dialog and dragging is enabled. If dragging is requested to be disabled, this will hide the
 * view and find the [BottomSheetBehavior] to disable dragging.
 */
@BindingAdapter("isDialog", "disableDrag", requireAll = true)
fun View.configureDialogDrag(isDialog: Boolean, disableDrag: Boolean) {
    // show view for dialogs when dragging is enabled
    setVisibility(isDialog && !disableDrag)

    // find the BottomSheetBehavior in the view hierarchy to disable drag
    if (disableDrag) {
        var view: View? = this.parent as? View
        do {
            try {
                view?.let {
                    BottomSheetBehavior.from(it).isDraggable = false
                    view = null
                }
            } catch (e: Exception) {
                view = view?.parent as? View
                if (view == null || view?.id == android.R.id.content) {
                    // Should never happen - hit the content view and never found a BottomSheetBehavior
                    view = null
                }
            }
        } while (view != null)
    }
}

/**
 * Utility to quickly set the visibility of a view to gone via view.visible()
 */
fun View.setVisible() {
    visibility = View.VISIBLE
}

/**
 * Utility to quickly set the visibility of a view to gone via view.gone()
 */
fun View.setGone() {
    visibility = View.GONE
}

/**
 * Utility to quickly set the visibility of a view to invisible via view.invisible()
 */
fun View.setInvisible() {
    visibility = View.INVISIBLE
}

/**
 * Binding adapter enabling dynamic update of the view's content description.
 *
 * @param stringContentDescription - the content description
 * @param defaultContentDescription - the default content description if [stringContentDescription] is null or empty
 * @param announceOnChange - if talkback should announce when the content description has changed.
 */
@BindingAdapter("contentDescription", "defaultContentDescription", "announceDescriptionOnChange", requireAll = true)
fun View.contentDescriptionWithDefault(
        stringContentDescription: String?,
        defaultContentDescription: String,
        announceOnChange: Boolean
) {
    val description = if (stringContentDescription.isNullOrEmpty()) {
        defaultContentDescription
    } else {
        stringContentDescription
    }
    if (announceOnChange && description != contentDescription) {
        announceForAccessibility(description)
    }
    contentDescription = description
}

/**
 * Function used to programmatically set the halfExpandedRatio for the bottom sheet using two
 * different sets of floats via the [BottomSheetBehavior] of the view. The float value that is
 * set is determined by the boolean value.
 *
 * NOTE: View should be a child of a Coordinator Layout to avoid possible exception thrown.
 *
 * @param defaultHalfExpandedRatio - default float value for the ratio
 * @param specialHalfExpandedRatio - secoundary float value for the ration
 * @param useSpecialRatio - boolean use to determine which float to assign
 */
@BindingAdapter("defaultHalfExpandedRatio", "specialHalfExpandedRatio", "useSpecialRatio")
fun ConstraintLayout.setBottomSheetRatio(
    defaultHalfExpandedRatio: Float,
    specialHalfExpandedRatio: Float,
    useSpecialRatio: Boolean
) {
    try {
        val behavior = BottomSheetBehavior.from<ConstraintLayout>(this)
        if (useSpecialRatio) {
            behavior.halfExpandedRatio = specialHalfExpandedRatio
        } else {
            behavior.halfExpandedRatio = defaultHalfExpandedRatio
        }
    } catch (illegalArgument: IllegalArgumentException) {
        TLogger.d(
            "BottomSheetBehavior",
            "halfExpandedRatio could not be set. View was not a child of a Coordinator layout. ${illegalArgument.message}"
        )
    }
}

/**
 * Fades in the view by setting its alpha to 1 over a specified duration.
 */
fun View.fadeIn(duration: Long) {
    alpha = 0f
    visibility = View.VISIBLE
    animate().alpha(1f).setDuration(duration).setListener(null).start()
}

/**
 * Fades out the view by setting its alpha to 0 over a specified duration.
 * Once the animation ends, the view's visibility is set to GONE.
 */
fun View.fadeOut(duration: Long) {
    animate().alpha(0f).setDuration(duration)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    visibility = View.GONE
                }
            }).start()
}

/**
 * Measures a view's height. Sets visibility to [View.INVISIBLE] to measure before displaying it.
 */
fun View.getMeasuredViewHeight(): Int {
    visibility = View.INVISIBLE
    measure(
            View.MeasureSpec.makeMeasureSpec(width, height),
            View.MeasureSpec.UNSPECIFIED
    )
    return measuredHeight
}
