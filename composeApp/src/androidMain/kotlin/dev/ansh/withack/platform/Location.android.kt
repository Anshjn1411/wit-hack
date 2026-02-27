package dev.ansh.withack.platform

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dev.ansh.withack.BioShieldApplication
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

actual class LocationHelper {
    private val context = BioShieldApplication.appContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    actual suspend fun getCurrentLocation(): LatLng? {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null
        }
        return suspendCancellableCoroutine { cont ->
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) cont.resume(LatLng(loc.latitude, loc.longitude))
                    else cont.resume(null)
                }
                .addOnFailureListener { cont.resume(null) }
        }
    }
}

actual fun createLocationHelper(): LocationHelper = LocationHelper()
