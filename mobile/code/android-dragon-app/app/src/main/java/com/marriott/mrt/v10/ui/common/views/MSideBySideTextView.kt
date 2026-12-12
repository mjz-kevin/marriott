package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.RelativeLayout
import androidx.annotation.StyleRes
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.PlatformLayoutMSideBySideView10Binding

/**
 *  A MSideBySideTextView is a Compound ViewGroup that displays a Side by Side Texts which has configurable
 *  TextView's at the Left and Right side in a row as designed in the below InVision link
 *
 *  https://marriott.invisionapp.com/d/main#/console/18791497/399185589/preview
 *
 *  <p> The below sample code shows the usage of MSideBySideTextView
 *
 *  <pre>
 *         &lt;com.marriott.mrt.v10.ui.common.views.MSideBySideTextView
 *                  android:id="@+id/lifetime_silver_gold_plat_title_text_view"
 *                  android:layout_width="wrap_content"
 *                  android:layout_height="wrap_content"
 *                  android:layout_marginTop="@dimen/space_large"
 *                  app:layout_constraintStart_toStartOf="parent"
 *                  app:layout_constraintTop_toBottomOf="@id/your_lifetime_statistics_text_view"
 *                  app:titleStyle="@style/Text.Body.Small"
 *                  app:titleText="@string/LIFETIME_MODAL_YEARS_SILVER_GOLD_PLATINUM"
 *                  app:valueStyle="@style/Text.Body.Small"
 *                  app:valueText="1" /&gt;
 * </pre>
 */
class MSideBySideTextView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {

    private val tag = MSideBySideTextView::class.simpleName
    private val binding: PlatformLayoutMSideBySideView10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_side_by_side_view_10,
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
                    R.styleable.MSideBySideTextView,
                    0,
                    0
            )
            try {
                // Extract custom attributes into member variables
                setTitleText(typedArray.getString(R.styleable.MSideBySideTextView_titleText))
                setValueText(typedArray.getString(R.styleable.MSideBySideTextView_valueText))
                setTitleStyle(typedArray.getResourceId(R.styleable.MSideBySideTextView_titleStyle, Int.MIN_VALUE))
                setValueStyle(typedArray.getResourceId(R.styleable.MSideBySideTextView_valueStyle, Int.MIN_VALUE))
                setContentDescriptionTitle(
                        typedArray.getString(R.styleable.MSideBySideTextView_contentDescriptionTitle)
                )
                setContentDescriptionValue(
                        typedArray.getString(R.styleable.MSideBySideTextView_contentDescriptionValue)
                )

            } catch (exception: Exception) {
                TLogger.d(tag, exception.localizedMessage)
            } finally {
                // TypedArray objects are shared and must be recycled.
                typedArray.recycle()
            }
        }
    }

    fun setTitleText(titleText: String?) {
        binding.mSideBySideViewTitleTextView.setTextWithVisibility(titleText)
    }

    fun setValueText(valueText: String?) {
        binding.mSideBySideViewValueTextView.setTextWithVisibility(valueText)
    }

    fun setTitleStyle(@StyleRes resourceId: Int) {
        binding.mSideBySideViewTitleTextView.setTextStyleIfValid(resourceId)
    }

    fun setValueStyle(@StyleRes resourceId: Int) {
        binding.mSideBySideViewValueTextView.setTextStyleIfValid(resourceId)
    }

    fun setContentDescriptionTitle(contentDescription: String?) {
        binding.mSideBySideViewTitleTextView.contentDescription = contentDescription
    }

    fun setContentDescriptionValue(contentDescription: String?) {
        binding.mSideBySideViewValueTextView.contentDescription = contentDescription
    }

}
