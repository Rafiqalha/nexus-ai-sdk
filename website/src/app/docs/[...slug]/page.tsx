import fs from "fs";
import path from "path";
import Link from "next/link";
import { MDXRemote } from "next-mdx-remote/rsc";
import { notFound } from "next/navigation";
import CodeBlock from "@/components/CodeBlock";
import { ArrowRight, ChevronRight, ArrowLeft } from "lucide-react";

// Define exactly where the docs are relative to the website root
const DOCS_DIR = path.join(process.cwd(), "../docs");

export default async function DocPage({
  params,
}: {
  params: Promise<{ slug: string[] }>;
}) {
  const resolvedParams = await params;
  const slugPath = resolvedParams.slug.join("/");
  
  // Prevent directory traversal
  if (slugPath.includes("..")) {
    notFound();
  }

  // Construct potential paths (.md or .mdx or index.md)
  let filePath = path.join(DOCS_DIR, `${slugPath}.md`);
  if (!fs.existsSync(filePath)) {
    filePath = path.join(DOCS_DIR, `${slugPath}.mdx`);
  }
  if (!fs.existsSync(filePath)) {
    filePath = path.join(DOCS_DIR, slugPath, "index.md");
  }

  if (!fs.existsSync(filePath)) {
    // If running in development and we can't find it, show a helpful error
    if (process.env.NODE_ENV === 'development') {
        return (
            <div>
                <h1>404 - Document Not Found</h1>
                <p>Tried looking for: {filePath}</p>
                <p>Make sure the file exists in the Nexus/docs folder.</p>
            </div>
        )
    }
    notFound();
  }

  const fileContent = fs.readFileSync(filePath, "utf-8");

  let content = fileContent;
  let title = "";
  let description = "";

  if (content.startsWith("---")) {
    const endMatch = content.indexOf("---", 3);
    if (endMatch !== -1) {
      const frontmatter = content.substring(3, endMatch);
      content = content.substring(endMatch + 3).trim();
      
      const titleMatch = frontmatter.match(/title:\s*["'](.*?)["']/);
      const descMatch = frontmatter.match(/description:\s*["'](.*?)["']/);
      
      if (titleMatch) title = titleMatch[1];
      if (descMatch) description = descMatch[1];
    }
  }

  const headers = Array.from(content.matchAll(/^##\s+(.*)$/gm)).map(m => m[1].trim());

  const components = {
    h2: (props: any) => {
      const id = typeof props.children === 'string' ? props.children.toLowerCase().replace(/[^\w\s-]/g, '').replace(/\s+/g, '-') : '';
      return <h2 id={id} className="mt-16 mb-6 text-2xl font-semibold text-white tracking-tight" {...props} />
    },
    code: (props: any) => {
      if (props.className?.includes('language-')) {
        return <CodeBlock {...props} />;
      }
      return <code className="bg-white/10 px-1.5 py-0.5 rounded text-sm text-accent font-mono" {...props} />;
    },
    pre: (props: any) => <>{props.children}</>,
    Info: (props: any) => <div className="bg-blue-500/10 border border-blue-500/20 p-4 rounded-lg my-4 text-blue-200">{props.children}</div>,
    Warning: (props: any) => <div className="bg-orange-500/10 border border-orange-500/20 p-4 rounded-lg my-4 text-orange-200">{props.children}</div>,
    Steps: (props: any) => <div className="my-6 space-y-4">{props.children}</div>,
    Step: (props: any) => (
      <div className="border-l-2 border-primary pl-4 py-1">
        <h3 className="font-semibold text-white mb-2">{props.title}</h3>
        <div className="text-white/70">{props.children}</div>
      </div>
    ),
    ResponseField: (props: any) => (
      <div className="border-b border-border py-4">
        <div className="flex items-center gap-2 mb-2">
          <span className="font-mono text-primary">{props.name}</span>
          <span className="text-xs text-white/40 border border-border px-1.5 py-0.5 rounded">{props.type}</span>
        </div>
        <div className="text-white/70">{props.children}</div>
      </div>
    ),
    Expandable: (props: any) => (
      <details className="mt-2 group">
        <summary className="text-sm text-white/50 cursor-pointer hover:text-white">{props.title}</summary>
        <div className="mt-2 pl-4 border-l border-border text-sm text-white/70">{props.children}</div>
      </details>
    ),
    CardGroup: (props: any) => (
      <div className={`grid gap-4 my-6 ${props.cols == 2 ? 'grid-cols-1 md:grid-cols-2' : 'grid-cols-1'}`}>
        {props.children}
      </div>
    ),
    Card: (props: any) => (
      <div className="border border-border bg-surface p-4 rounded-xl flex items-center gap-3">
        <div className="font-semibold text-white">{props.title}</div>
      </div>
    ),
    Badge: (props: any) => {
      const type = props.type || 'stable';
      const colors: any = {
        stable: "bg-green-500/10 text-green-400 border-green-500/20",
        preview: "bg-blue-500/10 text-blue-400 border-blue-500/20",
        experimental: "bg-purple-500/10 text-purple-400 border-purple-500/20",
        deprecated: "bg-red-500/10 text-red-400 border-red-500/20"
      };
      return (
        <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-mono border uppercase tracking-wider ${colors[type] || colors.stable}`}>
          {props.children}
        </span>
      );
    },
    Related: (props: any) => (
      <Link href={props.href} className="group flex items-center justify-between p-4 rounded-xl border border-border bg-surface hover:border-primary/50 transition-colors my-3">
        <span className="font-medium text-white/80 group-hover:text-white">{props.title}</span>
        <ArrowRight className="w-4 h-4 text-white/30 group-hover:text-primary group-hover:translate-x-1 transition-all" />
      </Link>
    ),
    DocMeta: (props: any) => (
      <div className="hidden xl:block fixed right-12 top-40 w-64 p-6 border border-border rounded-xl bg-surface/30 backdrop-blur-md max-h-[calc(100vh-10rem)] overflow-y-auto hide-scrollbar">
        <h4 className="text-white font-medium mb-4 text-[13px]">Document Info</h4>
        <div className="space-y-4 text-[13px]">
          {props.appliesTo && (
            <div>
              <div className="text-white/40 text-[11px] mb-1.5 uppercase tracking-wider font-semibold">Applies to</div>
              <div className="text-white/80">{props.appliesTo}</div>
            </div>
          )}
          {props.difficulty && (
            <div>
              <div className="text-white/40 text-[11px] mb-1.5 uppercase tracking-wider font-semibold">Difficulty</div>
              <div className="text-white/80">{props.difficulty}</div>
            </div>
          )}
          {props.readTime && (
            <div>
              <div className="text-white/40 text-[11px] mb-1.5 uppercase tracking-wider font-semibold">Estimated completion</div>
              <div className="text-white/80">≈ {props.readTime.replace(' min', ' minutes')}</div>
            </div>
          )}
          {props.updated && (
            <div>
              <div className="text-white/40 text-[11px] mb-1.5 uppercase tracking-wider font-semibold">Updated</div>
              <div className="text-white/80 font-mono text-[12px]">{props.updated}</div>
            </div>
          )}
        </div>
        
        {headers.length > 0 && (
          <div className="mt-8 pt-6 border-t border-white/5">
            <h4 className="text-white/40 text-[11px] mb-3 uppercase tracking-wider font-semibold">On this page</h4>
            <ul className="space-y-2.5">
              {headers.map(h => {
                const id = h.toLowerCase().replace(/[^\w\s-]/g, '').replace(/\s+/g, '-');
                return (
                  <li key={h}>
                    <a href={`#${id}`} className="text-[13px] text-white/50 hover:text-white transition-colors">{h}</a>
                  </li>
                );
              })}
            </ul>
          </div>
        )}
      </div>
    ),
    Callout: (props: any) => {
      const type = props.type || 'engineering';
      const icons: any = { engineering: "⚙", security: "🔒", performance: "⚡", compatibility: "🧩", design: "🏗️" };
      const titles: any = { engineering: "Engineering Note", security: "Security", performance: "Performance", compatibility: "Compatibility", design: "Design Decision" };
      return (
        <div className="my-6 border-l-2 border-white/20 pl-4 py-1">
          <div className="flex items-center gap-2 text-white/90 text-sm font-semibold mb-1">
            <span>{icons[type]}</span>
            <span>{titles[type]}</span>
          </div>
          <div className="text-white/60 text-sm leading-relaxed">
            {props.children}
          </div>
        </div>
      );
    },
    WhyItMatters: (props: any) => (
      <div className="my-8 p-6 rounded-xl border border-white/10 bg-white/[0.02]">
        <h4 className="text-white font-medium text-sm uppercase tracking-wider mb-3 flex items-center gap-2">
          <span className="text-white/50">💡</span> Why it matters
        </h4>
        <div className="text-white/70 text-[15px] leading-relaxed">
          {props.children}
        </div>
      </div>
    ),
    ExpectedResult: (props: any) => (
      <div className="my-6 p-6 rounded-xl border border-green-500/10 bg-green-500/[0.02]">
        <h4 className="text-green-400 font-medium text-sm uppercase tracking-wider mb-3 flex items-center gap-2">
          Expected Result
        </h4>
        <div className="text-white/70 text-[14px] leading-relaxed">
          {props.children}
        </div>
      </div>
    ),
    Prerequisites: (props: any) => (
      <div className="my-8 p-6 rounded-xl border border-white/10 bg-surface">
        <h4 className="text-white font-medium text-sm uppercase tracking-wider mb-3 flex items-center gap-2">
          Before you begin
        </h4>
        <div className="text-white/70 text-[14px] leading-relaxed">
          {props.children}
        </div>
      </div>
    ),
    ExecutionFlow: (props: any) => (
      <div className="my-8 font-mono text-xs sm:text-sm bg-[#070B12] border border-border rounded-lg p-6 overflow-x-auto text-white/80 whitespace-pre leading-loose">
        {props.children}
      </div>
    ),
    Progression: (props: any) => (
      <div className="flex flex-col sm:flex-row justify-between items-center mt-16 pt-8 border-t border-border gap-4">
        {props.prev ? (
          <Link href={props.prevHref} className="w-full sm:w-auto sm:flex-1 group flex flex-col items-start p-4 rounded-xl border border-border bg-surface hover:border-white/20 transition-all">
            <span className="text-[11px] text-white/40 uppercase tracking-wider mb-1 flex items-center gap-1"><ArrowLeft className="w-3 h-3"/> Previous</span>
            <span className="font-medium text-white/80 group-hover:text-white">{props.prev}</span>
          </Link>
        ) : <div className="sm:flex-1"/>}
        {props.next ? (
          <Link href={props.nextHref} className="w-full sm:w-auto sm:flex-1 group flex flex-col items-end p-4 rounded-xl border border-border bg-surface hover:border-white/20 transition-all text-right">
            <span className="text-[11px] text-white/40 uppercase tracking-wider mb-1 flex items-center gap-1">Next <ArrowRight className="w-3 h-3"/></span>
            <span className="font-medium text-white/80 group-hover:text-white">{props.next}</span>
          </Link>
        ) : <div className="sm:flex-1"/>}
      </div>
    )
  };

  return (
    <div className="flex-1 w-full flex flex-col md-content pb-24 lg:pr-72 items-center">
      <div className="w-full max-w-[760px]">
        {/* Breadcrumb */}
        <div className="text-[11px] text-white/50 mb-8 uppercase tracking-wider font-semibold flex items-center gap-2">
          <span>Docs</span>
          <ChevronRight className="w-3 h-3" />
          <span className="text-white/70">{slugPath.split("/").join(" / ")}</span>
        </div>

        {/* Frontmatter Title & Description */}
        {title && <h1 className="text-[32px] font-semibold text-white mb-3 tracking-tight">{title}</h1>}
        {description && <p className="text-white/60 text-[16px] mb-8 leading-relaxed">{description}</p>}

        <MDXRemote source={content} components={components} />
      </div>
    </div>
  );
}
