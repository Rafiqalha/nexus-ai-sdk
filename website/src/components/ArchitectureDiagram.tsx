"use client";

import { useState } from "react";
import { ArrowDown, Smartphone, Code2, Cpu, Box, Lock, Server, ShieldCheck, Activity, Zap, Database, FileKey, Layers, Timer, MemoryStick, Binary } from "lucide-react";

const NODES = [
  { 
    id: "android", 
    title: "Android App", 
    desc: "Captures biometric frames via CameraX. No PII leaves the device.",
    icon: Smartphone,
    meta: { layer: "Presentation", security: "Untrusted", api: "CameraX 1.3+", minSdk: "API 24" },
    code: `val preview = Preview.Builder().build()
val imageCapture = ImageCapture.Builder()
    .setTargetRotation(rotation)
    .build()

cameraProvider.bindToLifecycle(
    this, selector, preview, imageCapture
)

NexusVerification.start(
    activity = this,
    apiKey = "nx_live_xxx"
) { result ->
    when (result.decision) {
        Decision.ACCEPT -> proceed(result.evidence)
        Decision.REJECT -> showRetry()
    }
}`,
    dataFlow: ["Camera Frame (YUV_420)", "→ SDK Boundary"],
    threats: ["Root detection bypass", "Frame injection via Xposed"],
    mitigations: ["SafetyNet attestation", "Frame integrity hash"]
  },
  { 
    id: "sdk", 
    title: "SDK Boundary", 
    desc: "Kotlin-to-C++ JNI bridge. Zero-copy memory handoff via DirectByteBuffer.",
    icon: Code2,
    meta: { layer: "JNI Bridge", footprint: "~12 KB", abi: "arm64-v8a, x86_64", binding: "Zero-copy" },
    code: `// Auto-generated JNI binding
@Keep
external fun nativeCreateSession(
    config: ByteBuffer
): Long

@Keep
external fun nativeVerify(
    sessionHandle: Long,
    frameBuffer: ByteBuffer,
    width: Int, height: Int
): ByteArray

// Cleanup
@Keep
external fun nativeDestroySession(
    sessionHandle: Long
)`,
    dataFlow: ["DirectByteBuffer (no copy)", "→ Native Runtime"],
    threats: ["JNI type confusion", "Buffer overflow via malformed input"],
    mitigations: ["Input validation at boundary", "Buffer size assertions"]
  },
  { 
    id: "runtime", 
    title: "Native Runtime", 
    desc: "C++20 execution engine. Allocates isolated memory arenas per session.",
    icon: Cpu,
    meta: { language: "C++20", memory: "Arena Isolation", allocator: "Custom Pool", threadModel: "Per-session" },
    code: `// NexusEngineImpl.cpp
auto session = engine->createSession(config);

// Allocate isolated arena (18MB cap)
auto arena = MemoryArena::create({
    .maxBytes = 18 * 1024 * 1024,
    .guard    = GuardPage::BOTH,
    .zeroOnFree = true
});

session->bindArena(std::move(arena));

// Execute capability graph
auto graph = ExecutionGraph::compile(
    session->capabilities()
);
auto result = graph->execute(frame);`,
    dataFlow: ["Validated frame", "→ Capability Nodes"],
    threats: ["Buffer overflow in native code", "Memory scraping"],
    mitigations: ["Guard pages on arena bounds", "Zero-on-free policy"]
  },
  { 
    id: "capability", 
    title: "Capability Node", 
    desc: "Executes hash-verified ML models (Liveness, Face Quality, OCR).",
    icon: Box,
    meta: { execution: "TFLite + NNAPI", integrity: "SHA-256 verified", models: "3 (Liveness, Quality, OCR)", latency: "<60ms per node" },
    code: `// CapabilityNode.cpp
bool CapabilityNode::execute(const Frame& frame) {
    // Verify model integrity before load
    auto hash = SHA256::digest(modelBlob);
    if (hash != expectedHash) {
        return Status::INTEGRITY_FAILURE;
    }

    auto interpreter = TFLiteRuntime::load(
        modelBlob, {.delegates = {NNAPI, GPU}}
    );
    
    interpreter->setInput(0, frame.data());
    interpreter->invoke();

    float score = interpreter->output(0);
    return score >= threshold
        ? Status::PASS : Status::FAIL;
}`,
    dataFlow: ["Frame tensor", "→ Evidence Pipeline"],
    threats: ["Model substitution attack", "Adversarial input"],
    mitigations: ["SHA-256 model verification", "Input normalization bounds"]
  },
  { 
    id: "evidence", 
    title: "Evidence Pipeline", 
    desc: "Cryptographically signs the execution result into a JWS token.",
    icon: Lock,
    meta: { cryptography: "Ed25519", format: "JWS (RFC 7515)", tokenSize: "<2 KB", keyStorage: "Android Keystore" },
    code: `// EvidencePipeline.cpp
auto payload = EvidencePayload::create({
    .sessionId  = session->id(),
    .decision   = result.decision,
    .scores     = result.allScores(),
    .timestamp  = SystemClock::now(),
    .deviceHash = DeviceAttestation::hash()
});

// Sign with hardware-backed key
auto signature = Keystore::sign(
    payload.serialize(),
    KeyAlias::ATTESTATION_ED25519
);

return JWS::compact(
    header, payload, signature
);`,
    dataFlow: ["Signed JWS token", "→ Enterprise Backend"],
    threats: ["Key extraction from device", "Replay attack"],
    mitigations: ["Hardware-backed keystore", "Timestamp + nonce binding"]
  },
  { 
    id: "backend", 
    title: "Enterprise Backend", 
    desc: "Stateless verification of JWS tokens. Zero image storage.",
    icon: Server,
    meta: { compliance: "GDPR / PDPA / CCPA", payload: "<2 KB", storage: "No images stored", validation: "Stateless" },
    code: `// server/verify.ts
import { verifyJWS } from "@nexusai/server";

app.post("/verify", async (req, res) => {
    const { token } = req.body;

    const result = await verifyJWS(token, {
        publicKey: NEXUS_PUBLIC_KEY,
        maxAge: "5m",       // Reject stale tokens
        audience: "prod",
    });

    if (result.valid) {
        await db.audit.create({
            decision: result.payload.decision,
            sessionId: result.payload.sessionId,
            // No biometric data stored
        });
        return res.json({ verified: true });
    }
    return res.status(401).json({ error: "Invalid" });
});`,
    dataFlow: ["Verification response", "→ Client App"],
    threats: ["Token replay", "Public key rotation gap"],
    mitigations: ["5-minute max token age", "Key rotation with overlap window"]
  },
];

export default function ArchitectureDiagram() {
  const [hoveredNode, setHoveredNode] = useState(NODES[0]);

  return (
    <div className="w-full max-w-[1200px] mx-auto relative rounded-3xl overflow-hidden border border-border/30 bg-[#02040A] shadow-2xl">
      
      {/* Aceternity Grid Background */}
      <div className="absolute inset-0 bg-[linear-gradient(to_right,#4f4f4f2e_1px,transparent_1px),linear-gradient(to_bottom,#4f4f4f2e_1px,transparent_1px)] bg-[size:24px_24px]"></div>
      <div className="absolute inset-0 bg-[#02040A] [mask-image:radial-gradient(ellipse_60%_60%_at_50%_40%,transparent_20%,#000_100%)] pointer-events-none"></div>

      {/* Glowing Spotlight effect */}
      <div className="absolute top-0 left-1/2 -translate-x-1/2 w-[80%] h-32 bg-primary/20 blur-[100px] pointer-events-none rounded-full"></div>

      {/* Main Content */}
      <div className="relative z-10 flex flex-col md:flex-row gap-8 lg:gap-12 p-6 py-12 md:p-12 items-stretch">
        
        {/* LEFT: Node Stack */}
        <div className="flex flex-col items-center w-full md:w-72 shrink-0 relative z-10">
          
          {/* Device Boundary */}
          <div className="w-full border border-border/50 bg-[#0B0E14]/50 backdrop-blur-sm rounded-2xl p-4 relative mb-3">
            <div className="absolute -top-2.5 left-4 px-2 bg-[#02040A] text-[10px] uppercase tracking-widest text-white/40 font-mono">
              Client Device
            </div>
            
            {NODES.slice(0, 1).map((node) => (
              <NodeBlock key={node.id} node={node} hoveredNode={hoveredNode} setHoveredNode={setHoveredNode} />
            ))}
          </div>

          <ArrowDown className="w-4 h-4 text-white/20 mb-3" />

          {/* SDK Sandbox Boundary */}
          <div className="w-full border border-primary/20 bg-primary/[0.02] backdrop-blur-sm rounded-2xl p-4 relative mb-3">
            <div className="absolute -top-2.5 left-4 px-2 bg-[#02040A] text-[10px] uppercase tracking-widest text-primary/70 font-mono flex items-center gap-1">
              <ShieldCheck className="w-3 h-3" /> Native Sandbox
            </div>
            
            <div className="space-y-3">
              {NODES.slice(1, 5).map((node, index) => (
                <div key={node.id} className="flex flex-col items-center w-full">
                  <NodeBlock node={node} hoveredNode={hoveredNode} setHoveredNode={setHoveredNode} />
                  {index < 3 && <ArrowDown className="w-4 h-4 text-primary/20 mt-3" />}
                </div>
              ))}
            </div>
          </div>

          <ArrowDown className="w-4 h-4 text-white/20 mb-3" />

          {/* Cloud Boundary */}
          <div className="w-full border border-border/50 bg-[#0B0E14]/50 backdrop-blur-sm rounded-2xl p-4 relative">
            <div className="absolute -top-2.5 left-4 px-2 bg-[#02040A] text-[10px] uppercase tracking-widest text-white/40 font-mono">
              Cloud Infrastructure
            </div>
            
            {NODES.slice(5).map((node) => (
              <NodeBlock key={node.id} node={node} hoveredNode={hoveredNode} setHoveredNode={setHoveredNode} />
            ))}
          </div>

        </div>

        {/* RIGHT: Info Panel */}
        <div className="flex-1 flex flex-col justify-start relative z-10 min-w-0">
          <div className="border border-border/50 bg-[#0B0E14]/80 backdrop-blur-xl rounded-2xl overflow-hidden shadow-2xl transition-all duration-300 relative flex flex-col">
            
            {/* Header */}
            <div className="bg-white/[0.02] px-6 py-5 border-b border-border/50 flex items-center gap-4">
              <div className="p-3 bg-primary/10 text-primary rounded-xl shrink-0">
                <hoveredNode.icon className="w-6 h-6" />
              </div>
              <div className="flex-1">
                <h3 className="text-white font-semibold text-lg">{hoveredNode.title}</h3>
                <p className="text-white/40 text-sm mt-1 leading-relaxed">{hoveredNode.desc}</p>
              </div>
            </div>

            {/* Specs / Meta */}
            <div className="px-6 py-5 grid grid-cols-2 md:grid-cols-4 gap-4 border-b border-border/50 bg-black/20">
              {Object.entries(hoveredNode.meta || {}).map(([key, value]) => (
                <div key={key}>
                  <div className="text-[10px] text-white/30 uppercase tracking-widest font-mono mb-1.5">{key}</div>
                  <div className="text-xs font-medium text-white/80 font-mono">{String(value)}</div>
                </div>
              ))}
            </div>

            {/* Data Flow */}
            <div className="px-6 py-4 border-b border-border/50 bg-black/10">
              <div className="text-[10px] text-white/30 uppercase tracking-widest font-mono mb-3 flex items-center gap-2">
                <Zap className="w-3 h-3 text-primary/60" /> Data Flow
              </div>
              <div className="flex items-center gap-3 flex-wrap">
                {(hoveredNode.dataFlow || []).map((step: string, i: number) => (
                  <span key={i} className={`text-xs font-mono ${step.startsWith("→") ? "text-primary/60" : "px-2.5 py-1 rounded-md bg-primary/5 border border-primary/10 text-white/70"}`}>
                    {step}
                  </span>
                ))}
              </div>
            </div>

            {/* Code Snippet */}
            <div className="px-6 py-5 bg-black/40 border-b border-border/50">
              <div className="text-[10px] text-white/30 uppercase tracking-widest font-mono mb-3 flex items-center gap-2">
                <Activity className="w-3 h-3 text-primary/60" /> Implementation
              </div>
              <div className="bg-[#02040A] rounded-lg border border-border/30 p-4 overflow-x-auto max-h-[240px] overflow-y-auto scrollbar-thin">
                <pre className="font-mono text-[12px] leading-[1.6] text-[#11C5BF]/90 whitespace-pre">
                  <code>{hoveredNode.code || ""}</code>
                </pre>
              </div>
            </div>

            {/* Threat Model */}
            <div className="px-6 py-5 bg-black/20">
              <div className="text-[10px] text-white/30 uppercase tracking-widest font-mono mb-3 flex items-center gap-2">
                <ShieldCheck className="w-3 h-3 text-primary/60" /> Security Posture
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <div className="text-[10px] text-red-400/60 uppercase tracking-widest font-mono mb-2">Threats</div>
                  <ul className="space-y-1.5">
                    {(hoveredNode.threats || []).map((t: string, i: number) => (
                      <li key={i} className="text-xs text-white/50 font-mono flex items-start gap-2">
                        <span className="text-red-400/40 mt-0.5 shrink-0">▸</span>
                        {t}
                      </li>
                    ))}
                  </ul>
                </div>
                <div>
                  <div className="text-[10px] text-green-400/60 uppercase tracking-widest font-mono mb-2">Mitigations</div>
                  <ul className="space-y-1.5">
                    {(hoveredNode.mitigations || []).map((m: string, i: number) => (
                      <li key={i} className="text-xs text-white/50 font-mono flex items-start gap-2">
                        <span className="text-green-400/40 mt-0.5 shrink-0">✓</span>
                        {m}
                      </li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>

          </div>
        </div>
        
      </div>
    </div>
  );
}


function NodeBlock({ node, hoveredNode, setHoveredNode }: any) {
  const isHovered = hoveredNode.id === node.id;
  const Icon = node.icon;
  
  return (
    <div
      onMouseEnter={() => setHoveredNode(node)}
      className={`w-full px-4 py-3 border rounded-xl flex items-center gap-3 cursor-pointer transition-all duration-200 ${
        isHovered 
          ? "bg-surface border-primary/50 text-white shadow-[0_0_20px_rgba(17,197,191,0.1)]" 
          : "bg-transparent border-border text-white/50 hover:border-white/20 hover:text-white/80"
      }`}
    >
      <Icon className={`w-4 h-4 ${isHovered ? "text-primary" : "text-white/30"}`} />
      <span className="font-mono text-[13px] font-semibold tracking-wide truncate">{node.title}</span>
    </div>
  );
}
