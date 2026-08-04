"use client";
import { useState } from "react";
import { Copy, Check } from "lucide-react";

export default function InlineSnippet() {
  const [copied, setCopied] = useState(false);
  const text = `implementation "id.nexusai:sdk:0.9.0"`;

  const handleCopy = () => {
    navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="inline-flex items-center gap-3 px-5 py-3 rounded-xl bg-[#070B12] border border-border/40 font-mono text-sm text-white/60">
      <span className="text-primary/60">$</span>
      <span>implementation <span className="text-[#A3E635]">&quot;id.nexusai:sdk:0.9.0&quot;</span></span>
      <button
        onClick={handleCopy}
        className="ml-2 p-1.5 rounded-md hover:bg-white/10 text-white/30 hover:text-white transition-colors"
        aria-label="Copy command"
      >
        {copied ? <Check className="w-3.5 h-3.5 text-green-400" /> : <Copy className="w-3.5 h-3.5" />}
      </button>
    </div>
  );
}
