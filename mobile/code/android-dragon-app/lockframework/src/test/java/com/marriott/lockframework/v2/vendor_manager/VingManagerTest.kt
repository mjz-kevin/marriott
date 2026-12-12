package com.marriott.lockframework.v2.vendor_manager

import android.content.Context
import com.assaabloy.mobilekeys.api.EndpointSetupConfiguration
import com.assaabloy.mobilekeys.api.MobileKey
import com.assaabloy.mobilekeys.api.MobileKeys
import com.assaabloy.mobilekeys.api.MobileKeysApi
import com.assaabloy.mobilekeys.api.MobileKeysApiErrorCode
import com.assaabloy.mobilekeys.api.MobileKeysCallback
import com.assaabloy.mobilekeys.api.MobileKeysException
import com.assaabloy.mobilekeys.api.ble.OpeningResult
import com.assaabloy.mobilekeys.api.ble.OpeningStatus
import com.assaabloy.mobilekeys.api.ble.OpeningType
import com.assaabloy.mobilekeys.api.ble.Reader
import com.assaabloy.mobilekeys.api.ble.ReaderConnectionCallback
import com.assaabloy.mobilekeys.api.ble.ReaderConnectionListener
import com.assaabloy.mobilekeys.api.util.DeviceStatus
import com.marriott.lockframework.utils.setupRoomKey
import com.marriott.lockframework.v2.extension.toMobileKeyError
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.lockframework.v2.util.VingPayloadHelper.ByteArrayHelper
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEmptyString
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import io.mockk.MockKMatcherScope
import io.mockk.OfTypeMatcher
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.spyk
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Date

class VingManagerTest : MarriottBaseTest() {
    private val context: Context = mockk(relaxed = true)
    private val vingMobileKeyApi: MobileKeysApi = mockk(relaxed = true)
    private val mobileKeys: MobileKeys = mockk(relaxed = true)

    override fun setup() {
        super.setup()

        mockkStatic(TLogger::class)
        mockkStatic(MobileKeysApi::class)
        mockkStatic(ByteArrayHelper::class)

        every { vingMobileKeyApi.mobileKeys } returns mobileKeys
        every { TLogger.d(any<String>(), any<String>()) } returns Unit
        every { MobileKeysApi.getInstance() } returns vingMobileKeyApi
    }

    override fun tearDown() {
        unmockkStatic(MobileKeysApi::class)
        unmockkStatic(TLogger::class)
        unmockkStatic(ByteArrayHelper::class)
        super.tearDown()
    }

    private fun setupVingManager(): VingManager {
        every { MobileKeysApi.getInstance() } returns vingMobileKeyApi

        return spyk(
                objToCopy = VingManager(context),
                recordPrivateCalls = true
        )
    }

    private fun setupMobileKey(
            confirmationNumber: String = "confirmationNumber",
            roomNumber: String = "101",
            dateIssued: Date = Date(),
            dateExpires: Date = Date(),
    ): MobileKey {
        val keyMock: MobileKey = mockk(
                name = "$confirmationNumber#$roomNumber"
        )

        every { keyMock.label } returns "$confirmationNumber#$roomNumber"
        every { keyMock.cardNumber } returns "2024-04-01T00:00:00#1234"
        every { keyMock.beginDate.time } returns dateIssued
        every { keyMock.endDate.time } returns dateExpires

        return keyMock
    }

    @Test
    fun `initialize is called when the vingManager is created`() {
        every { vingMobileKeyApi.initialize(any(), any(), any()) } just runs

        setupVingManager()

        verify { vingMobileKeyApi.initialize(any(), any(), any()) }
    }

    @Test
    fun `handleApplicationStartup ving starts up successfully`() = runTest {
        every { vingMobileKeyApi.mobileKeys.applicationStartup(any()) } answers {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionCompleted()
        }

        val result = setupVingManager().handleApplicationStartup()

        result.verifySuccess()
    }

    @Test
    fun `handleApplicationStartup ving fails to start up and then starts up successfully`() = runTest {
        val error = MobileKeysException(MobileKeysApiErrorCode.VAULT_CORRUPT)
        val vingManager = setupVingManager()

        every { vingMobileKeyApi.mobileKeys.applicationStartup(any()) } answers {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionFailed(error)
        } andThenAnswer {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionCompleted()
        }
        coEvery { vingManager.unregisterDevice() } returns Either.Success(Unit)

        val result = vingManager.handleApplicationStartup()

        result.verifySuccess()
    }

    @Test
    fun `handleApplicationStartup ving fails to start up and is not recoverable`() = runTest {
        val error = MobileKeysException(MobileKeysApiErrorCode.VAULT_CORRUPT)
        val mkError = error.toMobileKeyError()
        val vingManager = setupVingManager()

        every { vingMobileKeyApi.mobileKeys.applicationStartup(any()) } answers {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionFailed(error)
        }
        coEvery { vingManager.unregisterDevice() } returns Either.Success(Unit)

        val result = vingManager.handleApplicationStartup()

        result.verifyFailure {
            mkError.errorCode() isEqualTo this.errorCode()
        }
    }

    @Test
    fun `isEndpointSetup returns true`() = runTest {
        val vingManager = setupVingManager()

        every { vingMobileKeyApi.mobileKeys.isEndpointSetupComplete } returns true

        val result = vingManager.isEndpointSetup()

        result.isTrue()
    }

    @Test
    fun `isEndpointSetup ving api throws and exception and returns false`() = runTest {
        val vingManager = setupVingManager()

        every {
            vingMobileKeyApi.mobileKeys.isEndpointSetupComplete
        } throws MobileKeysException(MobileKeysApiErrorCode.INTERNAL_ERROR)

        val result = vingManager.isEndpointSetup()

        result.isFalse()
    }

    @Test
    fun `getSDKVersion returns the ving sdk version`() {
        val vingManager = setupVingManager()
        val version = "vingSDKVersion"

        every {
            vingMobileKeyApi.mobileKeys.endpointInfo.mobileKeysAPIVersion
        } returns version

        val result = vingManager.getSDKVersion()

        result isEqualTo version
    }

    @Test
    fun `getSDKVersion throws an exception and returns an empty string`() {
        val vingManager = setupVingManager()

        every {
            vingMobileKeyApi.mobileKeys.endpointInfo.mobileKeysAPIVersion
        } throws MobileKeysException(MobileKeysApiErrorCode.INTERNAL_ERROR)

        val result = vingManager.getSDKVersion()

        result.isEmptyString()
    }

    @Test
    fun `registerDevice called and is able to successfully register`() = runTest {
        val vingManager = setupVingManager()

        every { vingMobileKeyApi.mobileKeys.endpointSetup(any(), any(), any<EndpointSetupConfiguration>()) } answers {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionCompleted()
        }

        val result = vingManager.registerDevice("deviceId", "token")

        result.verifySuccess()
    }

    @Test
    fun `registerDevice called and is unable to register the device`() = runTest {
        val vingManager = setupVingManager()
        val code1 = MobileKeysApiErrorCode.INVALID_INVITATION_CODE
        val code2 = MobileKeysApiErrorCode.DEVICE_SETUP_FAILED
        val error = MobileKeysException(code1)
        val error2 = MobileKeysException(code2)

        every { vingMobileKeyApi.mobileKeys.endpointSetup(any(), any(), any<EndpointSetupConfiguration>()) } answers {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionFailed(error)
        } andThenAnswer {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionFailed(error2)
        }
        coEvery { vingManager.unregisterDevice() } returns Either.Success(Unit)

        val result1 = vingManager.registerDevice("deviceId", "token")
        val result2 = vingManager.registerDevice("deviceId", "token")

        result1.verifyFailure {
            code1.ordinal isEqualTo this.vendorCode
        }

        result2.verifyFailure {
            code2.ordinal isEqualTo this.vendorCode
        }
    }

    @Test
    fun `unregisterDevice called and is able to successfully unregister`() = runTest {
        val vingManager = setupVingManager()

        every { vingMobileKeyApi.mobileKeys.unregisterEndpoint(any()) } answers {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionCompleted()
        }

        val result = vingManager.unregisterDevice()

        verify { TLogger.d(any(), "Device Unregistered") }

        result.verifySuccess()
    }

    @Test
    fun `unregisterDevice called and is unable to unregister the device`() = runTest {
        val vingManager = setupVingManager()
        val error = MobileKeysException(
                MobileKeysApiErrorCode.INTERNAL_ERROR
        )

        every { vingMobileKeyApi.mobileKeys.unregisterEndpoint(any()) } answers {
            firstArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionFailed(error)
        }

        val result = vingManager.unregisterDevice()

        result.verifyFailure {
            MobileKeysApiErrorCode.INTERNAL_ERROR.ordinal isEqualTo this.vendorCode
        }
    }

    @Test
    fun `synchronizeKeys is called and syncWithServer succeeds`() = runTest {
        val confirmationNumber = "myConfirmationNumber"
        val vingManager = setupVingManager()
        val mobileKey1 = setupMobileKey(
                confirmationNumber = confirmationNumber
        )
        val mobileKey2 = setupMobileKey(
                confirmationNumber = confirmationNumber,
                roomNumber = "102"
        )

        every { vingMobileKeyApi.mobileKeys.endpointUpdate(any()) } answers {
            lastArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionCompleted()
        }

        coEvery {
            vingMobileKeyApi.mobileKeys.listMobileKeys()
        } returns listOf(mobileKey1, mobileKey2)

        val result = vingManager.synchronizeKeys(false)

        result.verifySuccess {
            this.first().confirmationNumber isEqualTo confirmationNumber
        }
    }

    @Test
    fun `synchronizeKeys is called and syncWithServer fails`() = runTest {
        val vingManager = setupVingManager()
        val error = MobileKeysException(
                MobileKeysApiErrorCode.INTERNAL_ERROR
        )

        every { vingMobileKeyApi.mobileKeys.endpointUpdate(any()) } answers {
            lastArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionFailed(error)
        }

        val result = vingManager.synchronizeKeys(false)

        result.verifyFailure()
    }

    @Test
    fun `synchronizeKeys is called and vingMobileKeyApi throws an exception`() = runTest {
        val vingManager = setupVingManager()
        val error = MobileKeysException(
                MobileKeysApiErrorCode.INTERNAL_ERROR
        )

        every { vingMobileKeyApi.mobileKeys.endpointUpdate(any()) } answers {
            lastArg<MobileKeysCallback>()
                    .handleMobileKeysTransactionCompleted()
        }

        every { vingMobileKeyApi.mobileKeys.listMobileKeys() } throws error

        val result = vingManager.synchronizeKeys(false)

        result.verifyFailure()
    }

    @Test
    fun `unlock is called with a valid key and succeeds`() = runTest {
        val vingManager = setupVingManager()
        val reader: Reader = mockk(relaxed = true)
        val openingResult: OpeningResult = mockk(relaxed = true)
        val lockInfo = LockInfo(
                name = "101",
                serialNumber = "0213",
                batteryStatus = "a",
                firmwareVersion = "1.0"
        )
        val roomKey = setupRoomKey(vendor = MobileKeyVendor.VING)

        fun MockKMatcherScope.readerConnectionCallback(): ReaderConnectionCallback {
            return constructedWith<ReaderConnectionCallback>(OfTypeMatcher<Context>(Context::class))
        }

        fun MockKMatcherScope.deviceStatus(): DeviceStatus {
            return constructedWith<DeviceStatus>(OfTypeMatcher<Context>(Context::class))
        }

        mockkConstructor(ReaderConnectionCallback::class)
        mockkConstructor(DeviceStatus::class)

        every {
            readerConnectionCallback().registerReceiver(any())
        } answers {
            lastArg<ReaderConnectionListener>().apply {
                onReaderConnectionOpened(null, null)
                onReaderConnectionClosed(reader, openingResult)
            }

        }
        every { readerConnectionCallback().unregisterReceiver() } just runs
        every { vingMobileKeyApi.readerConnectionController.stopScanning() } just runs
        every { openingResult.statusPayload } returns byteArrayOf(12, 15, 31)
        every { ByteArrayHelper.containsData(any()) } returns true
        every { vingManager invoke "getLockInfo" withArguments listOf(any<Reader>(), any<ByteArray>()) } returns lockInfo
        every { ByteArrayHelper.didUnlock(any()) } returns true

        every { deviceStatus().bluetoothEnabled(any()) } returns true
        every { deviceStatus().bluetoothPermitted(any()) } returns true
        every { deviceStatus().bluetoothReadyToGo(any()) } returns true
        every { vingMobileKeyApi.isInitialized } returns true
        every { vingMobileKeyApi.mobileKeys.isEndpointSetupComplete } returns true
        every { vingMobileKeyApi.readerConnectionController.isScanning } returns true
        every { vingMobileKeyApi.readerConnectionController.startScanning() } just runs

        val result = vingManager.unlock(roomKey)

        result.verifySuccess()
    }

    @Test
    fun `unlock is called with a valid key but the endpoint is not setup, unlock will fail`() = runTest {
        val vingManager = setupVingManager()
        val roomKey = setupRoomKey(vendor = MobileKeyVendor.VING)

        fun MockKMatcherScope.readerConnectionCallback(): ReaderConnectionCallback {
            return constructedWith<ReaderConnectionCallback>(OfTypeMatcher<Context>(Context::class))
        }

        fun MockKMatcherScope.deviceStatus(): DeviceStatus {
            return constructedWith<DeviceStatus>(OfTypeMatcher<Context>(Context::class))
        }

        mockkConstructor(ReaderConnectionCallback::class)
        mockkConstructor(DeviceStatus::class)

        every {
            readerConnectionCallback().registerReceiver(any())
        } answers {
            lastArg<ReaderConnectionListener>().apply {
                onReaderConnectionOpened(null, null)
            }

        }

        every { deviceStatus().bluetoothEnabled(any()) } returns true
        every { deviceStatus().bluetoothPermitted(any()) } returns true
        every { deviceStatus().bluetoothReadyToGo(any()) } returns true
        every {
            vingMobileKeyApi.isInitialized
        } returns true
        every {
            vingMobileKeyApi.mobileKeys.isEndpointSetupComplete
        } returns false
        every { vingMobileKeyApi.readerConnectionController.isScanning } returns true
        every { vingMobileKeyApi.readerConnectionController.startScanning() } just runs

        val result = vingManager.unlock(roomKey)

        result.verifyFailure {
            this?.mobileKeyException isEqualTo MobileKeyException.VENDOR_STARTUP_FAILED
        }
    }

    @Test
    fun `unlock is called with a valid key but the sdk is not setup, unlock will fail`() = runTest {
        val vingManager = setupVingManager()
        val roomKey = setupRoomKey(vendor = MobileKeyVendor.VING)

        fun MockKMatcherScope.readerConnectionCallback(): ReaderConnectionCallback {
            return constructedWith<ReaderConnectionCallback>(OfTypeMatcher<Context>(Context::class))
        }

        fun MockKMatcherScope.deviceStatus(): DeviceStatus {
            return constructedWith<DeviceStatus>(OfTypeMatcher<Context>(Context::class))
        }

        mockkConstructor(ReaderConnectionCallback::class)
        mockkConstructor(DeviceStatus::class)

        every {
            readerConnectionCallback().registerReceiver(any())
        } answers {
            lastArg<ReaderConnectionListener>().apply {
                onReaderConnectionOpened(null, null)
            }

        }

        every { deviceStatus().bluetoothEnabled(any()) } returns true
        every { deviceStatus().bluetoothPermitted(any()) } returns true
        every { deviceStatus().bluetoothReadyToGo(any()) } returns true
        every {
            vingMobileKeyApi.isInitialized
        } returns false
        every {
            vingMobileKeyApi.mobileKeys.isEndpointSetupComplete
        } returns true
        every { vingMobileKeyApi.readerConnectionController.isScanning } returns true
        every { vingMobileKeyApi.readerConnectionController.startScanning() } just runs

        val result = vingManager.unlock(roomKey)

        result.verifyFailure {
            this?.mobileKeyException isEqualTo MobileKeyException.SDK_STARTUP_FAILED
        }
    }

    @Test
    fun `unlock is called with a valid key and the reader connection fails`() = runTest {
        val vingManager = setupVingManager()
        val reader: Reader = mockk(relaxed = true)
        val openingType: OpeningType = mockk(relaxed = true)
        val openingStatus: OpeningStatus = OpeningStatus.OUT_OF_RANGE
        val roomKey = setupRoomKey(vendor = MobileKeyVendor.VING)

        fun MockKMatcherScope.readerConnectionCallback(): ReaderConnectionCallback {
            return constructedWith<ReaderConnectionCallback>(OfTypeMatcher<Context>(Context::class))
        }

        fun MockKMatcherScope.deviceStatus(): DeviceStatus {
            return constructedWith<DeviceStatus>(OfTypeMatcher<Context>(Context::class))
        }

        mockkConstructor(ReaderConnectionCallback::class)
        mockkConstructor(DeviceStatus::class)

        every {
            readerConnectionCallback().registerReceiver(any())
        } answers {
            lastArg<ReaderConnectionListener>().apply {
                onReaderConnectionFailed(reader, openingType, openingStatus)
            }

        }
        every { readerConnectionCallback().unregisterReceiver() } just runs
        every { vingMobileKeyApi.readerConnectionController.stopScanning() } just runs

        every { deviceStatus().bluetoothEnabled(any()) } returns true
        every { deviceStatus().bluetoothPermitted(any()) } returns true
        every { deviceStatus().bluetoothReadyToGo(any()) } returns true
        every { vingMobileKeyApi.isInitialized } returns true
        every { vingMobileKeyApi.mobileKeys.isEndpointSetupComplete } returns true
        every { vingMobileKeyApi.readerConnectionController.isScanning } returns false
        every { vingMobileKeyApi.readerConnectionController.startScanning() } just runs

        val result = vingManager.unlock(roomKey)

        result.verifyFailure {
            this?.mobileKeyException isEqualTo MobileKeyException.UNLOCK_FAILED_NO_CONNECTION
        }
    }

    @Test
    fun `stopUnlock is called with a valid confirmation number`() = runTest {
        val vingManager = setupVingManager()
        val confirmationNumber = "confirmationNumber"

        vingManager.stopUnlock(confirmationNumber)

        every { vingMobileKeyApi.readerConnectionController.stopScanning() } just runs

        verify { vingMobileKeyApi.readerConnectionController.stopScanning() }
    }
}
