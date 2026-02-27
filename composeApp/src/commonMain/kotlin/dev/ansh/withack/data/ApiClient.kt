package dev.ansh.withack.data

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.buildJsonObject
import dev.ansh.withack.util.AppLogger
import kotlinx.serialization.json.put

expect fun createHttpClient(): HttpClient

private const val API_TAG = "BioShieldApi"

class BioShieldApi(private val baseUrl: String, private val client: HttpClient) {

    suspend fun register(request: RegisterRequest): Result<AuthResponse> = logApi("register", "POST $baseUrl/register") {
        runCatching {
            val r = client.post("$baseUrl/register") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
            r.body<AuthResponse>()
        }
    }

    suspend fun login(request: LoginRequest): Result<AuthResponse> = logApi("login", "POST $baseUrl/login") {
        runCatching {
            val r = client.post("$baseUrl/login") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
            r.body<AuthResponse>()
        }
    }

    suspend fun getMembers(token: String): Result<MembersResponse> = logApi("getMembers", "GET $baseUrl/members") {
        runCatching {
            val r = client.get("$baseUrl/members") {
                header("Authorization", "Bearer $token")
            }
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
            r.body<MembersResponse>()
        }
    }

    suspend fun addMember(token: String, request: AddMemberRequest): Result<EmergencyMemberDto> = logApi("addMember", "POST $baseUrl/add-member") {
        runCatching {
            val r = client.post("$baseUrl/add-member") {
                header("Authorization", "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
            r.body<EmergencyMemberDto>()
        }
    }

    suspend fun removeMember(token: String, memberId: String): Result<Unit> = logApi("removeMember", "DELETE $baseUrl/remove-member") {
        runCatching {
            val r = client.delete("$baseUrl/remove-member") {
                header("Authorization", "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(RemoveMemberRequest(memberId))
            }
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
        }
    }

    suspend fun triggerSos(token: String, lat: Double, lng: Double): Result<TriggerSosResponse> = logApi("triggerSos", "POST $baseUrl/trigger-sos") {
        runCatching {
            val r = client.post("$baseUrl/trigger-sos") {
                header("Authorization", "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(TriggerSosRequest(lat = lat, lng = lng))
            }
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
            r.body<TriggerSosResponse>()
        }
    }

    suspend fun getAlerts(token: String): Result<AlertsResponse> = logApi("getAlerts", "GET $baseUrl/alerts") {
        runCatching {
            val r = client.get("$baseUrl/alerts") { header("Authorization", "Bearer $token") }
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
            r.body<AlertsResponse>()
        }
    }

    suspend fun resolveAlert(token: String, alertId: String): Result<ResolveAlertResponse> =
        logApi("resolveAlert", "POST $baseUrl/alerts/$alertId/resolve") {
            runCatching {
                val r = client.post("$baseUrl/alerts/$alertId/resolve") {
                    header("Authorization", "Bearer $token")
                }
                if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
                r.body<ResolveAlertResponse>()
            }
        }

    suspend fun getSafeZones(lat: Double? = null, lng: Double? = null): Result<SafeZonesResponse> {
        val url = buildString {
            append("$baseUrl/safe-zones")
            if (lat != null && lng != null) append("?lat=$lat&lng=$lng")
        }
        return logApi("getSafeZones", "GET $url") {
            runCatching {
                val r = client.get(url)
                if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
                r.body<SafeZonesResponse>()
            }
        }
    }

    suspend fun getEmergencyContacts(): Result<EmergencyContactsResponse> = logApi("getEmergencyContacts", "GET $baseUrl/emergency-contacts") {
        runCatching {
            val r = client.get("$baseUrl/emergency-contacts")
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
            r.body<EmergencyContactsResponse>()
        }
    }

    suspend fun getNearbyVolunteers(token: String, lat: Double? = null, lng: Double? = null): Result<VolunteersResponse> {
        val url = buildString {
            append("$baseUrl/volunteers/nearby")
            if (lat != null && lng != null) append("?lat=$lat&lng=$lng")
        }
        return logApi("getNearbyVolunteers", "GET $url") {
            runCatching {
                val r = client.get(url) { header("Authorization", "Bearer $token") }
                if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
                r.body<VolunteersResponse>()
            }
        }
    }

    suspend fun registerAsVolunteer(
        token: String,
        name: String? = null,
        phone: String? = null,
        fcmToken: String? = null
    ): Result<VolunteerDto> = logApi("registerAsVolunteer", "POST $baseUrl/volunteers/register") {
        runCatching {
            val r = client.post("$baseUrl/volunteers/register") {
                header("Authorization", "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(
                    buildJsonObject {
                        name?.let { put("name", it) }
                        phone?.let { put("phone", it) }
                        fcmToken?.let { put("fcmToken", it) }
                    }
                )
            }
            if (!r.status.isSuccess()) throw ApiException(r.body<ErrorResponse>().error, r.status.value)
            r.body<VolunteerDto>()
        }
    }
}

private suspend fun <T> logApi(name: String, requestInfo: String, block: suspend () -> Result<T>): Result<T> {
    AppLogger.i(API_TAG, "[$name] -> $requestInfo")
    return block().also { result ->
        result.fold(
            onSuccess = { AppLogger.i(API_TAG, "[$name] SUCCESS") },
            onFailure = { t ->
                AppLogger.e(API_TAG, "[$name] FAILED: ${t.message}", t)
            }
        )
    }
}

class ApiException(message: String, val code: Int) : Exception(message)
