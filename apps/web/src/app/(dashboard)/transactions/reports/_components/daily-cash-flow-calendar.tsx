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
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/components/ui/tooltip";
import { CalendarDays, TrendingDown, TrendingUp } from "lucide-react";
import { DailyCashFlowItem } from "@/lib/features/transaction/models/transaction-report-model";
import { idrFormatter } from "@/lib/helpers/format-helper";
import { cn } from "@/lib/utils";

interface DailyCashFlowCalendarProps {
  year: number;
  month: number;
  dailyData?: DailyCashFlowItem[];
  isLoading?: boolean;
}

const DAYS_HEADER = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];

// Format compact currency for tiny calendar cells
function compactIdr(amount: number) {
  const abs = Math.abs(amount);
  const sign = amount > 0 ? "+" : amount < 0 ? "-" : "";
  if (abs >= 1_000_000_000) {
    return `${sign}${(abs / 1_000_000_000).toFixed(1)}B`;
  }
  if (abs >= 1_000_000) {
    return `${sign}${(abs / 1_000_000).toFixed(1)}M`;
  }
  if (abs >= 1_000) {
    return `${sign}${(abs / 1_000).toFixed(0)}k`;
  }
  return `${sign}${abs}`;
}

export function DailyCashFlowCalendar({
  year,
  month,
  dailyData = [],
  isLoading = false,
}: DailyCashFlowCalendarProps) {
  // Map dailyData by date string (YYYY-MM-DD)
  const dataByDate = useMemo(() => {
    const map = new Map<string, DailyCashFlowItem>();
    (dailyData || []).forEach((item) => {
      // Normalize date to YYYY-MM-DD
      const dateKey = item.date.slice(0, 10);
      map.set(dateKey, item);
    });
    return map;
  }, [dailyData]);

  // Generate calendar days
  const { calendarCells, surplusCount, deficitCount, monthName } = useMemo(() => {
    const firstDayOfMonth = new Date(year, month - 1, 1);
    const lastDayOfMonth = new Date(year, month, 0);
    const totalDays = lastDayOfMonth.getDate();
    const startingDayOfWeek = firstDayOfMonth.getDay(); // 0 is Sunday

    const monthStr = firstDayOfMonth.toLocaleString("en-US", { month: "long" });

    let surplus = 0;
    let deficit = 0;

    const cells: Array<{
      day: number | null;
      dateKey: string | null;
      data?: DailyCashFlowItem;
    }> = [];

    // Leading empty cells
    for (let i = 0; i < startingDayOfWeek; i++) {
      cells.push({ day: null, dateKey: null });
    }

    // Actual days
    for (let day = 1; day <= totalDays; day++) {
      const dateKey = `${year}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
      const item = dataByDate.get(dateKey);

      if (item) {
        if (item.net > 0) surplus++;
        else if (item.net < 0) deficit++;
      }

      cells.push({
        day,
        dateKey,
        data: item,
      });
    }

    return {
      calendarCells: cells,
      surplusCount: surplus,
      deficitCount: deficit,
      monthName: monthStr,
    };
  }, [year, month, dataByDate]);

  return (
    <Card className="overflow-hidden">
      <CardHeader className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-3">
        <div>
          <div className="flex items-center gap-2">
            <CardTitle className="text-base sm:text-lg font-semibold tracking-tight flex items-center gap-2">
              <CalendarDays className="h-5 w-5 text-primary" />
              Daily Net Cash Flow
            </CardTitle>
            <Badge variant="outline" className="text-xs font-normal">
              {monthName} {year}
            </Badge>
          </div>
          <CardDescription className="text-xs sm:text-sm mt-0.5">
            Net cash flow (income minus expenses) per date for this month
          </CardDescription>
        </div>

        {/* Quick status badges */}
        <div className="flex items-center gap-2 text-xs">
          <Badge
            variant="outline"
            className="gap-1 bg-success/10 text-success border-success/20"
          >
            <TrendingUp className="h-3 w-3" />
            {surplusCount} Surplus Days
          </Badge>
          <Badge
            variant="outline"
            className="gap-1 bg-destructive/10 text-destructive border-destructive/20"
          >
            <TrendingDown className="h-3 w-3" />
            {deficitCount} Deficit Days
          </Badge>
        </div>
      </CardHeader>

      <CardContent className="pt-0">
        <TooltipProvider delayDuration={100}>
          {/* Day of Week Header */}
          <div className="grid grid-cols-7 gap-1 sm:gap-2 mb-2">
            {DAYS_HEADER.map((d, index) => (
              <div
                key={d}
                className={cn(
                  "text-center text-[11px] sm:text-xs font-semibold py-1 rounded-md",
                  index === 0
                    ? "text-destructive"
                    : index === 6
                      ? "text-primary"
                      : "text-muted-foreground",
                )}
              >
                {d}
              </div>
            ))}
          </div>

          {/* Calendar Grid */}
          <div className="grid grid-cols-7 gap-1 sm:gap-2">
            {calendarCells.map((cell, idx) => {
              if (cell.day === null) {
                return (
                  <div
                    key={`empty-${idx}`}
                    className="min-h-[52px] sm:min-h-[64px] rounded-lg border border-dashed border-border/20 bg-muted/5 opacity-40"
                  />
                );
              }

              const hasData = !!cell.data;
              const net = cell.data?.net ?? 0;
              const isSurplus = net > 0;
              const isDeficit = net < 0;

              return (
                <Tooltip key={cell.dateKey}>
                  <TooltipTrigger asChild>
                    <div
                      className={cn(
                        "min-h-[52px] sm:min-h-[64px] rounded-lg p-1.5 sm:p-2 border transition-all duration-150 flex flex-col justify-between text-left cursor-default select-none",
                        hasData && isSurplus
                          ? "bg-success/10 border-success/25 hover:border-success/50 hover:bg-success/15"
                          : hasData && isDeficit
                            ? "bg-destructive/10 border-destructive/25 hover:border-destructive/50 hover:bg-destructive/15"
                            : hasData
                              ? "bg-muted/40 border-border hover:bg-muted/60"
                              : "border-border/40 hover:bg-muted/30 bg-card",
                      )}
                    >
                      <div className="flex items-center justify-between">
                        <span
                          className={cn(
                            "text-xs font-medium",
                            hasData && isSurplus
                              ? "text-success font-semibold"
                              : hasData && isDeficit
                                ? "text-destructive font-semibold"
                                : "text-muted-foreground",
                          )}
                        >
                          {cell.day}
                        </span>
                        {hasData && (
                          <div
                            className={cn(
                              "size-1.5 rounded-full shrink-0",
                              isSurplus
                                ? "bg-success"
                                : isDeficit
                                  ? "bg-destructive"
                                  : "bg-muted-foreground",
                            )}
                          />
                        )}
                      </div>

                      {hasData ? (
                        <div className="mt-1">
                          <span
                            className={cn(
                              "text-[10px] sm:text-xs font-bold leading-none block truncate tracking-tight",
                              isSurplus
                                ? "text-success"
                                : isDeficit
                                  ? "text-destructive"
                                  : "text-muted-foreground",
                            )}
                          >
                            {compactIdr(net)}
                          </span>
                        </div>
                      ) : (
                        <div className="mt-1">
                          <span className="text-[10px] text-muted-foreground/40 block">-</span>
                        </div>
                      )}
                    </div>
                  </TooltipTrigger>

                  <TooltipContent side="top" className="p-3 text-xs space-y-1.5 max-w-xs">
                    <div className="font-semibold border-b border-border/40 pb-1">
                      {cell.day} {monthName} {year}
                    </div>
                    {cell.data ? (
                      <div className="space-y-1">
                        <div className="flex justify-between gap-4">
                          <span>Income:</span>
                          <span className="font-medium text-success">
                            +{idrFormatter().format(Number(cell.data.income))}
                          </span>
                        </div>
                        <div className="flex justify-between gap-4">
                          <span>Expense:</span>
                          <span className="font-medium text-destructive">
                            -{idrFormatter().format(Number(cell.data.expense))}
                          </span>
                        </div>
                        <div className="flex justify-between gap-4 pt-1 border-t border-border/40 font-bold">
                          <span>Net Cash Flow:</span>
                          <span
                            className={
                              cell.data.net >= 0
                                ? "text-success"
                                : "text-destructive"
                            }
                          >
                            {cell.data.net > 0 ? "+" : ""}
                            {idrFormatter().format(Number(cell.data.net))}
                          </span>
                        </div>
                      </div>
                    ) : (
                      <div className="text-muted-foreground">No transactions on this date.</div>
                    )}
                  </TooltipContent>
                </Tooltip>
              );
            })}
          </div>

          {/* Legend */}
          <div className="flex items-center justify-end gap-4 mt-3 text-xs text-muted-foreground pt-2 border-t">
            <div className="flex items-center gap-1.5">
              <div className="size-2.5 rounded-full bg-success" />
              <span>Surplus (Net &gt; 0)</span>
            </div>
            <div className="flex items-center gap-1.5">
              <div className="size-2.5 rounded-full bg-destructive" />
              <span>Deficit (Net &lt; 0)</span>
            </div>
            <div className="flex items-center gap-1.5">
              <div className="size-2.5 rounded-full bg-muted-foreground/30" />
              <span>No Transactions</span>
            </div>
          </div>
        </TooltipProvider>
      </CardContent>
    </Card>
  );
}
