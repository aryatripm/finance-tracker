"use client";

import { Card, CardAction, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import { DataTable } from "@/components/common/data-table";
import { useQuery } from "@tanstack/react-query";
import { useMemo, useState } from "react";
import useDataTable from "@/hooks/use-data-table";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import {
  getCoreRowModel,
  SortingState,
  useReactTable,
  VisibilityState,
} from "@tanstack/react-table";
import { DataTableToolbar } from "@/components/common/data-table-toolbar";
import { DataTablePagination } from "@/components/common/data-table-pagination";
import { cn } from "@/lib/utils";
import { getAssetsList, getAssetSummary } from "../_actions/asset-action";
import { assetColumns } from "./asset-columns";
import { AssetsDialog } from "./asset-dialog";
import AssetsPrimaryAction from "./asset-primary-action";
import { Badge } from "@/components/ui/badge";
import { TrendingDown, TrendingUp } from "lucide-react";

export default function AssetsList() {
  const {
    pagination,
    setPagination,
    rowSelection,
    setRowSelection,
    sorting,
    setSorting,
    columnVisibility,
    setColumnVisibility,
    columnFilters,
    setColumnFilters,
    globalFilter,
    setGlobalFilter,
  } = useDataTable();

  const {
    data: assets,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["assetsList", pagination, sorting, columnFilters, globalFilter],
    queryFn: async () => {
      const res = await getAssetsList(
        pagination.pageIndex,
        pagination.pageSize,
        sorting,
        columnFilters,
        globalFilter,
      );
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const {
    data: summary,
    isLoading: isSummaryLoading,
    refetch: refetchSummary,
  } = useQuery({
    queryKey: ["assetsSummary"],
    queryFn: async () => {
      const res = await getAssetSummary();
      if (res.status === "error") {
        toast.error("Get summary failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const filteredData = useMemo(() => {
    return assets?.data || [];
  }, [assets]);

  const table = useReactTable({
    data: filteredData,
    columns: assetColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: assets?.paging?.totalPage || 1,
    enableRowSelection: true,
    state: {
      pagination,
      sorting,
      rowSelection,
      columnVisibility,
      columnFilters,
      globalFilter,
    },
    onPaginationChange: setPagination,
    onSortingChange: setSorting,
    onRowSelectionChange: setRowSelection,
    onColumnVisibilityChange: setColumnVisibility,
    onColumnFiltersChange: setColumnFilters,
    onGlobalFilterChange: setGlobalFilter,
  });

  return (
    <div className={cn('max-sm:has-[div[role="toolbar"]]:mb-16', "flex flex-1 flex-col gap-4")}>
      <div className="flex flex-1 flex-col gap-4 sm:gap-6">
        <div className="flex flex-col gap-4">
          <div className="grid grid-cols-1 gap-4 *:data-[slot=card]:shadow-xs py-4 md:grid-cols-2 lg:grid-cols-4 sm:grid-cols-1">
            {/* format helpers */}
            {/* eslint-disable-next-line react-hooks/rules-of-hooks */}
            {/** Using inline helpers here keeps the card blocks concise. */}
            {
              (() => {
                const fmtCurrency = (v?: number) =>
                  new Intl.NumberFormat('id-ID', { style: "currency", currency: "IDR", maximumFractionDigits: 0 }).format(v ?? 0);

                const fmtPercent = (v?: number) => `${(v ?? 0).toFixed(2)}%`;

                const profit = summary?.data?.totalProfitLoss ?? 0;
                const profitPercent = summary?.data?.totalProfitLossPercentage ?? 0;

                return (
                  <>
                    <Card className="@container/card">
                      <CardHeader>
                        <CardDescription>Total Cost</CardDescription>
                        <CardTitle className="text-2xl font-semibold tabular-nums @[250px]/card:text-3xl">
                          {fmtCurrency(summary?.data?.totalCost)}
                        </CardTitle>
                      </CardHeader>
                      <CardFooter className="flex-col items-start gap-1.5 text-sm">
                        <div className="line-clamp-1 flex gap-2 font-medium">
                          Aggregated acquisition cost across assets
                        </div>
                        <div className="text-muted-foreground">Includes all asset types in portfolio</div>
                      </CardFooter>
                    </Card>

                    <Card className="@container/card">
                      <CardHeader>
                        <CardDescription>Total Value</CardDescription>
                        <CardTitle className="text-2xl font-semibold tabular-nums @[250px]/card:text-3xl">
                          {fmtCurrency(summary?.data?.totalValue)}
                        </CardTitle>
                      </CardHeader>
                      <CardFooter className="flex-col items-start gap-1.5 text-sm">
                        <div className="line-clamp-1 flex gap-2 font-medium">
                          Current market value of all assets
                        </div>
                        <div className="text-muted-foreground">Real-time prices where available</div>
                      </CardFooter>
                    </Card>

                    <Card className="@container/card">
                      <CardHeader>
                        <CardDescription>Total Profit/Loss</CardDescription>
                        <CardTitle className="text-2xl font-semibold tabular-nums @[250px]/card:text-3xl">
                          {fmtCurrency(profit)}
                        </CardTitle>
                        <CardAction>
                          <Badge variant="outline">
                            {profit >= 0 ? <TrendingUp /> : <TrendingDown />}
                            {profit >= 0 ? `+${fmtPercent(profitPercent)}` : `${fmtPercent(profitPercent)}`}
                          </Badge>
                        </CardAction>
                      </CardHeader>
                      <CardFooter className="flex-col items-start gap-1.5 text-sm">
                        <div className="line-clamp-1 flex gap-2 font-medium">
                          {profit >= 0 ? "Net gain across portfolio" : "Net loss across portfolio"}
                        </div>
                        <div className="text-muted-foreground">Based on current prices vs acquisition cost</div>
                      </CardFooter>
                    </Card>

                    <Card className="@container/card">
                      <CardHeader>
                        <CardDescription>Profit Loss Percentage</CardDescription>
                        <CardTitle className="text-2xl font-semibold tabular-nums @[250px]/card:text-3xl">
                          {(summary?.data?.totalProfitLossPercentage ?? 0).toFixed(2)}%
                        </CardTitle>
                        <CardAction>
                          <Badge variant="outline">
                            {profitPercent >= 0 ? <TrendingUp /> : <TrendingDown />}
                            {profitPercent >= 0 ? `+${(profitPercent ?? 0).toFixed(2)}%` : `${(profitPercent ?? 0).toFixed(2)}%`}
                          </Badge>
                        </CardAction>
                      </CardHeader>
                      <CardFooter className="flex-col items-start gap-1.5 text-sm">
                        <div className="line-clamp-1 flex gap-2 font-medium">
                          Percentage change relative to total cost
                        </div>
                        <div className="text-muted-foreground">Helpful for quick portfolio health checks</div>
                      </CardFooter>
                    </Card>
                  </>
                );
              })()
            }
          </div>
        </div>
        <div className="flex flex-wrap items-end justify-between gap-2">
          <div>
            <h2 className="text-2xl font-bold tracking-tight">Asset</h2>
            <p className="text-muted-foreground">Here&apos;s a list of your assets!</p>
          </div>
          <AssetsPrimaryAction />
        </div>
        <DataTableToolbar table={table} />
        <DataTable table={table} isLoading={isLoading} />
        <DataTablePagination table={table} className="mt-auto" />
        {/* <AssetBulkAction
          table={table}
          assetTypes={assetTypes?.data || []}
          refetch={refetch}
        /> */}
      </div>
      <AssetsDialog table={table} refetch={refetch} />
    </div>
  );
}
