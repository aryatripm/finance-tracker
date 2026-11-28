"use client";

import React, { useMemo } from "react";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import {
  ArrowDownLeft,
  ArrowUpRight,
  CalendarClock,
  Repeat,
  Tag,
} from "lucide-react";
import { RecurringTransactionItem } from "@/lib/features/transaction/models/transaction-report-model";
import { idrFormatter } from "@/lib/helpers/format-helper";
import { cn } from "@/lib/utils";

interface RecurringTransactionsCardProps {
  recurringTransactions?: RecurringTransactionItem[];
  isLoading?: boolean;
}

export function RecurringTransactionsCard({
  recurringTransactions = [],
  isLoading = false,
}: RecurringTransactionsCardProps) {
  const items = recurringTransactions || [];

  const { totalExpense, totalIncome, count } = useMemo(() => {
    let exp = 0;
    let inc = 0;
    items.forEach((item) => {
      const amt = Number(item.amount || 0);
      if (item.type?.toUpperCase() === "INCOME") {
        inc += amt;
      } else {
        exp += amt;
      }
    });
    return {
      totalExpense: exp,
      totalIncome: inc,
      count: items.length,
    };
  }, [items]);

  return (
    <Card className="overflow-hidden">
      <CardHeader className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-3">
        <div className="space-y-0.5">
          <div className="flex items-center gap-2">
            <CardTitle className="text-base sm:text-lg font-semibold tracking-tight flex items-center gap-2">
              <Repeat className="h-5 w-5 text-primary" />
              Monthly Recurring Transactions
            </CardTitle>
            {!isLoading && count > 0 && (
              <Badge variant="secondary" className="font-normal text-xs px-2 py-0.5 rounded-full">
                {count} active
              </Badge>
            )}
          </div>
          <CardDescription className="text-xs sm:text-sm">
            Active bills and recurring transactions for this month
          </CardDescription>
        </div>

        {!isLoading && count > 0 && (
          <div className="flex items-center gap-2 text-xs">
            <span className="text-muted-foreground">Total Recurring:</span>
            <span className="font-semibold text-foreground">
              {idrFormatter().format(totalExpense)}
            </span>
          </div>
        )}
      </CardHeader>

      <CardContent className="pt-0">
        {isLoading ? (
          <div className="space-y-2.5">
            {[1, 2, 3].map((i) => (
              <div
                key={i}
                className="flex items-center justify-between p-3 rounded-xl border border-border/40 bg-muted/10 gap-3"
              >
                <div className="flex items-center gap-3">
                  <Skeleton className="size-9 rounded-lg" />
                  <div className="space-y-1.5">
                    <Skeleton className="h-4 w-32" />
                    <Skeleton className="h-3 w-20" />
                  </div>
                </div>
                <Skeleton className="h-4 w-24" />
              </div>
            ))}
          </div>
        ) : count > 0 ? (
          <div className="grid gap-2 sm:grid-cols-3">
            {items.map((item) => {
              const isIncome = item.type?.toUpperCase() === "INCOME";
              const rawAmount = Math.abs(Number(item.amount ?? 0));

              return (
                <div
                  key={item.id}
                  className="flex items-center justify-between p-3 rounded-xl border border-border/50 bg-card hover:bg-muted/40 transition-colors gap-3"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <div
                      className={cn(
                        "size-9 rounded-lg flex items-center justify-center shrink-0 border",
                        isIncome
                          ? "bg-success/10 text-success border-success/20"
                          : "bg-destructive/10 text-destructive border-destructive/20",
                      )}
                    >
                      {isIncome ? (
                        <ArrowDownLeft className="size-4.5 stroke-[2.2]" />
                      ) : (
                        <ArrowUpRight className="size-4.5 stroke-[2.2]" />
                      )}
                    </div>

                    <div className="min-w-0 space-y-0.5">
                      <p className="text-sm font-medium text-foreground truncate">
                        {item.name}
                      </p>
                      <div className="flex items-center gap-1.5 flex-wrap text-xs text-muted-foreground">
                        {item.category?.name && (
                          <span className="inline-flex items-center gap-1 bg-muted/60 px-1.5 py-0.2 rounded text-[11px]">
                            <Tag className="size-2.5" />
                            {item.category.name}
                          </span>
                        )}
                        <Badge
                          variant="outline"
                          className="text-[10px] px-1.5 py-0 border-dashed text-muted-foreground"
                        >
                          <CalendarClock className="size-2.5 mr-1" />
                          {item.period}
                        </Badge>
                      </div>
                    </div>
                  </div>

                  <div className="text-right shrink-0">
                    <span
                      className={cn(
                        "text-sm font-semibold tabular-nums",
                        isIncome
                          ? "text-success"
                          : "text-foreground",
                      )}
                    >
                      {isIncome ? "+" : "-"} {idrFormatter().format(rawAmount)}
                    </span>
                  </div>
                </div>
              );
            })}
          </div>
        ) : (
          <div className="flex flex-col items-center justify-center py-8 text-center rounded-xl border border-dashed bg-muted/10">
            <Repeat className="size-8 text-muted-foreground/40 mb-2" />
            <p className="text-sm font-medium text-foreground">No Recurring Transactions</p>
            <p className="text-xs text-muted-foreground mt-0.5">
              No active recurring transactions recorded for this month.
            </p>
          </div>
        )}
      </CardContent>
    </Card>
  );
}
