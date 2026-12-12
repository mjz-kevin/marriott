package com.marriott.mrt.core_test

import android.net.Uri
import androidx.annotation.VisibleForTesting
import androidx.core.net.toUri
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.net.URI
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import kotlin.time.Duration.Companion.milliseconds

/**
 * Allows you to run a verification on your LiveData and await for it to pass.
 * This is helpful for when your LiveData is emitting many values and you want to make sure one of those emissions matches
 * your expectations.
 *
 * This function will first check the current value of the LD and try to run your provided verification function.
 * If the verification passes, the function is complete. However, if it doesn't pass this function will
 * set up an observer on the LD and will verify each emission out of the LD until the verification passes.
 *
 * IF the verification never passes, the exception will be thrown back up to the caller after waiting for 1 second.
 *
 * NOTE, this function is BLOCKING. If you have other functions that you need/want to call, be sure
 * to call those prior to this function. otherwise, those will not be called until after this function
 * completes successfully.
 *
 * @param time - How long this function should wait before failing. Defaults to 1 second
 * @param timeUnit - Unit of time to measure the time param. Defaults to Seconds.
 * @param verify - function that has your verification of the Live Data in it.
 */
@VisibleForTesting(otherwise = VisibleForTesting.NONE)
fun <T> LiveData<T>.awaitThenVerify(
    time: Long = 1,
    timeUnit: TimeUnit = TimeUnit.SECONDS,
    verify: (T?) -> Unit = {}
) {
    //first try the existing value. If it passes, we are done here.
    var result = runCatching {
        verify(value)
    }

    if (result.isSuccess) {
        return //test passed already
    }

    //Initial value is null or didn't pass the test, begin setup to wait for it to pass
    val latch = CountDownLatch(1)
    val observer = object : Observer<T> {
        override fun onChanged(value: T) {
            result = runCatching { verify(value) }
            if (result.isSuccess) {
                this@awaitThenVerify.removeObserver(this)
                latch.countDown()
            }
        }
    }

    observeForever(observer)

    if (!latch.await(time, timeUnit)) {
        // we can't wait forever.
        this.removeObserver(observer)
        throw result.exceptionOrNull() ?: TimeoutException("LiveData value was never set.")
    }
}

/**
 * Allows a verification to await a [Flow] emission that satisfies it.
 *
 * The function is blocking to match [LiveData.awaitThenVerify] and is intended for unit tests.
 */
@VisibleForTesting(otherwise = VisibleForTesting.NONE)
fun <T> Flow<T>.awaitThenVerify(
    time: Long = 1,
    timeUnit: TimeUnit = TimeUnit.SECONDS,
    verify: (T) -> Unit = {},
) {
    var result: Result<Unit>? = null

    runBlocking {
        runCatching {
            withTimeout(timeUnit.toMillis(time).milliseconds) {
                first { value ->
                    result = runCatching { verify(value) }
                    result.isSuccess
                }
            }
        }.getOrElse { error ->
            throw result?.exceptionOrNull() ?: error
        }
    }
}

@VisibleForTesting(otherwise = VisibleForTesting.NONE)
fun mockUri(sourceUrl: String, targetUrl: String) {
    val sourceURI = URI.create(sourceUrl)
    val targetURI = URI.create(targetUrl)

    val targetUri = mockk<Uri> {
        every { scheme } returns targetURI.scheme
        every { authority } returns targetURI.authority
    }

    val builtUri = mockk<Uri> {
        every { this@mockk.toString() } returns sourceUrl
            .replace(
                oldValue = sourceURI.authority,
                newValue = targetURI.authority,
                ignoreCase = true,
            )
    }

    val builder = mockk<Uri.Builder> {
        every { scheme(targetURI.scheme) } returns this@mockk
        every { authority(targetURI.authority) } returns this@mockk
        every { build() } returns builtUri
    }

    val sourceUri = mockk<Uri> {
        every { buildUpon() } returns builder
    }

    every { targetUrl.toUri() } returns targetUri
    every { sourceUrl.toUri() } returns sourceUri

}
