"use client";

import { useState, useMemo } from "react";
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
} from "recharts";
import {
  ChartConfig,
  ChartContainer,
  ChartTooltip,
  ChartTooltipContent,
} from "@/components/ui/chart";
import {
  Activity,
  ArrowUpRight,
  ArrowDownRight,
  TrendingUp,
} from "lucide-react";
import { cn } from "@/lib/utils";

type MonthlyDataPoint = {
  month: string;
  income: number;
  expense: number;
  net: number;
  savingsRate: string;
};

const DATA_6_MONTHS: MonthlyDataPoint[] = [
  { month: "Nov 2024", income: 54000000, expense: 32000000, net: 22000000, savingsRate: "40.7%" },
  { month: "Dec 2024", income: 78000000, expense: 49500000, net: 28500000, savingsRate: "36.5%" },
  { month: "Jan 2025", income: 59000000, expense: 28500000, net: 30500000, savingsRate: "51.7%" },
  { month: "Feb 2025", income: 64000000, expense: 41000000, net: 23000000, savingsRate: "35.9%" },
  { month: "Mar 2025", income: 82500000, expense: 34500000, net: 48000000, savingsRate: "58.2%" },
  { month: "Apr 2025", income: 68000000, expense: 31000000, net: 37000000, savingsRate: "54.4%" },
];

const DATA_12_MONTHS: MonthlyDataPoint[] = [
  { month: "May 2024", income: 51000000, expense: 36500000, net: 14500000, savingsRate: "28.4%" },
  { month: "Jun 2024", income: 67500000, expense: 43000000, net: 24500000, savingsRate: "36.3%" },
  { month: "Jul 2024", income: 56000000, expense: 31500000, net: 24500000, savingsRate: "43.8%" },
  { month: "Aug 2024", income: 72000000, expense: 39000000, net: 33000000, savingsRate: "45.8%" },
  { month: "Sep 2024", income: 54500000, expense: 37000000, net: 17500000, savingsRate: "32.1%" },
  { month: "Oct 2024", income: 63000000, expense: 29500000, net: 33500000, savingsRate: "53.2%" },
  { month: "Nov 2024", income: 54000000, expense: 32000000, net: 22000000, savingsRate: "40.7%" },
  { month: "Dec 2024", income: 78000000, expense: 49500000, net: 28500000, savingsRate: "36.5%" },
  { month: "Jan 2025", income: 59000000, expense: 28500000, net: 30500000, savingsRate: "51.7%" },
  { month: "Feb 2025", income: 64000000, expense: 41000000, net: 23000000, savingsRate: "35.9%" },
  { month: "Mar 2025", income: 82500000, expense: 34500000, net: 48000000, savingsRate: "58.2%" },
  { month: "Apr 2025", income: 68000000, expense: 31000000, net: 37000000, savingsRate: "54.4%" },
];

const chartConfig: ChartConfig = {
  income: {
    label: "Income (Inflow)",
    color: "var(--color-success)",
  },
  expense: {
    label: "Expense (Outflow)",
    color: "var(--color-destructive)",
  },
};

export function MonthlyCashflowChartSection() {
  const [range, setRange] = useState<"6m" | "12m">("6m");
  const activeData = range === "6m" ? DATA_6_MONTHS : DATA_12_MONTHS;

  const totals = useMemo(() => {
    const totalIncome = activeData.reduce((acc, curr) => acc + curr.income, 0);
    const totalExpense = activeData.reduce((acc, curr) => acc + curr.expense, 0);
    const totalNet = totalIncome - totalExpense;
    const avgSavingsRate = (
      (totalNet / totalIncome) *
      100
    ).toFixed(1);

    return { totalIncome, totalExpense, totalNet, avgSavingsRate };
  }, [activeData]);

  return (
    <div className="space-y-6 scroll-mt-20 sm:scroll-mt-24" id="monthly-chart">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4">
        <div>
          <div className="font-mono text-xs uppercase tracking-widest text-muted-foreground mb-2 flex items-center gap-2">
            <Activity className="size-3.5 text-success" />
            Monthly Area Trends • Cash Flow Dynamics
          </div>
          <h2 className="text-2xl sm:text-4xl font-bold text-foreground tracking-tight">
            Monthly Income vs. Expense Flow
          </h2>
          <p className="text-base text-muted-foreground mt-2 max-w-2xl">
            Visualize income surges, seasonal expense spikes, and net savings expansion through responsive area curves.
          </p>
        </div>

        {/* Timeframe Switcher */}
        <div className="flex items-center gap-1 bg-muted/60 p-1 rounded-lg border border-border/60 self-start md:self-auto font-mono text-xs">
          <button
            onClick={() => setRange("6m")}
            className={cn(
              "px-3 py-1.5 rounded-md transition-all",
              range === "6m"
                ? "bg-background text-foreground font-semibold shadow-xs"
                : "text-muted-foreground hover:text-foreground"
            )}
          >
            Last 6 Months
          </button>
          <button
            onClick={() => setRange("12m")}
            className={cn(
              "px-3 py-1.5 rounded-md transition-all",
              range === "12m"
                ? "bg-background text-foreground font-semibold shadow-xs"
                : "text-muted-foreground hover:text-foreground"
            )}
          >
            Last 12 Months
          </button>
        </div>
      </div>

      {/* 4 Summary Stat Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">
        <div className="bg-card rounded-xl p-4 border border-border/60 shadow-xs">
          <div className="font-mono text-xs text-muted-foreground">Total Inflow</div>
          <div className="font-mono text-xl sm:text-2xl font-bold text-foreground mt-1">
            Rp {totals.totalIncome.toLocaleString()}
          </div>
          <div className="font-mono text-[11px] text-success mt-1 flex items-center gap-1 font-medium">
            <ArrowUpRight className="size-3.5" /> Varied revenue streams
          </div>
        </div>

        <div className="bg-card rounded-xl p-4 border border-border/60 shadow-xs">
          <div className="font-mono text-xs text-muted-foreground">Total Outflow</div>
          <div className="font-mono text-xl sm:text-2xl font-bold text-foreground mt-1">
            -Rp {totals.totalExpense.toLocaleString()}
          </div>
          <div className="font-mono text-[11px] text-muted-foreground mt-1 flex items-center gap-1">
            <ArrowDownRight className="size-3.5 text-success" /> Controlled run rate
          </div>
        </div>

        <div className="bg-card rounded-xl p-4 border border-border/60 shadow-xs">
          <div className="font-mono text-xs text-muted-foreground">Net Cash Surplus</div>
          <div className="font-mono text-xl sm:text-2xl font-bold text-success mt-1">
            +Rp {totals.totalNet.toLocaleString()}
          </div>
          <div className="font-mono text-[11px] text-muted-foreground mt-1">
            Accumulated surplus
          </div>
        </div>

        <div className="bg-card rounded-xl p-4 border border-border/60 shadow-xs">
          <div className="font-mono text-xs text-muted-foreground">Average Savings Rate</div>
          <div className="font-mono text-xl sm:text-2xl font-bold text-success mt-1">
            {totals.avgSavingsRate}%
          </div>
          <div className="font-mono text-[11px] text-success mt-1 font-medium">
            Solid wealth expansion
          </div>
        </div>
      </div>

      {/* Main Area Chart Card */}
      <div className="bg-card rounded-xl border border-border p-5 sm:p-7 shadow-sm">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-6 border-b border-border/60">
          <div>
            <div className="text-base font-semibold text-foreground">
              Cash Flow Velocity ({range === "6m" ? "6 Months" : "12 Months"})
            </div>
            <div className="font-mono text-xs text-muted-foreground mt-0.5">
              Smooth area curves comparing real monthly income vs. expenses
            </div>
          </div>

          {/* Legend */}
          <div className="flex items-center gap-4 text-xs font-mono">
            <div className="flex items-center gap-2">
              <span className="size-2.5 rounded-full bg-success" />
              <span className="text-foreground font-medium">Income (Inflow)</span>
            </div>
            <div className="flex items-center gap-2">
              <span className="size-2.5 rounded-full bg-destructive" />
              <span className="text-foreground font-medium">Expense (Outflow)</span>
            </div>
          </div>
        </div>

        {/* Chart View */}
        <div className="pt-6">
          <ChartContainer config={chartConfig} className="min-h-[260px] h-[320px] w-full">
            <AreaChart
              accessibilityLayer
              data={activeData}
              margin={{ top: 12, right: 12, left: -16, bottom: 0 }}
            >
              <defs>
                <linearGradient id="fillIncome" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="var(--color-success)" stopOpacity={0.4} />
                  <stop offset="95%" stopColor="var(--color-success)" stopOpacity={0.02} />
                </linearGradient>
                <linearGradient id="fillExpense" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="var(--color-destructive)" stopOpacity={0.32} />
                  <stop offset="95%" stopColor="var(--color-destructive)" stopOpacity={0.02} />
                </linearGradient>
              </defs>
              <CartesianGrid vertical={false} strokeDasharray="3 3" className="stroke-border/40" />
              <XAxis
                dataKey="month"
                tickLine={false}
                axisLine={false}
                tickMargin={10}
                className="font-mono text-xs fill-muted-foreground"
              />
              <YAxis
                tickLine={false}
                axisLine={false}
                tickFormatter={(v) => `Rp ${(v / 1000000).toFixed(0)}M`}
                className="font-mono text-xs fill-muted-foreground"
              />
              <ChartTooltip
                cursor={{
                  stroke: "var(--color-muted-foreground)",
                  strokeWidth: 1,
                  strokeDasharray: "4 4",
                }}
                content={
                  <ChartTooltipContent
                    indicator="dot"
                    formatter={(value, name) => (
                      <div className="flex items-center justify-between gap-4 min-w-[130px]">
                        <span className="text-muted-foreground">{name}:</span>
                        <span className="font-mono font-semibold text-foreground">
                          Rp {Number(value).toLocaleString()}
                        </span>
                      </div>
                    )}
                  />
                }
              />
              <Area
                type="monotone"
                dataKey="income"
                name="income"
                stroke="var(--color-success)"
                strokeWidth={2.5}
                fill="url(#fillIncome)"
                dot={{ r: 3, fill: "var(--color-success)", strokeWidth: 0 }}
                activeDot={{ r: 5, strokeWidth: 2, stroke: "var(--color-background)" }}
              />
              <Area
                type="monotone"
                dataKey="expense"
                name="expense"
                stroke="var(--color-destructive)"
                strokeWidth={2.5}
                fill="url(#fillExpense)"
                dot={{ r: 3, fill: "var(--color-destructive)", strokeWidth: 0 }}
                activeDot={{ r: 5, strokeWidth: 2, stroke: "var(--color-background)" }}
              />
            </AreaChart>
          </ChartContainer>
        </div>

        {/* Bottom Insight Banner */}
        <div className="mt-6 pt-4 border-t border-border/60 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-2 text-xs font-mono text-muted-foreground">
          <div className="flex items-center gap-2 text-success font-semibold">
            <TrendingUp className="size-4" />
            <span>Highest net surplus recorded at +Rp 48,000,000 (58.2% savings rate)</span>
          </div>
          <div>Auto-categorization active across 100% of transactions</div>
        </div>
      </div>
    </div>
  );
}
