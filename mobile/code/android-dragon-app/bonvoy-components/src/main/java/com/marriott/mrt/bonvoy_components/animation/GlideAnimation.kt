package com.marriott.mrt.bonvoy_components.animation

import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target

/**
 * Component to show animated image resource.
 *
 * Support .gif and .webp.
 *
 *  local raw
 *      "android.resource://${context.packageName}/raw/xxxx"
 *  local asset
 *      "file:///android_asset/xxxx.webp"
 *  network
 *      "https://example.com/xxxx.webp"
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun GlideAnimation(
    modifier: Modifier = Modifier,
    resUrl: String,
    loop: Boolean = true,
) {
    GlideImage(
        modifier = modifier,
        model = resUrl,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        requestBuilderTransform = {
            it.addListener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable?>,
                    isFirstResource: Boolean
                ): Boolean {
                    return true
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable?>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    when (resource) {
                        is GifDrawable -> resource.setLoopCount(if (loop) GifDrawable.LOOP_FOREVER else 1)
                        is AnimatedImageDrawable -> resource.repeatCount = if (loop) AnimatedImageDrawable.REPEAT_INFINITE else 0
                    }
                    return false
                }
            })
        }
    )
}

@Preview
@Composable
fun GlideAnimationPreview() {
    val context = LocalContext.current
    val url = "android.resource://${context.packageName}/raw/sample"
    GlideAnimation(
        resUrl = url,
        modifier = Modifier.size(200.dp),
    )
}
