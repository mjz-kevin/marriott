package com.marriott.mrt.bonvoy_components.dynamic_image

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestManager
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.core.util.DynamicImageResource

/**
 * Dynamically load a Bonvoy Image. This works similarly to the legacy Glide ImageView Binding adapter
 * where the URL is passed through a url mapper that updates it based on the url type such as akami or AEM, etc.
 * Additionally, the url is provided app size information and can load images from local drawable resources as well.
 *
 * @param url - the URL for the image
 * @param contentDescription - the content description for the image. If null provided, the image will be marked as non-important for accessibility
 * @param modifier - the Modifier for the image. This is where details such as size, shape, and blur effects can be set
 * @param loadingDrawable - what should be shown during loading state. If not provided, it is not used and a default background color could be set in the modifier.
 * @param errorDrawable - what should be shown during error state. If not provided, it is not used and a default background color could be set in the modifier.
 * @param contentScale - how the image should be scaled for the size of the view. Defaults to fitting the image to the bounds.
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun DynamicImage(
        url: String,
        contentDescription: String? = null,
        modifier: Modifier = Modifier,
        @DrawableRes loadingDrawable: Int? = null,
        loadingPainter: Painter? = null,
        @DrawableRes errorDrawable: Int? = null,
        errorPainter: Painter? = null,
        contentScale: ContentScale = ContentScale.Fit,
        tint: Color? = null,
        alignment: Alignment = Alignment.Center,
        needMapUrl: Boolean = true
) {
    var heightWidth: Pair<Int, Int>? by remember {
        mutableStateOf(null)
    }

    // This box only exists to try and determine the size
    Box(
            modifier = modifier.onSizeChanged {
                val height = it.height
                val width = it.width
                heightWidth = Pair(height, width)
            }
    ) {
        if (LocalInspectionMode.current) {
            //Previews can't load images. This will show a box in place of the image so that a better preview can be seen.
            Box(modifier = Modifier.background(LocalBonvoyColors.current.actionBackground)) {
                Text(
                        "Preview Placeholder for $url",
                        Text.Type.BODY,
                        Text.Size.X_SMALL,
                        colorType = Text.ColorType.INVERSE
                )
            }
        }

        //below is the actual image loading, which will only happen in non-preview mode.
        heightWidth?.let {
            val context = LocalContext.current
            val density = LocalDensity.current
            val imageResource = remember(url) {
                DynamicImageResource.mapUrl(url, context, it.first, it.second)
            }
            val requestManager: RequestManager =
                    LocalContext.current.let { remember(it) { Glide.with(it) } }

            GlideImage(
                    modifier = Modifier
                            .height(with(density) { it.first.toDp() })
                            .width(with(density) { it.second.toDp() }),
                    model = if (needMapUrl) imageResource.primaryRes else url,
                    contentDescription = contentDescription,
                    loading = loadingDrawable?.let { placeholder(it) } ?: loadingPainter?.let { placeholder(it) },
                    failure = errorDrawable?.let { placeholder(it) } ?: errorPainter?.let { placeholder(it) },
                    contentScale = contentScale,
                    colorFilter = tint?.let { ColorFilter.tint(it) },
                    alignment = alignment
            ) {
                imageResource.thumbnailRes?.let { thumbnailRes ->
                    it.thumbnail(
                            requestManager
                                    .load(thumbnailRes)
                                    .onlyRetrieveFromCache(true)
                    )
                } ?: it
            }

        }
    }
}

@Preview
@Composable
internal fun DynamicImagePreview() {
    BonvoyTheme {
        //loaded from URL
        DynamicImage(
                url = "https://cache.marriott.com/content/dam/marriott-renditions/dm-static-renditions/continents/us-canada/en_us/bonvoy-organic/photo/2022-photoshoot/unlimited/assets/pdt-walking-through-fore17350-170498576254072-square.jpg",
                contentDescription = null,
                modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        //loaded from url
        DynamicImage(
                url = "https://cache.marriott.com/content/dam/marriott-renditions/dm-static-renditions/continents/us-canada/en_us/lifestyle/photo/2022-photoshoot/unlimited/assets/pdt-sedona-arizona-7-132063510185683-square.jpg",
                contentDescription = null,
                modifier = Modifier
                        .size(150.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        //loaded from local image resource
        DynamicImage(
                url = "marriott:///mobile/image/named/BookBrands_EB",
                contentDescription = null,
                modifier = Modifier
                        .size(150.dp)
        )
    }
}