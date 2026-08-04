import { Download, FileCode2, CheckCircle2 } from "lucide-react";
import Link from "next/link";

export default function DownloadsPage() {
  return (
    <div className="max-w-5xl mx-auto px-6 py-20 w-full">
      <h1 className="text-4xl font-extrabold mb-4">Downloads</h1>
      <p className="text-white/60 mb-12 max-w-2xl text-lg">
        Get the latest stable or developer preview releases of the Nexus SDK for Android.
      </p>

      <div className="bg-[#0B111A] border border-white/10 rounded-2xl p-8 lg:p-10 relative overflow-hidden">
        <div className="absolute top-0 right-0 p-8 opacity-10">
          <Download className="w-48 h-48" />
        </div>
        
        <div className="relative z-10 flex flex-col md:flex-row justify-between md:items-center border-b border-white/10 pb-8 mb-8">
          <div>
            <div className="flex items-center space-x-3 mb-2">
              <span className="bg-primary/20 text-primary px-2.5 py-0.5 rounded-full text-xs font-semibold uppercase tracking-wider">
                Developer Preview
              </span>
              <h2 className="text-3xl font-bold">v0.9.0</h2>
            </div>
            <p className="text-white/50">Released on Aug 04, 2026</p>
          </div>
          <div className="mt-6 md:mt-0 flex gap-4">
            <Link href="/docs/release-notes" className="px-6 py-3 rounded-lg border border-white/10 hover:bg-white/5 font-medium transition-colors">
              Release Notes
            </Link>
            <button className="px-6 py-3 rounded-lg bg-primary text-[#070B12] hover:bg-primary/90 font-medium transition-colors flex items-center gap-2">
              <Download className="w-4 h-4" />
              Download SDK
            </button>
          </div>
        </div>

        <div className="grid md:grid-cols-2 gap-8 relative z-10">
          <div>
            <h3 className="text-lg font-semibold mb-4 text-white/80">Artifact Details</h3>
            <ul className="space-y-4">
              <li className="flex justify-between items-center text-sm border-b border-white/5 pb-2">
                <span className="text-white/50">Format</span>
                <span className="font-mono">Android AAR</span>
              </li>
              <li className="flex justify-between items-center text-sm border-b border-white/5 pb-2">
                <span className="text-white/50">Min SDK</span>
                <span className="font-mono">API 26 (Android 8.0)</span>
              </li>
              <li className="flex justify-between items-center text-sm border-b border-white/5 pb-2">
                <span className="text-white/50">Size</span>
                <span className="font-mono">~800 KB</span>
              </li>
            </ul>
          </div>
          <div>
            <h3 className="text-lg font-semibold mb-4 text-white/80">Integrity Check</h3>
            <div className="bg-[#070B12] rounded-lg p-4 border border-white/5 flex items-start space-x-3">
              <FileCode2 className="w-5 h-5 text-accent shrink-0 mt-0.5" />
              <div className="overflow-hidden">
                <span className="text-xs text-white/40 uppercase font-semibold mb-1 block">SHA256 Checksum</span>
                <code className="text-xs text-white/80 break-all select-all">
                  edc4810b5c29332fac36bec709abef9be12e121b71d46e4edade1d2dfde13a7d
                </code>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div className="mt-16 bg-white/[0.02] border border-white/5 rounded-xl p-6">
        <h3 className="flex items-center text-accent font-semibold mb-3">
          <CheckCircle2 className="w-5 h-5 mr-2" /> Installation via Gradle
        </h3>
        <p className="text-sm text-white/60 mb-4">Instead of downloading manually, you can include the local AAR in your project.</p>
        <pre className="bg-[#070B12] p-4 rounded-lg font-mono text-sm text-white/80 overflow-x-auto">
          <code>implementation(files("path/to/nexus-sdk-release.aar"))</code>
        </pre>
      </div>
    </div>
  );
}
