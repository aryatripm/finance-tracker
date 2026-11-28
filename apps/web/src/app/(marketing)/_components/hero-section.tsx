"use client";

import Link from "next/link";
import { Button } from "@/components/ui/button";
import {
  TrendingUp,
  ArrowRight,
  CalendarClock,
  LineChart,
  PieChart,
} from "lucide-react";

export function HeroSection() {
  return (
    <section className="relative w-full px-4 sm:px-6 lg:px-8 pt-12 pb-20 sm:pt-20 sm:pb-28 max-w-7xl mx-auto flex flex-col items-center text-center">
      {/* Background ambient radial glow */}
      <div className="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[600px] h-[350px] bg-success/10 blur-[120px] rounded-full pointer-events-none -z-10" />

      {/* Trust pill */}
      <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full border border-border/80 bg-muted/60 text-muted-foreground font-mono text-xs tracking-wide mb-6">
        <span className="relative flex h-2 w-2">
          <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-success opacity-75" />
          <span className="relative inline-flex rounded-full h-2 w-2 bg-success" />
        </span>
        AUTOMATED BANK SYNC • ZERO CREDENTIALS NEEDED
      </div>

      {/* Main Headline */}
      <h1 className="text-3xl sm:text-5xl lg:text-6xl font-extrabold tracking-tight text-foreground max-w-4xl text-balance leading-tight sm:leading-none">
        Automated expense tracking. Clear, complete financial reports.
      </h1>

      {/* Subtitle */}
      <p className="text-base sm:text-lg text-muted-foreground max-w-2xl mt-5 mb-8 text-balance font-normal">
        Log transactions automatically from bank emails and mobile alerts without sharing credentials. Get real-time cash flow heatmaps, budget tracking, and full net worth analytics instantly.
      </p>

      {/* Action Buttons */}
      <div className="flex flex-col sm:flex-row items-center gap-3 w-full sm:w-auto mb-12 sm:mb-16">
        <Button
          size="lg"
          asChild
          className="w-full sm:w-auto h-11 px-8 rounded-lg bg-foreground text-background hover:bg-foreground/90 font-medium transition-all shadow-sm"
        >
          <Link href="/register" className="flex items-center justify-center gap-2">
            Start Tracking Free
            <ArrowRight className="size-4" />
          </Link>
        </Button>
        <Button
          variant="outline"
          size="lg"
          asChild
          className="w-full sm:w-auto h-11 px-6 rounded-lg border-border bg-card/60 backdrop-blur-sm text-foreground hover:bg-muted font-medium transition-colors"
        >
          <a href="#features">Explore Features</a>
        </Button>
      </div>

      {/* Simplified Telemetry Card */}
      <div className="w-full max-w-5xl rounded-2xl border border-border bg-card p-5 sm:p-7 text-left shadow-lg relative overflow-hidden transition-all duration-200">
        {/* Minimal Header with Status Pill */}
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 pb-6 border-b border-border/60">
          <div className="min-w-0">
            <div className="font-mono text-xs uppercase tracking-wider text-muted-foreground">
              Financial Overview
            </div>
            <div className="text-xl sm:text-2xl lg:text-3xl font-extrabold text-foreground mt-1 tracking-tight">
              Real-Time Balance &amp; Cash Flow
            </div>
          </div>
          <div className="flex items-center gap-2 bg-success/10 border border-success/20 px-3.5 py-1.5 rounded-full shrink-0">
            <span className="relative flex h-2 w-2">
              <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-success opacity-75" />
              <span className="relative inline-flex rounded-full h-2 w-2 bg-success" />
            </span>
            <span className="font-mono text-xs font-semibold text-success whitespace-nowrap">
              Auto-Sync Active
            </span>
          </div>
        </div>

        {/* 4 Clean Metric Sub-Cards */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4 pt-6">
          {/* 1. Monthly Net Cash Flow */}
          <div className="bg-muted/40 rounded-xl p-3.5 sm:p-4 border border-border/40 hover:border-border transition-colors min-w-0 flex flex-col justify-between">
            <div>
              <div className="flex items-center gap-2 text-muted-foreground font-mono text-xs">
                <TrendingUp className="size-3.5 text-success shrink-0" />
                <span className="truncate">Net Cash Flow</span>
              </div>
              <div
                className="text-lg sm:text-xl lg:text-lg xl:text-xl font-bold font-mono text-success mt-1.5 tracking-tight truncate"
                title="+Rp 28,400,000"
              >
                +Rp 28,400,000
              </div>
            </div>
            <div className="font-mono text-xs text-muted-foreground mt-2 flex items-center gap-1 truncate">
              <span className="text-success font-medium shrink-0">+18%</span>
              <span className="truncate">vs last month</span>
            </div>
          </div>

          {/* 2. Monthly Recurring Cost */}
          <div className="bg-muted/40 rounded-xl p-3.5 sm:p-4 border border-border/40 hover:border-border transition-colors min-w-0 flex flex-col justify-between">
            <div>
              <div className="flex items-center gap-2 text-muted-foreground font-mono text-xs">
                <CalendarClock className="size-3.5 text-muted-foreground shrink-0" />
                <span className="truncate">Recurring Bills</span>
              </div>
              <div
                className="text-lg sm:text-xl lg:text-lg xl:text-xl font-bold font-mono text-foreground mt-1.5 tracking-tight truncate"
                title="-Rp 14,920,000"
              >
                -Rp 14,920,000
              </div>
            </div>
            <div className="font-mono text-xs text-muted-foreground mt-2 truncate">
              5 active subscriptions
            </div>
          </div>

          {/* 3. Asset Portfolio */}
          <div className="bg-muted/40 rounded-xl p-3.5 sm:p-4 border border-border/40 hover:border-border transition-colors min-w-0 flex flex-col justify-between">
            <div>
              <div className="flex items-center gap-2 text-muted-foreground font-mono text-xs">
                <LineChart className="size-3.5 text-muted-foreground shrink-0" />
                <span className="truncate">Total Assets</span>
              </div>
              <div
                className="text-lg sm:text-xl lg:text-lg xl:text-xl font-bold font-mono text-foreground mt-1.5 tracking-tight truncate"
                title="Rp 3,065,300,000"
              >
                Rp 3,065,300,000
              </div>
            </div>
            <div className="font-mono text-xs text-success font-medium mt-2 truncate">
              +14.2% total gain
            </div>
          </div>

          {/* 4. Budget Percentage */}
          <div className="bg-muted/40 rounded-xl p-3.5 sm:p-4 border border-border/40 hover:border-border transition-colors min-w-0 flex flex-col justify-between">
            <div>
              <div className="flex items-center justify-between text-muted-foreground font-mono text-xs">
                <span className="flex items-center gap-1.5 truncate">
                  <PieChart className="size-3.5 text-muted-foreground shrink-0" />
                  <span className="truncate">Budget Used</span>
                </span>
                <span className="font-semibold text-foreground font-mono shrink-0">68%</span>
              </div>
              <div className="mt-3 w-full bg-muted/80 h-2 rounded-full overflow-hidden border border-border/40">
                <div
                  className="bg-success h-full rounded-full transition-all duration-500"
                  style={{ width: "68%" }}
                />
              </div>
            </div>
            <div className="font-mono text-xs text-muted-foreground mt-2 truncate" title="Rp 21,800,000 / Rp 32,000,000 limit">
              Rp 21.8M / Rp 32M limit
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
