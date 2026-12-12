package com.marriott.lockframework.v2.vendor_manager

import android.content.Context
import com.assaabloy.mobilekeys.api.ApiConfiguration
import com.assaabloy.mobilekeys.api.EndpointSetupConfiguration
import com.assaabloy.mobilekeys.api.MobileKey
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
import com.assaabloy.mobilekeys.api.ble.ReaderScanningParams
import com.assaabloy.mobilekeys.api.ble.ScanConfiguration
import com.assaabloy.mobilekeys.api.ble.ScanMode
import com.assaabloy.mobilekeys.api.ble.TapOpeningTrigger
import com.assaabloy.mobilekeys.api.util.DeviceStatus
import com.marriott.lockframework.v2.extension.confirmationNumber
import com.marriott.lockframework.v2.extension.roomNumber
import com.marriott.lockframework.v2.extension.toMobileKeyError
import com.marriott.lockframework.v2.extension.toMobileKeyException
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.lockframework.v2.util.PayloadByteParser
import com.marriott.lockframework.v2.util.VingPayloadDataType
import com.marriott.lockframework.v2.util.VingPayloadHelper.ByteArrayHelper
import com.marriott.lockframework.v2.util.VingProximityTrigger
import com.marriott.lockframework.v2.util.resumeSafe
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.causeMessage
import com.marriott.mrt.core.logging.TLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.TimeZone
import java.util.concurrent.Executors

class VingManager(val context: Context) : VendorManager() {

    override val tag = super.tag.plus("Ving")
    override val issueDateFormat = "yyyy-MM-dd'T'HH:mm:ss"
    override val issueDateTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

    /**
     * The underlying SEOS Mobile Keys Api powering this vendor can only process single request at
     * a time. Using a single thread dispatcher instead of the Main thread where possible to
     * prevent a MobileKeysException "API_IS_BUSY" error from being thrown while not adding more
     * burden to the UI main thread.
     */
    private val singleThreadDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val vingMobileKeyApi: MobileKeysApi = MobileKeysApi.getInstance()

    companion object {
        //Scan Config
        private const val AAMK_LOCK_SERVICE_CODE_TEST = 1
        private const val AAMK_LOCK_SERVICE_CODE_STARWOOD_PROD = 5
        private const val AAMK_LOCK_SERVICE_CODE_MARRIOTT_PROD = 11

        //App Config
        private const val AAMK_APP_ID = "AAH-MAR"
        private const val AAMK_APP_ID_DESCRIPTION = "ASSA ABLOY Mobile Key Implementation"
    }

    init {
        //Start up Assa Abloy Seos Mobile SDK
        vingMobileKeyApi.initialize(context, apiConfiguration(), scanConfiguration())
        TLogger.d(tag, "Initialized: ${vingMobileKeyApi.isInitialized}")
    }

    override suspend fun handleApplicationStartup(): Either<Unit, MobileKeyError> = withContext(
        singleThreadDispatcher
    ) {
        var result = vingManagerStartup()
        if (result is Either.Failure &&
                result.reason.vendorCode == MobileKeysApiErrorCode.VAULT_CORRUPT.ordinal
        ) {
            unregisterDevice()
            result = vingManagerStartup()
        }

        startup.value = result.isSuccess

        return@withContext result
    }

    private suspend fun vingManagerStartup(): Either<Unit, MobileKeyError> {
        return suspendCancellableCoroutine { continuation ->
            vingMobileKeyApi.safeMobileKeys { e ->
                TLogger.d(tag, "vingManagerStartup vingMobileKeyApi.mobileKeys failed: ${e.causeMessage}")
                continuation.resumeSafe(Either.Failure(MobileKeyError(MobileKeyException.SDK_STARTUP_FAILED)))
            }?.applicationStartup(object : MobileKeysCallback {
                override fun handleMobileKeysTransactionCompleted() {
                    TLogger.d(tag, "Mobile Keys API Initialized")
                    continuation.resumeSafe(Either.Success(Unit))
                }

                override fun handleMobileKeysTransactionFailed(e: MobileKeysException?) {
                    TLogger.d(tag, "Mobile Keys Initialization Failed ${e?.causeMessage}")
                    continuation.resumeSafe(Either.Failure(e.toMobileKeyError()))
                }
            })
        }
    }

    override suspend fun isEndpointSetup(): Boolean =
            withContext(singleThreadDispatcher) {
                vingMobileKeyApi.safeMobileKeys { e ->
                    TLogger.d(tag, "Endpoint not setup: ${e.causeMessage}")
                }?.isEndpointSetupComplete ?: false
            }

    override fun getSDKVersion(): String =
            vingMobileKeyApi.safeMobileKeys { e ->
                TLogger.d(tag, "Could not get SDK Version: ${e.causeMessage}")
            }?.endpointInfo?.mobileKeysAPIVersion ?: ""

    override suspend fun registerDevice(deviceId: String, token: String): Either<Unit, MobileKeyError> = withContext(
        singleThreadDispatcher
    ) {
        val either = setupEndpoint(token)

        // Failures due to INVALID_INVITATION_CODE or DEVICE_SETUP_FAILED can only be remediated by
        // unregistering the device. This will allow future registration attempts to work successfully.
        if (either is Either.Failure &&
            (
                either.reason.vendorCode == MobileKeysApiErrorCode.INVALID_INVITATION_CODE.ordinal ||
                either.reason.vendorCode == MobileKeysApiErrorCode.DEVICE_SETUP_FAILED.ordinal
            )
        ) {
            TLogger.d(tag, "Invalid Registration Code - Unregistering Device")
            unregisterDevice()
        }

        return@withContext either
    }

    override suspend fun unregisterDevice(): Either<Unit, MobileKeyError> = withContext(singleThreadDispatcher) {
        return@withContext suspendCancellableCoroutine { continuation ->
            vingMobileKeyApi.safeMobileKeys { e ->
                TLogger.d(tag, "unregisterDevice vingMobileKeyApi.mobileKeys failed: ${e.causeMessage}")
                continuation.resumeSafe(Either.Failure(MobileKeyError(MobileKeyException.DEREGISTRATION_FAILED)))
            }?.unregisterEndpoint(object : MobileKeysCallback {
                override fun handleMobileKeysTransactionCompleted() {
                    TLogger.d(tag, "Device Unregistered")
                    continuation.resumeSafe(Either.Success(Unit))
                }

                override fun handleMobileKeysTransactionFailed(e: MobileKeysException?) {
                    TLogger.d(tag, "Device Failed to Unregister: ${e?.causeMessage}")
                    continuation.resumeSafe(Either.Failure(e.toMobileKeyError()))
                }
            })
        }
    }

    override suspend fun synchronizeKeys(withRemote: Boolean): Either<List<RoomKey>, MobileKeyError> =
            withContext(singleThreadDispatcher) {
                syncWithServer() as? Either.Failure
                        ?: runCatching {
                            val keys = vingMobileKeyApi.mobileKeys
                                    .listMobileKeys()
                                    .mapNotNull { key ->
                                        createKey(key)
                                    }
                            Either.Success(keys)
                        }.getOrElse { e ->
                            Either.Failure(e.toMobileKeyError(defaultException = MobileKeyException.KEY_SYNC_FAILED))
                        }
            }

    override suspend fun unlock(key: RoomKey): Either<LockInfo, MobileKeyError?> = withContext(Dispatchers.Main) {
        return@withContext suspendCancellableCoroutine { continuation ->
            val unlockCallback = ReaderConnectionCallback(context)
            unlockCallback.registerReceiver(object : ReaderConnectionListener {
                override fun onReaderConnectionOpened(p0: Reader?, p1: OpeningType?) {
                    TLogger.d(tag, "Reader Connection: Opened")
                }

                override fun onReaderConnectionClosed(reader: Reader?, openingResult: OpeningResult?) {
                    unlockCallback.unregisterReceiver()
                    vingMobileKeyApi.readerConnectionController.stopScanning()
                    TLogger.d(tag, "Reader Connection: Status: ${openingResult?.openingStatus}")

                    val payload = openingResult?.statusPayload
                    if (payload != null && ByteArrayHelper.containsData(payload)) {
                        val lockInfo = getLockInfo(reader, openingResult.statusPayload)
                        val result = if (ByteArrayHelper.didUnlock(payload)) {
                            Either.Success(lockInfo)
                        } else {
                            val reason = ByteArrayHelper.DidNotUnlockReason(payload).toMobileKeyException()
                            Either.Failure(MobileKeyError(reason, lockInfo))
                        }
                        continuation.resumeSafe(result)
                    } else {
                        TLogger.d(tag, "Open Status: Failed")
                        continuation.resumeSafe(
                            Either.Failure(MobileKeyError(MobileKeyException.UNLOCK_FAILED_NO_FEEDBACK))
                        )
                    }
                }

                override fun onReaderConnectionFailed(p0: Reader?, p1: OpeningType?, p2: OpeningStatus?) {
                    TLogger.d(tag, "Reader Connection: Failed")
                    unlockCallback.unregisterReceiver()
                    vingMobileKeyApi.readerConnectionController.stopScanning()
                    continuation.resumeSafe(
                        Either.Failure(MobileKeyError(MobileKeyException.UNLOCK_FAILED_NO_CONNECTION))
                    )
                }
            })

            val status = DeviceStatus(context)
            TLogger.d(
                tag,
                "BT Enabled: ${status.bluetoothEnabled(
                    context
                )} BT Permitted: ${status.bluetoothPermitted(
                    context
                )}, RTG: ${status.bluetoothReadyToGo(context)}, BLE SUP: ${status.supportsBle()}"
            )

            if (vingMobileKeyApi.isInitialized && vingMobileKeyApi.safeMobileKeys()?.isEndpointSetupComplete == true) {
                if (vingMobileKeyApi.readerConnectionController.isScanning) {
                    TLogger.d(tag, "Existing Scan: Stopping")
                    vingMobileKeyApi.readerConnectionController.stopScanning()
                }
                TLogger.d(
                        tag,
                        "Starting Scan, Endpoint Setup ${vingMobileKeyApi.safeMobileKeys()?.isEndpointSetupComplete}"
                )
                vingMobileKeyApi.readerConnectionController.startScanning()
            } else {
                val exception = if (!vingMobileKeyApi.isInitialized) {
                    TLogger.d(tag, "Scan Error: SDK Not Initialized")
                    MobileKeyException.SDK_STARTUP_FAILED
                } else {
                    TLogger.d(tag, "Scan Error: Endpoint Not Setup")
                    MobileKeyException.VENDOR_STARTUP_FAILED
                }
                continuation.resumeSafe(Either.Failure(MobileKeyError(exception)))
            }
        }
    }

    override suspend fun stopUnlock(confirmationNumber: String) = withContext(Dispatchers.Main) {
        vingMobileKeyApi.readerConnectionController.stopScanning()
    }

    private suspend fun syncWithServer(): Either<Unit, MobileKeyError> {
        return suspendCancellableCoroutine { continuation ->
            TLogger.d(tag, "Key Sync Started")

            vingMobileKeyApi.safeMobileKeys { e ->
                TLogger.d(tag, "syncWithServer vingMobileKeyApi.mobileKeys failed: ${e.causeMessage}")
                continuation.resumeSafe(Either.Failure(MobileKeyError(MobileKeyException.KEY_SYNC_FAILED)))
            }?.endpointUpdate(object : MobileKeysCallback {
                override fun handleMobileKeysTransactionCompleted() {
                    TLogger.d(tag, "Key Sync Successful")
                    continuation.resumeSafe(Either.Success(Unit))
                }

                override fun handleMobileKeysTransactionFailed(error: MobileKeysException?) {
                    TLogger.d(tag, "Sync with Assa Abloy Server Failed: ${error?.causeMessage}")
                    continuation.resumeSafe(Either.Failure(error.toMobileKeyError()))
                }
            })
        }
    }

    private fun createKey(mobileKey: MobileKey): RoomKey? =
            if (!mobileKey.confirmationNumber.isNullOrBlank() &&
                    !mobileKey.roomNumber.isNullOrBlank()
            ) {
                TLogger.d(tag, "Creating Room Key")
                RoomKey(
                        confirmationNumber = mobileKey.confirmationNumber!!,
                        roomNumber = mobileKey.roomNumber!!,
                        vendor = MobileKeyVendor.VING,
                        dateIssued = mobileKey.keyIssueDate,
                        expirationDate = mobileKey.endDate.time
                )
            } else {
                null
            }

    private fun scanConfiguration(): ScanConfiguration {
        val scanParams = ReaderScanningParams().apply {
            this.scanTimeout = ReaderScanningParams.DEFAULT_SCAN_CLEANUP_INTERVAL.toLong()
        }

        return ScanConfiguration.Builder(
            listOf(VingProximityTrigger(), TapOpeningTrigger(context)),
                AAMK_LOCK_SERVICE_CODE_MARRIOTT_PROD,
                AAMK_LOCK_SERVICE_CODE_STARWOOD_PROD,
                AAMK_LOCK_SERVICE_CODE_TEST
        ).setAllowBackgroundScanning(true)
                .setScanMode(ScanMode.OPTIMIZE_PERFORMANCE)
                .setReaderScanningParams(scanParams)
                .build()
    }

    private fun apiConfiguration(): ApiConfiguration =
            ApiConfiguration.Builder()
                    .setApplicationId(AAMK_APP_ID)
                    .setApplicationDescription(AAMK_APP_ID_DESCRIPTION)
                    .build()

    private fun getLockInfo(reader: Reader?, payload: ByteArray): LockInfo {
        return LockInfo(
            name = PayloadByteParser.dataForType(payload, VingPayloadDataType.ROOM_NUMBER),
                serialNumber = reader?.address() ?: "N/A",
                batteryStatus = PayloadByteParser.dataForType(payload, VingPayloadDataType.BATTERY),
                firmwareVersion = PayloadByteParser.dataForType(payload, VingPayloadDataType.FIRMWARE)
        )
    }

    private suspend fun setupEndpoint(invitationCode: String): Either<Unit, MobileKeyError> = withContext(
        singleThreadDispatcher
    ) {
        return@withContext suspendCancellableCoroutine { continuation ->
            vingMobileKeyApi.safeMobileKeys { e ->
                TLogger.d(tag, "setupEndpoint vingMobileKeyApi.mobileKeys failed: ${e.causeMessage}")
                continuation.resumeSafe(Either.Failure(MobileKeyError(MobileKeyException.REGISTRATION_FAILED_UNKNOWN)))
            }?.endpointSetup(
                    object : MobileKeysCallback {
                        override fun handleMobileKeysTransactionCompleted() {
                            continuation.resumeSafe(Either.Success(Unit))
                        }

                        override fun handleMobileKeysTransactionFailed(e: MobileKeysException?) {
                            continuation.resumeSafe(Either.Failure(e.toMobileKeyError()))
                        }
                    },
                    invitationCode,
                    EndpointSetupConfiguration.Builder().build()
            )
        }
    }

    /**
     *  Gets the key issue date from the cardNumber field or if an error occurs fall back
     *  to using the beginDate field. We do this because MPG puts the keyIssueDate in the
     *  cardNumber field and that date is more accurate to use since the beginDate may be a few
     *  seconds behind.
     */
    private val MobileKey.keyIssueDate: Date
        get() {
            // attempt to parse the date
            val keyIssueDate = try {
                // split the dateString out of the metadata
                val dateString = this.cardNumber.split("#")[0]

                dateFormatter.parse(dateString)
            } catch (e: Exception) {
                TLogger.e(tag, e.message)
                null
            }

            return keyIssueDate ?: this.beginDate.time
        }

}

private fun MobileKeysApi.safeMobileKeys(onError: ((Throwable) -> Unit)? = null) =
        runCatching { mobileKeys }.getOrElse { e ->
            onError?.invoke(e)
            null
        }
