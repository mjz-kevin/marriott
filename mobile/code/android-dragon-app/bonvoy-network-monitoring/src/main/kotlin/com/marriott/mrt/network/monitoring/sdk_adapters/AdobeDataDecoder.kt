package com.marriott.mrt.network.monitoring.sdk_adapters

import com.marriott.mrt.network.monitoring.api.BodyDecoder
import okio.ByteString
import kotlin.text.Charsets.UTF_8

/**
 * Specific decoder class for Adobe Data. Adobe response doesnt not contain Content-Encoding header, therefore,
 * we need to decode their data manually.
 */
internal object AdobeDataDecoder : BodyDecoder {

    override fun decodeRequest(request: okhttp3.Request, body: ByteString): String {
        return body.string(UTF_8)
    }

    override fun decodeResponse(response: okhttp3.Response, body: ByteString): String {
        return body.string(UTF_8)
    }
}
