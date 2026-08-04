export default function EngineeringOverviewPage() {
  return (
    <div className="w-full">
      <div className="mb-16 flex items-start justify-between">
        <div>
          <h1 className="text-4xl md:text-5xl font-semibold tracking-tight text-white mb-4">
            Engineering Overview
          </h1>
          <p className="text-lg text-[#A1A1AA] leading-relaxed max-w-2xl">
            The core philosophy and architectural principles behind NexusAI.
          </p>
        </div>
        <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-md border border-[#A3E635]/30 bg-[#A3E635]/10 text-xs font-mono text-[#A3E635]">
          <span className="w-1.5 h-1.5 rounded-full bg-[#A3E635]"></span>
          Stable
        </div>
      </div>

      <article className="prose prose-invert prose-lg max-w-none prose-headings:font-semibold prose-h2:text-2xl prose-h2:mt-16 prose-h2:mb-6 prose-p:text-[#A1A1AA] prose-p:leading-relaxed prose-hr:border-border prose-hr:my-16">
        
        <h2>Engineering Principles</h2>
        <p>
          At NexusAI, we do not believe in magic. AI infrastructure for enterprise security requires deterministic behavior, rigorous memory management, and absolute zero-trust execution.
        </p>

        <div className="grid md:grid-cols-2 gap-8 not-prose mt-8">
          <div className="p-6 border border-border bg-surface rounded-xl">
            <h3 className="text-white font-semibold mb-3">On-device First</h3>
            <p className="text-[#A1A1AA] text-sm leading-relaxed">
              We run heavy ONNX inference models entirely on the user's device. No cloud fallback. This mathematically eliminates transit interception risks and bandwidth latency.
            </p>
          </div>
          
          <div className="p-6 border border-border bg-surface rounded-xl">
            <h3 className="text-white font-semibold mb-3">Minimal API Surface</h3>
            <p className="text-[#A1A1AA] text-sm leading-relaxed">
              Our public Android interface consists of a single 7-line function block. Complexity is absorbed by our C++ runtime, not pushed to the implementing developer.
            </p>
          </div>

          <div className="p-6 border border-border bg-surface rounded-xl">
            <h3 className="text-white font-semibold mb-3">Deterministic Runtime</h3>
            <p className="text-[#A1A1AA] text-sm leading-relaxed">
              Execution graphs are pre-compiled and statically verified. There is no dynamic branching during active biometric sessions that could leak information via timing attacks.
            </p>
          </div>

          <div className="p-6 border border-border bg-surface rounded-xl">
            <h3 className="text-white font-semibold mb-3">Native Performance</h3>
            <p className="text-[#A1A1AA] text-sm leading-relaxed">
              By crossing the JNI boundary via Zero-Copy Direct ByteBuffers and executing in C++, we bypass JVM Garbage Collection pauses entirely.
            </p>
          </div>

          <div className="p-6 border border-border bg-surface rounded-xl">
            <h3 className="text-white font-semibold mb-3">Capability Isolation</h3>
            <p className="text-[#A1A1AA] text-sm leading-relaxed">
              Plugins (Liveness, OCR, Face Match) run in isolated memory sandboxes. A vulnerability in one capability cannot compromise the memory space of another.
            </p>
          </div>

          <div className="p-6 border border-border bg-surface rounded-xl">
            <h3 className="text-white font-semibold mb-3">Cryptographic Trust</h3>
            <p className="text-[#A1A1AA] text-sm leading-relaxed">
              Outputs are worthless unless they are mathematically provable. All execution telemetry and results are signed using Ed25519 within the hardware TEE boundary before leaving the runtime.
            </p>
          </div>
        </div>

      </article>
    </div>
  );
}
