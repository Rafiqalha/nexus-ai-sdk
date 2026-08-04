# Nexus SDK

![Version](https://img.shields.io/badge/version-v{version}-blue.svg)
![Status](https://img.shields.io/badge/status-Developer%20Preview-orange.svg)
![Platform](https://img.shields.io/badge/platform-Android-green.svg)
![C++](https://img.shields.io/badge/C%2B%2B-20-purple.svg)
![License](https://img.shields.io/badge/license-Apache%202.0-lightgrey.svg)

## 🌐 Live Demo & Documentation
[nexus-ai-sdk.vercel.app](https://nexus-ai-sdk.vercel.app/)

## Why Nexus
Next-generation biometric AI engine designed for enterprise integration.
* **7-line integration** (drop-in replacement)
* **Offline-first runtime** (no server roundtrips for extraction)
* **Native C++ engine** (hardware-accelerated via HAL/NNAPI)
* **Capability-based architecture** (Liveness, Moiré, Deepfake)
* **Enterprise release pipeline** (fully verified checksums)

## Architecture
```mermaid
graph TD
    A[App] --> B[NexusVerification]
    B --> C[Android SDK]
    C --> D[JNI Bridge]
    D --> E[Nexus Runtime]
    E --> F[Capability Packages .nxp]
    F --> G[NexusResult]
```

## Compatibility
| Component | Supported      |
| --------- | -------------- |
| Android   | 8.0+ (API 26+) |
| Kotlin    | 1.9+           |
| Java      | 17             |
| Gradle    | 8.x            |
| AGP       | 8.x            |
| ABI       | arm64-v8a      |
| CMake     | 3.22+          |

## API Stability Policy
- **0.x.x**: Developer Preview (API may change)
- **1.x.x**: Stable API (Backward compatibility guaranteed)
- **2.x.x**: Major breaking changes only

## Installation
Add the SDK to your `build.gradle.kts`:
```kotlin
implementation(files("android/sdk/nexus-sdk-release.aar"))
```

## Quick Start (7 lines)
```kotlin
NexusVerification.start(this, "nx_live_xxx") { result ->
    when (result.decision) {
        Decision.ACCEPT -> sendToBackend(result.attestation)
        Decision.RETRY -> showError("Verification failed")
        else -> showError(result.error?.message ?: "Unknown error")
    }
}
```

## Documentation
- [Integration Guide](docs/android/integration_guide.md)
- [API Reference](docs/android/api_reference.md)
- [Security](docs/android/security.md)
- [Migration Guide](docs/android/migration.md)

## Examples
See [examples/](examples/) for structured implementations.

## License
See [LICENSE](LICENSE).

## Support
Read [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md) for how to report issues or vulnerabilities.
