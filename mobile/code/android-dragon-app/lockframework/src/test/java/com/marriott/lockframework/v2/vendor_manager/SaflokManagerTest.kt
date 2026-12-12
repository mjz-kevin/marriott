package com.marriott.lockframework.v2.vendor_manager

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.legic.mobile.sdk.api.LegicMobileSdkManager
import com.legic.mobile.sdk.api.LegicMobileSdkManagerFactory
import com.legic.mobile.sdk.api.exception.SdkException
import com.legic.mobile.sdk.api.listener.BackendEventListenerV2
import com.legic.mobile.sdk.api.listener.LcMessageEventListener
import com.legic.mobile.sdk.api.listener.NeonFileEventListener
import com.legic.mobile.sdk.api.listener.ReaderEventListener
import com.legic.mobile.sdk.api.types.NeonFile
import com.legic.mobile.sdk.api.types.ReaderFoundReport
import com.legic.mobile.sdk.api.types.SdkError
import com.legic.mobile.sdk.api.types.SdkStatus
import com.marriott.lockframework.utils.setupRoomKey
import com.marriott.lockframework.v2.extension.NeonDataType
import com.marriott.lockframework.v2.extension.dataForType
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.BytePayloadType
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.lockframework.v2.util.PayloadByteParser
import com.marriott.lockframework.v2.util.PayloadResult
import com.marriott.lockframework.v2.util.SaflokPayloadDataType
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import io.mockk.MockKStubScope
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.spyk
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SaflokManagerTest : MarriottBaseTest() {
    private val context: Context = mockk(relaxed = true)
    private val saflokConfig: SaflokManager.SaflokConfig = spyk(
            objToCopy = SaflokManager.SaflokConfig(
                    mobileAppId = 1234,
                    userName = "userName",
                    password = "password",
                    url = "url",
            )
    )
    private val legicManager: LegicMobileSdkManager = mockk()

    override fun setup() {
        super.setup()

        mockkStatic(TLogger::class)
        mockkStatic(LegicMobileSdkManagerFactory::class)
        mockkStatic(ContextCompat::class)
        mockkObject(PayloadByteParser)

        every { context.applicationContext } returns context
        grantMobileKeyPermissions()

        every {
            LegicMobileSdkManagerFactory.getInstance(any())
        } returns legicManager
        every { TLogger.d(any<String>(), any<String>()) } returns Unit
    }

    override fun tearDown() {
        unmockkStatic(TLogger::class)
        unmockkStatic(LegicMobileSdkManagerFactory::class)
        unmockkStatic(ContextCompat::class)
        mockkObject(PayloadByteParser)

        super.tearDown()
    }

    private fun grantMobileKeyPermissions() {
        every {
            ContextCompat.checkSelfPermission(any(), any())
        } returns PackageManager.PERMISSION_GRANTED
    }

    private fun setupSaflokManager(): SaflokManager {
        every { legicManager.start(any(), any(), any(), any()) } just runs
        every { legicManager.isLcProjectAddressingModeActive = any() } just runs

        val saflockManager = SaflokManager(
                saflokConfig = saflokConfig,
                context = context,
        )

        return spyk(
                objToCopy = saflockManager,
                recordPrivateCalls = true
        )
    }

    private fun setupNeonFile(
            confirmationNumber: String? = "confirmationNumber",
            roomNumber: String? = "roomNumber",
            issueDate: String? = "2024-04-01 00:00:00",
            expireDate: String? = "2024-04-01 00:00:00",
    ): NeonFile {
        val neonFile = mockk<NeonFile>(relaxed = true)

        every { neonFile.dataForType(NeonDataType.RESERVATION_NUMBER) } returns confirmationNumber
        every { neonFile.dataForType(NeonDataType.ROOM_NUMBER) } returns roomNumber
        every { neonFile.dataForType(NeonDataType.KEY_ISSUE_DATE) } returns issueDate
        every { neonFile.dataForType(NeonDataType.KEY_EXPIRATION_DATE) } returns expireDate

        return neonFile
    }

    @Test
    fun `initialize SaflokManager succeeds`() = runTest {
        val saflokManager = setupSaflokManager()

        verify(exactly = 0) { legicManager.start(any(), any(), any(), any()) }

        every { legicManager.isRegisteredToBackend } returns true
        saflokManager.isEndpointSetup()

        verify { legicManager.start(any(), any(), any(), any()) }
    }

    @Test
    fun `initialize SaflokManager fails`() = runTest {
        every { legicManager.isLcProjectAddressingModeActive = any() } just runs
        every {
            legicManager.start(any(), any(), any(), any())
        } throws SdkException(mockk(relaxed = true))

        val saflokManager = SaflokManager(
                saflokConfig = saflokConfig,
                context = context,
        )

        saflokManager.isEndpointSetup()

        verify { TLogger.d(any(), any()) }
    }

    @Test
    fun `registerDevice without BLE permissions does not start SDK`() = runTest {
        every {
            ContextCompat.checkSelfPermission(any(), any())
        } returns PackageManager.PERMISSION_DENIED

        val saflokManager = setupSaflokManager()

        val result = saflokManager.registerDevice("deviceId", "token")

        verify(exactly = 0) { legicManager.start(any(), any(), any(), any()) }
        result.verifyFailure {
            MobileKeyException.BLE_NOT_AVAILABLE isEqualTo this.mobileKeyException
        }
    }

    @Test
    fun `isEndpointSetup succeeds and returns true`() = runTest {
        val saflokManager = setupSaflokManager()

        every { legicManager.isRegisteredToBackend } returns true

        val result = saflokManager.isEndpointSetup()

        result.isTrue()
    }

    @Test
    fun `isEndpointSetup succeeds and returns false`() = runTest {
        val saflokManager = setupSaflokManager()

        every { legicManager.isRegisteredToBackend } returns false

        val result = saflokManager.isEndpointSetup()

        result.isFalse()
    }

    @Test
    fun `isEndpointSetup fails and returns false`() = runTest {
        val saflokManager = setupSaflokManager()

        every { legicManager.isRegisteredToBackend } throws SdkException(mockk(relaxed = true))

        val result = saflokManager.isEndpointSetup()

        verify { TLogger.d(any(), any()) }

        result.isFalse()
    }

    @Test
    fun `getSDKVersion returns the sdkVersion`() {
        val saflokManager = setupSaflokManager()
        val version = "myversion"

        every { legicManager.version } returns version

        val result = saflokManager.getSDKVersion()

        result isEqualTo version
    }

    @Test
    fun `registerDevice called with a valid deviceId and token and succeeds`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)

        every { sdkStatus.isSuccess } returns true
        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendRegistrationFinishedEvent(sdkStatus)
            }
        }
        every { legicManager.initiateRegistrationWithBackend(any(), any()) } just runs
        every { legicManager.unregisterForBackendEvents(any<BackendEventListenerV2>()) } just runs

        val result = saflokManager.registerDevice("deviceId", "token")

        result.verifySuccess()
    }

    @Test
    fun `registerDevice called with a valid deviceId and token and registration finished fails`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)
        val code = 1
        val reason = "the registration failed on finish"

        every { sdkStatus.isSuccess } returns false
        every { sdkStatus.reason.errorCode } returns code
        every { sdkStatus.reason.errorDescription } returns reason
        every { sdkStatus.error } returns SdkError.GENERAL_ERROR
        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendRegistrationFinishedEvent(sdkStatus)
                backendUnregisteredEvent(sdkStatus) // for line coverage
                backendSynchronizeStartEvent() // for line coverage
                backendSynchronizeDoneEvent(sdkStatus) // for line coverage
            }
        }
        every { legicManager.initiateRegistrationWithBackend(any(), any()) } just runs
        every { legicManager.unregisterForBackendEvents(any<BackendEventListenerV2>()) } just runs

        val result = saflokManager.registerDevice("deviceId", "token")

        result.verifyFailure {
            reason isEqualTo this.vendorMessage
        }
    }

    @Test
    fun `registerDevice called with a valid deviceId and token and registration initialization succeeds`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)

        every { sdkStatus.isSuccess } returns true
        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendRegistrationInitializedEvent(sdkStatus)
                backendRegistrationFinishedEvent(sdkStatus)
            }
        }
        every { legicManager.initiateRegistrationWithBackend(any(), any()) } just runs
        every { legicManager.registerWithBackendRegistrationCode(any()) } just runs
        every { legicManager.unregisterForBackendEvents(any<BackendEventListenerV2>()) } just runs

        val result = saflokManager.registerDevice("deviceId", "token")

        verify { legicManager.registerWithBackendRegistrationCode(any()) }

        result.verifySuccess()
    }

    @Test
    fun `registerDevice called with a valid deviceId and token and registration initialization fails`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)
        val code = 1
        val reason = "the registration failed on initialize"

        every { sdkStatus.isSuccess } returns false
        every { sdkStatus.reason.errorCode } returns code
        every { sdkStatus.reason.errorDescription } returns reason
        every { sdkStatus.error } returns SdkError.GENERAL_ERROR
        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendRegistrationInitializedEvent(sdkStatus)
            }
        }
        every { legicManager.initiateRegistrationWithBackend(any(), any()) } just runs

        val result = saflokManager.registerDevice("deviceId", "token")

        result.verifyFailure {
            reason isEqualTo this.vendorMessage
        }
    }

    @Test
    fun `unregisterDevice successfully unregisters the device`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)

        every { sdkStatus.isSuccess } returns true
        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendSynchronizeDoneEvent(sdkStatus)
                backendRegistrationInitializedEvent(null)
                backendRegistrationFinishedEvent(null)
                backendUnregisteredEvent(null)
                backendSynchronizeStartEvent()
            }
        }
        every { legicManager.unregisterForBackendEvents(any<BackendEventListenerV2>()) } just runs
        every { legicManager.unregisterWithBackend() } just runs

        val result = saflokManager.unregisterDevice()

        result.verifySuccess()
    }

    @Test
    fun `unregisterDevice fails to unregister the device`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)
        val code = 1
        val reason = "the operation failed"

        every { sdkStatus.isSuccess } returns false
        every { sdkStatus.reason.errorCode } returns code
        every { sdkStatus.reason.errorDescription } returns reason
        every { sdkStatus.error } returns SdkError.GENERAL_ERROR
        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendSynchronizeDoneEvent(sdkStatus)
            }
        }
        every { legicManager.unregisterForBackendEvents(any<BackendEventListenerV2>()) } just runs
        every { legicManager.unregisterWithBackend() } just runs

        val result = saflokManager.unregisterDevice()

        result.verifyFailure {
            reason isEqualTo this.vendorMessage
        }
    }

    @Test
    fun `synchronizeKeys is called and returns a list of RoomKeys`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)
        val confirmationNumber = "confirmationNumber"

        val list: List<NeonFile> = listOf(
                setupNeonFile(
                        confirmationNumber = confirmationNumber,
                ),
                setupNeonFile(
                        confirmationNumber = null,
                )
        )

        every { sdkStatus.isSuccess } returns true

        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendSynchronizeStartEvent()
                backendSynchronizeDoneEvent(sdkStatus)
                backendRegistrationInitializedEvent(null)
                backendRegistrationFinishedEvent(null)
                backendUnregisteredEvent(null)
            }
        }
        every { legicManager.unregisterForBackendEvents(any<BackendEventListenerV2>()) } just runs
        every { legicManager.synchronizeWithBackend() } just runs
        every { legicManager.getAllNeonFilesWithState(any()) } returns list

        val result = saflokManager.synchronizeKeys(false)

        result.verifySuccess {
            this.first().confirmationNumber isEqualTo confirmationNumber
        }
    }

    @Test
    fun `synchronizeKeys is called and the backend sync event fails`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)
        val code = 1
        val reason = "the operation failed"

        every { sdkStatus.isSuccess } returns false
        every { sdkStatus.reason.errorCode } returns code
        every { sdkStatus.reason.errorDescription } returns reason
        every { sdkStatus.error } returns SdkError.GENERAL_ERROR

        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendSynchronizeDoneEvent(sdkStatus)
            }
        }
        every { legicManager.unregisterForBackendEvents(any<BackendEventListenerV2>()) } just runs
        every { legicManager.synchronizeWithBackend() } just runs

        val result = saflokManager.synchronizeKeys(false)

        result.verifyFailure {
            reason isEqualTo this.vendorMessage
        }
    }

    @Test
    fun `synchronizeKeys is called and the method getAllNeonFilesWithState returns null`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)

        every { sdkStatus.isSuccess } returns true

        every { legicManager.registerForBackendEvents(any<BackendEventListenerV2>()) } answers {
            lastArg<BackendEventListenerV2>().apply {
                backendSynchronizeDoneEvent(sdkStatus)
            }
        }
        every { legicManager.unregisterForBackendEvents(any<BackendEventListenerV2>()) } just runs
        every { legicManager.synchronizeWithBackend() } just runs
        every { legicManager.getAllNeonFilesWithState(any()) } returns null

        val result = saflokManager.synchronizeKeys(false)

        result.verifyFailure {
            MobileKeyException.KEY_NOT_FOUND isEqualTo this.mobileKeyException
        }
    }

    @Test
    fun `unlock is called with a valid room key and succeeds unlocking`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)
        val confirmationNumber = "confirmationNumber"
        val roomNumber = "101"
        val neonFile = setupNeonFile(
                confirmationNumber = confirmationNumber,
                roomNumber = roomNumber,
        )
        val neonFiles: List<NeonFile> = listOf(neonFile)
        val readerFoundReport: ReaderFoundReport = mockk(relaxed = true)
        val rssiAboveThreshold = 0
        val lcMessageEventByteArray = byteArrayOf(0, 1, 1)

        every { sdkStatus.isSuccess } returns true
        every { legicManager.getAllNeonFilesWithState(any()) } returns neonFiles
        // registerForReaderEvents
        every { legicManager.registerForReaderEvents(any()) } answers {
            lastArg<ReaderEventListener>().apply {
                readerReceivedReaderFoundReportEvent(readerFoundReport)
                readerConnectEvent(0, null, 0, null, null)
                readerDisconnectEvent(null, null)
            }
        }
        // readerReceivedReaderFoundReportEvent
        every { readerFoundReport.rssi } returns rssiAboveThreshold
        every { PayloadByteParser.dataForType(any<ByteArray>(), any<BytePayloadType>()) } returns "string"
        every { legicManager.connectToReader(any(), any()) } just runs
        // readerConnectEvent
        every { legicManager.unregisterForReaderEvents(any()) } just runs
        // registerForNeonFileEvents
        every { legicManager.registerForNeonFileEvents(any()) } answers {
            lastArg<NeonFileEventListener>().apply {
                readerReadNeonFileEvent(neonFile, null)
                backendNeonFileChangedEvent(null)
                backendRequestAddNeonFileDoneEvent(null)
                backendRequestRemoveNeonFileDoneEvent(null)
                readerWriteNeonFileEvent(null, null)
                readerReadNeonSubFileEvent(null, null, null)
                readerWriteNeonSubFileEvent(null, null, null)
            }
        }
        // readerReadNeonFileEvent
        every { legicManager.sendLcMessageToReader(any(), any(), any()) } just runs
        every { legicManager.unregisterForNeonFileEvents(any()) } just runs
        // registerForLcMessageEvents
        every { legicManager.registerForLcMessageEvents(any()) } answers {
            lastArg<LcMessageEventListener>().apply {
                readerLcMessageEvent(lcMessageEventByteArray, null, null)
                readerLcMessagePollingEvent(null, null)
                readerAddedLcMessageEvent(0, null)
                readerPasswordRequestEvent(null, null)
            }
        }
        every { legicManager.unregisterForLcMessageEvents(any()) } just runs
        every { PayloadByteParser.dataForType(any(), SaflokPayloadDataType.UNLOCK_STATUS) } returns PayloadResult.UNLOCK_SUCCESS
        // unlockWithNeonFile
        everyUnlockingWithNeonFile()

        val result = saflokManager.unlock(
            setupRoomKey(
                vendor = MobileKeyVendor.SAFLOK,
                confirmationNumber = confirmationNumber,
                roomNumber = roomNumber,
            )
        )

        result.verifySuccess()
    }

    @Test
    fun `unlock is called with a non-matching room key and fails early`() = runTest {
        val saflokManager = setupSaflokManager()
        val confirmationNumber = "confirmationNumberNoMatch"
        val roomNumber = "101"
        val neonFile = setupNeonFile(
                confirmationNumber = "confirmationNumberExpected",
                roomNumber = roomNumber,
        )
        val roomKey = setupRoomKey(
                vendor = MobileKeyVendor.SAFLOK,
                confirmationNumber = confirmationNumber,
                roomNumber = roomNumber
        )

        every { legicManager.getAllNeonFilesWithState(any()) } returns listOf(neonFile)

        val result = saflokManager.unlock(roomKey)

        result.verifyFailure {
            MobileKeyException.KEY_CONFIRMATION_NUMBER_VERIFICATION_FAILED isEqualTo this?.mobileKeyException
        }
    }

    @Test
    fun `unlock is called with a valid room key and fails during reader connection`() = runTest {
        val saflokManager = setupSaflokManager()
        val sdkStatus: SdkStatus = mockk(relaxed = true)
        val confirmationNumber = "confirmationNumber"
        val roomNumber = "101"
        val code = 1
        val reason = "the operation failed"
        val neonFile = setupNeonFile(
                confirmationNumber = confirmationNumber,
                roomNumber = roomNumber,
        )
        val neonFiles: List<NeonFile> = listOf(neonFile)

        every { sdkStatus.isSuccess } returns false
        every { sdkStatus.reason.errorCode } returns code
        every { sdkStatus.reason.errorDescription } returns reason
        every { sdkStatus.error } returns SdkError.GENERAL_ERROR
        every { legicManager.getAllNeonFilesWithState(any()) } returns neonFiles
        // registerForReaderEvents
        every { legicManager.registerForReaderEvents(any()) } answers {
            lastArg<ReaderEventListener>().apply {
                readerConnectFailedEvent(sdkStatus, null, null)
            }
        }
        // readerConnectFailedEvent
        every { legicManager.unregisterForReaderEvents(any()) } just runs
        every { legicManager.registerForNeonFileEvents(any()) } just runs
        every { legicManager.registerForLcMessageEvents(any()) } just runs
        // unlockWithNeonFile
        everyUnlockingWithNeonFile()

        val result = saflokManager.unlock(
                setupRoomKey(
                        vendor = MobileKeyVendor.SAFLOK,
                        confirmationNumber = confirmationNumber,
                        roomNumber = roomNumber,
                )
        )

        result.verifyFailure()
    }

    @Test
    fun `unlock is called with a valid room key and fails during neon file registration due to invalid neon file`() = runTest {
        val saflokManager = setupSaflokManager()
        val confirmationNumber = "confirmationNumber"
        val roomNumber = "101"
        val neonFile = setupNeonFile(
                confirmationNumber = confirmationNumber,
                roomNumber = roomNumber,
        )
        val badNeonFile: NeonFile? = null
        val roomKey = setupRoomKey(
                vendor = MobileKeyVendor.SAFLOK,
                confirmationNumber = confirmationNumber,
                roomNumber = roomNumber
        )

        every { legicManager.getAllNeonFilesWithState(any()) } returns listOf(neonFile)
        every { legicManager.registerForReaderEvents(any()) } just runs
        every { legicManager.registerForNeonFileEvents(any()) } answers {
            lastArg<NeonFileEventListener>()
                    .readerReadNeonFileEvent(badNeonFile, null)
        }

        every { legicManager.registerForLcMessageEvents(any()) } just runs

        everyUnlockingWithNeonFile(
                isRfInterfaceHardwareEnabledAnswer = { it returns false }
        )

        val result = saflokManager.unlock(roomKey)

        result.verifyFailure {
            MobileKeyException.UNLOCK_FAILED_INVALID_KEY isEqualTo this?.mobileKeyException
        }
    }

    @Test
    fun `stopUnlock is called with valid confirmation number`() = runTest {
        val saflokManager = setupSaflokManager()
        val confirmationNumber = "confirmationNumber"
        val neonFile = setupNeonFile(
                confirmationNumber = confirmationNumber
        )

        every { legicManager.isRfInterfaceActive(any()) } returns true
        every { legicManager.setRfInterfaceActive(any(), any()) } just runs
        every { legicManager.getAllNeonFilesWithState(any()) } returns listOf(neonFile)
        every { legicManager.setNeonFileActive(any(), any()) } just runs

        saflokManager.stopUnlock(confirmationNumber)

        verify { legicManager.setNeonFileActive(neonFile, false) }
    }

    @Test
    fun `stopUnlock is called with an invalid confirmation number`() = runTest {
        val saflokManager = setupSaflokManager()
        val confirmationNumber = "confirmationNumber"
        val neonFile = setupNeonFile(
                confirmationNumber = "noMatch-confirmationNumber"
        )

        every { legicManager.isRfInterfaceActive(any()) } returns true
        every { legicManager.setRfInterfaceActive(any(), any()) } just runs
        every { legicManager.getAllNeonFilesWithState(any()) } returns listOf(neonFile)
        every { legicManager.setNeonFileActive(any(), any()) } just runs

        saflokManager.stopUnlock(confirmationNumber)

        verify(inverse = true) { legicManager.setNeonFileActive(neonFile, false) }
    }

    @Test
    fun `stopUnlock is called and getAllNeonFilsWithState throws an exception`() = runTest {
        val saflokManager = setupSaflokManager()
        val confirmationNumber = "confirmationNumber"
        val sdkStatus = mockk<SdkStatus>(relaxed = true)

        every { legicManager.isRfInterfaceActive(any()) } returns true
        every { legicManager.setRfInterfaceActive(any(), any()) } just runs
        every { legicManager.getAllNeonFilesWithState(any()) } throws SdkException(sdkStatus)

        saflokManager.stopUnlock(confirmationNumber)

        verify { TLogger.d(any(), any()) }
        verify(exactly = 0) { legicManager.setNeonFileActive(any(), false) }
    }

    private fun everyUnlockingWithNeonFile(
            isRfInterfaceHardwareEnabledAnswer: (MockKStubScope<Boolean, Boolean>) -> Unit = { it returns true },
            isRfInterfaceHardwareSupportedAnswer: (MockKStubScope<Boolean, Boolean>) -> Unit = { it returns true },
            setNeonFileActiveAnswer: (MockKStubScope<Unit, Unit>) -> Unit = { it just runs },
            setNeonFileDefaultActiveAnswer: (MockKStubScope<Unit, Unit>) -> Unit = { it just runs },
            isRfInterfaceActiveAnswer: (MockKStubScope<Boolean, Boolean>) -> Unit = { it returns false },
            setRfInterfaceActiveAnswer: (MockKStubScope<Unit, Unit>) -> Unit = { it just runs },
    ) {
        // unlockWithNeonFile
        isRfInterfaceHardwareEnabledAnswer(
                every { legicManager.isRfInterfaceHardwareEnabled(any()) }
        )
        isRfInterfaceHardwareSupportedAnswer(
                every { legicManager.isRfInterfaceHardwareSupported(any()) }
        )
        setNeonFileActiveAnswer(every { legicManager.setNeonFileActive(any(), any()) })
        setNeonFileDefaultActiveAnswer(
                every { legicManager.setNeonFileDefaultActive(any(), any(), any()) }
        )
        isRfInterfaceActiveAnswer(every { legicManager.isRfInterfaceActive(any()) })
        setRfInterfaceActiveAnswer(every { legicManager.setRfInterfaceActive(any(), any()) })
    }
}
