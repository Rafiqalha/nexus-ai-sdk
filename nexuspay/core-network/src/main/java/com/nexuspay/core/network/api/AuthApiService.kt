package com.nexuspay.core.network.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class RequestOtpRequest(
    val phone_number: String
)

data class RequestOtpResponse(
    val status: String,
    val message: String,
    val phone_number: String,
    val mock_otp: String?,
    val expires_in_seconds: Int
)

data class VerifyOtpRequest(
    val phone_number: String,
    val otp: String
)

data class UserDto(
    val id: String,
    val phone_number: String,
    val full_name: String?,
    val status: String
)

data class VerifyOtpResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int,
    val is_new_user: Boolean,
    val user: UserDto
)

data class RegisterDraftRequest(
    val full_name: String,
    val nik: String,
    val date_of_birth: String
)

data class DraftUserDto(
    val id: String,
    val phone_number: String,
    val full_name: String?,
    val date_of_birth: String?,
    val status: String,
    val created_at: String?
)

data class RegisterDraftResponse(
    val status: String,
    val message: String,
    val user: DraftUserDto
)

data class ChangePinRequest(
    val current_pin: String,
    val new_pin: String
)

data class ChangePinResponse(
    val status: String,
    val message: String
)

interface AuthApiService {

    @POST("v1/auth/otp/request")
    suspend fun requestOtp(
        @Body body: RequestOtpRequest
    ): Response<RequestOtpResponse>

    @POST("v1/auth/otp/verify")
    suspend fun verifyOtp(
        @Body body: VerifyOtpRequest
    ): Response<VerifyOtpResponse>

    @POST("v1/auth/register/draft")
    suspend fun registerDraft(
        @Header("Authorization") token: String,
        @Body body: RegisterDraftRequest
    ): Response<RegisterDraftResponse>

    @POST("v1/auth/pin/change")
    suspend fun changePin(
        @Body body: ChangePinRequest
    ): Response<ChangePinResponse>
}
