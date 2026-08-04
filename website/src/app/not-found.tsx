import Link from "next/link";
import { ArrowLeft } from "lucide-react";

export default function NotFound() {
  return (
    <div className="flex-1 flex flex-col items-center justify-center min-h-[70vh] px-6 text-center">
      <h1 className="text-8xl font-black text-white/5 mb-4 select-none">404</h1>
      <h2 className="text-2xl font-bold mb-4">The page you're looking for doesn't exist.</h2>
      <p className="text-white/50 max-w-md mx-auto mb-8">
        It might have been moved, or you may have typed the address incorrectly.
      </p>
      <Link 
        href="/docs/getting-started/installation" 
        className="inline-flex items-center gap-2 px-6 py-3 rounded-lg border border-white/10 hover:bg-white/5 font-medium transition-colors"
      >
        <ArrowLeft className="w-4 h-4" />
        Back to documentation
      </Link>
    </div>
  );
}
