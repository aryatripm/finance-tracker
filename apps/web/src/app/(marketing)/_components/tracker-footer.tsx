"use client";

import Link from "next/link";
import { TrackerLogo } from "./tracker-logo";

export function TrackerFooter() {
  const currentYear = new Date().getFullYear();

  return (
    <footer className="w-full bg-muted/30 border-t border-border/40 py-12 sm:py-16">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-6 pb-8 border-b border-border/60">
          <Link
            href="/"
            className="flex items-center gap-3 hover:opacity-90 transition-opacity"
          >
            <TrackerLogo size={32} />
            <span className="font-semibold text-foreground text-base tracking-tight flex items-center gap-1.5">
              Finance Tracker
            </span>
          </Link>

          <div className="flex flex-wrap items-center gap-x-6 gap-y-2 text-sm text-muted-foreground">
            <a href="#bank-sync" className="hover:text-foreground transition-colors">
              Auto-Sync
            </a>
            <a href="#cashflow" className="hover:text-foreground transition-colors">
              Reports
            </a>
            <a href="#faq" className="hover:text-foreground transition-colors">
              FAQ
            </a>
            <Link href="/privacy-policy" className="hover:text-foreground transition-colors">
              Privacy Policy
            </Link>
            <Link href="/terms-conditions" className="hover:text-foreground transition-colors">
              Terms
            </Link>
          </div>
        </div>

        <div className="pt-6 flex flex-col md:flex-row items-start md:items-center justify-between gap-3 text-xs font-mono text-muted-foreground">
          <div>
            Private Data Storage • Zero Credential Ingestion • Read-Only Aggregation
          </div>
          <div>
            &copy; {currentYear} Finance Tracker. Open-source under MIT License.
          </div>
        </div>
      </div>
    </footer>
  );
}
