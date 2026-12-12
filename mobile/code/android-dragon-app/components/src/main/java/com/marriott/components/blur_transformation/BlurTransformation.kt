@file:Suppress("DEPRECATION")

package com.marriott.components.blur_transformation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RSRuntimeException
import android.renderscript.RenderScript
import android.renderscript.RenderScript.RSMessageHandler
import android.renderscript.ScriptIntrinsicBlur
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation
import com.bumptech.glide.util.Util
import java.security.MessageDigest

/**
 * Blur transformation class allows us to apply the blur effect on bitmaps via Glide's
 * transformation function for sdks 29 and 30
 *
 * NOTE: once we are at a min of 31 please remove this class and use Render Effect Library.
 *
 * Inspiration taken from : https://github.com/wasabeef/glide-transformations
 */
class BlurTransformation(private val context: Context) : BitmapTransformation() {
    private val radius: Int = MAX_RADIUS // determines the strength of the blur
    private val sampling: Int = DEFAULT_DOWN_SAMPLING // used to determine the scale when drawing in the canvas

    override fun transform(pool: BitmapPool, toTransform: Bitmap, outWidth: Int, outHeight: Int): Bitmap {
        require(Util.isValidDimensions(outWidth, outHeight)) {
            "Cannot apply transformation on width: $outWidth or height: $outHeight " +
                    "less than or equal to zero and not Target.SIZE_ORIGINAL"
        }

        val bitmapPool = Glide.get(context).bitmapPool
        return transform(context, bitmapPool, toTransform)
    }

    override fun updateDiskCacheKey(messageDigest: MessageDigest) {
        messageDigest.update((MAX_RADIUS + sampling).toByte())
    }

    private fun transform(
        context: Context,
        pool: BitmapPool,
                          toTransform: Bitmap
    ): Bitmap {
        val width = toTransform.width
        val height = toTransform.height
        val scaledWidth = width / sampling
        val scaledHeight = height / sampling
        val bitmap = pool[scaledWidth, scaledHeight, Bitmap.Config.ARGB_8888]
        setCanvasBitmapDensity(toTransform, bitmap)
        val canvas = Canvas(bitmap)
        canvas.scale(1 / sampling.toFloat(), 1 / sampling.toFloat())
        val paint = Paint()
        paint.flags = Paint.FILTER_BITMAP_FLAG
        canvas.drawBitmap(toTransform, 0f, 0f, paint)
        return try {
            RSBlur.blur(context, bitmap, radius)
        } catch (e: Exception) {
            bitmap // no blur effect added
        }
    }

    private fun setCanvasBitmapDensity(toTransform: Bitmap, canvasBitmap: Bitmap) {
        canvasBitmap.density = toTransform.density
    }

    override fun toString(): String {
        return "BlurTransformation(radius=$radius, sampling=$sampling)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as BlurTransformation

        if (radius != other.radius) return false
        if (sampling != other.sampling) return false

        return true
    }

    override fun hashCode(): Int {
        var result = radius
        result = 31 * result + sampling
        return result
    }

    companion object {
        private const val MAX_RADIUS = 25 // max is set at 25 anything more will throw an exception on line 116
        private const val DEFAULT_DOWN_SAMPLING = 3
    }
}

/**
 * Using deprecated RenderScript library to create blur effect.
 */
object RSBlur {
    @Throws(RSRuntimeException::class)
    fun blur(context: Context, bitmap: Bitmap, radius: Int): Bitmap {
        var rs: RenderScript? = null
        var input: Allocation? = null
        var output: Allocation? = null
        var blur: ScriptIntrinsicBlur? = null
        try {
            rs = RenderScript.create(context)
            rs.messageHandler = RSMessageHandler()
            input = Allocation.createFromBitmap(
                rs, bitmap, Allocation.MipmapControl.MIPMAP_NONE,
                    Allocation.USAGE_SCRIPT
            )
            output = Allocation.createTyped(rs, input.type)
            blur = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
            blur.setInput(input)
            blur.setRadius(radius.toFloat())
            blur.forEach(output)
            output.copyTo(bitmap)
        } finally {
            if (rs != null) {
                RenderScript.releaseAllContexts()
            }
            input?.destroy()
            output?.destroy()
            blur?.destroy()
        }
        return bitmap
    }
}
