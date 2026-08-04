import Link from "next/link";
import { ArrowLeft } from "lucide-react";

export default function ArchitecturePage() {
  return (
    <div className="w-full flex justify-center py-20 px-6">
      <main className="w-full max-w-[960px] relative">
        
        {/* Navigation & Header */}
        <div className="mb-16">
          <Link href="/" className="inline-flex items-center text-[#A1A1AA] hover:text-white transition-colors text-sm font-medium mb-8">
            <ArrowLeft className="w-4 h-4 mr-2" /> Back to Home
          </Link>
          <h1 className="text-4xl md:text-5xl font-semibold tracking-tight text-white mb-6">
            Nexus Architecture
          </h1>
          <p className="text-xl text-[#A1A1AA] leading-relaxed max-w-2xl">
            One runtime. Multiple capabilities. Zero-trust execution.
          </p>
        </div>

        {/* Technical Info Panel (Absolute on Desktop, Static on Mobile) */}
        <div className="md:absolute top-0 right-0 mb-12 md:mb-0 p-6 border border-border bg-surface rounded-xl font-mono text-[13px] text-[#A1A1AA] w-full md:w-64 space-y-4 shadow-xl">
          <div>
            <div className="text-white/40 uppercase tracking-widest text-[10px] mb-1">Last Updated</div>
            <div className="text-[#F8FAFC]">August 2026</div>
          </div>
          <div>
            <div className="text-white/40 uppercase tracking-widest text-[10px] mb-1">SDK Version</div>
            <div className="text-primary font-semibold">0.9.0</div>
          </div>
          <div>
            <div className="text-white/40 uppercase tracking-widest text-[10px] mb-1">Platform</div>
            <div className="text-[#F8FAFC]">Android (JNI/C++)</div>
          </div>
          <div>
            <div className="text-white/40 uppercase tracking-widest text-[10px] mb-1">Status</div>
            <div className="inline-flex items-center gap-1.5">
              <span className="w-1.5 h-1.5 rounded-full bg-[#A3E635]"></span>
              <span className="text-[#A3E635]">Developer Preview</span>
            </div>
          </div>
        </div>

        {/* Content (Whitepaper Style) */}
        <article className="prose prose-invert prose-lg max-w-none prose-headings:font-semibold prose-h2:text-2xl prose-h2:mt-16 prose-h2:mb-6 prose-p:text-[#A1A1AA] prose-p:leading-relaxed prose-hr:border-border prose-hr:my-16">
          
          <hr />

          <h2>Overview</h2>
          <p>
            Nexus is engineered to solve a fundamental problem in enterprise security: verifying identity without exposing biometric data to cloud infrastructure. By moving the entire verification pipeline—from frame ingestion to cryptographic attestation—directly onto the end-user's device, we eliminate network latency, reduce server costs, and guarantee privacy by design.
          </p>
          <p>
            The system is divided into a high-level Kotlin API and a high-performance C++ execution engine.
          </p>

          <hr />

          <h2>Execution Runtime</h2>
          <p>
            The core of Nexus is a custom C++ runtime that acts as the orchestrator for all biometric tasks. It manages memory allocation, threads, and the lifecycle of dynamically loaded capability plugins. By executing in native space via JNI, we bypass the JVM garbage collector entirely during critical inference paths, ensuring consistent sub-100ms latency regardless of device state.
          </p>

          <hr />

          <h2>Capability Registry</h2>
          <p>
            Instead of hardcoding models, Nexus uses a dynamic Capability Registry. Capabilities (like Face Liveness, Document OCR, or Voice Verification) are packaged as `.nxp` files. The runtime loads these capabilities into isolated sandboxes. This allows enterprise applications to deploy new verification methods via remote updates without requiring an App Store release or SDK upgrade.
          </p>

          <hr />

          <h2>Execution Session</h2>
          <p>
            Every verification attempt creates an ephemeral `ExecutionSession`. A session holds state only for the duration of the verification. It streams frames from the camera, runs the required capabilities in a directed acyclic graph (Execution Graph), aggregates the results, and then immediately signals a secure memory wipe upon completion.
          </p>

          <hr />

          <h2>Evidence Pipeline</h2>
          <p>
            A verification result is useless if it can be spoofed by a compromised device (e.g., via Frida or Magisk). The Evidence Pipeline is responsible for aggregating the telemetry, model outputs, and hardware integrity signals into a deterministic payload. This payload is not returned as plain text.
          </p>

          <hr />

          <h2>Cryptographic Boundary</h2>
          <p>
            Once the Evidence Pipeline generates the result, the data crosses the Cryptographic Boundary. The payload is signed using Ed25519 with a private key stored in the Android Keystore (backed by the hardware TEE). The resulting JSON Web Signature (JWS) is returned to the Kotlin layer. Your backend can then verify the signature against your application's public key, guaranteeing that the verification occurred inside the genuine Nexus runtime on a genuine device.
          </p>

          <hr />

          <h2>Memory Isolation & Secure Wipe</h2>
          <p>
            To comply with stringent data protection laws (like GDPR and UU PDP), biometric data must never persist. The runtime utilizes a custom `MemoryArena` that pre-allocates contiguous memory for all tensor operations. Upon session termination, `memset_s` is used to cryptographically wipe the arena before the memory is released back to the OS.
          </p>

          <hr />

          <h2>Why On-Device?</h2>
          <p>
            Cloud-based biometric verification introduces intolerable friction. It requires high-bandwidth connections to upload megabytes of video data, suffers from variable network latency, and exposes raw biometric PII to transit interception. On-device execution reduces verification time to milliseconds, works completely offline, and mathematically guarantees that your users' faces never leave their phones.
          </p>

        </article>

      </main>
    </div>
  );
}
