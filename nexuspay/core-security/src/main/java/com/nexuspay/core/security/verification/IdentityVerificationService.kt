package com.nexuspay.core.security.verification

data class CredentialResult(
    val verified: Boolean,
    val credentialId: String,
    val riskScore: Float,
    val issuedAt: String,
    val status: String,
    val error: String? = null
)

data class VerificationResult(
    val authenticated: Boolean,
    val sessionId: String,
    val matchScore: Float,
    val error: String? = null
)

interface IdentityVerificationService {
    
    /**
     * Verifies the cryptographic evidence token returned by the Native SDK and issues a Face Credential.
     */
    suspend fun verifyEvidence(evidenceToken: String): CredentialResult
    
    /**
     * Authenticates an active session against a previously issued Credential ID using fresh evidence.
     */
    suspend fun authenticate(credentialId: String, evidenceToken: String): VerificationResult
}
