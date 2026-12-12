package com.marriott.mrt.v10.core.location

sealed class Location

data class LocationSuccess(val latitude: Double, val longitude: Double) : Location()
data class LocationFailure(val exception: Exception?) : Location()
object LocationNoPermissions : Location()
object LocationNoGPS : Location()
