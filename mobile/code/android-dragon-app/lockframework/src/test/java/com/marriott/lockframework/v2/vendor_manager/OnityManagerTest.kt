package com.marriott.lockframework.v2.vendor_manager

import android.content.Context
import android.content.Intent
import com.marriott.lockframework.utils.setupRoomKey
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isTrue
import com.utc.fs.trframework.DKPrimaryOpenResponse
import com.utc.fs.trframework.TRDevice
import com.utc.fs.trframework.TRDiscoveryRequest
import com.utc.fs.trframework.TRError
import com.utc.fs.trframework.TRFramework
import com.utc.fs.trframework.TRFramework.DKPrimaryOpenDelegate
import com.utc.fs.trframework.TRFramework.TRDeviceListDelegate
import com.utc.fs.trframework.TRFramework.TRErrorDelegate
import com.utc.fs.trframework.TRFrameworkError
import com.utc.fs.trframework.TRSyncRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.spyk
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Test

class OnityManagerTest : MarriottBaseTest() {
    private val context: Context = mockk(relaxed = true)
    private val trFramework: TRFramework = mockk(relaxed = true)

    override fun setup() {
        super.setup()
        mockkStatic(TLogger::class)
        mockkStatic(TRFramework::class)
        mockkStatic(TRSyncRequest::class)

        every { TLogger.d(any<String>(), any<String>()) } returns Unit
        every { TRFramework.sharedInstance() } returns trFramework
    }

    override fun tearDown() {
        unmockkStatic(TRFramework::class)
        unmockkStatic(TRSyncRequest::class)
        unmockkStatic(TLogger::class)
        super.tearDown()
    }

    private fun setupOnityManager(
            frameworkInitialized: Boolean = true
    ): OnityManager {
        every { TRFramework.sharedInstance() } returns
                (if (frameworkInitialized) trFramework else null) andThen
                trFramework

        return spyk(
                objToCopy = OnityManager(context, "url"),
                recordPrivateCalls = true
        )
    }

    private fun setupDevice(
            dateIssued: String = "2024-04-01T00:00:00Z",
            dateExpires: String = "2024-04-02T00:00:00Z",
            confirmationNumber: String = "confirmationNumber",
            roomNumber: String = "101",
            permissionID: Long = 100L,
    ): TRDevice {
        val trDevice: TRDevice = mockk(
                name = "$dateIssued$dateExpires$confirmationNumber$roomNumber$permissionID",
                relaxed = true
        )
        every { trDevice.metaData[any()] } returnsMany
                listOf(
                        dateIssued,
                        dateExpires,
                        confirmationNumber
                )
        every { trDevice.deviceName } returns roomNumber
        every { trDevice.permissionId } returns permissionID

        return trDevice
    }

    @Test
    fun `initializeFramework is called when the trFramework is not initialized`() {
        every { TRFramework.initFramework(any(), any()) } returns null

        setupOnityManager(frameworkInitialized = false)

        verify { TRFramework.initFramework(any(), any()) }
    }

    @Test
    fun `initializeFramework is not called when the trFramework is already initialized`() {
        setupOnityManager(frameworkInitialized = true)

        verify(inverse = true) { TRFramework.initFramework(any(), any()) }
    }

    @Test
    fun `initializeFramework is called and succeeds`() {
        every { TRFramework.initFramework(any(), any()) } returns null

        setupOnityManager(frameworkInitialized = false)

        verify { TLogger.d(any(), "Framework Initialized") }
    }

    @Test
    fun `initializeFramework is called and framework initialize fails once`() {
        val error: TRError = mockk(relaxed = true)

        every { TRFramework.initFramework(any(), any()) } returns error andThen null
        every { TRFramework.resetSharedFramework(any()) } returns null

        setupOnityManager(frameworkInitialized = false)

        verify { TLogger.d(any(), "Framework Reinitialization Successful") }
    }

    @Test
    fun `initializeFramework is called and framework initialize fails twice`() {
        val error: TRError = mockk(relaxed = true)

        every { TRFramework.initFramework(any(), any()) } returns error andThen error
        every { TRFramework.resetSharedFramework(any()) } returns null

        setupOnityManager(frameworkInitialized = false)

        verify { TLogger.d(any(), "REINITIALIZATION FAILED") }
    }

    @Test
    fun `isEndpointSetup is called and the framework is setup`() = runTest {
        every { trFramework.localDeviceSerialNumber } returns "some number"

        val result = setupOnityManager().isEndpointSetup()

        result.isTrue()
    }

    @Test
    fun `registerDevice is called and succeeds`() = runTest {
        val onityManager = setupOnityManager()

        coEvery { trFramework.setAuthorizationCode(any(), any(), any(), any()) } answers {
            this.lastArg<TRErrorDelegate>().onComplete(null)
        }

        val result = onityManager.registerDevice("", "")

        result.verifySuccess()
    }

    @Test
    fun `registerDevice is called and fails`() = runTest {
        val error = TRError(
                TRFrameworkError.TRFrameworkErrorAlreadyAuthorized
        )

        val onityManager = setupOnityManager()

        coEvery { trFramework.setAuthorizationCode(any(), any(), any(), any()) } answers {
            this.lastArg<TRErrorDelegate>().onComplete(error)
        }

        coEvery { onityManager.unregisterDevice() } returns
                Either.Success(Unit)

        val result = onityManager.registerDevice("", "")

        result.verifyFailure()
    }

    @Test
    fun `registerDevice is called and fails and then recovers`() = runTest {
        val error = TRError(
                TRFrameworkError.TRFrameworkErrorAlreadyAuthorized
        )

        val onityManager = setupOnityManager()

        coEvery { trFramework.setAuthorizationCode(any(), any(), any(), any()) } answers {
            lastArg<TRErrorDelegate>().onComplete(error)
        } andThenAnswer {
            lastArg<TRErrorDelegate>().onComplete(null)
        }

        coEvery { onityManager.unregisterDevice() } returns
                Either.Success(Unit)

        val result = onityManager.registerDevice("", "")

        coVerify { onityManager.unregisterDevice() }

        result.verifySuccess()
    }

    @Test
    fun `unregisterDevice is called and succeeds`() = runTest {
        coEvery { trFramework.removeAuthorizations(any()) } answers {
            lastArg<TRErrorDelegate>().onComplete(null)
        }

        val onityManager = setupOnityManager()

        val result = onityManager.unregisterDevice()

        result.verifySuccess()
    }

    @Test
    fun `unregisterDevice is called and fails`() = runTest {
        coEvery { trFramework.removeAuthorizations(any()) } answers {
            lastArg<TRErrorDelegate>().onComplete(
                    TRError(
                            TRFrameworkError.TRFrameworkErrorDeviceConnectionFailure
                    )
            )
        }

        val onityManager = setupOnityManager()

        val result = onityManager.unregisterDevice()

        result.verifyFailure()
    }

    @Test
    fun `synchronizeKeys called with remote false and succeeds`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val onityManager = setupOnityManager()

        // only this key is valid and will return from the function
        val deviceValid: TRDevice = setupDevice(
                confirmationNumber = confirmationNumber,
        )
        val deviceBadDateIssued: TRDevice = setupDevice(
                confirmationNumber = confirmationNumber,
                dateIssued = "somebadstring"
        )
        val deviceBadExpirationIssued: TRDevice = setupDevice(
                confirmationNumber = confirmationNumber,
                dateExpires = "somebadstring"
        )

        coEvery { trFramework.listAuthorizedDevices(any()) } answers {
            lastArg<TRDeviceListDelegate>().onComplete(
                ArrayList<TRDevice>().apply {
                    add(deviceValid)
                    add(deviceBadDateIssued)
                    add(deviceBadExpirationIssued)
                },
                null
            )
        }

        val result = onityManager.synchronizeKeys(withRemote = false)

        result.verifySuccess {
            this.first().confirmationNumber isEqualTo confirmationNumber
            this.size isEqualTo 1
        }
    }

    @Test
    fun `synchronizeKeys called with remote false and fails`() = runTest {
        val error = TRError(
                TRFrameworkError.TRFrameworkErrorDeviceConnectionFailure
        )
        val onityManager = setupOnityManager()

        coEvery { trFramework.listAuthorizedDevices(any()) } answers {
            lastArg<TRDeviceListDelegate>().onComplete(
                    null, error
            )
        }

        val result = onityManager.synchronizeKeys(withRemote = false)

        result.verifyFailure()
    }

    @Test
    fun `synchronizeKeys called with remote true and sync fails`() = runTest {
        val onityManager = setupOnityManager()
        val request: TRSyncRequest = mockk(relaxed = true)
        val error = TRError(
                TRFrameworkError.TRFrameworkErrorAuthorizationInvalidated
        )

        coEvery { TRSyncRequest.requestWithSyncType(any()) } returns request
        coEvery { trFramework.requestSyncWithServer(any()) } just runs
        coEvery { request.setSyncCompletedCallback(any()) } answers {
            lastArg<TRErrorDelegate>().onComplete(
                    error
            )
        }
        coEvery { onityManager.unregisterDevice() } returns Either.Success(Unit)

        val result = onityManager.synchronizeKeys(withRemote = true)

        coVerify { TLogger.d(any(), any()) }

        result.verifyFailure {
            this.mobileKeyException isEqualTo MobileKeyException.DEVICE_REGISTRATION_REVOKED
        }
    }

    @Test
    fun `synchronizeKeys called with remote true and sync succeeds`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val onityManager = setupOnityManager()
        val request: TRSyncRequest = mockk(relaxed = true)

        // only this key is valid and will return from the function
        val deviceValid: TRDevice = setupDevice(
                confirmationNumber = confirmationNumber,
        )
        val deviceBadDateIssued: TRDevice = setupDevice(
                confirmationNumber = confirmationNumber,
                dateIssued = "somebadstring"
        )
        val deviceBadExpirationIssued: TRDevice = setupDevice(
                confirmationNumber = confirmationNumber,
                dateExpires = "somebadstring"
        )

        coEvery { TRSyncRequest.requestWithSyncType(any()) } returns request
        coEvery { trFramework.requestSyncWithServer(any()) } just runs
        coEvery { request.setSyncCompletedCallback(any()) } answers {
            lastArg<TRErrorDelegate>().onComplete(null)
        }
        coEvery { onityManager.unregisterDevice() } returns Either.Success(Unit)
        coEvery { trFramework.listAuthorizedDevices(any()) } answers {
            lastArg<TRDeviceListDelegate>().onComplete(
                    ArrayList<TRDevice>().apply {
                        add(deviceValid)
                        add(deviceBadDateIssued)
                        add(deviceBadExpirationIssued)
                    },
                    null
            )
        }

        val result = onityManager.synchronizeKeys(withRemote = true)

        result.verifySuccess {
            this.first().confirmationNumber isEqualTo confirmationNumber
        }
    }

    @Test
    fun `unlock called with roomKey and succeeds while there is no active discovery`() = runTest {
        val discoveryRequest: TRDiscoveryRequest = mockk(relaxed = true)
        val onityManager = setupOnityManager(true)
        val nearbyDevice = setupDevice()
        val nearbyDevices = ArrayList<TRDevice>().apply {
            add(nearbyDevice)
        }
        val roomKey = setupRoomKey(vendor = MobileKeyVendor.ONITY)
        val openResponse: DKPrimaryOpenResponse = mockk(relaxed = true)

        every { trFramework.activeDiscovery } returns null
        every { onityManager invoke "discoveryRequest" withArguments emptyList() } returns discoveryRequest
        every { discoveryRequest.setDelegate(any()) } answers {
            lastArg<TRDiscoveryRequest.TRDiscoveryDelegate>().apply {
                discoveryStarted()
                discoveryEnded()
                nearbyDevicesChanged(nearbyDevices)
            }
        }
        every { trFramework.stopDiscovery() } just runs
        every { trFramework.startDiscovery(any()) } just runs

        every { trFramework.activeDevices } returns ArrayList()
        every { trFramework.primaryOpen(any(), any()) } answers {
            lastArg<DKPrimaryOpenDelegate>().onComplete(openResponse)
        }
        every { openResponse.device } returns nearbyDevice
        every { openResponse.error } returns null

        val result = onityManager.unlock(roomKey)

        verify { TLogger.d(any(), "Discovery Started") }
        verify { TLogger.d(any(), "Discovery Ended") }
        verify { TLogger.d(any(), "Matching Lock Found") }

        result.verifySuccess()
    }

    @Test
    fun `unlock called with roomKey and succeeds while there is no active discovery fails during discovery`() = runTest {
        val discoveryRequest: TRDiscoveryRequest = mockk(relaxed = true)
        val onityManager = setupOnityManager(true)
        val roomKey = setupRoomKey(vendor = MobileKeyVendor.ONITY)
        val trError = TRError(
                TRFrameworkError.TRFrameworkErrorDeviceConnectionFailure
        )

        every { trFramework.activeDiscovery } returns null
        every { onityManager invoke "discoveryRequest" withArguments emptyList() } returns discoveryRequest
        every { discoveryRequest.setDelegate(any()) } answers {
            lastArg<TRDiscoveryRequest.TRDiscoveryDelegate>().apply {
                discoveryStarted()
                discoveryEnded()
                discoveryError(true, trError)
            }
        }

        val result = onityManager.unlock(roomKey)

        result.verifyFailure {
            this?.mobileKeyException isEqualTo MobileKeyException.UNLOCK_FAILED_PAIRING
        }
    }

    @Test
    fun `stopUnlock is called while there is an activeDiscovery`() = runTest {
        val discoveryRequest: TRDiscoveryRequest = mockk(relaxed = true)
        val onityManager = setupOnityManager(true)

        every { trFramework.activeDiscovery } returns discoveryRequest
        every { trFramework.stopDiscovery() } just runs

        onityManager.stopUnlock("confirmationNumber")

        verify { trFramework.stopDiscovery() }
    }

    @Test
    fun `OnityAutoSyncBroadcastReceiver onReceive is called and the intent action is empty`() {
        val receiver = OnityAutoSyncBroadcastReceiver { }
        val intent = Intent().apply {
            action = ""
        }

        receiver.onReceive(context, intent)

        verify(inverse = true) { TLogger.d(any(), any()) }
    }

    @Test
    fun `OnityAutoSyncBroadcastReceiver onReceive is called and the intent action is valid and contains valid data`() {
        val callback: () -> Unit = mockk(relaxed = true)
        val receiver = OnityAutoSyncBroadcastReceiver(callback = callback)
        val intent: Intent = mockk()

        every { intent.action } returns TRFramework.AUTO_SYNC_NOTIFICATION
        every { intent.getStringExtra(TRFramework.AUTO_SYNC_EXTRA_ERROR) } returns null
        every { intent.getStringExtra(TRFramework.AUTO_SYNC_EXTRA_TRIGGERED_FROM) } returns null

        receiver.onReceive(context, intent)

        verify { callback.invoke() }
    }

    @Test
    fun `OnityAutoSyncBroadcastReceiver onReceive is called and the intent action is valid and contains an error`() {
        val callback: () -> Unit = mockk(relaxed = true)
        val receiver = OnityAutoSyncBroadcastReceiver(callback = callback)
        val intent: Intent = mockk()
        val errorTitle = "error"
        val errorTriggeredFrom = "the test"

        every { intent.action } returns TRFramework.AUTO_SYNC_NOTIFICATION
        every { intent.getStringExtra(TRFramework.AUTO_SYNC_EXTRA_ERROR) } returns errorTitle
        every { intent.getStringExtra(TRFramework.AUTO_SYNC_EXTRA_TRIGGERED_FROM) } returns errorTriggeredFrom

        receiver.onReceive(context, intent)

        verify(inverse = true) { callback.invoke() }
        verify { TLogger.d(any(), "On auto sync completion from $errorTriggeredFrom, error: $errorTitle") }
    }

    @Test
    fun `OnityAutoSyncBroadcastReceiver onReceive is called with valid intent data and callback fails`() {
        val callback: () -> Unit = mockk(relaxed = true)
        val receiver = OnityAutoSyncBroadcastReceiver(callback = callback)
        val intent: Intent = mockk()
        val exception = Exception()

        every { intent.action } returns TRFramework.AUTO_SYNC_NOTIFICATION
        every { intent.getStringExtra(TRFramework.AUTO_SYNC_EXTRA_ERROR) } returns null
        every { intent.getStringExtra(TRFramework.AUTO_SYNC_EXTRA_TRIGGERED_FROM) } returns null
        every { callback() } throws exception

        receiver.onReceive(context, intent)

        verify(atLeast = 2) { TLogger.d(any(), any()) }
    }

    @Test
    fun `getSDKVersion returns TRFramework version`() {
        val onityManager = setupOnityManager(true)

        val result = onityManager.getSDKVersion()

        result isEqualTo TRFramework.VERSION_STRING
    }
}
