export default function ArchitectureDecisionsPage() {
  return (
    <div className="w-full">
      <div className="mb-16 flex items-start justify-between">
        <div>
          <h1 className="text-4xl md:text-5xl font-semibold tracking-tight text-white mb-4">
            Architecture Decision Records
          </h1>
          <p className="text-lg text-[#A1A1AA] leading-relaxed max-w-2xl">
            Immutable logs of significant engineering decisions.
          </p>
        </div>
      </div>

      <div className="space-y-12">
        
        {/* ADR-001 */}
        <section className="border border-border bg-surface p-8 rounded-xl">
          <div className="flex items-center justify-between mb-8 pb-8 border-b border-white/10">
            <div>
              <div className="text-sm font-mono text-white/40 mb-2">ADR-001</div>
              <h2 className="text-2xl font-semibold text-white">Why Native C++</h2>
            </div>
            <div className="text-right font-mono text-sm">
              <div className="text-[#A3E635] mb-2">Accepted</div>
              <div className="text-white/40">2026-07-31</div>
            </div>
          </div>

          <div className="prose prose-invert max-w-none prose-p:text-[#A1A1AA] prose-p:text-sm prose-h3:text-lg prose-h3:text-white">
            <h3>Context</h3>
            <p>
              The Android SDK must perform continuous biometric inference (e.g., Liveness Detection) on live camera frames at 30 FPS. Processing these frames directly in the JVM (Kotlin/Java) introduces significant Garbage Collection (GC) pressure due to continuous memory allocations for byte arrays and tensors. Frequent GC pauses cause frame drops, reducing the accuracy of the liveness models.
            </p>

            <h3>Decision</h3>
            <p>
              We will implement the entire Execution Runtime in Native C++ (C++20). Camera frames will be passed from the Android `ImageAnalysis` use case across the JNI boundary using Zero-Copy `Direct ByteBuffer`. All tensor allocations, model executions (via ONNX Runtime), and cryptographic signing will occur exclusively within the native heap.
            </p>

            <h3>Consequences</h3>
            <p>
              <strong>Positive:</strong> We bypass the JVM GC entirely during active inference. Memory is deterministic. We can cryptographically wipe memory using `memset_s` which is impossible in managed languages. Latency drops below 100ms.
            </p>
            <p>
              <strong>Negative:</strong> Increased SDK complexity. We must maintain a robust JNI bridge and deal with Native Crash (SIGSEGV) debugging. Compilation times are longer due to CMake and NDK.
            </p>

            <h3>Alternatives Considered</h3>
            <p>
              <strong>Kotlin Native / Kotlin Multiplatform:</strong> Rejected due to immature C-interop at the time of evaluation and suboptimal ONNX Runtime bindings.
            </p>
            <p>
              <strong>Java Native Access (JNA):</strong> Rejected due to JNA overhead compared to raw JNI for real-time 30 FPS frame streaming.
            </p>
          </div>
        </section>

      </div>
    </div>
  );
}
