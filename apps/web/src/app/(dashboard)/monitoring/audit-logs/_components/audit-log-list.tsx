"use client";

import { Card, CardContent } from "@/components/ui/card";
import { DataTable } from "@/components/common/data-table";
import { useQuery } from "@tanstack/react-query";
import { useMemo } from "react";
import useDataTable from "@/hooks/use-data-table";
import { toast } from "sonner";
import { DataTableToolbar } from "@/components/common/data-table-toolbar";
import { DataTablePagination } from "@/components/common/data-table-pagination";
import { getAllAuditLogs } from "@/app/(dashboard)/monitoring/audit-logs/_actions/audit-log-action";
import { auditLogColumns } from "./audit-log-columns";
import AuditLogDialog from "./audit-log-dialog";
import {
  getCoreRowModel,
  SortingState,
  useReactTable,
  VisibilityState,
} from "@tanstack/react-table";
import { cn } from "@/lib/utils";

export default function AuditLogList() {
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

  const { data: auditLogs, isLoading, refetch } = useQuery({
    queryKey: ["auditLogsList", pagination, sorting, columnFilters, globalFilter],
    queryFn: async () => {
      const res = await getAllAuditLogs(
        pagination.pageIndex,
        pagination.pageSize,
        sorting as SortingState,
        columnFilters,
        globalFilter,
      );
      if (res.status === "error") {
        toast.error("Get audit logs failed", { description: res.message });
      }
      return res;
    },
  });

  const filteredData = useMemo(() => auditLogs?.data || [], [auditLogs]);

  const filters = useMemo(() => {
    return [
      {
        columnId: "status",
        title: "Status",
        options: [
          { label: "SUCCESS", value: "eq SUCCESS" },
          { label: "FAILURE", value: "eq FAILURE" },
        ],
      },
    ];
  }, []);

  const dateFilter = {
    columnId: "performedAt",
    range: "range" as const,
    type: "date" as const,
  };

  const table = useReactTable({
    data: filteredData,
    columns: auditLogColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: auditLogs?.paging?.totalPage || 1,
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
            <h2 className="text-2xl font-bold">Audit Logs</h2>
            <p className="text-muted-foreground">View system audit logs</p>
          </div>
        </div>
        <DataTableToolbar table={table} filters={filters} dateFilter={dateFilter} />
        <DataTable table={table} isLoading={isLoading} />
        <DataTablePagination table={table} className="mt-auto" />
        <AuditLogDialog />
      </div>
    </div>
  );
}
