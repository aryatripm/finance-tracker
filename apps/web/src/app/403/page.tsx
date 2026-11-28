import Link from "next/link";
import type { Metadata } from "next";

export const metadata: Metadata = {
  title: "403 - Forbidden",
};

export default function ForbiddenPage() {
  return (
    <div className="min-h-screen flex items-center justify-center p-6">
      <div className="max-w-xl w-full text-center">
        <h1 className="text-6xl font-bold text-destructive">403</h1>
        <h2 className="mt-4 text-2xl font-semibold">Forbidden</h2>
        <p className="mt-2 text-muted-foreground">
          You don’t have permission to access this page.
        </p>
        <div className="mt-6">
          <Link href="/" className="inline-flex items-center gap-2 px-4 py-2 rounded">
            Go to Home
          </Link>
        </div>
      </div>
    </div>
  );
}
