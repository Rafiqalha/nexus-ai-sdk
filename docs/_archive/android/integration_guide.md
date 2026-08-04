---
title: "Android Integration"
description: "How to integrate Nexus SDK into your Android banking application."
---

<Info>
  **Prerequisites:** 
  - Android Studio Iguana | 2023.2.1 or newer.
  - Min SDK Version: 26 (Android 8.0 Oreo).
  - Compile SDK Version: 34 (Android 14).
  - Kotlin: 1.9.0 or higher.
</Info>

## Installation

<Steps>
  <Step title="Add AAR Library">
    Copy the `nexus-sdk.aar` file (provided by the Nexus Engineering team) into your project's `app/libs/` directory.
  </Step>
  <Step title="Configure Gradle">
    Open your `app/build.gradle.kts` file and add the following dependency:
    ```kotlin
    dependencies {
        // Other dependencies...
        implementation(files("libs/nexus-sdk.aar"))
    }
    ```
  </Step>
  <Step title="Sync">
    Sync your project with Gradle files.
  </Step>
</Steps>

## Running KYC Liveness Verification

Nexus uses a unified, high-level API. You do not need to manually initialize the engine or manage the C++ lifecycle.

```kotlin
import id.nexusai.sdk.NexusVerification
import id.nexusai.sdk.NexusResult

class VerificationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Start the analysis session
        NexusVerification.start(this, "YOUR_API_KEY") { result ->
            when (result.decision) {
                NexusResult.Decision.ACCEPT -> {
                    // Liveness verified successfully
                    val attestationPayload = result.attestation // Send to backend
                    proceedToNextStep(attestationPayload)
                }
                NexusResult.Decision.RETRY -> {
                    // E.g., face not found, lighting too dark
                    promptUserToRetry(result.error?.message ?: "Please try again")
                }
                NexusResult.Decision.REJECT -> {
                    // Spoof detected or integrity failed
                    handleFailure(result.error?.code ?: "VERIFICATION_FAILED")
                }
                NexusResult.Decision.ERROR -> {
                    // Internal SDK error
                    logInternalError(result.error?.message)
                }
            }
        }
    }
}
```

## Security Best Practices

<Warning>
  **Do not trust client-side results completely**. Always send the `attestation` payload provided by `NexusResult` to your backend servers. 
</Warning>

Your backend server should then verify the `attestation` payload signature with Nexus' public keys to ensure the payload was not spoofed or intercepted on the client device. Do not expose the API key in client source code if possible; fetch it dynamically or obfuscate it.
