"use client";

import { useEffect, useState } from "react";
import { Command } from "cmdk";
import { useRouter } from "next/navigation";
import { 
  FileText, 
  Terminal, 
  Activity, 
  Download, 
  Building, 
  Book, 
  Smartphone, 
  ShieldCheck, 
  Code, 
  GitBranch, 
  ExternalLink 
} from "lucide-react";
import "./command-palette.css"; // We will create this CSS file

export default function CommandPalette() {
  const [open, setOpen] = useState(false);
  const router = useRouter();

  useEffect(() => {
    const down = (e: KeyboardEvent) => {
      if (e.key === "k" && (e.metaKey || e.ctrlKey)) {
        e.preventDefault();
        setOpen((open) => !open);
      }
    };
    const openPalette = () => setOpen(true);

    document.addEventListener("keydown", down);
    document.addEventListener("openCmdK", openPalette);
    return () => {
      document.removeEventListener("keydown", down);
      document.removeEventListener("openCmdK", openPalette);
    };
  }, []);

  const handleSelect = (href: string, external = false) => {
    setOpen(false);
    if (external) {
      window.open(href, "_blank");
    } else {
      router.push(href);
    }
  };

  return (
    <Command.Dialog
      open={open}
      onOpenChange={setOpen}
      label="Global Command Menu"
      className="cmdk-dialog"
    >
      <Command.Input placeholder="Search documentation..." />
      <Command.List>
        <Command.Empty>No results found.</Command.Empty>

        <Command.Group heading="Pages">
          <Command.Item onSelect={() => handleSelect("/playground")}>
            <Terminal className="w-4 h-4 mr-2" /> Playground
          </Command.Item>
          <Command.Item onSelect={() => handleSelect("/runtime")}>
            <Activity className="w-4 h-4 mr-2" /> Runtime Explorer
          </Command.Item>
          <Command.Item onSelect={() => handleSelect("/architecture")}>
            <Building className="w-4 h-4 mr-2" /> Architecture
          </Command.Item>
          <Command.Item onSelect={() => handleSelect("/downloads")}>
            <Download className="w-4 h-4 mr-2" /> Downloads
          </Command.Item>
          <Command.Item onSelect={() => handleSelect("/enterprise")}>
            <Building className="w-4 h-4 mr-2" /> Enterprise
          </Command.Item>
        </Command.Group>

        <Command.Group heading="Documentation">
          <Command.Item onSelect={() => handleSelect("/docs/getting-started/installation")}>
            <Book className="w-4 h-4 mr-2" /> Getting Started
          </Command.Item>
          <Command.Item onSelect={() => handleSelect("/docs/android/integration_guide")}>
            <Smartphone className="w-4 h-4 mr-2" /> Android
          </Command.Item>
          <Command.Item onSelect={() => handleSelect("/docs/security/threat_model")}>
            <ShieldCheck className="w-4 h-4 mr-2" /> Security
          </Command.Item>
          <Command.Item onSelect={() => handleSelect("/docs/android/api_reference")}>
            <Code className="w-4 h-4 mr-2" /> API Reference
          </Command.Item>
        </Command.Group>

        <Command.Group heading="External">
          <Command.Item onSelect={() => handleSelect("https://github.com/Rafiqalha/nexus-ai-sdk", true)}>
            <GitBranch className="w-4 h-4 mr-2" /> GitHub <ExternalLink className="w-3 h-3 ml-auto opacity-50" />
          </Command.Item>
        </Command.Group>
      </Command.List>
    </Command.Dialog>
  );
}
