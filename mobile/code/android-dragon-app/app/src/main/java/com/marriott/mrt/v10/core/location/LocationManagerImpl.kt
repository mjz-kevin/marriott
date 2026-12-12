package com.marriott.mrt.v10.core.location

import android.annotation.SuppressLint
import android.content.Context
import com.baidu.location.BDAbstractLocationListener
import com.baidu.location.BDLocation
import com.baidu.location.LocationClient
import com.baidu.location.LocationClientOption
import com.marriott.mrt.core.logging.TLogger
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class LocationManagerImpl(val appContext: Context) : BaseLocationManagerImpl(appContext) {

    companion object {
        private const val UPDATE_INTERVAL = 10
    }

    private val TAG by lazy { LocationManagerImpl::class.simpleName }

    // global client for one time location requests only
    private val client: LocationClient by lazy {
        LocationClient(appContext, locationOption)
    }

    init {
        // new permission requirement as of v7.5
        // https://lbsyun.baidu.com/index.php?title=androidsdk/guide/create-project/attention
        LocationClient.setAgreePrivacy(true)
    }

    private val locationOption = LocationClientOption().apply {
        locationMode = LocationClientOption.LocationMode.Hight_Accuracy
        isOnceLocation = true // set to ask for only one location request
        openGps = true
        enableSimulateGps = false
        isIgnoreKillProcess = false
    }

    @SuppressLint("MissingPermission")
    override fun requestLocationUpdates(): Flow<Location> = callbackFlow {
        // initialize a separate client for continuous location updates
        val continuousClient = LocationClient(
                appContext,
                LocationClientOption().apply {
                    setLocationPurpose(LocationClientOption.BDLocationPurpose.SignIn)
                    locationMode = LocationClientOption.LocationMode.Hight_Accuracy
                    scanSpan = UPDATE_INTERVAL * 1000 // set to ask for continual location requests based on interval
                    openGps = true
                    enableSimulateGps = false
                    isIgnoreKillProcess = false
                }
        )
        TLogger.d(TAG, "[continuousClient] initialized...")

        val callBack = object : BDAbstractLocationListener() {
            override fun onReceiveLocation(location: BDLocation?) {
                TLogger.d(TAG, "[continuousClient] onReceiveLocation: $location")
                val userLocation = if (location != null) {
                    LocationSuccess(
                            latitude = location.latitude,
                            longitude = location.longitude,
                    )
                } else {
                    LocationFailure(null)
                }
                trySend(userLocation)
            }
        }

        if (needsLocationPermissions()) {
            TLogger.d(TAG, "[continuousClient] needsLocationPermissions")
            trySend(LocationNoPermissions)
        } else if (!isGPSEnabled()) {
            TLogger.d(TAG, "[continuousClient] !isGPSEnabled")
            trySend(LocationNoGPS)
        }

        launch {
            while (isActive && (needsLocationPermissions() || !isGPSEnabled())) {
                TLogger.d(
                    TAG,
                    "needsLocationPermissions = [${needsLocationPermissions()}], !isGPSEnabled = [${!isGPSEnabled()}]"
                )
                delay(TimeUnit.SECONDS.toMillis(UPDATE_INTERVAL.toLong()))
            }
            continuousClient.start()
            TLogger.d(TAG, "[continuousClient] starting, will register location listener...")
            continuousClient.registerLocationListener(callBack)
            continuousClient.requestLocation()
        }

        awaitClose {
            continuousClient.unRegisterLocationListener(callBack)
            TLogger.d(TAG, "[continuousClient] location listener unregistered, will stop...")
            continuousClient.stop()
        }
    }

    @SuppressLint("MissingPermission")
    override fun requestCurrentLocation(onComplete: (location: Location) -> Unit) {
        if (needsLocationPermissions()) {
            TLogger.d(TAG, "needsLocationPermissions")
            onComplete(LocationNoPermissions)
        } else if (!isGPSEnabled()) {
            TLogger.d(TAG, "!isGPSEnabled")
            onComplete(LocationNoGPS)
        } else {
            client.start()
            TLogger.d(TAG, "[client] starting, will register location listener...")
            client.registerLocationListener(object : BDAbstractLocationListener() {
                override fun onReceiveLocation(location: BDLocation?) {
                    TLogger.d(TAG, "[client] onReceiveLocation: $location")
                    val userLocation = if (location != null) {
                        LocationSuccess(
                                latitude = location.latitude,
                                longitude = location.longitude
                        )
                    } else {
                        LocationFailure(null)
                    }
                    onComplete(userLocation)
                    client.unRegisterLocationListener(this)
                    TLogger.d(TAG, "[client] location listener unregistered, will stop...")
                    client.stop()
                }
            })
        }
    }

    override fun requestLastLocation(onComplete: (location: Location) -> Unit) {
        TLogger.d(TAG, "requestLastLocation")
        if (needsLocationPermissions()) {
            onComplete(LocationNoPermissions)
        } else if (!isGPSEnabled()) {
            onComplete(LocationNoGPS)
        } else {
            onComplete(
                client.lastKnownLocation?.let {
                LocationSuccess(
                        latitude = it.latitude,
                        longitude = it.longitude
                )
            } ?: LocationFailure(null)
            )
        }
    }
}
