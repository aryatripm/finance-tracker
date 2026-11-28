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
import { getAll } from "../_actions/module-group-action";
import { moduleGroupColumns } from "./module-group-column";
import ModuleGroupPrimaryAction from "./module-group-primary-action";
import { ModuleGroupDialog } from "./module-group-dialog";

export default function ModuleGroupList() {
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
    data: moduleGroups,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["moduleGroupList", pagination, sorting, columnFilters, globalFilter],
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
    return moduleGroups?.data || [];
  }, [moduleGroups]);

  const table = useReactTable({
    data: filteredData,
    columns: moduleGroupColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: moduleGroups?.paging?.totalPage || 1,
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
            <h2 className="text-2xl font-bold tracking-tight">Module Groups</h2>
            <p className="text-muted-foreground">
              Here&apos;s a list of your module groups!
            </p>
          </div>
          <ModuleGroupPrimaryAction />
        </div>
        <DataTableToolbar table={table} />
        <DataTable table={table} isLoading={isLoading} />
        <DataTablePagination table={table} className="mt-auto" />
      </div>
      <ModuleGroupDialog table={table} refetch={refetch} />
    </div>
  );
}
