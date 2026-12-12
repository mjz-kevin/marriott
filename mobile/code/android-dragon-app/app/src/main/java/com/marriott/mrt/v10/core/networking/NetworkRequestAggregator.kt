package com.marriott.mrt.v10.core.networking

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.request.IncludeParam
import com.marriott.mrt.v10.core.util.aggregateAndThrottle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * [NetworkRequestAggregator] is used to aggregate multiple network requests to same API endpoint
 * with different multiple Includes.
 *
 * Each call to [fetch] will wait for a short while, to see if there are other calls to the same API.
 * Any calls of [fetch] happening in this short period of time are then aggregated to one request
 * with the combined list of Includes.
 *
 * In addition to aggregating multiple includes, [NetworkRequestAggregator] will group requests
 * by `customerId`, so calls to [apiCall] have the same value.
 *
 * Additionally each instance can limit the number of includes it aggregates to a single request
 * via [maxIncludeCount].
 *
 * WHEN TO USE:
 * Get Requests of the Enterprise APIs that have includes can be aggregated.
 * Use cautiously and check with platform. The MAJORITY of APIs do not use this.
 */
class NetworkRequestAggregator<Include : RequestInclude, ResponseType>(
        private val maxIncludeCount: Int = Int.MAX_VALUE,
        aggregatorScope: CoroutineScope,
        private val apiCall: suspend (customerId: String, includes: IncludeParam) -> ResponseType,
) {
    private val requestTrigger: MutableSharedFlow<Pair<String, RequestTrigger<Include, ResponseType>>> =
            MutableSharedFlow()

    init {
        aggregatorScope.launch {
            requestTrigger
                    .aggregateAndThrottle(waitMillis = 10)
                    .groupByCustomerId()
                    .chunkTriggers(maxIncludeCount)
                    .map { trigger -> // Sort and unique includes, create single completion callback
                        val customerId = trigger.first
                        val triggers = trigger.second

                        val includes = triggers
                                .flatMap { it.includes }
                                .distinctBy { it.paramName }
                                .sortedBy { it.paramName }

                        val completion: (Either<ResponseType, Throwable>) -> Unit = { result ->
                            triggers.map { it.completable }.forEach { deferred ->
                                when (result) {
                                    is Either.Success -> deferred.complete(result.value)
                                    is Either.Failure -> deferred.completeExceptionally(result.reason)
                                }
                            }
                        }

                        Triple(customerId, includes, completion)
                    }
                    .collect { triple -> // Execute network api call
                        launch {
                            val customerId = triple.first
                            val includes = triple.second
                            val completion = triple.third
                            try {
                                val response = apiCall(customerId, buildIncludes(includes))

                                completion(Either.Success(response))
                            } catch (e: Exception) {
                                completion(Either.Failure(e))
                            }
                        }
                    }
        }
    }

    suspend fun fetch(
            customerId: String,
            includes: List<Include>
    ): Either<ResponseType, Exception> {
        if (includes.isEmpty()) {
            error("No includes asked")
        }
        if (includes.size > maxIncludeCount) {
            error("Too many includes asked (max count $maxIncludeCount): $includes")
        }

        val deferredResponse = CompletableDeferred<ResponseType>()

        requestTrigger.emit(Pair(customerId, RequestTrigger(includes, deferredResponse)))

        return try {
            Either.Success(deferredResponse.await())
        } catch (e: java.lang.Exception) {
            Either.Failure(e)
        }
    }
}

private fun <T> Flow<List<Pair<String, T>>>.groupByCustomerId() =
        flatMapMerge { triggers -> // Group triggers by customerId
            val triggersByCustomer = triggers.groupBy { it.first }

            flow {
                triggersByCustomer.forEach { trigger ->
                    emit(Pair(trigger.key, trigger.value.map { it.second }))
                }
            }
        }

private fun <T : RequestInclude, R> Flow<Pair<String, List<RequestTrigger<T, R>>>>.chunkTriggers(
        maxIncludeCount: Int
) =
        flatMapMerge { value -> // Chunk triggers to lists of max size maxIncludeCount
            val customerId = value.first
            val triggers = value.second

            val chunked =
                    triggers.fold(mutableListOf<MutableList<RequestTrigger<T, R>>>()) { chunks, trigger ->
                        val chunkWithSpace = chunks.firstOrNull { chunk ->
                            val chunkIncludeCount = chunk.sumOf { it.includes.size }
                            chunkIncludeCount + trigger.includes.size <= maxIncludeCount
                        }

                        if (chunkWithSpace != null) {
                            chunkWithSpace.add(trigger)
                        } else {
                            chunks.add(mutableListOf(trigger))
                        }

                        chunks
                    }

            flow {
                chunked.forEach { chunk -> emit(Pair(customerId, chunk)) }
            }
        }

private data class RequestTrigger<Include : RequestInclude, ResponseType>(
        val includes: List<Include>,
        val completable: CompletableDeferred<ResponseType>
)
