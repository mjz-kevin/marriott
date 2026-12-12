package com.marriott.mrt.v10.core.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import android.location.LocationManager as GoogleLocationManager

interface LocationManager {
    fun requestLocationUpdates(): Flow<Location>
    fun requestCurrentLocation(onComplete: (location: Location) -> Unit)
    fun requestLastLocation(onComplete: (location: Location) -> Unit)
    suspend fun requestCurrentLocation(): Location
    suspend fun requestLastLocation(): Location
    fun needsLocationPermissions(): Boolean
    fun isGPSEnabled(): Boolean
}

abstract class BaseLocationManagerImpl(private val appContext: Context) : LocationManager {

    abstract override fun requestLocationUpdates(): Flow<Location>

    abstract override fun requestCurrentLocation(onComplete: (location: Location) -> Unit)

    override suspend fun requestCurrentLocation(): Location =
            suspendCancellableCoroutine { cont ->
                requestCurrentLocation {
                    cont.resume(it)
                }
            }

    override suspend fun requestLastLocation(): Location =
            suspendCancellableCoroutine { cont ->
                requestLastLocation {
                    cont.resume(it)
                }
            }

    override fun needsLocationPermissions() = (
        ActivityCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
    ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
    ) != PackageManager.PERMISSION_GRANTED
            )

    override fun isGPSEnabled(): Boolean {
        return try {
            val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as GoogleLocationManager
            manager.isProviderEnabled(GoogleLocationManager.GPS_PROVIDER)
        } catch (e: Exception) {
            false
        }
    }
}
