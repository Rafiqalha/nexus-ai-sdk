"use client";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

export const BackgroundBeams = ({ className }: { className?: string }) => {
  // A few thin, straight paths representing encrypted data packets traversing
  // Not too noisy, extremely faint, slow, occasional cyan.
  const paths = [
    "M 100 -200 L 900 1200",
    "M -200 400 L 1400 300",
    "M 500 1200 L 800 -200",
    "M 1200 -200 L 200 1200",
    "M -200 800 L 1400 900",
  ];

  return (
    <div
      className={cn(
        "absolute inset-0 z-0 overflow-hidden pointer-events-none flex items-center justify-center",
        className
      )}
    >
      {/* Heavy vignette / mask so it's barely visible at the edges */}
      <div className="absolute inset-0 bg-[#0B0E14] [mask-image:radial-gradient(ellipse_60%_60%_at_50%_40%,transparent_0%,#000_100%)] z-10"></div>
      
      <svg
        className="absolute w-[200%] h-[200%] opacity-20 -top-1/2 -left-1/2"
        viewBox="0 0 1400 1000"
        preserveAspectRatio="none"
      >
        {paths.map((path, index) => {
          // Only one path has cyan
          const isCyan = index === 1;
          const duration = 20 + index * 8; // 20s to 52s (very slow)
          const delay = index * 2;
          
          return (
            <g key={index}>
              {/* The underlying faint track */}
              <path
                d={path}
                fill="none"
                stroke="#ffffff"
                strokeWidth="1"
                strokeOpacity="0.1"
              />
              {/* The data packet / beam */}
              <motion.path
                d={path}
                fill="none"
                stroke={isCyan ? "#11C5BF" : "#ffffff"}
                strokeWidth={isCyan ? "2" : "1"}
                strokeOpacity={isCyan ? "0.4" : "0.15"}
                initial={{ pathLength: 0.15, pathOffset: 0 }}
                animate={{ pathOffset: 1 }}
                transition={{
                  duration: 15 + index * 4, // 15s to 31s
                  delay: delay,
                  repeat: Infinity,
                  ease: "linear",
                }}
              />
            </g>
          );
        })}
      </svg>
    </div>
  );
};
