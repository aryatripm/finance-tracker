"use client";

import { useEffect, useRef, useState } from "react";
import { Check, Copy } from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

interface CopyActionButtonProps {
  value: string;
  label?: string;
  copiedLabel?: string;
  ariaLabel: string;
  successMessage?: string;
  variant?: "default" | "outline" | "secondary" | "ghost";
  size?: "default" | "sm" | "icon";
  className?: string;
}

export function CopyActionButton({
  value,
  label,
  copiedLabel = "Copied",
  ariaLabel,
  successMessage = "Copied to clipboard",
  variant = "outline",
  size = "sm",
  className,
}: CopyActionButtonProps) {
  const [status, setStatus] = useState<"idle" | "copied" | "failed">("idle");
  const [liveMessage, setLiveMessage] = useState("");
  const timerRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => {
    return () => {
      if (timerRef.current) {
        clearTimeout(timerRef.current);
      }
    };
  }, []);

  const handleCopy = async () => {
    if (!value) return;

    if (timerRef.current) {
      clearTimeout(timerRef.current);
    }

    try {
      if (typeof navigator === "undefined" || !navigator.clipboard) {
        throw new Error("Clipboard is unavailable");
      }
      await navigator.clipboard.writeText(value);
      setStatus("copied");
      setLiveMessage((prev) => (prev === "Copied" ? "Copied\u00A0" : "Copied"));
      toast.success(successMessage);
    } catch {
      setStatus("failed");
      setLiveMessage((prev) => (prev === "Copy failed" ? "Copy failed\u00A0" : "Copy failed"));
      toast.error("Unable to copy to clipboard");
    }

    timerRef.current = setTimeout(() => {
      setStatus("idle");
      setLiveMessage("");
    }, 2000);
  };

  const isCopied = status === "copied";

  return (
    <span className="inline-flex items-center">
      <Button
        type="button"
        variant={variant}
        size={size}
        onClick={handleCopy}
        aria-label={label ? undefined : ariaLabel}
        className={cn("min-h-8 min-w-8 gap-1.5", className)}
      >
        {isCopied ? (
          <Check className="h-3.5 w-3.5 text-emerald-600 dark:text-emerald-400" aria-hidden="true" />
        ) : (
          <Copy className="h-3.5 w-3.5" aria-hidden="true" />
        )}
        {label && <span>{isCopied ? copiedLabel : label}</span>}
      </Button>
      <span role="status" className="sr-only">
        {liveMessage}
      </span>
    </span>
  );
}
