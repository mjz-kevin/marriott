package com.marriott.mrt.bonvoy_api.network

import com.marriott.mrt.bonvoy_api.gql.GQLError

/*
 Result class for holding either a Success or a Failure.
 We have this class, because Kotlin's built-in Result cannot be used as a return type.
 https://github.com/Kotlin/KEEP/blob/master/proposals/stdlib/result.md#limitations
 */

sealed class Either<out Success, out Failure> {
    data class Success<out Success>(val value: Success) : Either<Success, Nothing>()
    data class Failure<out Failure>(val reason: Failure) : Either<Nothing, Failure>()

    /**
     * Utility to quickly check for success
     */
    val isSuccess: Boolean get() = this is Either.Success

    /**
     * Utility to quickly check for failure
     */
    val isFailure: Boolean get() = this is Either.Failure

    /**
     * function to run a function when the either is a success.
     */
    fun doOnSuccess(doOn: (Success) -> Unit) {
        if (this is Either.Success) {
            doOn(this.value)
        }
    }

    fun <T> mapSuccess(mapper: (Success) -> T): Either<T, Failure> {
        return when (this) {
            is Either.Success -> Success(mapper(value))
            is Either.Failure -> this
        }
    }

    suspend fun <T> mapSuccessSuspend(mapper: suspend (Success) -> T): Either<T, Failure> {
        return when (this) {
            is Either.Success -> Success(mapper(value))
            is Either.Failure -> this
        }
    }

    /**
     * Returns the value on [Success] otherwise null
     */
    fun value(): Success? = if (this is Either.Success) {
        this.value
    } else {
        null
    }

}

/**
 * Helper function for mapping success to an Either, but not creating a nested Either type.
 *
 * With the regular [mapSuccess] function, returning an `Either` from `mapper` would create
 * type `Either<Either<Success, Failure1>, Failure2>`, whereas this function will return flattened
 * `Either<Success, Failure>`.
 */
fun <S, F, T> Either<S, F>.flatMapSuccess(mapper: (S) -> Either<T, F>): Either<T, F> {
    return when (this) {
        is Either.Success -> mapper(value)
        is Either.Failure -> this
    }
}

/**
 * Helper function for mapping success to an Either, but not creating a nested Either type.
 * This allows for the execution of [mapper] suspend functions to occur on a coroutine.
 *
 * With the regular [mapSuccess] function, returning an `Either` from `mapper` would create
 * type `Either<Either<Success, Failure1>, Failure2>`, whereas this function will return flattened
 * `Either<Success, Failure>`.
 */
suspend fun <S, F, T> Either<S, F>.flatMapSuccessSuspend(mapper: suspend (S) -> Either<T, F>): Either<T, F> {
    return when (this) {
        is Either.Success -> mapper(value)
        is Either.Failure -> this
    }
}

/**
 * Extension to quickly map an Either value to a LoadingState with the provided values.
 */
fun <T> Either<T, ApiError>.mapToLoadingState(): LoadingState<T> {
    return when (this) {
        is Either.Success -> LoadingState.Success(this.value)
        is Either.Failure -> LoadingState.Error(error = this.reason)
    }
}

/**
 * Extension to quickly map an Either value to a LoadingState with the provided values.
 */
fun <T> Either<T, GQLError>.mapToGQLLoadingState(): LoadingState<T> {
    return when (this) {
        is Either.Success -> LoadingState.Success(this.value)
        is Either.Failure -> LoadingState.Error(error = this.reason.toApiError())
    }
}
