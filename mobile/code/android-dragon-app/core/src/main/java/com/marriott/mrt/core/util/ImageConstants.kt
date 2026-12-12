package com.marriott.mrt.core.util

import android.net.Uri
import com.marriott.mrt.core.logging.TLogger
import java.net.URI

/**
 * Constants used to identify and support the images loaded from various sources/hosts.
 */
object ImageConstants {

    /**
     * Specify constants and utilities used for our image dimensions, such as the various bucket
     * sizes we fetch images from the backend with.
     */
    object Dimensions {

        /**
         * "Listing" images - these are our most common images typically used in lists throughout the app.
         * The name is aligned between Android and iOS to make it easier to keep these in sync. The
         * width and height values should NOT be changed without coordinating between platforms to
         * ensure the backend image cache is used efficiently.
         */
        val LISTING = DimenBucket(500, 300, 620, 420, null)

        /**
         * "Standard" images - these are larger images that typically fill the width of the screen.
         * The name is aligned between Android and iOS to make it easier to keep these in sync. The
         * width and height values should NOT be changed without coordinating between platforms to
         * ensure the backend image cache is used efficiently.
         */
        val STANDARD = DimenBucket(1500, 1000, 1800, 1300, LISTING)

        /**
         * Get the [DimenBucket] for the provided width and height. These bucket sizes are the same
         * for both Akamai and AEM/Scene7 images so both hosts can use this.
         */
        fun getDimenBucket(width: Int, height: Int): DimenBucket =
                when {
                    // should only happen if view dimensions aren't available - default to standard to be safe
                    width <= 0 || height <= 0 -> STANDARD
                    width <= LISTING.maxWidth && height <= LISTING.maxHeight -> LISTING
                    width <= STANDARD.maxWidth && height <= STANDARD.maxHeight -> STANDARD
                    else -> DimenBucket(width, height, thumbnailBucket = STANDARD)
                }
    }

    /**
     * Specify constants used to identify hosts for image resources.
     */
    object Hosts {
        const val SCHEMA_HTTPS = "https://"
        const val HOST_LOCAL = "marriott://"
        const val HOST_MARRIOTT = "marriott.com"
        const val HOST_CACHE_MARRIOTT = "cache.marriott.com"
        const val HOST_CACHE_MARRIOTT_CHINA = "cache.marriott.com.cn"
        const val HOST_SCENE_7 = "s7d1.scene7.com"
        const val HOST_RC_ASSETS_ADOBE = "ritzcarlton-h.assetsadobe.com"

        /**
         * @return true if the provided url is for a local resource (marriott://)
         */
        fun isLocal(url: String?): Boolean =
                url?.startsWith(HOST_LOCAL, true) == true

        /**
         * Check if the provided url is an Akamai/Tencent endpoint. If true, these images can take
         * advantage of Akamai/Tencent's image manipulation capabilities to change their dimensions, aspect
         * ratio, quality, format, and file size.
         *
         * @return true if the provided url is an Akamai/Tencent endpoint
         */
        fun supportImageManipulation(url: String?): Boolean =
                buildList {
                    add(HOST_MARRIOTT)
                    add(HOST_CACHE_MARRIOTT)
                    DefaultImageSourceUrlHolder.getDefaultImageUrlHost()?.let { add(it) }
                }.any { url?.normalizeUrl()?.lowercase()?.startsWith(it) == true }

        /**
         * Check if the provided url is an AEM (Adobe Experience Manager) endpoint. If true, these
         * images can take advantage of AEM's image manipulation capabilities.
         *
         * @return true if the provided url is an AEM endpoint
         */
        fun isAEM(url: String?): Boolean =
                url?.normalizeUrl()?.startsWith(HOST_SCENE_7, true) == true

        /**
         * Check if the provided url is for a Ritz-Carlton Adobe asset. These primarily come from
         * the RC property file that's used to source local RC property data. If true, these images
         * can be requested in certain size buckets to improve performance.
         *
         * @return true if the provided url is for a Ritz-Carlton Adobe asset
         */
        fun isRCAdobeAsset(url: String?): Boolean =
                url?.normalizeUrl()?.startsWith(HOST_RC_ASSETS_ADOBE, true) == true

        /**
         * Remove anything from the URL that isn't needed to determine which host it's
         * associated with.
         */
        private fun String.normalizeUrl(): String =
                removePrefix("http://").removePrefix("https://").removePrefix("www.")

        /**
         * Converts a relative image URL to an absolute image URL if it isn't already.
         *
         * @return The absolute image URL or `null` if an exception occurs during conversion.
         */
        fun String.toAbsoluteImageUrl(): String? = try {
            if (isNullOrEmpty()) {
                this
            } else {
                val url = URI.create(this)
                val urlBuilder = StringBuilder()
                if (url.scheme.isNullOrEmpty()) {
                    urlBuilder.append(SCHEMA_HTTPS)
                } else {
                    urlBuilder.append("${url.scheme}://")
                }
                if (url.host.isNullOrEmpty()) {
                    urlBuilder.append(
                            DefaultImageSourceUrlHolder.getDefaultImageUrlHost()
                                    ?: HOST_CACHE_MARRIOTT
                    )
                } else {
                    urlBuilder.append(url.host)
                }
                if (!url.path.isNullOrEmpty()) {
                    urlBuilder.append(
                            url.path.let {
                                if (it.startsWith("/")) {
                                    it
                                } else {
                                    "/$it"
                                }
                            }
                    )
                }
                urlBuilder.toString()
            }
        } catch (e: Exception) {
            TLogger.e("ImageConstants", e.message, e)
            null
        }
    }

    /**
     * Specify constants and utilities for manipulating images provided by Akamai.
     *
     * Akamai image parsing documentation:
     * https://confluence.marriott.com/display/AND/Akamai+Image+Manipulation?preview=/6127741/6127743/EIM-Beta-Manual-v1.pdf
     */
    object Akamai {

        object Param {
            /**
             * Tell Akamai to return an image that fills both bounds while
             * respecting the aspect ratio. A wild character "*" can be used in place of either value if only
             * one bound should be considered.
             *
             * Use with [Value.getFitValue] to get the formatted value.
             *
             * Pattern: fit=around|width:height
             * Example: fit=around|1000:500
             */
            const val FIT = "fit"

            /**
             * Tell Akamai to return an image that is cropped exactly to the bounds
             * specified. A wild character "*" can be provided to keep the full size for a specific bound.
             *
             * An x and y offset is also provided to specify where the cropping should begin, with the
             * origin being in the top-left corner. A wild character "*" can be provided to center the cropping
             * along that axis.
             *
             * Use with [Value.getCropValue] to get the formatted value.
             *
             * Pattern: crop=width:height;x,y
             * Example: crop=500:500;*,*
             */
            const val CROP = "crop"

            /**
             * Tell Akamai to return an image that is resized exactly to the bounds
             * specified without respecting the aspect ratio. A wild character "*" can be used in place of
             * either value if only one bound should be considered. In this case the other bound will be set
             * so that the aspect ratio is maintained.
             *
             * Use with [Value.getResizeValue] to get the formatted value.
             *
             * Pattern: resize=width:height
             * Example: resize=500:*
             */
            const val RESIZE = "resize"

            /**
             * Tell Akamai to return an image in the specified format (jpg or png).
             */
            const val FORMAT = "output-format"

            /**
             * Tell Akamai to return an image with the specified quality. The quality must be a
             * value between 1 to 100 with 100 being the max quality.
             */
            const val QUALITY = "quality"
        }

        object Value {
            /**
             * The standardized width to provide to Akamai when the
             * IMAGE_CROPPING_STANDARDIZATION_WITH_IOS feature flag is enabled. This ensures both
             * platforms request the same images from Akamai so Akamai cache performance is
             * optimized.
             */
            const val WIDTH_STANDARDIZED = "1500"

            /**
             * The standardized height to provide to Akamai when the
             * IMAGE_CROPPING_STANDARDIZATION_WITH_IOS feature flag is enabled. This ensures both
             * platforms request the same images from Akamai so Akamai cache performance is
             * optimized.
             */
            const val HEIGHT_STANDARDIZED = "1000"

            const val FORMAT_JPG = "jpg"
            const val FORMAT_PNG = "png"
            const val QUALITY_HIGH = "75"

            /**
             * @return a value in the correct format to be used with the [Param.FIT] Akamai parameter
             */
            fun getFitValue(width: String, height: String) = "around|$width:$height"

            /**
             * @return a value in the correct format to be used with the [Param.CROP] Akamai parameter
             */
            fun getCropValue(width: String, height: String, xPos: String, yPos: String) =
                    "$width:$height;$xPos,$yPos"

            /**
             * @return a value in the correct format to be used with the [Param.RESIZE] Akamai parameter
             */
            fun getResizeValue(width: String, height: String) = "$width:$height"
        }

        /**
         * Parse the property code from the Akamai URL.
         * Expected patterns:
         * - https://cache.marriott.com.cn/marriottassets/marriott/{propertyCode}/{fileName}
         * - https://cache.marriott.com.cn/content/dam/marriott-renditions/{propertyCode}/{fileName}
         * - https://cache.marriott.com.cn/is/image/marriotts7prod/{{brandCode}-{propertyCode}-fileName}}
         */
        fun getPropertyCodeFromUrl(url: String): String? {
            val pathSegments = Uri.parse(url).pathSegments
            return when (pathSegments.getOrNull(0)?.lowercase()) {
                "marriottassets" -> pathSegments.getOrNull(2)?.uppercase()
                "content" -> pathSegments.getOrNull(3)?.uppercase()
                "is" -> pathSegments.getOrNull(3)?.split("-")?.getOrNull(1)?.uppercase()
                else -> return null
            }
        }

        /**
         * Parse the file name from the Akamai URL.
         * Expected patterns:
         * - https://cache.marriott.com.cn/marriottassets/marriott/{propertyCode}/{fileName}
         * - https://cache.marriott.com.cn/content/dam/marriott-renditions/{propertyCode}/{fileName}
         * - https://cache.marriott.com.cn/is/image/marriotts7prod/{{brandCode}-{propertyCode}-fileName}}
         */
        fun getFileNameFromUrl(url: String): String? {
            val pathSegments = Uri.parse(url).pathSegments
            return when (pathSegments.getOrNull(0)?.lowercase()) {
                "marriottassets" -> pathSegments.getOrNull(3)
                "content" -> pathSegments.getOrNull(4)
                "is" -> pathSegments.getOrNull(3)
                else -> return null
            }
        }
    }

    /**
     * Specify constants and utilities for manipulating images provided by Adobe Experience Manager (AEM).
     *
     * AEM image parsing documentation:
     * https://experienceleague.adobe.com/docs/dynamic-media-developer-resources/image-serving-api/image-serving-api/http-protocol-reference/command-reference/c-command-reference.html
     */
    object AEM {

        object Param {

            /**
             * Tell AEM how it should scale the image based on additional width (wid) and height
             * (hei) parameters.
             *
             * Pattern: fit=mode,upscale
             * Example: fit=crop,0
             */
            const val FIT = "fit"

            /**
             * Tell AEM what height you want the image to be scaled to based on the scale approach
             * specified by the "fit" parameter.
             */
            const val HEIGHT = "hei"

            /**
             * Tell AEM what width you want the image to be scaled to based on the scale approach
             * specified by the "fit" parameter.
             */
            const val WIDTH = "wid"
        }

        object Value {

            /**
             * Scale the image so it fills both the specified width (wid) and height (hei) parameters.
             * Disable upscaling (0) since we'll let the Android ImageView handle this with scaleType.
             */
            const val FIT_CROP_0 = "crop,0"
        }

        /**
         * Parse the property code from the AEM/Scene7 URL.
         * Expected patterns:
         * - https://s7d1.scene7.com/is/image/marriotts7prod/{{brandCode}-{propertyCode}-fileName}
         */
        fun getPropertyCodeFromUrl(url: String): String? {
            val index = 3
            return Uri.parse(url).pathSegments.getOrNull(index)?.split("-")?.getOrNull(1)
                    ?.uppercase()
        }

        /**
         * Parse the file name from the AEM/Scene7 URL.
         * Expected patterns:
         * - https://s7d1.scene7.com/is/image/marriotts7prod/{{brandCode}-{propertyCode}-fileName}
         */
        fun getFileNameFromUrl(url: String): String? =
                Uri.parse(url).pathSegments.getOrNull(3)
    }

    /**
     * Specify constants and utilities for manipulating images provided by Adobe Assets for RC.
     */
    object RCAdobeAsset {
        fun getViewPortParam(width: Int): String? = when {
            width <= 280 -> "\$SmallViewport50pct$"
            width <= 300 -> null // no query param results in a 300 width image
            width <= 350 -> "\$LargeViewport25pct$"
            width <= 384 -> "\$MedViewport50pct$"
            width <= 560 -> "\$SmallViewport100pct$"
            width <= 700 -> "\$LargeViewport50pct$"
            width <= 768 -> "\$MedViewport100pct$"
            width <= 1050 -> "\$LargeViewport75pct$"
            else -> "\$LargeViewport100pct$"
        }
    }

    /**
     * Get the property code from the provided [url]. This will determine which host (AEM, Akamai, etc.)
     * and parse the property code accordingly. If the host is unknown or the [url] doesn't match
     * an expected pattern, this will return null.
     */
    fun getPropertyCodeFromUrl(url: String): String? = when {
        Hosts.isAEM(url) -> AEM.getPropertyCodeFromUrl(url)
        Hosts.supportImageManipulation(url) -> Akamai.getPropertyCodeFromUrl(url)
        else -> null
    }

    /**
     * Get the file name from the provided [url]. This will determine which host (AEM, Akamai, etc.)
     * and parse the file name accordingly. If the host is unknown or the [url] doesn't match
     * an expected pattern, this will return null.
     */
    fun getFileNameFromUrl(url: String): String? = when {
        Hosts.isAEM(url) -> AEM.getFileNameFromUrl(url)
        Hosts.supportImageManipulation(url) -> Akamai.getFileNameFromUrl(url)
        else -> null
    }
}
