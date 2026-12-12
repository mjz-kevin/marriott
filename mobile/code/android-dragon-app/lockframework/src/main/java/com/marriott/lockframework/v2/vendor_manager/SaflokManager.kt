package com.marriott.lockframework.v2.vendor_manager

import android.content.Context
import com.legic.mobile.sdk.api.LegicMobileSdkManager
import com.legic.mobile.sdk.api.LegicMobileSdkManagerFactory
import com.legic.mobile.sdk.api.exception.SdkException
import com.legic.mobile.sdk.api.listener.BackendEventListenerV2
import com.legic.mobile.sdk.api.listener.LcMessageEventListener
import com.legic.mobile.sdk.api.listener.NeonFileEventListener
import com.legic.mobile.sdk.api.listener.ReaderEventListener
import com.legic.mobile.sdk.api.types.AddressingMode
import com.legic.mobile.sdk.api.types.ConnectCredentialInfo
import com.legic.mobile.sdk.api.types.LcConfirmationMethod
import com.legic.mobile.sdk.api.types.LcMessageMode
import com.legic.mobile.sdk.api.types.NeonFile
import com.legic.mobile.sdk.api.types.NeonFileDefaultMode
import com.legic.mobile.sdk.api.types.NeonFileState
import com.legic.mobile.sdk.api.types.NeonSubFile
import com.legic.mobile.sdk.api.types.ReaderFoundReport
import com.legic.mobile.sdk.api.types.RfInterface
import com.legic.mobile.sdk.api.types.SdkStatus
import com.legic.mobile.sdk.api.types.WalletCredentialInfo
import com.marriott.lockframework.v2.extension.NeonDataType
import com.marriott.lockframework.v2.extension.dataForType
import com.marriott.lockframework.v2.extension.toMobileKeyError
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.lockframework.v2.util.PayloadByteParser
import com.marriott.lockframework.v2.util.PayloadResult
import com.marriott.lockframework.v2.util.SaflokPayloadDataType
import com.marriott.lockframework.v2.util.resumeSafe
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.MobileKeyPermissionUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.TimeZone
import java.util.UUID

class SaflokManager(
    private val saflokConfig: SaflokConfig,
    context: Context,
) : VendorManager() {

    private val appContext = context.applicationContext

    override val tag = super.tag.plus("Saflok")
    override val issueDateFormat = "yyyy-MM-dd HH:mm:ss"
    override val issueDateTimeZone: TimeZone = TimeZone.getTimeZone("GMT")

    private var legicManager: LegicMobileSdkManager? = null
    private var isSdkStarted = false
    private val legicConfirmMethod = LcConfirmationMethod.NONE

    companion object {
        private const val UNLOCK_TIMEOUT: Long = 10000
        private const val RSSI_THRESHOLD = -65
    }

    init {
        try {
            legicManager = LegicMobileSdkManagerFactory.getInstance(appContext)
        } catch (e: SdkException) {
            TLogger.d(tag, "Failed to initialize: ${e.status}")
        }
    }

    private fun ensureSdkStarted(): Boolean =
        synchronized(this) {
            when {
                isSdkStarted -> true
                !MobileKeyPermissionUtils.hasPermissions(appContext) -> {
                    TLogger.d(tag, "BLE permissions not granted - deferring Legic SDK start")
                    false
                }

                else -> startLegicSdk()
            }
        }

    private fun startLegicSdk(): Boolean {
        val manager = legicManager ?: return false
        return try {
            with(saflokConfig) {
                manager.start(mobileAppId, userName, password, url)
            }
            manager.isLcProjectAddressingModeActive = true
            isSdkStarted = true
            true
        } catch (e: SdkException) {
            TLogger.d(tag, "Failed to start Legic SDK: ${e.status}")
            false
        } catch (e: SecurityException) {
            TLogger.e(tag, "Failed to start Legic SDK: missing Bluetooth permission", e)
            false
        }
    }

    private fun bluetoothUnavailableError() = MobileKeyError(MobileKeyException.BLE_NOT_AVAILABLE)

    override suspend fun isEndpointSetup(): Boolean =
        if (!ensureSdkStarted()) {
            false
        } else {
            try {
                legicManager?.isRegisteredToBackend == true
            } catch (e: SdkException) {
                TLogger.d(tag, "Failed to get endpoint status. ${e.message}")
                false
            }
        }

    override fun getSDKVersion(): String {
        if (!ensureSdkStarted()) {
            return ""
        }
        return legicManager?.version.orEmpty()
    }

    override suspend fun registerDevice(deviceId: String, token: String): Either<Unit, MobileKeyError> =
        withContext<Either<Unit, MobileKeyError>>(
            Dispatchers.IO
        ) {
            if (!ensureSdkStarted()) {
                return@withContext Either.Failure(bluetoothUnavailableError())
            }
            return@withContext suspendCancellableCoroutine { continuation ->
                val appIdDeviceId = "${saflokConfig.mobileAppId}-$deviceId"
                TLogger.d(tag, "Registering Device Id: $appIdDeviceId")

                legicManager?.registerForBackendEvents(object : BackendEventListenerV2 {
                    override fun backendRegistrationInitializedEvent(sdkStatus: SdkStatus?) {
                        if (sdkStatus?.isSuccess == true) {
                            legicManager?.registerWithBackendRegistrationCode(token)
                        } else {
                            continuation.resumeSafe(Either.Failure(sdkStatus.toMobileKeyError()))
                        }
                    }

                    override fun backendRegistrationFinishedEvent(sdkStatus: SdkStatus?) {
                        legicManager?.unregisterForBackendEvents(this)
                        if (sdkStatus?.isSuccess == true) {
                            continuation.resumeSafe(Either.Success(Unit))
                        } else {
                            continuation.resumeSafe(Either.Failure(sdkStatus.toMobileKeyError()))
                        }
                    }

                    override fun backendUnregisteredEvent(p0: SdkStatus?) {
                        //not needed
                    }

                    override fun backendSynchronizeStartEvent() {
                        //not needed
                    }

                    override fun backendSynchronizeDoneEvent(p0: SdkStatus?) {
                        //not needed
                    }

                    override fun backendCredentialInfoSuccessEvent(
                        p0: WalletCredentialInfo?,
                        p1: ConnectCredentialInfo?
                    ) {
                        //not needed
                    }

                    override fun backendCredentialInfoFailedEvent(p0: SdkStatus?) {
                        //not needed
                    }
                })
                legicManager?.initiateRegistrationWithBackend(appIdDeviceId, legicConfirmMethod)
            }
        }

    override suspend fun unregisterDevice(): Either<Unit, MobileKeyError> = withContext(Dispatchers.IO) {
        return@withContext suspendCancellableCoroutine { continuation ->
            legicManager?.registerForBackendEvents(object : BackendEventListenerV2 {
                override fun backendSynchronizeDoneEvent(sdkStatus: SdkStatus?) {
                    legicManager?.unregisterForBackendEvents(this)
                    if (sdkStatus?.isSuccess == true) {
                        continuation.resumeSafe(Either.Success(Unit))
                    } else {
                        continuation.resumeSafe(Either.Failure(sdkStatus.toMobileKeyError()))
                    }
                }

                override fun backendRegistrationInitializedEvent(p0: SdkStatus?) {
                    //not needed
                }

                override fun backendRegistrationFinishedEvent(p0: SdkStatus?) {
                    //not needed
                }

                override fun backendUnregisteredEvent(p0: SdkStatus?) {
                    //not needed
                }

                override fun backendSynchronizeStartEvent() {
                    //not needed
                }

                override fun backendCredentialInfoSuccessEvent(
                    p0: WalletCredentialInfo?,
                    p1: ConnectCredentialInfo?
                ) {
                    //not needed
                }

                override fun backendCredentialInfoFailedEvent(p0: SdkStatus?) {
                    //not needed
                }
            })
            legicManager?.unregisterWithBackend()
        }
    }

    override suspend fun synchronizeKeys(withRemote: Boolean): Either<List<RoomKey>, MobileKeyError> =
        withContext<Either<List<RoomKey>, MobileKeyError>>(
            Dispatchers.IO
        ) {
            if (!ensureSdkStarted()) {
                return@withContext Either.Failure(bluetoothUnavailableError())
            }
            return@withContext suspendCancellableCoroutine { continuation ->
                legicManager?.registerForBackendEvents(object : BackendEventListenerV2 {
                    override fun backendSynchronizeStartEvent() {
                        TLogger.d(tag, "Key Sync Started")
                    }

                    override fun backendSynchronizeDoneEvent(sdkStatus: SdkStatus?) {
                        legicManager?.unregisterForBackendEvents(this)
                        if (sdkStatus?.isSuccess == true) {
                            val either = legicManager?.getAllNeonFilesWithState(NeonFileState.DEPLOYED)?.let {
                                val keys = it.mapNotNull { neonFile ->
                                    createKey(neonFile)
                                }
                                Either.Success(keys)
                            } ?: Either.Failure(MobileKeyError(MobileKeyException.KEY_NOT_FOUND))

                            continuation.resumeSafe(either)
                        } else {
                            continuation.resumeSafe(Either.Failure(sdkStatus.toMobileKeyError()))
                        }
                    }

                    override fun backendRegistrationInitializedEvent(p0: SdkStatus?) {
                        //not needed
                    }

                    override fun backendRegistrationFinishedEvent(p0: SdkStatus?) {
                        //not needed
                    }

                    override fun backendUnregisteredEvent(p0: SdkStatus?) {
                        //not needed
                    }

                    override fun backendCredentialInfoSuccessEvent(
                        p0: WalletCredentialInfo?,
                        p1: ConnectCredentialInfo?
                    ) {
                        //not needed
                    }

                    override fun backendCredentialInfoFailedEvent(p0: SdkStatus?) {
                        //not needed
                    }
                })
                legicManager?.synchronizeWithBackend()
            }
        }

    override suspend fun unlock(key: RoomKey): Either<LockInfo, MobileKeyError?> =
        withContext<Either<LockInfo, MobileKeyError?>>(Dispatchers.IO) {
            if (!ensureSdkStarted()) {
                return@withContext Either.Failure(bluetoothUnavailableError())
            }
            return@withContext suspendCancellableCoroutine { continuation ->
                val matchingNeonFile = legicManager?.getAllNeonFilesWithState(NeonFileState.DEPLOYED)?.firstOrNull {
                    it.dataForType(NeonDataType.RESERVATION_NUMBER) == key.confirmationNumber &&
                        it.dataForType(NeonDataType.ROOM_NUMBER) == key.roomNumber
                }

                /*
                 * Unregistering from Reader & Neon file events appear to have some delay.
                 * It's possible the callback can fire multiple times sending several unlock requests to the lock.
                 * These booleans will prevent duplicate requests.
                 */
                var isReaderFound = false
                var hasSentLCMessage = false

                matchingNeonFile?.let { originalNeonFile ->
                    legicManager?.registerForReaderEvents(object : ReaderEventListener {
                        override fun readerReceivedReaderFoundReportEvent(readerFoundReport: ReaderFoundReport?) {
                            readerFoundReport?.let { report ->
                                if (report.rssi > RSSI_THRESHOLD && !isReaderFound) {
                                    isReaderFound = true
                                    val lockInfo = getLockInfo(report.readerDesignator)
                                    TLogger.d(tag, "$report, Lock Info: $lockInfo")
                                    legicManager?.connectToReader(readerFoundReport, UNLOCK_TIMEOUT.toInt())
                                }
                            }
                        }

                        override fun readerConnectEvent(
                            identifier: Long,
                            mode: AddressingMode?,
                            readerType: Int,
                            readerUuid: UUID?,
                            rfInterface: RfInterface?
                        ) {
                            TLogger.d(tag, "Reader Connected")
                            legicManager?.unregisterForReaderEvents(this)
                        }

                        override fun readerConnectFailedEvent(
                            sdkStatus: SdkStatus?,
                            readerUuid: UUID?,
                            rfInterface: RfInterface?,
                        ) {
                            TLogger.d(tag, "Reader Connect Failed : ${sdkStatus?.reason?.errorDescription}")
                            legicManager?.unregisterForReaderEvents(this)
                            continuation.resumeSafe(
                                Either.Failure(MobileKeyError(MobileKeyException.UNLOCK_FAILED_NO_CONNECTION))
                            )
                        }

                        override fun readerDisconnectEvent(readerUuid: UUID?, rfInterface: RfInterface?) {
                            TLogger.d(tag, "Reader Disconnected")
                        }
                    })

                    legicManager?.registerForNeonFileEvents(object : NeonFileEventListener {
                        override fun readerReadNeonFileEvent(neonFile: NeonFile?, rfInterface: RfInterface?) {
                            if (!isNeonFileValid(originalNeonFile = originalNeonFile, newNeonFile = neonFile)) {
                                TLogger.d(tag, "Neon File passed back from SDK is not valid")
                                continuation.resumeSafe(
                                    Either.Failure(MobileKeyError(MobileKeyException.UNLOCK_FAILED_INVALID_KEY))
                                )
                            } else {
                                val messageData = byteArrayOf(0, 1, 1)
                                try {
                                    if (!hasSentLCMessage) {
                                        hasSentLCMessage = true
                                        TLogger.d(tag, "Sending LC Message")
                                        legicManager?.sendLcMessageToReader(
                                            messageData, LcMessageMode.ENCRYPTED_MACED_FILE_KEYS, rfInterface
                                        )
                                        legicManager?.unregisterForNeonFileEvents(this)
                                    }
                                } catch (e: SdkException) {
                                    TLogger.d(tag, "Failed to Read File Event: ${e.message}")
                                    continuation.resumeSafe(Either.Failure(e.status?.toMobileKeyError()))
                                }
                            }
                        }

                        override fun backendNeonFileChangedEvent(p0: NeonFile?) {
                            //not needed
                        }

                        override fun backendRequestAddNeonFileDoneEvent(p0: SdkStatus?) {
                            //not needed
                        }

                        override fun backendRequestRemoveNeonFileDoneEvent(p0: SdkStatus?) {
                            //not needed
                        }

                        override fun readerWriteNeonFileEvent(p0: NeonFile?, p1: RfInterface?) {
                            //not needed
                        }

                        override fun readerReadNeonSubFileEvent(p0: NeonSubFile?, p1: NeonFile?, p2: RfInterface?) {
                            //not needed
                        }

                        override fun readerWriteNeonSubFileEvent(p0: NeonSubFile?, p1: NeonFile?, p2: RfInterface?) {
                            //not needed
                        }
                    })

                    legicManager?.registerForLcMessageEvents(object : LcMessageEventListener {
                        override fun readerLcMessageEvent(
                            data: ByteArray?,
                            mode: LcMessageMode?,
                            rfInterface: RfInterface?
                        ) {
                            TLogger.d(tag, "Received LC Message")
                            data?.let {
                                val lockInfo = getLockInfo(it)
                                val result = if (PayloadByteParser.dataForType(
                                        data, SaflokPayloadDataType.UNLOCK_STATUS
                                    ) == PayloadResult.UNLOCK_SUCCESS
                                ) {
                                    Either.Success(lockInfo)
                                } else {
                                    Either.Failure(
                                        MobileKeyError(MobileKeyException.UNLOCK_FAILED_INCORRECT_LOCK, lockInfo)
                                    )
                                }
                                continuation.resumeSafe(result)
                            } ?: run {
                                continuation.resumeSafe(
                                    Either.Failure(MobileKeyError(MobileKeyException.UNLOCK_FAILED_NO_FEEDBACK))
                                )
                            }
                            legicManager?.unregisterForLcMessageEvents(this)
                        }

                        override fun readerLcMessagePollingEvent(mode: LcMessageMode?, rfInterface: RfInterface?) {
                            //not needed
                        }

                        override fun readerAddedLcMessageEvent(messageCount: Int, rfInterface: RfInterface?) {
                            //not needed
                        }

                        override fun readerPasswordRequestEvent(data: ByteArray?, rfInterface: RfInterface?) {
                            //not needed
                        }
                    })

                    unlockWithNeonFile(originalNeonFile)
                } ?: run {
                    continuation.resumeSafe(
                        Either.Failure(MobileKeyError(MobileKeyException.KEY_CONFIRMATION_NUMBER_VERIFICATION_FAILED))
                    )
                }
            }
        }

    /**
     *
     * Determines whether the neon file that we get back from the Saflok SDK matches the original neon file we requested to unlock
     *
     * @param originalNeonFile - original neon file which we matched with the room key passed into unlock()
     * @param newNeonFile - neon file that we received from the Saflok SDK
     */
    fun isNeonFileValid(originalNeonFile: NeonFile, newNeonFile: NeonFile?): Boolean {
        if (newNeonFile == null) {
            return false
        }
        return (
            originalNeonFile.dataForType(NeonDataType.RESERVATION_NUMBER) == newNeonFile.dataForType(
                NeonDataType.RESERVATION_NUMBER
            ) &&
                originalNeonFile.dataForType(NeonDataType.ROOM_NUMBER) == newNeonFile.dataForType(
                NeonDataType.ROOM_NUMBER
            )
            )
    }

    override suspend fun stopUnlock(confirmationNumber: String) {
        try {
            if (legicManager?.isRfInterfaceActive(RfInterface.BLE_CENTRAL) == true) {
                legicManager?.setRfInterfaceActive(RfInterface.BLE_CENTRAL, false)
            }

            legicManager?.getAllNeonFilesWithState(NeonFileState.DEPLOYED)?.firstOrNull {
                confirmationNumber.equals(it.dataForType(NeonDataType.RESERVATION_NUMBER), true)
            }?.let {
                legicManager?.setNeonFileActive(it, false)
            }
        } catch (e: SdkException) {
            TLogger.d(tag, "Could not stop unlock: ${e.message}")
        }
    }

    private fun unlockWithNeonFile(neonFile: NeonFile) {
        try {
            /*
             * Legic holds a reference to the state of the BT permissions. This refreshes the reference
             * so it is up to date on the app's BT permission state prior to unlocking.
             */
            if (legicManager?.isRfInterfaceHardwareEnabled(RfInterface.BLE_CENTRAL) == false) {
                legicManager?.isRfInterfaceHardwareSupported(RfInterface.BLE_CENTRAL)
            }

            TLogger.d(tag, "Attempting to Unlock")
            legicManager?.apply {
                setNeonFileActive(neonFile, true)
                setNeonFileDefaultActive(neonFile, NeonFileDefaultMode.LC_PROJECT_DEFAULT, true)
                if (!this.isRfInterfaceActive(RfInterface.BLE_CENTRAL)) {
                    setRfInterfaceActive(RfInterface.BLE_CENTRAL, true)
                    TLogger.d(tag, "Activating RF Interface")
                }
            }
        } catch (e: SdkException) {
            TLogger.d(tag, "Failed to Unlock: ${e.message}")
        }
    }

    private fun createKey(neonFile: NeonFile): RoomKey? {
        val confirmationNumber = neonFile.dataForType(NeonDataType.RESERVATION_NUMBER)
        val roomNumber = neonFile.dataForType(NeonDataType.ROOM_NUMBER)
        val issueDate = neonFile.dataForType(NeonDataType.KEY_ISSUE_DATE)?.let {
            try {
                dateFormatter.parse(it)
            } catch (error: Exception) {
                TLogger.d(tag, "Could not parse Neon File - Issue Date")
                null
            }
        }
        val expirationDate = neonFile.dataForType(NeonDataType.KEY_EXPIRATION_DATE)?.let {
            try {
                dateFormatter.parse(it)
            } catch (error: Exception) {
                TLogger.d(tag, "Could not parse Neon File - Key Expiration Date")
                null
            }
        }

        return if (!confirmationNumber.isNullOrEmpty() && !roomNumber.isNullOrEmpty() &&
            issueDate != null && expirationDate != null
        ) {
            RoomKey(
                confirmationNumber = confirmationNumber,
                vendor = MobileKeyVendor.SAFLOK,
                roomNumber = roomNumber,
                dateIssued = issueDate,
                expirationDate = expirationDate
            )
        } else {
            null
        }
    }

    private fun getLockInfo(payload: ByteArray): LockInfo =
        LockInfo(
            name = PayloadByteParser.dataForType(payload, SaflokPayloadDataType.ROOM_NUMBER),
            batteryStatus = PayloadByteParser.dataForType(payload, SaflokPayloadDataType.BATTERY_STATUS)
        )

    /**
     * This class holds configuration values that we use to start the Saflok/Legic SDK
     *
     * @param mobileAppId - identifier for our mobile app which is generated by LEGIC Connect
     * @param userName - mobile app tech username which is generated by LEGIC Connect
     * @param password - mobile app tech password which is generated by LEGIC Connect
     * @param url - server url which specifies the LEGIC Connect environment
     */
    data class SaflokConfig(
        val mobileAppId: Long,
        val userName: String,
        val password: String,
        val url: String
    )
}
