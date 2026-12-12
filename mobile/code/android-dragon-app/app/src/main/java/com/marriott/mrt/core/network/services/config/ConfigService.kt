package com.marriott.mrt.core.network.services.config

import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.network.services.config.response.KillSwitchResponse
import com.marriott.mrt.core.network.services.config.response.LateCheckoutDisabledPropertiesResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Url

interface ConfigService {
    companion object {
        private const val MOBILE_CONFIG = "mobileconfig_cn.json"
        private const val MOBILE_CONTENT = "mobilecontent_cn.json"
        private const val FEATURE_FLAGS = "featureflags_android_cn.json"
        private const val DTT_PROPERTIES = "dtt_cn.json"
    }

    /**
     * Call to get the core config data for the app. This includes information related to forced
     * upgrades, base urls, and other data to support app features.
     *
     *
     * This request optionally accepts an If-Modified-Since header. This is a value in the format:
     * Wed, 13 Feb 2019 12:42:38 GMT
     *
     *
     * If the API data has been modified since the date provided, the data will be sent with a 200
     * response code.
     *
     *
     * If the API data has not been modified since the date provided, no data will be sent with a
     * 304 response code.
     *
     *
     * If no date is provided (null), Retrofit will not add the header and the full response data
     * will be sent with a 200 response code.
     *
     * @param ifModifiedSince
     * Optional If-Modified-Since header value in the format: Wed, 13 Feb 2019 12:42:38 GMT.
     * If null is provided, the header will not be added to the request.
     *
     * @return a [Response] object for the [HashMap]
     */
    @GET(MOBILE_CONFIG)
    suspend fun getConfig(
            @Header(
                    HeaderKeys.IF_MODIFIED_SINCE
            ) ifModifiedSince: String?
    ): Response<HashMap<String, Any>>

    /**
     * Call to get the core content data for the app. This includes member benefits links, welcome
     * messages, check-in messaging, etc.
     *
     *
     * This request optionally accepts an If-Modified-Since header. This is a value in the format:
     * Wed, 13 Feb 2019 12:42:38 GMT
     *
     *
     * If the API data has been modified since the date provided, the data will be sent with a 200
     * response code.
     *
     *
     * If the API data has not been modified since the date provided, no data will be sent with a
     * 304 response code.
     *
     *
     * If no date is provided (null), Retrofit will not add the header and the full response data
     * will be sent with a 200 response code.
     *
     * @param ifModifiedSince
     * Optional If-Modified-Since header value in the format: Wed, 13 Feb 2019 12:42:38 GMT.
     * If null is provided, the header will not be added to the request.
     *
     * @return a [Response] object for the [ContentResponse]
     */
    @GET(MOBILE_CONTENT)
    suspend fun getContent(
            @Header(HeaderKeys.IF_MODIFIED_SINCE) ifModifiedSince: String?
    ): Response<ContentResponse>

    /**
     * Call to get the JSON array of properties for which late checkout is disabled. The URL for
     * this is returned in the [ConfigResponse] return by getConfig().
     *
     * @param ifModifiedSince Optional If-Modified-Since header value in the format: Wed, 13 Feb 2019 12:42:38 GMT.
     * If null is provided, the header will not be added to the request.
     * @param url             The URL of the JSON array. This is returned in the [ConfigResponse] returned by
     * getConfig().
     * @return A [Response] object containing [LateCheckoutDisabledPropertiesResponse] of properties for which checkout is disabled
     */
    @GET
    suspend fun getLateCheckoutDisabledProperties(
            @Header(HeaderKeys.IF_MODIFIED_SINCE) ifModifiedSince: String?,
            @Url url: String?
    ): Response<LateCheckoutDisabledPropertiesResponse>

    /**
     * Call to get the JSON array of feature flags values. The URL for this is returned in the
     * [HashMap] format
     *
     * @return a [Response] object containing [HashMap] of feature flags (key - value pair)
     */
    @GET(FEATURE_FLAGS)
    suspend fun getAllFeatureFlagsValue(
            @Header(HeaderKeys.IF_MODIFIED_SINCE) ifModifiedSince: String?
    ): Response<HashMap<String, Any>>

    /**
     * Call to check the Kill Switch status.
     *
     * @param ifModifiedSince Optional If-Modified-Since header value in the format: Wed, 13 Feb 2019 12:42:38 GMT.
     * If null is provided, the header will not be added to the request.
     *
     * @return A [Response] object for [KillSwitchResponse]
     */
    @GET
    suspend fun checkKillSwitch(
            @Header(HeaderKeys.IF_MODIFIED_SINCE) ifModifiedSince: String?,
            @Url url: String = AppConfig.KILL_SWITCH_ENDPOINT
    ): Response<KillSwitchResponse>

    /**
     * Call to get the list of property IDs that the mobile app should hit DTT UXL for,
     * when the DTT FFs are ON.
     *
     * @param ifModifiedSince
     * Optional If-Modified-Since header value in the format: Wed, 13 Feb 2019 12:42:38 GMT.
     * If null is provided, the header will not be added to the request.
     *
     * @return a [Response] object for the [HashMap]
     */
    @GET(DTT_PROPERTIES)
    suspend fun getDTTProperties(
            @Header(HeaderKeys.IF_MODIFIED_SINCE) ifModifiedSince: String?
    ): Response<HashMap<String, Any>>
}
