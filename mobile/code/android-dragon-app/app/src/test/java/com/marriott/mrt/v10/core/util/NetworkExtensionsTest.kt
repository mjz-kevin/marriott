package com.marriott.mrt.v10.core.util

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGuestServicesAndServiceRequestsQuery
import com.marriott.mrt.bonvoy_api.gql.ApolloError
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.util.NetworkExtensions.asApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.gqlToEmbraceProperties
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.NetworkExtensions.reason
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toGenericError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

class NetworkExtensionsTest : MarriottBaseTest() {
    private val contentResolver = mockk<MRTContentResolver>(relaxed = true)

    @Test
    fun `Test GQL error to Generic Error`() {
        val message = "some message"
        val fallBackMessage = "fallback"
        val errorCode = 400
        val operationName = "operation"
        val error =
            ApolloError(
                message = message,
                extensions = mapOf(Pair("httpStatus", errorCode)),
                locations = null,
                path = null,
                nonStandardFields = null
            )
        val test = GQLError(
                errors = listOf(error),
                operationName = operationName
        )

        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns fallBackMessage
        val result = test.toGenericError(contentResolver)

        result.message isEqualTo fallBackMessage
        result.httpStatus isEqualTo errorCode
    }

    @Test
    fun `GQL Response to API Error`() {
        val message = "some message"
        val errorCode = 400
        val operationName = "operation"
        val error =
            ApolloError(
                message = message,
                extensions = mapOf(Pair("httpStatus", errorCode)),
                locations = null,
                path = null,
                nonStandardFields = null
            )

        val test = GQLResponse<AndroidGuestServicesAndServiceRequestsQuery.Data>(
                response = null,
                operationName = operationName,
                hasError = true,
                error = listOf(error)
        )
        val result = test.toApiError()

        result.message isEqualTo message
        result.httpStatus isEqualTo errorCode
        result.system isEqualTo operationName
    }

    @Test
    fun `Network Response to API Error with userFailure`() {
        val message = "some message"
        val fallBackMessage = "fallback"
        val errorCode = 400
        val providedCode = "401"
        val operationName = "operation"

        val test = mockk<NetworkResponse>()
        every {
            test.userFailureMessage
        } returns message

        every {
            test.httpStatusCode
        } returns errorCode

        every {
            test.requestUrl
        } returns operationName

        val result = test.asApiError(fallBackMessage, providedCode)

        result.message isEqualTo message
        result.code isEqualTo providedCode
        result.httpStatus isEqualTo errorCode
        result.system isEqualTo operationName
    }

    @Test
    fun `Network Response to API Error with NO userFailure`() {
        val message = "some message"
        val fallBackMessage = "fallback"
        val errorCode = 400
        val providedCode = "401"
        val operationName = "operation"

        val test = mockk<NetworkResponse>()
        every {
            test.userFailureMessage
        } returns null

        every {
            test.message
        } returns message

        every {
            test.httpStatusCode
        } returns errorCode

        every {
            test.requestUrl
        } returns operationName

        val result = test.asApiError(fallBackMessage, providedCode)

        result.message isEqualTo message
        result.code isEqualTo providedCode
        result.httpStatus isEqualTo errorCode
        result.system isEqualTo operationName
    }

    @Test
    fun `Network Response to API Error with NO userFailure or Message`() {
        val message = "some message"
        val fallBackMessage = "fallback"
        val errorCode = 400
        val operationName = "operation"

        val test = mockk<NetworkResponse>()
        every {
            test.userFailureMessage
        } returns null

        every {
            test.message
        } returns null

        every {
            test.httpStatusCode
        } returns errorCode

        every {
            test.requestUrl
        } returns operationName

        val result = test.asApiError(fallBackMessage, null)

        result.message isEqualTo fallBackMessage
        result.code isEqualTo "HTTP Status $errorCode"
        result.httpStatus isEqualTo errorCode
        result.system isEqualTo operationName
    }

    @Test
    fun `Network Response MapToEither - Failure`() {
        val message = "some message"
        val fallBackMessage = "fallback"
        val errorCode = 400
        val operationName = "operation"

        val test = mockk<NetworkResponse>()
        every {
            test.userFailureMessage
        } returns null

        every {
            test.message
        } returns null

        every {
            test.httpStatusCode
        } returns errorCode

        every {
            test.requestUrl
        } returns operationName

        every {
            test.isHttpStatusCodeSuccess
        } returns false

        val result = test.mapToEither(fallback = fallBackMessage) {}

        result isInstanceOf Either.Failure::class.java
    }

    @Test
    fun `Network Response MapToEither - Success`() {
        val message = "some message"
        val fallBackMessage = "fallback"
        val errorCode = 200
        val operationName = "operation"

        val test = mockk<NetworkResponse>()
        every {
            test.userFailureMessage
        } returns null

        every {
            test.message
        } returns null

        every {
            test.httpStatusCode
        } returns errorCode

        every {
            test.requestUrl
        } returns operationName

        every {
            test.isHttpStatusCodeSuccess
        } returns true

        val result = test.mapToEither(fallback = fallBackMessage) {}

        result isInstanceOf Either.Success::class.java
    }

    @Test
    fun `API Error to Reason message`() {
        val message = "some message"
        val fallBackMessage = "fallback"
        val errorCode = 400
        val code = "some code"
        val operationName = "operation"

        val test = ApiError(
                message = message,
                code = code,
                httpStatus = errorCode,
                system = operationName
        )

        val result = test.reason(fallBackMessage)

        result isEqualTo message
    }

    @Test
    fun `API Error to Reason code`() {
        val message = null
        val fallBackMessage = "fallback"
        val errorCode = 400
        val code = "some code"
        val operationName = "operation"

        val test = ApiError(
                message = message,
                code = code,
                httpStatus = errorCode,
                system = operationName
        )

        val result = test.reason(fallBackMessage)

        result isEqualTo code
    }

    @Test
    fun `API Error to Reason httpsStatus`() {
        val message = null
        val fallBackMessage = "fallback"
        val errorCode = 400
        val code = null
        val operationName = "operation"

        val test = ApiError(
                message = message,
                code = code,
                httpStatus = errorCode,
                system = operationName
        )

        val result = test.reason(fallBackMessage)

        result isEqualTo errorCode.toString()
    }

    @Test
    fun `API Error to Reason fallback`() {
        val message = null
        val fallBackMessage = "fallback"
        val errorCode = null
        val code = null
        val operationName = "operation"

        val test = ApiError(
                message = message,
                code = code,
                httpStatus = errorCode,
                system = operationName
        )

        val result = test.reason(fallBackMessage)

        result isEqualTo fallBackMessage
    }

    @Test
    fun `API Error to Embrace Properties`() {
        val message = "some message"
        val errorCode = 400
        val code = "some code"
        val operationName = "operation"

        val test = ApiError(
                message = message,
                code = code,
                httpStatus = errorCode,
                system = operationName
        )

        val result = test.gqlToEmbraceProperties()

        result.size isEqualTo 2
        result[CrashReporter.CrashReporterConstants.PROPERTY_STATUS_CODE] isEqualTo errorCode
        result[CrashReporter.CrashReporterConstants.PROPERTY_ERROR_MESSAGE] isEqualTo message
    }

    @Test
    fun `GQL to Optional`() {
        val test = "optional"
        val result = test.toOptional<String>()
        result.getOrNull() isEqualTo test
    }
}
