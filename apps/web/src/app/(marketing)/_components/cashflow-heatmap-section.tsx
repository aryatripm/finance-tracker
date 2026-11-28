"use client";

import { useState } from "react";

type MonthData = {
  name: string;
  year: number;
  net: string;
  inflow: string;
  outflow: string;
  savingsRate: string;
  surplusDays: number[];
  deficitDays: number[];
};

const MONTH_DATA: Record<string, MonthData> = {
  Feb: {
    name: "February 2025",
    year: 2025,
    net: "+Rp 21,100,000",
    inflow: "Rp 58,000,000",
    outflow: "-Rp 36,900,000",
    savingsRate: "36.4%",
    surplusDays: [1, 15],
    deficitDays: [8, 22],
  },
  Mar: {
    name: "March 2025",
    year: 2025,
    net: "+Rp 28,400,000",
    inflow: "Rp 62,500,000",
    outflow: "-Rp 34,100,000",
    savingsRate: "45.4%",
    surplusDays: [3, 15],
    deficitDays: [7, 14],
  },
  Apr: {
    name: "April 2025",
    year: 2025,
    net: "+Rp 31,500,000",
    inflow: "Rp 65,000,000",
    outflow: "-Rp 33,500,000",
    savingsRate: "48.5%",
    surplusDays: [2, 16],
    deficitDays: [6, 19],
  },
};

export function CashFlowHeatmapSection() {
  const [selectedMonth, setSelectedMonth] = useState<"Feb" | "Mar" | "Apr">("Mar");
  const data = MONTH_DATA[selectedMonth];

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 lg:gap-12 items-center scroll-mt-20 sm:scroll-mt-24" id="cashflow">
      {/* Left description */}
      <div className="lg:col-span-5 space-y-4">
        <div className="font-mono text-xs uppercase tracking-widest text-muted-foreground">
          Visual Cash Flow Reports
        </div>
        <h2 className="text-2xl sm:text-4xl font-bold text-foreground tracking-tight">
          Comprehensive cash flow reports, readable in seconds.
        </h2>
        <p className="text-base text-muted-foreground leading-relaxed">
          Monitor your daily financial pulse with interactive calendar reports. Track surpluses, high-expense days, inflow vs. outflow, and net savings rate across every month.
        </p>

        {/* Legend */}
        <div className="pt-2 space-y-2 font-mono text-xs text-muted-foreground border-t border-border/60">
          <div className="flex items-center gap-2">
            <span className="w-2.5 h-2.5 rounded-full bg-success shrink-0" />
            <span>Surplus day (Net balance increase)</span>
          </div>
          <div className="flex items-center gap-2">
            <span className="w-2.5 h-2.5 rounded-full bg-muted-foreground/50 shrink-0" />
            <span>Balanced day (Break-even flow)</span>
          </div>
          <div className="flex items-center gap-2">
            <span className="w-2.5 h-2.5 rounded-full bg-destructive shrink-0" />
            <span>Deficit day (High expense outflow)</span>
          </div>
        </div>
      </div>

      {/* Right Interactive Mockup Card */}
      <div className="lg:col-span-7 bg-card rounded-xl border border-border p-5 sm:p-7 shadow-sm">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-5 border-b border-border/60">
          <div>
            <div className="text-base font-semibold text-foreground">
              {data.name} Financial Report
            </div>
            <div className="font-mono text-xs text-muted-foreground mt-0.5">
              Monthly Net: <span className="text-success font-semibold">{data.net}</span>
            </div>
          </div>

          {/* Month Switcher */}
          <div className="flex items-center gap-1 bg-muted/70 p-1 rounded-lg border border-border/60 self-start sm:self-auto">
            {(["Feb", "Mar", "Apr"] as const).map((m) => (
              <button
                key={m}
                onClick={() => setSelectedMonth(m)}
                className={`px-3 py-1 rounded text-xs font-mono transition-all ${
                  selectedMonth === m
                    ? "bg-background text-foreground font-semibold shadow-xs"
                    : "text-muted-foreground hover:text-foreground"
                }`}
              >
                {m}
              </button>
            ))}
          </div>
        </div>

        {/* 3 Metric Pills */}
        <div className="grid grid-cols-3 gap-3 my-5">
          <div className="bg-muted/40 border border-border/40 p-3 rounded-lg">
            <div className="font-mono text-[11px] text-muted-foreground">Total Inflow</div>
            <div className="font-mono text-sm sm:text-base font-semibold text-foreground mt-1">
              {data.inflow}
            </div>
          </div>
          <div className="bg-muted/40 border border-border/40 p-3 rounded-lg">
            <div className="font-mono text-[11px] text-muted-foreground">Total Outflow</div>
            <div className="font-mono text-sm sm:text-base font-semibold text-foreground mt-1">
              {data.outflow}
            </div>
          </div>
          <div className="bg-muted/40 border border-border/40 p-3 rounded-lg">
            <div className="font-mono text-[11px] text-muted-foreground">Savings Rate</div>
            <div className="font-mono text-sm sm:text-base font-semibold text-success mt-1">
              {data.savingsRate}
            </div>
          </div>
        </div>

        {/* Calendar Heatmap Grid */}
        <div className="space-y-1 font-mono text-xs">
          <div className="grid grid-cols-7 gap-1.5 text-center text-muted-foreground pb-1 text-[11px]">
            <div>M</div>
            <div>T</div>
            <div>W</div>
            <div>T</div>
            <div>F</div>
            <div>S</div>
            <div>S</div>
          </div>

          <div className="grid grid-cols-7 gap-1.5 text-center">
            {/* Trailing days */}
            {[24, 25, 26, 27, 28].map((day) => (
              <div
                key={`prev-${day}`}
                className="aspect-square bg-muted/20 border border-border/20 rounded flex items-center justify-center text-muted-foreground/30 text-[11px]"
              >
                {day}
              </div>
            ))}

            {/* Current month days 1-23 */}
            {Array.from({ length: 23 }, (_, i) => i + 1).map((day) => {
              const isSurplus = data.surplusDays.includes(day);
              const isDeficit = data.deficitDays.includes(day);

              return (
                <div
                  key={day}
                  className={`aspect-square rounded flex items-center justify-center text-[11px] transition-all cursor-default ${
                    isSurplus
                      ? "bg-success/15 text-success border border-success/30 font-semibold hover:scale-105"
                      : isDeficit
                      ? "bg-destructive/15 text-destructive border border-destructive/30 font-semibold hover:scale-105"
                      : "bg-muted/50 border border-border/40 text-foreground hover:bg-muted"
                  }`}
                  title={
                    isSurplus
                      ? `Day ${day}: Net Surplus Day`
                      : isDeficit
                      ? `Day ${day}: Major Outflow Event`
                      : `Day ${day}: Balanced Flow`
                  }
                >
                  {day}
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}
