"use client";

import React, { useMemo, useState } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Skeleton } from "@/components/ui/skeleton";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectLabel,
  SelectSeparator,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  ArrowDownLeft,
  ArrowRight,
  ArrowUpRight,
  Calendar,
  ReceiptText,
  Repeat,
  Tag,
} from "lucide-react";
import Link from "next/link";
import { idrFormatter } from "@/lib/helpers/format-helper";
import { formatDate } from "date-fns";
import { cn } from "@/lib/utils";
import {
  getAll,
  updateBulkTransactionCategoryAction,
} from "../../_actions/transaction-action";
import { getAllParent } from "../../categories/_actions/transaction-category-action";

interface UncategorizedTransactionsCardProps {
  maxItems?: number;
  onCategorized?: () => void;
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

export function UncategorizedTransactionsCard({
  maxItems = 5,
  onCategorized,
  className,
}: UncategorizedTransactionsCardProps) {
  const queryClient = useQueryClient();
  const [selectedIds, setSelectedIds] = useState<Set<number>>(new Set());
  const [isUpdating, setIsUpdating] = useState(false);

  // Fetch uncategorized transactions (category.id eq null)
  const {
    data: uncategorizedData,
    isLoading: isLoadingTransactions,
    refetch,
  } = useQuery({
    queryKey: ["uncategorizedTransactions", maxItems],
    queryFn: async () => {
      const res = await getAll(
        0,
        maxItems,
        [{ id: "date", desc: true }],
        [{ id: "category.id", value: ["eq null"] }],
        "",
      );
      if (res.status === "error") {
        toast.error("Failed to load uncategorized transactions", {
          description: res.message,
        });
      }
      return res;
    },
  });

  // Fetch categories with parent-child structure
  const { data: categoriesData, isLoading: isLoadingCategories } = useQuery({
    queryKey: ["transactionCategoriesParents"],
    queryFn: async () => {
      const res = await getAllParent();
      if (res.status === "error") {
        toast.error("Failed to load categories", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const transactions = uncategorizedData?.data || [];
  const totalCount = uncategorizedData?.paging?.totalItem ?? transactions.length;

  // Transform hierarchical categories for Select dropdown
  const categoryGroups = useMemo(() => {
    return (
      categoriesData?.data?.map((cat) => ({
        parentLabel: cat.name,
        children: [
          { value: cat.id, label: cat.name },
          ...(cat.children?.map((child) => ({
            value: child.id,
            label: child.name,
          })) || []),
        ],
      })) || []
    );
  }, [categoriesData]);

  // Map category id to name for toast notifications
  const categoryNameMap = useMemo(() => {
    const map = new Map<number, string>();
    categoriesData?.data?.forEach((cat) => {
      map.set(cat.id, cat.name);
      cat.children?.forEach((child) => {
        map.set(child.id, child.name);
      });
    });
    return map;
  }, [categoriesData]);

  const handleSuccessUpdate = () => {
    // Invalidate and refresh all related queries
    queryClient.invalidateQueries({ queryKey: ["uncategorizedTransactions"] });
    queryClient.invalidateQueries({ queryKey: ["transactionsOverview"] });
    queryClient.invalidateQueries({ queryKey: ["transactionsList"] });
    refetch();
    onCategorized?.();
  };

  // Assign category for single transaction
  const handleAssignSingle = async (transactionId: number, categoryId: number) => {
    setIsUpdating(true);
    const categoryName = categoryNameMap.get(categoryId) || "selected category";

    toast.promise(
      updateBulkTransactionCategoryAction([transactionId], categoryId),
      {
        loading: "Updating category...",
        success: () => {
          setSelectedIds((prev) => {
            const next = new Set(prev);
            next.delete(transactionId);
            return next;
          });
          handleSuccessUpdate();
          return `Category updated to "${categoryName}".`;
        },
        error: (err) => {
          return err instanceof Error ? err.message : "Failed to update category";
        },
        finally: () => {
          setIsUpdating(false);
        },
      },
    );
  };

  // Bulk assign category to selected transactions
  const handleBulkAssign = async (categoryId: number) => {
    const ids = Array.from(selectedIds);
    if (ids.length === 0) return;

    setIsUpdating(true);
    const categoryName = categoryNameMap.get(categoryId) || "selected category";

    toast.promise(
      updateBulkTransactionCategoryAction(ids, categoryId),
      {
        loading: "Updating category...",
        success: () => {
          setSelectedIds(new Set());
          handleSuccessUpdate();
          return `Category updated to "${categoryName}" for ${ids.length} transaction${ids.length > 1 ? "s" : ""}.`;
        },
        error: (err) => {
          return err instanceof Error ? err.message : "Failed to update category";
        },
        finally: () => {
          setIsUpdating(false);
        },
      },
    );
  };

  const toggleSelect = (id: number) => {
    setSelectedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const toggleSelectAll = (checked: boolean) => {
    if (checked) {
      setSelectedIds(new Set(transactions.map((t) => t.id)));
    } else {
      setSelectedIds(new Set());
    }
  };

  const isAllSelected =
    transactions.length > 0 && transactions.every((t) => selectedIds.has(t.id));

  return (
    <Card className={cn("overflow-hidden", className)}>
      <CardHeader className="flex flex-row items-start justify-between gap-4 space-y-0 pb-4">
        <div className="space-y-1">
          <div className="flex items-center gap-2">
            <CardTitle className="text-base sm:text-lg font-semibold tracking-tight">
              Uncategorized Transactions
            </CardTitle>
            {!isLoadingTransactions && totalCount > 0 && (
              <Badge variant="secondary" className="font-normal text-xs px-2 py-0.5 rounded-full">
                {totalCount} {totalCount === 1 ? "item" : "items"}
              </Badge>
            )}
          </div>
          <CardDescription className="text-xs sm:text-sm">
            Overview of transactions that require category assignment
          </CardDescription>
        </div>

        <Button
          variant="ghost"
          size="sm"
          asChild
          className="text-xs text-muted-foreground hover:text-foreground shrink-0 h-8 px-2.5"
        >
          <Link href="/transactions" className="flex items-center gap-1">
            View all
            <ArrowRight className="size-3.5" />
          </Link>
        </Button>
      </CardHeader>

      <CardContent className="pt-0">
        {isLoadingTransactions ? (
          <div className="space-y-3">
            {[1, 2, 3].map((i) => (
              <div
                key={i}
                className="flex items-center justify-between p-3 rounded-xl border border-border/40 bg-muted/10 gap-3"
              >
                <div className="flex items-center gap-3 flex-1">
                  <Skeleton className="size-4 rounded" />
                  <Skeleton className="size-10 rounded-xl" />
                  <div className="space-y-1.5 flex-1">
                    <Skeleton className="h-4 w-32 sm:w-48" />
                    <Skeleton className="h-3 w-24 sm:w-36" />
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <div className="space-y-1.5 flex flex-col items-end">
                    <Skeleton className="h-4 w-20 sm:w-24" />
                    <Skeleton className="h-3 w-12" />
                  </div>
                  <Skeleton className="h-8 w-32 rounded-md" />
                </div>
              </div>
            ))}
          </div>
        ) : transactions.length > 0 ? (
          <div className="space-y-3">
            {/* Bulk Toolbar */}
            <div className="flex items-center justify-between gap-2 p-2.5 rounded-xl border border-border/40 bg-muted/20 text-xs">
              <div className="flex items-center gap-2">
                <Checkbox
                  id="select-all-uncategorized"
                  checked={isAllSelected}
                  onCheckedChange={(val) => toggleSelectAll(!!val)}
                  aria-label="Select all"
                  className="translate-y-[1px]"
                />
                <label
                  htmlFor="select-all-uncategorized"
                  className="cursor-pointer font-medium text-muted-foreground select-none"
                >
                  {selectedIds.size > 0
                    ? `${selectedIds.size} selected`
                    : "Select all"}
                </label>
              </div>

              {selectedIds.size > 0 && (
                <div className="flex items-center gap-2">
                  <Select
                    disabled={isUpdating}
                    onValueChange={(val) => handleBulkAssign(Number(val))}
                  >
                    <SelectTrigger className="h-8 text-xs w-[160px] bg-background">
                      <Tag className="size-3 mr-1.5 text-muted-foreground" />
                      <SelectValue placeholder="Assign category" />
                    </SelectTrigger>
                    <SelectContent align="end">
                      {categoryGroups.map((group) => (
                        <SelectGroup key={group.parentLabel}>
                          <SelectLabel className="text-xs">{group.parentLabel}</SelectLabel>
                          <SelectSeparator />
                          {group.children?.map((item) => (
                            <SelectItem key={item.value} value={item.value.toString()} className="text-xs">
                              {item.label}
                            </SelectItem>
                          ))}
                        </SelectGroup>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
              )}
            </div>

            {/* Transaction Rows */}
            <div className="space-y-2">
              {transactions.map((transaction) => {
                const isIncome = transaction.type?.toUpperCase() === "INCOME";
                const rawAmount = Math.abs(Number(transaction.amount ?? 0));
                const isSelected = selectedIds.has(transaction.id);

                return (
                  <div
                    key={transaction.id}
                    className={cn(
                      "group flex flex-col sm:flex-row sm:items-center justify-between gap-3 p-3 rounded-xl transition-all duration-150 border",
                      isSelected
                        ? "bg-muted/60 border-border"
                        : "border-transparent hover:border-border/50 hover:bg-muted/50",
                    )}
                  >
                    {/* Left: Checkbox, Direction Icon, Description & Date */}
                    <div className="flex items-center gap-3 min-w-0 flex-1">
                      <Checkbox
                        checked={isSelected}
                        onCheckedChange={() => toggleSelect(transaction.id)}
                        aria-label={`Select ${transaction.description}`}
                        className="translate-y-[1px]"
                      />

                      <div
                        className={cn(
                          "size-10 rounded-xl flex items-center justify-center shrink-0 border shadow-2xs transition-transform duration-150 group-hover:scale-105",
                          isIncome
                            ? "bg-success/10 text-success border-success/20"
                            : "bg-destructive/10 text-destructive border-destructive/20",
                        )}
                      >
                        {isIncome ? (
                          <ArrowDownLeft className="size-5 stroke-[2.2]" />
                        ) : (
                          <ArrowUpRight className="size-5 stroke-[2.2]" />
                        )}
                      </div>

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
                          <span className="inline-flex items-center gap-1">
                            <Calendar className="size-3" />
                            {formatTransactionDate(transaction.date)}
                          </span>
                        </div>
                      </div>
                    </div>

                    {/* Right: Amount & Category Selector */}
                    <div className="flex items-center justify-between sm:justify-end gap-3 shrink-0 pt-2 sm:pt-0 border-t sm:border-t-0 border-border/40 pl-[52px] sm:pl-0">
                      <div className="flex flex-col items-start sm:items-end">
                        <span
                          className={cn(
                            "font-semibold text-sm sm:text-base tabular-nums tracking-tight",
                            isIncome
                              ? "text-success"
                              : "text-foreground",
                          )}
                        >
                          {isIncome ? "+" : "-"} {idrFormatter().format(rawAmount)}
                        </span>
                        <span className="text-[10px] font-medium tracking-wider text-muted-foreground uppercase">
                          {transaction.type}
                        </span>
                      </div>

                      <Select
                        disabled={isUpdating || isLoadingCategories}
                        value=""
                        onValueChange={(val) =>
                          handleAssignSingle(transaction.id, Number(val))
                        }
                      >
                        <SelectTrigger className="h-8 text-xs w-[140px] sm:w-[160px] bg-background">
                          <Tag className="size-3 mr-1 text-muted-foreground" />
                          <SelectValue placeholder="Select category" />
                        </SelectTrigger>
                        <SelectContent align="end">
                          {categoryGroups.map((group) => (
                            <SelectGroup key={group.parentLabel}>
                              <SelectLabel className="text-xs">{group.parentLabel}</SelectLabel>
                              <SelectSeparator />
                              {group.children?.map((item) => (
                                <SelectItem key={item.value} value={item.value.toString()} className="text-xs">
                                  {item.label}
                                </SelectItem>
                              ))}
                            </SelectGroup>
                          ))}
                        </SelectContent>
                      </Select>
                    </div>
                  </div>
                );
              })}
            </div>

            {/* Footer Summary / More Link */}
            {totalCount > maxItems && (
              <div className="flex items-center justify-between pt-3 mt-1 border-t border-border/40 text-xs text-muted-foreground">
                <span>
                  Showing {transactions.length} of {totalCount} {totalCount === 1 ? "item" : "items"}
                </span>
                <Button
                  variant="ghost"
                  size="sm"
                  asChild
                  className="text-xs text-muted-foreground hover:text-foreground h-auto p-0 hover:bg-transparent"
                >
                  <Link href="/transactions" className="flex items-center gap-1">
                    View all
                    <ArrowRight className="size-3.5" />
                  </Link>
                </Button>
              </div>
            )}
          </div>
        ) : (
          /* Empty State (Identical style to LastTransactionsCard) */
          <div className="flex flex-col items-center justify-center py-10 px-4 text-center rounded-xl border border-dashed bg-muted/20">
            <div className="size-12 rounded-full bg-muted flex items-center justify-center text-muted-foreground mb-3">
              <ReceiptText className="size-6" />
            </div>
            <p className="text-sm font-medium text-foreground">No uncategorized transactions</p>
            <p className="text-xs text-muted-foreground mt-1 max-w-xs">
              All transactions have been categorized properly.
            </p>
          </div>
        )}
      </CardContent>
    </Card>
  );
}
