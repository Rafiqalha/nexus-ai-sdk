"use client";

import Link from 'next/link';
import { 
  ChevronDown, Box, Shield, Cpu, ScanFace, FileText, Mic, Smartphone, Laptop, Wrench, ArrowRight,
  Activity, BookOpen, Download, Code2, ShieldCheck, Building, HelpCircle, FileTerminal, Network,
  Lock, Key, FileCode2, MessagesSquare, PlaySquare, Mail, GitBranch
} from 'lucide-react';

export default function Navbar() {
  return (
    <nav className="w-full border-b border-border bg-background relative z-50">
      <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between">
        <div className="flex items-center gap-8 h-full">
          <Link href="/" className="font-semibold text-lg tracking-tight">
            Nexus
          </Link>
          
          <div className="hidden md:flex items-center gap-6 text-sm text-white/50 h-full">
            
            {/* 1. Products Mega Menu */}
            <div className="group h-full flex items-center">
              <button className="flex items-center gap-1 hover:text-white transition-colors h-full outline-none">
                Products <ChevronDown className="w-3 h-3 group-hover:rotate-180 transition-transform duration-200" />
              </button>
              
              <div className="absolute top-16 left-0 w-full bg-[#070B12] border-b border-border shadow-2xl opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-200">
                <div className="max-w-7xl mx-auto p-8 flex gap-8">
                  <div className="flex-1 grid grid-cols-3 gap-8">
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Core SDK</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="/engineering/performance" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Cpu className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Execution Runtime</div>
                              <div className="text-xs text-white/40 mt-1">Native C++ processing engine</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="/engineering/security" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Shield className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Cryptographic Evidence</div>
                              <div className="text-xs text-white/40 mt-1">JWS signatures via Keystore</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="/engineering/security" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Box className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Memory Isolation</div>
                              <div className="text-xs text-white/40 mt-1">Zero-trust sandboxing</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Capabilities</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="#" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><ScanFace className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Face Verification</div>
                              <div className="text-xs text-white/40 mt-1">Passive liveness and matching</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="#" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><FileText className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Document OCR</div>
                              <div className="text-xs text-white/40 mt-1">On-device ID card extraction</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Platforms</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="/docs/android/integration_guide" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Smartphone className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Android</div>
                              <div className="text-xs text-white/40 mt-1">Native SDK for Kotlin/Java</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="#" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Laptop className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">WebAssembly</div>
                              <div className="text-xs text-white/40 mt-1">Browser-based execution</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* 2. Engineering Mega Menu */}
            <div className="group h-full flex items-center">
              <button className="flex items-center gap-1 hover:text-white transition-colors h-full outline-none">
                Engineering <ChevronDown className="w-3 h-3 group-hover:rotate-180 transition-transform duration-200" />
              </button>
              
              <div className="absolute top-16 left-0 w-full bg-[#070B12] border-b border-border shadow-2xl opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-200">
                <div className="max-w-7xl mx-auto p-8 flex gap-8">
                  <div className="flex-1 grid grid-cols-3 gap-8">
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Architecture</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="/architecture" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Network className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">System Overview</div>
                              <div className="text-xs text-white/40 mt-1">The execution pipeline</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="/engineering/security" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Lock className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Threat Model</div>
                              <div className="text-xs text-white/40 mt-1">Security assumptions</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Specs & Lifecycle</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="/engineering/performance" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Activity className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Performance Metrics</div>
                              <div className="text-xs text-white/40 mt-1">Latency and memory targets</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="/engineering/compatibility" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><FileTerminal className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Compatibility Matrix</div>
                              <div className="text-xs text-white/40 mt-1">Supported SDKs and platforms</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="/engineering/build" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Wrench className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Build System</div>
                              <div className="text-xs text-white/40 mt-1">Compilation targets</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Internal</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="/engineering/decisions" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><BookOpen className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Decision Records</div>
                              <div className="text-xs text-white/40 mt-1">Immutable architectural logs (ADRs)</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="/engineering/roadmap" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><ArrowRight className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Roadmap</div>
                              <div className="text-xs text-white/40 mt-1">Engineering directions</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* 3. Resources Mega Menu */}
            <div className="group h-full flex items-center">
              <button className="flex items-center gap-1 hover:text-white transition-colors h-full outline-none">
                Resources <ChevronDown className="w-3 h-3 group-hover:rotate-180 transition-transform duration-200" />
              </button>
              
              <div className="absolute top-16 left-0 w-full bg-[#070B12] border-b border-border shadow-2xl opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-200">
                <div className="max-w-7xl mx-auto p-8 flex gap-8">
                  <div className="flex-1 grid grid-cols-2 gap-8">
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Documentation</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="/docs/getting-started/installation" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><BookOpen className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Getting Started</div>
                              <div className="text-xs text-white/40 mt-1">Installation and quickstart</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="/docs/android/api_reference" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Code2 className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">API Reference</div>
                              <div className="text-xs text-white/40 mt-1">Comprehensive SDK endpoints</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Developer Tools</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="/downloads" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Download className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">Downloads</div>
                              <div className="text-xs text-white/40 mt-1">AARs and Capability packages</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <a href="https://github.com/Rafiqalha/nexus-ai-sdk" target="_blank" rel="noopener noreferrer" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><GitBranch className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium">GitHub Repository</div>
                              <div className="text-xs text-white/40 mt-1">Source code and examples</div>
                            </div>
                          </a>
                        </li>
                      </ul>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* 4. Enterprise Mega Menu */}
            <div className="group h-full flex items-center">
              <button className="flex items-center gap-1 hover:text-white transition-colors h-full outline-none">
                Enterprise <ChevronDown className="w-3 h-3 group-hover:rotate-180 transition-transform duration-200" />
              </button>
              
              <div className="absolute top-16 left-0 w-full bg-[#070B12] border-b border-border shadow-2xl opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-200">
                <div className="max-w-7xl mx-auto p-8 flex gap-8">
                  <div className="flex-1 grid grid-cols-4 gap-8">
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Industries</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="#" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Building className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Banking & Finance</div>
                              <div className="text-xs text-white/40 mt-1">eKYC and AML compliance</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="#" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><ShieldCheck className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Government & Identity</div>
                              <div className="text-xs text-white/40 mt-1">Citizen verification at scale</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Use Cases</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="#" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><ScanFace className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Customer Onboarding</div>
                              <div className="text-xs text-white/40 mt-1">Seamless identity proofing</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="#" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Lock className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Step-up Authentication</div>
                              <div className="text-xs text-white/40 mt-1">High-risk transaction approval</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Docs & Regulations</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="/docs/android/api_reference" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><BookOpen className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Enterprise Docs</div>
                              <div className="text-xs text-white/40 mt-1">Architecture and API Guides</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="/docs/security/compliance" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><FileText className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Compliance & Regs</div>
                              <div className="text-xs text-white/40 mt-1">GDPR, SOC2, and ISO standards</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                    <div>
                      <h3 className="text-xs font-semibold text-white/40 uppercase tracking-wider mb-6">Support & Contact</h3>
                      <ul className="space-y-6">
                        <li>
                          <Link href="mailto:enterprise@nexusai.com" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Mail className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Contact Sales</div>
                              <div className="text-xs text-white/40 mt-1">Talk to our solutions architects</div>
                            </div>
                          </Link>
                        </li>
                        <li>
                          <Link href="#" className="flex items-start gap-3 group/link">
                            <div className="p-1.5 rounded-md bg-white/5 border border-white/5 group-hover/link:border-white/20 transition-colors"><Activity className="w-4 h-4 text-white/70 group-hover/link:text-white" /></div>
                            <div>
                              <div className="text-white font-medium group-hover/link:text-primary transition-colors">Enterprise SLA</div>
                              <div className="text-xs text-white/40 mt-1">Dedicated support channels</div>
                            </div>
                          </Link>
                        </li>
                      </ul>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* 5. Dashboard Direct Link */}
            <Link href="/dashboard" className="h-full flex items-center gap-2 hover:text-white transition-colors outline-none text-cyan-400 font-medium">
              <Activity className="w-4 h-4" /> Observatory
            </Link>

          </div>
        </div>

        <div className="flex items-center gap-4">
          <button 
            onClick={() => document.dispatchEvent(new CustomEvent('openCmdK'))}
            className="hidden md:flex items-center justify-between w-64 px-3 py-1.5 text-sm text-white/30 bg-surface border border-border rounded-md hover:border-white/20 transition-colors"
          >
            <span>Search Documentation</span>
            <div className="flex items-center gap-1 font-mono text-xs">
              <span className="bg-white/10 px-1.5 py-0.5 rounded">⌘</span>
              <span className="bg-white/10 px-1.5 py-0.5 rounded">K</span>
            </div>
          </button>
        </div>
      </div>
    </nav>
  );
}
