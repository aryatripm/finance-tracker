"use client";

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { DataTable } from "@/components/common/data-table";
import { useQuery } from "@tanstack/react-query";
import { useMemo, useState } from "react";
import useDataTable from "@/hooks/use-data-table";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import {
  getCoreRowModel,
  SortingState,
  useReactTable,
  VisibilityState,
} from "@tanstack/react-table";
import { DataTableToolbar } from "@/components/common/data-table-toolbar";
import { DataTablePagination } from "@/components/common/data-table-pagination";
import { cn } from "@/lib/utils";
import { getAll, getAllCategories } from "../_actions/transaction-action";
import { transactionsColumns } from "./transaction-column";
import TransactionsPrimaryAction from "./transaction-primary-action";
import { TransactionsDialog } from "./transaction-dialog";
import { TransactionBulkAction } from "./transaction-bulk-action";

export default function TransactionsList() {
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
    data: transactions,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["transactionsList", pagination, sorting, columnFilters, globalFilter],
    queryFn: async () => {
      const res = await getAll(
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

  const filteredData = useMemo(() => {
    return transactions?.data || [];
  }, [transactions]);

  const { data: categories } = useQuery({
    queryKey: ["transactionCategories"],
    queryFn: async () => {
      const res = await getAllCategories();
      if (res.status === "error") {
        toast.error("Get categories failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const filters = useMemo(() => {
    return [
      {
        columnId: "category.id",
        title: "Category",
        options:
          categories?.data?.map((category) => ({
            label: category.name,
            value: `eq ${category.id}`,
          })) || [],
      },
      {
        columnId: "type",
        title: "Type",
        options: [
          { label: "Expense", value: "eq EXPENSE" },
          { label: "Income", value: "eq INCOME" },
        ],
      },
    ];
  }, [categories]);

  const dateFilter = {
    columnId: "date",
    range: "range" as const,
    type: "date" as const,
  };

  const table = useReactTable({
    data: filteredData,
    columns: transactionsColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: transactions?.paging?.totalPage || 1,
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
        <div className="flex flex-wrap items-end justify-between gap-2">
          <div>
            <h2 className="text-2xl font-bold tracking-tight">Transaction</h2>
            <p className="text-muted-foreground">Here&apos;s a list of your transactions!</p>
          </div>
          <TransactionsPrimaryAction />
        </div>
        <DataTableToolbar table={table} filters={filters} dateFilter={dateFilter} />
        <DataTable table={table} isLoading={isLoading} />
        <DataTablePagination table={table} className="mt-auto" />
        <TransactionBulkAction
          table={table}
          categories={categories?.data || []}
          refetch={refetch}
        />
      </div>
      <TransactionsDialog table={table} refetch={refetch} />
    </div>
  );
}
