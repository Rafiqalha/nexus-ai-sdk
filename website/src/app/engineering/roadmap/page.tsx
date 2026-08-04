export default function RoadmapPage() {
  return (
    <div className="w-full">
      <div className="mb-16 flex items-start justify-between">
        <div>
          <h1 className="text-4xl md:text-5xl font-semibold tracking-tight text-white mb-4">
            Engineering Roadmap
          </h1>
          <p className="text-lg text-[#A1A1AA] leading-relaxed max-w-2xl">
            The technical direction of the Nexus platform.
          </p>
        </div>
      </div>

      <div className="space-y-12">
        <section>
          <h2 className="text-xl font-semibold text-white mb-6 border-b border-border pb-4">Core SDK & Runtime</h2>
          <ul className="space-y-4">
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">Migrate build system to Bazel for deterministic C++ builds</span>
              <span className="text-xs font-mono text-white/30 px-2 py-1 rounded bg-white/5">Q4 2026</span>
            </li>
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">Implement Hardware Keystore backed key rotation</span>
              <span className="text-xs font-mono text-white/30 px-2 py-1 rounded bg-white/5">Q1 2027</span>
            </li>
          </ul>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-white mb-6 border-b border-border pb-4">Capability Packages</h2>
          <ul className="space-y-4">
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">On-device Document OCR (Identity Cards)</span>
              <span className="text-xs font-mono text-primary px-2 py-1 rounded border border-primary/20 bg-primary/10">In Progress</span>
            </li>
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">Passive Face Liveness v2 (Anti-spoofing)</span>
              <span className="text-xs font-mono text-white/30 px-2 py-1 rounded bg-white/5">Q4 2026</span>
            </li>
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">Voice Biometrics capability (.nxp)</span>
              <span className="text-xs font-mono text-white/30 px-2 py-1 rounded bg-white/5">Q2 2027</span>
            </li>
          </ul>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-white mb-6 border-b border-border pb-4">Platforms</h2>
          <ul className="space-y-4">
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">Android (Kotlin / Java / C++)</span>
              <span className="text-xs font-mono text-[#A3E635] px-2 py-1 rounded border border-[#A3E635]/20 bg-[#A3E635]/10">Stable</span>
            </li>
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">iOS (Swift / Objective-C++)</span>
              <span className="text-xs font-mono text-white/30 px-2 py-1 rounded bg-white/5">Q4 2026</span>
            </li>
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">WebAssembly (Browser-based verification)</span>
              <span className="text-xs font-mono text-white/30 px-2 py-1 rounded bg-white/5">Q2 2027</span>
            </li>
            <li className="flex items-center justify-between p-4 border border-border bg-surface rounded-lg">
              <span className="text-[#A1A1AA]">Embedded Linux / RTOS</span>
              <span className="text-xs font-mono text-white/30 px-2 py-1 rounded bg-white/5">Research</span>
            </li>
          </ul>
        </section>
      </div>

    </div>
  );
}
