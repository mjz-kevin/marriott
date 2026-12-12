package com.marriott.mrt.v10.core.networking.v3.oauth2

import com.marriott.mrt.v10.core.util.DeviceUtils
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private const val ONE_MIN: Long = 60

@Singleton
class GuestTokenCache @Inject constructor() {

    @Volatile
    private var accessToken: String? = null

    @Volatile
    private var expiresInTimestamp: Long? = null

    @Synchronized
    fun getToken(): String? = if (isTokenValid()) accessToken else null

    @Synchronized
    fun setToken(token: String, expiresInSeconds: Int) {
        accessToken = token
        expiresInTimestamp = DeviceUtils.Application.currentSystemTimeInMillis() +
            TimeUnit.SECONDS.toMillis(expiresInSeconds.toLong() - ONE_MIN)
    }

    @Synchronized
    fun isTokenValid(): Boolean {
        return expiresInTimestamp?.let { timestamp ->
            accessToken.isNullOrEmpty().not() && DeviceUtils.Application.currentSystemTimeInMillis() < timestamp
        } ?: false
    }

    @Synchronized
    fun clearToken() {
        accessToken = null
        expiresInTimestamp = null
    }
}
