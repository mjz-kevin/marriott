package com.marriott.mrt.v10.core.deep_links

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.push.PushNotificationProvider.Companion.DESTINATION_URL
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.COBRAND_WEB_VIEW
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.GROUPS_RESLINK
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.NATIVE_CAMPAIGN_PAGE
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.SEARCH_OPTIONS
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Value
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Defines constants that support deep links for the app.
 *
 * The Marriott deep link schema is:
 * marriott://mobile?fid={screen}&{param}={someValue}
 *
 * The app also supports some http web deep links for things like property details and search results.
 *
 * Documentation for Android and iOS deep links can be found here:
 * https://confluence.marriott.com/display/DBU4/Deep+Link+Requirements#DeepLinkRequirements-MarriottDeepLinks
 */
object DeepLinkUtils {
    private val TAG = DeepLinkUtils::class.java.simpleName

    /**
     * Method checks if the given URL is a deeplink URL
     */
    fun isDeepLink(url: String) = url.toUri().isMarriottScheme()
    fun isHttpLink(url: String) = url.startsWith(Value.SCHEME_HTTP, ignoreCase = true)
            || url.startsWith(Value.SCHEME_HTTPS, ignoreCase = true)

    // excluding marriott and http/https
    fun isThirdPartyAppDeepLink(url: String): Boolean {
        return !url.startsWith(Value.SCHEME_MARRIOTT) && !isHttpLink(url)
    }

    fun getErrorMessageResId(url: String): Int? {
        return when {
            url.startsWith(DeepLinkConstants.ThirdPartyAppSchemes.SCHEME_WEIXIN_BUSINESS) -> R.string.UNABLE_TO_OPEN_WEIXIN_MINI_PROGRAM
            // we may have other third party deeplink in the feature
            else -> null
        }
    }

    /**
     * Method checks if the given URL has query parameters
     */
    fun hasParams(url: String) = url.toUri().queryParameterNames.isNotEmpty()

    /**
     * Check if the provided URL is a Branch.io deeplink URL
     */
    fun isBranchIODeepLink(url: String) = url.startsWith("https://${BuildConfig.BRANCH_IO_LINK}") ||
            url.startsWith("https://${BuildConfig.BRANCH_IO_ALT_LINK}") ||
            url.startsWith("https://${BuildConfig.BRANCH_IO_SUBDOMAIN_LINK}")

    /**
     * Check if the provided URL is a deep link to initialize Adobe Griffon/Assurance.
     */
    fun isAdobeGriffonDeepLink(url: String) =
            url.contains(Value.ADOBE_GRIFFON_PARAM_NAME, true)

    fun parseUri(uri: String) = parseUri(uri.toUri())

    fun parseUri(uri: Uri) = if (uri.isMarriottScheme()) {
        // marriott:// deep links
        parseDeepLinkMarriott(uri)
    } else {
        // https:// deep links
        parseDeepLinkHttp(uri)
    }

    fun Uri.isMarriottScheme(): Boolean = scheme?.lowercase() in listOf(Value.SCHEME_MARRIOTT, Value.SCHEME_MARRIOTT_CN)

    fun createDeepLinkUri(url: String?, map: Map<String, String> = emptyMap()): Uri = try {
        Uri.parse(url).buildUpon().let {
            map.forEach { entry ->
                it.appendQueryParameter(entry.key, entry.value)
            }
            it.build()
        }
    } catch (ex: Exception) {
        createDeepLinkUri(map)
    }

    fun isBooking(deepLinkParams: Map<String, String?>): Boolean = Screen.isBooking(deepLinkParams[Param.FUNCTION_ID])

    fun isSignIn(deepLinkParams: Map<String, String?>): Boolean = Screen.isSignIn(deepLinkParams[Param.FUNCTION_ID])

    /**
     * Method to create a deep link URI
     *
     *  For matching the key:
     *  Destination_url need to to be lowercase to match the already lowered keys in the map
     *  so we ignoreCase
     *
     * Then for the Co brand web view deeplink after the key is matched
     * The Destination Url will not be converted to lower case or the url will not load in the web view
     */
    fun createDeepLinkUri(map: Map<String, String>): Uri {
        val builder = Uri.Builder()
        builder.scheme(Value.SCHEME_MARRIOTT_CN)
                .authority("mobile")

        val isCoBrandWebView = map.values.any { it.equals(COBRAND_WEB_VIEW, ignoreCase = true) }
        map.forEach { (key, value) ->
            val caseValue = if (isCoBrandWebView && key.equals(DESTINATION_URL, ignoreCase = true)) {
                value
            } else {
                value.lowercase()
            }
            builder.appendQueryParameter(key.lowercase(), caseValue)
        }
        return builder.build()
    }

    /**
     * Utility to manage creating Pending Intents from deeplinks
     */
    fun buildPendingIntent(context: Context, map: Map<String, String>): PendingIntent {
        return MRTNavigationBuilder(
                createDeepLinkUri(map)
        ).buildPendingIntent(context)
    }

    fun buildPendingIntent(context: Context, uri: Uri): PendingIntent = MRTNavigationBuilder(
            uri
    ).buildPendingIntent(context)

    /**
     * Get the FID for the Intent
     */
    fun fidForIntent(intent: Intent?): String? =
            intent?.data?.getQueryParameter(Param.FUNCTION_ID)

    /**
     * Parse the provided marriott:// deep link Uri into a Map of it's query parameter keys and
     * values. Supported params and values are defined in [DeepLinkUtils].
     *
     *
     *  For the Co brand web view deeplink
     *  The Destination Url can not be converted to lower case or the url will not load in the web view
     */
    private fun parseDeepLinkMarriott(data: Uri): Map<String, String?> =
        data.queryParameterNames.associateBy(
            { it.lowercase() },
            { key ->
                data.getQueryParameter(key).run {
                    // keep original url for ncp page
                    when {
                        !data.toString().contains(COBRAND_WEB_VIEW) || !data.isNCPDeeplink() -> {
                            this?.lowercase()
                        }

                        else -> this
                    }
                }
            }
        )

    fun Uri.isNCPDeeplink() = getQueryParameter(Param.FUNCTION_ID).equals(NATIVE_CAMPAIGN_PAGE, true)

    /**
     * True when this is a marriott/marriottcn deep link whose [Param.FUNCTION_ID] (any query key casing)
     * is handled by [Screen.isNewDeepLinkFlowFid] (matched case-insensitively).
     */
    fun Uri.isNewDeepLinkFlow(): Boolean =
        isMarriottScheme() && getQueryParameterIgnoreCase(Param.FUNCTION_ID)?.let(Screen::isNewDeepLinkFlowFid) == true

    fun Uri.getQueryParameterIgnoreCase(name: String): String? =
        queryParameterNames.firstOrNull { it.equals(name, ignoreCase = true) }
            ?.let { getQueryParameter(it) }

    fun Uri.isBopDeeplink() = getQueryParameter(Param.FUNCTION_ID).equals(SEARCH_OPTIONS, true)

    fun Uri.isReslinkDeeplink() = getQueryParameter(Param.FUNCTION_ID).equals(GROUPS_RESLINK, true)

    /**
     * Parse the provided https:// deep link Uri into a map of keys and values. Supported params and
     * values are defined in [DeepLinkUtils].
     *
     * Any web deep links the app supports should be implemented here
     */
    private fun parseDeepLinkHttp(data: Uri): Map<String, String?> = when {
        data.path?.startsWith(Value.PATH_PREFIX_HOTELS_TRAVEL, true) == true -> {
            parseDeepLinkHttpHotelDetails(data)
        }

        data.path?.startsWith(Value.PATH_PREFIX_HOTEL_SEARCH, true) == true -> {
            parseDeepLinkHttpSearchResults(data)
        }

        data.path?.startsWith(Value.PATH_PREFIX_RESET_PASSWORD, true) == true -> {
            parseDeepLinkHttpChangePassword(data)
        }

        else -> {
            // unknown web deep link - should never happen
            TLogger.w(TAG, "Unhandled web deep link: $data")
            emptyMap()
        }
    }

    /**
     * Parse https:// deep link for hotel details
     * Expected structure: /hotels/travel/{propertyCode}-{description}/{optional additional data}
     */
    private fun parseDeepLinkHttpHotelDetails(data: Uri): Map<String, String?> =
            data.pathSegments.getOrNull(2)?.substringBefore("-")?.let { propertyCode ->
                mapOf(
                        Param.FUNCTION_ID to Screen.HOTEL_INFO,
                        Param.MARSHA_CODE to propertyCode
                )
            } ?: emptyMap()

    /**
     * Parse https:// deep link for search results
     * Expected structure: /hotel-search/{city}.hotels.{state}.{country}.travel/{optional additional data}
     */
    private fun parseDeepLinkHttpSearchResults(data: Uri): Map<String, String?> {
        val pathParts = data.pathSegments.getOrNull(1)?.split(".")
        return if (pathParts != null &&
                pathParts.size >= 5 &&
                pathParts[1].equals(Value.PATH_HOTEL, true) &&
                (
                        pathParts[4].equals(Value.PATH_TRAVEL, true) ||
                                pathParts[4].equals(Value.PATH_TRAVEL_SLASH, true)
                        )
        ) {
            mapOf(
                    Param.FUNCTION_ID to Screen.SEARCH_RESULT,
                    Param.CITY to pathParts[0].replace("-", " "),
                    Param.STATE_CODE to pathParts[2].replace("-", " "),
                    Param.COUNTRY_CODE to pathParts[3].replace("-", " ")
            )
        } else {
            // unknown web deep link - should never happen
            TLogger.w(TAG, "Unhandled web deep link: $data")
            emptyMap()
        }
    }

    /**
     * Parse https:// deep link for change password
     * Expected structure: /newpasswordform.mi?resettoken={resettoken}
     */
    private fun parseDeepLinkHttpChangePassword(data: Uri): Map<String, String?> =
            data.getQueryParameter(Param.RESET_TOKEN)?.let { token ->
                mapOf(
                        Param.FUNCTION_ID to Screen.RESET_TOKEN,
                        Param.RESET_TOKEN to token
                )
            } ?: emptyMap()

    /**
     * Encodes the given URL using UTF-8 encoding. This method should be used to encode the URL
     * where URL is being passed as data (esp in nav graphs) to avoid the conflict with XML syntaxes.
     *
     * This method checks the device's Android version. If the version is Tiramisu (API level 33) or above,
     * it uses the `URLEncoder.encode` method with `StandardCharsets.UTF_8`. For lower versions, it uses
     * the default `URLEncoder.encode` method.
     *
     * @param url The URL to be encoded.
     * @return The encoded URL as a String.
     */
    fun encodeUrl(url: String): String = if (DeviceUtils.Versions.isTiramisuOrAbove()) {
        URLEncoder.encode(url, StandardCharsets.UTF_8)
    } else {
        URLEncoder.encode(url)
    }

    /**
     * Decodes the given URL using UTF-8 encoding.
     *
     * This method checks the device's Android version. If the version is Tiramisu (API level 33) or above,
     * it uses the `URLDecoder.decode` method with `StandardCharsets.UTF_8`. For lower versions, it uses
     * the default `URLDecoder.decode` method.
     *
     * @param url The URL to be decoded.
     * @return The decoded URL as a String.
     */
    fun decodeUrl(url: String): String = if (DeviceUtils.Versions.isTiramisuOrAbove()) {
        URLDecoder.decode(url, StandardCharsets.UTF_8)
    } else {
        URLDecoder.decode(url)
    }

}
