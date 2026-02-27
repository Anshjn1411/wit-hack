package dev.ansh.withack.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    @SerialName("createdAt") val createdAt: String? = null
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserDto
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val phone: String,
    @SerialName("firebaseUID") val firebaseUID: String
)

@Serializable
data class LoginRequest(
    @SerialName("firebaseUID") val firebaseUID: String
)

@Serializable
data class EmergencyMemberDto(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    @SerialName("hasFcmToken") val hasFcmToken: Boolean = false
)

@Serializable
data class MembersResponse(
    val members: List<EmergencyMemberDto>
)

@Serializable
data class AddMemberRequest(
    val name: String,
    val email: String,
    val phone: String,
    @SerialName("fcmToken") val fcmToken: String? = null
)

@Serializable
data class TriggerSosRequest(
    val lat: Double,
    val lng: Double
)

@Serializable
data class RemoveMemberRequest(
    @SerialName("memberId") val memberId: String
)

@Serializable
data class TriggerSosResponse(
    val ok: Boolean,
    @SerialName("alertStored") val alertStored: Boolean,
    @SerialName("notificationsSent") val notificationsSent: Int,
    @SerialName("totalMembers") val totalMembers: Int
)

@Serializable
data class ErrorResponse(
    val error: String
)

@Serializable
data class AlertDto(
    val id: String,
    val location: LocationDto,
    val timestamp: String,
    val status: String
)

@Serializable
data class LocationDto(
    val lat: Double,
    val lng: Double
)

@Serializable
data class AlertsResponse(
    val alerts: List<AlertDto>
)

@Serializable
data class ResolveAlertResponse(
    val id: String,
    val status: String,
    val timestamp: String
)

@Serializable
data class SafeZoneDto(
    val id: String,
    val name: String,
    val type: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val phone: String = ""
)

@Serializable
data class SafeZonesResponse(
    @SerialName("safeZones") val safeZones: List<SafeZoneDto>
)

@Serializable
data class EmergencyContactDto(
    val id: String,
    val name: String,
    val number: String,
    val type: String,
    val countryCode: String = "+91",
    val description: String = ""
)

@Serializable
data class EmergencyContactsResponse(
    val contacts: List<EmergencyContactDto>
)

@Serializable
data class VolunteerDto(
    val id: String,
    val name: String,
    val phone: String,
    @SerialName("isAvailable") val isAvailable: Boolean = true,
    @SerialName("distanceKm") val distanceKm: Double? = null
)

@Serializable
data class VolunteersResponse(
    val volunteers: List<VolunteerDto>
)
