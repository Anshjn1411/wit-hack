package dev.ansh.withack.platform

data class LatLng(val lat: Double, val lng: Double)

expect class LocationHelper {
    suspend fun getCurrentLocation(): LatLng?
}

expect fun createLocationHelper(): LocationHelper
