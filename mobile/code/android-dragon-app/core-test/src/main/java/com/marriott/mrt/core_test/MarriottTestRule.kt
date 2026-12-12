package com.marriott.mrt.core_test

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MarriottTestRule(
        private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher(), CoroutineScope by TestScope(dispatcher) {

    private val unCaughtExceptions = mutableListOf<Throwable>()
    override fun starting(description: Description?) {
        super.starting(description)
        /*
        This disables an exception checker within the testscope that we do not want to use. Jetbrains has not exposed
        a public way to do this, but created a back door for "need to know" individuals.
        https://github.com/Kotlin/kotlinx.coroutines/pull/3736#issuecomment-1533127204
         */
        Class.forName("kotlinx.coroutines.test.TestScopeKt")
                .getDeclaredMethod("setCatchNonTestRelatedExceptions", Boolean::class.java)
                .invoke(null, false)

        /**
         * The purpose of this exception handler is to catch exceptions that unit tests are throwing but are still allowing the unit
         * test to pass. These exceptions hurt the overall run of the tests and create flaky test experiences. This enforcement
         * will ensure that caught exceptions (specifically ones within Coroutines) that don't fail the test
         * do end up causing the test to fail aggressively thus ensuring the unit tests are kept clean.
         */
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            unCaughtExceptions.add(e)
        }

        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description?) {
        super.finished(description)
        unCaughtExceptions.forEach {
            throw it
        }
        Dispatchers.resetMain()
    }
}
