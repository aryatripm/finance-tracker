"use client";

import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  ChartConfig,
  ChartContainer,
  ChartTooltip,
  ChartTooltipContent,
} from "@/components/ui/chart";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectLabel,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { cn } from "@/lib/utils";
import { useQuery } from "@tanstack/react-query";
import {
  AlertTriangle,
  BanknoteArrowDown,
  BanknoteArrowUp,
  BarChart3,
  CalendarClock,
  ChartArea,
  CheckIcon,
  Funnel,
  Percent,
  PlusCircleIcon,
  Scale,
  TrendingDown,
  TrendingUp,
} from "lucide-react";
import { useMemo, useState } from "react";
import { Area, AreaChart, CartesianGrid, Pie, PieChart, XAxis } from "recharts";
import {
  getCategoriesChart,
  getTransactionChart,
  report,
} from "../_actions/transaction-report-action";
import { toast } from "sonner";
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover";
import { Separator } from "@/components/ui/separator";
import { Badge } from "@/components/ui/badge";
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
  CommandSeparator,
} from "@/components/ui/command";
import { TransactionCategoryResponse } from "@/lib/features/transaction/models/transaction-category-model";
import { idrFormatter } from "@/lib/helpers/format-helper";
import { LastTransactionsCard } from "../../_components/last-transactions-card";
import { DailyCashFlowCalendar } from "./daily-cash-flow-calendar";
import { RecurringTransactionsCard } from "./recurring-transactions-card";

export default function TransactionReport() {
  const nowYear = new Date().getFullYear();
  const [year, setYear] = useState(nowYear);
  const [month, setMonth] = useState(new Date().getMonth() + 1);
  const [categories, setCategories] = useState<number[]>([]);
  const [range, setRange] = useState("");
  const [groupBy, setGroupBy] = useState<"daily" | "weekly" | "monthly">("daily");
  const [monthsBack, setMonthsBack] = useState<number>(3);

  const {
    data: reports,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["transactionsReport", year, month],
    queryFn: async () => {
      const res = await report(month, year);
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      setRange(res.data.daysOfMonth);
      setCategories(res.data.categories.map((c) => c.id));
      return res;
    },
  });

  const { data: transactionsChart, isLoading: isTransactionsChartLoading } = useQuery({
    enabled: reports?.data != undefined,
    queryKey: ["transactionsChart", month, year, categories, groupBy, monthsBack],
    queryFn: async () => {
      const res = await getTransactionChart(
        month,
        year,
        categories,
        groupBy,
        monthsBack,
        range,
      );
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const { data: categoriesChart } = useQuery({
    enabled: reports?.data != undefined && range !== "",
    queryKey: ["categoriesChart", categories, range],
    queryFn: async () => {
      const res = await getCategoriesChart(month, year, categories, range);
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const COLORS = [
    "var(--color-chart-1)",
    "var(--color-chart-2)",
    "var(--color-chart-3)",
    "var(--color-chart-4)",
    "var(--color-chart-5)",
    "var(--color-primary)",
    "var(--color-success)",
    "var(--color-destructive)",
    "var(--color-warning)",
    "var(--color-muted-foreground)",
  ];

  const chartConfigArea = {
    income: {
      label: "Income",
      color: "var(--success)",
    },
    expense: {
      label: "Expense",
      color: "var(--destructive)",
    },
  } satisfies ChartConfig;

  const chartConfigPie = (
    (categoriesChart?.data ?? []) as {
      description: string;
      expense: number;
      income: number;
    }[]
  ).reduce((acc, t, index) => {
    acc[t.description ?? ""] = {
      label: t.description ?? "",
      color: COLORS[index % COLORS.length],
    };
    return acc;
  }, {} as ChartConfig);

  const totalIncomeNum = Number(reports?.data?.totalIncome ?? 0);
  const totalExpenseNum = Number(reports?.data?.totalExpense ?? 0);
  const netTotalNum = Number(reports?.data?.total ?? 0);

  const savingsRate =
    totalIncomeNum > 0
      ? ((totalIncomeNum - totalExpenseNum) / totalIncomeNum) * 100
      : totalExpenseNum > 0
        ? -100
        : 0;

  const totalOverallBudget = useMemo(() => {
    return (reports?.data?.categories ?? []).reduce(
      (acc, c) => acc + Number(c.budget ?? 0),
      0,
    );
  }, [reports?.data?.categories]);

  const areaChartData = useMemo(() => {
    return (transactionsChart?.data ?? []).map((item) => ({
      label: item.label || item.description || item.date || "-",
      income: Number(item.income ?? 0),
      expense: Number(item.expense ?? 0),
      net: Number(item.net ?? (Number(item.income ?? 0) - Number(item.expense ?? 0))),
    }));
  }, [transactionsChart?.data]);

  return (
    <div className={cn('max-sm:has-[div[role="toolbar"]]:mb-16', "flex flex-1 flex-col gap-4")}>
      <div className="flex flex-1 flex-col gap-4 sm:gap-6">
        <div className="flex flex-wrap items-end justify-between gap-2">
          <div>
            <h2 className="text-2xl font-bold tracking-tight">Transaction Reports</h2>
            <p className="text-muted-foreground">Report of all transactions.</p>
          </div>

          <Select value={year.toString()} onValueChange={(v) => setYear(Number(v))}>
            <SelectTrigger className="w-full max-w-48">
              <SelectValue placeholder="Select a year" />
            </SelectTrigger>
            <SelectContent>
              <SelectGroup>
                <SelectLabel>Year</SelectLabel>
                <SelectItem value={nowYear.toString()}>{nowYear}</SelectItem>
                <SelectItem value={(nowYear - 1).toString()}>{nowYear - 1}</SelectItem>
                <SelectItem value={(nowYear - 2).toString()}>{nowYear - 2}</SelectItem>
                <SelectItem value={(nowYear - 3).toString()}>{nowYear - 3}</SelectItem>
                <SelectItem value={(nowYear - 4).toString()}>{nowYear - 4}</SelectItem>
              </SelectGroup>
            </SelectContent>
          </Select>
        </div>

        <div className="w-full">
          <Tabs value={month.toString()} onValueChange={(v) => setMonth(Number(v))}>
            <TabsList
              variant="line"
              className="w-full justify-start overflow-x-auto overflow-y-hidden"
            >
              <TabsTrigger value="1">January</TabsTrigger>
              <TabsTrigger value="2">February</TabsTrigger>
              <TabsTrigger value="3">March</TabsTrigger>
              <TabsTrigger value="4">April</TabsTrigger>
              <TabsTrigger value="5">May</TabsTrigger>
              <TabsTrigger value="6">June</TabsTrigger>
              <TabsTrigger value="7">July</TabsTrigger>
              <TabsTrigger value="8">August</TabsTrigger>
              <TabsTrigger value="9">September</TabsTrigger>
              <TabsTrigger value="10">October</TabsTrigger>
              <TabsTrigger value="11">November</TabsTrigger>
              <TabsTrigger value="12">December</TabsTrigger>
            </TabsList>
          </Tabs>
        </div>

        <div className="grid sm:grid-cols-1 lg:grid-cols-3 gap-4">
          <Card className="flex flex-col justify-between">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <div className="space-y-0.5">
                <CardTitle className="text-sm font-medium">Net Cash Flow</CardTitle>
                <p className="text-xs text-muted-foreground">Income minus expenses</p>
              </div>
              <div className="rounded-md bg-primary/10 p-2 text-primary">
                <Scale className="h-4 w-4" />
              </div>
            </CardHeader>
            <CardContent className="space-y-3">
              <div>
                <div
                  className={cn(
                    "text-2xl sm:text-3xl font-bold tracking-tight",
                    netTotalNum > 0
                      ? "text-success"
                      : netTotalNum < 0
                        ? "text-destructive"
                        : "text-foreground",
                  )}
                >
                  {idrFormatter().format(netTotalNum)}
                </div>

                {reports?.data?.comparison ? (
                  <div className="flex items-center gap-1.5 mt-1 text-xs">
                    {reports.data.comparison.netGrowthPercentage >= 0 ? (
                      <span className="flex items-center font-medium text-success">
                        <TrendingUp className="mr-0.5 h-3.5 w-3.5 inline" />
                        +{reports.data.comparison.netGrowthPercentage.toFixed(1)}%
                      </span>
                    ) : (
                      <span className="flex items-center font-medium text-destructive">
                        <TrendingDown className="mr-0.5 h-3.5 w-3.5 inline" />
                        {reports.data.comparison.netGrowthPercentage.toFixed(1)}%
                      </span>
                    )}
                    <span className="text-muted-foreground">vs last month</span>
                  </div>
                ) : (
                  <p className="text-xs text-muted-foreground mt-1">Net balance for this period</p>
                )}
              </div>

              <Separator />

              <div className="flex items-center justify-between text-xs">
                <div className="flex items-center gap-1.5">
                  <span className="text-muted-foreground">Savings Rate:</span>
                  <Badge
                    variant={
                      savingsRate >= 20 ? "default" : savingsRate > 0 ? "secondary" : "destructive"
                    }
                    className="px-1.5 py-0 text-[11px] font-semibold"
                  >
                    {savingsRate > 0 ? `+${savingsRate.toFixed(1)}%` : `${savingsRate.toFixed(1)}%`}
                  </Badge>
                </div>
                {reports?.data?.summaryCounts?.totalTransactions !== undefined && (
                  <span className="text-muted-foreground font-medium">
                    {reports.data.summaryCounts.totalTransactions} txs
                  </span>
                )}
              </div>
            </CardContent>
          </Card>

          <Card className="flex flex-col justify-between">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <div className="space-y-0.5">
                <CardTitle className="text-sm font-medium">Total Income</CardTitle>
                <p className="text-xs text-muted-foreground">Total money received</p>
              </div>
              <div className="rounded-md bg-success/10 p-2 text-success">
                <BanknoteArrowDown className="h-4 w-4" />
              </div>
            </CardHeader>
            <CardContent className="space-y-3">
              <div>
                <div className="text-2xl sm:text-3xl font-bold tracking-tight text-foreground">
                  {idrFormatter().format(totalIncomeNum)}
                </div>

                {reports?.data?.comparison ? (
                  <div className="flex items-center gap-1.5 mt-1 text-xs">
                    {reports.data.comparison.incomeGrowthPercentage >= 0 ? (
                      <span className="flex items-center font-medium text-success">
                        <TrendingUp className="mr-0.5 h-3.5 w-3.5 inline" />
                        +{reports.data.comparison.incomeGrowthPercentage.toFixed(1)}%
                      </span>
                    ) : (
                      <span className="flex items-center font-medium text-destructive">
                        <TrendingDown className="mr-0.5 h-3.5 w-3.5 inline" />
                        {reports.data.comparison.incomeGrowthPercentage.toFixed(1)}%
                      </span>
                    )}
                    <span className="text-muted-foreground">vs last month</span>
                  </div>
                ) : (
                  <p className="text-xs text-muted-foreground mt-1">Received in this period</p>
                )}
              </div>

              <Separator />

              <div className="flex items-center justify-between text-xs text-muted-foreground">
                <span>
                  {reports?.data?.averages?.dailyAverageIncome
                    ? `Avg: ${idrFormatter().format(Number(reports.data.averages.dailyAverageIncome))}/day`
                    : "Daily avg: -"}
                </span>
                {reports?.data?.summaryCounts?.incomeTransactions !== undefined && (
                  <span className="font-medium">{reports.data.summaryCounts.incomeTransactions} txs</span>
                )}
              </div>
            </CardContent>
          </Card>

          <Card className="flex flex-col justify-between">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <div className="space-y-0.5">
                <CardTitle className="text-sm font-medium">Total Expense</CardTitle>
                <p className="text-xs text-muted-foreground">Total money spent</p>
              </div>
              <div className="rounded-md bg-destructive/10 p-2 text-destructive">
                <BanknoteArrowUp className="h-4 w-4" />
              </div>
            </CardHeader>
            <CardContent className="space-y-3">
              <div>
                <div className="text-2xl sm:text-3xl font-bold tracking-tight text-foreground">
                  {idrFormatter().format(totalExpenseNum)}
                </div>

                {reports?.data?.comparison ? (
                  <div className="flex items-center gap-1.5 mt-1 text-xs">
                    {reports.data.comparison.expenseGrowthPercentage <= 0 ? (
                      <span className="flex items-center font-medium text-success">
                        <TrendingDown className="mr-0.5 h-3.5 w-3.5 inline" />
                        {reports.data.comparison.expenseGrowthPercentage.toFixed(1)}%
                      </span>
                    ) : (
                      <span className="flex items-center font-medium text-destructive">
                        <TrendingUp className="mr-0.5 h-3.5 w-3.5 inline" />
                        +{reports.data.comparison.expenseGrowthPercentage.toFixed(1)}%
                      </span>
                    )}
                    <span className="text-muted-foreground">vs last month</span>
                  </div>
                ) : (
                  <p className="text-xs text-muted-foreground mt-1">Spent in this period</p>
                )}
              </div>

              <Separator />

              <div className="flex items-center justify-between text-xs text-muted-foreground">
                <span>
                  {reports?.data?.averages?.dailyAverageExpense
                    ? `Avg: ${idrFormatter().format(Number(reports.data.averages.dailyAverageExpense))}/day`
                    : "Daily avg: -"}
                </span>
                {reports?.data?.summaryCounts?.expenseTransactions !== undefined && (
                  <span className="font-medium">{reports.data.summaryCounts.expenseTransactions} txs</span>
                )}
              </div>
            </CardContent>
          </Card>
        </div>

        <Card>
          <CardHeader>
            <CardTitle>Category Budgets</CardTitle>
            <CardDescription>Past budget allocation for each category in the selected month.</CardDescription>
          </CardHeader>
          <CardContent>
            {reports?.data?.categories && reports.data.categories.length > 0 ? (
              <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
                {reports.data.categories
                  .filter((category) => Number(category.budget ?? 0) > 0)
                  .map((category) => {
                    const budget = Number(category.budget ?? 0);
                    const usedBudget = Number(category.usedBudget ?? 0);
                    const remainingBudget = Number(category.remainingBudget ?? Math.max(budget - usedBudget, 0));
                    const usagePercent = budget > 0 ? Math.min((usedBudget / budget) * 100, 100) : 0;
                    const isOverBudget = usedBudget > budget;
                    const progressBarColor = isOverBudget
                      ? "bg-destructive"
                      : usagePercent >= 80
                        ? "bg-warning"
                        : "bg-success";

                    const allocationPercent =
                      category.allocationPercentage != null
                        ? Number(category.allocationPercentage)
                        : totalOverallBudget > 0
                          ? (budget / totalOverallBudget) * 100
                          : 0;

                    return (
                      <div key={category.id} className="rounded-lg border p-3 flex flex-col justify-between">
                        <div>
                          <div className="flex items-center justify-between gap-2">
                            <div className="text-sm font-medium">{category.name}</div>
                            <div className="flex items-center gap-1">
                              {isOverBudget && (
                                <AlertTriangle className="h-3.5 w-3.5 text-destructive" aria-label="Over budget" />
                              )}
                              <span className="text-xs text-muted-foreground">{usagePercent.toFixed(0)}%</span>
                            </div>
                          </div>

                          <div className="mt-3 h-2 overflow-hidden rounded-full bg-secondary">
                            <div
                              className={`h-full rounded-full ${progressBarColor}`}
                              style={{ width: `${Math.min(usagePercent, 100)}%` }}
                            />
                          </div>

                          <div className="mt-3 text-sm text-muted-foreground">
                            Budget: <span className="font-medium text-foreground">{idrFormatter().format(budget)}</span>
                          </div>
                          <div className="mt-1 flex items-center justify-between text-xs text-muted-foreground">
                            <span>Used: {idrFormatter().format(usedBudget)}</span>
                            <span>Left: {idrFormatter().format(remainingBudget)}</span>
                          </div>
                        </div>

                        <div className="mt-2.5 pt-2 border-t border-border/40 flex items-center justify-between text-[11px] text-muted-foreground">
                          <span className="flex items-center gap-1">
                            <Percent className="size-3 text-primary" />
                            Budget Allocation
                          </span>
                          <span className="font-semibold text-foreground">
                            {allocationPercent.toFixed(1)}%
                          </span>
                        </div>
                      </div>
                    );
                })}
              </div>
            ) : (
              <div className="text-sm text-muted-foreground">No category budgets available.</div>
            )}
          </CardContent>
        </Card>

        {/* Daily Cash Flow Calendar */}
        <DailyCashFlowCalendar
          year={year}
          month={month}
          dailyData={reports?.data?.dailyCashFlow}
          isLoading={isLoading}
        />

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
          <Card className="col-span-2">
            <CardHeader className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-2">
              <div className="space-y-0.5">
                <CardTitle className="text-sm sm:text-base font-semibold">Income vs Expense</CardTitle>
                <CardDescription className="text-xs">
                  Cash flow trend comparison by time range and category
                </CardDescription>
              </div>

              <div className="flex flex-wrap items-center gap-2">
                <Popover>
                  <PopoverTrigger asChild>
                    <Button variant="outline" size="sm" className="h-8 border-dashed text-xs">
                      <Funnel className="size-3.5 mr-1" />
                      Category
                      {categories?.length > 0 && (
                        <>
                          <Separator orientation="vertical" className="mx-1.5 h-3.5" />
                          <Badge
                            variant="secondary"
                            className="rounded-sm px-1 font-normal text-[10px]"
                          >
                            {categories.length}
                          </Badge>
                        </>
                      )}
                    </Button>
                  </PopoverTrigger>
                  <PopoverContent className="w-[200px] p-0" align="start">
                    <Command>
                      <CommandInput placeholder="Search category..." />
                      <CommandList>
                        <CommandEmpty>No results found.</CommandEmpty>
                        <CommandGroup>
                          {reports?.data?.categories.map((option) => {
                            const isSelected = categories.includes(option.id);
                            return (
                              <CommandItem
                                key={option.id}
                                onSelect={() => {
                                  setCategories((prev) =>
                                    prev.includes(option.id)
                                      ? prev.filter((o) => o !== option.id)
                                      : [...prev, option.id],
                                  );
                                }}
                              >
                                <div
                                  className={cn(
                                    "border-primary flex size-4 items-center justify-center rounded-sm border",
                                    isSelected
                                      ? "bg-primary text-primary-foreground"
                                      : "opacity-50 [&_svg]:invisible",
                                  )}
                                >
                                  <CheckIcon className={cn("text-background h-4 w-4")} />
                                </div>
                                <span>{option.name}</span>
                              </CommandItem>
                            );
                          })}
                        </CommandGroup>
                        {categories.length > 0 && (
                          <>
                            <CommandSeparator />
                            <CommandGroup>
                              <CommandItem
                                onSelect={() => setCategories([])}
                                className="justify-center text-center text-xs"
                              >
                                Clear filters
                              </CommandItem>
                            </CommandGroup>
                          </>
                        )}
                      </CommandList>
                    </Command>
                  </PopoverContent>
                </Popover>

                {/* Granularity Selector */}
                <Select
                  value={groupBy}
                  onValueChange={(v) => setGroupBy(v as "daily" | "weekly" | "monthly")}
                >
                  <SelectTrigger className="h-8 w-28 text-xs">
                    <SelectValue placeholder="Aggregation" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="daily">Daily</SelectItem>
                    <SelectItem value="weekly">Weekly</SelectItem>
                    <SelectItem value="monthly">Monthly</SelectItem>
                  </SelectContent>
                </Select>

                {/* Multi-month Selector if Monthly is active */}
                {groupBy === "monthly" && (
                  <Select
                    value={monthsBack.toString()}
                    onValueChange={(v) => setMonthsBack(Number(v))}
                  >
                    <SelectTrigger className="h-8 w-32 text-xs">
                      <SelectValue placeholder="Range" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="3">Last 3 Months</SelectItem>
                      <SelectItem value="6">Last 6 Months</SelectItem>
                      <SelectItem value="12">Last 12 Months</SelectItem>
                    </SelectContent>
                  </Select>
                )}
              </div>
            </CardHeader>
            <CardContent>
              {areaChartData.length > 0 ? (
                <ChartContainer config={chartConfigArea} className="min-h-[220px] h-[230px] w-full">
                  <AreaChart
                    accessibilityLayer
                    data={areaChartData}
                    margin={{
                      left: 12,
                      right: 12,
                    }}
                  >
                    <CartesianGrid vertical={false} />
                    <XAxis
                      dataKey="label"
                      tickLine={false}
                      axisLine={false}
                      tickMargin={8}
                      tickFormatter={(value: string) => value}
                    />
                    <ChartTooltip
                      cursor={false}
                      content={
                        <ChartTooltipContent
                          formatter={(value, name) => (
                            <div className="flex items-center justify-between gap-4 w-full">
                              <span className="text-muted-foreground capitalize">{name}:</span>
                              <span className="font-semibold text-foreground">
                                {idrFormatter().format(Number(value))}
                              </span>
                            </div>
                          )}
                        />
                      }
                    />
                    <defs>
                      <linearGradient id="fillIncome" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor="var(--color-income)" stopOpacity={0.8} />
                        <stop offset="95%" stopColor="var(--color-income)" stopOpacity={0.1} />
                      </linearGradient>
                      <linearGradient id="fillExpense" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor="var(--color-expense)" stopOpacity={0.8} />
                        <stop offset="95%" stopColor="var(--color-expense)" stopOpacity={0.1} />
                      </linearGradient>
                    </defs>
                    <Area
                      dataKey="income"
                      type="monotone"
                      fill="url(#fillIncome)"
                      fillOpacity={0.3}
                      stroke="var(--color-income)"
                      strokeWidth={2}
                    />
                    <Area
                      dataKey="expense"
                      type="monotone"
                      fill="url(#fillExpense)"
                      fillOpacity={0.3}
                      stroke="var(--color-expense)"
                      strokeWidth={2}
                    />
                  </AreaChart>
                </ChartContainer>
              ) : (
                <div className="flex min-h-[220px] items-center justify-center text-sm text-muted-foreground">
                  No transaction data available for this range.
                </div>
              )}
            </CardContent>
            <CardFooter>
              <div className="flex w-full items-start gap-2 text-sm">
                {reports?.data?.comparison ? (
                  <div className="grid gap-1">
                    <div className="flex items-center gap-1.5 leading-none font-medium">
                      {reports.data.comparison.netGrowthPercentage >= 0 ? (
                        <>
                          <span>
                            Net cash flow up by {reports.data.comparison.netGrowthPercentage.toFixed(1)}% this month
                          </span>
                          <TrendingUp className="h-4 w-4 text-success" />
                        </>
                      ) : (
                        <>
                          <span>
                            Net cash flow down by {Math.abs(reports.data.comparison.netGrowthPercentage).toFixed(1)}% this month
                          </span>
                          <TrendingDown className="h-4 w-4 text-destructive" />
                        </>
                      )}
                    </div>
                    <div className="text-muted-foreground flex items-center gap-2 text-xs leading-none">
                      Previous month net: {idrFormatter().format(Number(reports.data.comparison.previousMonthTotal ?? 0))}
                    </div>
                  </div>
                ) : (
                  <div className="text-muted-foreground flex items-center gap-2 text-xs leading-none">
                    Overview of cash flow over the selected range
                  </div>
                )}
              </div>
            </CardFooter>
          </Card>
          <Card className="">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Top Categories</CardTitle>
              <ChartArea className="h-4 w-4 text-muted-foreground" />
            </CardHeader>
            <CardContent>
              {categoriesChart?.data && categoriesChart.data.length > 0 ? (
                <ChartContainer
                  config={chartConfigPie}
                  className="mx-auto aspect-square max-h-[250px]"
                >
                  <PieChart>
                    <ChartTooltip cursor={false} content={<ChartTooltipContent hideLabel />} />
                    <Pie
                      data={categoriesChart.data.map((t, index) => ({
                        label: t.description,
                        amount: Number(t.expense),
                        fill: COLORS[index % COLORS.length],
                      }))}
                      dataKey="amount"
                      nameKey="label"
                      stroke="0"
                    />
                  </PieChart>
                </ChartContainer>
              ) : (
                <div className="flex h-[250px] items-center justify-center text-sm text-muted-foreground">
                  No categories data available.
                </div>
              )}
            </CardContent>
            <CardFooter>
              <div className="flex w-full items-start gap-2 text-sm">
                {reports?.data?.comparison ? (
                  <div className="grid gap-1">
                    <div className="flex items-center gap-1.5 leading-none font-medium">
                      <span>
                        Expense {reports.data.comparison.expenseGrowthPercentage >= 0 ? "increased" : "decreased"} by{" "}
                        {Math.abs(reports.data.comparison.expenseGrowthPercentage).toFixed(1)}%
                      </span>
                      {reports.data.comparison.expenseGrowthPercentage >= 0 ? (
                        <TrendingUp className="h-4 w-4 text-destructive" />
                      ) : (
                        <TrendingDown className="h-4 w-4 text-success" />
                      )}
                    </div>
                    <div className="text-muted-foreground flex items-center gap-2 text-xs leading-none">
                      Previous month expense: {idrFormatter().format(Number(reports.data.comparison.previousMonthExpense ?? 0))}
                    </div>
                  </div>
                ) : (
                  <div className="text-muted-foreground flex items-center gap-2 text-xs leading-none">
                    Category spending distribution for this period
                  </div>
                )}
              </div>
            </CardFooter>
          </Card>
        </div>

        {/* Monthly Recurring Transactions */}
        <RecurringTransactionsCard
          recurringTransactions={reports?.data?.recurringTransactions}
          isLoading={isLoading}
        />

        {/* Biggest Transactions of the Month */}
        <LastTransactionsCard
          transactions={reports?.data?.biggestTransactions ?? reports?.data?.biggestTransaction}
          isLoading={isLoading}
          title="Biggest Transactions of the Month"
          description="Top transactions with the highest amount recorded in the selected period"
          viewAllHref="/transactions"
        />
      </div>
    </div>
  );
}
