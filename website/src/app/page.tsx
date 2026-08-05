import Link from "next/link";
import Image from "next/image";
import CopyButton from "@/components/CopyButton";
import InlineSnippet from "@/components/InlineSnippet";
import ArchitectureDiagram from "@/components/ArchitectureDiagram";
import { ArrowRight, Check, Cpu, ShieldCheck, Lock, Box, CloudOff, Layers, Code2, Mail } from "lucide-react";
import { BackgroundBeams } from "@/components/ui/BackgroundBeams";
import { Spotlight } from "@/components/ui/Spotlight";
import { HoverEffect } from "@/components/ui/HoverEffect";
import { GradientMesh } from "@/components/ui/GradientMesh";
import { BorderBeam } from "@/components/ui/BorderBeam";
import { TypewriterCode } from "@/components/ui/TypewriterCode";

export default function Home() {
  const integrationCode = `NexusVerification.start(
    activity = this,
    apiKey = "nx_live_xxx"
) { result ->
    if (result.decision == Decision.ACCEPT) {
        proceed(result.evidence)
    }
}`;

  return (
    <div className="flex flex-col items-center w-full relative bg-[#0B0E14] overflow-hidden">
      
      {/* HERO SECTION */}
      <section className="w-full relative min-h-[90vh] flex flex-col justify-center">
        
        {/* Layer 1: Background Beams (Very faint) */}
        <BackgroundBeams className="z-0" />
        
        {/* Layer 2: Spotlight (Top Left, Soft) */}
        <Spotlight className="z-10" />

        {/* Backed By Badge - Top Center */}
        <div className="absolute top-28 left-1/2 -translate-x-1/2 flex items-center gap-4 z-30 w-full justify-center pointer-events-none">
          <span className="text-[13px] font-bold text-white/40 uppercase tracking-[0.3em] mt-1">Backed By</span>
          <div className="flex items-center gap-3">
            <Image 
              src="/assets/Logo-UIN-Maulana-Malik-Ibrahim-Malang-removebg-preview.png" 
              alt="UIN Malang Logo" 
              width={80} 
              height={80} 
              className="object-contain opacity-90"
            />
            <span className="text-[13px] font-bold text-white/70 uppercase tracking-[0.3em] mt-1">UIN Malang</span>
          </div>
        </div>

        <div className="w-full max-w-[1400px] mx-auto px-6 py-32 md:py-48 flex flex-col lg:flex-row gap-16 items-center relative z-20 mt-10">
          
          {/* Layer 3: Headline & CTA */}
          <div className="flex-1 space-y-12 z-20">
            <h1 className="text-5xl md:text-7xl font-semibold tracking-tight leading-[1.1] relative">
              <span className="text-white drop-shadow-lg">On-device biometric verification</span>
              <br />
              <span className="text-[#A1A1AA]">for enterprise Android applications.</span>
            </h1>
            <p className="text-xl text-[#A1A1AA] max-w-lg leading-relaxed relative">
              Deploy privacy-first biometric verification with a single SDK.
            </p>
            <div className="flex items-center gap-6 pt-4 relative">
              <Link href="/docs/getting-started/installation" className="px-5 py-2.5 rounded-md bg-white text-black font-semibold hover:bg-primary transition-colors flex items-center gap-2">
                Get Started <ArrowRight className="w-4 h-4" />
              </Link>
              <Link href="/architecture" className="text-[#A1A1AA] hover:text-white font-medium transition-colors">
                View Architecture
              </Link>
            </div>
          </div>

          {/* Layer 4: Code Editor with Gradient Mesh (Google-style) */}
          <div className="lg:w-[550px] relative z-30">
            
            {/* Gradient Mesh — sits BEHIND the editor like Google's colorful blobs */}
            <GradientMesh className="absolute -inset-20 z-0" />

            {/* Editor with Rainbow BorderBeam */}
            <div className="relative z-10 rounded-xl overflow-visible shadow-[0_0_80px_rgba(17,197,191,0.15)]">
              {/* Rainbow Border Beam */}
              <BorderBeam size={250} duration={6} />
              
              <div className="rounded-xl bg-[#070B12] overflow-hidden border border-white/[0.06]">
                <div className="flex items-center px-4 py-3.5 border-b border-white/[0.06] bg-[#0B0E14] relative">
                  <div className="flex space-x-2">
                    <div className="w-3 h-3 rounded-full bg-white/10"></div>
                    <div className="w-3 h-3 rounded-full bg-white/10"></div>
                    <div className="w-3 h-3 rounded-full bg-white/10"></div>
                  </div>
                  <span className="ml-4 text-sm font-mono text-white/40">VerificationActivity.kt</span>
                  <div className="ml-auto">
                    <CopyButton text={integrationCode} />
                  </div>
                </div>
                {/* Live Typing Code */}
                <TypewriterCode />
              </div>
            </div>
          </div>

        </div>
      </section>

      <div className="w-full border-t border-border"></div>

      {/* ENTERPRISE METRICS */}
      <section className="w-full max-w-[1200px] mx-auto px-6 py-24 relative z-10 -mt-20">
        <div className="grid grid-cols-2 md:grid-cols-4 border border-border/40 divide-x divide-border/40 bg-[#0B0E14]/80 backdrop-blur-xl rounded-2xl shadow-2xl overflow-hidden relative">
          
          <div className="p-10 flex flex-col items-center md:items-start relative group transition-colors hover:bg-white/[0.02]">
            <div className="text-6xl md:text-7xl font-semibold tracking-tighter bg-clip-text text-transparent bg-gradient-to-b from-white to-white/30 mb-4">7</div>
            <div className="text-[11px] font-mono text-[#A1A1AA] uppercase tracking-widest flex items-center gap-2">
              <span className="w-1.5 h-1.5 rounded-full bg-primary/50"></span> Lines of Code
            </div>
          </div>

          <div className="p-10 flex flex-col items-center md:items-start relative group transition-colors hover:bg-white/[0.02]">
            <div className="text-6xl md:text-7xl font-semibold tracking-tighter bg-clip-text text-transparent bg-gradient-to-b from-white to-white/30 mb-4">100<span className="text-3xl text-white/30 font-light ml-1">%</span></div>
            <div className="text-[11px] font-mono text-[#A1A1AA] uppercase tracking-widest flex items-center gap-2">
              <span className="w-1.5 h-1.5 rounded-full bg-primary/50"></span> On-device
            </div>
          </div>

          <div className="p-10 flex flex-col items-center md:items-start relative group transition-colors border-t border-border/40 md:border-t-0">
            <div className="text-6xl md:text-7xl font-semibold tracking-tighter bg-clip-text text-transparent bg-gradient-to-b from-white to-white/30 mb-4">0</div>
            <div className="text-[11px] font-mono text-[#A1A1AA] uppercase tracking-widest flex items-center gap-2">
              <span className="w-1.5 h-1.5 rounded-full bg-primary/50"></span> Cloud Images
            </div>
          </div>

          <div className="p-10 flex flex-col items-center md:items-start relative group transition-colors border-t border-border/40 md:border-t-0">
            <div className="text-6xl md:text-7xl font-semibold tracking-tighter bg-clip-text text-transparent bg-gradient-to-b from-white to-white/30 mb-4 flex items-baseline">
              <span className="text-3xl text-white/30 font-light mr-1 tracking-normal">&lt;</span>100<span className="text-3xl text-white/30 font-light ml-2 tracking-normal">ms</span>
            </div>
            <div className="text-[11px] font-mono text-[#A1A1AA] uppercase tracking-widest flex items-center gap-2">
              <span className="w-1.5 h-1.5 rounded-full bg-[#F59E0B]/60"></span> Target Speed
            </div>
          </div>

        </div>
      </section>

      <div className="w-full border-t border-border"></div>

      {/* ARCHITECTURE (INTERACTIVE) */}
      <section className="w-full max-w-[1400px] mx-auto px-6 py-32 text-center">
        <h2 className="text-2xl font-semibold mb-16 text-white/40">Architecture</h2>
        <ArchitectureDiagram />
      </section>

      <div className="w-full border-t border-border"></div>

      {/* TRUSTED ENGINEERING */}
      <section className="w-full max-w-[1400px] mx-auto px-6 py-32 flex flex-col items-center">
        <div className="mb-16 text-center">
          <h2 className="text-3xl font-semibold mb-6">Trusted Engineering</h2>
          <p className="text-lg text-[#A1A1AA] leading-relaxed max-w-2xl mx-auto">
            Architected for highly regulated environments. Nexus provides zero-trust biometric verification natively within your application boundary.
          </p>
        </div>
        
        <div className="w-full">
          <HoverEffect items={[
            {
              title: "Native Runtime",
              description: "Built entirely in C/C++ for bare-metal performance. Bypasses the JVM overhead for instantaneous computer vision operations.",
              icon: <Cpu className="w-5 h-5 text-primary" />
            },
            {
              title: "On-device Verification",
              description: "100% of biometric extraction and matching happens locally. Your user's sensitive face vectors never touch an external network.",
              icon: <ShieldCheck className="w-5 h-5 text-primary" />
            },
            {
              title: "Cryptographic Evidence",
              description: "Returns a cryptographically signed payload proving liveness and identity, ready to be safely consumed by your backend.",
              icon: <Lock className="w-5 h-5 text-primary" />
            },
            {
              title: "Memory Isolation",
              description: "Executes within isolated memory arenas. Mitigates buffer overflows and unauthorized memory scraping by malicious actors.",
              icon: <Box className="w-5 h-5 text-primary" />
            },
            {
              title: "Zero Cloud Images",
              description: "We do not store, transit, or train on your users' facial images. The source image is purged from RAM instantly after verification.",
              icon: <CloudOff className="w-5 h-5 text-primary" />
            }
          ]} />
        </div>
      </section>

      <div className="w-full border-t border-border"></div>

      {/* DESIGN PRINCIPLES */}
      <section className="w-full relative overflow-hidden py-32">
        {/* Background: subtle radial glow */}
        <div className="absolute inset-0 bg-[radial-gradient(ellipse_80%_50%_at_50%_-20%,rgba(17,197,191,0.06),transparent_70%)] pointer-events-none"></div>
        
        <div className="max-w-[1400px] mx-auto px-6 relative z-10">
          <div className="text-center mb-20">
            <p className="text-[11px] font-mono text-primary/60 uppercase tracking-[0.2em] mb-4">Philosophy</p>
            <h2 className="text-3xl md:text-4xl font-semibold text-white mb-6">Design Principles</h2>
            <p className="text-lg text-[#A1A1AA] max-w-2xl mx-auto leading-relaxed">
              Every architectural decision in Nexus is guided by four non-negotiable principles.
            </p>
          </div>

          <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-6">
            {/* Principle 1 */}
            <div className="group relative rounded-2xl border border-border/50 bg-[#070B12] p-8 hover:border-primary/30 transition-all duration-500 overflow-hidden">
              <div className="absolute inset-0 bg-gradient-to-b from-primary/[0.03] to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-500"></div>
              <div className="relative z-10">
                <div className="w-12 h-12 rounded-xl bg-primary/5 border border-primary/10 flex items-center justify-center mb-6 group-hover:bg-primary/10 transition-colors">
                  <Layers className="w-5 h-5 text-primary/70" />
                </div>
                <h3 className="text-lg font-semibold text-white mb-3">Absorb Complexity</h3>
                <p className="text-sm text-[#A1A1AA] leading-relaxed">
                  The SDK handles JNI bridging, memory management, model loading, and cryptographic signing. Your integration is 7 lines.
                </p>
              </div>
            </div>

            {/* Principle 2 */}
            <div className="group relative rounded-2xl border border-border/50 bg-[#070B12] p-8 hover:border-primary/30 transition-all duration-500 overflow-hidden">
              <div className="absolute inset-0 bg-gradient-to-b from-primary/[0.03] to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-500"></div>
              <div className="relative z-10">
                <div className="w-12 h-12 rounded-xl bg-primary/5 border border-primary/10 flex items-center justify-center mb-6 group-hover:bg-primary/10 transition-colors">
                  <CloudOff className="w-5 h-5 text-primary/70" />
                </div>
                <h3 className="text-lg font-semibold text-white mb-3">Offline by Default</h3>
                <p className="text-sm text-[#A1A1AA] leading-relaxed">
                  Every operation runs locally. No network calls during verification. Works in airplane mode, underground, or air-gapped environments.
                </p>
              </div>
            </div>

            {/* Principle 3 */}
            <div className="group relative rounded-2xl border border-border/50 bg-[#070B12] p-8 hover:border-primary/30 transition-all duration-500 overflow-hidden">
              <div className="absolute inset-0 bg-gradient-to-b from-primary/[0.03] to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-500"></div>
              <div className="relative z-10">
                <div className="w-12 h-12 rounded-xl bg-primary/5 border border-primary/10 flex items-center justify-center mb-6 group-hover:bg-primary/10 transition-colors">
                  <ShieldCheck className="w-5 h-5 text-primary/70" />
                </div>
                <h3 className="text-lg font-semibold text-white mb-3">Security Before Convenience</h3>
                <p className="text-sm text-[#A1A1AA] leading-relaxed">
                  Memory arenas are guard-page protected. Models are hash-verified. Evidence is cryptographically signed. No shortcuts.
                </p>
              </div>
            </div>

            {/* Principle 4 */}
            <div className="group relative rounded-2xl border border-border/50 bg-[#070B12] p-8 hover:border-primary/30 transition-all duration-500 overflow-hidden">
              <div className="absolute inset-0 bg-gradient-to-b from-primary/[0.03] to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-500"></div>
              <div className="relative z-10">
                <div className="w-12 h-12 rounded-xl bg-primary/5 border border-primary/10 flex items-center justify-center mb-6 group-hover:bg-primary/10 transition-colors">
                  <Code2 className="w-5 h-5 text-primary/70" />
                </div>
                <h3 className="text-lg font-semibold text-white mb-3">Developer Experience First</h3>
                <p className="text-sm text-[#A1A1AA] leading-relaxed">
                  Single Gradle dependency. One callback. Typed result objects. Comprehensive error codes. Built for engineers who read source code.
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <div className="w-full border-t border-border"></div>

      {/* FINAL CTA — Google + Aceternity style */}
      <section className="w-full relative overflow-hidden py-32 md:py-40">
        {/* Multi-layer background */}
        <div className="absolute inset-0 bg-[radial-gradient(ellipse_60%_60%_at_50%_50%,rgba(17,197,191,0.08),transparent_70%)] pointer-events-none"></div>
        <div className="absolute inset-0 bg-[linear-gradient(to_right,#4f4f4f12_1px,transparent_1px),linear-gradient(to_bottom,#4f4f4f12_1px,transparent_1px)] bg-[size:32px_32px] pointer-events-none"></div>
        
        <div className="max-w-[800px] mx-auto px-6 text-center relative z-10">
          <p className="text-[11px] font-mono text-primary/60 uppercase tracking-[0.2em] mb-6">Get Started</p>
          <h2 className="text-4xl md:text-5xl font-semibold text-white mb-6 tracking-tight">
            Ready to deploy?
          </h2>
          <p className="text-lg text-[#A1A1AA] leading-relaxed mb-12 max-w-xl mx-auto">
            Add Nexus to your Android project in under 5 minutes. One Gradle dependency. One callback. Zero cloud images.
          </p>

          {/* Rainbow CTA Button */}
          <div className="flex flex-col sm:flex-row items-center justify-center gap-5 mb-16">
            <Link href="/docs/getting-started/installation" className="group relative inline-flex items-center justify-center rounded-xl overflow-hidden p-[1.5px]">
              {/* Rainbow border — uses mask-composite so it only shows on the 1.5px border edge */}
              <div
                className="absolute inset-0 animate-spin-slow"
                style={{
                  background: "conic-gradient(from 0deg, #11C5BF, #7C5CFF, #EC4899, #F59E0B, #A3E635, #11C5BF)",
                }}
              ></div>
              <div className="relative px-8 py-3.5 rounded-[10px] bg-[#0B0E14] flex items-center gap-3 text-white font-semibold group-hover:bg-[#070B12] transition-colors">
                Get Started
                <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
              </div>
            </Link>
            <Link href="mailto:enterprise@nexusai.com" className="px-8 py-3.5 rounded-xl border border-border/50 text-[#A1A1AA] hover:text-white hover:border-white/20 font-medium transition-all duration-300 flex items-center gap-3">
              <Mail className="w-4 h-4" />
              Contact Sales
            </Link>
          </div>

          {/* Quick install snippet */}
          <InlineSnippet />
        </div>
      </section>

      <div className="w-full border-t border-border"></div>

      {/* DEMO VIDEO SECTION */}
      <section className="w-full max-w-[1200px] mx-auto px-6 py-24 flex flex-col items-center relative z-10">
        <div className="text-center mb-12">
          <h2 className="text-3xl md:text-4xl font-semibold text-white mb-4 tracking-tight">
            See Nexus in Action
          </h2>
          <p className="text-lg text-[#A1A1AA] leading-relaxed max-w-xl mx-auto">
            Experience the instantaneous speed of on-device biometric verification. Zero network latency, absolute privacy.
          </p>
        </div>
        <div className="w-full relative rounded-2xl overflow-hidden border border-white/10 shadow-2xl bg-[#0B0E14] ring-1 ring-white/5">
          <video 
            src="/assets/demo-video.mp4" 
            controls 
            autoPlay 
            muted 
            loop 
            playsInline 
            className="w-full h-auto aspect-video object-contain bg-black"
          />
        </div>
      </section>

      <div className="w-full border-t border-border"></div>

      {/* FOOTER */}
      <footer className="w-full border-t border-border">
        <div className="max-w-[1400px] mx-auto px-6 pt-16 pb-8">

          {/* Top: Logo + Link Columns */}
          <div className="grid grid-cols-2 md:grid-cols-6 gap-12 mb-16">

            {/* Brand Column */}
            <div className="col-span-2 md:col-span-1 flex flex-col gap-8">
              <Link href="/" className="text-white font-semibold text-lg tracking-tight flex items-center gap-2">
                <span className="w-6 h-6 rounded bg-primary/20 border border-primary/30 flex items-center justify-center text-xs font-bold text-primary">N</span>
                Nexus AI
              </Link>
              <div className="flex items-center gap-2 text-sm text-[#A3E635]">
                <span className="w-2 h-2 rounded-full bg-[#A3E635] animate-pulse"></span>
                All systems normal
              </div>
            </div>

            {/* Products */}
            <div className="flex flex-col gap-4">
              <h4 className="text-[11px] font-mono text-white/40 uppercase tracking-widest mb-1">Products</h4>
              <Link href="/docs/getting-started/installation" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Android SDK</Link>
              <Link href="/engineering" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Runtime Engine</Link>
              <Link href="/architecture" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Architecture</Link>
              <Link href="/engineering/performance" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Performance</Link>
            </div>

            {/* Resources */}
            <div className="flex flex-col gap-4">
              <h4 className="text-[11px] font-mono text-white/40 uppercase tracking-widest mb-1">Resources</h4>
              <Link href="/docs/getting-started/installation" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Getting Started</Link>
              <Link href="/docs/android/api_reference" className="text-sm text-[#94A3B8] hover:text-white transition-colors">API Reference</Link>
              <Link href="/docs/getting-started/configuration" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Configuration</Link>
              <Link href="/docs/android/migration" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Migration Guide</Link>
            </div>

            {/* Engineering */}
            <div className="flex flex-col gap-4">
              <h4 className="text-[11px] font-mono text-white/40 uppercase tracking-widest mb-1">Engineering</h4>
              <Link href="/engineering/security" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Security</Link>
              <Link href="/engineering/compatibility" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Compatibility</Link>
              <Link href="/engineering/build-system" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Build System</Link>
              <Link href="/engineering/adr" className="text-sm text-[#94A3B8] hover:text-white transition-colors">ADRs</Link>
            </div>

            {/* Company */}
            <div className="flex flex-col gap-4">
              <h4 className="text-[11px] font-mono text-white/40 uppercase tracking-widest mb-1">Company</h4>
              <a href="mailto:enterprise@nexusai.com" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Contact Sales</a>
              <a href="https://github.com/Rafiqalha/nexus-ai-sdk" target="_blank" rel="noopener noreferrer" className="text-sm text-[#94A3B8] hover:text-white transition-colors">GitHub</a>
              <Link href="/docs/release_checklist" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Changelog</Link>
            </div>

            {/* Legal */}
            <div className="flex flex-col gap-4">
              <h4 className="text-[11px] font-mono text-white/40 uppercase tracking-widest mb-1">Legal</h4>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Privacy Policy</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Terms of Service</Link>
              <Link href="/docs/security/threat_model" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Security</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-white transition-colors">Responsible Disclosure</Link>
            </div>

          </div>

          {/* Bottom Bar */}
          <div className="border-t border-border/50 pt-8 flex flex-col md:flex-row items-center justify-between gap-4">
            <div className="flex items-center gap-4">
              <span className="text-xs text-white/30 font-mono">SDK v0.9.0</span>
              <span className="text-xs text-white/20">·</span>
              <span className="text-xs text-white/30">© {new Date().getFullYear()} Nexus AI. All rights reserved.</span>
            </div>
            <div className="flex items-center gap-5">
              {/* GitHub */}
              <a href="https://github.com/Rafiqalha/nexus-ai-sdk" target="_blank" rel="noopener noreferrer" className="text-white/30 hover:text-white transition-colors">
                <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 24 24"><path d="M12 0C5.37 0 0 5.37 0 12c0 5.31 3.435 9.795 8.205 11.385.6.105.825-.255.825-.57 0-.285-.015-1.23-.015-2.235-3.015.555-3.795-.735-4.035-1.41-.135-.345-.72-1.41-1.23-1.695-.42-.225-1.02-.78-.015-.795.945-.015 1.62.87 1.845 1.23 1.08 1.815 2.805 1.305 3.495.99.105-.78.42-1.305.765-1.605-2.67-.3-5.46-1.335-5.46-5.925 0-1.305.465-2.385 1.23-3.225-.12-.3-.54-1.53.12-3.18 0 0 1.005-.315 3.3 1.23.96-.27 1.98-.405 3-.405s2.04.135 3 .405c2.295-1.56 3.3-1.23 3.3-1.23.66 1.65.24 2.88.12 3.18.765.84 1.23 1.905 1.23 3.225 0 4.605-2.805 5.625-5.475 5.925.435.375.81 1.095.81 2.22 0 1.605-.015 2.895-.015 3.3 0 .315.225.69.825.57A12.02 12.02 0 0024 12c0-6.63-5.37-12-12-12z"/></svg>
              </a>
              {/* X / Twitter */}
              <a href="#" className="text-white/30 hover:text-white transition-colors">
                <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 24 24"><path d="M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-5.214-6.817L4.99 21.75H1.68l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z"/></svg>
              </a>
              {/* LinkedIn */}
              <a href="#" className="text-white/30 hover:text-white transition-colors">
                <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 24 24"><path d="M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.351V9h3.414v1.561h.046c.477-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286zM5.337 7.433a2.062 2.062 0 01-2.063-2.065 2.064 2.064 0 112.063 2.065zm1.782 13.019H3.555V9h3.564v11.452zM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.227.792 24 1.771 24h20.451C23.2 24 24 23.227 24 22.271V1.729C24 .774 23.2 0 22.222 0h.003z"/></svg>
              </a>
            </div>
          </div>

        </div>
      </footer>
    </div>
  );
}


