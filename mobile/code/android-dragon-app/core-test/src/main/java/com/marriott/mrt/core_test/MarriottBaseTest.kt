package com.marriott.mrt.core_test

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.resetDefaults
import io.mockk.MockKAnnotations
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.After
import org.junit.Before
import org.junit.Rule

/**
 * Base test class to be extended by all Marriott Test classes
 *
 * The MarriottBaseTest class provides handling for coroutines and provides some set up and
 * tear down functions to be used to set things up and clean up after tests.
 */
open class MarriottBaseTest {

    @get:Rule
    var instantExecutorRule = InstantTaskExecutorRule()

    @ExperimentalCoroutinesApi
    @get:Rule
    var mainCoroutineRule = MarriottTestRule()

    @OptIn(ExperimentalCoroutinesApi::class)
    protected val testScope: CoroutineScope = mainCoroutineRule

    /**
     * Place setup work here, observations, instantiations, etc. This will run BEFORE each test.
     */
    @Before
    open fun setup() {
        MockKAnnotations.init(this)
    }

    /**
     * Place clean up work here. This will run AFTER each test.
     */
    @After
    open fun tearDown() {
        //ensures that Defaults set by the test don't bleed into other tests.
        resetDefaults()
    }

    /**
     * Method verifies the success loading state
     */
    protected fun <T> LoadingState<T>.verifySuccess(verify: (T?) -> Unit = {}) {
        assert(this is LoadingState.Success)
        verify(this.value())
    }

    /**
     * Verifies the success and gives you the ability to fire an optional assertion so that you can
     * assert on specific values.
     */
    protected fun <S, F> Either<S, F>.verifySuccess(assert: S.() -> Unit = {}) {
        assert(this is Either.Success<S>)

        (this as Either.Success<S>).value.assert()
    }

    /**
     * Verifies the failure and gives you the ability to fire an optional assertion so that you can
     * assert on specific values.
     */
    protected fun <S, F> Either<S, F>.verifyFailure(assert: F.() -> Unit = {}) {
        assert(this is Either.Failure<F>)

        (this as Either.Failure<F>).reason.assert()
    }
}
