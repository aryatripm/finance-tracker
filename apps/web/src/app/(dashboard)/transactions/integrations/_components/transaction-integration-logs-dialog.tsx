"use client";

import { useQuery } from "@tanstack/react-query";
import { getCoreRowModel, useReactTable } from "@tanstack/react-table";
import { useMemo } from "react";
import { toast } from "sonner";
import { getLogs } from "../_actions/transaction-integration-action";
import useDataTable from "@/hooks/use-data-table";
import { logsColumns } from "./transaction-integration-logs-columns";
import { DataTable } from "@/components/common/data-table";
import { DataTablePagination } from "@/components/common/data-table-pagination";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { History } from "lucide-react";

export function TransactionIntegrationLogsDialog() {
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
    data: logs,
    isLoading,
  } = useQuery({
    queryKey: ["transactionIntegrationLogs", pagination, sorting, columnFilters, globalFilter],
    queryFn: async () => {
      const res = await getLogs(
        pagination.pageIndex,
        pagination.pageSize,
        sorting,
        columnFilters,
        globalFilter,
      );
      if (res.status === "error") {
        toast.error("Get logs failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const filteredData = useMemo(() => {
    return logs?.data || [];
  }, [logs]);

  const table = useReactTable({
    data: filteredData,
    columns: logsColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: logs?.paging?.totalPage || 1,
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
    <Dialog>
      <DialogTrigger asChild>
        <Button variant="outline" size="sm" className="gap-2">
          <History className="h-4 w-4" />
          View Logs
        </Button>
      </DialogTrigger>
      <DialogContent className="w-[95vw] sm:max-w-5xl max-h-[85vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>Integration Logs</DialogTitle>
          <DialogDescription>
            History of transaction integration logs.
          </DialogDescription>
        </DialogHeader>
        
        <div className="flex flex-col gap-4 mt-4">
          <DataTable table={table} isLoading={isLoading} />
          <DataTablePagination table={table} />
        </div>
      </DialogContent>
    </Dialog>
  );
}
