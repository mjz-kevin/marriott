package com.marriott.mrt.bonvoy_api.network

/**
 * Class for use when a value can be in different loading states.
 *
 * For example, Repositories can expose model objects wrapped in a [LoadingState]
 * as [Flow][kotlinx.coroutines.flow.Flow].
 * This way ViewModels can change view state based on the state of that model object. A spinner
 * can be shown while data is loading, data shown when loading succeeds, and an error message can be
 * shown when loading fails.
 *
 * All states can have the value present. This is useful for [Loading] when data exists, but it's being
 * refreshed, and the current data isn't too old to be shown. For [Error] this could mean data could
 * not be fully loaded, but some parts of the data are valid. Or it can be used to pass the existing
 * data, when loading of a new version has failed.
 */
sealed class LoadingState<out T> {
    data class Success<out T>(val value: T) : LoadingState<T>()
    data class Loading<out T>(val value: T? = null) : LoadingState<T>()
    data class Error<out T>(
            val value: T? = null,
            val isValueExpired: Boolean = false,
            val error: ApiError? = null,
            val currentTime: Long? = null
    ) : LoadingState<T>()

    val isSuccess: Boolean get() = this is Success
    val isLoading: Boolean get() = this is Loading
    val isError: Boolean get() = this is Error

    /**
     * Gets the value from the types of [LoadingState]s
     *
     * @param filterExpired - only applies to the Error loading state, preventing
     * values that are expired from being returned. Success values are unaffected
     */
    fun value(filterExpired: Boolean = true): T? {
        return when (this) {
            is Success -> this.value
            is Loading -> this.value
            is Error -> this.value.takeIf { !filterExpired || !this.isValueExpired }
        }
    }

    /**
     * Provides a shortcut to access the [value] of a successful [LoadingState].
     */
    fun successValue(): T? = this.takeIf { it.isSuccess }?.value()

    fun getApiError(): ApiError? = (this as? Error)?.error

}

fun <T, R> LoadingState<T>.mapValue(allowExpired: Boolean = false, mapper: (T) -> R): LoadingState<R> {
    return when (this) {
        is LoadingState.Success -> LoadingState.Success(mapper(value))
        is LoadingState.Loading -> LoadingState.Loading(value()?.let(mapper))
        is LoadingState.Error -> LoadingState.Error(value(allowExpired)?.let(mapper))
    }
}

/**
 * When all of the [LoadingState]s are successful, completes execution of [onSuccessCallback].
 * Otherwise, show generic API error message and navigate back when an error has occurred.
 */
suspend fun <T> List<LoadingState<T>>.proceedOnSuccess(
        onSuccessCallback: suspend (List<T>) -> Unit,
        onFailureCallback: (List<ApiError>) -> Unit
) {
    if (this.all { it.isSuccess && it.value() != null }) {
        onSuccessCallback(this.map { it.value()!! })
    } else {
        onFailureCallback(this.mapNotNull { it.getApiError() })
    }
}

/**
 * When [LoadingState] is successful, completes execution of [onSuccessCallback].
 * Otherwise, show generic API error message and navigate back when an error has occurred.
 */
fun <T> LoadingState<T>.proceedOnSuccess(
        onSuccessCallback: (T) -> Unit,
        onFailureCallback: (ApiError?) -> Unit
) {
    if (this.isSuccess && this.value() != null) {
        onSuccessCallback(this.value()!!)
    } else {
        onFailureCallback(this.getApiError())
    }
}

/**
 * When all of the [LoadingState]s are successful, executes [onSuccessCallback].
 * Use this when you want the onSuccessCallback to return type safe results from the loading states.
 * Otherwise, executes [onFailureCallback]
 */
suspend fun <T1, T2> proceedOnSuccess(
        loadingState1: LoadingState<T1>,
        loadingState2: LoadingState<T2>,
        onSuccessCallback: suspend (T1, T2) -> Unit,
        onFailureCallback: (List<ApiError>) -> Unit,
) {
    val loadingStates = listOf(loadingState1, loadingState2)
    if (loadingStates.all { it.isSuccess && it.value() != null }) {
        onSuccessCallback(loadingState1.value()!!, loadingState2.value()!!)
    } else {
        onFailureCallback(loadingStates.mapNotNull { it.getApiError() })
    }
}

/**
 * When all of the [LoadingState]s are successful, executes [onSuccessCallback].
 * Use this when you want the onSuccessCallback to return type safe results from the loading states.
 * Otherwise, executes [onFailureCallback]
 */
suspend fun <T1, T2, T3> proceedOnSuccess(
        loadingState1: LoadingState<T1>,
        loadingState2: LoadingState<T2>,
        loadingState3: LoadingState<T3>,
        onSuccessCallback: suspend (T1, T2, T3) -> Unit,
        onFailureCallback: (List<ApiError>) -> Unit,
) {
    val loadingStates = listOf(loadingState1, loadingState2, loadingState3)
    if (loadingStates.all { it.isSuccess && it.value() != null }) {
        onSuccessCallback(
                loadingState1.value()!!,
                loadingState2.value()!!,
                loadingState3.value()!!,
        )
    } else {
        onFailureCallback(loadingStates.mapNotNull { it.getApiError() })
    }
}

/**
 * When all of the [LoadingState]s are successful, executes [onSuccessCallback].
 * Use this when you want the onSuccessCallback to return type safe results from the loading states.
 * Otherwise, executes [onFailureCallback]
 */
suspend fun <T1, T2, T3, T4> proceedOnSuccess(
        loadingState1: LoadingState<T1>,
        loadingState2: LoadingState<T2>,
        loadingState3: LoadingState<T3>,
        loadingState4: LoadingState<T4>,
        onSuccessCallback: suspend (T1, T2, T3, T4) -> Unit,
        onFailureCallback: (List<ApiError>) -> Unit,
) {
    val loadingStates = listOf(loadingState1, loadingState2, loadingState3, loadingState4)
    if (loadingStates.all { it.isSuccess && it.value() != null }) {
        onSuccessCallback(
                loadingState1.value()!!,
                loadingState2.value()!!,
                loadingState3.value()!!,
                loadingState4.value()!!,
        )
    } else {
        onFailureCallback(loadingStates.mapNotNull { it.getApiError() })
    }
}

/**
 * When all of the [LoadingState]s are successful, completes execution of [onSuccessCallback].
 * When all/any of the [LoadingState]s is failure, return error
 * onLoadingCallback to indicate loading state.
 */
suspend fun <T> List<LoadingState<T>>.aggregateLoadingsCalls(
        onSuccessCallback: () -> Unit,
        onFailureCallback: (List<ApiError?>) -> Unit,
) {
    when {
        this.all { it.isSuccess } -> {
            onSuccessCallback()
        }
        this.all { it.isError } -> {
            onFailureCallback(this.map { it.getApiError() })
        }
        this.any { it.isError } -> {
            onFailureCallback(this.map { it.getApiError() })
        }
    }
}
