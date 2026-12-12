package com.marriott.mrt.v10.core.networking

import com.apollographql.apollo3.ApolloCall
import com.apollographql.apollo3.ApolloClient
import com.apollographql.apollo3.api.ApolloResponse
import com.apollographql.apollo3.api.ExecutionContext
import com.apollographql.apollo3.exception.ApolloHttpException
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidBrandsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCobrandFOCMutation
import com.marriott.mrt.bonvoy_api.gql.GQLAppInterface
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.getExecutionContext
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.isInstanceOf
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Test

class GQLEndpointTest {

    private val client = mockk<OkHttpClient>(relaxed = true)

    //mocked functions that will allow us to ensure they are fired.
    private val breadCrumbTrack = mockk<(String, String) -> Unit>(relaxed = true)
    private val apiErrorTrack = mockk<(String?, String?, String?) -> Unit>(relaxed = true)

    //set as var so we can control from test.
    private var isDeviceConnected = true

    private val endpoint = GQLEndpoint {
        endpoint = "https://test.com"
        okHttpClient = client
        appCallback = object : GQLAppInterface {
            override fun breadCrumb(method: String, details: String) {
                breadCrumbTrack.invoke(method, details)
            }

            override fun isDeviceConnected(): Boolean {
                return isDeviceConnected
            }

            override fun getConnectionError(): String {
                return "connection error"
            }

            override fun trackAPIError(system: String?, errorCode: String?, message: String?) {
                apiErrorTrack.invoke(system, errorCode, message)
            }
        }
    }

    @Test
    fun `query should return success`() = runBlocking {
        //Mock the apollo Client
        mockkConstructor(ApolloClient.Builder::class)
        val mockedApolloClient = mockk<ApolloClient>()
        every { constructedWith<ApolloClient.Builder>().build() } returns mockedApolloClient

        //Mock the response & execution context
        val mockResponse = mockk<ApolloResponse<AndroidBrandsQuery.Data>>()
        every { mockResponse.hasErrors() } returns false
        mockkStatic(ApolloResponse<*>::getExecutionContext)
        every { any<ApolloResponse<*>>().getExecutionContext() } returns ExecutionContext.Empty

        //Mock the Apollo Call and Execution of it.
        val apolloCall = mockk<ApolloCall<AndroidBrandsQuery.Data>>()
        every { apolloCall.addHttpHeader(any(), any()) } returns apolloCall
        every { mockedApolloClient.query(any<AndroidBrandsQuery>()) } returns apolloCall
        coEvery { apolloCall.execute() } returns mockResponse

        isDeviceConnected = true
        //perform test
        val result = endpoint.query(queryToExecute = AndroidBrandsQuery(), headers = mapOf("key" to "value"))

        //ensure it is returning successful
        result isInstanceOf Either.Success::class.java
        verify { breadCrumbTrack.invoke(any<String>(), any<String>()) }
        verify(exactly = 0) { apiErrorTrack.invoke(any(), any(), any()) }
        verify { apolloCall.addHttpHeader("key", "value") }
    }

    @Test
    fun `query should return failure`() = runBlocking {
        //Mock the apollo Client
        mockkConstructor(ApolloClient.Builder::class)
        val mockedApolloClient = mockk<ApolloClient>()
        every { constructedWith<ApolloClient.Builder>().build() } returns mockedApolloClient

        //Mock the response & execution context
        val mockResponse = mockk<ApolloResponse<AndroidBrandsQuery.Data>>()
        every { mockResponse.hasErrors() } returns false
        mockkStatic(ApolloResponse<*>::getExecutionContext)
        every { any<ApolloResponse<*>>().getExecutionContext() } returns ExecutionContext.Empty

        //Mock the Apollo Call and Execution of it.
        val apolloCall = mockk<ApolloCall<AndroidBrandsQuery.Data>>()
        every { mockedApolloClient.query(any<AndroidBrandsQuery>()) } returns apolloCall
        coEvery { apolloCall.execute() } throws ApolloHttpException(
                statusCode = 400,
                headers = emptyList(),
                body = null,
                message = "some error",
        )

        isDeviceConnected = true
        //perform test
        val result = endpoint.query(AndroidBrandsQuery())

        //ensure it is returning failure
        result isInstanceOf Either.Failure::class.java
        verify(exactly = 0) { breadCrumbTrack.invoke(any<String>(), any<String>()) }
        verify { apiErrorTrack.invoke(any(), any(), any()) }
    }

    @Test
    fun `query should return failure device not connected`() = runBlocking {
        //Mock the apollo Client
        mockkConstructor(ApolloClient.Builder::class)
        val mockedApolloClient = mockk<ApolloClient>()
        every { constructedWith<ApolloClient.Builder>().build() } returns mockedApolloClient

        //Mock the response & execution context
        val mockResponse = mockk<ApolloResponse<AndroidBrandsQuery.Data>>()
        every { mockResponse.hasErrors() } returns false
        mockkStatic(ApolloResponse<*>::getExecutionContext)
        every { any<ApolloResponse<*>>().getExecutionContext() } returns ExecutionContext.Empty

        //Mock the Apollo Call and Execution of it.
        val apolloCall = mockk<ApolloCall<AndroidBrandsQuery.Data>>()
        every { mockedApolloClient.query(any<AndroidBrandsQuery>()) } returns apolloCall
        coEvery { apolloCall.execute() } throws ApolloHttpException(
                statusCode = 400,
                headers = emptyList(),
                body = null,
                message = "some error",
        )

        isDeviceConnected = false
        //perform test
        val result = endpoint.query(AndroidBrandsQuery())

        //ensure it is returning failure
        result isInstanceOf Either.Failure::class.java
        verify(exactly = 0) { breadCrumbTrack.invoke(any<String>(), any<String>()) }
        verify { apiErrorTrack.invoke(any(), any(), any()) }
    }

    @Test
    fun `mutate should return success`() = runBlocking {
        //Mock the apollo Client
        mockkConstructor(ApolloClient.Builder::class)
        val mockedApolloClient = mockk<ApolloClient>()
        every { constructedWith<ApolloClient.Builder>().build() } returns mockedApolloClient

        //Mock the response & execution context
        val mockResponse = mockk<ApolloResponse<AndroidCobrandFOCMutation.Data>>()
        every { mockResponse.hasErrors() } returns false
        mockkStatic(ApolloResponse<*>::getExecutionContext)
        every { any<ApolloResponse<*>>().getExecutionContext() } returns ExecutionContext.Empty

        //Mock the Apollo Call and Execution of it.
        val apolloCall = mockk<ApolloCall<AndroidCobrandFOCMutation.Data>>()
        every { apolloCall.addHttpHeader(any(), any()) } returns apolloCall
        every { mockedApolloClient.mutation(any<AndroidCobrandFOCMutation>()) } returns apolloCall
        coEvery { apolloCall.execute() } returns mockResponse

        isDeviceConnected = true
        //perform test
        val result = endpoint.mutate(
            mutationToExecute = AndroidCobrandFOCMutation(id = "id", offerId = "offerId"),
            headers = mapOf("key" to "value")
        )

        //ensure it is returning successful
        result isInstanceOf Either.Success::class.java
        verify { breadCrumbTrack.invoke(any<String>(), any<String>()) }
        verify(exactly = 0) { apiErrorTrack.invoke(any(), any(), any()) }
        verify { apolloCall.addHttpHeader("key", "value") }
    }

    @Test
    fun `mutate should return failure when success with errors`() = runBlocking {
        //Mock the apollo Client
        mockkConstructor(ApolloClient.Builder::class)
        val mockedApolloClient = mockk<ApolloClient>()
        every { constructedWith<ApolloClient.Builder>().build() } returns mockedApolloClient

        //Mock the response & execution context
        val mockResponse = mockk<ApolloResponse<AndroidCobrandFOCMutation.Data>>()
        every { mockResponse.hasErrors() } returns true
        mockkStatic(ApolloResponse<*>::getExecutionContext)
        every { any<ApolloResponse<*>>().getExecutionContext() } returns ExecutionContext.Empty

        //Mock the Apollo Call and Execution of it.
        val apolloCall = mockk<ApolloCall<AndroidCobrandFOCMutation.Data>>()
        every { apolloCall.addHttpHeader(any(), any()) } returns apolloCall
        every { mockedApolloClient.mutation(any<AndroidCobrandFOCMutation>()) } returns apolloCall
        coEvery { apolloCall.execute() } returns mockResponse

        isDeviceConnected = true
        //perform test
        val result = endpoint.mutate(
            mutationToExecute = AndroidCobrandFOCMutation(id = "id", offerId = "offerId"),
            headers = mapOf("key" to "value")
        )

        //ensure it is returning successful
        result isInstanceOf Either.Failure::class.java
        verify { breadCrumbTrack.invoke(any<String>(), any<String>()) }
        verify { apolloCall.addHttpHeader("key", "value") }
    }

    @Test
    fun `mutate should return failure`(): Unit = runBlocking {
        //Mock the apollo Client
        mockkConstructor(ApolloClient.Builder::class)
        val mockedApolloClient = mockk<ApolloClient>()
        every { constructedWith<ApolloClient.Builder>().build() } returns mockedApolloClient

        //Mock the response & execution context
        val mockResponse = mockk<ApolloResponse<AndroidCobrandFOCMutation.Data>>()
        every { mockResponse.hasErrors() } returns false
        mockkStatic(ApolloResponse<*>::getExecutionContext)
        every { any<ApolloResponse<*>>().getExecutionContext() } returns ExecutionContext.Empty

        //Mock the Apollo Call and Execution of it.
        val apolloCall = mockk<ApolloCall<AndroidCobrandFOCMutation.Data>>()
        every { mockedApolloClient.mutation(any<AndroidCobrandFOCMutation>()) } returns apolloCall
        coEvery { apolloCall.execute() } throws ApolloHttpException(
                statusCode = 400,
                headers = emptyList(),
                body = null,
                message = "some error",
        )

        //perform test
        val result = endpoint.mutate(AndroidCobrandFOCMutation(id = "id", offerId = "offerId"))

        //ensure it is returning failure
        result isInstanceOf Either.Failure::class.java
        verify(exactly = 0) { breadCrumbTrack.invoke(any<String>(), any<String>()) }
        verify { apiErrorTrack.invoke(any(), any(), any()) }
    }
}
