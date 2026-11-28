"use client";

import { useState, useEffect, useMemo, useCallback } from "react";
import { endOfMonth, format, addMonths, subMonths } from "date-fns";
import { Calendar } from "@/components/ui/calendar";
import { Button } from "@/components/ui/button";
import { ChevronLeft, ChevronRight } from "lucide-react";
import {
  TransactionOccurrence,
  TransactionRecurringResponse,
} from "@/lib/features/transaction/models/transaction-recurring-model";
import { cn } from "@/lib/utils";
import { Tooltip, TooltipContent, TooltipTrigger } from "@/components/ui/tooltip";
import { useQuery } from "@tanstack/react-query";
import { getRecurringOccurrences } from "../../_actions/transaction-recurring-action";
import { toast } from "sonner";
import { idrFormatter } from "@/lib/helpers/format-helper";

const colorPalette = [
  { bg: "bg-blue-500", darkBg: "dark:bg-blue-600" },
  { bg: "bg-chart-1", darkBg: "dark:bg-chart-1" },
  { bg: "bg-chart-2", darkBg: "dark:bg-chart-2" },
  { bg: "bg-chart-3", darkBg: "dark:bg-chart-3" },
  { bg: "bg-chart-4", darkBg: "dark:bg-chart-4" },
  { bg: "bg-chart-5", darkBg: "dark:bg-chart-5" },
  { bg: "bg-primary", darkBg: "dark:bg-primary" },
  { bg: "bg-success", darkBg: "dark:bg-success" },
];

function getColor(id: number) {
  return colorPalette[id % colorPalette.length];
}

export function RecurringTransactionCalendar() {
  const [currentDate, setCurrentDate] = useState(new Date());

  const monthEnd = endOfMonth(currentDate);
  const startDateString = format(currentDate, "yyyy-MM-01");
  const endDateString = format(monthEnd, "yyyy-MM-dd");

  const {
    data: occurrencesResponse,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["recurringOccurrences", startDateString, endDateString],
    queryFn: async () => {
      const res = await getRecurringOccurrences(startDateString, endDateString);
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const occurrencesMap = useMemo(() => {
    const map = new Map<string, TransactionOccurrence[]>();

    if (occurrencesResponse?.status === "success" && occurrencesResponse?.data) {
      occurrencesResponse.data.forEach((occurrence) => {
        const dayKey = format(new Date(occurrence.date), "yyyy-MM-dd");

        if (!map.has(dayKey)) {
          map.set(dayKey, []);
        }
        map.get(dayKey)!.push(occurrence);
      });
    }

    return map;
  }, [occurrencesResponse]);

  const CustomDay = useCallback(
    ({ day, modifiers, className, ...props }: any) => {
      const dayKey = format(day.date, "yyyy-MM-dd");
      const dayOccurrences = occurrencesMap.get(dayKey) || [];
      const displayOccurrences = dayOccurrences.slice(0, 3);
      const remainingCount = Math.max(0, dayOccurrences.length - 3);
      const isCurrentMonth = day.date.getMonth() === currentDate.getMonth();

      const dayContent = (
        <div
          onClick={() => {
            if (dayOccurrences.length > 0) {
              const el = document.getElementById(`occurrence-date-${dayKey}`);
              if (el) {
                el.scrollIntoView({ behavior: "smooth", block: "center" });
              }
            }
          }}
          className={cn(
            "relative w-full h-full flex flex-col p-1 sm:p-1.5 transition-colors min-h-[65px] sm:min-h-[110px] text-left",
            !isCurrentMonth && "bg-muted/15 opacity-40",
            isCurrentMonth && "hover:bg-accent/30 active:bg-accent/50",
            dayOccurrences.length > 0 && "cursor-pointer",
            modifiers?.selected && "bg-accent/60",
            modifiers?.today && "bg-blue-50/50 dark:bg-blue-950/20",
          )}
        >
          <div className="flex items-center justify-between w-full mb-0.5 sm:mb-1">
            <span
              className={cn(
                "text-[10px] sm:text-xs font-semibold px-1 py-0.2 sm:px-1.5 sm:py-0.5 rounded-full inline-flex items-center justify-center min-w-[1.2rem] sm:min-w-[1.4rem]",
                modifiers?.today
                  ? "bg-blue-600 text-white font-bold shadow-xs"
                  : isCurrentMonth
                  ? "text-foreground"
                  : "text-muted-foreground"
              )}
            >
              {day.date.getDate()}
            </span>
            {dayOccurrences.length > 0 && (
              <span className="text-[9px] sm:text-[10px] font-medium text-muted-foreground px-1 bg-muted/60 rounded hidden sm:inline-block">
                {dayOccurrences.length}
              </span>
            )}
          </div>

          <div className="flex flex-col gap-0.5 sm:gap-1 overflow-hidden w-full">
            {/* Desktop: standard schedule pill with title */}
            <div className="hidden sm:flex flex-col gap-1 w-full">
              {displayOccurrences.map((occurrence) => {
                const categoryColor = getColor(occurrence.id);
                return (
                  <div
                    key={occurrence.id}
                    className={cn(
                      "text-[11px] font-medium leading-tight px-1.5 py-1 rounded truncate text-white shadow-xs text-left",
                      categoryColor.bg,
                      categoryColor.darkBg
                    )}
                  >
                    {occurrence.description}
                  </div>
                );
              })}
              {remainingCount > 0 && (
                <div className="text-[10px] text-muted-foreground font-semibold text-left px-1 mt-0.5">
                  +{remainingCount} more
                </div>
              )}
            </div>

            {/* Mobile: compact schedule pill */}
            <div className="flex sm:hidden flex-col gap-0.5 w-full">
              {displayOccurrences.map((occurrence) => {
                const categoryColor = getColor(occurrence.id);
                return (
                  <div
                    key={occurrence.id}
                    className={cn(
                      "text-[8px] font-medium leading-none px-1 py-0.5 rounded-xs truncate text-white shadow-2xs text-left",
                      categoryColor.bg,
                      categoryColor.darkBg
                    )}
                  >
                    {occurrence.description}
                  </div>
                );
              })}
              {remainingCount > 0 && (
                <div className="text-[8px] text-muted-foreground font-semibold text-left px-0.5">
                  +{remainingCount}
                </div>
              )}
            </div>
          </div>
        </div>
      );

      return (
        <td
          role="gridcell"
          className={cn(
            "flex-1 p-0 min-h-[65px] sm:min-h-[110px] h-auto align-top relative focus-visible:outline-none",
            className
          )}
          {...props}
        >
          {dayOccurrences.length === 0 ? (
            dayContent
          ) : (
            <Tooltip delayDuration={150}>
              <TooltipTrigger asChild>{dayContent}</TooltipTrigger>
              <TooltipContent side="right" align="start" className="w-64 sm:w-72 p-3 sm:p-3.5 shadow-xl z-50 max-w-[calc(100vw-2rem)]">
                <div className="font-semibold mb-2 sm:mb-2.5 border-b pb-1 sm:pb-1.5 text-xs sm:text-sm flex items-center justify-between">
                  <span>{format(day.date, "EEEE, MMMM dd, yyyy")}</span>
                  <span className="text-[10px] sm:text-xs bg-primary/10 text-primary px-1.5 py-0.5 rounded font-normal">
                    {dayOccurrences.length} total
                  </span>
                </div>
                <div className="space-y-2.5 sm:space-y-3 max-h-[250px] sm:max-h-[300px] overflow-y-auto pr-1">
                  {dayOccurrences.map((occurrence) => {
                    const categoryColor = getColor(occurrence.id);
                    return (
                      <div key={occurrence.id} className="flex flex-col gap-1 p-1.5 rounded bg-muted/40 border border-border/50">
                        <div className="flex items-center gap-2">
                          <div
                            className={cn(
                              "w-2 sm:w-2.5 h-2 sm:h-2.5 rounded-full shrink-0 shadow-xs",
                              categoryColor.bg,
                              categoryColor.darkBg
                            )}
                          />
                          <div className="font-semibold text-xs sm:text-sm truncate">{occurrence.description}</div>
                        </div>
                        <div className="flex justify-between items-center pl-3.5 sm:pl-4.5">
                          {occurrence.status === "EXISTED" ? (
                            <span className="text-xs text-destructive font-bold">
                              {idrFormatter().format(occurrence.amount)}
                            </span>
                          ) : (
                            <span className="text-[10px] sm:text-[11px] text-muted-foreground italic">Scheduled</span>
                          )}
                          <span
                            className={cn(
                              "text-[8px] sm:text-[9px] px-1.5 py-0.5 rounded uppercase tracking-wider font-bold",
                              occurrence.status === "EXISTED"
                                ? "bg-destructive/10 text-destructive border border-destructive/25 dark:bg-destructive/20"
                                : "bg-muted text-muted-foreground border border-border"
                            )}
                          >
                            {occurrence.status}
                          </span>
                        </div>
                      </div>
                    );
                  })}
                </div>
              </TooltipContent>
            </Tooltip>
          )}
        </td>
      );
    },
    [occurrencesMap, currentDate]
  );

  return (
    <div className="space-y-4 sm:space-y-6">
      <div className="border rounded-xl overflow-hidden p-2.5 sm:p-5 bg-card shadow-xs">
        {/* Calendar Header with Month Title and Navigation */}
        <div className="flex flex-row items-center justify-between gap-2 mb-3 sm:mb-4 pb-2.5 sm:pb-3 border-b">
          <div className="flex items-center gap-2 sm:gap-3">
            <h3 className="text-base sm:text-xl font-bold tracking-tight text-foreground">
              {format(currentDate, "MMMM yyyy")}
            </h3>
            <Button
              variant="outline"
              size="sm"
              className="h-7 sm:h-8 px-2 sm:px-2.5 text-xs font-medium"
              onClick={() => setCurrentDate(new Date())}
            >
              Today
            </Button>
          </div>

          <div className="flex items-center gap-1 sm:gap-1.5">
            <Button
              variant="outline"
              size="icon"
              className="h-7 w-7 sm:h-8 sm:w-8"
              onClick={() => setCurrentDate((prev) => subMonths(prev, 1))}
            >
              <ChevronLeft className="h-3.5 w-3.5 sm:h-4 sm:w-4" />
              <span className="sr-only">Previous Month</span>
            </Button>
            <Button
              variant="outline"
              size="icon"
              className="h-7 w-7 sm:h-8 sm:w-8"
              onClick={() => setCurrentDate((prev) => addMonths(prev, 1))}
            >
              <ChevronRight className="h-3.5 w-3.5 sm:h-4 sm:w-4" />
              <span className="sr-only">Next Month</span>
            </Button>
          </div>
        </div>

        {/* Full-width interactive Calendar */}
        <Calendar
          mode="single"
          month={currentDate}
          onMonthChange={setCurrentDate}
          className="w-full p-0"
          classNames={{
            root: "w-full",
            months: "w-full",
            month: "w-full space-y-0",
            nav: "hidden",
            month_caption: "hidden",
            month_grid: "w-full border-collapse border border-border/60 rounded-lg overflow-hidden block [&_thead]:block [&_thead]:w-full",
            weekdays: "flex w-full bg-muted/30 border-b border-border/60 divide-x divide-border/60",
            weekday: "flex-1 text-center text-[10px] sm:text-xs font-semibold py-1.5 sm:py-2.5 text-muted-foreground uppercase tracking-wider",
            weeks: "w-full flex flex-col divide-y divide-border/60",
            week: "flex w-full divide-x divide-border/60",
            day: "flex-1 p-0 min-h-[65px] sm:min-h-[110px] h-auto align-top relative focus-visible:outline-none",
          }}
          components={{
            Day: CustomDay,
          }}
        />
      </div>

      <div className="border rounded-xl p-3.5 sm:p-6 bg-card text-card-foreground shadow-sm">
        <h3 className="text-base sm:text-lg font-semibold mb-3 sm:mb-4 flex items-center gap-2">
          <span className="bg-primary/10 text-primary p-1.5 sm:p-2 rounded-md">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" className="sm:w-[18px] sm:h-[18px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><rect width="18" height="18" x="3" y="4" rx="2" ry="2"/><line x1="16" x2="16" y1="2" y2="6"/><line x1="8" x2="8" y1="2" y2="6"/><line x1="3" x2="21" y1="10" y2="10"/><path d="m9 16 2 2 4-4"/></svg>
          </span>
          Occurrences for {format(currentDate, "MMMM yyyy")}
        </h3>
        
        {isLoading ? (
          <div className="flex justify-center py-8">
            <div className="animate-pulse flex flex-col items-center gap-2">
              <div className="h-4 w-32 bg-muted rounded"></div>
              <div className="h-4 w-24 bg-muted rounded"></div>
            </div>
          </div>
        ) : occurrencesResponse?.status === "success" && occurrencesResponse?.data?.length ? (
          <div className="space-y-4 sm:space-y-6">
            {Array.from(occurrencesMap.entries())
              .sort(([dateA], [dateB]) => new Date(dateA).getTime() - new Date(dateB).getTime())
              .map(([dateStr, occurrences]) => {
                const dateObj = new Date(dateStr);
                return (
                  <div key={dateStr} id={`occurrence-date-${dateStr}`} className="relative scroll-mt-6">
                    <div className="flex items-center gap-2.5 sm:gap-4 mb-2.5 sm:mb-3">
                      <div className="flex flex-col items-center justify-center bg-muted/50 rounded-lg p-1.5 sm:p-2 min-w-[3rem] sm:min-w-[3.5rem] border">
                        <span className="text-[10px] sm:text-xs font-medium text-muted-foreground uppercase">{format(dateObj, "MMM")}</span>
                        <span className="text-lg sm:text-xl font-bold leading-none">{format(dateObj, "dd")}</span>
                      </div>
                      <div className="h-px bg-border flex-1"></div>
                      <span className="text-[11px] sm:text-xs text-muted-foreground font-medium uppercase tracking-widest">{format(dateObj, "EEEE")}</span>
                    </div>
                    
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-2.5 sm:gap-3">
                      {occurrences.map((occurrence) => {
                        const categoryColor = getColor(occurrence.id);
                        return (
                          <div 
                            key={occurrence.id} 
                            className="flex flex-col p-2.5 sm:p-3 rounded-lg border bg-card hover:bg-accent/30 transition-colors shadow-sm"
                          >
                            <div className="flex items-center justify-between mb-2">
                              <div className="flex items-center gap-2">
                                <div
                                  className={cn(
                                    "w-2.5 sm:w-3 h-2.5 sm:h-3 rounded-full shadow-sm shrink-0",
                                    categoryColor.bg,
                                    categoryColor.darkBg
                                  )}
                                />
                                <span className="font-semibold text-xs sm:text-sm truncate" title={occurrence.description}>
                                  {occurrence.description}
                                </span>
                              </div>
                              <span className={cn(
                                "text-[9px] sm:text-[10px] px-1.5 sm:px-2 py-0.5 rounded-full uppercase tracking-wider font-semibold shrink-0",
                                occurrence.status === "EXISTED" 
                                  ? "bg-destructive/10 text-destructive border border-destructive/25 dark:bg-destructive/20" 
                                  : "bg-muted text-muted-foreground border border-border"
                              )}>
                                {occurrence.status}
                              </span>
                            </div>
                            
                            <div className="mt-auto pt-2 flex items-center justify-between border-t border-border/50">
                              <span className="text-[11px] sm:text-xs text-muted-foreground">Amount</span>
                              {occurrence.status === "EXISTED" ? (
                                <span className="text-xs sm:text-sm font-bold text-destructive">
                                  {idrFormatter().format(occurrence.amount)}
                                </span>
                              ) : (
                                <span className="text-xs sm:text-sm font-medium text-muted-foreground">
                                  TBD
                                </span>
                              )}
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                );
            })}
          </div>
        ) : (
          <div className="text-center py-12 bg-muted/20 rounded-lg border border-dashed">
            <p className="text-muted-foreground">No recurring transactions found for this month.</p>
          </div>
        )}
      </div>
    </div>
  );
}
