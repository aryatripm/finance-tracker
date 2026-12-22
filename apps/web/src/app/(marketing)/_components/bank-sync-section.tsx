"use client";

import { useState } from "react";
import { MailCheck, Smartphone, ShieldCheck, Copy, Check, FileUp } from "lucide-react";
import { toast } from "sonner";

export function BankSyncSection() {
  const [copied, setCopied] = useState(false);
  const forwardDomain = process.env.NEXT_PUBLIC_FORWARD_EMAIL_DOMAIN || "example.com";
  const aliasEmail = `mail+{api-key}@${forwardDomain}`;

  const handleCopy = () => {
    navigator.clipboard.writeText(aliasEmail);
    setCopied(true);
    toast.success("Forwarding alias copied to clipboard!");
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <section className="w-full px-4 sm:px-6 lg:px-8 py-20 bg-muted/30 border-y border-border/40 scroll-mt-16 sm:scroll-mt-20" id="bank-sync">
      <div className="max-w-7xl mx-auto">
        {/* Section Header */}
        <div className="max-w-2xl mb-12 sm:mb-16">
          <div className="font-mono text-xs uppercase tracking-widest text-muted-foreground mb-2">
            Auto Sync • Zero Credentials
          </div>
          <h2 className="text-2xl sm:text-4xl font-bold text-foreground tracking-tight">
            Log transactions automatically, without sharing bank passwords.
          </h2>
          <p className="text-base sm:text-lg text-muted-foreground mt-3">
            Capture spending automatically from BCA notification emails, Apple Pay / iOS Shortcut webhooks for any bank or e-wallet, or direct BCA PDF statement uploads.
          </p>
        </div>

        {/* 3 Methods Grid */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {/* Method 01 */}
          <div className="bg-card rounded-xl p-6 sm:p-8 border border-border flex flex-col justify-between shadow-sm hover:border-border/80 transition-all">
            <div>
              <div className="w-10 h-10 rounded-lg bg-muted flex items-center justify-center mb-5 text-foreground">
                <MailCheck className="size-5" />
              </div>
              <div className="font-mono text-xs uppercase text-muted-foreground tracking-wider">
                Method 01
              </div>
              <h3 className="text-xl font-bold text-foreground mt-1">
                Auto-Parse via Email Forward
              </h3>
              <p className="text-sm text-muted-foreground mt-3 leading-relaxed">
                Forward BCA transaction notification emails to your private alias. Transactions are automatically extracted, categorized, and added to your ledger.
              </p>

              {/* Alias Code Box */}
              <div className="mt-6 bg-muted/60 border border-border/60 rounded-lg p-3.5 font-mono text-xs text-foreground flex items-center justify-between gap-2">
                <div className="truncate">
                  <span className="text-muted-foreground mr-1">Supported:</span>
                  <span className="font-semibold">BCA • {aliasEmail}</span>
                </div>
                <button
                  onClick={handleCopy}
                  className="p-1.5 rounded hover:bg-background text-muted-foreground hover:text-foreground transition-colors shrink-0"
                  aria-label="Copy forwarding alias template"
                >
                  {copied ? (
                    <Check className="size-4 text-success" />
                  ) : (
                    <Copy className="size-4" />
                  )}
                </button>
              </div>
            </div>

            <div className="mt-8 pt-4 border-t border-border/60 flex items-center justify-between text-muted-foreground font-mono text-xs">
              <span>• Zero credential risk</span>
              <span>• Instant auto-categorization</span>
            </div>
          </div>

          {/* Method 02 */}
          <div className="bg-card rounded-xl p-6 sm:p-8 border border-border flex flex-col justify-between shadow-sm hover:border-border/80 transition-all">
            <div>
              <div className="w-10 h-10 rounded-lg bg-muted flex items-center justify-center mb-5 text-foreground">
                <Smartphone className="size-5" />
              </div>
              <div className="font-mono text-xs uppercase text-muted-foreground tracking-wider">
                Method 02
              </div>
              <h3 className="text-xl font-bold text-foreground mt-1">
                Native iOS Shortcut Automation
              </h3>
              <p className="text-sm text-muted-foreground mt-3 leading-relaxed">
                Trigger instant logging when you tap Apple Pay or receive an notification bank app. Runs in the background with zero manual intervention required.
              </p>

              {/* Automation Code Box */}
              <div className="mt-6 bg-muted/60 border border-border/60 rounded-lg p-3.5 font-mono text-xs text-foreground flex items-center gap-2">
                <div className="truncate">
                  <span className="text-muted-foreground mr-1">Trigger:</span>
                  <span>Bank Notification → Auto-Sync Webhook</span>
                </div>
              </div>
            </div>

            <div className="mt-8 pt-4 border-t border-border/60 flex items-center justify-between text-muted-foreground font-mono text-xs">
              <span>• Sub-second auto logging</span>
              <span>• Supports all banks &amp; e-wallets</span>
            </div>
          </div>

          {/* Method 03 */}
          <div className="bg-card rounded-xl p-6 sm:p-8 border border-border flex flex-col justify-between shadow-sm hover:border-border/80 transition-all">
            <div>
              <div className="w-10 h-10 rounded-lg bg-muted flex items-center justify-center mb-5 text-foreground">
                <FileUp className="size-5" />
              </div>
              <div className="font-mono text-xs uppercase text-muted-foreground tracking-wider">
                Method 03
              </div>
              <h3 className="text-xl font-bold text-foreground mt-1">
                Upload Bank Statement
              </h3>
              <p className="text-sm text-muted-foreground mt-3 leading-relaxed">
                Upload your monthly bank statements in PDF formats. The engine parses all rows in seconds with built-in auto categorization and duplicate detection.
              </p>

              {/* Upload Features Box */}
              <div className="mt-6 bg-muted/60 border border-border/60 rounded-lg p-3.5 font-mono text-xs text-foreground space-y-2">
                <div className="flex items-center justify-between text-muted-foreground">
                  <span>Supported Formats:</span>
                  <span className="font-semibold text-foreground">BCA</span>
                </div>
                <div className="flex items-center justify-between pt-2 border-t border-border/40 text-[11px]">
                  <span className="text-success flex items-center gap-1 font-medium">
                    <Check className="size-3 text-success" /> Auto Categorization
                  </span>
                  <span className="text-success flex items-center gap-1 font-medium">
                    <Check className="size-3 text-success" /> Detect Duplicate
                  </span>
                </div>
              </div>
            </div>

            <div className="mt-8 pt-4 border-t border-border/60 flex items-center justify-between text-muted-foreground font-mono text-xs">
              <span>• Filter duplicate records</span>
              <span>• Smart category mapping</span>
            </div>
          </div>
        </div>

        {/* Bottom Banner */}
        <div className="mt-6 bg-card border border-border rounded-xl p-5 sm:p-6 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
          <div className="flex items-center gap-4">
            <div className="p-2.5 rounded-lg bg-success/10 text-success shrink-0">
              <ShieldCheck className="size-6" />
            </div>
            <div>
              <div className="text-base font-semibold text-foreground">
                Read-only, non-custodial architecture
              </div>
              <div className="text-sm text-muted-foreground">
                Financial Tracker never requests bank passwords and cannot move funds. Your account integrity remains untouched.
              </div>
            </div>
          </div>
          <div className="font-mono text-xs font-semibold px-3 py-1 rounded-full bg-muted border border-border text-muted-foreground whitespace-nowrap self-start sm:self-auto">
            NON-CUSTODIAL • ZERO BANK CREDENTIALS
          </div>
        </div>
      </div>
    </section>
  );
}
