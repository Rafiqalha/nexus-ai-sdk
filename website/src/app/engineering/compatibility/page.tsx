export default function CompatibilityPage() {
  return (
    <div className="w-full">
      <div className="mb-16 flex items-start justify-between">
        <div>
          <h1 className="text-4xl md:text-5xl font-semibold tracking-tight text-white mb-4">
            Compatibility Matrix
          </h1>
          <p className="text-lg text-[#A1A1AA] leading-relaxed max-w-2xl">
            Supported architectures and integration environments.
          </p>
        </div>
        <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-md border border-[#A3E635]/30 bg-[#A3E635]/10 text-xs font-mono text-[#A3E635]">
          <span className="w-1.5 h-1.5 rounded-full bg-[#A3E635]"></span>
          Stable
        </div>
      </div>

      <div className="border border-border bg-surface rounded-xl overflow-hidden mt-8">
        <table className="w-full text-left border-collapse text-sm">
          <tbody>
            <tr className="border-b border-border hover:bg-white/5 transition-colors">
              <th className="py-4 px-6 font-medium text-white w-1/3">Android Minimum SDK</th>
              <td className="py-4 px-6 text-[#A1A1AA] font-mono">API 26 (Android 8.0)</td>
            </tr>
            <tr className="border-b border-border hover:bg-white/5 transition-colors">
              <th className="py-4 px-6 font-medium text-white">Target SDK</th>
              <td className="py-4 px-6 text-[#A1A1AA] font-mono">API 34 (Android 14)</td>
            </tr>
            <tr className="border-b border-border hover:bg-white/5 transition-colors">
              <th className="py-4 px-6 font-medium text-white">Supported ABIs</th>
              <td className="py-4 px-6 text-[#A1A1AA] font-mono">arm64-v8a</td>
            </tr>
            <tr className="border-b border-border hover:bg-white/5 transition-colors">
              <th className="py-4 px-6 font-medium text-white">Kotlin Version</th>
              <td className="py-4 px-6 text-[#A1A1AA] font-mono">&gt;= 1.9.0</td>
            </tr>
            <tr className="border-b border-border hover:bg-white/5 transition-colors">
              <th className="py-4 px-6 font-medium text-white">Java Version</th>
              <td className="py-4 px-6 text-[#A1A1AA] font-mono">Java 17</td>
            </tr>
            <tr className="border-b border-border hover:bg-white/5 transition-colors">
              <th className="py-4 px-6 font-medium text-white">Jetpack Compose</th>
              <td className="py-4 px-6 text-[#A1A1AA] font-mono">Supported (Provides Compose Wrapper)</td>
            </tr>
            <tr className="hover:bg-white/5 transition-colors">
              <th className="py-4 px-6 font-medium text-white">Camera Subsystem</th>
              <td className="py-4 px-6 text-[#A1A1AA] font-mono">CameraX 1.3+</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div className="mt-16 p-6 border border-white/10 bg-white/5 rounded-xl">
        <h3 className="text-white font-semibold mb-2">32-bit Architecture Support</h3>
        <p className="text-[#A1A1AA] text-sm leading-relaxed">
          NexusAI explicitly drops support for `armeabi-v7a` (32-bit ARM). To ensure the high performance required for deep neural networks, our ONNX execution engine is compiled exclusively for 64-bit architectures (`arm64-v8a`). Google Play has mandated 64-bit support since 2019.
        </p>
      </div>
    </div>
  );
}
