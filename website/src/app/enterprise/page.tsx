import { Shield, Server, FileCheck, LifeBuoy, Map, Cpu } from "lucide-react";

export default function EnterprisePage() {
  return (
    <div className="w-full">
      {/* Enterprise Header */}
      <section className="bg-[#0B111A] border-b border-white/5 py-24">
        <div className="max-w-5xl mx-auto px-6">
          <h1 className="text-4xl md:text-5xl font-extrabold mb-6">Enterprise Readiness</h1>
          <p className="text-xl text-white/60 max-w-3xl leading-relaxed">
            Designed for tier-1 financial institutions. NexusAI provides uncompromising security, regulatory compliance, and a zero-trust architecture right out of the box.
          </p>
        </div>
      </section>

      {/* Capabilities */}
      <section className="py-24 max-w-5xl mx-auto px-6">
        <div className="grid md:grid-cols-2 gap-12">
          
          <div className="flex space-x-4">
            <div className="mt-1 bg-primary/10 p-2.5 rounded-lg h-min">
              <Shield className="w-6 h-6 text-primary" />
            </div>
            <div>
              <h3 className="text-xl font-bold mb-2">Security Model</h3>
              <p className="text-white/60 text-sm leading-relaxed mb-4">
                We employ Ed25519 cryptographic signatures for all verification results. The binary is obfuscated using OLLVM, preventing static analysis, and implements Direct ByteBuffer memory isolation to thwart runtime Frida injection attempts.
              </p>
            </div>
          </div>

          <div className="flex space-x-4">
            <div className="mt-1 bg-accent/10 p-2.5 rounded-lg h-min">
              <Server className="w-6 h-6 text-accent" />
            </div>
            <div>
              <h3 className="text-xl font-bold mb-2">Deployment & Compliance</h3>
              <p className="text-white/60 text-sm leading-relaxed mb-4">
                100% On-Device execution guarantees compliance with UU PDP. Biometric data never leaves the device. The SDK is fully functional in offline environments or air-gapped internal networks.
              </p>
            </div>
          </div>

          <div className="flex space-x-4">
            <div className="mt-1 bg-primary/10 p-2.5 rounded-lg h-min">
              <Cpu className="w-6 h-6 text-primary" />
            </div>
            <div>
              <h3 className="text-xl font-bold mb-2">Compatibility</h3>
              <p className="text-white/60 text-sm leading-relaxed mb-4">
                Supports arm64-v8a architecture. Fully compatible with Android 8.0+ (API 26) and seamlessly integrates with both classic View-based XML layouts and Jetpack Compose via the standard Activity Result API.
              </p>
            </div>
          </div>

          <div className="flex space-x-4">
            <div className="mt-1 bg-accent/10 p-2.5 rounded-lg h-min">
              <FileCheck className="w-6 h-6 text-accent" />
            </div>
            <div>
              <h3 className="text-xl font-bold mb-2">Release Policy</h3>
              <p className="text-white/60 text-sm leading-relaxed mb-4">
                Semantic Versioning with guaranteed backward compatibility for Major versions (1.x.x). Pre-release API breaking changes are clearly documented in our Keep a Changelog compliant format.
              </p>
            </div>
          </div>

          <div className="flex space-x-4">
            <div className="mt-1 bg-primary/10 p-2.5 rounded-lg h-min">
              <LifeBuoy className="w-6 h-6 text-primary" />
            </div>
            <div>
              <h3 className="text-xl font-bold mb-2">Support SLA</h3>
              <p className="text-white/60 text-sm leading-relaxed mb-4">
                Enterprise contracts include 24/7 dedicated engineering support, direct access to the core C++ maintainers, and a 4-hour hotfix SLA for critical vulnerability disclosures (CVEs).
              </p>
            </div>
          </div>

          <div className="flex space-x-4">
            <div className="mt-1 bg-accent/10 p-2.5 rounded-lg h-min">
              <Map className="w-6 h-6 text-accent" />
            </div>
            <div>
              <h3 className="text-xl font-bold mb-2">Roadmap</h3>
              <p className="text-white/60 text-sm leading-relaxed mb-4">
                Q4 2026: Passive Liveness Expansion.<br />
                Q1 2027: Face Match Capability (`.nxp` package).<br />
                Q2 2027: OCR & NFC Passport Reading Integration.
              </p>
            </div>
          </div>

        </div>
      </section>

      {/* CTA */}
      <section className="bg-white/[0.02] border-t border-white/5 py-24 text-center">
        <h2 className="text-2xl font-bold mb-6">Ready to secure your institution?</h2>
        <button className="bg-primary text-[#070B12] px-8 py-3 rounded-lg font-bold hover:bg-primary/90 transition-colors">
          Contact Sales & Engineering
        </button>
      </section>
    </div>
  );
}
