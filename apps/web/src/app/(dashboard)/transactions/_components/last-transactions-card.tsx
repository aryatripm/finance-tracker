"use client";

import React from "react";
import Link from "next/link";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import {
  ArrowDownLeft,
  ArrowRight,
  ArrowUpRight,
  Calendar,
  ReceiptText,
  Repeat,
  Tag,
} from "lucide-react";
import { idrFormatter } from "@/lib/helpers/format-helper";
import { TransactionResponse } from "@/lib/features/transaction/models/transaction-model";
import { formatDate } from "date-fns";
import { cn } from "@/lib/utils";

interface LastTransactionsCardProps {
  transactions?: TransactionResponse[];
  isLoading?: boolean;
  title?: string;
  description?: string;
  viewAllHref?: string;
  className?: string;
}

function formatTransactionDate(dateStr?: string) {
  if (!dateStr) return "-";
  try {
    const d = new Date(dateStr);
    if (isNaN(d.getTime())) return dateStr;
    return formatDate(d, "dd MMM yyyy");
  } catch {
    return dateStr;
  }
}

export function LastTransactionsCard({
  transactions,
  isLoading = false,
  title = "Last Transactions",
  description = "Overview of your most recent transactions and activities",
  viewAllHref = "/transactions",
  className,
}: LastTransactionsCardProps) {
  const count = transactions?.length ?? 0;

  return (
    <Card className={cn("overflow-hidden", className)}>
      <CardHeader className="flex flex-row items-start justify-between gap-4 space-y-0 pb-4">
        <div className="space-y-1">
          <div className="flex items-center gap-2">
            <CardTitle className="text-base sm:text-lg font-semibold tracking-tight">
              {title}
            </CardTitle>
            {!isLoading && count > 0 && (
              <Badge variant="secondary" className="font-normal text-xs px-2 py-0.5 rounded-full">
                {count} {count === 1 ? "item" : "items"}
              </Badge>
            )}
          </div>
          <CardDescription className="text-xs sm:text-sm">
            {description}
          </CardDescription>
        </div>

        {viewAllHref && (
          <Button
            variant="ghost"
            size="sm"
            asChild
            className="text-xs text-muted-foreground hover:text-foreground shrink-0 h-8 px-2.5"
          >
            <Link href={viewAllHref} className="flex items-center gap-1">
              View all
              <ArrowRight className="size-3.5" />
            </Link>
          </Button>
        )}
      </CardHeader>

      <CardContent className="pt-0">
        {isLoading ? (
          <div className="space-y-3">
            {[1, 2, 3, 4].map((i) => (
              <div
                key={i}
                className="flex items-center justify-between p-3 rounded-xl border border-border/40 bg-muted/10 gap-3"
              >
                <div className="flex items-center gap-3">
                  <Skeleton className="size-10 rounded-xl" />
                  <div className="space-y-1.5">
                    <Skeleton className="h-4 w-32 sm:w-48" />
                    <Skeleton className="h-3 w-24 sm:w-36" />
                  </div>
                </div>
                <div className="space-y-1.5 flex flex-col items-end">
                  <Skeleton className="h-4 w-20 sm:w-24" />
                  <Skeleton className="h-3 w-12" />
                </div>
              </div>
            ))}
          </div>
        ) : count > 0 ? (
          <div className="space-y-2">
            {transactions?.map((transaction) => {
              const isIncome = transaction.type?.toUpperCase() === "INCOME";
              const rawAmount = Math.abs(Number(transaction.amount ?? 0));

              return (
                <div
                  key={transaction.id}
                  className="group flex flex-col sm:flex-row sm:items-center justify-between gap-3 p-3 rounded-xl transition-all duration-150 hover:bg-muted/50 border border-transparent hover:border-border/50"
                >
                  <div className="flex items-center gap-3 min-w-0 flex-1">
                    {/* Direction Icon Badge */}
                    <div
                      className={cn(
                        "size-10 rounded-xl flex items-center justify-center shrink-0 border shadow-2xs transition-transform duration-150 group-hover:scale-105",
                        isIncome
                          ? "bg-success/10 text-success border-success/20"
                          : "bg-destructive/10 text-destructive border-destructive/20"
                      )}
                    >
                      {isIncome ? (
                        <ArrowDownLeft className="size-5 stroke-[2.2]" />
                      ) : (
                        <ArrowUpRight className="size-5 stroke-[2.2]" />
                      )}
                    </div>

                    {/* Main transaction details */}
                    <div className="space-y-1 min-w-0 flex-1">
                      <div className="flex items-center gap-2 flex-wrap">
                        <p className="text-sm font-semibold text-foreground truncate max-w-[200px] sm:max-w-xs md:max-w-md group-hover:text-primary transition-colors">
                          {transaction.description || "Untitled Transaction"}
                        </p>
                        {transaction.recurring && (
                          <Badge
                            variant="outline"
                            className="text-[10px] px-1.5 py-0 h-4 gap-1 text-muted-foreground border-dashed"
                          >
                            <Repeat className="size-2.5" />
                            Recurring
                          </Badge>
                        )}
                      </div>

                      <div className="flex items-center gap-2 flex-wrap text-xs text-muted-foreground">
                        {transaction.category?.name && (
                          <span className="inline-flex items-center gap-1 bg-muted/60 px-2 py-0.5 rounded-md font-medium text-foreground/80">
                            <Tag className="size-3 text-muted-foreground" />
                            {transaction.category.name}
                          </span>
                        )}
                        <span className="inline-flex items-center gap-1">
                          <Calendar className="size-3" />
                          {formatTransactionDate(transaction.date)}
                        </span>
                      </div>
                    </div>
                  </div>

                  {/* Financial Amount & Type */}
                  <div className="flex sm:flex-col items-center sm:items-end justify-between sm:justify-center shrink-0 pt-2 sm:pt-0 border-t sm:border-t-0 border-border/40 pl-[52px] sm:pl-0">
                    <span
                      className={cn(
                        "font-semibold text-sm sm:text-base tabular-nums tracking-tight",
                        isIncome
                          ? "text-success"
                          : "text-foreground"
                      )}
                    >
                      {isIncome ? "+" : "-"} {idrFormatter().format(rawAmount)}
                    </span>
                    <span className="text-[10px] font-medium tracking-wider text-muted-foreground uppercase">
                      {transaction.type}
                    </span>
                  </div>
                </div>
              );
            })}
          </div>
        ) : (
          <div className="flex flex-col items-center justify-center py-10 px-4 text-center rounded-xl border border-dashed bg-muted/20">
            <div className="size-12 rounded-full bg-muted flex items-center justify-center text-muted-foreground mb-3">
              <ReceiptText className="size-6" />
            </div>
            <p className="text-sm font-medium text-foreground">No recent transactions</p>
            <p className="text-xs text-muted-foreground mt-1 max-w-xs">
              New transactions will appear here once recorded in your account.
            </p>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

