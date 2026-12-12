package com.marriott.lockframework.v2

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.marriott.lockframework.v2.dao.RoomKeyDao
import com.marriott.lockframework.v2.delegate.VendorDelegate
import com.marriott.lockframework.v2.model.MobileKeyRegistrationResult
import com.marriott.lockframework.v2.model.MobileKeySyncResult
import com.marriott.lockframework.v2.model.MobileKeyUnlockResult
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.lockframework.v2.persistence.MobileKeyDatabase
import com.marriott.lockframework.v2.vendor_manager.OnityAutoSyncBroadcastReceiver
import com.marriott.lockframework.v2.vendor_manager.OnityManager
import com.marriott.lockframework.v2.vendor_manager.SaflokManager
import com.marriott.lockframework.v2.vendor_manager.VendorManager
import com.marriott.lockframework.v2.vendor_manager.VingManager
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The primary class for interacting with the Mobile Key - Lock Framework.
 * KeyManager handles key requests and sends them to the appropriate vendors for processing.
 *
 * @param context - context from the main app
 * @param applicationScope - application coroutine scope from the main app
 * @param roomKeyDao - the RoomKeyDao used to download your key to your device
 * @param onityDelegate - a VendorDelegate that returns an OnityManager
 * @param vingDelegate - a VendorDelegate that returns a VingManager
 * @param saflokDelegate - a VendorDelegate that returns a SaflokManager
 */
class KeyManager(
        val context: Context,
        private val applicationScope: CoroutineScope,
        roomKeyDao: RoomKeyDao? = null,
        onityDelegate: VendorDelegate<OnityManager>,
        vingDelegate: VendorDelegate<VingManager>,
        saflokDelegate: VendorDelegate<SaflokManager>,
) {
    private val roomKeyDaoProvider: () -> RoomKeyDao = roomKeyDao?.let { dao -> { dao } }
        ?: MobileKeyDatabase.getDatabase(context)::roomKeyDao
    private val tag = "MK_KEY_MANAGER"

    private val onityManager by onityDelegate
    private val vingManager by vingDelegate
    private val saflokManager by saflokDelegate

    private val vingMutex = Mutex()
    private val onityMutex = Mutex()
    private val saflokMutex = Mutex()

    private val autoSyncBroadcastReceiver = OnityAutoSyncBroadcastReceiver {
        applicationScope.launch {
            onAutoSyncCompleted(MobileKeyVendor.ONITY)
        }
    }

    companion object {
        //Unlock Timeout - 10 Seconds
        private const val UNLOCK_TIMEOUT: Long = 10000

        //Unlock Timeout - 15 Seconds
        private const val REGISTRATION_TIMEOUT: Long = 15000
    }

    init {
        setupAutoSyncReceiver()
    }

    /**
     * Registers local broadcast receiver to be notified when vendor SDK performs an auto key sync.
     *
     * Currently, this is only supported for Onity.
     */
    private fun setupAutoSyncReceiver() {
        applicationScope.launch(Dispatchers.Main.immediate) {
            ProcessLifecycleOwner.get().lifecycle.addObserver(object : LifecycleEventObserver {
                override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                    when (event) {
                        Lifecycle.Event.ON_START -> {
                            applicationScope.launch(Dispatchers.IO) {
                                LocalBroadcastManager
                                    .getInstance(context)
                                    .registerReceiver(
                                        autoSyncBroadcastReceiver,
                                        autoSyncBroadcastReceiver.intentFilter,
                                    )
                            }
                        }

                        Lifecycle.Event.ON_STOP -> {
                            applicationScope.launch(Dispatchers.IO) {
                                LocalBroadcastManager
                                    .getInstance(context)
                                    .unregisterReceiver(autoSyncBroadcastReceiver)
                            }
                        }

                        else -> {
                            //Not needed
                        }
                    }
                }
            })
        }
    }

    /**
     * Callback when auto key sync has been completed successful.
     *
     * This will retrieve the downloaded keys from the vendor SDK and store them in Room DB.
     * Currently, this is only supported for Onity.
     */
    private suspend fun onAutoSyncCompleted(vendor: MobileKeyVendor) = withContext(Dispatchers.IO) {
        when (val either = coLockVendor(vendor).synchronizeKeys(withRemote = false)) {
            is Either.Success -> {
                val keys = either.value

                TLogger.d(tag, "Deleting existing keys after Auto Sync with ${vendor.vendorName}")
                runRoomWriteOperation {
                    deleteKeysForVendor(vendor)
                    insertKeys(keys)
                }
                TLogger.d(tag, "Storing new keys after Auto Sync with ${vendor.vendorName}")
            }

            is Either.Failure -> {
                TLogger.d(tag, "Failed to Auto Sync key with ${vendor.vendorName}: ${either.reason}")
            }
        }
    }

    /**
     * If the device has been registered with the vendor
     *
     * @param vendor - the target vendor See [MobileKeyVendor]
     */
    suspend fun isRegistered(vendor: MobileKeyVendor): Boolean = coLockVendor(vendor).isEndpointSetup()

    /**
     * Register the device with the vendor
     *
     * @param vendor - the target vendor See [MobileKeyVendor]
     * @param deviceId - a unique identifier for the device
     * @param mpgToken - the registration token provided by MPG
     */
    suspend fun registerDevice(
            vendor: MobileKeyVendor,
            deviceId: String,
            mpgToken: String,
    ): MobileKeyRegistrationResult = withContext(Dispatchers.IO) {
        val vendorManager = coLockVendor(vendor)

        TLogger.d(tag, "Registering Device with Vendor: ${vendor.vendorName}")

        return@withContext when (
            val either = withTimeoutOrNull(REGISTRATION_TIMEOUT) {
                vendorManager.registerDevice(deviceId, mpgToken)
            }
        ) {
            is Either.Success -> {
                TLogger.d(tag, "Registration Successful")
                MobileKeyRegistrationResult.Success
            }

            is Either.Failure -> {
                TLogger.d(tag, "Registration Failed ${either.reason}")
                MobileKeyRegistrationResult.RegistrationFailed(
                        error = either.reason,
                        token = mpgToken,
                )
            }

            else -> {
                TLogger.d(tag, "Registration Failed - Timeout")
                MobileKeyRegistrationResult.RegistrationTimeout
            }
        }
    }

    /**
     * Synchronize and download keys and store into Room DB
     *
     * @param vendor - the target vendor. See [MobileKeyVendor]
     * @param confirmationNumber - the trip id the key was associated to via MPG
     */
    suspend fun syncKey(vendor: MobileKeyVendor, confirmationNumber: String): MobileKeySyncResult = withContext(
            Dispatchers.IO
    ) {
        return@withContext when (val either = coLockVendor(vendor).synchronizeKeys(withRemote = true)) {
            is Either.Success -> {
                val keys = either.value

                TLogger.d(tag, "Keys downloaded, deleting existing keys for vendor.")
                runRoomWriteOperation {
                    deleteKeysForVendor(vendor)
                    insertKeys(keys)
                }
                TLogger.d(tag, "Storing new keys")

                val matchingKey = keys.firstOrNull { it.confirmationNumber.equals(confirmationNumber, true) }
                if (matchingKey == null) {
                    TLogger.d(tag, "No valid key after sync for $confirmationNumber")
                    MobileKeySyncResult.NoKeyFound
                } else {
                    MobileKeySyncResult.KeySynced(matchingKey)
                }
            }

            is Either.Failure -> {
                TLogger.d(tag, "Failed to Sync Key ${either.reason}")
                MobileKeySyncResult.KeySyncFailed(either.reason)
            }
        }
    }

    /**
     * Stop unlock if there is an active unlock request
     *
     * @param vendor - the target vendor. See [MobileKeyVendor]
     * @param confirmationNumber - the active confirmation number associated with the door
     */
    suspend fun stopUnlock(vendor: MobileKeyVendor, confirmationNumber: String) {
        coLockVendor(vendor).stopUnlock(confirmationNumber)
    }

    /**
     * Request an unlock on the room assigned to the confirmation number
     *
     * @param confirmationNumber - the trip id associated with the room
     */
    suspend fun unlock(confirmationNumber: String): MobileKeyUnlockResult = withContext(Dispatchers.IO) {
        return@withContext runRoomReadOperation(default = null) {
            getKeyForConfirmationNumber(confirmationNumber)
        }?.let { key ->
            val result = withTimeoutOrNull(UNLOCK_TIMEOUT) {
                when (val either = coLockVendor(key.vendor).unlock(key)) {
                    is Either.Success -> {
                        MobileKeyUnlockResult.Success(either.value)
                    }

                    is Either.Failure -> {
                        MobileKeyUnlockResult.UnlockFailed(either.reason)
                    }
                }
            }

            if (result == null) {
                coLockVendor(key.vendor).stopUnlock(confirmationNumber)
                MobileKeyUnlockResult.Timeout
            } else {
                result
            }
        } ?: MobileKeyUnlockResult.KeyNotFound
    }

    /**
     * Get the downloaded key for the confirmation number.
     *
     * @param confirmationNumber - the trip id associated with the key
     * @return the downloaded [RoomKey] associated with the confirmation number
     */
    suspend fun keyForConfirmationNumber(confirmationNumber: String): RoomKey? = withContext(Dispatchers.IO) {
        runRoomReadOperation(default = null) {
            getKeyForConfirmationNumber(confirmationNumber)
        }
    }

    /**
     * The key for the confirmation numbers
     *
     * @param confirmationNumber - the confirmation number associated with the key to observe
     * @return a flow of [RoomKey]
     */
    fun keyForConfirmationNumberFlow(
            confirmationNumber: String
    ): Flow<RoomKey?> = roomKeyDaoProvider()
        .getKeyForConfirmationNumberFlow(confirmationNumber)
        .catchDatabaseCorruption(default = null)

    /**
     * Get the all the downloaded keys for the vendor
     *
     * @param vendor - the target vendor
     * @return the list of downloaded [RoomKey] for the vendor
     */
    suspend fun keysForVendor(vendor: MobileKeyVendor): List<RoomKey> = withContext(Dispatchers.IO) {
        runRoomReadOperation(default = emptyList()) {
            getKeysForVendor(vendor)
        }
    }

    /**
     * The downloaded keys for the list of confirmation numbers
     *
     * @param confirmationNumbers - list of confirmation numbers associated with downloaded keys
     * @return a flow of list of [RoomKey]
     */
    fun keysForConfirmationNumbers(
            confirmationNumbers: List<String>
    ): Flow<List<RoomKey>> = roomKeyDaoProvider()
        .getKeysForConfirmationNumbersFlow(confirmationNumbers)
        .catchDatabaseCorruption(default = emptyList())

    /**
     * The SDK version for the vendor
     *
     * @param vendor - target vendor See [MobileKeyVendor]
     */
    suspend fun vendorSDKVersion(vendor: MobileKeyVendor): String = coLockVendor(vendor).getSDKVersion()

    /**
     * Returns the vendor. The vendor SDKs are lazily initialized and some
     * SDKs require main thread.
     *
     * @param vendor - target vendor
     */
    private suspend fun coLockVendor(vendor: MobileKeyVendor): VendorManager {
        val dispatcher = when (vendor) {
            MobileKeyVendor.ONITY -> Dispatchers.IO
            MobileKeyVendor.VING -> Dispatchers.Main
            MobileKeyVendor.SAFLOK -> Dispatchers.IO
        }

        val mutex = vendorMutex(vendor)

        return withContext(dispatcher) {
            val vendorManager = lockVendor(vendor)

            mutex.withLock {
                if (vendorManager.didStartup.value == null) {
                    vendorManager.handleApplicationStartup()
                }
            }

            vendorManager
        }
    }

    /**
     * Get vendor manager based on the [MobileKeyVendor]
     *
     * @param vendor - the vendor to retrieve
     */
    private fun lockVendor(vendor: MobileKeyVendor): VendorManager =
            when (vendor) {
                MobileKeyVendor.ONITY -> onityManager
                MobileKeyVendor.VING -> vingManager
                MobileKeyVendor.SAFLOK -> saflokManager
            }

    /**
     * Get mutex lock based on the [MobileKeyVendor]
     *
     * @param vendor - the vendor to retrieve
     */
    private fun vendorMutex(vendor: MobileKeyVendor): Mutex =
            when (vendor) {
                MobileKeyVendor.ONITY -> onityMutex
                MobileKeyVendor.VING -> vingMutex
                MobileKeyVendor.SAFLOK -> saflokMutex
            }

    private inline fun <T> runRoomReadOperation(default: T, block: RoomKeyDao.() -> T) =
        try {
            roomKeyDaoProvider().block()
        } catch (e: SQLiteException) {
            handleDatabaseCorruption(e)
            default
        }

    private inline fun runRoomWriteOperation(block: RoomKeyDao.() -> Unit) {
        try {
            roomKeyDaoProvider().block()
        } catch (e: SQLiteException) {
            handleDatabaseCorruption(e)
        }
    }

    private fun handleDatabaseCorruption(throwable: Throwable) {
        MobileKeyDatabase.recoverFromCorruption(context, throwable)
    }

    private fun <T> Flow<T>.catchDatabaseCorruption(default: T): Flow<T> = catch { throwable ->
        if (throwable is SQLiteException) {
            handleDatabaseCorruption(throwable)
            emit(default)
        } else {
            throw throwable
        }
    }
}
