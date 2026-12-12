package com.marriott.mrt.v10.core.util

import android.net.Uri
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_NON_PROD_DOMAIN
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_PROD_DOMAIN
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.FUNCTION_ID
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.MBOP_OFFER_ID
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.MBOP_OFFER
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import java.net.URL

object URLUtils {

    /**
     * 1. If the URL represents a valid MBOP Offer, returns the offer ID.
     * Extracts the offer ID number from the end of the path segment after "/offers/".
     * See examples below.
     *
     * Aries
     *
     * Single Property Offer Details Page:
     * https://www.marriott.com/offers/fun-filled-quarantine-stay-package-in-hong-kong-OFF-19568?propertycode=HKGFP
     * --> OFF-19568
     *
     * Multi Property Offer Details Page:
     * https://www.marriott.com/offers/suiten-your-stay-in-the-us-and-canada-1355717
     * --> 1355717
     *
     * AEM
     *
     * Single Property Offer Details Page:
     * https://www.marriott.com/en/offers/fun-filled-quarantine-stay-package-in-hong-kong-off-19568/hkgfp-four-points-hong-kong-tung-chung
     * --> OFF-19568
     *
     * Multi Property Offer Details Page (currently in UAT only):
     * https://www.marriott.com/en/offers/suiten-your-stay-in-the-us-and-canada-1355717
     * --> 1355717
     *
     * 2. If the url is a MBOP offer deeplink, returns the offer ID.
     * marriott://mobile?fid=mbo&oid=OFF-76397
     * --> OFF-76397
     *
     * 3. For other deepLinks we return null
     */
    fun getMBOPOfferId(url: String): String? {
        if (DeepLinkUtils.isDeepLink(url)) {
            // handling offer deeplink
            return if (isOfferDeepLink(url)) {
                url.substringAfter("$MBOP_OFFER_ID=").substringBefore("&")
            } else {
                // otherwise get exception when trying to process deep link urls
                // (ex. marriott://mobile?fid=SR&ct=NewYork&st=NY&cn=US)
                null
            }
        }

        return getOfferID(url)
    }

    private fun getOfferID(url: String): String? =
        try {
            val segments = URL(url).path.split("/")
            extractOfferID(segments)
        } catch (exception: Exception) {
            CrashReporter.logFailureBreadCrumb(
                    currentClass = URLUtils::class.java,
                    methodName = "MBOPUrl",
                    errorMessage = "Error parsing MBOP url: ${exception.localizedMessage}"
            )
            null
        }

    private fun extractOfferID(segments: List<String>): String? =
        segments.indexOf("offers").zeroOrNegativeToNull()?.let { index ->
            segments.getOrNull(index + 1)?.split("-")?.let { list ->
                if (list.firstOrNull { it.equals("OFF", ignoreCase = true) } != null) {
                    "OFF-${list.last()}"
                } else {
                    list.last()
                }
            }
        }

    /**
     * Check if the Url requires browser authentication or not
     */
    fun isBrowserAuthRequired(url: String) =
            (DeviceUtils.BonvoyBuildConfig.isProd() && url.contains(HVMB_PROD_DOMAIN, true)) ||
                    (DeviceUtils.BonvoyBuildConfig.isProd().not() && url.contains(HVMB_NON_PROD_DOMAIN, true))

    /**
     * Returns url with query params. Example use case is to send user to custom's brand reservation
     * search site with data prefilled.
     *
     * @param url - baseUrl
     * @param map - map of desired query map
     */
    fun getVerificationUrl(
            url: String,
            map: Map<String, String>
    ): String? =
            try {
                Uri.parse(url).buildUpon().let {
                    map.forEach { entry ->
                        it.appendQueryParameter(entry.key, entry.value)
                    }
                    it.build()
                }.toString()
            } catch (exeception: Exception) {
                TLogger.d("URLUtils", "${exeception.message}")
                null
            }

    /**
     * Checks if the deep link represents an offer.
     */
    private fun isOfferDeepLink(url: String) = url.contains("$FUNCTION_ID=$MBOP_OFFER")
}
