import type { Metadata } from "next";
import { Instrument_Sans, Geist_Mono } from "next/font/google";
import "./globals.css";
import Navbar from "@/components/Navbar";
import CommandPalette from "@/components/CommandPalette";

const instrumentSans = Instrument_Sans({ 
  subsets: ["latin"],
  variable: "--font-instrument-sans",
});

const geistMono = Geist_Mono({
  subsets: ["latin"],
  variable: "--font-geist-mono",
});

export const metadata: Metadata = {
  title: "NexusAI Developer Portal",
  description: "On-device biometric verification for enterprise Android applications.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en" className="dark">
      <body className={`${instrumentSans.variable} ${geistMono.variable} font-sans min-h-screen flex flex-col bg-[#070B12] text-[#F5F7FA] selection:bg-[#11C5BF]/30 antialiased`}>
        <Navbar />
        <main className="flex-1 flex flex-col">
          {children}
        </main>
        <CommandPalette />
      </body>
    </html>
  );
}
