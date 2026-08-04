"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

interface SidebarNavProps {
  nav: {
    title: string;
    links: { label: string; href: string }[];
  }[];
}

export default function SidebarNav({ nav }: SidebarNavProps) {
  const pathname = usePathname();

  return (
    <nav className="sticky top-24 pb-24">
      {nav.map((section, idx) => (
        <div key={idx} className="border-t border-white/5 py-4 first:border-0">
          <h4 className="mb-3 text-[12px] font-semibold text-white/50 uppercase tracking-wider">
            {section.title}
          </h4>
          <ul className="space-y-1">
            {section.links.map((link, lIdx) => {
              const isActive = pathname === link.href;
              return (
                <li key={lIdx}>
                  <Link
                    href={link.href}
                    className={`block py-1.5 pl-3 border-l-2 text-[14px] transition-all ${
                      isActive
                        ? "border-primary text-white font-medium bg-primary/5"
                        : "border-transparent text-white/60 hover:text-white hover:border-white/20"
                    }`}
                  >
                    {link.label}
                  </Link>
                </li>
              );
            })}
          </ul>
        </div>
      ))}
    </nav>
  );
}
