package dev.ansh.withack.platform

actual class LocationHelper {
    actual suspend fun getCurrentLocation(): LatLng? = null
}

actual fun createLocationHelper(): LocationHelper = LocationHelper()
