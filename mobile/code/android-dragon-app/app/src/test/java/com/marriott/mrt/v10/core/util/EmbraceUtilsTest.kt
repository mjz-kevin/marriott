package com.marriott.mrt.v10.core.util

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import io.mockk.every
import io.mockk.just
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.verify
import org.junit.Test

class EmbraceUtilsTest : MarriottBaseTest() {

    @Test
    fun `leave bread crumb`() {
        mockkObject(CrashReporter)
        every {
            CrashReporter.leaveBreadCrumb(any(), any(), any())
        } just runs

        val utils = EmbraceUtils()
        utils.logBreadcrumb(this::class.java, "buildOffersTile", "Offer Details is loaded")

        verify {
            CrashReporter.leaveBreadCrumb(
                this@EmbraceUtilsTest::class.java,
                "buildOffersTile",
                "Offer Details is loaded"
            )
        }
    }

    @Test
    fun `log failure`() {
        mockkObject(CrashReporter)
        every {
            CrashReporter.leaveBreadCrumb(any(), any(), any())
        } just runs

        val error = ApiError(message = "some error")
        val utils = EmbraceUtils()
        utils.logBreadcrumb(this::class.java, "buildOffersTile", "Offer Details is loaded", error)

        verify {
            CrashReporter.logFailureBreadCrumb(
                this@EmbraceUtilsTest::class.java,
                "buildOffersTile",
                "Offer Details is loaded",
                error
            )
        }
    }
}
