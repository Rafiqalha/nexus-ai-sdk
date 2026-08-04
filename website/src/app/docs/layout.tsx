import Link from "next/link";
import { ChevronRight } from "lucide-react";
import SidebarNav from "@/components/SidebarNav";

const SIDEBAR_NAV = [
  {
    title: "Introduction",
    links: [
      { label: "What is Nexus", href: "/docs/introduction/what-is-nexus" },
    ]
  },
  {
    title: "Getting Started",
    links: [
      { label: "Install Nexus", href: "/docs/getting-started/installation" },
      { label: "Quickstart", href: "/docs/getting-started/quickstart" },
      { label: "Verify Your First Face", href: "/docs/getting-started/first-verification" },
      { label: "Verify Result", href: "/docs/getting-started/verify-result" },
    ]
  },
  {
    title: "Guides",
    links: [
      { label: "Real Integration: NexusPay", href: "/docs/guides/real-integration" },
    ]
  },
  {
    title: "Android",
    links: [
      { label: "Integration", href: "/docs/android/integration" },
    ]
  },
  {
    title: "API",
    links: [
      { label: "NexusVerification", href: "/docs/api/nexus-verification" },
    ]
  },
  {
    title: "Architecture",
    links: [
      { label: "Overview", href: "/docs/architecture/overview" },
      { label: "Execution Session", href: "/docs/architecture/execution-session" },
      { label: "Performance", href: "/docs/architecture/performance" },
    ]
  },
  {
    title: "Runtime",
    links: [
      { label: "Execution Runtime", href: "/docs/runtime/execution-runtime" },
    ]
  },
  {
    title: "Security",
    links: [
      { label: "Evidence", href: "/docs/security/evidence" },
      { label: "Threat Model", href: "/docs/security/threat-model" },
    ]
  },
  {
    title: "Resources",
    links: [
      { label: "Troubleshooting", href: "/docs/resources/troubleshooting" },
    ]
  }
];

export default function DocsLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="w-full flex-1 flex justify-center relative">
      <div className="w-full max-w-[1400px] px-6 flex gap-12 py-8">
        
        {/* SIDEBAR (Minimalist) */}
        <aside className="hidden lg:block w-64 shrink-0 pt-2">
          <SidebarNav nav={SIDEBAR_NAV} />
        </aside>

        {/* MAIN CONTENT (Notion-style reading width constraint) */}
        <main className="flex-1 min-w-0 flex justify-center lg:justify-start">
          <div className="w-full max-w-[760px]">
            {/* Note: Breadcrumb is handled in page.tsx */}
            <article className="prose prose-invert prose-primary max-w-none prose-headings:font-semibold prose-a:text-primary prose-a:no-underline hover:prose-a:underline prose-code:font-mono prose-code:bg-surface prose-code:px-1.5 prose-code:py-0.5 prose-code:rounded-md prose-code:before:content-none prose-code:after:content-none prose-pre:bg-[#070B12] prose-pre:border prose-pre:border-border">
              {children}
            </article>
          </div>
        </main>

      </div>
    </div>
  );
}
