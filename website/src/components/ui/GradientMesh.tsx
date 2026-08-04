"use client";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

/**
 * Gradient Mesh Background
 * Inspired by Google's Antigravity IDE hero.
 * Adapted for dark cybersecurity theme: cyan, purple, teal blobs.
 * Extremely slow animation (~40s cycles) so it feels alive but not distracting.
 */
export const GradientMesh = ({ className }: { className?: string }) => {
  return (
    <div
      className={cn(
        "absolute inset-0 overflow-hidden pointer-events-none",
        className
      )}
    >
      {/* Blob 1: Primary Cyan — top-right area */}
      <motion.div
        className="absolute w-[600px] h-[600px] rounded-full"
        style={{
          background: "radial-gradient(circle, rgba(17,197,191,0.25) 0%, transparent 70%)",
          top: "-5%",
          right: "-5%",
          filter: "blur(80px)",
        }}
        animate={{
          x: [0, 30, -20, 0],
          y: [0, -25, 15, 0],
        }}
        transition={{
          duration: 40,
          repeat: Infinity,
          ease: "easeInOut",
        }}
      />

      {/* Blob 2: Deep Purple — center-right */}
      <motion.div
        className="absolute w-[500px] h-[500px] rounded-full"
        style={{
          background: "radial-gradient(circle, rgba(124,92,255,0.2) 0%, transparent 70%)",
          top: "20%",
          right: "10%",
          filter: "blur(100px)",
        }}
        animate={{
          x: [0, -25, 20, 0],
          y: [0, 30, -15, 0],
        }}
        transition={{
          duration: 35,
          repeat: Infinity,
          ease: "easeInOut",
          delay: 2,
        }}
      />

      {/* Blob 3: Teal/Green — bottom-right */}
      <motion.div
        className="absolute w-[450px] h-[450px] rounded-full"
        style={{
          background: "radial-gradient(circle, rgba(163,230,53,0.12) 0%, transparent 70%)",
          bottom: "5%",
          right: "15%",
          filter: "blur(90px)",
        }}
        animate={{
          x: [0, 20, -15, 0],
          y: [0, -20, 25, 0],
        }}
        transition={{
          duration: 45,
          repeat: Infinity,
          ease: "easeInOut",
          delay: 5,
        }}
      />

      {/* Blob 4: Warm accent — small, subtle, bottom */}
      <motion.div
        className="absolute w-[350px] h-[350px] rounded-full"
        style={{
          background: "radial-gradient(circle, rgba(17,197,191,0.1) 0%, transparent 70%)",
          bottom: "15%",
          right: "30%",
          filter: "blur(120px)",
        }}
        animate={{
          x: [0, -15, 10, 0],
          y: [0, 15, -10, 0],
        }}
        transition={{
          duration: 50,
          repeat: Infinity,
          ease: "easeInOut",
          delay: 8,
        }}
      />
    </div>
  );
};
