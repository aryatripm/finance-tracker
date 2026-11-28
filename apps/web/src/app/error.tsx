"use client";

import Link from "next/link";
import { useEffect } from "react";

export default function GlobalError({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  useEffect(() => {
    console.error(error);
  }, [error]);

  return (
    <div className="min-h-screen flex items-center justify-center bg-destructive/5 p-6">
      <div className="max-w-xl w-full text-center">
        <h1 className="text-4xl font-bold text-destructive">Something went wrong</h1>
        <p className="mt-3 text-muted-foreground">
          An unexpected error occurred while rendering this page.
        </p>
        <div className="mt-6 flex items-center justify-center gap-3">
          <button
            type="button"
            onClick={() => reset()}
            className="inline-flex items-center px-4 py-2 bg-destructive text-destructive-foreground rounded-md"
          >
            Try again
          </button>
          <Link
            href="/"
            className="inline-flex items-center px-4 py-2 border border-border rounded-md text-muted-foreground"
          >
            Go home
          </Link>
        </div>
      </div>
    </div>
  );
}
