package com.marriott.components.html

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.text.Html
import android.widget.TextView
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.marriott.mrt.core.logging.TLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Retrieves images for HTML <img> tags.
 *
 * @param res resources
 * @param htmlTextView the textview that holds the HTML string
 */
class HtmlImageGetter(
        private val res: Resources,
        private val htmlTextView: TextView
) : Html.ImageGetter {

    override fun getDrawable(url: String): Drawable {
        val holder = BitmapDrawablePlaceHolder(res, null)

        htmlTextView.findViewTreeLifecycleOwner()?.lifecycleScope?.launch(Dispatchers.IO) {
            runCatching {
                val bitmap = Glide.with(htmlTextView.context)
                        .asBitmap()
                        .load(url)
                        .submit()
                        .get()

                val drawable = BitmapDrawable(res, bitmap)

                val scale = 2.0
                val width = (drawable.intrinsicWidth * scale).roundToInt()
                val height = (drawable.intrinsicHeight * scale).roundToInt()
                drawable.setBounds(0, 0, width, height)

                holder.setDrawable(drawable)
                holder.setBounds(0, 0, width, height)

                // Update view on the main thread
                htmlTextView.post { htmlTextView.text = htmlTextView.text }
            }.onFailure {
                TLogger.e(it.message, it.cause?.message ?: "")
            }
        }

        return holder
    }

    internal class BitmapDrawablePlaceHolder(res: Resources, bitmap: Bitmap?) :
        BitmapDrawable(res, bitmap) {
        private var drawable: Drawable? = null

        override fun draw(canvas: Canvas) {
            drawable?.run { draw(canvas) }
        }

        fun setDrawable(drawable: Drawable) {
            this.drawable = drawable
        }
    }
}
