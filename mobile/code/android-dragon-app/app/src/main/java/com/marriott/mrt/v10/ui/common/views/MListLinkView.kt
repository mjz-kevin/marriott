package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.content.res.Resources
import android.text.TextUtils
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.widget.TextViewCompat
import androidx.core.widget.TextViewCompat.AUTO_SIZE_TEXT_TYPE_NONE
import androidx.core.widget.TextViewCompat.AUTO_SIZE_TEXT_TYPE_UNIFORM
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.forceLayoutAllChildren
import com.marriott.components.view_extensions.getSafeString
import com.marriott.components.view_extensions.setDrawableWithVisibility
import com.marriott.components.view_extensions.setPaddingTopResId
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.PlatformLayoutMListLinkView10Binding

/**
 * This is a CompoundView for a link-list item which provide a callback mechanism when it is tapped on.
 *
 * https://marriott.invisionapp.com/d/main#/console/18791497/395095614/preview
 *
 *  Type1
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:headerOneText="Long Beach ,"
 * app:headerTwoText="USA" />
 *
 *  Type2
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:headerOneText="Current Location"
 * app:startImageIcon="@drawable/ic_nearby_10" />
 *
 *   Type3
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type3"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:headerOneText="Call Restaurant"
 * app:endImageIcon="@drawable/ico_call" />
 *
 *   Type4
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type4"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:headerOneText="Free Breakfast" />
 *
 *   Type5
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type5"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:headerOneText="Premium King, 1 King"
 * app:overlineText="Room Type" />
 *
 *   Type6
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type6"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:endImageIcon="@drawable/ico_call"
 * app:headerOneText="Member support"
 * app:textLabelText="USA &amp; Canada (800) 675-756" />
 *
 *   Type7
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type7"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:badgeCounterNumber="3"
 * app:headerOneText="Suite Nights"
 * app:overlineText="Awards" />
 *
 *   Type8
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type8"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:bodyText="Stay 75 nights/year."
 * app:headerOneText="Titanium Elite"
 * app:startImageIcon="@drawable/ico_spa" />
 *
 *   Type8A
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type8A"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:headerOneText="Fitness"
 * app:startImageIcon="@drawable/ico_spa" />
 *
 *   Type8B
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type8B"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:headerOneText="+1 (646) 640-3830"
 * app:startImageIcon="@drawable/ico_call" />
 *
 *   Type9
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * style="@style/MListLink.Type9"
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:badgeVisible="true"
 * app:headerOneText="My Requests" />
 *
 * <com.marriott.mrt.v10.ui.common.views.MListLinkView
 * android:layout_width="match_parent"
 * android:layout_height="wrap_content"
 * app:badgeCounterNumber="3"
 * app:badgeVisible="true"
 * app:bodyText="Body"
 * app:endImageIcon="@drawable/ic_arrow_right"
 * app:headerOneText="Header One"
 * app:headerTwoText="Header Two"
 * app:overlineText="Overline"
 * app:startImageIcon="@drawable/ico_spa"
 * app:textLabelText="Label"
 * app:horizontalDividerVisible="true"/>
 *
 *
 */
class MListLinkView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val tag = MListLinkView::class.simpleName
    private val binding: PlatformLayoutMListLinkView10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_list_link_view_10,
            this,
            true
    )

    private var startImageClickListener: OnStartImageClickListener? = null
    private var endImageClickListener: OnEndImageClickListener? = null

    private var defaultContentDescription: String? = null

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        setupAttributes(attrs)
        setListeners()
    }

    override fun setVisibility(visibility: Int) {
        val isGoneToVisible = this.visibility == View.GONE && visibility == View.VISIBLE
        super.setVisibility(visibility)
        /**
         * When the view goes from GONE to VISIBLE, the child view's measurements are
         * cached at 0dp so only the root view is remeasured. Forcing the children
         * to remeasure before remeasuring the root allows the ListLink to display
         * properly when the view changes visibility state.
         */
        if (isGoneToVisible) {
            post {
                this.forceLayoutAllChildren()
                requestLayout()
                invalidate()
            }
        }
    }

    /**
     * Reading attribute values from layout xml
     */
    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MListLinkView,
                    0,
                    0
            )
            try {
                // Extract custom attributes into member variables
                val overlineText = typedArray.getSafeString(R.styleable.MListLinkView_overlineText)
                val bodyText = typedArray.getSafeString(R.styleable.MListLinkView_bodyText)
                val headerOneText =
                        typedArray.getSafeString(R.styleable.MListLinkView_headerOneText)
                val headerTwoText =
                        typedArray.getSafeString(R.styleable.MListLinkView_headerTwoText)
                val badgeCounter =
                        when (
                            val count = typedArray.getInt(
                                    R.styleable.MListLinkView_badgeCounterNumber,
                                    Int.MIN_VALUE
                            )
                        ) {
                            Int.MIN_VALUE -> null
                            else -> count
                        }
                val labelText = typedArray.getSafeString(R.styleable.MListLinkView_textLabelText)
                val badgeVisible =
                        typedArray.getBoolean(R.styleable.MListLinkView_badgeVisible, false)
                val autoResizeType =
                        typedArray.getInt(R.styleable.MListLinkView_mrtAutoTextSizeType, -1)
                val maxLines = typedArray.getInt(R.styleable.MListLinkView_mrtMaxLines, -1)
                defaultContentDescription = contentDescription?.toString()
                val bodyTextMaxLines = typedArray.getInt(R.styleable.MListLinkView_bodyTextMaxLines, -1)
                defaultContentDescription = contentDescription?.toString()
                val bodyPaddingTop = typedArray.getResourceId(
                        R.styleable.MListLinkView_bodyPaddingTop,
                        Int.MIN_VALUE
                )

                setOverlineText(overlineText)
                setBodyText(bodyText)
                setHeaderOneText(headerOneText)
                setHeaderTwoText(headerTwoText)
                setBadgeCounter(
                        badgeCounter
                )
                setTextLabelText(labelText)
                setHeaderOneStyle(
                        typedArray.getResourceId(
                                R.styleable.MListLinkView_headerOneStyle,
                                Int.MIN_VALUE
                        )
                )
                setBodyTextStyle(
                        typedArray.getResourceId(
                                R.styleable.MListLinkView_textBodyTextStyle,
                                Int.MIN_VALUE
                        )
                )
                setStartImageIcon(
                        typedArray.getResourceId(
                                R.styleable.MListLinkView_startImageIcon,
                                Int.MIN_VALUE
                        )
                )
                setEndImageIcon(
                        typedArray.getResourceId(
                                R.styleable.MListLinkView_endImageIcon,
                                Int.MIN_VALUE
                        )
                )
                setHorizontalDividerVisible(
                        typedArray.getBoolean(
                                R.styleable.MListLinkView_horizontalDividerVisible,
                                false
                        )
                )
                setBadgeVisible(badgeVisible)
                setContentDescriptionBadge(
                        typedArray.getSafeString(
                                R.styleable.MListLinkView_contentDescriptionBadge
                        )
                )
                setStartImageIconTintColor(
                        typedArray.getResourceId(
                                R.styleable.MListLinkView_startImageIconTintColor,
                                Int.MIN_VALUE
                        )
                )
                setCenterAlignImageToHeaderBodyLabel(
                        typedArray.getBoolean(
                                R.styleable.MListLinkView_centerAlignImageToHeaderBodyLabel,
                                false
                        )
                )
                alignStartImageToHeader(
                        typedArray.getBoolean(
                                R.styleable.MListLinkView_alignStartImageToHeader,
                                false
                        )
                )
                setBodyPaddingTop(bodyPaddingTop)
                setMaxLines(maxLines)
                setBodyTextMaxLines(bodyTextMaxLines)
                setAutoResizeType(autoResizeType)
            } catch (exception: Exception) {
                TLogger.d(tag, exception.localizedMessage)
            } finally {
                // TypedArray objects are shared and must be recycled.
                typedArray.recycle()
            }
        }
    }

    /**
     * utility function to be called whenever we are updating text on the layout. This will then
     * allow for us to support dynamic content and not just content set when the view first loads.
     */
    private fun updateContentDescription() {
        // If a content description isn't specified, default to the populated view values
        if (defaultContentDescription.isNullOrEmpty()) {
            contentDescription =
                    "${binding.mListLinkViewOverLineTextView.text ?: ""} " +
                            "${binding.mListLinkViewHeaderOneTextView.text ?: ""} " +
                            "${binding.mListLinkViewHeaderTwoTextView.text ?: ""} " +
                            "${binding.mListLinkViewBadgeCountTextView.text ?: ""} " +
                            "${
                                if (binding.mListLinkViewBadgeIconImageView.visibility == View.VISIBLE) {
                                    binding.mListLinkViewBadgeIconImageView.contentDescription ?: ""
                                } else {
                                    ""
                                }
                            } " +
                            "${binding.mListLinkViewBodyTextView.text ?: ""} " +
                            (binding.mListLinkViewLabelTextView.text ?: "")
        }
    }

    private fun setBodyPaddingTop(@DimenRes bodyPaddingTop: Int) {
            binding.mListLinkViewBodyTextView.setPaddingTopResId(bodyPaddingTop)
    }

    private fun setMaxLines(maxLines: Int) {
        if (maxLines > 0) {
            binding.mListLinkViewHeaderOneTextView.maxLines = maxLines
        }
    }

    private fun setBodyTextMaxLines(textLabelMaxLines: Int) {
        if (textLabelMaxLines > 0) {
            binding.mListLinkViewBodyTextView.maxLines = textLabelMaxLines
            binding.mListLinkViewBodyTextView.ellipsize = TextUtils.TruncateAt.END
        }
    }

    private fun setAutoResizeType(autoResizeType: Int) {
        if (autoResizeType == 1) {
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                    binding.mListLinkViewHeaderOneTextView,
                    AUTO_SIZE_TEXT_TYPE_UNIFORM
            )
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                    binding.mListLinkViewHeaderTwoTextView,
                    AUTO_SIZE_TEXT_TYPE_UNIFORM
            )
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                    binding.mListLinkViewBodyTextView,
                    AUTO_SIZE_TEXT_TYPE_UNIFORM
            )
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                    binding.mListLinkViewOverLineTextView,
                    AUTO_SIZE_TEXT_TYPE_UNIFORM
            )
        } else if (autoResizeType == 0) {
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                    binding.mListLinkViewHeaderOneTextView,
                    AUTO_SIZE_TEXT_TYPE_NONE
            )
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                    binding.mListLinkViewHeaderTwoTextView,
                    AUTO_SIZE_TEXT_TYPE_NONE
            )
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                    binding.mListLinkViewBodyTextView,
                    AUTO_SIZE_TEXT_TYPE_NONE
            )
            TextViewCompat.setAutoSizeTextTypeWithDefaults(
                    binding.mListLinkViewOverLineTextView,
                    AUTO_SIZE_TEXT_TYPE_NONE
            )
        }
    }

    private fun setHeaderOneStyle(@StyleRes resourceId: Int) {
        binding.mListLinkViewHeaderOneTextView.setTextStyleIfValid(resourceId)
    }

    private fun setBodyTextStyle(@StyleRes resourceId: Int) {
        binding.mListLinkViewBodyTextView.setTextStyleIfValid(resourceId)
    }

    private fun setListeners() {
        binding.mListLinkViewStartImageView.setOnClickListener {
            startImageClickListener?.onStartImageIconClick()
        }
        binding.mListLinkViewEndImageView.setOnClickListener {
            endImageClickListener?.onEndImageIconClick()
        }
    }

    fun setBodyText(@StringRes text: Int) {
        setBodyText(getSafeString(text))
    }

    fun setBodyText(text: String?) {
        binding.mListLinkViewBodyTextView.setTextWithVisibility(text)
        updateContentDescription()
    }

    fun setBadgeCounter(badgeCounterNumber: Int?) {
        binding.mListLinkViewBadgeCountTextView.setTextWithVisibility(
                badgeCounterNumber?.toString()
        )
        updateContentDescription()
    }

    fun setTextLabelText(@StringRes textLabelText: Int) {
        setTextLabelText(getSafeString(textLabelText))
    }

    fun setTextLabelText(textLabelText: String?) {
        binding.mListLinkViewLabelTextView.setTextWithVisibility(textLabelText)
        updateContentDescription()
    }

    fun setOverlineText(@StringRes overLineText: Int) {
        setOverlineText(getSafeString(overLineText))
    }

    fun setOverlineText(overLineText: String?) {
        binding.mListLinkViewOverLineTextView.setTextWithVisibility(overLineText)
        updateContentDescription()
    }

    fun setHeaderOneText(@StringRes headerOneText: Int) {
        setHeaderOneText(getSafeString(headerOneText))
    }

    fun setHeaderOneText(headerOneText: String?) {
        binding.mListLinkViewHeaderOneTextView.setTextWithVisibility(headerOneText)
        updateContentDescription()
    }

    fun setHeaderTwoText(@StringRes headerTwoText: Int) {
        setHeaderTwoText(getSafeString(headerTwoText))
    }

    fun setHeaderTwoText(headerTwoText: String?) {
        binding.mListLinkViewHeaderTwoTextView.setTextWithVisibility(headerTwoText)
        updateContentDescription()
    }

    fun setStartImageIcon(@DrawableRes imageRes: Int) {
        binding.mListLinkViewStartImageView.setDrawableWithVisibility(imageRes)
    }

    fun setEndImageIcon(@DrawableRes imageRes: Int) {
        binding.mListLinkViewEndImageView.setDrawableWithVisibility(imageRes)
    }

    fun setHorizontalDividerVisible(isVisible: Boolean) {
        binding.mListLinkViewDividerView.visibility = if (isVisible) VISIBLE else GONE
    }

    fun setBadgeVisible(badgeVisible: Boolean) {
        binding.mListLinkViewBadgeIconImageView.visibility = if (badgeVisible) VISIBLE else GONE
        updateContentDescription()
    }

    fun setContentDescriptionBadge(contentDescriptionBadge: String?) {
        binding.mListLinkViewBadgeIconImageView.contentDescription = contentDescriptionBadge
    }

    fun setStartImageIconTintColor(@ColorRes colorRes: Int) {
        binding.mListLinkViewStartImageView.setTintColorIfValid(colorRes)
    }

    /*
    Callbacks to handle clicks of the view
     */
    interface OnStartImageClickListener {
        fun onStartImageIconClick()
    }

    interface OnEndImageClickListener {
        fun onEndImageIconClick()
    }

    fun setOnStartImageClickListener(onIconClickListener: OnStartImageClickListener) {
        startImageClickListener = onIconClickListener
    }

    fun setOnEndImageClickListener(onIconClickListener: OnEndImageClickListener) {
        endImageClickListener = onIconClickListener
    }

    private fun getSafeString(@StringRes resourceId: Int): String? {
        return try {
            context.getString(resourceId)
        } catch (_: Resources.NotFoundException) {
            null
        }
    }

    /**
     * Setting the position of end image icon w.r.t Header, Body, and Label
     *
     * @param isCenterAlign If true we will position the end image icon on the center
     */
    private fun setCenterAlignImageToHeaderBodyLabel(isCenterAlign: Boolean) {
        if (isCenterAlign) {
            val constraintSet = ConstraintSet()
            constraintSet.clone(binding.mListLinkViewParentConstraintLayout)
            constraintSet.connect(
                    R.id.m_list_link_view_end_image_view,
                    ConstraintSet.BOTTOM,
                    R.id.m_list_link_view_label_text_view,
                    ConstraintSet.BOTTOM
            )
            constraintSet.applyTo(binding.mListLinkViewParentConstraintLayout)
        }
    }

    /**
     * Setting the position of start image icon to be aligned with the header
     *
     * @param alignHeader If true align the start image to the header
     */
    private fun alignStartImageToHeader(alignHeader: Boolean) {
        alignHeader.takeIf { it }?.run {
            ConstraintSet().apply {
                clone(binding.mListLinkViewParentConstraintLayout)
                connect(
                        R.id.m_list_link_view_start_image_view,
                        ConstraintSet.BOTTOM,
                        R.id.m_list_link_view_header_one_text_view,
                        ConstraintSet.BOTTOM
                )
                connect(
                        R.id.m_list_link_view_start_image_view,
                        ConstraintSet.TOP,
                        R.id.m_list_link_view_header_one_text_view,
                        ConstraintSet.TOP
                )
                applyTo(binding.mListLinkViewParentConstraintLayout)
            }
        }
    }
}
