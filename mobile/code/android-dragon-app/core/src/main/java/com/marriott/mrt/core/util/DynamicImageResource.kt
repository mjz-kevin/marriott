package com.marriott.mrt.core.util

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.Drawable
import android.net.Uri
import com.marriott.mrt.core.util.ImageConstants.Dimensions
import com.marriott.mrt.core.util.ImageConstants.Hosts
import com.marriott.mrt.core.util.ImageConstants.Hosts.toAbsoluteImageUrl
import com.marriott.mrt.core.util.ImageConstants.RCAdobeAsset

/**
 * Wrapper class that allows us to provide a primary resource (optimized URL or local resource) and
 * optionally a thumbnail resource.
 */
data class DynamicImageResource(val primaryRes: Any?, val thumbnailRes: String?) {

    companion object {
        /**
         * Map the URL by host to determine if any manipulations are needed. Akamai and RC Adobe Asset hosts
         * can use query parameters to specify size, quality, etc. A local host (marriott://)
         * will use local resources for the image.
         */
        fun mapUrl(url: String?, context: Context, width: Int, height: Int): DynamicImageResource {
            // some urls come without a host & schema (like from DAC) - first check and add a default host if this is the case
            val fullUrl = url?.toAbsoluteImageUrl()

            return when {
                Hosts.supportImageManipulation(fullUrl) ->
                    mapUrlForAkamai(mapUrlForAkamaiCobrand(fullUrl!!), width, height)
                Hosts.isAEM(fullUrl) -> mapUrlForAEM(fullUrl!!, width, height)
                Hosts.isLocal(fullUrl) -> mapUrlForLocalResource(fullUrl!!, context)
                Hosts.isRCAdobeAsset(fullUrl) -> mapUrlForRCAdobeAsset(fullUrl!!, width)
                else -> DynamicImageResource(fullUrl, null)
            }
        }

        /**
         * This method checks if the URL includes any Cobrand keywords and, if found, replaces the
         * cache.marriott.com or cache.marriott.com.cn base URL with marriott.com.
         *
         * This is done to resolve an issue where some cobrand images aren't correctly supporting Akamai
         * image parameters when loaded from cache.marriott.com, but they do work from marriott.com.
         *
         * Ex:
         * https://cache.marriott.com.cn/marriottassets/search/homepage/app/Chase-Boundless-450x282.png?quality=75
         * https://marriott.com/marriottassets/search/homepage/app/Chase-Boundless-450x282.png?quality=75
         *
         */
        private fun mapUrlForAkamaiCobrand(url: String): String =
                if (url.contains("chase", true) ||
                    url.contains("cobrand", true)
                ) {
                    url.replace(Hosts.HOST_CACHE_MARRIOTT, Hosts.HOST_MARRIOTT, true)
                        .replace(Hosts.HOST_CACHE_MARRIOTT_CHINA, Hosts.HOST_MARRIOTT, true)
                } else {
                    url
                }

        /**
         * Modify the URL with Akamai query parameters to optimize our image loads. This will map the width
         * and height to the correct bucket size and provide the [DynamicImageResource] with the new Akamai URL and
         * optionally a thumbnail URL if available.
         */
        private fun mapUrlForAkamai(url: String, width: Int, height: Int): DynamicImageResource =
                Dimensions.getDimenBucket(width, height).let { dimens ->
                    DynamicImageResource(dimens.toAkamaiUrl(url), dimens.thumbnailBucket?.toAkamaiUrl(url))
                }

        /**
         * Modify the URL with AEM query parameters to optimize our image loads. This will map the width
         * and height to the correct bucket size and provide the [DynamicImageResource] with the new AEM URL and
         * optionally a thumbnail URL if available.
         */
        private fun mapUrlForAEM(url: String, width: Int, height: Int): DynamicImageResource =
                Dimensions.getDimenBucket(width, height).let { dimens ->
                    DynamicImageResource(dimens.toAEMUrl(url), dimens.thumbnailBucket?.toAEMUrl(url))
                }

        /**
         * Use the URL to identify and return an [DynamicImageResource] with either a local [Drawable] or null if a
         * matching resource isn't found.
         */
        @SuppressLint("DiscouragedApi")
        private fun mapUrlForLocalResource(url: String, context: Context): DynamicImageResource =
                DynamicImageResource(
                        context.resources.getIdentifier(
                                Uri.parse(url).lastPathSegment?.lowercase(),
                                "drawable",
                                context.packageName
                        )
                                .takeIf { resId ->
                                    resId > 0
                                },
                        null
                )

        /**
         * Modify the URL with Adobe Asset query parameters to optimize our image loads.
         */
        private fun mapUrlForRCAdobeAsset(url: String, width: Int): DynamicImageResource =
                DynamicImageResource(
                        RCAdobeAsset.getViewPortParam(width)
                                ?.let { Uri.parse(url).buildUpon().encodedQuery(it).build().toString() }
                                ?: url,
                        null
                )

    }
}
