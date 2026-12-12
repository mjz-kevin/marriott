package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.RelativeLayout
import androidx.annotation.DrawableRes
import androidx.annotation.StyleRes
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setDrawableWithVisibility
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.components.view_extensions.setVisibility
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.PlatformLayoutMListItem10Binding

/**
 *  A MListItemView is a Compound ViewGroup that displays a List Item which has configurable
 *  Icon ImageView, OverLine TextView, Heading TextView, Label TextView as designed in the
 *  below InVision link
 *
 *  {@ https://marriott.invisionapp.com/d/main#/console/18791497/395095616/preview}
 *
 *  <p> The below sample code shows the usage of MListItemView
 *
 *  <pre>
 *         &lt;com.marriott.mrt.v10.ui.common.views.MListItemView
 *               android:id="@+id/lifetime_silver_elite_list_link_view"
 *               android:layout_width="match_parent"
 *               android:layout_height="wrap_content"
 *               android:layout_marginTop="27dp"
 *               app:header1Style="@style/Text.SubTitle.Medium"
 *               app:header1Text="@string/LIFETIME_SILVER_ELITE"
 *               app:icon="@drawable/ic_rewards_silver_elite_10"
 *               app:labelStyle="@style/Text.Body.Small"
 *               app:labelText="@string/LIFETIME_SILVER_ELITE_CRITERIA" /&gt;
 * </pre>
 */
class MListItemView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {

    private val tag = MListItemView::class.java.simpleName

    private val binding: PlatformLayoutMListItem10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_list_item_10,
            this,
            true
    )

    init {
        setupAttributes(attrs)
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MListItemView,
                    0,
                    0
            )
            try {
                // Extract custom attributes into member variables
                setHeaderOneText(typedArray.getString(R.styleable.MListItemView_header1Text))
                setHeaderTwoText(typedArray.getString(R.styleable.MListItemView_header2Text))
                setLabelText(typedArray.getString(R.styleable.MListItemView_labelText))
                setHeaderOneStyle(typedArray.getResourceId(R.styleable.MListItemView_header1Style, Int.MIN_VALUE))
                setHeaderTwoStyle(typedArray.getResourceId(R.styleable.MListItemView_header2Style, Int.MIN_VALUE))
                setLabelStyle(typedArray.getResourceId(R.styleable.MListItemView_labelStyle, Int.MIN_VALUE))
                setImageIcon(typedArray.getResourceId(R.styleable.MListItemView_icon, Int.MIN_VALUE))
                setDividerVisibility(
                        typedArray.getBoolean(
                                R.styleable.MListItemView_dividerVisibility,
                                true
                        )
                )
            } catch (exception: Exception) {
                TLogger.d(tag, exception.localizedMessage)
            } finally {
                // TypedArray objects are shared and must be recycled.
                typedArray.recycle()
            }
        }
    }

    private fun setHeaderOneText(titleText: String?) {
        binding.mListItemHeaderOneTextView.setTextWithVisibility(titleText)
    }

    private fun setHeaderTwoText(titleText: String?) {
        binding.mListItemHeaderTwoTextView.setTextWithVisibility(titleText)
    }

    private fun setLabelText(titleText: String?) {
        binding.mListItemLabelTextView.setTextWithVisibility(titleText)
    }

    private fun setHeaderOneStyle(@StyleRes resourceId: Int) {
        binding.mListItemHeaderOneTextView.setTextStyleIfValid(resourceId)
    }

    private fun setHeaderTwoStyle(@StyleRes resourceId: Int) {
        binding.mListItemHeaderTwoTextView.setTextStyleIfValid(resourceId)
    }

    private fun setLabelStyle(@StyleRes resourceId: Int) {
        binding.mListItemLabelTextView.setTextStyleIfValid(resourceId)
    }

    private fun setImageIcon(@DrawableRes resourceId: Int) {
        binding.mListItemIconImageView.setDrawableWithVisibility(resourceId)
    }

    private fun setDividerVisibility(isVisible: Boolean) {
        binding.mListItemDividerView.setVisibility(isVisible)
    }
}
