package com.marriott.mrt.v10.core.crash_reporting

import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_CODE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_DESCRIPTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_HTTP_STATUS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_SYSTEM
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_CANCELLED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_FAILED
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import io.embrace.android.embracesdk.Embrace
import io.embrace.android.embracesdk.Severity
import io.embrace.android.embracesdk.spans.EmbraceSpan
import io.embrace.android.embracesdk.spans.ErrorCode
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CrashReporterTest : MarriottBaseTest() {

    private val embrace: Embrace = mockk(relaxed = true)
    private val embraceSpan: EmbraceSpan = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)

    private val propertiesSmall: Map<String, Any> = mapOf("prop1" to "val1")
    private val propertiesLarge: Map<String, Any> = mutableMapOf<String, Any>().apply {
        for (x in 1..20) {
            put("prop$x", "val$x")
        }
    }

    override fun setup() {
        super.setup()
        mockkObject(Embrace)
        every { Embrace.getInstance() } returns embrace
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        mockkObject(DeviceUtils.Application)
        mockkObject(LocaleUtils)

        every { embrace.createSpan(any<String>(), null) } returns embraceSpan
        every { embraceSpan.start() } returns true

        CrashReporter.initialize()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(Embrace::class)
        unmockkObject(MainApplication)
        unmockkObject(DeviceUtils.Application)
        unmockkObject(LocaleUtils)
    }

    @Test
    fun `Initialize Embrace - not already initialized`() {
        val generatedDeviceId = "someGeneratedDeviceId"
        val deviceLanguage = "en"
        val currentLocaleCountry = "US"

        every { embrace.isStarted } returns false
        every { DeviceUtils.Application.getGeneratedDeviceId() } returns generatedDeviceId
        every { LocaleUtils.getDeviceLanguage() } returns deviceLanguage
        every { LocaleUtils.getCurrentLocaleCountry() } returns currentLocaleCountry

        CrashReporter.initialize()
        verify { embrace.start(mainApplication) }
        verify { embrace.setUserIdentifier(generatedDeviceId) }
        verify { embrace.addSessionProperty("language", "$deviceLanguage-$currentLocaleCountry", false) }
    }

    @Test
    fun `Initialize Embrace - already initialized`() {
        val generatedDeviceId = "someGeneratedDeviceId"
        val deviceLanguage = "en"
        val currentLocaleCountry = "US"

        every { embrace.isStarted } returns true
        every { DeviceUtils.Application.getGeneratedDeviceId() } returns generatedDeviceId
        every { LocaleUtils.getDeviceLanguage() } returns deviceLanguage
        every { LocaleUtils.getCurrentLocaleCountry() } returns currentLocaleCountry

        CrashReporter.initialize()
        verify(atMost = 1) { embrace.start(any()) }
        verify { embrace.setUserIdentifier(generatedDeviceId) }
        verify { embrace.addSessionProperty("language", "$deviceLanguage-$currentLocaleCountry", false) }
    }

    @Test
    fun `Add session property`() {
        val key = "someKey"
        val value = "someValue"
        val isPermanent = false
        every { embrace.isStarted } returns true
        CrashReporter.addSessionProperty(key, value, isPermanent)
        verify { embrace.addSessionProperty(key, value, isPermanent) }
    }

    @Test
    fun `Remove session property`() {
        val key = "someKey"
        every { embrace.isStarted } returns true
        CrashReporter.removeSessionProperty(key)
        verify { embrace.removeSessionProperty(key) }
    }

    @Test
    fun `Start transaction - less than 10 properties`() {
        val tag = "startTransactionTag"
        val properties: Map<String, Any> = mapOf("prop1" to "val1")
        val shouldRestart = true

        CrashReporter.startTransaction(tag, properties, shouldRestart)
        verify { embrace.createSpan(tag, null) }
        verify { embraceSpan.addAttribute("prop1", "val1") }
        verify { embraceSpan.start() }
        verify(exactly = 0) { embrace.logMessage(any(), Severity.INFO, any()) }
    }

    @Test
    fun `Start transaction - more than 10 properties`() {
        val tag = "startTransaction10PropsTag"
        val shouldRestart = true
        val propertiesChunks = propertiesLarge.toList().chunked(CrashReporter.MAX_NUMBER_PROPERTIES_LOGGABLE)

        CrashReporter.startTransaction(tag, propertiesLarge, shouldRestart)
        verify { embrace.createSpan(tag, null) }
        verify { embraceSpan.addAttribute("prop1", "val1") }
        verify { embrace.logMessage("$tag [chunk 1]", Severity.INFO, propertiesChunks.getOrNull(1)?.toMap()) }
    }

    @Test
    fun `Start transaction - empty tag`() {
        val tag = ""
        val properties = null
        val shouldRestart = true

        CrashReporter.startTransaction(tag, properties, shouldRestart)
        verify(exactly = 0) { embrace.createSpan(any<String>(), null) }
        verify(exactly = 0) { embrace.logMessage(any(), Severity.INFO, any()) }
    }

    @Test
    fun `Start transaction - restart`() {
        val tag = "startTransactionRestartTag"
        val properties = null
        val shouldRestart = true

        CrashReporter.startTransaction(tag, properties, shouldRestart)
        CrashReporter.startTransaction(tag, properties, shouldRestart)
        verify(exactly = 2) { embrace.createSpan(tag, null) }
    }

    @Test
    fun `End transaction - less than 10 properties`() {
        val tag = "endTransactionTag"
        val endReason = "someEndReason"
        val deviceLanguage = "en"

        every { LocaleUtils.getDeviceLanguage() } returns deviceLanguage

        CrashReporter.startTransaction(tag, null, true)
        CrashReporter.endTransaction(tag, endReason, propertiesSmall)
        verify { embraceSpan.addAttribute(CrashReporter.PROPERTY_END_REASON, endReason) }
        verify { embraceSpan.addAttribute("prop1", "val1") }
        verify { embraceSpan.stop(errorCode = ErrorCode.UNKNOWN) }
        verify(exactly = 0) { embrace.logMessage(any(), Severity.INFO, any()) }
    }

    @Test
    fun `End transaction - more than 10 properties`() {
        val tag = "endTransaction10PropsTag"
        val endReason = "someEndReason"
        val deviceLanguage = "en"
        val propertiesWithGlobalProperties = propertiesLarge.toMutableMap().apply {
            put(CrashReporter.PROPERTY_END_REASON, endReason)
            put(CrashReporter.PROPERTY_IS_CHINA, true)
            put(CrashReporter.PROPERTY_LANGUAGE_CODE, deviceLanguage)
        }
        val propertiesChunks = propertiesWithGlobalProperties.toList()
                .chunked(CrashReporter.MAX_NUMBER_PROPERTIES_LOGGABLE)

        every { LocaleUtils.getDeviceLanguage() } returns deviceLanguage

        CrashReporter.startTransaction(tag, null, true)
        CrashReporter.endTransaction(tag, endReason, propertiesLarge)
        verify { embraceSpan.addAttribute(CrashReporter.PROPERTY_END_REASON, endReason) }
        verify { embraceSpan.addAttribute("prop1", "val1") }
        verify { embraceSpan.stop(errorCode = ErrorCode.UNKNOWN) }
        verify { embrace.logMessage("$tag [chunk 1]", Severity.INFO, propertiesChunks.getOrNull(1)?.toMap()) }
    }

    @Test
    fun `End transaction - empty tag`() {
        val tag = ""
        val endReason = "someEndReason"
        val properties = null

        CrashReporter.startTransaction(tag, null, true)
        CrashReporter.endTransaction(tag, endReason, properties)
        verify(exactly = 0) { embrace.createSpan(any<String>(), null) }
        verify(exactly = 0) { embrace.logMessage(any(), Severity.INFO, any()) }
    }

    @Test
    fun `Cancel transaction`() {
        val tag = "cancelTransactionTag"
        val deviceLanguage = "en"

        every { LocaleUtils.getDeviceLanguage() } returns deviceLanguage

        CrashReporter.startTransaction(tag, null, true)
        CrashReporter.cancelledTransaction(tag, propertiesSmall)
        verify { embraceSpan.addAttribute(CrashReporter.PROPERTY_END_REASON, TRANSACTION_CANCELLED) }
        verify { embraceSpan.addAttribute("prop1", "val1") }
        verify { embraceSpan.stop(errorCode = ErrorCode.USER_ABANDON) }
        verify(exactly = 0) { embrace.logMessage(any(), Severity.INFO, any()) }
    }

    @Test
    fun `Fail transaction - no reason given`() {
        val tag = "failTransactionTag"
        val reason = null
        val deviceLanguage = "en"

        every { LocaleUtils.getDeviceLanguage() } returns deviceLanguage

        CrashReporter.startTransaction(tag, null, true)
        CrashReporter.failTransaction(tag, reason, propertiesSmall)
        verify { embraceSpan.addAttribute(CrashReporter.PROPERTY_END_REASON, TRANSACTION_FAILED) }
        verify { embraceSpan.addAttribute("prop1", "val1") }
        verify { embraceSpan.stop(errorCode = ErrorCode.FAILURE) }
        verify(exactly = 0) { embrace.logMessage(any(), Severity.INFO, any()) }
    }

    @Test
    fun `Fail transaction - reason given`() {
        val tag = "failTransactionReasonTag"
        val reason = "someReason"
        val deviceLanguage = "en"

        every { LocaleUtils.getDeviceLanguage() } returns deviceLanguage

        CrashReporter.startTransaction(tag, null, true)
        CrashReporter.failTransaction(tag, reason, propertiesSmall)
        verify { embraceSpan.addAttribute(CrashReporter.PROPERTY_END_REASON, reason) }
        verify { embraceSpan.addAttribute("prop1", "val1") }
        verify { embraceSpan.stop(errorCode = ErrorCode.UNKNOWN) }
        verify(exactly = 0) { embrace.logMessage(any(), Severity.INFO, any()) }
    }

    @Test
    fun `Complete transaction timer property`() {
        val tag = "completeTransactionTag"
        val shouldRestart = true
        val timerPropertyKey = "someTimerPropertyKeyCompleteTransaction"
        val breadcrumbMessage = "someBreadcrumbMessageCompleteTransaction"

        every { DeviceUtils.Application.currentSystemTimeInMillis() } returns 0

        CrashReporter.startTransaction(tag, null, shouldRestart)
        CrashReporter.startTransactionTimerProperty(tag, timerPropertyKey, breadcrumbMessage)
        every { DeviceUtils.Application.currentSystemTimeInMillis() } returns (11 * 1000)
        CrashReporter.endTransactionTimerProperty(tag, timerPropertyKey)
        CrashReporter.endTransaction(tag)
        verify { embrace.addBreadcrumb(breadcrumbMessage) }
        verify { embraceSpan.stop(errorCode = null) }
    }

    @Test
    fun `Start transaction timer property - transaction not started`() {
        val tag = "startTimerNoTransactionTag"
        val timerPropertyKey = "someStartTimerPropertyKey"
        val breadcrumbMessage = "someBreadcrumbMessageStartTimerProperty"

        CrashReporter.startTransactionTimerProperty(tag, timerPropertyKey, breadcrumbMessage)
        verify(exactly = 0) { embrace.addBreadcrumb(breadcrumbMessage) }
    }

    @Test
    fun `End transaction timer property - transaction not started`() {
        val tag = "endTransactionTimerPropertyTag"
        val timerPropertyKey = "someEndTimerPropertyKey"
        val breadcrumbMessage = "someBreadcrumbMessageEndTimerProperty"

        CrashReporter.endTransactionTimerProperty(tag, timerPropertyKey, breadcrumbMessage)
        CrashReporter.endTransaction(tag)
        verify(exactly = 0) { embrace.addBreadcrumb(breadcrumbMessage) }
        verify(exactly = 0) { embraceSpan.stop(errorCode = match { true }) }
    }

    @Test
    fun `End transaction timer property - transaction timer not started`() {
        val tag = "endTransactionTimerNotStartedTag"
        val shouldRestart = true
        val timerPropertyKey = "someTimerPropertyKey"
        val breadcrumbMessage = "someBreadcrumbMessage"

        CrashReporter.startTransaction(tag, null, shouldRestart)
        CrashReporter.endTransactionTimerProperty(tag, timerPropertyKey, breadcrumbMessage)
        CrashReporter.endTransaction(tag)
        verify { embraceSpan.stop(errorCode = null) }
        verify(exactly = 0) { embraceSpan.addAttribute(timerPropertyKey, any()) }
    }

    @Test
    fun `Leave breadcrumb - with details`() {
        val currentClass = CrashReporterTest::class.java
        val methodName = "someMethodName"
        val details = "some details"

        CrashReporter.leaveBreadCrumb(currentClass, methodName, details)
        verify { embrace.addBreadcrumb("${currentClass.simpleName} - $methodName: $details") }
    }

    @Test
    fun `Leave breadcrumb - no details`() {
        val currentClass = CrashReporterTest::class.java
        val methodName = "someMethodName"
        val details = ""

        CrashReporter.leaveBreadCrumb(currentClass, methodName, details)
        verify { embrace.addBreadcrumb("${currentClass.simpleName} - $methodName") }
    }

    @Test
    fun `Log failure breadcrumb`() {
        val currentClass = CrashReporterTest::class.java
        val methodName = "someMethodName"
        val errorMessage = "some error message"
        val apiError = ApiError(
                message = "apiError message",
                code = "apiError code",
                httpStatus = 500,
                system = "apiError system"
        )
        val errorInfoMap = mapOf<String, Any>(
                ERROR_DESCRIPTION to errorMessage,
                ERROR_MESSAGE to apiError.message.orEmpty(),
                ERROR_CODE to apiError.code.orEmpty(),
                ERROR_HTTP_STATUS to apiError.httpStatus.toString(),
                ERROR_SYSTEM to apiError.system.orEmpty()
        )

        CrashReporter.logFailureBreadCrumb(currentClass, methodName, errorMessage, apiError)
        verify { embrace.addBreadcrumb("${currentClass.simpleName} - $methodName: $errorInfoMap") }
    }

    @Test
    fun `Log error - no throwable`() {
        val title = "someTitle"
        val message = "someMessage"
        val throwable = null
        val propertiesWithMessage = propertiesSmall.toMutableMap().apply {
            put(PROPERTY_MESSAGE, message)
        }

        CrashReporter.logError(title, message, propertiesSmall, throwable)
        verify { embrace.logMessage(title, Severity.ERROR, propertiesWithMessage) }
    }

    @Test
    fun `Log error - with throwable`() {
        val title = "someTitle"
        val message = "someMessage"
        val throwable = Throwable("throwable message")
        val propertiesWithMessage = propertiesSmall.toMutableMap().apply {
            put(PROPERTY_MESSAGE, message)
        }

        CrashReporter.logError(title, message, propertiesSmall, throwable)
        verify { embrace.logException(throwable, Severity.ERROR, propertiesWithMessage, title) }
    }

    @Test
    fun `Log error - no properties`() {
        val title = "someTitle"
        val message = "someMessage"
        val properties = null
        val throwable = null

        CrashReporter.logError(title, message, properties, throwable)
        verify { embrace.logMessage(title, Severity.ERROR, mapOf(PROPERTY_MESSAGE to message)) }
    }

    @Test
    fun `Log error - more than 10 properties`() {
        val title = "someTitle"
        val message = "someMessage"
        val propertiesWithMessage: Map<String, Any> = propertiesLarge.toMutableMap().apply {
            for (x in 1..20) {
                put("prop$x", "val$x")
            }
            put(PROPERTY_MESSAGE, message)
        }
        val throwable = Throwable("throwable message")
        val propertiesChunks = propertiesWithMessage.toList().chunked(CrashReporter.MAX_NUMBER_PROPERTIES_LOGGABLE)

        CrashReporter.logError(title, message, propertiesWithMessage, throwable)
        verify { embrace.logException(throwable, Severity.ERROR, propertiesChunks.firstOrNull()?.toMap(), title) }
        for (i in 1 until propertiesChunks.size) {
            verify { embrace.logMessage("$title [chunk $i]", Severity.ERROR, propertiesChunks.getOrNull(i)?.toMap()) }
        }
    }

    @Test
    fun `Log warning - transaction tag started`() {
        val title = "someTitle"
        val message = "someMessage"
        val properties = null
        val tag = "logWarningTransactionStartedTag"

        CrashReporter.startTransaction(tag, null, true)
        CrashReporter.logWarning(title, message, properties, tag)
        verify { embrace.logMessage(title, Severity.WARNING, mapOf(PROPERTY_MESSAGE to message)) }
    }

    @Test
    fun `Log warning - transaction tag not started`() {
        val title = "someTitle"
        val message = "someMessage"
        val properties = null
        val tag = "logWarningTransactionNotStartedTag"

        CrashReporter.logWarning(title, message, properties, tag)
        verify(exactly = 0) { embrace.logMessage(any(), Severity.WARNING, any()) }
    }

    @Test
    fun `Log warning - less than 10 properties`() {
        val title = "someTitle"
        val message = "someMessage"
        val tag = null
        val propertiesWithMessage = propertiesSmall.toMutableMap().apply {
            put(PROPERTY_MESSAGE, message)
        }

        CrashReporter.logWarning(title, message, propertiesSmall, tag)
        verify { embrace.logMessage(title, Severity.WARNING, propertiesWithMessage) }
    }

    @Test
    fun `Log warning - more than 10 properties`() {
        val title = "someTitle"
        val message = "someMessage"
        val propertiesWithMessage: Map<String, Any> = propertiesLarge.toMutableMap().apply {
            put(PROPERTY_MESSAGE, message)
        }
        val tag = null
        val propertiesChunks = propertiesWithMessage.toList().chunked(CrashReporter.MAX_NUMBER_PROPERTIES_LOGGABLE)

        CrashReporter.logWarning(title, message, propertiesWithMessage, tag)
        verify { embrace.logMessage(title, Severity.WARNING, propertiesChunks.firstOrNull()?.toMap()) }
        for (i in 1 until propertiesChunks.size) {
            verify { embrace.logMessage("$title [chunk $i]", Severity.WARNING, propertiesChunks.getOrNull(i)?.toMap()) }
        }
    }

    @Test
    fun `Log info - transaction tag started`() {
        val message = "someMessage"
        val properties = null
        val tag = "someTag"

        CrashReporter.startTransaction(tag, null, true)
        CrashReporter.logInfo(message, properties, tag)
        verify { embrace.logMessage(message, Severity.INFO, properties) }
    }

    @Test
    fun `Log info - transaction tag not started`() {
        val message = "someMessage"
        val properties = null
        val tag = "someTag"

        CrashReporter.logInfo(message, properties, tag)
        verify(exactly = 0) { embrace.logMessage(any(), Severity.INFO, any()) }
    }

    @Test
    fun `Log info - less than 10 properties`() {
        val message = "someMessage"
        val tag = null

        CrashReporter.logInfo(message, propertiesSmall, tag)
        verify { embrace.logMessage(message, Severity.INFO, propertiesSmall) }
    }

    @Test
    fun `Log info - more than 10 properties`() {
        val message = "someMessage"
        val tag = null
        val propertiesChunks = propertiesLarge.toList().chunked(CrashReporter.MAX_NUMBER_PROPERTIES_LOGGABLE)

        CrashReporter.logInfo(message, propertiesLarge, tag)
        verify { embrace.logMessage(message, Severity.INFO, propertiesChunks.toList().firstOrNull()?.toMap()) }
        for (i in 1 until propertiesChunks.size) {
            verify { embrace.logMessage("$message [chunk $i]", Severity.INFO, propertiesChunks.getOrNull(i)?.toMap()) }
        }
    }

    @Test
    fun `Add transaction timer property`() {
        runTest {
            val tag = "someTagAddTransactionTimerProperty"
            val timerPropertyKey = "someTimerPropertyKeyAddTransactionTimerProperty"

            CrashReporter.startTransaction(tag, null, true)
            CrashReporter.addTransactionTimerProperty(tag, timerPropertyKey) { LoadingState.Success(null) }
            verify { embrace.addBreadcrumb("Start $timerPropertyKey") }
            verify { embrace.addBreadcrumb("End $timerPropertyKey") }
        }
    }
}
