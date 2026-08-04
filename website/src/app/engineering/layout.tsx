import Link from "next/link";
import { ArrowLeft } from "lucide-react";

export default function EngineeringLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <div className="w-full max-w-[1400px] mx-auto px-6 py-12 flex flex-col md:flex-row gap-16">
      
      {/* Sidebar Navigation */}
      <aside className="w-full md:w-64 shrink-0 space-y-8">
        <Link href="/" className="inline-flex items-center text-[#A1A1AA] hover:text-white transition-colors text-sm font-medium">
          <ArrowLeft className="w-4 h-4 mr-2" /> Back to Home
        </Link>
        
        <nav className="space-y-6">
          <div>
            <div className="text-xs font-semibold uppercase tracking-widest text-white/40 mb-3">Core</div>
            <ul className="space-y-2 text-sm">
              <li><Link href="/engineering" className="text-[#A1A1AA] hover:text-white transition-colors">Overview</Link></li>
              <li><Link href="/engineering/performance" className="text-[#A1A1AA] hover:text-white transition-colors">Performance</Link></li>
              <li><Link href="/engineering/security" className="text-[#A1A1AA] hover:text-white transition-colors">Security</Link></li>
              <li><Link href="/engineering/compatibility" className="text-[#A1A1AA] hover:text-white transition-colors">Compatibility</Link></li>
            </ul>
          </div>
          <div>
            <div className="text-xs font-semibold uppercase tracking-widest text-white/40 mb-3">Lifecycle</div>
            <ul className="space-y-2 text-sm">
              <li><Link href="/engineering/build" className="text-[#A1A1AA] hover:text-white transition-colors">Build System</Link></li>
              <li><Link href="/engineering/decisions" className="text-[#A1A1AA] hover:text-white transition-colors">Architecture Decisions</Link></li>
              <li><Link href="/engineering/roadmap" className="text-[#A1A1AA] hover:text-white transition-colors">Roadmap</Link></li>
            </ul>
          </div>
        </nav>
      </aside>

      {/* Main Content Area */}
      <main className="flex-1 max-w-[960px]">
        {children}
      </main>

    </div>
  );
}
