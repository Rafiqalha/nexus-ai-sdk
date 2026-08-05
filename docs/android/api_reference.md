# API Reference

## Public API Boundary
The following classes and interfaces represent the official **Public API** surface for external integration. These are subject to the API Stability Policy and backward compatibility guarantees (post 1.0.0).

### `NexusVerification`
The primary entry point for launching the e-KYC flow.
- `start(activity: ComponentActivity, apiKey: String, onResult: (NexusResult) -> Unit)`
- `verify(...)` -> Synchronous verification (blocks current thread)
- `setFrame(...)` -> Frame ingestion from CameraX

### `NexusResult`
The unified data object returned upon verification completion.
- `decision` (Enum: `ACCEPT`, `RETRY`, `REJECT`, `ERROR`)
- `attestation` (String: Encrypted JWT / JWS evidence token)
- `riskScore` (Float: 0.0 to 1.0)
- `gates` (`List<GateResult>`: Detailed pipeline breakdown)

### `Decision`
- `ACCEPT`: Fully verified and trusted.
- `RETRY`: Edge case or ambiguous result, user should try again.
- `REJECT`: Malicious spoofing, deepfake, or injection detected.
- `ERROR`: System, network, or hardware failure.

### `NexusConfig`
Configuration overrides for the runtime behavior.

---

## Internal API (Private)
> ⚠️ **DO NOT USE**
> The following components are STRICTLY internal to the Nexus Engine. They are not exposed via the public SDK surface, and their structures may change at any time without notice.

- `ExecutionSession`
- `CapabilityRegistry`
- `CompilerCore`
- `ExecutionGraph`
- `MemoryArena`
- `LivenessResult` (Legacy)
