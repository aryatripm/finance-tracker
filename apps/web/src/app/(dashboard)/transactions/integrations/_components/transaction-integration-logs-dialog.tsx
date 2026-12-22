"use client";

import Link from "next/link";
import { useEffect, useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { getCoreRowModel, useReactTable } from "@tanstack/react-table";
import { ArrowLeft, History, RefreshCw } from "lucide-react";
import { toast } from "sonner";
import useDataTable from "@/hooks/use-data-table";
import { DataTable } from "@/components/common/data-table";
import { DataTablePagination } from "@/components/common/data-table-pagination";
import { DataTableToolbar } from "@/components/common/data-table-toolbar";
import {
  ResponsiveDialog,
  ResponsiveDialogContent,
  ResponsiveDialogDescription,
  ResponsiveDialogHeader,
  ResponsiveDialogTitle,
} from "@/components/common/responsive-dialog";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { TransactionIntegrationLogResponse } from "@/lib/features/transaction/models/transaction-integration-model";
import { getLogs } from "../_actions/transaction-integration-action";
import { createLogsColumns, toReadableLogSummary } from "./transaction-integration-logs-columns";

interface TransactionIntegrationLogsDialogProps {
  open?: boolean;
  onOpenChange?: (open: boolean) => void;
  initialFilterText?: string;
}

const LOG_FILTERS = [
  {
    columnId: "status",
    title: "Status",
    options: [
      { label: "Success", value: "eq SUCCESS" },
      { label: "Failed", value: "eq FAILED" },
      { label: "Skipped", value: "eq SKIPPED" },
    ],
  },
  {
    columnId: "source",
    title: "Source",
    options: [
      { label: "BCA Email", value: "eq BCA_EMAIL" },
      { label: "Gmail Verify", value: "eq GMAIL_VERIFICATION" },
      { label: "iOS Shortcut", value: "eq WEBHOOK_SHORTCUT" },
      { label: "Email Forward", value: "eq EMAIL_FORWARD" },
    ],
  },
];

export function TransactionIntegrationLogsDialog({
  open: controlledOpen,
  onOpenChange,
  initialFilterText = "",
}: TransactionIntegrationLogsDialogProps) {
  const [internalOpen, setInternalOpen] = useState(false);
  const [selectedLog, setSelectedLog] = useState<TransactionIntegrationLogResponse | null>(null);

  const isControlled = controlledOpen !== undefined;
  const isOpen = isControlled ? controlledOpen : internalOpen;

  const setOpen = (next: boolean) => {
    if (!next) {
      setSelectedLog(null);
    }
    if (!isControlled) {
      setInternalOpen(next);
    }
    onOpenChange?.(next);
  };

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
  } = useDataTable({
    initialSorting: [{ id: "id", desc: true }],
    initialGlobalFilter: initialFilterText,
  });

  useEffect(() => {
    if (isOpen && initialFilterText !== undefined) {
      setGlobalFilter(initialFilterText);
    }
  }, [isOpen, initialFilterText, setGlobalFilter]);

  const {
    data: logs,
    isLoading,
    isFetching,
    refetch,
  } = useQuery({
    queryKey: ["transactionIntegrationLogs", pagination, sorting, columnFilters, globalFilter],
    enabled: isOpen,
    queryFn: async () => {
      const res = await getLogs(
        pagination.pageIndex,
        pagination.pageSize,
        sorting,
        columnFilters,
        globalFilter
      );
      if (res.status === "error") {
        toast.error("Failed to load logs", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const filteredData = useMemo(() => logs?.data || [], [logs]);

  const columns = useMemo(
    () => createLogsColumns((log) => setSelectedLog(log)),
    []
  );

  const table = useReactTable({
    data: filteredData,
    columns,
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
    <>
      {!isControlled && (
        <Button
          type="button"
          variant="outline"
          size="sm"
          onClick={() => setOpen(true)}
          className="gap-2"
        >
          <History className="h-4 w-4" aria-hidden="true" />
          <span>View Logs</span>
        </Button>
      )}

      <ResponsiveDialog open={isOpen} onOpenChange={setOpen}>
        <ResponsiveDialogContent className="w-[95vw] sm:max-w-5xl">
          <ResponsiveDialogHeader>
            <div className="flex flex-wrap items-center justify-between gap-2 pr-6">
              <div>
                <ResponsiveDialogTitle>
                  {selectedLog ? `Log Details #${selectedLog.id}` : "Integration Logs"}
                </ResponsiveDialogTitle>
                <ResponsiveDialogDescription>
                  {selectedLog
                    ? "Execution payload and processing summary."
                    : "Recent email forwarding and webhook sync attempts (newest first)."}
                </ResponsiveDialogDescription>
              </div>
              {!selectedLog && (
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  disabled={isFetching}
                  onClick={() => refetch()}
                  aria-label="Refresh integration logs"
                  className="gap-1.5"
                >
                  <RefreshCw
                    className={`h-3.5 w-3.5 ${isFetching ? "animate-spin" : ""}`}
                    aria-hidden="true"
                  />
                  <span>Refresh</span>
                </Button>
              )}
            </div>
          </ResponsiveDialogHeader>

          {selectedLog ? (
            <div className="mt-2 space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() => setSelectedLog(null)}
                  className="gap-1.5"
                >
                  <ArrowLeft className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Back to Logs</span>
                </Button>

                <div className="flex flex-wrap items-center gap-2">
                  <Badge
                    variant={
                      selectedLog.status?.toUpperCase() === "SUCCESS"
                        ? "default"
                        : selectedLog.status?.toUpperCase() === "SKIPPED"
                          ? "secondary"
                          : "destructive"
                    }
                  >
                    {selectedLog.status || "UNKNOWN"}
                  </Badge>
                  {selectedLog.transactionId && (
                    <Button asChild variant="outline" size="sm">
                      <Link href="/transactions">
                        View Transaction #{selectedLog.transactionId}
                      </Link>
                    </Button>
                  )}
                </div>
              </div>

              <div className="grid gap-2 rounded-lg border bg-muted/30 p-3 text-xs sm:grid-cols-3">
                <div>
                  <span className="text-muted-foreground">Sender:</span>{" "}
                  <span className="font-medium text-foreground break-all">
                    {selectedLog.sender || "-"}
                  </span>
                </div>
                <div>
                  <span className="text-muted-foreground">Integration:</span>{" "}
                  <span className="font-mono font-medium text-foreground">
                    {selectedLog.integrationName || "-"}
                  </span>
                </div>
                <div>
                  <span className="text-muted-foreground">Timestamp:</span>{" "}
                  <span className="font-medium text-foreground">
                    {selectedLog.timestamp
                      ? new Intl.DateTimeFormat(undefined, {
                          dateStyle: "medium",
                          timeStyle: "medium",
                        }).format(new Date(selectedLog.timestamp))
                      : "-"}
                  </span>
                </div>
              </div>

              <Tabs defaultValue="summary">
                <TabsList>
                  <TabsTrigger value="summary">Readable Summary</TabsTrigger>
                  <TabsTrigger value="raw">Raw Payload</TabsTrigger>
                </TabsList>
                <TabsContent value="summary" className="mt-3">
                  <div className="max-h-[45vh] overflow-y-auto rounded-lg border bg-muted/40 p-4 text-sm leading-relaxed text-foreground">
                    {toReadableLogSummary(selectedLog.content || "")}
                  </div>
                </TabsContent>
                <TabsContent value="raw" className="mt-3">
                  <div className="max-h-[45vh] overflow-auto rounded-lg border bg-muted p-4">
                    <pre className="whitespace-pre-wrap break-all font-mono text-xs text-foreground">
                      {selectedLog.content || "-"}
                    </pre>
                  </div>
                </TabsContent>
              </Tabs>
            </div>
          ) : (
            <div className="mt-2 flex flex-col gap-4">
              <DataTableToolbar
                table={table}
                searchPlaceholder="Search sender or content..."
                filters={LOG_FILTERS}
              />
              <div className="overflow-x-auto">
                <DataTable
                  table={table}
                  isLoading={isLoading}
                  emptyTitle="No integration logs yet"
                  emptyDescription="Once you forward an email or trigger a webhook event, execution logs will appear here."
                />
              </div>
              <DataTablePagination table={table} />
            </div>
          )}
        </ResponsiveDialogContent>
      </ResponsiveDialog>
    </>
  );
}
