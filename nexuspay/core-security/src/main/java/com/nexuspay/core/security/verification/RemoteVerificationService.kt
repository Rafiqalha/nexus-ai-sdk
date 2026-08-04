package com.nexuspay.core.security.verification

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

// Data classes for API requests
data class VerifyEvidenceRequest(val evidence: String)
data class AuthenticateRequest(val credentialId: String, val evidence: String)

interface VerificationGatewayApi {
    @POST("v1/evidence/verify")
    suspend fun verifyEvidence(@Body request: VerifyEvidenceRequest): CredentialResult

    @POST("v1/authenticate")
    suspend fun authenticate(@Body request: AuthenticateRequest): VerificationResult
}

@Singleton
class RemoteVerificationService @Inject constructor() : IdentityVerificationService {

    // Using 127.0.0.1 for adb reverse port forwarding to physical device
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://127.0.0.1:3001/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(VerificationGatewayApi::class.java)

    override suspend fun verifyEvidence(evidenceToken: String): CredentialResult {
        return withContext(Dispatchers.IO) {
            try {
                api.verifyEvidence(VerifyEvidenceRequest(evidenceToken))
            } catch (e: Exception) {
                android.util.Log.e("NexusPayDEBUG", "verifyEvidence API failed", e)
                CredentialResult(
                    verified = false,
                    credentialId = "",
                    riskScore = 1.0f,
                    issuedAt = "",
                    status = "FAILED",
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }

    override suspend fun authenticate(credentialId: String, evidenceToken: String): VerificationResult {
        return withContext(Dispatchers.IO) {
            try {
                api.authenticate(AuthenticateRequest(credentialId, evidenceToken))
            } catch (e: Exception) {
                VerificationResult(
                    authenticated = false,
                    sessionId = "",
                    matchScore = 0.0f,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
}
