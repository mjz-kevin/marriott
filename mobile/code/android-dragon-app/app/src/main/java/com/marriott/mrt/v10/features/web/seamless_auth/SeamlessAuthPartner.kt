package com.marriott.mrt.v10.features.web.seamless_auth

import android.net.Uri
import androidx.core.net.toUri
import com.apollographql.apollo3.api.http.DefaultHttpRequestComposer.Companion.appendQueryParameters
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_DEFAULT_LLE_URL
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_DEFAULT_URL
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_NON_PROD_DOMAIN
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_PROD_DOMAIN
import com.marriott.mrt.v10.core.config.EndpointConstants.Mididi.MIDIDI_AUTH_ERROR_PATH
import com.marriott.mrt.v10.core.config.EndpointConstants.Sonder.SONDER_DEFAULT_LLE_URL
import com.marriott.mrt.v10.core.config.EndpointConstants.Sonder.SONDER_DEFAULT_URL
import com.marriott.mrt.v10.core.config.EndpointConstants.Sonder.SONDER_NON_PROD_DOMAIN
import com.marriott.mrt.v10.core.config.EndpointConstants.Sonder.SONDER_PROD_DOMAIN
import com.marriott.mrt.v10.features.web.qrv_corporate.view_model.QrvCorporateWebViewModel.Companion.QRV_ERROR_CODE_QUERY_PARAM
import com.marriott.mrt.v10.features.web.qrv_corporate.view_model.QrvCorporateWebViewModel.Companion.SEAMLESS_AUTH_ERROR_CODE
import java.net.URLEncoder
import java.util.Locale

private const val HVMB_REQUEST_CLIENT_ID_HEADER_VALUE = "hvmi"
private const val SONDER_REQUEST_CLIENT_ID_HEADER_VALUE = "sonder"
private const val MCOM_REQUEST_CLIENT_ID_HEADER_VALUE = "marriott_mcom"
const val MCOM_CLIENT_ID_PAR_HEADER_VALUE = "android_app"
private const val MCOM_URL_PREFIX = "https://www.marriott.com/loyalty/redeem/transfer-points/"
private const val QRV_CORPORATE_CLIENT_ID_PAR_HEADER_VALUE = "HRQRV_AUTH"
const val QRV_PORTAL_IS_BOOKING_QUERY_PARAM = "isBooking"
const val QRV_CORPORATE_LOCALE = "locale"
private const val MI_DIDI_REQUEST_CLIENT_ID_HEADER_VALUE = "marriott_mcom" // future cn_marriott_android
private const val MI_DIDI_AUTH_ERROR_CACHE_BUSTER_PARAM = "_t"
private const val HVMB_QUERY_PARAM_REDIRECT_URL_KEY = "hvmiRedirectUrl"
private const val PROGRAM_PARTNER_QUERY_PARAM_REDIRECT_URL_KEY = "redirect_url"
private const val WEB_VIEW_HTTP_HEADER_AUTHORIZATION = "Authorization"
private const val QUERY_PARAM_CHANNEL_KEY = "channel"
private const val QUERY_PARAM_CHANNEL_VALUE = "MOBILE" // same here

enum class SeamlessAuthPartner {
    SONDER {
        override fun getDomain(): String = AppConfig.SONDER_DOMAIN

        override fun getPartnerDomain(): SeamlessAuthPartner = this

        override fun getClientId(): String = SONDER_REQUEST_CLIENT_ID_HEADER_VALUE

        // Sonder does not require url encoding, so we are just checking if url is empty
        override fun encodeUrlToUtf8(url: String): String {
            return if (BuildConfig.IS_PROD) {
                url.ifEmpty { SONDER_DEFAULT_URL }
            } else {
                url.replace(SONDER_PROD_DOMAIN, SONDER_NON_PROD_DOMAIN, true)
                    .ifEmpty {
                        SONDER_DEFAULT_LLE_URL
                    }
            }
        }

        override fun getLocaleQueryParam(): String? = null

        override fun getAuthHeaderKey(authManager: AuthManager): String = AppConfig.SONDER_WEB_HEADER_AUTHORIZATION_BASIC_DEV

        override fun getRedirectUrlQueryParam(): String = PROGRAM_PARTNER_QUERY_PARAM_REDIRECT_URL_KEY

        override fun getFailureUrl(destinationUrl: String): String = if (BuildConfig.IS_PROD) {
            SONDER_DEFAULT_URL
        } else {
            SONDER_DEFAULT_LLE_URL
        }
    },
    HVMB {
        override fun getDomain(): String = AppConfig.HVMB_DOMAIN

        override fun getPartnerDomain(): SeamlessAuthPartner = this

        override fun getClientId(): String = HVMB_REQUEST_CLIENT_ID_HEADER_VALUE

        override fun encodeUrlToUtf8(url: String): String {
            return if (BuildConfig.IS_PROD) {
                URLEncoder.encode(
                    url.ifEmpty { HVMB_DEFAULT_URL },
                    Charsets.UTF_8.name()
                )
            } else {
                URLEncoder.encode(
                    url.replace(HVMB_PROD_DOMAIN, HVMB_NON_PROD_DOMAIN, true)
                        .ifEmpty { HVMB_DEFAULT_LLE_URL },
                    Charsets.UTF_8.name()
                )
            }
        }

        override fun getLocaleQueryParam(): String? = null

        override fun getAuthHeaderKey(authManager: AuthManager): String = AppConfig.HVMB_WEB_HEADER_AUTHORIZATION_BASIC_DEV

        override fun getRedirectUrlQueryParam(): String = HVMB_QUERY_PARAM_REDIRECT_URL_KEY

        override fun getFailureUrl(destinationUrl: String) = HVMB_DEFAULT_URL
    },
    MCOM {
        override fun getDomain(): String = AppConfig.MCOM_DOMAIN

        override fun getPartnerDomain(): SeamlessAuthPartner = this

        override fun getClientId(): String = MCOM_REQUEST_CLIENT_ID_HEADER_VALUE

        override fun encodeUrlToUtf8(url: String): String {
            return url
        }

        override fun getLocaleQueryParam(): String? = null

        override fun getRedirectUrlQueryParam(): String = PROGRAM_PARTNER_QUERY_PARAM_REDIRECT_URL_KEY

        override fun getAuthHeaderKey(authManager: AuthManager): String = authManager.getBasicToken()

        override fun getFailureUrl(destinationUrl: String) = destinationUrl

        override fun additionalCheck(url: String, uri: Uri) = url.startsWith(MCOM_URL_PREFIX)
    },

    QRV_CORPORATE {
        override fun getDomain(): String = AppConfig.QRV_CORPORATE_DOMAIN

        override fun getPartnerDomain(): SeamlessAuthPartner = this

        override fun getClientId(): String = QRV_CORPORATE_CLIENT_ID_PAR_HEADER_VALUE

        override fun getFailureUrl(destinationUrl: String) = AppConfig.QRV_CORPORATE_PAR_DOMAIN.appendQueryParameters(
            mapOf(
                Pair(QRV_ERROR_CODE_QUERY_PARAM, SEAMLESS_AUTH_ERROR_CODE)
            )
        )

        override fun getRedirectUrlQueryParam(): String = PROGRAM_PARTNER_QUERY_PARAM_REDIRECT_URL_KEY

        override fun getLocaleQueryParam(): String? {
            val locale = Locale.getDefault()
            return if (locale == Locale.CANADA_FRENCH) {
                locale.toLanguageTag()
            } else {
                locale.language
            }
        }

        override fun encodeUrlToUtf8(url: String): String = url

        override fun getAuthHeaderKey(authManager: AuthManager): String = authManager.getBasicToken()
    },

    MI_DIDI {
        override fun getDomain(): String = AppConfig.MIDIDI_DOMAIN

        override fun getPartnerDomain(): SeamlessAuthPartner = this

        override fun getClientId(): String = MI_DIDI_REQUEST_CLIENT_ID_HEADER_VALUE

        override fun getFailureUrl(destinationUrl: String) =
            authErrorUrlWithFreshTimestamp(
                "https://${AppConfig.MIDIDI_DOMAIN}$MIDIDI_AUTH_ERROR_PATH",
            )

        override fun getRedirectUrlQueryParam(): String = PROGRAM_PARTNER_QUERY_PARAM_REDIRECT_URL_KEY

        override fun getLocaleQueryParam(): String? = null

        override fun encodeUrlToUtf8(url: String): String = url

        override fun getAuthHeaderKey(authManager: AuthManager): String = authManager.getBasicToken()

        override fun additionalCheck(url: String, uri: Uri) = uri.path?.trim('/') == "didi"
    };

    abstract fun getDomain(): String
    abstract fun getPartnerDomain(): SeamlessAuthPartner
    abstract fun getClientId(): String
    abstract fun getFailureUrl(destinationUrl: String): String
    protected abstract fun getRedirectUrlQueryParam(): String
    protected abstract fun encodeUrlToUtf8(url: String): String
    protected abstract fun getLocaleQueryParam(): String?
    protected abstract fun getAuthHeaderKey(authManager: AuthManager): String

    protected open fun additionalCheck(url: String, uri: Uri): Boolean = true

    fun getAuthHeader(authManager: AuthManager): Pair<String, String> =
        Pair(
            WEB_VIEW_HTTP_HEADER_AUTHORIZATION,
            if (BuildConfig.IS_PROD) {
                authManager.getBasicToken()
            } else {
                getAuthHeaderKey(authManager)
            }
        )

    fun getRedirectUrl(
        redirectUrl: String,
        destinationUrl: String,
        seamlessAuthPartner: SeamlessAuthPartner
    ): String {
        var result = ""
        if (redirectUrl.isNotBlank()) {
            val channelQueryParam =
                Pair(QUERY_PARAM_CHANNEL_KEY, QUERY_PARAM_CHANNEL_VALUE)
            val encodedUrl =
                encodeUrlToUtf8(destinationUrl)

            val locale = getLocaleQueryParam()

            val queryParamPairs: List<Pair<String, String>> = buildList {
                add(channelQueryParam)

                if (locale != null) {
                    add(Pair(QRV_CORPORATE_LOCALE, locale))
                }

                if (seamlessAuthPartner == QRV_CORPORATE) {
                    // Extract isBookingQueryParam for qrv corporate
                    destinationUrl.toUri().getQueryParameter(QRV_PORTAL_IS_BOOKING_QUERY_PARAM)?.let {
                        add(Pair(QRV_PORTAL_IS_BOOKING_QUERY_PARAM, it))
                    }
                }

                add(Pair(getRedirectUrlQueryParam(), encodedUrl))
            }

            result = redirectUrl.appendQueryParameters(
                queryParamPairs.toMap()
            )
        }
        return result
    }

    fun isBrowserAuthRequired(url: String): Boolean {
        val uri = url.toUri()
        val hostMatch = uri.host?.endsWith(getDomain(), false) == true
        return hostMatch && additionalCheck(url, uri)
    }
}

fun getSeamlessAuthPartner(url: String): SeamlessAuthPartner? =
    when {
        SeamlessAuthPartner.QRV_CORPORATE.isBrowserAuthRequired(url) -> {
            SeamlessAuthPartner.QRV_CORPORATE
        }

        SeamlessAuthPartner.MCOM.isBrowserAuthRequired(url) -> {
            SeamlessAuthPartner.MCOM
        }

        SeamlessAuthPartner.HVMB.isBrowserAuthRequired(url) -> {
            SeamlessAuthPartner.HVMB
        }

        SeamlessAuthPartner.SONDER.isBrowserAuthRequired(url) -> {
            SeamlessAuthPartner.SONDER
        }

        SeamlessAuthPartner.MI_DIDI.isBrowserAuthRequired(url) -> {
            SeamlessAuthPartner.MI_DIDI
        }

        else -> null
    }

fun isMiDidiAuthErrorUrl(url: String): Boolean =
    url.contains(MIDIDI_AUTH_ERROR_PATH)

fun isMiDidiWebViewUrl(url: String): Boolean =
    when {
        url.isBlank() -> false
        else -> url.toUri().host?.endsWith(AppConfig.MIDIDI_DOMAIN, ignoreCase = false) == true
    }

fun authErrorUrlWithFreshTimestamp(url: String): String {
    if (!isMiDidiAuthErrorUrl(url)) return url
    return url.toUri().buildUpon()
        .clearQuery()
        .appendQueryParameter(MI_DIDI_AUTH_ERROR_CACHE_BUSTER_PARAM, System.currentTimeMillis().toString())
        .build()
        .toString()
}
