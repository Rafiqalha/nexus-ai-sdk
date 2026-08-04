export default function PerformancePage() {
  return (
    <div className="w-full">
      <div className="mb-16 flex items-start justify-between">
        <div>
          <h1 className="text-4xl md:text-5xl font-semibold tracking-tight text-white mb-4">
            Performance Targets
          </h1>
          <p className="text-lg text-[#A1A1AA] leading-relaxed max-w-2xl">
            Hard constraints for the Nexus Execution Runtime.
          </p>
        </div>
        <div className="inline-flex flex-col items-end justify-center">
          <span className="text-[10px] uppercase tracking-widest text-white/40 font-mono bg-white/[0.03] px-3 py-1.5 rounded-full border border-white/[0.05]">
            Measured on Pixel 8 (v0.9.0)
          </span>
        </div>
      </div>

      <div className="grid gap-6">
        <div className="flex items-center justify-between p-6 border border-border bg-surface rounded-xl">
          <div>
            <h3 className="text-lg font-semibold text-white mb-1">Cold Start</h3>
            <p className="text-sm text-[#A1A1AA]">Initial runtime boot and JNI binding</p>
          </div>
          <div className="text-3xl font-mono text-primary font-semibold">&lt;20 ms</div>
        </div>

        <div className="flex items-center justify-between p-6 border border-border bg-surface rounded-xl">
          <div>
            <h3 className="text-lg font-semibold text-white mb-1">Warm Start</h3>
            <p className="text-sm text-[#A1A1AA]">Subsequent session instantiation</p>
          </div>
          <div className="text-3xl font-mono text-primary font-semibold">&lt;5 ms</div>
        </div>

        <div className="flex items-center justify-between p-6 border border-border bg-surface rounded-xl">
          <div>
            <h3 className="text-lg font-semibold text-white mb-1">Peak Memory</h3>
            <p className="text-sm text-[#A1A1AA]">Maximum arena allocation for Vision tasks</p>
          </div>
          <div className="text-3xl font-mono text-primary font-semibold">&lt;24 MB</div>
        </div>

        <div className="flex items-center justify-between p-6 border border-border bg-surface rounded-xl">
          <div>
            <h3 className="text-lg font-semibold text-white mb-1">SDK Size</h3>
            <p className="text-sm text-[#A1A1AA]">Impact on final APK size (AAR footprint)</p>
          </div>
          <div className="text-3xl font-mono text-primary font-semibold">3.1 MB</div>
        </div>

        <div className="flex items-center justify-between p-6 border border-border bg-surface rounded-xl">
          <div>
            <h3 className="text-lg font-semibold text-white mb-1">Target Verification</h3>
            <p className="text-sm text-[#A1A1AA]">Full pipeline latency (frame ingestion to JWS)</p>
          </div>
          <div className="text-3xl font-mono text-primary font-semibold">&lt;100 ms</div>
        </div>
      </div>

      <div className="mt-16 p-6 border border-white/10 bg-white/5 rounded-xl">
        <h3 className="text-white font-semibold mb-2">Notice regarding Target Metrics</h3>
        <p className="text-[#A1A1AA] text-sm leading-relaxed">
          The metrics listed above are engineering targets for the 1.0 Stable release. While internal testing on flagship Android devices (Pixel 8, Galaxy S24) consistently achieves these numbers, performance on low-end devices or diverse hardware architectures may vary during the Developer Preview phase. Final benchmarks will be published upon General Availability.
        </p>
      </div>

    </div>
  );
}
