import React from "react";
import { PiggyBank } from "lucide-react";

interface TrackerLogoProps {
  className?: string;
  size?: number;
}

export function TrackerLogo({ className = "", size = 32 }: TrackerLogoProps) {
  const iconSize = Math.round(size * 0.58);

  return (
    <div
      className={`relative inline-flex items-center justify-center rounded-xl border shadow-xs shrink-0 ${className}`}
      style={{ width: size, height: size }}
    >
      <PiggyBank style={{ width: iconSize, height: iconSize }} className="stroke-[2.2]" />
    </div>
  );
}
