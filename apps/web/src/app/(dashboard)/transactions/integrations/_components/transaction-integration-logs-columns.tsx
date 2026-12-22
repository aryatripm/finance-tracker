"use client";

import { ColumnDef } from "@tanstack/react-table";
import { Eye } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { DataTableHeader } from "@/components/common/data-table-header";
import { TransactionIntegrationLogResponse } from "@/lib/features/transaction/models/transaction-integration-model";

const SOURCE_LABELS: Record<string, string> = {
  BCA_EMAIL: "BCA Email",
  GMAIL_VERIFICATION: "Gmail Verify",
  WEBHOOK_SHORTCUT: "iOS Shortcut",
  EMAIL_FORWARD: "Email Forward",
};

export function toReadableLogSummary(content: string): string {
  if (!content) return "-";
  return content
    .replace(/<style[^>]*>[\s\S]*?<\/style>/gi, " ")
    .replace(/<script[^>]*>[\s\S]*?<\/script>/gi, " ")
    .replace(/<[^>]+>/g, " ")
    .replace(/&nbsp;/gi, " ")
    .replace(/&amp;/gi, "&")
    .replace(/\s+/g, " ")
    .trim();
}

export function createLogsColumns(
  onInspectLog: (log: TransactionIntegrationLogResponse) => void
): ColumnDef<TransactionIntegrationLogResponse>[] {
  return [
    {
      accessorKey: "id",
      header: ({ column }) => <DataTableHeader column={column} title="Log ID" />,
      cell: ({ row }) => (
        <span className="font-mono text-xs text-muted-foreground">#{row.getValue("id")}</span>
      ),
      enableHiding: false,
    },
    {
      accessorKey: "timestamp",
      header: ({ column }) => <DataTableHeader column={column} title="Date" />,
      cell: ({ row }) => {
        const raw = row.getValue("timestamp") as string;
        if (!raw) return <span>-</span>;
        const dateObj = new Date(raw);
        if (Number.isNaN(dateObj.getTime())) return <span>{raw}</span>;
        return (
          <span className="whitespace-nowrap text-xs">
            {new Intl.DateTimeFormat(undefined, {
              dateStyle: "medium",
              timeStyle: "short",
            }).format(dateObj)}
          </span>
        );
      },
    },
    {
      accessorKey: "source",
      header: ({ column }) => <DataTableHeader column={column} title="Source" />,
      cell: ({ row }) => {
        const source = row.getValue("source") as string | null | undefined;
        const label = (source && SOURCE_LABELS[source]) || row.original.integrationName || "-";
        return <Badge variant="outline" className="font-normal">{label}</Badge>;
      },
    },
    {
      accessorKey: "sender",
      header: ({ column }) => <DataTableHeader column={column} title="Sender" />,
      cell: ({ row }) => (
        <div className="max-w-[180px] truncate text-xs" title={String(row.getValue("sender") || "")}>
          {row.getValue("sender") || "-"}
        </div>
      ),
    },
    {
      accessorKey: "status",
      header: ({ column }) => <DataTableHeader column={column} title="Status" />,
      cell: ({ row }) => {
        const status = ((row.getValue("status") as string) || "UNKNOWN").toUpperCase();
        const isSuccess = status === "SUCCESS" || status === "ACTIVE";
        const isSkipped = status === "SKIPPED" || status === "PAUSED";
        return (
          <Badge
            variant={isSuccess ? "default" : isSkipped ? "secondary" : "destructive"}
            className="text-xs"
          >
            {status}
          </Badge>
        );
      },
    },
    {
      accessorKey: "content",
      header: ({ column }) => <DataTableHeader column={column} title="Summary" />,
      enableSorting: false,
      cell: ({ row }) => {
        const contentStr = (row.getValue("content") as string) || "";
        if (!contentStr) return <span>-</span>;
        const readable = toReadableLogSummary(contentStr);
        return (
          <div className="flex items-center justify-between gap-2">
            <p className="line-clamp-2 max-w-[220px] text-xs text-muted-foreground md:max-w-[360px]">
              {readable}
            </p>
            <Button
              type="button"
              variant="ghost"
              size="icon"
              onClick={() => onInspectLog(row.original)}
              aria-label={`Inspect log #${row.original.id}`}
              className="h-8 w-8 shrink-0"
            >
              <Eye className="h-4 w-4" aria-hidden="true" />
            </Button>
          </div>
        );
      },
    },
  ];
}
