package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.content.res.Resources
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.getSafeString
import com.marriott.components.view_extensions.loadGlideImageWithShimmer
import com.marriott.components.view_extensions.setDrawableWithVisibility
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.PlatformLayoutMImageListLinkView10Binding
import com.marriott.mrt.v10.core.util.DeviceUtils.px

/**
 * This is an image list link item which provide a callback mechanism when it is tapped on.
 * There are three styles (small, medium, button) of ImageListLinkView which can be found at styles_list_link_3
 *
 * https://marriott.invisionapp.com/d/main#/console/18791497/395095614/preview
 */
class MImageListLinkView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val DIVIDER_TOP_MARGIN_NO_BUTTON = 14
    }

    private val tag = MImageListLinkView::class.simpleName
    private val binding: PlatformLayoutMImageListLinkView10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_image_list_link_view_10,
            this,
            true
    )

    private var defaultContentDescription: String? = null
    private var clickListener: ImageListLinkClickListener? = null

    @DrawableRes
    private var imageRes: Int = 0
    private var imageSize: Float = 0.0f

    init {
        setupAttributes(attrs)
        setListeners()
    }

    /**
     * Sets the title of the image list link
     *
     * @param headerText - the resource id of the string to set the title
     */
    fun setHeaderText(@StringRes headerText: Int) = setHeaderText(getSafeString(headerText))

    /**
     * Sets the title of the image list link
     *
     * @param headerText - the string to set the title
     */
    fun setHeaderText(headerText: String?) {
        binding.mImageListLinkHeaderTextView.text = headerText
        updateContentDescription()
    }

    /**
     * Sets the subtitle/description of the image list link
     *
     * @param description - the resource id of the string
     */
    fun setDescriptionText(@StringRes description: Int) {
        setDescriptionText(getSafeString(description))
    }

    /**
     * Sets the subtitle/description of the image list link
     *
     * @param description - the string to set the description
     */
    fun setDescriptionText(description: String?) {
        binding.mImageListLinkDescriptionTextView.setTextWithVisibility(description)
        updateContentDescription()
    }

    /**
     * Sets the button text of the image list link. See [setButtonText]
     *
     * @param buttonTitle - the resource id for the button title
     */
    fun setButtonText(@StringRes buttonTitle: Int) {
        setButtonText(getSafeString(buttonTitle))
    }

    /**
     * Sets the button text of the image list link. The button will be hidden if not set.
     * Note: Use MImageListLink.Button style when setting the button title
     *
     * @param buttonTitle - the string for the button title
     */
    fun setButtonText(buttonTitle: String?) {
        binding.mImageListLinkButtonTextView.setTextWithVisibility(buttonTitle)
        if (buttonTitle.isNullOrEmpty()) {
            (binding.mImageListLinkDividerView.layoutParams as? LayoutParams)?.let {
                it.topMargin = DIVIDER_TOP_MARGIN_NO_BUTTON.px(context)
            }
        }
        updateContentDescription()
    }

    /**
     * Sets the start image icon to the provided drawable.
     *
     * @param imageRes - the drawable resource id to set the end image
     */
    fun setStartImageIcon(@DrawableRes imageRes: Int) {
        binding.mImageListLinkIconImageView.setDrawableWithVisibility(imageRes)
        if (binding.mImageListLinkIconImageView.isVisible) {
            val borderDrawable = ContextCompat.getDrawable(this.context, R.drawable.bg_rounded_border_10)
            binding.mImageListLinkImageCardView.foreground = borderDrawable
        }
    }

    /**
     * Sets the start image url
     *
     * @param imageUrl - the image url to load the image
     */
    fun setImageUrl(imageUrl: String?) {
        setImage(imageUrl, imageRes, imageSize)
    }

    /**
     * Sets the end image icon to the provided drawable
     *
     * @param imageRes - the drawable resource id to set the end image
     */
    fun setEndImageIcon(@DrawableRes imageRes: Int) {
        binding.mImageListLinkEndImageView.setDrawableWithVisibility(imageRes)
    }

    /**
     * Shows/Hide a horizontal divider at the bottom of the view.
     * The divider is hidden by default.
     *
     * @param isVisible - true or false to show the horizontal divider on the bottom of the view
     */
    fun setHorizontalDividerVisible(isVisible: Boolean) {
        binding.mImageListLinkDividerView.visibility = if (isVisible) VISIBLE else GONE
    }

    /**
     * Sets the right arrow image to header text
     *
     * @param headerClickable - the boolean if header be displayed as clickable with arrow
     */
    fun setHeaderClickable(headerClickable: Boolean) {
        binding.mImageListLinkHeaderTextEndImageView.visibility = if (headerClickable) VISIBLE else GONE
    }

    /**
     * Set the listener when the view is clicked, the whole view is clickable.
     * @param onImageListLinkClicked - the listener interface
     */
    fun setOnImageListLinkClickListener(onImageListLinkClicked: ImageListLinkClickListener) {
        clickListener = onImageListLinkClicked
    }

    /**
     * Set the listener when the view is clicked, the whole view is clickable.
     * @param onClick - the callback function to execute on click
     */
    fun onClickImageListLink(onClick: () -> Unit) {
        binding.mImageListLinkParentConstraintLayout.setOnClickListener {
            onClick()
        }
    }

    /**
     * Reading attribute values from layout xml
     */
    private fun setupAttributes(attrs: AttributeSet?) = attrs?.let {
        // Obtain a typed array of attributes
        val typedArray = context.theme.obtainStyledAttributes(
                attrs,
                R.styleable.MImageListLinkView,
                0,
                0
        )
        try {
            // Extract custom attributes into member variables
            defaultContentDescription = contentDescription?.toString()
            imageRes = typedArray.getResourceId(
                    R.styleable.MImageListLinkView_imageRes,
                    Int.MIN_VALUE
            )
            imageSize = typedArray.getDimension(
                    R.styleable.MImageListLinkView_imageSize,
                    resources.getDimension(R.dimen.image_list_link_image_default_size)
            )
            setHeaderText(
                    typedArray.getSafeString(R.styleable.MImageListLinkView_headerText)
            )
            setHeaderStyle(
                    typedArray.getResourceId(
                            R.styleable.MImageListLinkView_headerStyle,
                            Int.MIN_VALUE
                    )
            )
            setHeaderClickable(
                    typedArray.getBoolean(
                            R.styleable.MImageListLinkView_headerClickable,
                            false
                    )
            )
            setDescriptionText(
                    typedArray.getSafeString(R.styleable.MImageListLinkView_descriptionText)
            )
            setDescriptionStyle(
                    typedArray.getResourceId(
                            R.styleable.MImageListLinkView_descriptionStyle,
                            Int.MIN_VALUE
                    )
            )

            setButtonText(
                    typedArray.getSafeString(R.styleable.MImageListLinkView_tertiaryButtonText)
            )

            setImage(
                    imageUrl = typedArray.getSafeString(R.styleable.MImageListLinkView_imageUrl),
                    imageRes = imageRes,
                    imageSize = imageSize
            )

            setStartImageIcon(
                    typedArray.getResourceId(
                            R.styleable.MImageListLinkView_startImageIcon,
                            Int.MIN_VALUE
                    )
            )

            setEndImageIcon(
                    typedArray.getResourceId(
                            R.styleable.MImageListLinkView_endImageIcon,
                            Int.MIN_VALUE
                    )
            )

            setHorizontalDividerVisible(
                    typedArray.getBoolean(
                            R.styleable.MImageListLinkView_horizontalDividerVisible,
                            false
                    )
            )
        } catch (exception: Exception) {
            TLogger.d(tag, exception.localizedMessage)
        } finally {
            // TypedArray objects are shared and must be recycled.
            typedArray.recycle()
        }
    }

    private fun setHeaderStyle(@StyleRes resourceId: Int) {
        binding.mImageListLinkHeaderTextView.setTextStyleIfValid(resourceId)
    }

    private fun setDescriptionStyle(@StyleRes resourceId: Int) {
        binding.mImageListLinkDescriptionTextView.setTextStyleIfValid(resourceId)
    }

    private fun setImage(imageUrl: String?, @DrawableRes imageRes: Int, imageSize: Float) {
        val pixelSize = imageSize.toInt()
        binding.mImageListLinkImageContentLayout.layoutParams.apply {
            width = pixelSize
            height = pixelSize
        }
        binding.mImageListLinkImageView.loadGlideImageWithShimmer(
                url = imageUrl,
                skeletonComponent = binding.mImageListLinkSkeletonView,
                alternateDrawableRes = imageRes,
                errorDrawableRes = imageRes,
                enableLogging = null
        )
    }

    private fun setListeners() {
        binding.mImageListLinkParentConstraintLayout.setOnClickListener {
            clickListener?.onClickImageListLink()
        }
    }

    private fun getSafeString(@StringRes resourceId: Int): String? {
        return try {
            context.getString(resourceId)
        } catch (e: Resources.NotFoundException) {
            null
        }
    }

    private fun updateContentDescription() {
        val contentDescription = defaultContentDescription.getOrDefault(
                "${binding.mImageListLinkHeaderTextView.text} " +
                        "${binding.mImageListLinkDescriptionTextView.text} " +
                        "${binding.mImageListLinkButtonTextView.text} "
        )
        binding.mImageListLinkParentConstraintLayout
                .contentDescription = contentDescription
    }
}

interface ImageListLinkClickListener {
    fun onClickImageListLink()
}

@BindingAdapter("onClickImageListLink")
fun MImageListLinkView.setClickListener(onClick: () -> Unit) {
    onClickImageListLink(onClick)
}
