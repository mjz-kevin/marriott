package com.marriott.mrt.bonvoy_components.composables

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.core.net.toUri
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.core.util.ImageConstants.Hosts

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun AImage(
    imageSource: ImageSource,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    tint: Color? = null,
) {
    if (LocalInspectionMode.current) {
        Box(
            modifier = modifier
                .background(LocalBonvoyColors.current.actionBackground)
        ) {
            Text(
                text = "Preview Placeholder for $imageSource",
                type = Text.Type.BODY,
                textSize = Text.Size.XX_SMALL,
                colorType = Text.ColorType.INVERSE
            )
        }
    } else {
        GlideImage(
            modifier = modifier,
            model = when (imageSource) {
                is ImageSource.Url -> imageSource.url
                is ImageSource.ResId -> imageSource.id
            },
            contentDescription = contentDescription,
            contentScale = contentScale,
            colorFilter = tint?.let { ColorFilter.tint(it) },
        )
    }
}

sealed interface ImageSource {
    @JvmInline
    value class ResId(@param:DrawableRes val id: Int) : ImageSource

    @JvmInline
    value class Url(val url: String) : ImageSource

    companion object {

        @Composable
        fun parse(url: String): ImageSource {
            val context = LocalContext.current
            return when {
                Hosts.isLocal(url) -> mapUrlForLocalResource(url, context)
                else -> Url(url)
            }
        }

        @Suppress("DiscouragedApi")
        private fun mapUrlForLocalResource(url: String, context: Context): ImageSource {
            val resId = context.resources.getIdentifier(
                url.toUri().lastPathSegment?.lowercase(),
                "drawable",
                context.packageName
            ).takeIf { id ->
                id > 0
            }
            return if (resId != null) {
                ResId(resId)
            } else {
                Url(url)
            }
        }
    }

}
