package com.marriott.mrt.core.util

import android.net.Uri

/**
 * Represents a width/height that will be used to request images from the backend. Defining these as
 * predetermined set of buckets that are shared across platforms (Android and iOS) ensures that the
 * backend cache is used efficiently.
 *
 * @param width the width to request from the backend
 * @param height the height to request from the backend
 * @param maxWidth the max view width this bucket supports. This allows us to upscale the images
 * locally some, just enough that there's no noticeable loss in image quality but we don't have to
 * jump up a full bucket size when hitting the backend.
 * @param maxHeight the max view height this bucket supports. This allows us to upscale the images
 * locally some, just enough that there's no noticeable loss in image quality but we don't have to
 * jump up a full bucket size when hitting the backend.
 * @param thumbnailBucket a bucket that can optionally be used as a thumbnail image while this
 * image is fetched from the backend.
 */
data class DimenBucket(
        val width: Int,
        val height: Int,
        val maxWidth: Int = width,
        val maxHeight: Int = height,
        val thumbnailBucket: DimenBucket?
) {

    /**
     * Take the provided Akamai [url] and append the necessary query parameters to it for this bucket.
     */
    fun toAkamaiUrl(url: String) =
            Uri.parse(url).buildUpon()
                    .appendQueryParameter(
                            ImageConstants.Akamai.Param.FIT,
                            ImageConstants.Akamai.Value.getFitValue("$width", "$height")
                    )
                    .build()
                    .toString()

    /**
     * Take the provided AEM/Scene7 [url] and append the necessary query parameters to it for this bucket.
     */
    fun toAEMUrl(url: String) =
            Uri.parse(url).buildUpon()
                    .appendQueryParameter(
                            ImageConstants.AEM.Param.FIT,
                            ImageConstants.AEM.Value.FIT_CROP_0
                    )
                    .appendQueryParameter(
                            ImageConstants.AEM.Param.WIDTH,
                            "$width"
                    )
                    .appendQueryParameter(
                            ImageConstants.AEM.Param.HEIGHT,
                            "$height"
                    )
                    .build()
                    .toString()
}
