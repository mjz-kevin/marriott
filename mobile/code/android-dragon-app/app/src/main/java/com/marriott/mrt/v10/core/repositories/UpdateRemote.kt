package com.marriott.mrt.v10.core.repositories

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * This method should be used by repositories to perform any add/modify/delete operation to backend systems.
 *
 * A generic function for updating models to remote API.
 * Does the following sequence of things:
 * 1. emits Loading state
 * 2. fetches latest model and ETag from the remote API using [fetchRemoteModel]
 * 3. if the remote model is different from what we're trying to send,
 *   then calls the function to update remote with new model using [updateRemote]
 * 4. persists the model to local storage using [updateLocal]
 * 5. emits Success state
 *
 * OR emits Failure state if any of the steps above fail
 */
fun <T> updateRemote(
        newModel: T,
        fetchRemoteModel: suspend () -> Either<Pair<T, String?>, ApiError>,
        updateRemote: suspend (newModel: T, eTag: String?) -> Either<T, ApiError>,
        updateLocal: suspend (newModel: T) -> Either<Unit, ApiError>,
): Flow<LoadingState<Unit>> = flow {
    emit(LoadingState.Loading())

    val loadingState = when (val fetchRemoteModelResult = fetchRemoteModel()) {
        is Either.Failure -> LoadingState.Error(error = fetchRemoteModelResult.reason)
        is Either.Success -> {
            val eTag = fetchRemoteModelResult.value.second
            val remoteModel = fetchRemoteModelResult.value.first

            if (remoteModel != newModel) {
                when (val updateRemoteResult = updateRemote(newModel, eTag)) {
                    is Either.Failure -> LoadingState.Error(error = updateRemoteResult.reason)
                    is Either.Success -> {
                        updateLocal(newModel)
                        LoadingState.Success(Unit)
                    }
                }
            } else {
                updateLocal(newModel)
                LoadingState.Success(Unit)
            }
        }
    }
    emit(loadingState)
}

/**
 * This method should be used by repositories to perform any add/modify/delete operation to backend systems.
 *
 * A generic function for updating models to remote API.
 * Does the following sequence of things:
 * 1. emits Loading state
 * 2. fetches latest model and ETag from the remote API using [fetchRemoteModel]
 * 3. Send the remote model back on successful fetch along with the ETag using [updateRemote]
 * 4. persists the model to local storage using [updateLocal]
 * 5. emits Success state
 *
 * OR emits Failure state if any of the steps above fail
 */
fun <T> updateRemote(
        fetchRemoteModel: suspend () -> Either<Pair<T, String?>, ApiError>,
        updateRemote: suspend (newModel: T, eTag: String?) -> Either<T, ApiError>,
        updateLocal: suspend (newModel: T) -> Either<Unit, ApiError>,
): Flow<LoadingState<Unit>> = flow {
    emit(LoadingState.Loading())

    val loadingState = when (val fetchRemoteModelResult = fetchRemoteModel()) {
        is Either.Failure -> LoadingState.Error(error = fetchRemoteModelResult.reason)
        is Either.Success -> {
            val eTag = fetchRemoteModelResult.value.second
            val remoteModel = fetchRemoteModelResult.value.first

            when (val updateRemoteResult = updateRemote(remoteModel, eTag)) {
                is Either.Failure -> LoadingState.Error(error = updateRemoteResult.reason)
                is Either.Success -> {
                    updateLocal(updateRemoteResult.value)
                    LoadingState.Success(Unit)
                }
            }
        }
    }
    emit(loadingState)
}

/**
 * This method should be used by repositories to perform any add/modify/delete operation to backend systems.
 *
 * A generic function for updating models to remote API.
 * Does the following sequence of things:
 * 1. emits Loading state
 * 2. if the remote model is different from what we're trying to send,
 *   then calls the function to update remote with new model using [updateRemote]
 * 3. persists the model to local storage using [updateLocal]
 * 4. emits Success state
 *
 * OR emits Failure state if any of the steps above fail
 */
fun <T> updateRemote(
        updateRemote: suspend () -> Either<T, ApiError>,
        updateLocal: suspend (T) -> Unit,
): Flow<LoadingState<T>> = flow {
    emit(LoadingState.Loading())
    emit(
            when (val updateRemoteResult = updateRemote()) {
                is Either.Failure -> LoadingState.Error(error = updateRemoteResult.reason)
                is Either.Success -> {
                    updateLocal(updateRemoteResult.value)
                    LoadingState.Success(updateRemoteResult.value)
                }
            }
    )
}
