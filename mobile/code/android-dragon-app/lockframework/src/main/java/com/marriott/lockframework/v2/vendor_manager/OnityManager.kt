package com.marriott.lockframework.v2.vendor_manager

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.marriott.lockframework.v2.extension.mapToEither
import com.marriott.lockframework.v2.extension.toLockInfo
import com.marriott.lockframework.v2.extension.toMobileKeyError
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.lockframework.v2.util.resumeSafe
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.utc.fs.trframework.DKOperationAuthentication
import com.utc.fs.trframework.DKPrimaryOpenRequest
import com.utc.fs.trframework.TRDevice
import com.utc.fs.trframework.TRDiscoveryRequest
import com.utc.fs.trframework.TRError
import com.utc.fs.trframework.TRFramework
import com.utc.fs.trframework.TRSyncRequest
import com.utc.fs.trframework.TRSyncType
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.TimeZone
import java.util.concurrent.Executors

private enum class TrDeviceData(val key: String) {
    CONFIRMATION_NUMBER("ConfirmationNumber"),
    KEY_GENERATION_DATE("KeyGenerationDate"),
    KEY_EXPIRATION_DATE("KeyExpirationDate")
}

class OnityManager(
    val context: Context,
    private val onityURL: String
) : VendorManager() {

    override val tag = super.tag.plus("Onity")
    override val issueDateFormat = "yyyy-MM-dd'T'HH:mm:ss'Z'"
    override val issueDateTimeZone: TimeZone = TimeZone.getTimeZone("GMT")

    private var trFramework: TRFramework?

    /**
     * Onity SDK only allows single operations while registering, unlocking, and syncing with server.
     * To prevent errors being thrown by SDK, constrain these actions to a single thread.
     */
    private val singleThreadDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()

    companion object {
        private const val ONITY_PASSCODE = "1234"
        private const val PERMISSION_ID_KEY = "PermissionId"
    }

    init {
        trFramework = TRFramework.sharedInstance() ?: initializeFramework()
    }

    private fun initializeFramework(): TRFramework? {
        if (TRFramework.initFramework(context, ONITY_PASSCODE) == null) {
            TLogger.d(tag, "Framework Initialized")
        } else {
            TLogger.d(tag, "INITIALIZATION FAILED - Resetting Shared Framework")
            if (TRFramework.resetSharedFramework(context) == null) {
                TLogger.d(tag, "Attempting to Reinitialize")
                if (TRFramework.initFramework(context, ONITY_PASSCODE) == null) {
                    TLogger.d(tag, "Framework Reinitialization Successful")
                } else {
                    TLogger.d(tag, "REINITIALIZATION FAILED")
                }
            }
        }

        return TRFramework.sharedInstance()
    }

    override suspend fun isEndpointSetup(): Boolean = (
        trFramework != null &&
            !trFramework?.localDeviceSerialNumber.isNullOrEmpty()
    )

    override suspend fun registerDevice(deviceId: String, token: String): Either<Unit, MobileKeyError> = withContext(
        singleThreadDispatcher
    ) {
        var authCodeEither = setAuthorizationCode(token)
        if (authCodeEither is Either.Failure &&
                (
                    authCodeEither.reason.mobileKeyException == MobileKeyException.DEVICE_ALREADY_REGISTERED ||
                        authCodeEither.reason.mobileKeyException == MobileKeyException.DEVICE_REGISTRATION_REVOKED
                )
        ) {
            //If device was previously registered, Onity deauthorizes this device on the backend. Reregisteration required
            TLogger.d(tag, "Registration Attempted when Device Already Registered - Unregistering")
            unregisterDevice()
            TLogger.d(tag, "Attempting Reregistration")
            authCodeEither = setAuthorizationCode(token)
        }
        authCodeEither
    }

    override suspend fun unregisterDevice(): Either<Unit, MobileKeyError> = withContext(singleThreadDispatcher) {
        return@withContext suspendCancellableCoroutine { continuation ->
            trFramework?.removeAuthorizations { trError ->
                continuation.resumeSafe(trError.mapToEither())
            }
        }
    }

    override suspend fun synchronizeKeys(withRemote: Boolean): Either<List<RoomKey>, MobileKeyError> = withContext(
        singleThreadDispatcher
    ) {
        if (withRemote) {
            val syncEither = syncWithServer()
            if (syncEither is Either.Failure) {
                TLogger.d(tag, "Sync with Onity Server Failed: ${syncEither.reason}")
                if (syncEither.reason.mobileKeyException == MobileKeyException.DEVICE_REGISTRATION_REVOKED) {
                    unregisterDevice()
                    TLogger.d(tag, "Device Registration Revoked: Unregistering Device")
                }
                return@withContext syncEither
            }
        }

        return@withContext when (val devicesEither = authorizedDevices()) {
            is Either.Failure -> {
                devicesEither
            }
            is Either.Success -> {
                //Multiple Keys for a confirmation is merged into a single key with roomNumber
                val keys = devicesEither.value
                        .mapNotNull { createKey(it) } //Convert to RoomKey
                        .groupBy { it.confirmationNumber } //Group all keys for each confirmation
                        .mapNotNull { keysForConfirm ->
                            //Map to single key
                            val confirmKeys = keysForConfirm.value
                            val rooms = confirmKeys.map { it.roomNumber }
                                    .sorted()
                            confirmKeys.maxByOrNull { it.dateIssued.time }
                                    ?.copy(
                                            roomNumber = rooms.joinToString()
                                    )
                        }
                TLogger.d(tag, "Key Sync Successful - Created ${keys.size} keys")
                Either.Success(keys)
            }
        }
    }

    private suspend fun syncWithServer(): Either<Unit, MobileKeyError> {
        return suspendCancellableCoroutine { continuation ->
            val request = TRSyncRequest.requestWithSyncType(TRSyncType.TRSyncTypeFull)
            request.setSyncCompletedCallback { trError ->
                TLogger.d(tag, "Sync Complete")
                continuation.resumeSafe(trError.mapToEither())
            }

            TLogger.d(tag, "Key Sync Started")
            trFramework?.requestSyncWithServer(request)
        }
    }

    private suspend fun authorizedDevices(): Either<List<TRDevice>, MobileKeyError> {
        return suspendCancellableCoroutine { continuation ->
            trFramework?.listAuthorizedDevices { list, trError ->
                if (trError != null) {
                    TLogger.d(tag, "Could not get authorized devices: ${trError.errorMessage}")
                    continuation.resumeSafe(Either.Failure(trError.toMobileKeyError()))
                } else {
                    continuation.resumeSafe(
                            Either.Success(list?.toList() ?: emptyList())
                    )
                }
            }
        }
    }

    private fun createKey(trDevice: TRDevice): RoomKey? {
        val dateIssued = trDevice.metaData?.get(TrDeviceData.KEY_GENERATION_DATE.key)?.let {
            try {
                dateFormatter.parse(it)
            } catch (error: Exception) {
                TLogger.d(tag, "Could not parse TR Device - Key Generation Date")
                null
            }
        }

        val expirationDate = trDevice.metaData?.get(TrDeviceData.KEY_EXPIRATION_DATE.key)?.let {
            try {
                dateFormatter.parse(it)
            } catch (error: Exception) {
                TLogger.d(tag, "Could not parse TR Device - Key Expiration Date")
                null
            }
        }

        return if (dateIssued != null && expirationDate != null) {
            RoomKey(
                confirmationNumber = trDevice.metaData[TrDeviceData.CONFIRMATION_NUMBER.key].orEmpty(),
                    roomNumber = trDevice.deviceName,
                    vendor = MobileKeyVendor.ONITY,
                    dateIssued = dateIssued,
                    expirationDate = expirationDate,
                    extras = mapOf(PERMISSION_ID_KEY to trDevice.permissionId.toString())
            )
        } else {
            null
        }
    }

    override suspend fun unlock(key: RoomKey): Either<LockInfo, MobileKeyError?> = withContext(singleThreadDispatcher) {
        val permissionId = key.extras[PERMISSION_ID_KEY].orEmpty()

        if (trFramework?.activeDiscovery != null) {
            trFramework?.stopDiscovery()
        }
        return@withContext when (val discoveryEither = startDiscovery(permissionId)) {
            is Either.Failure -> {
                TLogger.d(tag, "Lock Discovery Failed: ${discoveryEither.reason}")
                Either.Failure(discoveryEither.reason?.toMobileKeyError())
            }

            is Either.Success -> {
                requestUnlock(discoveryEither.value)
            }
        }
    }

    override suspend fun stopUnlock(confirmationNumber: String) {
        /*
        Only stopping discovery. If unlock request has already been issued to TRFramework,
        the unlock will still occur. Avoiding canceling the request
        via trFramework?.cancelRequest as it could render the TRDevice
        unusable for up to 10 seconds.
         */
        if (trFramework?.activeDiscovery != null) {
            trFramework?.stopDiscovery()
        }
    }

    override fun getSDKVersion(): String = TRFramework.VERSION_STRING

    private suspend fun setAuthorizationCode(token: String): Either<Unit, MobileKeyError> {
        return suspendCancellableCoroutine { continuation ->
            trFramework?.setAuthorizationCode(token, onityURL, ONITY_PASSCODE) { trError ->
                continuation.resumeSafe(trError.mapToEither())
            }
        }
    }

    private suspend fun requestUnlock(trDevice: TRDevice): Either<LockInfo, MobileKeyError?> {
        return suspendCancellableCoroutine { continuation ->
            val activeDevice = trFramework?.activeDevices?.firstOrNull { it.serialNumber == trDevice.serialNumber }
            if (activeDevice != null) {
                TLogger.d(tag, "Unlock Request Already Active for: ${trDevice.deviceName}")
                continuation.cancel()
            } else {
                TLogger.d(tag, "Requesting Unlock for ${trDevice.deviceName}")

                trFramework?.primaryOpen(primaryOpenRequest(trDevice)) { dkPrimaryOpenResponse ->
                    val device = dkPrimaryOpenResponse.device
                    val error = dkPrimaryOpenResponse.error
                    val either = if (error != null) {
                        TLogger.d(tag, "Unlock Request Failed: ${error.errorMessage}")
                        Either.Failure(error.toMobileKeyError())
                    } else {
                        TLogger.d(tag, "Unlock Successful for ${device.deviceName}")
                        Either.Success(device.toLockInfo())
                    }
                    continuation.resumeSafe(either)
                }
            }
        }
    }

    private suspend fun startDiscovery(permissionId: String): Either<TRDevice, TRError?> {
        return suspendCancellableCoroutine { continuation ->
            val request = discoveryRequest()

            request.delegate = object : TRDiscoveryRequest.TRDiscoveryDelegate {
                override fun discoveryStarted() {
                    TLogger.d(tag, "Discovery Started")
                }

                override fun discoveryEnded() {
                    TLogger.d(tag, "Discovery Ended")
                }

                override fun nearbyDevicesChanged(devices: ArrayList<TRDevice>) {
                    devices.filter { device ->
                        // Devices tied to the same reservation can share a permission ID
                        device.permissionId == permissionId.toLong()
                    }.maxByOrNull {
                        // Use the device with highest RSSI measurement
                        it.lastRssiValue.getOrDefault()
                    }?.run {
                        trFramework?.stopDiscovery()
                        TLogger.d(tag, "Matching Lock Found")
                        continuation.resumeSafe(Either.Success(this))
                    }
                }

                override fun discoveryError(halted: Boolean, error: TRError) {
                    TLogger.d(tag, "Encountered Discovery Error - ${error.errorMessage}")
                    if (halted) {
                        TLogger.d(tag, "Discovery Halted - ${error.errorMessage}")
                        continuation.resumeSafe(Either.Failure(error))
                    }
                }
            }

            TLogger.d(tag, "Starting Discovery with Permission ID: $permissionId")
            trFramework?.startDiscovery(request)
        }
    }

    private fun discoveryRequest(): TRDiscoveryRequest =
            TRDiscoveryRequest.discoveryRequest().apply {
                rssiFilterLevel = -65
                discoveryUpdateFrequency = 0.5f
            }

    private fun primaryOpenRequest(trDevice: TRDevice): DKPrimaryOpenRequest =
            DKPrimaryOpenRequest(
                    trDevice,
                    DKOperationAuthentication.userPin(ONITY_PASSCODE),
                    true
            )
}

/**
 * Broadcast receiver to be notified when Onity SDK performs an auto sync. This allows the app to
 * proactively stay in sync with remote server rather than relying only on manual key sync logic.
 *
 * The SDK can trigger an auto sync after the following events:
 *  (1) SDK is initialized (if authorized)
 *  (2) Authorization code is set
 *  (3) App comes into foreground
 *  (4) Scan is started
 *  (5) No devices found within [TRFramework.getNoDeviceOnScanSyncDelay] seconds of starting discovery
 *
 * @property callback called after successful auto sync attempt is made.
 */
internal class OnityAutoSyncBroadcastReceiver(
        private val callback: () -> Unit
) : BroadcastReceiver() {

    val tag = OnityAutoSyncBroadcastReceiver::class.simpleName

    val intentFilter: IntentFilter
        get() = IntentFilter(TRFramework.AUTO_SYNC_NOTIFICATION)

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == TRFramework.AUTO_SYNC_NOTIFICATION) {
            val error = intent.getStringExtra(TRFramework.AUTO_SYNC_EXTRA_ERROR)
            val triggeredFrom = intent.getStringExtra(TRFramework.AUTO_SYNC_EXTRA_TRIGGERED_FROM)
            TLogger.d(tag, "On auto sync completion from $triggeredFrom, error: $error")
            if (error == null) {
                try {
                    callback()
                } catch (e: Exception) {
                    TLogger.d(tag, "error: $e")
                }
            }
        }
    }
}
