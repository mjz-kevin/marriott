package com.marriott.mrt.network.monitoring.internal.support

import android.content.Context
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.network.monitoring.R
import com.marriott.mrt.network.monitoring.api.BodyDecoder
import com.marriott.mrt.network.monitoring.api.NetworkMonitoringInfoCollector
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransaction
import okhttp3.Request
import okio.Buffer
import okio.ByteString
import okio.IOException

internal class RequestProcessor(
        private val context: Context,
        private val collector: NetworkMonitoringInfoCollector,
        private val maxContentLength: Long,
        private val headersToRedact: Set<String>,
        private val bodyDecoders: List<BodyDecoder>,
) {
    val tag = "RequestProcessor"
    fun process(
            request: Request,
            transaction: HttpTransaction,
    ) {
        processMetadata(request, transaction)
        processPayload(request, transaction)
        collector.onRequestSent(transaction)
    }

    private fun processMetadata(
            request: Request,
            transaction: HttpTransaction,
    ) {
        transaction.apply {
            requestHeadersSize = request.headers.byteCount()
            request.headers.redact(headersToRedact).let {
                setRequestHeaders(it)
                setGraphQlOperationName(it)
            }
            populateUrl(request.url)
            graphQlDetected = isGraphQLRequest(this.graphQlOperationName, request)

            requestDate = System.currentTimeMillis()
            method = request.method
            requestContentType = request.body?.contentType()?.toString()
            requestPayloadSize = request.body?.contentLength()
        }
    }

    @Suppress("ReturnCount")
    private fun processPayload(
            request: Request,
            transaction: HttpTransaction,
    ) {
        val body = request.body ?: return
        if (body.isOneShot()) {
            TLogger.i(tag, "Skipping one shot request body")
            return
        }
        if (body.isDuplex()) {
            TLogger.i(tag, "Skipping duplex request body")
            return
        }

        val requestSource =
            try {
                Buffer().apply { body.writeTo(this) }
            } catch (e: IOException) {
                TLogger.e(tag, "Failed to read request payload", e)
                return
            }
        val limitingSource = LimitingSource(requestSource.uncompress(request.headers), maxContentLength)

        val contentBuffer = Buffer().apply { limitingSource.use { writeAll(it) } }

        val decodedContent = decodePayload(request, contentBuffer.readByteString())
        transaction.requestBody = decodedContent
        transaction.isRequestBodyEncoded = decodedContent == null
        if (decodedContent != null && limitingSource.isThresholdReached) {
            transaction.requestBody += context.getString(R.string.networkmonitoring_body_content_truncated)
        }
    }

    private fun decodePayload(
        request: Request,
        body: ByteString,
    ) = bodyDecoders.asSequence()
        .mapNotNull { decoder ->
            try {
                TLogger.i(tag, "Decoding with: $decoder")
                decoder.decodeRequest(request, body)
            } catch (e: IOException) {
                TLogger.e(tag, "Decoder $decoder failed to process request payload", e)
                null
            }
        }.firstOrNull()

    private fun isGraphQLRequest(
        graphQLOperationName: String?,
        request: Request,
    ) = graphQLOperationName != null ||
        request.url.pathSegments.contains("graphql") ||
        request.url.host.contains("graphql")
}
