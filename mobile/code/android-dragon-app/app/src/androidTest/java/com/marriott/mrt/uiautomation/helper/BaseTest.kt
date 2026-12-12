package com.marriott.mrt.uiautomation.helper

import android.content.Context
import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import com.marriott.mrt.BuildConfig
import org.junit.After
import org.junit.Before

val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
const val PACKAGE_TST = BuildConfig.APPLICATION_ID
val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

open class BaseTest : GraphQlMocks() {

    companion object {
        const val MOCK_PORT = 8080
        lateinit var wireMockServer: WireMockServer
    }

    private val device: UiDevice =
            UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @Before
    open fun setUp() {
        if (!device.isScreenOn) {
            device.wakeUp()
        }
        device.pressHome()
        startWireMock()
        stubEssentialCalls()
        startApp()
    }

    @After
    open fun tearDown() {
        stopWireMock()
    }

    private fun startWireMock() {
        wireMockServer = WireMockServer(WireMockConfiguration.wireMockConfig().port(MOCK_PORT))
        wireMockServer.start()
        WireMock.configureFor("localhost", MOCK_PORT)
    }

    private fun stopWireMock() {
        if (wireMockServer.isRunning) {
            wireMockServer.stop()
        }
    }

    private fun startApp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = context.packageManager.getLaunchIntentForPackage(PACKAGE_TST)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }

        requireNotNull(intent) { "App launch intent is null. Check package name: $PACKAGE_TST" }
        context.startActivity(intent)
        device.waitForIdle()

    }

    private fun disableWifi() {
        try {
            device.executeShellCommand("svc wifi disable")
            Thread.sleep(2000) // Give the system time to turn off Wi-Fi
        } catch (e: Exception) {
            throw RuntimeException("Failed to disable Wi-Fi: ${e.message}", e)
        }
    }

    fun clearAppData() {
        try {
            val command = "pm clear $PACKAGE_TST"
            device.executeShellCommand(command)
            Thread.sleep(2000)
            startApp()
        } catch (e: Exception) {
            throw RuntimeException("Failed to clear app data: ${e.message}", e)
        }
    }
}
