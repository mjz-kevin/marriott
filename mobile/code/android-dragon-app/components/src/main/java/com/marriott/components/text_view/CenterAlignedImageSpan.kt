package com.marriott.components.text_view

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.DynamicDrawableSpan
import android.view.View
import android.widget.TextView
import androidx.core.graphics.drawable.DrawableCompat
import androidx.databinding.BindingAdapter

/**
 * Custom ImageSpan that centers the drawable vertically with the text.
 *
 * @param drawable The drawable to be displayed as an icon.
 */
class CenterAlignedImageSpan(drawable: Drawable) : DynamicDrawableSpan(ALIGN_CENTER) {
    private val mDrawable: Drawable = drawable
    override fun getDrawable(): Drawable {
        return mDrawable
    }
    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        val drawable = drawable
        canvas.save()

        // Calculate the vertical center of the text
        val fontAscent = paint.ascent()
        val fontDescent = paint.descent()
        val centerY = y + (fontAscent + fontDescent) / 2
        val transitionY = centerY - drawable.bounds.height() / 2

        // Translate the canvas and draw the drawable
        canvas.translate(x, transitionY)
        drawable.draw(canvas)
        canvas.restore()
    }
}

/**
 * Creates a SpannableString with an icon appended to the text. The icon is optionally tinted.
 * @param text The text to display.
 * @param drawable The drawable to append as an icon.
 * @param tintColor The optional color to tint the drawable.
 * @return The SpannableString with the icon appended.
 */
fun createSpannableStringWithIcon(
    text: String,
    drawable: Drawable?,
    tintColor: Int?
): SpannableString {
    val spannableString = SpannableString("$text ")
    drawable?.let {
        val tintedDrawable = tintColor?.let { color -> tintDrawable(it, color) } ?: it
        tintedDrawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
        val imageSpan = CenterAlignedImageSpan(tintedDrawable)
        spannableString.setSpan(
            imageSpan,
            text.length,
            text.length + 1,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    return spannableString
}

/**
 *  Tints a drawable with the specified color.
 *  @param drawable The drawable to tint
 *  @param color The color to tint the drawable
 *  @return The tinted drawable
 */
fun tintDrawable(drawable: Drawable, color: Int): Drawable {
    val wrappedDrawable = DrawableCompat.wrap(drawable)
    DrawableCompat.setTint(wrappedDrawable, color)
    return wrappedDrawable
}

/**
 * This method allows us to place the icon exactly at the end of the text content.
 * Sets SpannableString with an icon on a TextView. The icon is optionally tinted.
 * If the text is null or empty, the TextView is hidden
 *
 * @param text The text to display.
 * @param drawable The drawable to append as an icon.
 * @param tintColor The optional color to tint the drawable
 */
@BindingAdapter(value = ["textWithIcon", "drawable", "tintColor"], requireAll = false)
fun TextView.setTextWithIcon(text: String?, drawable: Drawable?, tintColor: Int?) {
    if (text.isNullOrEmpty()) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        val spannableString = createSpannableStringWithIcon(text, drawable, tintColor)
        setText(spannableString)
    }
}
