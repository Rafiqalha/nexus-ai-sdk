import { codeToHtml } from 'shiki'
import CopyButton from './CopyButton'

interface CodeBlockProps {
  children: string;
  className?: string;
}

export default async function CodeBlock({ children, className }: CodeBlockProps) {
  const match = /language-(\w+)/.exec(className || '');
  const lang = match ? match[1] : 'text';
  const rawCode = children.trim();
  
  // Format language name for display
  const langDisplay = lang === 'kotlin' ? 'Kotlin' : lang === 'bash' ? 'Terminal' : lang === 'text' ? 'Text' : lang.toUpperCase();

  try {
    const html = await codeToHtml(rawCode, {
      lang,
      theme: 'github-dark-dimmed',
    });

    return (
      <div className="relative rounded-xl overflow-hidden border border-white/10 my-6 shadow-2xl bg-[#0D1117] flex flex-col">
        {/* Header Bar */}
        <div className="flex items-center justify-between px-4 py-3 border-b border-white/5 bg-[#121820]">
          <div className="flex items-center gap-3">
            <span className="text-[11px] font-semibold text-white/70 uppercase tracking-wider">{langDisplay}</span>
            {lang === 'kotlin' && <span className="text-[10px] text-primary/80 border border-primary/20 bg-primary/10 px-1.5 py-0.5 rounded uppercase tracking-wider">SDK v0.9.0</span>}
            {lang === 'text' && <span className="text-[10px] text-white/50 border border-white/10 bg-white/5 px-1.5 py-0.5 rounded uppercase tracking-wider">Configuration</span>}
          </div>
          <CopyButton text={rawCode} />
        </div>
        
        {/* Code Content */}
        <div 
          className="[&>pre]:!bg-transparent [&>pre]:!p-5 [&>pre]:!m-0 text-[13px] overflow-x-auto leading-relaxed"
          dangerouslySetInnerHTML={{ __html: html }}
        />
      </div>
    );
  } catch (e) {
    return (
      <div className="relative rounded-xl overflow-hidden border border-white/10 bg-[#0D1117] my-6 flex flex-col">
        {/* Header Bar */}
        <div className="flex items-center justify-between px-4 py-3 border-b border-white/5 bg-[#121820]">
          <div className="flex items-center gap-3">
            <span className="text-[11px] font-semibold text-white/70 uppercase tracking-wider">{langDisplay}</span>
          </div>
          <CopyButton text={rawCode} />
        </div>
        <pre className="p-5 text-[13px] overflow-x-auto leading-relaxed">
          <code className={className}>{children}</code>
        </pre>
      </div>
    );
  }
}
