import React from "react";
import { cn } from "@/lib/utils";

export const Spotlight = ({ className }: { className?: string }) => {
  return (
    <div
      className={cn(
        "pointer-events-none absolute -top-40 -left-40 w-96 h-96 bg-[#11C5BF]/20 rounded-full blur-[140px] opacity-40 mix-blend-screen",
        className
      )}
    />
  );
};
