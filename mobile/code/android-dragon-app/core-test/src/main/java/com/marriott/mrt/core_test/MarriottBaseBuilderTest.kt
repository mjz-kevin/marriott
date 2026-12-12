package com.marriott.mrt.core_test

import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either

/**
 * Base class that provides some helpful utilities and set up for Builder testing.
 */
abstract class MarriottBaseBuilderTest<T : Any> : MarriottBaseTest() {
    protected lateinit var builder: T

    /**
     * Function to be implemented by Test class to instantiate the ViewModel.
     */
    abstract fun builderProvider(): T

    /**
     * Should be called near the beginning of your test. This needs to be called manually or you can
     * place it in your overridden set up function.
     *
     * This runs separately from setup as at times you need to stub out functions/classes that would
     * otherwise be called during the init. The only way to do this is to stub those BEFORE we
     * instantiate the Builder
     */
    open fun setupBuilder() {
        builder = builderProvider()
    }

    /**
     * Verify that the Either is an API error. You have the option of providing a message and/or
     * code to match against. If you provide null for message or code, this only validates the
     * instance type is of Either.Failure
     */
    protected fun <S, F> Either<S, F>.verifyError(message: String? = null, code: String? = null) {
        assert(this is Either.Failure)

        (this as Either.Failure).let {
            var error: ApiError? = null
            (it.reason as? ApiError)?.let {
                error = it
            }

            (it.reason as? GQLError)?.let {
                error = it.toApiError()
            }

            if (message != null) {
                error?.message isEqualTo message
            }

            if (code != null) {
                error?.code isEqualTo code
            }
        }
    }

}
