package com.marriott.mrt.v10.core.networking.common_services

import okhttp3.Interceptor
import okhttp3.Response
import java.nio.charset.Charset
import android.text.Html
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.HttpResponseStatus

object CommonNetworkInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (response.code == HttpResponseStatus.ERROR_FORBIDDEN) {
            try {
                val responseBody = response.body
                val contentLength = responseBody?.contentLength()
                val source = responseBody?.source()
                source?.request(Long.MAX_VALUE)
                val buffer = source?.buffer
                var charset: Charset? = Charset.forName("UTF-8")
                val contentType = responseBody?.contentType()
                if (contentType != null) {
                    charset = contentType.charset(charset)
                }
                if (buffer != null && contentLength?.toInt() != 0 && charset != null) {
                    val result = buffer.clone().readString(charset)
                    val referenceCode = getReferenceCode(result)
                    val props = mutableMapOf<String, Any>()
                    props[PROPS_URL_KEY] = request.url.toString()
                    props[PROPS_REFERENCE_CODE_KEY] = referenceCode
                    CrashReporter.logWarning(LOGGING_TITLE, referenceCode, props)
                }
            } catch (e: Exception) {
                CrashReporter.logWarning(
                        title = TAG,
                        message = e.message,
                        throwable = e)
            }
        }

        return response
    }

    private fun getReferenceCode(payload: String): String {
        val startIndex = payload.indexOf(REFERENCE_CODE_PREFIX)
        if (startIndex == -1) {
            return NO_FOUND_REFERENCE_CODE
        }

        val subPayload = payload.substring(startIndex + REFERENCE_CODE_PREFIX.length)
        val endIndex = subPayload.indexOf(REFERENCE_CODE_SUFFIX)
        if (endIndex == -1) {
            return NO_FOUND_REFERENCE_CODE
        }

        val referenceCodeString = subPayload.substring(0, endIndex)
        return Html.fromHtml(referenceCodeString, Html.FROM_HTML_MODE_LEGACY).toString()
    }

    private const val TAG = "CommonNetworkInterceptor"
    private const val NO_FOUND_REFERENCE_CODE = "No reference code"
    private const val REFERENCE_CODE_PREFIX = "Reference&#32;&#35;"
    private const val REFERENCE_CODE_SUFFIX = "\n"
    private const val LOGGING_TITLE = "403 ERROR"
    private const val PROPS_URL_KEY = "url"
    private const val PROPS_REFERENCE_CODE_KEY = "referenceCode"
}