package com.marriott.components.view_extensions

import android.annotation.SuppressLint
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.View
import android.widget.ImageView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.Priority
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.load.resource.gif.GifDrawable.LOOP_INTRINSIC
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target
import com.marriott.components.R
import com.marriott.components.blur_transformation.BlurTransformation
import com.marriott.components.skeleton.SkeletonComponent
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.DynamicImageResource

private fun Int.downSize() = (this * .85).toInt()

/**
 * [RequestListener] that should be provided when attempting to load Thumbnails from cache. This
 * prevents other global listeners from receiving a load failure callback if the image doesn't exist
 * in cache since we wouldn't want to track that as an image load failure.
 */
private val thumbnailLoadingListener: RequestListener<Drawable?> =
        object : RequestListener<Drawable?> {
            override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable?>?,
                    isFirstResource: Boolean
            ): Boolean = true

            override fun onResourceReady(
                    resource: Drawable?,
                    model: Any?,
                    target: Target<Drawable?>?,
                    dataSource: DataSource?,
                    isFirstResource: Boolean
            ): Boolean = false
        }

/**
 * Extension function that hides an ImageView in the event that an invalid resource is provided.
 * View is set to Gone if not provided, visible if valid.
 *
 * @param resource - Resource id for drawable
 */
@BindingAdapter("srcWithVisibility")
fun ImageView.setDrawableWithVisibility(@DrawableRes resource: Int?) {
    try {
        if (resource != null && resource != 0 && resource != Int.MIN_VALUE) {
            visibility = View.VISIBLE
            setImageResource(resource)
        } else {
            visibility = View.GONE
        }
    } catch (e: Resources.NotFoundException) {
        TLogger.e(ImageView::class.simpleName, e.message)
        visibility = View.GONE
    }
}

/**
 * Extension/Binding function that overrides the default src definition to manage resource ID's
 * that are not valid. This can happen with LiveData and default values being 0.
 *
 * @param imageResourceId - The Drawable resource to be set to the ImageView.
 */
@BindingAdapter("android:src")
fun ImageView.setDrawableImage(@DrawableRes imageResourceId: Int) {
    if (imageResourceId == 0) {
        return
    }
    try {
        setImageDrawable(ContextCompat.getDrawable(context, imageResourceId))
    } catch (e: Resources.NotFoundException) {
        TLogger.e("ImageView", e.message)
    }
}

/**
 * Extension/Binding function to be used for loading images from the network. Also contains logic
 * and abilities for default and error images as well.
 *
 *
 * xml use:
 *
<ImageView
...
android:scaleType="fitXY"
app:errorDrawableRes="@{item.error}" // should be variable with int - such as live data
app:placeHolderDrawableRes="@{item.placeholder} // should be variable with int - such as live data
app:imageUrl="@{item.imageUrl}" />
 *
 * @param url - The Url to load with Glide into the ImageView
 * @param placeHolderDrawableRes - The PlaceHolder Drawable to be shown while the url is being loaded
 * @param errorDrawableRes - The Error Drawable to be shown if the url fails to load.
 * @param enableLogging - Optionally provide true here to log image load failures to Embrace
 */
@SuppressLint("CheckResult")
@BindingAdapter(
        value = ["imageUrl", "placeHolderDrawableRes", "errorDrawableRes", "enableLogging", "addBlurEffect"],
        requireAll = false
)
fun ImageView.loadGlideImage(
        url: String?,
        @DrawableRes placeHolderDrawableRes: Int?,
        @DrawableRes errorDrawableRes: Int?,
        enableLogging: Boolean?,
        addBlurEffect: Boolean?
) {
    setTag(R.id.image_load_logging_enabled, enableLogging == true)
    val imageResource = DynamicImageResource.mapUrl(url, context, measuredWidth, measuredHeight)
    Glide.with(context).load(
            imageResource.primaryRes
    ).override(
            measuredWidth.downSize(),
            measuredHeight.downSize()
    ).apply {
        imageResource.thumbnailRes?.let { urlThumbnail ->
            thumbnail(
                    Glide.with(context)
                            .load(urlThumbnail)
                            .onlyRetrieveFromCache(true)
                            .listener(thumbnailLoadingListener)
            )
        }

        if (addBlurEffect == true) {
            this@loadGlideImage.addBlurEffect(this)
        }

        //Setting the placeholder only if there is a URL to load or it will not fallback to error drawable.
        if (imageResource.primaryRes != null && placeHolderDrawableRes != null) {
            placeholder(placeHolderDrawableRes)
        }
        errorDrawableRes?.let { error(it) }
    }.into(this)
}

/**
 * Extension/Binding function to be used for loading images from the network. Also contains logic
 * and abilities for default and error images as well. Additionally, if the [url] is null or empty,
 * this will set the ImageView's visibility to [View.GONE].
 */
@BindingAdapter(
        value = ["imageUrlWithVisibility", "placeHolderDrawableRes", "errorDrawableRes", "enableLogging", "addBlurEffect"],
        requireAll = false
)
fun ImageView.loadGlideImageWithVisibility(
        url: String?,
        @DrawableRes placeHolderDrawableRes: Int?,
        @DrawableRes errorDrawableRes: Int?,
        enableLogging: Boolean?,
        addBlurEffect: Boolean?
) {
    if (url.isNullOrEmpty()) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        loadGlideImage(url, placeHolderDrawableRes, errorDrawableRes, enableLogging, addBlurEffect)
    }
}

/**
 * Extension/Binding function to be used for loading images from the network. Also contains logic
 * and abilities for using SkeletonComponent (Lottie Shimmer) while image is loading.
 *
<ImageView
app:glideImageUrl="@{item.imageURL}"
app:skeletonLoader="@{imageViewSkeletonLoader}"
 *
 * @param url - glideImageUrl - The Url to load with Glide into the ImageView
 * @param skeletonComponent - skeletonLoader - the id of the skeleton loader in the layout
 * @param alternateDrawableRes - alternateDrawable - the drawable to load instead if url is null
 * @param errorDrawableRes - the drawable to load in case of an error
 * @param enableLogging - Optionally provide true here to log image load failures to Embrace
 */
@SuppressLint("CheckResult")
@BindingAdapter(
        value = ["glideImageUrl", "skeletonLoader", "alternateDrawableRes", "errorDrawableRes", "enableLogging"],
        requireAll = false
)
fun ImageView.loadGlideImageWithShimmer(
        url: String?,
        skeletonComponent: SkeletonComponent,
        @DrawableRes alternateDrawableRes: Int?,
        @DrawableRes errorDrawableRes: Int?,
        enableLogging: Boolean?
) {
    val toLoad = if (url.isNullOrEmpty() && alternateDrawableRes != null) {
        alternateDrawableRes
    } else {
        url.orEmpty()
    }

    setTag(R.id.image_load_logging_enabled, enableLogging == true)
    Glide.with(context)
            .load(toLoad)
            .override(
                    measuredWidth.downSize(),
                    measuredHeight.downSize()
            ).apply {
                errorDrawableRes?.let {
                    error(it)
                }
            }
            .addListener(imageLoadingListener(skeletonComponent, errorDrawableRes != null))
            .into(this)
}

private fun imageLoadingListener(
        skeletonComponent: SkeletonComponent,
        isDrawableAvailable: Boolean
): RequestListener<Drawable?> =
        object : RequestListener<Drawable?> {
            override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable?>?,
                    isFirstResource: Boolean
            ): Boolean {
                if (isDrawableAvailable) {
                    skeletonComponent.visibility = View.GONE
                }
                return false
            }

            override fun onResourceReady(
                    resource: Drawable?,
                    model: Any?,
                    target: Target<Drawable?>?,
                    dataSource: DataSource?,
                    isFirstResource: Boolean
            ): Boolean {
                skeletonComponent.visibility = View.GONE
                return false
            }
        }

/**
 * Extension/Binding function to be used for loading images from the network. Also contains logic
 * and abilities for default and error images as well.
 *
 * This function is the same as above, but takes Drawables instead of resource ID's
 *
<ImageView
app:errorDrawable="@{@drawable/your_drawable}"
app:placeHolderDrawable="@{@drawable/your_drawable}"
app:imageUrl="@{item.imageUrl}"/>
 *
 * @param url - The Url to load with Glide into the ImageView
 * @param placeHolderDrawable - The PlaceHolder Drawable to be shown while the url is being loaded
 * @param errorDrawable - The Error Drawable to be shown if the url fails to load.
 * @param enableLogging - Optionally provide true here to log image load failures to Embrace
 */
@SuppressLint("CheckResult")
@BindingAdapter(
        value = ["imageUrl", "placeHolderDrawable", "errorDrawable", "enableLogging", "addBlurEffect"],
        requireAll = false
)
fun ImageView.loadGlideImage(
        url: String?,
        placeHolderDrawable: Drawable?,
        errorDrawable: Drawable?,
        enableLogging: Boolean?,
        addBlurEffect: Boolean?
) {
    setTag(R.id.image_load_logging_enabled, enableLogging == true)
    val imageResource = DynamicImageResource.mapUrl(url, context, measuredWidth, measuredHeight)
    Glide.with(context).load(imageResource.primaryRes)
            .override(
                    measuredWidth.downSize(),
                    measuredHeight.downSize()
            ).apply {
                imageResource.thumbnailRes?.let { urlThumbnail ->
                    thumbnail(
                            Glide.with(context)
                                    .load(urlThumbnail)
                                    .onlyRetrieveFromCache(true)
                                    .listener(thumbnailLoadingListener)
                    )
                }

                if (addBlurEffect == true) {
                    this@loadGlideImage.addBlurEffect(this)
                }

                //Setting the placeholder only if there is a URL to load or it will not fallback to error drawable.
                if (imageResource.primaryRes != null && placeHolderDrawable != null) {
                    placeholder(placeHolderDrawable)
                }

                errorDrawable?.let { error(it) }
            }.into(this)
}

/**
 * Extension Function that sets the provided tintColor if it's valid.
 * Does nothing otherwise
 *
 * @param colorRes - Color Resource Id
 */
@BindingAdapter("tint")
fun ImageView.setTintColorIfValid(@ColorRes colorRes: Int?) {
    if (colorRes == null || colorRes == Int.MIN_VALUE || colorRes == 0) {
        return
    }
    try {
        setColorFilter(ContextCompat.getColor(context, colorRes))
    } catch (_: Resources.NotFoundException) {
        // do nothing
    }
}

/**
 * Extension function that sets Bitmap to ImageView.
 *
 * @param bitmap - Bitmap Image
 *
 */
@BindingAdapter("bitmapSrc")
fun ImageView.setBitmap(bitmap: Bitmap?) {
    if (bitmap != null) {
        setImageBitmap(bitmap)
    }
}

/**
 * Extension function that loads the provided gif resource and plays it once.
 *
 * @param gifRes The gif resource to load
 * @param allowMemoryCache By default memory cache is disabled to prevent restoring gifs
 * mid-animation. Pass true here to allow memory cache.
 * @param allowLooping By default the gif will only play once. Pass true here to allow looping.
 */
@BindingAdapter(value = ["gifRes", "allowMemoryCache", "allowLooping"], requireAll = false)
fun ImageView.loadGlideGif(@RawRes gifRes: Int?, allowMemoryCache: Boolean, allowLooping: Boolean) {
    Glide.with(context)
            .asGif()
            .useAnimationPool(true)
            .priority(Priority.HIGH)
            .skipMemoryCache(!allowMemoryCache)
            .listener(object : RequestListener<GifDrawable> {
                override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<GifDrawable>?,
                        isFirstResource: Boolean
                ): Boolean {
                    return false
                }

                override fun onResourceReady(
                        resource: GifDrawable?,
                        model: Any?,
                        target: Target<GifDrawable>?,
                        dataSource: DataSource?,
                        isFirstResource: Boolean
                ): Boolean {
                    if (!allowLooping) {
                        resource?.setLoopCount(LOOP_INTRINSIC)
                    }
                    return false
                }

            })
            .load(gifRes)
            .into(this)
}

/**
 * Adds blur effect using one of the two methods to the image view
 *
 * 1. for phones with sdks lower than 31 we use the [com.marriott.components.blur_transformation] custom class
 * 2. for all other handsets that are 31 or higher we use the new RenderEffect library.
 *
 * NOTE: the RenderEffect library only works for sdks 31 or higher
 * https://developer.android.com/reference/android/graphics/RenderEffect
 * https://medium.com/androiddevelopers/blurring-the-lines-4fd33821b83c
 *
 * @param requestBuilder - requestBuilder used in Glide to perform transformations for method 1
 */
@SuppressLint("CheckResult")
private fun ImageView.addBlurEffect(requestBuilder: RequestBuilder<Drawable>) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        requestBuilder.apply(RequestOptions.bitmapTransform(BlurTransformation(context)))
    } else {
        val blur = RenderEffect.createBlurEffect(
                40f,
                40f,
                Shader.TileMode.CLAMP
        )
        this.setRenderEffect(blur)
    }
}
