"use client";

import { useQuery } from "@tanstack/react-query";
import { toast } from "sonner";
import { cn } from "@/lib/utils";
import { getOverview } from "../../_actions/transaction-action";
import type { TransactionOverviewResponse } from "@/lib/features/transaction/models/transaction-overview-model";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Banknote,
  BanknoteArrowDown,
  BanknoteArrowUp,
  CalendarClock,
  ChartArea,
  PlusCircle,
  Receipt,
} from "lucide-react";
import { idrFormatter } from "@/lib/helpers/format-helper";
import { LastTransactionsCard } from "../../_components/last-transactions-card";
import { UncategorizedTransactionsCard } from "./uncategorized-transactions-card";
import Link from "next/link";

function formatYesterdayComparison(
  todayValue: number,
  yesterdayValue?: number,
): string {
  if (yesterdayValue === undefined || Number.isNaN(yesterdayValue)) {
    return "Compared to yesterday";
  }
  if (yesterdayValue === 0) {
    return todayValue === 0
      ? "Same as yesterday (0)"
      : "No activity recorded yesterday";
  }
  const pct = ((todayValue - yesterdayValue) / yesterdayValue) * 100;
  const sign = pct > 0 ? "+" : "";
  return `${sign}${pct.toFixed(1)}% from yesterday`;
}

export default function TransactionOverview() {
  const {
    data: transactionsOverview,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["transactionsOverview"],
    queryFn: async () => {
      const res = await getOverview();
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const overview = (transactionsOverview?.data || undefined) as
    | TransactionOverviewResponse
    | undefined;

  return (
    <div className={cn('max-sm:has-[div[role="toolbar"]]:mb-16', "flex flex-1 flex-col gap-4")}>
      <div className="flex flex-1 flex-col gap-4 sm:gap-6">
        <div className="flex flex-wrap items-end justify-between gap-2">
          <div>
            <h2 className="text-2xl font-bold tracking-tight">Transaction Overview</h2>
            <p className="text-muted-foreground">Overview of recent activity</p>
          </div>

          <Button onClick={() => refetch()}>Refresh</Button>
        </div>

        {/* Top Row: Metrics & Quick Actions */}
        <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Total Transactions Today</CardTitle>
              <CalendarClock className="h-4 w-4 text-muted-foreground" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-bold">{overview?.totalTodayTransactions ?? "0"}</div>
              <p className="text-xs text-muted-foreground">
                {formatYesterdayComparison(
                  overview?.totalTodayTransactions ?? 0,
                  overview?.yesterdayTransactions,
                )}
              </p>
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Total Income Today</CardTitle>
              <BanknoteArrowDown className="h-4 w-4 text-muted-foreground" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-bold">
                {idrFormatter().format(Number(overview?.totalTodayIncome ?? 0)) ?? "0"}
              </div>
              <p className="text-xs text-muted-foreground">
                {formatYesterdayComparison(
                  Number(overview?.totalTodayIncome ?? 0),
                  overview?.yesterdayIncome !== undefined
                    ? Number(overview.yesterdayIncome)
                    : undefined,
                )}
              </p>
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Total Expense Today</CardTitle>
              <BanknoteArrowUp className="h-4 w-4 text-muted-foreground" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-bold">
                {idrFormatter().format(Number(overview?.totalTodayExpense ?? 0)) ?? "0"}
              </div>
              <p className="text-xs text-muted-foreground">
                {formatYesterdayComparison(
                  Number(overview?.totalTodayExpense ?? 0),
                  overview?.yesterdayExpense !== undefined
                    ? Number(overview.yesterdayExpense)
                    : undefined,
                )}
              </p>
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Quick Actions</CardTitle>
            </CardHeader>
            <CardContent className="grid gap-2">
              <Button variant="outline" size="sm" className="w-full justify-start gap-2" asChild>
                <Link href="/transactions">
                  <PlusCircle className="h-4 w-4" />
                  New Transaction
                </Link>
              </Button>
              <Button variant="outline" size="sm" className="w-full justify-start gap-2" asChild>
                <Link href="/transactions/categories">
                  <Receipt className="h-4 w-4" />
                  Manage Categories
                </Link>
              </Button>
              <Button variant="outline" size="sm" className="w-full justify-start gap-2" asChild>
                <Link href="/transactions/reports">
                  <ChartArea className="h-4 w-4" />
                  View Reports
                </Link>
              </Button>
            </CardContent>
          </Card>
        </div>

        {/* Uncategorized Transactions Actionable Card */}
        <UncategorizedTransactionsCard onCategorized={() => refetch()} />

        {/* Feeds Row */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
          <div className="lg:col-span-2">
            <LastTransactionsCard
              transactions={overview?.recentTransactions}
              isLoading={isLoading}
              title="Recent Transactions"
              description="Your latest financial activities"
              viewAllHref="/transactions"
            />
          </div>

          <Card>
            <CardHeader className="pb-3">
              <CardTitle className="text-sm font-medium">Top Spends Today</CardTitle>
              <CardDescription>Largest transactions recorded today</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid gap-4">
                {overview?.todayBigTransactions && overview.todayBigTransactions.length > 0 ? (
                  overview.todayBigTransactions.slice(0, 5).map((transaction) => (
                    <div key={transaction.id} className="flex items-center justify-between">
                      <div className="flex items-center gap-3">
                        <div className="flex h-9 w-9 items-center justify-center rounded-full bg-secondary">
                          <Banknote className="h-4 w-4 text-muted-foreground" />
                        </div>
                        <div className="grid gap-0.5">
                          <p className="text-sm font-medium leading-none line-clamp-1">{transaction.description}</p>
                          <p className="text-xs text-muted-foreground">{transaction.category?.name || "Uncategorized"}</p>
                        </div>
                      </div>
                      <div className="font-medium text-sm text-destructive">
                        -{idrFormatter().format(Number(transaction.amount))}
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="text-sm text-muted-foreground py-4 text-center">
                    No spends recorded today.
                  </div>
                )}
              </div>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}