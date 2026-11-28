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
import {
  getRecurringList,
  getRecurringOccurrences,
} from "../../_actions/transaction-recurring-action";
import { recurringTransactionsColumns } from "./recurring-transaction-column";
import { RecurringTransactionCalendar } from "./recurring-transaction-calendar";
import { useRecurringTransactions } from "./recurring-transaction-provider";
import RecurringTransactionsPrimaryAction from "./recurring-transaction-primary-action";
import { RecurringTransactionsModes } from "./recurring-transaction-modes";
import { RecurringTransactionsDialog } from "./recurring-transaction-dialog";

type ViewMode = "table" | "calendar";

export default function RecurringTransactionsList() {
  const [viewMode, setViewMode] = useState<ViewMode>("table");
  const { setOpen, setCurrentRow } = useRecurringTransactions();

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
    queryKey: ["recurringTransactionsList", pagination, sorting, columnFilters, globalFilter],
    queryFn: async () => {
      const res = await getRecurringList(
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

  const filters = useMemo(() => {
    return [
      {
        columnId: "period",
        title: "Period",
        options: [
          { label: "Daily", value: "eq DAILY" },
          { label: "Weekly", value: "eq WEEKLY" },
          { label: "Monthly", value: "eq MONTHLY" },
          { label: "Yearly", value: "eq YEARLY" },
        ],
      },
    ];
  }, []);

  const table = useReactTable({
    data: filteredData,
    columns: recurringTransactionsColumns,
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
            <h2 className="text-2xl font-bold tracking-tight">Recurring Transactions</h2>
            <p className="text-muted-foreground">Manage your recurring transaction patterns</p>
          </div>
          <RecurringTransactionsPrimaryAction />
        </div>

        {/* Summary Cards */}
        <div className="grid gap-4 md:grid-cols-3">
          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Total Active Rules</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="text-2xl font-bold">
                {transactions?.paging?.totalItem || transactions?.data?.length || 0}
              </div>
              <p className="text-xs text-muted-foreground">Registered recurring patterns</p>
            </CardContent>
          </Card>
        </div>

        <RecurringTransactionsModes viewMode={viewMode} setViewMode={setViewMode} />

        {viewMode === "table" && (
          <>
            <DataTableToolbar table={table} filters={filters} />
            <DataTable table={table} isLoading={isLoading} />
            <DataTablePagination table={table} className="mt-auto" />
          </>
        )}

        {viewMode === "calendar" && (
          <div className="w-full">
            <RecurringTransactionCalendar />
          </div>
        )}
      </div>
      <RecurringTransactionsDialog table={table} refetch={refetch} />
    </div>
  );
}
