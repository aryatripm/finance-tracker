"use client";

import { Building2, Server, Coffee, TrainFront, Plus, Filter } from "lucide-react";

export function TransactionLoggingSection() {
  const transactions = [
    {
      id: 1,
      title: "Foundry Labs LLC",
      dateCategory: "Mar 15 • Monthly Salary",
      amount: "+Rp 62,500,000",
      isPositive: true,
      tag: "Income",
      icon: Building2,
    },
    {
      id: 2,
      title: "AWS Cloud Services",
      dateCategory: "Mar 14 • Subscriptions",
      amount: "-Rp 1,840,000",
      isPositive: false,
      tag: "Expense",
      icon: Server,
    },
    {
      id: 3,
      title: "Artisan Roasters",
      dateCategory: "Mar 14 • Food & Beverage",
      amount: "-Rp 145,000",
      isPositive: false,
      tag: "Expense",
      icon: Coffee,
    },
    {
      id: 4,
      title: "Metropolitan Transit",
      dateCategory: "Mar 13 • Commute",
      amount: "-Rp 480,000",
      isPositive: false,
      tag: "Expense",
      icon: TrainFront,
    },
  ];

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 lg:gap-12 items-center">
      {/* Left Logs Preview Table (Order 2 on lg, 1 on mobile) */}
      <div className="lg:col-span-7 order-2 lg:order-1 bg-card rounded-xl border border-border p-5 sm:p-7 shadow-sm">
        <div className="flex items-center justify-between pb-4 border-b border-border/60">
          <div className="text-base font-semibold text-foreground">
            Recent Logs
          </div>
          <span className="font-mono text-xs px-2.5 py-1 rounded-full bg-muted border border-border/60 text-muted-foreground">
            All Types
          </span>
        </div>

        {/* Transaction entries */}
        <div className="space-y-2 mt-4">
          {transactions.map((tx) => {
            const Icon = tx.icon;
            return (
              <div
                key={tx.id}
                className="flex items-center justify-between p-3 rounded-lg bg-muted/40 border border-border/30 hover:bg-muted/70 hover:border-border/60 transition-all duration-150"
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-9 h-9 rounded-lg bg-background border border-border/60 flex items-center justify-center text-foreground shrink-0 shadow-xs">
                    <Icon className="size-4" />
                  </div>
                  <div>
                    <div className="text-sm font-semibold text-foreground">
                      {tx.title}
                    </div>
                    <div className="font-mono text-xs text-muted-foreground">
                      {tx.dateCategory}
                    </div>
                  </div>
                </div>

                <div className="text-right">
                  <div
                    className={`font-mono text-sm sm:text-base font-semibold ${
                      tx.isPositive ? "text-success" : "text-foreground"
                    }`}
                  >
                    {tx.amount}
                  </div>
                  <span
                    className={`font-mono text-[10px] px-2 py-0.5 rounded-full inline-block mt-0.5 ${
                      tx.isPositive
                        ? "bg-success/10 text-success border border-success/20"
                        : "bg-muted text-muted-foreground border border-border/40"
                    }`}
                  >
                    {tx.tag}
                  </span>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Right Description (Order 1 on lg, 2 on mobile) */}
      <div className="lg:col-span-5 order-1 lg:order-2 space-y-4">
        <div className="font-mono text-xs uppercase tracking-widest text-muted-foreground">
          Real-Time Ledger &amp; Auto-Tagging
        </div>
        <h2 className="text-2xl sm:text-4xl font-bold text-foreground tracking-tight">
          Instant transaction logging with smart categorizations.
        </h2>
        <p className="text-base text-muted-foreground leading-relaxed">
          Bank sync feeds and manual entries are automatically tagged and organized in real time. Filter seamlessly across accounts, date ranges, and categories.
        </p>

        {/* Hotkeys */}
        <div className="pt-2 flex flex-wrap items-center gap-2 font-mono text-xs text-muted-foreground border-t border-border/60">
          <span>Quick shortcuts:</span>
          <div className="inline-flex items-center gap-1.5 px-2 py-1 rounded bg-muted border border-border text-foreground font-semibold">
            <Plus className="size-3" />
            <kbd className="text-[11px]">N</kbd>
            <span className="text-[10px] text-muted-foreground font-normal">New Entry</span>
          </div>
          <div className="inline-flex items-center gap-1.5 px-2 py-1 rounded bg-muted border border-border text-foreground font-semibold">
            <Filter className="size-3" />
            <kbd className="text-[11px]">/</kbd>
            <span className="text-[10px] text-muted-foreground font-normal">Filter</span>
          </div>
        </div>
      </div>
    </div>
  );
}
