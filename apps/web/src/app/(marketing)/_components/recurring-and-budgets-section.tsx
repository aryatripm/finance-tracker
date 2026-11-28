"use client";

import { CalendarClock, PieChart, AlertCircle } from "lucide-react";

export function RecurringAndBudgetsSection() {
  return (
    <div className="grid grid-cols-1 md:grid-cols-2 gap-6 scroll-mt-20 sm:scroll-mt-24" id="budgets">
      {/* Recurring Bills */}
      <div className="bg-card rounded-xl p-6 sm:p-8 border border-border flex flex-col justify-between shadow-sm hover:border-border/80 transition-all">
        <div>
          <div className="flex items-center gap-2 font-mono text-xs uppercase tracking-widest text-muted-foreground">
            <CalendarClock className="size-3.5" />
            Recurring Commitments
          </div>
          <h3 className="text-xl sm:text-2xl font-bold text-foreground mt-2">
            Recurring Bills &amp; Subscriptions
          </h3>
          <p className="text-sm text-muted-foreground mt-2.5 leading-relaxed">
            Keep clear visibility over upcoming bills and fixed subscriptions with run-rate forecasts that prevent surprise renewals.
          </p>

          <div className="mt-6 space-y-2.5 font-mono text-xs">
            <div className="flex items-center justify-between p-3.5 rounded-lg bg-muted/40 border border-border/40 hover:bg-muted/60 transition-colors">
              <div>
                <div className="font-semibold text-foreground text-sm font-sans">
                  Workspace Lease
                </div>
                <div className="text-muted-foreground mt-0.5">
                  Monthly • Next due Apr 1
                </div>
              </div>
              <div className="text-right">
                <div className="text-sm sm:text-base font-bold text-foreground">
                  Rp 14,500,000
                </div>
                <span className="text-[11px] text-warning font-semibold flex items-center gap-1 justify-end mt-0.5">
                  <AlertCircle className="size-3" />
                  Auto-debit
                </span>
              </div>
            </div>

            <div className="flex items-center justify-between p-3.5 rounded-lg bg-muted/40 border border-border/40 hover:bg-muted/60 transition-colors">
              <div>
                <div className="font-semibold text-foreground text-sm font-sans">
                  GitHub Enterprise
                </div>
                <div className="text-muted-foreground mt-0.5">
                  Monthly • Next due Apr 3
                </div>
              </div>
              <div className="text-right">
                <div className="text-sm sm:text-base font-bold text-foreground">
                  Rp 420,000
                </div>
                <span className="text-[11px] text-muted-foreground">
                  Scheduled
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Categories & Budgets */}
      <div className="bg-card rounded-xl p-6 sm:p-8 border border-border flex flex-col justify-between shadow-sm hover:border-border/80 transition-all">
        <div>
          <div className="flex items-center gap-2 font-mono text-xs uppercase tracking-widest text-muted-foreground">
            <PieChart className="size-3.5" />
            Budget Reports &amp; Limits
          </div>
          <h3 className="text-xl sm:text-2xl font-bold text-foreground mt-2">
            Categories &amp; Dynamic Budgets
          </h3>
          <p className="text-sm text-muted-foreground mt-2.5 leading-relaxed">
            Set target thresholds per domain. Real-time visual progress bars alert you before spending caps are exceeded.
          </p>

          <div className="mt-6 space-y-4">
            {/* Category 1 */}
            <div>
              <div className="flex justify-between font-mono text-xs mb-1.5">
                <span className="text-foreground font-medium">Food &amp; Dining (Rp 6,400,000 / Rp 8,000,000)</span>
                <span className="text-muted-foreground font-semibold">80%</span>
              </div>
              <div className="w-full bg-muted/70 h-2.5 rounded-full overflow-hidden border border-border/40">
                <div
                  className="bg-foreground h-full rounded-full transition-all duration-500"
                  style={{ width: "80%" }}
                />
              </div>
            </div>

            {/* Category 2 */}
            <div>
              <div className="flex justify-between font-mono text-xs mb-1.5">
                <span className="text-foreground font-medium">Transit &amp; Fuel (Rp 1,100,000 / Rp 3,000,000)</span>
                <span className="text-muted-foreground font-semibold">36%</span>
              </div>
              <div className="w-full bg-muted/70 h-2.5 rounded-full overflow-hidden border border-border/40">
                <div
                  className="bg-foreground h-full rounded-full transition-all duration-500"
                  style={{ width: "36%" }}
                />
              </div>
            </div>

            {/* Category 3: Warning */}
            <div>
              <div className="flex justify-between font-mono text-xs mb-1.5">
                <span className="text-foreground font-medium">Cloud Hardware (Rp 4,800,000 / Rp 5,000,000)</span>
                <span className="text-warning font-semibold flex items-center gap-1">
                  <AlertCircle className="size-3" />
                  96% Near Limit
                </span>
              </div>
              <div className="w-full bg-muted/70 h-2.5 rounded-full overflow-hidden border border-border/40">
                <div
                  className="bg-warning h-full rounded-full transition-all duration-500"
                  style={{ width: "96%" }}
                />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
