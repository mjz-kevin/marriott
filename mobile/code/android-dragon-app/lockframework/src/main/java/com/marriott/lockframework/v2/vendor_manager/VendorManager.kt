package com.marriott.lockframework.v2.vendor_manager

import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.mrt.bonvoy_api.network.Either
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Base VendorManager class
 */
sealed class VendorManager {
    protected open val tag = "MK_VENDOR_"
    protected abstract val issueDateFormat: String
    protected abstract val issueDateTimeZone: TimeZone

    protected val dateFormatter by lazy {
        SimpleDateFormat(issueDateFormat, Locale.getDefault()).apply {
            timeZone = issueDateTimeZone
        }
    }

    protected val startup: MutableStateFlow<Boolean?> = MutableStateFlow(null)
    val didStartup: StateFlow<Boolean?> = startup.asStateFlow()

    /**
     * If the mobile key vendor is registered and setup to perform key operations
     */
    abstract suspend fun isEndpointSetup(): Boolean

    /**
     * The vendor SDK version
     */
    abstract fun getSDKVersion(): String

    /**
     * Register the device with the vendor
     *
     * @param deviceId - the unique device id
     * @param token - the MPG token
     */
    abstract suspend fun registerDevice(deviceId: String, token: String): Either<Unit, MobileKeyError>

    /**
     * Unregister the device with the vendor
     */
    abstract suspend fun unregisterDevice(): Either<Unit, MobileKeyError>

    /**
     * Sync and download keys with the vendor
     *
     * @param withRemote - true to sync SDK with remote server, false to use what SDK has locally
     */
    abstract suspend fun synchronizeKeys(withRemote: Boolean): Either<List<RoomKey>, MobileKeyError>

    /**
     * Execute an unlock request with the vendor with the given [RoomKey]
     *
     * @param key - the room key associated with the door to unlock
     */
    abstract suspend fun unlock(key: RoomKey): Either<LockInfo, MobileKeyError?>

    /**
     * Stop unlock if there is an active unlock request
     *
     * @param confirmationNumber - the active confirmation number associated with the door
     */
    abstract suspend fun stopUnlock(confirmationNumber: String)

    open suspend fun handleApplicationStartup(): Either<Unit, MobileKeyError> {
        startup.value = true
        return Either.Success(Unit)
    }
}
