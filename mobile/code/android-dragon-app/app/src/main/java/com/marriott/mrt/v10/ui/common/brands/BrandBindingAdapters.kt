package com.marriott.mrt.v10.ui.common.brands

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.widget.ImageView
import android.widget.RatingBar
import androidx.annotation.ColorInt
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import com.marriott.components.expandable_text.ExpandableTextView
import com.marriott.components.list.ListItemNotificationView
import com.marriott.components.messages.MessageInlineView
import com.marriott.lockframework.v2.model.MobileKeyUnlockResult
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.v10.ui.common.views.MListLinkView
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

private const val EIGHT_PERCENT_OPACITY_ALPHA_VALUE = 20

@BindingAdapter("brandCodeForButton")
fun MaterialButton.setBrandCode(brandCodeForButton: String?) {
    backgroundTintList = ColorStateList(
            arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
            intArrayOf(
                    ContextCompat.getColor(context, R.color.action_disabled),
                    ContextCompat.getColor(
                            context,
                            MainApplication.instance.brandInfo.getBrandPrimaryButtonColor(
                                    brandCodeForButton
                            )
                    )
            )
    )
    setTextColor(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandActionColor(
                            brandCodeForButton
                    )
            )
    )
    iconTint = ColorStateList.valueOf(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandActionColor(brandCodeForButton)
            )
    )
}

@BindingAdapter("brandCodeForButtonText")
fun MaterialButton.setBrandCodeForText(brandCodeForText: String?) {
    val color =
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandTextLinkColor(
                            brandCodeForText
                    )
            )

    setTextColor(color)
    TextViewCompat.setCompoundDrawableTintList(this, ColorStateList.valueOf(color))
}

@BindingAdapter("brandCodeForIcon")
fun ImageView.setBrandCode(brandCodeForIcon: String?) {
    imageTintList = ColorStateList(
            arrayOf(intArrayOf()),
            intArrayOf(
                    ContextCompat.getColor(
                            context,
                            MainApplication.instance.brandInfo.getBrandIconColor(
                                    brandCodeForIcon
                            )
                    )
            )
    )
}

@BindingAdapter("brandCodeForRatingBar")
fun RatingBar.setBrandCode(brandCodeForRatingBar: String?) {
    val progressColor =
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandTextLinkColor(brandCodeForRatingBar)
            )
    //Set Opacity of the Icon Color to 30% for the secondary progress. 30% — 4D - 77
    val backgroundColor = ColorUtils.setAlphaComponent(progressColor, 77)
    secondaryProgressTintList = ColorStateList.valueOf(backgroundColor)
    progressTintList = ColorStateList.valueOf(progressColor)

}

@BindingAdapter("brandCodeForCardView")
fun CardView.setBrandCode(brandCodeForCardView: String?) {
    setCardBackgroundColor(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandPrimaryButtonColor(
                            brandCodeForCardView
                    )
            )
    )
}

@BindingAdapter("brandCodeForCardBackgroundView")
fun CardView.setBrandCodeForBackground(brandCodeForCardView: String?) {
    setCardBackgroundColor(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandBackgroundColor(brandCodeForCardView)
            )
    )
}

@BindingAdapter(value = ["brandLogo", "propertyCode", "hasUniqueLogo"], requireAll = false)
fun ImageView.setBrandLogo(brandCode: String?, propertyCode: String?, hasUniqueLogo: Boolean?) {
    if (hasUniqueLogo == null) {
        // need to check if this property has a unique logo - use suspending function
        findViewTreeLifecycleOwner()?.lifecycleScope?.launch {
            MainApplication.instance.brandInfo.getBrandLogo(brandCode, propertyCode)
                    ?.let { drawableRes ->
                        setImageDrawable(ContextCompat.getDrawable(context, drawableRes))
                    } ?: setImageDrawable(null)
        }
    } else {
        // unique logo status is known - use non-suspending function
        MainApplication.instance.brandInfo.getBrandLogo(brandCode, propertyCode, hasUniqueLogo)
                ?.let { drawableRes ->
                    setImageDrawable(ContextCompat.getDrawable(context, drawableRes))
                } ?: setImageDrawable(null)
    }
}

@BindingAdapter("brandCodeForAction")
fun ImageView.setBrandCodeForActionColor(brandCode: String?) {
    setColorFilter(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandActionColor(brandCode)
            )
    )
}

@BindingAdapter("brandCodeForText")
fun MaterialTextView.setBrandCode(brandCodeForText: String?) {
    setTextColor(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandTextLinkColor(brandCodeForText)
            )
    )
}

@BindingAdapter("brandCodeForTextAndIcon")
fun MaterialTextView.setBrandCodeForIcon(brandCode: String?) {
    ContextCompat.getColor(
            context,
            MainApplication.instance.brandInfo.getBrandTextLinkColor(brandCode)
    ).let {
        setTextColor(it)
        compoundDrawables[0]?.setTint(it)
    }
}

@BindingAdapter("brandCodeForTextLink")
fun MaterialTextView.setBrandCodeLinkColor(brandCodeForTextLink: String?) {
    setLinkTextColor(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandTextLinkColor(brandCodeForTextLink)
            )
    )
}

@BindingAdapter("brandCodeForAction")
fun MaterialTextView.setBrandCodeForActionColor(brandCodeForAction: String?) {
    setTextColor(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandActionColor(brandCodeForAction)
            )
    )
}

@BindingAdapter("brandCodeForBackground")
fun View.setBrandCode(brandCodeForBackground: String?) {
    setBackgroundColor(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandBackgroundColor(
                            brandCodeForBackground
                    )
            )
    )
}

@BindingAdapter("brandCodeForBackgroundPrimary")
fun View.setBrandCodePrimaryColor(brandCodeForBackgroundPrimary: String?) {
    setBackgroundColor(
            ContextCompat.getColor(
                    context,
                    MainApplication.instance.brandInfo.getBrandPrimaryButtonColor(
                            brandCodeForBackgroundPrimary
                    )
            )
    )
}

/**
 * Set the background of this view to the specified brand's icon color. You can also optionally
 * provide an alpha Int between 0-255 to modify the opacity of the brand icon color where 0 is
 * fully transparent and 255 is fully opaque.
 *
 * @param brandCodeForBackgroundIcon the brand code to use to get the icon color that will be
 * used as the background color
 * @param brandBackgroundIconAlpha the optional Int alpha value between 0-255 that will be used to
 * modify the brand icon color's alpha
 */
@BindingAdapter(
        value = ["brandCodeForBackgroundIcon", "brandBackgroundIconAlpha"],
        requireAll = false
)
fun View.setBrandCodeIconColor(
        brandCodeForBackgroundIcon: String?,
        brandBackgroundIconAlpha: Int = 255
) {
    val brandIconColor = ContextCompat.getColor(
            context,
            MainApplication.instance.brandInfo.getBrandIconColor(brandCodeForBackgroundIcon)
    )
    setBackgroundColor(
            ColorUtils.setAlphaComponent(
                    brandIconColor,
                    brandBackgroundIconAlpha
            )
    )
}

/**
 * Sets [ListItemNotificationView] icon color to the brand's icon color
 * @param brandCode: brand code for the property
 */
@BindingAdapter("brandCodeForListItemNotificationView")
fun ListItemNotificationView.setBrandCode(
        brandCode: String?
) {
    setIconColor(
            MainApplication.instance.brandInfo.getBrandIconColor(brandCode)
    )
}

/**
 * Sets a branded color for the card background and border
 * For this use case, we need 8% opacity
 * @param brandCodeForBackgroundAndBorder the brand code to use to get the color that will be
 * used as the card background color and border
 */
@BindingAdapter("brandCodeForMessageInlineView")
fun MessageInlineView.setBrandCode(
        brandCodeForBackgroundAndBorder: String?
) {
    val brandColorHexValue = ContextCompat.getColor(
            context,
            MainApplication.instance.brandInfo.getBrandIconColor(brandCodeForBackgroundAndBorder)
    )

    val colorWithOpacity = ColorUtils.setAlphaComponent(
            brandColorHexValue,
            EIGHT_PERCENT_OPACITY_ALPHA_VALUE
    )
    setCardBackgroundColor(colorWithOpacity)
    strokeColor = colorWithOpacity
}

@BindingAdapter("action_color")
fun ExpandableTextView.setBrandedActionColor(brandCodeForTextLink: String?) {
    setActionColor(MainApplication.instance.brandInfo.getBrandTextLinkColor(brandCodeForTextLink))
}

@BindingAdapter("brandCodeForMListLinkView")
fun MListLinkView.setBrandCode(brandCodeForIcon: String?) {
    setStartImageIconTintColor(
            MainApplication.instance.brandInfo.getBrandIconColor(brandCodeForIcon)
    )
}

@BindingAdapter("brandCodeForMKBackground", "mkResult")
fun View.setMobileKeyBackgroundColor(brandCode: String?, result: MobileKeyUnlockResult?) {
    val toColor = getMobileKeyBackgroundColor(context, brandCode, result)
    (background as? ColorDrawable)?.color?.let { fromColor ->
        animateColorTransition(fromColor, toColor) { transitionColor ->
            setBackgroundColor(transitionColor)
        }
    } ?: setBackgroundColor(toColor)
}

@BindingAdapter("brandCodeForMKBackgroundTint", "mkResult")
fun View.setBrandCodeForDrawable(brandCodeForDrawable: String?, result: MobileKeyUnlockResult?) {
    val toColor = getMobileKeyBackgroundColor(context, brandCodeForDrawable, result)
    (tag as? Int)?.let { fromColor ->
        animateColorTransition(fromColor, toColor) { transitionColor ->
            DrawableCompat.setTint(background, transitionColor)
        }
    } ?: DrawableCompat.setTint(background, toColor)
    tag = toColor
}

private fun animateColorTransition(
        @ColorInt fromColor: Int,
        @ColorInt toColor: Int,
        duration: Int = 500,
        onUpdate: (transitionColor: Int) -> Unit
) =
        ValueAnimator.ofObject(ArgbEvaluator(), fromColor, toColor).apply {
            this.duration = duration.toLong()
            addUpdateListener {
                (it.animatedValue as? Int)?.let { color ->
                    onUpdate.invoke(color)
                }
            }
            start()
        }

private fun getMobileKeyBackgroundColor(
        context: Context,
        brandCode: String?,
        result: MobileKeyUnlockResult?
): Int {
    val brandColor = ContextCompat.getColor(
            context,
            MainApplication.instance.brandInfo.getBrandBackgroundColor(brandCode)
    )

    return when (result) {
        is MobileKeyUnlockResult.Success -> ContextCompat.getColor(context, R.color.alert_50)
        MobileKeyUnlockResult.Timeout,
        is MobileKeyUnlockResult.UnlockFailed -> darkenColor(brandColor)

        else -> brandColor
    }
}

@ColorInt
private fun darkenColor(@ColorInt color: Int): Int {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color, hsl)
    hsl[2] -= 0.2F
    hsl[2] = max(0f, min(hsl[2], 1f))
    return ColorUtils.HSLToColor(hsl)
}
