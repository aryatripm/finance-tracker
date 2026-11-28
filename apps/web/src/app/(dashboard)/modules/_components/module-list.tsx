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
import { getAll } from "../_actions/module-action";
import { moduleColumns } from "./module-column";
import ModulePrimaryAction from "./module-primary-action";
import { ModuleDialog } from "./module-dialog";

export default function ModuleList() {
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
    data: modules,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["moduleList", pagination, sorting, columnFilters, globalFilter],
    queryFn: async () => {
      const res = await getAll(
        pagination.pageIndex,
        pagination.pageSize,
        sorting,
        columnFilters,
        globalFilter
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
    return modules?.data || [];
  }, [modules]);

  const table = useReactTable({
    data: filteredData,
    columns: moduleColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: modules?.paging?.totalPage || 1,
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
    <div
      className={cn(
        'max-sm:has-[div[role="toolbar"]]:mb-16', // Add margin bottom to the table on mobile when the toolbar is visible
        "flex flex-1 flex-col gap-4"
      )}
    >
      <div className="flex flex-1 flex-col gap-4 sm:gap-6">
        <div className="flex flex-wrap items-end justify-between gap-2">
          <div>
            <h2 className="text-2xl font-bold tracking-tight">Modules</h2>
            <p className="text-muted-foreground">
              Here&apos;s a list of your modules!
            </p>
          </div>
          <ModulePrimaryAction />
        </div>
        <DataTableToolbar table={table} />
        <DataTable table={table} isLoading={isLoading} />
        <DataTablePagination table={table} className="mt-auto" />
      </div>
      <ModuleDialog table={table} refetch={refetch} />
    </div>
  );
}
