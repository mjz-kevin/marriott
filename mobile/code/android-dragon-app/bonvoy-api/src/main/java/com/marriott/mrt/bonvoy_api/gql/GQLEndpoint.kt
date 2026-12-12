package com.marriott.mrt.bonvoy_api.gql

import com.apollographql.apollo3.ApolloClient
import com.apollographql.apollo3.api.ApolloResponse
import com.apollographql.apollo3.api.Mutation
import com.apollographql.apollo3.api.Query
import com.apollographql.apollo3.exception.ApolloHttpException
import com.apollographql.apollo3.network.http.DefaultHttpEngine
import com.apollographql.apollo3.network.http.HttpEngine
import com.apollographql.apollo3.network.http.HttpInfo
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.Endpoint
import com.marriott.mrt.bonvoy_api.network.EndpointConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

/**
 * An abstraction for our GQL interactions through Apollo
 *
 * Takes in an EndpointConfigAction block that lets you set the endpoint, okhttpClient, appcallback and more.
 *
 * @property endPoint(Required) - the url endpoint for the service we are calling.
 * @property okHttpClient(Required) - the OkHttpClient that is to be used for network calls
 * @property appCallback (Required)- an interface used to perform various actions such as leave analytics or logs in the app
 * @property interceptors - a list of interceptors to be applied to this endpoint only
 * @property authenticator - an Authenticator to be used for this okhttp client
 * @property certPinner - a cert pinner to be applied to the client only if it is provided.
 */

class GQLEndpoint(
        endpointConfigAction: EndpointConfig.() -> Unit
) : Endpoint(endpointConfigAction) {

    private val appCallback = endpointConfig.appCallback!!
    private var apolloClient: ApolloClient? = null

    private suspend fun getApolloClient(): ApolloClient {
        if (apolloClient == null) {
            apolloClient = ApolloClient.Builder()
                    .serverUrl(endpointConfig.endpoint!!)
                    .httpEngine(prepareHttpEngine())
                    .build()
        }

        return apolloClient!!//guaranteed to be non-null here.
    }

    /**
     * Utility to customize the okHTTP Client with the provided interceptors and arguments and
     * return an HttpEngine that abstracts away okhttp for the Apollo framework.
     */
    private suspend fun prepareHttpEngine(): HttpEngine {
        return DefaultHttpEngine(prepareOkhttpClient())
    }

    suspend fun <D : Query.Data> query(
            queryToExecute: Query<D>,
            headers: Map<String, String> = emptyMap(),
            dispatcher: CoroutineContext = Dispatchers.IO
    ): Either<GQLResponse<D>, GQLError> = withContext(dispatcher) {
        val call = getApolloClient().query(queryToExecute)
        val operationName = queryToExecute.name()

        //add customer headers
        headers.forEach { header ->
            call.addHttpHeader(header.key, header.value)
        }

        try {
            val data = call.execute()

            appCallback.breadCrumb(
                    method = "query",
                    details = "Query Await Complete for $operationName"
            )

            if (data.hasErrors()) {
                trackApiError(data)
            }

            val gqlResponse = GQLResponse(
                    response = data.data,
                    operationName = operationName,
                    headers = findHeaders(data),
                    error = data.errors,
                    hasError = data.hasErrors()
            )

            Either.Success(gqlResponse)
        } catch (e: Exception) {
            trackApiError(operationName, e)

            val gqlError = GQLError(
                    errors = listOf(e.toApolloError()).buildErrorList(),
                    operationName = operationName
            )

            Either.Failure(gqlError)
        }
    }

    suspend fun <D : Mutation.Data> mutate(
            mutationToExecute: Mutation<D>,
            headers: Map<String, String> = emptyMap(),
            dispatcher: CoroutineContext = Dispatchers.IO
    ): Either<GQLResponse<D>, GQLError> = withContext(dispatcher) {
        val call = getApolloClient().mutation(mutationToExecute)
        val operationName = mutationToExecute.name()

        //add customer headers
        headers.forEach { header ->
            call.addHttpHeader(header.key, header.value)
        }

        try {
            val data = call.execute()

            appCallback.breadCrumb(
                    method = "query",
                    details = "Query Await Complete for $operationName"
            )

            if (data.hasErrors()) {
                trackApiError(data)

                val gqlError = GQLError(
                        errors = data.errors.buildErrorList(),
                        operationName = operationName
                )

                Either.Failure(gqlError)
            } else {
                val gqlResponse = GQLResponse(
                        response = data.data,
                        operationName = operationName,
                        headers = findHeaders(data)
                )

                Either.Success(gqlResponse)
            }

        } catch (e: Exception) {
            trackApiError(operationName, e)

            val gqlError = GQLError(
                    errors = listOf(e.toApolloError()).buildErrorList(),
                    operationName = operationName
            )

            Either.Failure(gqlError)
        }
    }

    /**
     * Utility that checks to see if device is online and then adds network error to list if not
     */
    private fun List<ApolloError>?.buildErrorList(): List<ApolloError>? {
        return if (!appCallback.isDeviceConnected()) {
            mutableListOf<ApolloError>().apply {
                add(newApolloError(message = appCallback.getConnectionError()))
                this@buildErrorList?.let { addAll(it) }
            }
        } else {
            this
        }
    }

    /**
     * Method retrieves the headers from the response
     */
    private fun findHeaders(data: ApolloResponse<*>) = mutableMapOf<String, String>().apply {
        data.getExecutionContext()[HttpInfo]?.headers?.forEach { header ->
            put(header.name, header.value)
        }
    }

    private fun trackApiError(data: ApolloResponse<*>) {
        data.errors?.firstOrNull()?.let { error ->
            appCallback.trackAPIError(
                    system = data.operation.name(),
                    errorCode = error.getHttpStatusCode()?.toString(),
                    message = error.message
            )
        }
    }

    private fun trackApiError(operationName: String, exception: Exception) {
        appCallback.trackAPIError(
                system = operationName,
                errorCode = (exception as? ApolloHttpException)?.statusCode?.toString(),
                message = exception.message
        )
    }

}

/**
 * Because of how the ExecutionContext is returned from the Apollo Response, we have to
 * move it to an extension function to access to allow us to unit test this appropriately.
 */
fun ApolloResponse<*>.getExecutionContext() = executionContext
