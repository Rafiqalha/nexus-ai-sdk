"use client";
import { cn } from "@/lib/utils";

/**
 * BorderBeam — A rainbow light that continuously travels around the border
 * of its parent container. Pure CSS animation, no JS runtime cost.
 */
export const BorderBeam = ({
  className,
  size = 200,
  duration = 8,
  delay = 0,
}: {
  className?: string;
  size?: number;
  duration?: number;
  delay?: number;
}) => {
  return (
    <div
      className={cn(
        "pointer-events-none absolute inset-0 rounded-[inherit]",
        className
      )}
      style={{
        overflow: "hidden",
        WebkitMask: "linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0)",
        WebkitMaskComposite: "xor",
        maskComposite: "exclude",
        padding: "1px",
      }}
    >
      <div
        className="absolute inset-[-200%] animate-spin"
        style={{
          background: `conic-gradient(from 0deg, transparent 0%, transparent 25%, #11C5BF 30%, #7C5CFF 40%, #F59E0B 50%, #EC4899 60%, #A3E635 70%, #11C5BF 80%, transparent 85%, transparent 100%)`,
          animationDuration: `${duration}s`,
          animationTimingFunction: "linear",
          animationDelay: `${delay}s`,
          width: "400%",
          height: "400%",
          left: "-150%",
          top: "-150%",
        }}
      />
    </div>
  );
};
