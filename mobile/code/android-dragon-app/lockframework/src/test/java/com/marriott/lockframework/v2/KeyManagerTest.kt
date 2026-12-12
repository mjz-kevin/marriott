package com.marriott.lockframework.v2

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ProcessLifecycleOwner
import com.assaabloy.mobilekeys.api.MobileKeysApiErrorCode
import com.assaabloy.mobilekeys.api.MobileKeysException
import com.marriott.lockframework.utils.setupRoomKey
import com.marriott.lockframework.v2.dao.RoomKeyDao
import com.marriott.lockframework.v2.delegate.VendorDelegate
import com.marriott.lockframework.v2.extension.toMobileKeyError
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.MobileKeyRegistrationResult
import com.marriott.lockframework.v2.model.MobileKeySyncResult
import com.marriott.lockframework.v2.model.MobileKeyUnlockResult
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.persistence.MobileKeyDatabase
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.lockframework.v2.vendor_manager.OnityManager
import com.marriott.lockframework.v2.vendor_manager.SaflokManager
import com.marriott.lockframework.v2.vendor_manager.VendorManager
import com.marriott.lockframework.v2.vendor_manager.VingManager
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Test

class KeyManagerTest : MarriottBaseTest() {
    private val context = mockk<Context>(relaxed = true)
    private val lifeCycleOwner: LifecycleOwner = mockk()
    private val lifecycle = LifecycleRegistry(mockk(relaxed = true))

    private val vingManager: VingManager = mockk(relaxed = true)
    private val onityManager: OnityManager = mockk(relaxed = true)
    private val saflokManager: SaflokManager = mockk(relaxed = true)
    private val roomKeyDao: RoomKeyDao = mockk(relaxed = true)

    private val vingDelegate = MockDelegate(vingManager)
    private val onityDelegate = MockDelegate(onityManager)
    private val saflokDelegate = MockDelegate(saflokManager)

    private fun setupKeyManager(): KeyManager = KeyManager(
            context = context,
            applicationScope = this.testScope,
            roomKeyDao = roomKeyDao,
            onityDelegate = onityDelegate,
            vingDelegate = vingDelegate,
            saflokDelegate = saflokDelegate,
    )

    override fun setup() {
        super.setup()
        mockkObject(ProcessLifecycleOwner)
        mockkStatic("kotlinx.coroutines.TimeoutKt")

        every { ProcessLifecycleOwner.get() } returns lifeCycleOwner
        every { lifeCycleOwner.lifecycle } returns lifecycle
    }

    override fun tearDown() {
        unmockkStatic(ProcessLifecycleOwner::class)
        unmockkStatic("kotlinx.coroutines.TimeoutKt")
        super.tearDown()
    }

    @Test
    fun `when isRegistered is called returns the result from the vendorManager isEndpointSetup`() = runTest {
        coEvery { vingManager.isEndpointSetup() } returns true
        coEvery { vingManager.didStartup } returns MutableStateFlow(null).asStateFlow()

        val keyManager = setupKeyManager()

        val result = keyManager.isRegistered(MobileKeyVendor.VING)

        result.isTrue()
    }

    @Test
    fun `when registerDevice is called and the vendor manager returns a success the result is a success`() = runTest {
        coEvery { vingManager.registerDevice(any(), any()) } returns
            Either.Success(Unit)

        val keyManager = setupKeyManager()

        val result = keyManager.registerDevice(
                MobileKeyVendor.VING,
                deviceId = "deviceId",
                mpgToken = "token"
        )

        result isEqualTo MobileKeyRegistrationResult.Success
    }

    @Test
    fun `when registerDevice is called and the vendor manager returns a failure the result is a failure`() = runTest {
        val error = MobileKeyError(
                mobileKeyException = MobileKeyException.DEVICE_ALREADY_REGISTERED
        )
        coEvery { vingManager.registerDevice(any(), any()) } returns
                Either.Failure(error)

        val keyManager = setupKeyManager()

        val result = keyManager.registerDevice(
                MobileKeyVendor.VING,
                deviceId = "deviceId",
                mpgToken = "token"
        )

        result isEqualTo MobileKeyRegistrationResult.RegistrationFailed(error, "token")
    }

    @Test
    fun `when registerDevice is called and the vendor manager returns a timeout the result is a timeout`() = runTest {
        coEvery {
            withTimeoutOrNull<Either<Unit, MobileKeyError>>(timeMillis = any(), block = any())
        } returns null

        val keyManager = setupKeyManager()

        val result = keyManager.registerDevice(
                MobileKeyVendor.VING,
                deviceId = "deviceId",
                mpgToken = "token"
        )

        result isEqualTo MobileKeyRegistrationResult.RegistrationTimeout
    }

    @Test
    fun `when syncKey is called and vendor manager succeeds and the key matches, return KeySynced`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val key = setupRoomKey(vendor = MobileKeyVendor.VING)

        coEvery {
            vingManager.synchronizeKeys(any())
        } returns Either.Success(listOf(key))
        coEvery { roomKeyDao.deleteKeysForVendor(any()) } just runs
        coEvery { roomKeyDao.insertKeys(any()) } just runs

        val keyManager = setupKeyManager()

        val result = keyManager.syncKey(MobileKeyVendor.VING, confirmationNumber)

        result isEqualTo MobileKeySyncResult.KeySynced(key)
    }

    @Test
    fun `when syncKey is called and vendor manager succeeds and the key doesnt match, return NoKeyFound`() = runTest {
        val confirmationNumber = "confirmationNumberNotMatching"
        val key = setupRoomKey(vendor = MobileKeyVendor.VING)

        coEvery { roomKeyDao.deleteKeysForVendor(any()) } just runs
        coEvery { roomKeyDao.insertKeys(any()) } just runs

        coEvery {
            vingManager.synchronizeKeys(withRemote = any())
        } returns Either.Success(listOf(key))

        val keyManager = setupKeyManager()

        val result = keyManager.syncKey(MobileKeyVendor.VING, confirmationNumber)

        result isEqualTo MobileKeySyncResult.NoKeyFound
    }

    @Test
    fun `when syncKey is called and vendor manager fails return KeySyncFailed`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val error = MobileKeysException(
                MobileKeysApiErrorCode.INTERNAL_ERROR
        ).toMobileKeyError()

        coEvery { roomKeyDao.deleteKeysForVendor(any()) } just runs
        coEvery { roomKeyDao.insertKeys(any()) } just runs

        coEvery {
            vingManager.synchronizeKeys(withRemote = any())
        } returns Either.Failure(error)

        val keyManager = setupKeyManager()
        val result = keyManager.syncKey(MobileKeyVendor.VING, confirmationNumber)

        result isEqualTo MobileKeySyncResult.KeySyncFailed(error)
    }

    @Test
    fun `when stopUnock is called vendor calls stopUnlock`() = runTest {
        val keyManager = setupKeyManager()
        keyManager.stopUnlock(MobileKeyVendor.VING, "")

        coVerify { vingManager.stopUnlock(any()) }
    }

    @Test
    fun `when unlock is called and key is found and unlocking succeeds return success`() = runTest {
        val lockInfo = LockInfo()
        coEvery { roomKeyDao.getKeyForConfirmationNumber(any()) } returns setupRoomKey(vendor = MobileKeyVendor.VING)
        coEvery { vingManager.unlock(any()) } returns Either.Success(lockInfo)

        val keyManager = setupKeyManager()
        val result = keyManager.unlock("confirmationNumber")

        result isEqualTo MobileKeyUnlockResult.Success(lockInfo)
    }

    @Test
    fun `when unlock is called and key is found and unlocking fails return a failure`() = runTest {
        val error = MobileKeysException(
                MobileKeysApiErrorCode.SERVER_UNREACHABLE
        ).toMobileKeyError()

        coEvery { roomKeyDao.getKeyForConfirmationNumber(any()) } returns setupRoomKey(vendor = MobileKeyVendor.VING)
        coEvery { vingManager.unlock(any()) } returns Either.Failure(error)

        val keyManager = setupKeyManager()
        val result = keyManager.unlock("confirmationNumber")

        result isEqualTo MobileKeyUnlockResult.UnlockFailed(error)
    }

    @Test
    fun `when unlock is called and key is found and unlocking times out return a timeout`() = runTest {
        val confirmationNumber = "confirmationNumber"

        coEvery { roomKeyDao.getKeyForConfirmationNumber(any()) } returns setupRoomKey(vendor = MobileKeyVendor.VING)
        coEvery { withTimeoutOrNull<MobileKeyUnlockResult>(timeMillis = any(), any()) } returns null
        coEvery { vingManager.stopUnlock(any()) } just runs

        val keyManager = setupKeyManager()

        val result = keyManager.unlock(confirmationNumber)

        coVerify { vingManager.stopUnlock(confirmationNumber) }

        result isEqualTo MobileKeyUnlockResult.Timeout
    }

    @Test
    fun `when unlock is called and the key is not found return a key not found error`() = runTest {
        val confirmationNumber = "confirmationNumber"

        coEvery { roomKeyDao.getKeyForConfirmationNumber(any()) } returns null

        val keyManager = setupKeyManager()
        val result = keyManager.unlock(confirmationNumber)

        result isEqualTo MobileKeyUnlockResult.KeyNotFound
    }

    @Test
    fun `when keyForConfirmationNumber is called and a key exists it returns the key`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val key = setupRoomKey(vendor = MobileKeyVendor.VING)

        coEvery { roomKeyDao.getKeyForConfirmationNumber(any()) } returns key

        val result = setupKeyManager().keyForConfirmationNumber(confirmationNumber)

        result isEqualTo key
    }

    @Test
    fun `when keyForConfirmationNumber is called and a key doesnt exist it returns null`() = runTest {
        val confirmationNumber = "confirmationNumber"
        coEvery { roomKeyDao.getKeyForConfirmationNumber(any()) } returns null

        val result = setupKeyManager().keyForConfirmationNumber(confirmationNumber)

        result.isNull()
    }

    @Test
    fun `when keyForConfirmationNumberFlow is called and a key exists it returns the key`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val key = setupRoomKey(vendor = MobileKeyVendor.VING)

        coEvery { roomKeyDao.getKeyForConfirmationNumberFlow(any()) } returns flowOf(key)

        val result = setupKeyManager()
                .keyForConfirmationNumberFlow(confirmationNumber)
                .first()

        result isEqualTo key
    }

    @Test
    fun `when keyForConfirmationNumberFlow is called and a key doesnt exist it returns null`() = runTest {
        val confirmationNumber = "confirmationNumber"
        coEvery { roomKeyDao.getKeyForConfirmationNumberFlow(any()) } returns flowOf(null)

        val result = setupKeyManager()
                .keyForConfirmationNumberFlow(confirmationNumber)
                .first()

        result.isNull()
    }

    @Test
    fun `when keysForVendor is called all keys for that vendor are returned`() = runTest {
        val vendor = MobileKeyVendor.VING
        val keys = listOf(
                setupRoomKey(vendor = MobileKeyVendor.VING)
        )

        coEvery { roomKeyDao.getKeysForVendor(any()) } returns keys

        val result = setupKeyManager()
                .keysForVendor(vendor)

        result isEqualTo keys
    }

    @Test
    fun `when keysForConfirmationNumbers is called return all the keys for the confirmation numbers`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val confirmationNumber2 = "confirmationNumber2"

        val confirmationNumbers = listOf(
                confirmationNumber,
                confirmationNumber2,
        )

        val keys = listOf(
                setupRoomKey(
                        confirmationNumber = confirmationNumber,
                        vendor = MobileKeyVendor.VING
                ),
                setupRoomKey(
                        confirmationNumber = confirmationNumber2,
                        vendor = MobileKeyVendor.VING
                ),
        )

        coEvery { roomKeyDao.getKeysForConfirmationNumbersFlow(any()) } returns flowOf(keys)

        val result = setupKeyManager()
                .keysForConfirmationNumbers(confirmationNumbers)
                .first()

        result isEqualTo keys
    }

    @Test
    fun `when vendorSDKVersion is called it returns the vendor sdk version`() = runTest {
        val onitySDKVersion = "onitySDKVersion"
        val vingSDKVersion = "vingSDKVersion"
        val saflokSDKVersion = "saflokSDKVersion"

        coEvery { onityManager.getSDKVersion() } returns onitySDKVersion
        coEvery { vingManager.getSDKVersion() } returns vingSDKVersion
        coEvery { saflokManager.getSDKVersion() } returns saflokSDKVersion

        val keyManager = setupKeyManager()

        val onityResult = keyManager.vendorSDKVersion(MobileKeyVendor.ONITY)
        val vingResult = keyManager.vendorSDKVersion(MobileKeyVendor.VING)
        val saflokResult = keyManager.vendorSDKVersion(MobileKeyVendor.SAFLOK)

        onityResult isEqualTo onitySDKVersion
        vingResult isEqualTo vingSDKVersion
        saflokResult isEqualTo saflokSDKVersion
    }

    @Test
    fun `when keyForConfirmationNumber throws SQLiteException it returns null and recovers database`() = runTest {
        mockkObject(MobileKeyDatabase)
        every { MobileKeyDatabase.recoverFromCorruption(any(), any()) } just runs
        every { roomKeyDao.getKeyForConfirmationNumber(any()) } throws SQLiteException("corrupt")

        val result = setupKeyManager().keyForConfirmationNumber("confirmationNumber")

        result.isNull()
        verify { MobileKeyDatabase.recoverFromCorruption(context, any()) }
    }

    @Test
    fun `when keyForConfirmationNumberFlow throws SQLiteException it emits null and recovers database`() = runTest {
        mockkObject(MobileKeyDatabase)
        every { MobileKeyDatabase.recoverFromCorruption(any(), any()) } just runs
        every {
            roomKeyDao.getKeyForConfirmationNumberFlow(any())
        } returns flow { throw SQLiteException("corrupt") }

        val result = setupKeyManager()
            .keyForConfirmationNumberFlow("confirmationNumber")
            .first()

        result.isNull()
        verify { MobileKeyDatabase.recoverFromCorruption(context, any()) }
    }

    @Test
    fun `when keysForConfirmationNumbers throws SQLiteException it emits empty list and recovers database`() = runTest {
        mockkObject(MobileKeyDatabase)
        every { MobileKeyDatabase.recoverFromCorruption(any(), any()) } just runs
        every {
            roomKeyDao.getKeysForConfirmationNumbersFlow(any())
        } returns flow { throw SQLiteException("corrupt") }

        val result = setupKeyManager()
            .keysForConfirmationNumbers(listOf("confirmationNumber"))
            .first()

        result.isEmpty()
        verify { MobileKeyDatabase.recoverFromCorruption(context, any()) }
    }

    private class MockDelegate<T : VendorManager>(
        private val value: T
    ) : VendorDelegate<T>() {
        override fun initVendorManager(): T = value

    }
}
