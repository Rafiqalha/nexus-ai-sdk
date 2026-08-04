"use client";
import { useState, useEffect, useCallback } from "react";

interface CodeToken {
  text: string;
  color?: string;
}

const CODE_LINES: CodeToken[][] = [
  [
    { text: "NexusVerification", color: "#11C5BF" },
    { text: ".start(" },
  ],
  [
    { text: "    activity = " },
    { text: "this", color: "#7C5CFF" },
    { text: "," },
  ],
  [
    { text: "    apiKey = " },
    { text: '"nx_live_xxx"', color: "#A3E635" },
  ],
  [
    { text: ") { result " },
    { text: "->", color: "#11C5BF" },
  ],
  [
    { text: "    " },
    { text: "if", color: "#7C5CFF" },
    { text: " (result.decision == Decision.ACCEPT) {" },
  ],
  [
    { text: "        proceed(result.evidence)" },
  ],
  [
    { text: "    }" },
  ],
  [
    { text: "}" },
  ],
];

export const TypewriterCode = () => {
  const [displayedLines, setDisplayedLines] = useState<{ tokens: CodeToken[]; charCount: number }[]>([]);
  const [currentLine, setCurrentLine] = useState(0);
  const [currentChar, setCurrentChar] = useState(0);
  const [isComplete, setIsComplete] = useState(false);
  const [showCursor, setShowCursor] = useState(true);

  // Blink cursor
  useEffect(() => {
    const interval = setInterval(() => setShowCursor((v) => !v), 530);
    return () => clearInterval(interval);
  }, []);

  // Get full text length of a line
  const getLineLength = useCallback((lineIdx: number) => {
    return CODE_LINES[lineIdx].reduce((sum, t) => sum + t.text.length, 0);
  }, []);

  // Typing effect
  useEffect(() => {
    if (isComplete) {
      // After completion, wait 3s then restart
      const timeout = setTimeout(() => {
        setDisplayedLines([]);
        setCurrentLine(0);
        setCurrentChar(0);
        setIsComplete(false);
      }, 4000);
      return () => clearTimeout(timeout);
    }

    if (currentLine >= CODE_LINES.length) {
      setIsComplete(true);
      return;
    }

    const lineLen = getLineLength(currentLine);

    if (currentChar >= lineLen) {
      // Move to next line after a short pause
      const timeout = setTimeout(() => {
        setCurrentLine((l) => l + 1);
        setCurrentChar(0);
      }, 120);
      return () => clearTimeout(timeout);
    }

    // Type next character
    const speed = 35 + Math.random() * 45; // 35-80ms, natural variation
    const timeout = setTimeout(() => {
      setCurrentChar((c) => c + 1);
    }, speed);
    return () => clearTimeout(timeout);
  }, [currentLine, currentChar, isComplete, getLineLength]);

  // Build visible tokens for a line up to charCount
  const buildVisibleTokens = (lineTokens: CodeToken[], charCount: number) => {
    const result: CodeToken[] = [];
    let remaining = charCount;
    for (const token of lineTokens) {
      if (remaining <= 0) break;
      if (remaining >= token.text.length) {
        result.push(token);
        remaining -= token.text.length;
      } else {
        result.push({ text: token.text.slice(0, remaining), color: token.color });
        remaining = 0;
      }
    }
    return result;
  };

  return (
    <div className="p-8 overflow-x-auto min-h-[230px]">
      <pre className="font-mono text-[15px] leading-[1.7] text-white/80">
        <code>
          {CODE_LINES.map((lineTokens, lineIdx) => {
            if (lineIdx > currentLine) return null;
            
            const isCurrentLine = lineIdx === currentLine;
            const charCount = isCurrentLine ? currentChar : getLineLength(lineIdx);
            const visibleTokens = buildVisibleTokens(lineTokens, charCount);

            return (
              <span key={lineIdx}>
                {visibleTokens.map((token, tokenIdx) => (
                  <span
                    key={tokenIdx}
                    style={token.color ? { color: token.color } : undefined}
                  >
                    {token.text}
                  </span>
                ))}
                {isCurrentLine && !isComplete && showCursor && (
                  <span className="inline-block w-[2px] h-[18px] bg-white/80 align-middle ml-[1px]" />
                )}
                {isComplete && lineIdx === CODE_LINES.length - 1 && showCursor && (
                  <span className="inline-block w-[2px] h-[18px] bg-white/80 align-middle ml-[1px]" />
                )}
                {lineIdx < CODE_LINES.length - 1 && (isCurrentLine ? currentChar >= getLineLength(lineIdx) || !isCurrentLine : true) && (
                  <br />
                )}
              </span>
            );
          })}
        </code>
      </pre>
    </div>
  );
};
