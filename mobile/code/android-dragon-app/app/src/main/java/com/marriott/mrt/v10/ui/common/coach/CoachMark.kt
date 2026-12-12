package com.marriott.mrt.v10.ui.common.coach

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.os.Build
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.marriott.components.canvas.CanvasView
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.mrt.R

/**
 * CoachMark Chain builder function. Example use:
 *
 * coachMarkChain {
 *      addToChain(coachMark1)
 *      addToChain(coachMark2)
 *      addToChain(coachMark3)
 *      chainDismissListener {}
 * }.showChain()
 */
fun coachMarkChain(func: CoachMarkChain.() -> Unit) = CoachMarkChain().apply(func)

class CoachMarkChain internal constructor() {
    private val coachMarks = mutableListOf<CoachMark>()
    private var chainDismissListener: (() -> Unit)? = null

    /**
     * Called when the chain is completed or ended in any way.
     */
    fun chainDismissListener(chainDismiss: () -> Unit) {
        this.chainDismissListener = chainDismiss
    }

    /**
     * Add coachmark to the chain.
     */
    fun addToChain(mark: CoachMark) {
        coachMarks.add(mark)
    }

    fun showChain() {
        coachMarks.forEachIndexed { index, coachMark ->
            val localActionListener = coachMark.getActionListener()
            val localDismissListener = coachMark.getDismissListener()
            coachMark.actionListener {
                //invoke listener set for specific coach mark if provided.
                val result = localActionListener?.invoke() != false

                //show next if there is a next, if not call chain dismiss
                if (index + 1 == coachMarks.size) {
                    //this is the last one, call chain dismiss/end listener
                    chainDismissListener?.invoke()
                } else {
                    //show the next coach mark in the chain.
                    coachMarks[index + 1].show()
                }
                result
            }

            /*
            If the user dismisses a specific coach mark it kills the chain.
             */
            coachMark.dismissListener {
                //invoke listener set for specific coach mark if provided.
                localDismissListener?.invoke()
                //invoke entire chain dismiss/ending listener
                chainDismissListener?.invoke()
            }
        }

        coachMarks[0].show()
    }
}

/**
 * Coach Mark builder function. Example use:
 *
 * coachMark {
 *      anchorView(R.id.show_pop_up_window_button)
 *      activity(getActivity())
 *      title("Demo Coach Mark")
 *      body("Some sort of body that is describing how to use a feature to the user")
 *      actionButton("next")
 *      actionListener {}
 *      dismissListener {}
 * }.show()
 */
fun coachMark(func: CoachMark.() -> Unit) = CoachMark().apply(func)
class CoachMark internal constructor() {

    companion object {
        private const val MAX_RGB = 255
        private const val DEFAULT_ALPHA = .5F
    }

    private var anchorView: View? = null
    private var anchorViewId: Int? = null
    private var title: String? = null
    private var titleId: Int? = null
    private var body: String? = null
    private var bodyId: Int? = null
    private var action: String? = null
    private var actionId: Int? = null
    private var includeOverlay: Boolean = true
    private var overlayRadius: Float = 0f
    private var dismissListener: (() -> Unit)? = null
    private var actionListener: (() -> Boolean)? = null
    private var forceAlignGravity: Int? = null

    //for local use, computed during use.
    private var computedAnchorTop: Int = 0
    private var computedAnchorLeft: Int = 0
    private var computedRootView: ViewGroup? = null
    private var computedScreenHeight: Int = 0

    /**
     * Activity/Fragment root view to host the coach mark
     */
    fun activity(activity: Activity?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            computedScreenHeight =
                    activity?.windowManager?.currentWindowMetrics?.bounds?.height() ?: 0
        } else {
            val metrics = DisplayMetrics()
            activity?.windowManager?.defaultDisplay?.getRealMetrics(metrics)
            computedScreenHeight = metrics.heightPixels
        }

        computedRootView = activity?.window?.decorView as? ViewGroup
    }

    /**
     * The view that we want the coach mark to point at.
     */
    fun anchorView(@IdRes viewId: Int) {
        anchorViewId = viewId
    }

    /**
     * The view that we want the coach mark to point at.
     */
    fun anchorView(view: View) {
        anchorView = view
    }

    /**
     * the title to display on the coach mark
     */
    fun title(@StringRes resource: Int) {
        titleId = resource
    }

    /**
     * the title to display on the coach mark
     */
    fun title(title: String) {
        this.title = title
    }

    /**
     * the body to display on the coach mark
     */
    fun body(@StringRes resource: Int) {
        bodyId = resource
    }

    /**
     * the body to display on the coach mark
     */
    fun body(body: String) {
        this.body = body
    }

    /**
     * Indicates whether the background overlay should be drown. Defaults to true.
     */
    fun includeOverlay(includeOverlay: Boolean) {
        this.includeOverlay = includeOverlay
    }

    /**
     * The radius of the cutout in pixels. When the overlay is drawn around a view
     * it will try to detect corner radius for views that support it, but if custom shapes
     * are provided these cannot be detected and a radius must be manually provided.
     *
     * If none provided this will default to 0 if the view doesn't support Corner Radius.
     */
    fun overlayCutOutRadius(radius: Float) {
        this.overlayRadius = radius
    }

    /**
     * the action button to display on the coach mark
     */
    fun actionButton(@StringRes resource: Int) {
        actionId = resource
    }

    /**
     * the action button to display on the coach mark
     */
    fun actionButton(action: String) {
        this.action = action
    }

    /**
     * The Dismiss Listener that will be triggered whenever the coach mark is dismissed.
     * This will not be called if the coach mark is dismissed due to the action button click.
     * Only close icon and tapping outside of view
     */
    fun dismissListener(onDismiss: () -> Unit) {
        this.dismissListener = onDismiss
    }

    /**
     * Returns the dismiss listener already set. Useful when creating chains.
     */
    fun getDismissListener() = this.dismissListener

    /**
     * The action listener that will be triggered when the action button is clicked on the
     * coach mark.
     *
     * Return true if the action click should dismiss the coach mark, false if not.
     */
    fun actionListener(onAction: () -> Boolean) {
        this.actionListener = onAction
    }

    /**
     * Returns the action listener already set. Useful when creating chains.
     */
    fun getActionListener() = this.actionListener

    /**
     * This function forcefully sets alignment of coach mark to the Gravity.TOP or Gravity.BOTTOM
     * based on the value passed. Default value is null, which aligns the coach mark based on the
     * space available either above or below the anchor view.
     * Note: Only set this property if you are pretty sure that there is sufficient space available
     * to display the coach mark based on the gravity value passed.
     */
    fun forceAlignGravity(gravity: Int) {
        this.forceAlignGravity = gravity
    }

    /**
     * Show the coach mark with the provided arguments.
     */
    fun show() {
        if (computedRootView == null) {
            return //don't proceed if computed view isn't valid.
        }

        anchorView = (anchorView ?: computedRootView?.findViewById(anchorViewId!!))
                ?: return // maybe the view is off screen and no longer able to be found.

        anchorView!!.computeAnchorLocation()

        val overlayView = if (includeOverlay) {
            computedRootView!!.addOverlay(anchorView!!)
        } else {
            null
        }

        /*
        Inflate CoachMark
         */
        val inflater = LayoutInflater.from(anchorView!!.context)
        val coachMarkView = inflater.inflate(
                R.layout.platform_default_coach_mark_layout,
                computedRootView,
                false
        )

        /*
        Set up sizes and anchor points for popup
         */
        val popupWidth = LinearLayout.LayoutParams.MATCH_PARENT
        val popupHeight = LinearLayout.LayoutParams.WRAP_CONTENT
        val popupWindow = PopupWindow(coachMarkView, popupWidth, popupHeight, true)

        val popupGravity = anchorView!!.gravity(computedScreenHeight)

        /*
        Setup views within Coach Mark
         */
        coachMarkView.setupCoachMarkViews(popupWindow, popupGravity, overlayView)

        /*
        Display pop up window
         */
        popupWindow.showAtLocation(
                computedRootView,
                popupGravity,
                0,
                anchorView!!.yAnchor(computedScreenHeight)
        )
        popupWindow.setOnDismissListener {
            dismissListener?.invoke()
            computedRootView?.removeOverlay(overlayView)
        }
    }

    private fun View.setupCoachMarkViews(
            popupWindow: PopupWindow,
            popupGravity: Int,
            overlayView: View?
    ) {
        val topArrow = findViewById<View>(R.id.coach_mark_arrow_top)
        val bottomArrow = findViewById<View>(R.id.coach_mark_arrow_bottom)
        val closeButton = findViewById<View>(R.id.close_default_coach_mark)
        val actionButton = findViewById<TextView>(R.id.button_default_coach_mark)
        val titleTextView = findViewById<TextView>(R.id.title_default_coach_mark)
        val bodyTextView = findViewById<TextView>(R.id.body_default_coach_mark)

        /*
        Set up Strings
         */
        val titleString = title ?: computedRootView!!.resources.getString(titleId!!)
        val bodyString = body ?: bodyId?.let { id -> computedRootView!!.resources.getString(id) }
        val actionString =
                action ?: actionId?.let { id -> computedRootView!!.resources.getString(id) }

        /*
        Set up the arrow to point up or down and move it to center over anchor view
         */
        val arrowToUse = if (popupGravity == Gravity.BOTTOM) {
            //use bottom arrow
            topArrow.visibility = View.INVISIBLE
            bottomArrow
        } else {
            //use top arrow
            bottomArrow.visibility = View.INVISIBLE
            topArrow
        }
        val anchorX = anchorView?.xAnchor() ?: 0
        val screenCenter = (computedRootView!!.width / 2)
        val translation = anchorX - screenCenter
        /*
        Move Arrow to center over anchor
         */
        arrowToUse.translationX = translation.toFloat()

        /*
        Assign listeners and text values to Views
         */
        closeButton.setOnClickListener {
            popupWindow.dismiss()
        }

        actionButton.setOnClickListener {
            if (actionListener?.invoke() != false) {
                dismissListener = null //to prevent dismiss listener from being called.
                popupWindow.dismiss()
                computedRootView?.removeOverlay(overlayView)
            }
        }

        titleTextView.text = titleString
        bodyTextView.setTextWithVisibility(bodyString)
        actionButton.setTextWithVisibility(actionString)
    }

    private fun View.computeAnchorLocation() {
        val anchorLocation = IntArray(2)
        getLocationOnScreen(anchorLocation)
        computedAnchorTop = anchorLocation[1]
        computedAnchorLeft = anchorLocation[0]
    }

    private fun View.gravity(screenHeight: Int): Int {
        val bottom = height + computedAnchorTop
        val bottomSpace = screenHeight - bottom

        return when {
            forceAlignGravity?.equals(Gravity.BOTTOM) == true -> {
                //Intentionally made as separate case. Don't combine with else condition
                Gravity.TOP
            }

            forceAlignGravity?.equals(Gravity.TOP) == true ||
            computedAnchorTop > bottomSpace -> {
                //more space at top than bottom
                Gravity.BOTTOM
            }

            else -> {
                //more space at bottom than top
                Gravity.TOP
            }
        }
    }

    private fun View.yAnchor(screenHeight: Int): Int {
        val bottom = height + computedAnchorTop
        val bottomSpace = screenHeight - bottom

        return when {
            forceAlignGravity?.equals(Gravity.BOTTOM) == true -> {
                //Intentionally made as separate case. Don't combine with else condition
                bottom
            }

            forceAlignGravity?.equals(Gravity.TOP) == true ||
                    computedAnchorTop > bottomSpace -> {
                //more space at top than bottom
                screenHeight - computedAnchorTop
            }

            else -> {
                //more space at bottom than top
                bottom
            }
        }
    }

    private fun View.xAnchor(): Int {
        return computedAnchorLeft + (width / 2)
    }

    private fun ViewGroup.addOverlay(anchor: View): View {
        val overlayView = CanvasView(context) {
            drawOverlay(anchor)
        }.apply {
            layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent))
        }
        overlayView.measure(
                View.MeasureSpec.makeMeasureSpec(this.width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(this.height, View.MeasureSpec.EXACTLY)
        )
        overlayView.layout(0, 0, this.width, this.height)

        overlay.add(overlayView)

        return overlayView
    }

    private fun ViewGroup.removeOverlay(toRemove: View?) {
        toRemove?.let {
            overlay.remove(it)
        }
    }

    private fun Canvas.drawOverlay(anchor: View) {
        val bgPaint = Paint().apply {
            color = ContextCompat.getColor(anchor.context, R.color.neutral_00)
            alpha = (MAX_RGB * DEFAULT_ALPHA).toInt()
        }
        drawPaint(bgPaint)

        val rectPaint = Paint().apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        }

        var insetTop = 0
        var insetBottom = 0
        val cornerRadius = when (anchor) {
            is CardView -> {
                anchor.radius
            }

            is MaterialButton -> {
                insetTop = anchor.insetTop
                insetBottom = 0 - anchor.insetBottom
                anchor.cornerRadius.toFloat()
            }

            else -> overlayRadius
        }
        // Set rect centered in frame
        val rectRight = computedAnchorLeft.toFloat() + anchor.width
        val rectBottom = computedAnchorTop.toFloat() + anchor.height
        val rect = RectF(
                computedAnchorLeft.toFloat(),
                computedAnchorTop.toFloat() + insetTop,
                rectRight,
                rectBottom + insetBottom
        )

        drawRoundRect(
                rect,
                cornerRadius,
                cornerRadius,
                rectPaint
        )
    }
}
