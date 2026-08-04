package com.nexuspay.core.security.verification

import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalVerificationService @Inject constructor() : IdentityVerificationService {

    override suspend fun verifyEvidence(evidenceToken: String): CredentialResult {
        delay(1200)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        val shortUuid = UUID.randomUUID().toString().substring(0, 8).uppercase()
        val credentialId = "CRD-$shortUuid"

        return if (evidenceToken.isNotBlank()) {
            CredentialResult(
                verified = true,
                credentialId = credentialId,
                riskScore = 0.01f,
                issuedAt = dateFormat.format(Date()),
                status = "ACTIVE"
            )
        } else {
            CredentialResult(
                verified = false,
                credentialId = "",
                riskScore = 1.0f,
                issuedAt = "",
                status = "REJECTED",
                error = "Evidence verification failed"
            )
        }
    }

    override suspend fun authenticate(credentialId: String, evidenceToken: String): VerificationResult {
        delay(1500)

        val isValid = evidenceToken.isNotBlank() && credentialId.startsWith("CRD-")
        if (!isValid) {
            return VerificationResult(
                authenticated = false,
                sessionId = "",
                matchScore = 0f,
                error = "Authentication failed"
            )
        }

        return VerificationResult(
            authenticated = true,
            sessionId = "sess_mock_${System.currentTimeMillis()}",
            matchScore = 0.9982f
        )
    }
}
