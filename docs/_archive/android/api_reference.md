---
title: "API Reference"
description: "Public and internal API boundary for the Nexus SDK."
---

The following classes and interfaces represent the official **Public API** surface for external integration. These are subject to the API Stability Policy and backward compatibility guarantees (post 1.0.0).

## NexusVerification

The primary entry point for launching the e-KYC flow.

<ResponseField name="start" type="function">
  `start(activity: ComponentActivity, apiKey: String, onResult: (NexusResult) -> Unit)`
  
  Launches the verification UI and flow.
</ResponseField>

<ResponseField name="verify" type="function">
  Synchronous verification (blocks current thread).
</ResponseField>

<ResponseField name="setFrame" type="function">
  Frame ingestion from CameraX for custom UI implementations.
</ResponseField>

## NexusResult

The unified data object returned upon verification completion.

<ResponseField name="decision" type="Enum">
  <Expandable title="Possible Values">
    - `ACCEPT`: Fully verified and trusted.
    - `RETRY`: Edge case or ambiguous result, user should try again.
    - `REJECT`: Malicious spoofing, deepfake, or injection detected.
    - `ERROR`: System, network, or hardware failure.
  </Expandable>
</ResponseField>

<ResponseField name="attestation" type="String">
  Encrypted JWT / JWS evidence token. Must be verified server-side.
</ResponseField>

<ResponseField name="riskScore" type="Float">
  Value from `0.0` (Safe) to `1.0` (High Risk).
</ResponseField>

<ResponseField name="gates" type="List<GateResult>">
  Detailed pipeline breakdown indicating which verification models passed or failed.
</ResponseField>


## Internal API (Private)

<Warning>
  **DO NOT USE**
  
  The following components are STRICTLY internal to the Nexus Engine. They are not exposed via the public SDK surface, and their structures may change at any time without notice.
</Warning>

<CardGroup cols={2}>
  <Card title="ExecutionSession" icon="microchip" />
  <Card title="CapabilityRegistry" icon="list-tree" />
  <Card title="CompilerCore" icon="code-branch" />
  <Card title="ExecutionGraph" icon="diagram-project" />
  <Card title="MemoryArena" icon="memory" />
</CardGroup>
