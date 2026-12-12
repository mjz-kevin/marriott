package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.ScaleDrawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ProgressBar
import android.widget.RelativeLayout
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setTextResIdWithVisibility
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.PlatformLayoutMProgressBar10Binding

/**
 * A MProgressBar is a Compound ViewGroup that displays a Progress bar
 * which has configurable OverLine TextView at the top and two other
 * Texts at the bottom of progress to show the current progress and the
 * maximum limit as designed in the below InVision link
 *
 * https://marriott.invisionapp.com/d/main#/console/18791497/406927944/preview
 * <p> The below sample code shows the usage of MProgressBar
 *
 *  <pre>
 *         &lt;com.marriott.mrt.v10.ui.common.views.MProgressBar
 *                  android:id="@+id/nights_stayed_progress_bar"
 *                  android:layout_width="match_parent"
 *                  android:layout_height="wrap_content"
 *                  android:layout_marginStart="@dimen/space_xlarge"
 *                  android:layout_marginTop="@dimen/space_xlarge"
 *                  android:layout_marginEnd="@dimen/space_xlarge"
 *                  app:layout_constraintStart_toStartOf="parent"
 *                  app:layout_constraintTop_toBottomOf="@id/next_tier_info_text_view"
 *                  app:limit="250"
 *                  app:progress="125"
 *                  app:title="@string/NIGHTS_DETAIL_NIGHTS_STAYED"  /&gt;
 * </pre>
 */
class MProgressBar @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {

    private val tag = MProgressBar::class.java.simpleName

    private var currentYears: Int = 0
    private var currentNights: Int = 0

    private val binding: PlatformLayoutMProgressBar10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_progress_bar_10,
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
                    R.styleable.MProgressBar,
                    0,
                    0
            )
            try {
                // Extract custom attributes into member variables
                setTitleText(typedArray.getString(R.styleable.MProgressBar_title))
                setProgress(typedArray.getInteger(R.styleable.MProgressBar_progress, 0))
                setMaxLimit(typedArray.getInteger(R.styleable.MProgressBar_limit, 100))
                setProgressDrawable(
                        typedArray.getResourceId(
                                R.styleable.MProgressBar_drawable,
                                Int.MIN_VALUE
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

    fun setProgressDrawable(@DrawableRes drawableRes: Int) {
        val layerDrawable = binding.mProgressBarProgressView.progressDrawable as? LayerDrawable
        val scaleDrawable = layerDrawable?.findDrawableByLayerId(R.id.progress) as? ScaleDrawable

        try {
            scaleDrawable?.drawable =
                    ContextCompat.getDrawable(binding.mProgressBarProgressView.context, drawableRes)
        } catch (exception: Exception) {
            //Do nothing
        }
    }

    private fun setTitleText(titleText: String?) {
        binding.mProgressBarOverLineTextView.setTextWithVisibility(titleText)
    }

    fun setTitle(titleText: Int?) {
        binding.mProgressBarOverLineTextView.setTextResIdWithVisibility(titleText)
    }

    fun setProgress(progress: Int) {
        setProgress(progress, binding.mProgressBarProgressView)
        binding.mProgressBarCurrentValueTextView.setTextWithVisibility(progress.toString())
    }

    fun setLimit(limit: Int) {
        setMaxLimit(limit, binding.mProgressBarProgressView)
        binding.mProgressBarMaxValueTextView.setTextWithVisibility(limit.toString())

    }

    private fun setMaxLimit(limit: Int) {
        setMaxLimit(limit, binding.mProgressBarProgressView)
        binding.mProgressBarMaxValueTextView.setTextWithVisibility(limit.toString())

    }

    fun setNightsLimitTextViewVisibility(isVisible: Boolean) {
        if (!isVisible) {
            binding.mProgressBarMaxValueTextView.visibility = View.GONE
        }
    }

    fun setYearsLimitTextViewVisibility(isVisible: Boolean) {
        if (!isVisible) {
            binding.mProgressBarMaxValueTextView.visibility = View.GONE
        }
    }

    private fun setProgress(progress: Int, progressBar: ProgressBar) {
        progressBar.progress = progress
    }

    private fun setMaxLimit(limit: Int, progressBar: ProgressBar) {
        progressBar.max = limit
    }
}
