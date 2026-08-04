export default function SecurityPage() {
  return (
    <div className="w-full">
      <div className="mb-16 flex items-start justify-between">
        <div>
          <h1 className="text-4xl md:text-5xl font-semibold tracking-tight text-white mb-4">
            Security Model
          </h1>
          <p className="text-lg text-[#A1A1AA] leading-relaxed max-w-2xl">
            Zero-trust execution and strict cryptographic boundaries.
          </p>
        </div>
        <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-md border border-[#A3E635]/30 bg-[#A3E635]/10 text-xs font-mono text-[#A3E635]">
          <span className="w-1.5 h-1.5 rounded-full bg-[#A3E635]"></span>
          Stable
        </div>
      </div>

      <article className="prose prose-invert prose-lg max-w-none prose-headings:font-semibold prose-h2:text-2xl prose-h2:mt-16 prose-h2:mb-6 prose-p:text-[#A1A1AA] prose-p:leading-relaxed prose-hr:border-border prose-hr:my-16">
        
        <h2>Threat Model</h2>
        <p>
          Nexus assumes the host Android device is inherently hostile. The operating system may be compromised, the application memory may be inspected via tools like Frida, and the network transport may be intercepted. Our security model mitigates these vectors through deep native isolation and payload attestation.
        </p>

        <h2>Data Residency</h2>
        <p>
          The Nexus SDK guarantees 100% On-Device execution. No biometric frames, embeddings, or intermediate tensors are ever transmitted over the network. Network activity is strictly limited to fetching `.nxp` capability updates and telemetry reporting (if opted-in). This structural isolation makes Nexus natively compliant with GDPR, HIPAA, and strict local PDP regulations.
        </p>

        <h2>Memory Wipe</h2>
        <p>
          Memory allocated for biometric processing is considered highly sensitive. The Execution Runtime utilizes a dedicated contiguous `MemoryArena` for inference tasks. When a verification session ends, the arena is synchronously overwritten with zeros (`memset_s`) before the memory is released back to the OS allocator.
        </p>

        <h2>Offline Execution</h2>
        <p>
          Nexus does not require an active internet connection to perform biometric verification. The verification result is generated purely based on the mathematical output of the capability model acting on the camera frames.
        </p>

        <h2>Cryptographic Evidence</h2>
        <p>
          To prevent replay attacks and API mocking, every verification result is packaged into a JSON Web Token (JWT) / JSON Web Signature (JWS). The payload is signed using an Ed25519 private key securely generated and stored within the Android Hardware-Backed Keystore (TEE). The backend server validates this signature against the application's registered public key.
        </p>
      </article>

    </div>
  );
}
