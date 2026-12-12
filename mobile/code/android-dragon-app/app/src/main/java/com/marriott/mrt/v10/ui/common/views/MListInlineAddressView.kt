package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.annotation.StyleRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setTextStyleIfValid
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.components.view_extensions.setVisibility
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.PlatformLayoutMListInlineAddressView10Binding

/**
 *  A MListInlineAddressView is a Compound ViewGroup that displays a List Item for Address
 *  below InVision link
 *
 *  {@ https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/ckqn0no16a93k01xekdvctx8p/play}
 *
 *  <p> The below sample code shows the usage of MListInlineAddressView
 *
 *  <pre>
 *         <com.marriott.mrt.v10.ui.common.views.MListInlineAddressView
 *               android:layout_width="wrap_content"
 *               android:layout_height="match_parent"
 *               app:addressDividerVisibility="false"
 *               app:addressHeader1Text="@{viewModel.viewState.address}"
 *               app:addressHeader2BrandCode="@{viewModel.viewState.brandCode}"
 *               app:addressHeader2Text="@{viewModel.viewState.phone}"
 *               app:addressOverlineText="@string/ADDRESS">
 *          </com.marriott.mrt.v10.ui.common.views.MListInlineAddressView>
 * </pre>
 */
class MListInlineAddressView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val tag = MListInlineAddressView::class.simpleName
    private val binding: PlatformLayoutMListInlineAddressView10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.platform_layout_m_list_inline_address_view_10,
            this,
            true
    )

    private var directionsImageClickListener: OnDirectionImageClickListener? = null
    private var phoneNumberTextClickListener: OnPhoneNumberTextClickListener? = null

    init {
        setupAttributes(attrs)
        setListeners()
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.MListInlineAddressView,
                    0,
                    0
            )
            try {
                // Extract custom attributes into member variables
                setAddressOverLineText(typedArray.getString(R.styleable.MListInlineAddressView_addressOverlineText))
                setAddressHeader1Text(typedArray.getString(R.styleable.MListInlineAddressView_addressHeader1Text))
                setAddressHeader2Text(typedArray.getString(R.styleable.MListInlineAddressView_addressHeader2Text))
                setAddressHeader1Style(
                        typedArray.getResourceId(
                                R.styleable.MListInlineAddressView_addressHeader1Style,
                                Int.MIN_VALUE
                        )
                )
                setAddressHeader2Style(
                        typedArray.getResourceId(
                                R.styleable.MListInlineAddressView_addressHeader2Style,
                                Int.MIN_VALUE
                        )
                )
                setAddressHeader2BrandCode(
                        typedArray.getString(R.styleable.MListInlineAddressView_addressHeader2BrandCode)
                )
                setAddressDividerVisibility(
                        typedArray.getBoolean(
                                R.styleable.MListInlineAddressView_addressDividerVisibility,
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

    fun setAddressOverLineText(overLineText: String?) {
        binding.mListInlineAddressOverlineTextView.setTextWithVisibility(overLineText)
    }

    fun setAddressHeader1Text(headerOneText: String?) {
        binding.mListInlineAddressHeaderOneTextView.setTextWithVisibility(headerOneText)
    }

    fun setAddressHeader2Text(headerOneText: String?) {
        binding.mListInlineAddressHeaderTwoTextView.setTextWithVisibility(headerOneText)
    }

    fun setAddressHeader1Style(@StyleRes resourceId: Int) {
        binding.mListInlineAddressHeaderOneTextView.setTextStyleIfValid(resourceId)
    }

    fun setAddressHeader2Style(@StyleRes resourceId: Int) {
        binding.mListInlineAddressHeaderTwoTextView.setTextStyleIfValid(resourceId)
    }

    fun setAddressDividerVisibility(isVisible: Boolean) {
        binding.mListInlineAddressDividerView.setVisibility(isVisible)
    }

    fun setAddressHeader2BrandCode(brandCode: String?) {
        binding.mListInlineAddressHeaderTwoTextView.setTextColor(
                ContextCompat.getColor(
                        context,
                        MainApplication.instance.brandInfo.getBrandTextLinkColor(brandCode)
                )
        )
    }

    fun setListeners() {
        binding.mListInlineAddressDirectionImageView.setOnClickListener {
            directionsImageClickListener?.onDirectionImageIconClick()
        }
        binding.mListInlineAddressHeaderTwoTextView.setOnClickListener {
            phoneNumberTextClickListener?.onPhoneNumberClick()
        }
    }

    // Callbacks to handle clicks of the view
    interface OnDirectionImageClickListener {
        fun onDirectionImageIconClick()
    }

    interface OnPhoneNumberTextClickListener {
        fun onPhoneNumberClick()
    }

    fun setOnDirectionImageClickListener(directionsImageClick: OnDirectionImageClickListener) {
        directionsImageClickListener = directionsImageClick
    }

    fun setOnPhoneNumberTextClickListener(phoneNumberClick: OnPhoneNumberTextClickListener) {
        phoneNumberTextClickListener = phoneNumberClick
    }
}
