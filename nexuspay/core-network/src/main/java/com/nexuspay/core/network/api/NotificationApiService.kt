package com.nexuspay.core.network.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class NotificationPreferenceDto(
    val user_id: String,
    val push_enabled: Boolean,
    val email_enabled: Boolean,
    val transaction_alert: Boolean
)

data class NotificationPreferenceResponse(
    val status: String,
    val message: String? = null,
    val preferences: NotificationPreferenceDto
)

data class UpdateNotificationPreferenceRequest(
    val push_enabled: Boolean? = null,
    val email_enabled: Boolean? = null,
    val transaction_alert: Boolean? = null
)

data class PushNotificationRecordDto(
    val id: String,
    val user_id: String,
    val title: String,
    val message: String,
    val fcm_token_mock: String,
    val status: String,
    val created_at: String
)

data class NotificationListResponse(
    val status: String,
    val notifications: List<PushNotificationRecordDto>
)

interface NotificationApiService {

    @GET("v1/notifications/preferences")
    suspend fun getPreferences(): Response<NotificationPreferenceResponse>

    @POST("v1/notifications/preferences")
    suspend fun updatePreferences(
        @Body request: UpdateNotificationPreferenceRequest
    ): Response<NotificationPreferenceResponse>

    @GET("v1/notifications")
    suspend fun getNotifications(): Response<NotificationListResponse>
}
